package com.example.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.webkit.HttpAuthHandler
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.browser.ExportManager
import com.example.browser.FreeTunnelManager
import com.example.browser.PrivacyFingerprintShield
import com.example.browser.ProxyManager
import com.example.browser.ProxyParser
import com.example.browser.SecureProxyStore
import com.example.browser.TelegramAutomationBus
import com.example.browser.TunnelState
import com.example.browser.UrlUtils
import com.example.browser.UserAgentProvider
import com.example.browser.WebViewStore
import com.example.data.db.AppDatabase
import com.example.data.db.BrowserRepository
import com.example.data.model.AppSettings
import com.example.data.model.BrowserActionEvent
import com.example.data.model.BrowserEntity
import com.example.data.model.BrowserSession
import com.example.data.model.PhoneVersionProfile
import com.example.data.model.ProxyState
import com.example.data.model.SaveColumnConfig
import com.example.data.model.TabEntity
import com.example.data.model.TabSession
import com.example.data.model.UserAgentType
import com.example.data.model.defaultSaveColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val repository = BrowserRepository(db.browserDao(), db.pinnedLinkDao(), db.appSettingsDao())
    val webViewStore = WebViewStore(application)
    private val freeTunnelManager = FreeTunnelManager(application)
    private val secureProxyStore = SecureProxyStore(application)
    private val mainExecutor = ContextCompat.getMainExecutor(application)

    val tunnelState: StateFlow<TunnelState> = freeTunnelManager.tunnelState

    private val _browserSessions = MutableStateFlow<List<BrowserSession>>(emptyList())
    val browserSessions: StateFlow<List<BrowserSession>> = _browserSessions.asStateFlow()

    private val _activeBrowserId = MutableStateFlow("")
    val activeBrowserId: StateFlow<String> = _activeBrowserId.asStateFlow()

    val appSettings: StateFlow<AppSettings> = repository.appSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppSettings()
    )

    private val _proxyState = MutableStateFlow<ProxyState>(
        if (ProxyManager.isSupported()) ProxyState.Disabled else ProxyState.Unsupported
    )
    val proxyState: StateFlow<ProxyState> = _proxyState.asStateFlow()

    private val _clearInProgress = MutableStateFlow(false)
    val clearInProgress: StateFlow<Boolean> = _clearInProgress.asStateFlow()

    private val _multiProfileSupported = MutableStateFlow(webViewStore.isMultiProfileSupported())
    val multiProfileSupported: StateFlow<Boolean> = _multiProfileSupported.asStateFlow()

    private val _events = MutableSharedFlow<BrowserActionEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<BrowserActionEvent> = _events.asSharedFlow()

    private var hasAppliedDefaultOpen = false
    private var pendingAutomationUrl: String? = null
    private var isFinishingChainStep = false

    init {
        loadSavedSessions()
    }

    private fun loadSavedSessions() {
        viewModelScope.launch(Dispatchers.IO) {
            val settings = repository.ensureSettingsInitialized()
            TelegramAutomationBus.setAutoEnabled(getApplication(), settings.autoSignupEnabled)
            var allWithTabs = repository.getAllBrowsersWithTabs()

            if (allWithTabs.isEmpty()) {
                val firstBrowserId = UUID.randomUUID().toString()
                val firstTabId = UUID.randomUUID().toString()
                val initialProfile = UserAgentProvider.pickRandomMobileProfile()
                val initialSeed = kotlin.random.Random.nextLong(100_000L, 999_999_999L)
                repository.insertBrowser(
                    BrowserEntity(
                        id = firstBrowserId,
                        name = "Browser 1",
                        orderIndex = 0,
                        isActive = true,
                        activeTabIndex = 0,
                        userAgent = UserAgentProvider.userAgentTypeForProfile(initialProfile).name,
                        customUserAgent = initialProfile.userAgent,
                        selectedProfileLabel = "${initialProfile.osVersionLabel} • ${initialProfile.deviceName}",
                        identitySeed = initialSeed
                    )
                )
                repository.insertTab(
                    TabEntity(
                        id = firstTabId,
                        browserId = firstBrowserId,
                        orderIndex = 0,
                        url = "",
                        title = "Home"
                    )
                )
                repository.seedDefaultPinnedLinksIfEmpty(firstBrowserId)
                allWithTabs = repository.getAllBrowsersWithTabs()
            }

            val sessions = allWithTabs.map { bwt ->
                var uaType = UserAgentType.entries.firstOrNull { it.name == bwt.browser.userAgent }
                    ?: UserAgentType.DEFAULT
                var customUa = bwt.browser.customUserAgent
                var profileLabel = bwt.browser.selectedProfileLabel.ifBlank { uaType.shortName }
                var identitySeed = bwt.browser.identitySeed

                if (UserAgentProvider.isUnsupportedLegacyUa(customUa)) {
                    val upgraded = UserAgentProvider.pickRandomMobileProfile()
                    uaType = UserAgentProvider.userAgentTypeForProfile(upgraded)
                    customUa = upgraded.userAgent
                    profileLabel = "${upgraded.osVersionLabel} • ${upgraded.deviceName}"
                    identitySeed = kotlin.random.Random.nextLong(100_000L, 999_999_999L)
                    repository.updateBrowserUserAgent(
                        bwt.browser.id,
                        uaType.name,
                        customUa,
                        profileLabel,
                        identitySeed
                    )
                }

                val tabs = bwt.tabs.sortedBy { it.orderIndex }.ifEmpty {
                    val freshTab = TabEntity(
                        id = UUID.randomUUID().toString(),
                        browserId = bwt.browser.id,
                        orderIndex = 0,
                        url = "",
                        title = "Home"
                    )
                    repository.insertTab(freshTab)
                    listOf(freshTab)
                }.map { tabEntity ->
                    TabSession(
                        id = tabEntity.id,
                        url = tabEntity.url,
                        title = tabEntity.title.ifBlank { if (tabEntity.url.isBlank()) "Home" else tabEntity.url },
                        loadRequestId = if (tabEntity.url.isNotBlank()) 1L else 0L
                    )
                }

                BrowserSession(
                    id = bwt.browser.id,
                    name = bwt.browser.name,
                    tabs = tabs,
                    activeTabIndex = bwt.browser.activeTabIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0)),
                    userAgent = uaType,
                    customUserAgent = customUa,
                    selectedProfileLabel = profileLabel,
                    identitySeed = identitySeed
                )
            }

            val activeId = allWithTabs.firstOrNull { it.browser.isActive }?.browser?.id
                ?: sessions.firstOrNull()?.id.orEmpty()

            _browserSessions.value = sessions
            _activeBrowserId.value = activeId

            if (activeId.isNotBlank()) {
                repository.seedDefaultPinnedLinksIfEmpty(activeId)
            }

            // Re-apply saved proxy if enabled and sync browser timezone with active IP
            if (settings.proxyEnabled && settings.isProxyConfigured) {
                applyGlobalProxy(settings.proxyHost, settings.proxyPort, activeId, silent = true)
                syncProxyTimezoneAsync(settings.proxyHost)
            } else {
                syncDirectTimezoneAsync()
            }

            // Open startup link if configured
            val queuedAutoUrl = pendingAutomationUrl
            if (!queuedAutoUrl.isNullOrBlank()) {
                pendingAutomationUrl = null
                hasAppliedDefaultOpen = true
                openAutomationSignupUrl(queuedAutoUrl)
            } else if (!hasAppliedDefaultOpen && activeId.isNotBlank()) {
                hasAppliedDefaultOpen = true
                val startupLink = repository.getDefaultOpenLink(activeId)
                val activeTab = sessions.firstOrNull { it.id == activeId }?.activeTab
                if (startupLink != null && activeTab != null && activeTab.url.isBlank()) {
                    navigateToUrl(startupLink.url)
                }
            }
        }
    }

    fun handleIncomingExternalUrl(url: String) {
        if (url.isBlank()) return
        val activeSession = currentBrowser() ?: return
        val activeTab = activeSession.activeTab
        if (activeTab != null && activeTab.url.isBlank()) {
            navigateToUrl(url)
        } else {
            addTab(url)
        }
    }

    fun currentBrowser(): BrowserSession? {
        val activeId = _activeBrowserId.value
        return _browserSessions.value.firstOrNull { it.id == activeId } ?: _browserSessions.value.firstOrNull()
    }

    fun suggestedBrowserName(): String {
        val existingNames = _browserSessions.value.map { it.name }.toSet()
        var idx = _browserSessions.value.size + 1
        while ("Browser $idx" in existingNames) {
            idx++
        }
        return "Browser $idx"
    }

    fun addBrowser(rawName: String) {
        val name = rawName.trim().ifBlank { suggestedBrowserName() }
        val newBrowserId = UUID.randomUUID().toString()
        val firstTabId = UUID.randomUUID().toString()
        val orderIndex = _browserSessions.value.size

        val (initUa, initLabel, initType) = if (appSettings.value.privacyShieldEnabled) {
            val profile = UserAgentProvider.pickRandomMobileProfile()
            Triple(
                profile.userAgent,
                "${profile.osVersionLabel} • ${profile.deviceName}",
                UserAgentProvider.userAgentTypeForProfile(profile)
            )
        } else {
            Triple("", UserAgentType.DEFAULT.shortName, UserAgentType.DEFAULT)
        }
        val initSeed = kotlin.random.Random.nextLong(100_000L, 999_999_999L)

        val newSession = BrowserSession(
            id = newBrowserId,
            name = name,
            tabs = listOf(TabSession(id = firstTabId, url = "", title = "Home")),
            activeTabIndex = 0,
            userAgent = initType,
            customUserAgent = initUa,
            selectedProfileLabel = initLabel,
            identitySeed = initSeed
        )

        _browserSessions.update { it + newSession }
        _activeBrowserId.value = newBrowserId

        viewModelScope.launch(Dispatchers.IO) {
            repository.insertBrowser(
                BrowserEntity(
                    id = newBrowserId,
                    name = name,
                    orderIndex = orderIndex,
                    isActive = true,
                    activeTabIndex = 0,
                    userAgent = initType.name,
                    customUserAgent = initUa,
                    selectedProfileLabel = initLabel,
                    identitySeed = initSeed
                )
            )
            repository.setActiveBrowser(newBrowserId)
            repository.insertTab(
                TabEntity(
                    id = firstTabId,
                    browserId = newBrowserId,
                    orderIndex = 0,
                    url = "",
                    title = "Home"
                )
            )
            repository.seedDefaultPinnedLinksIfEmpty(newBrowserId)
        }
    }

    fun switchBrowser(browserId: String) {
        if (_activeBrowserId.value == browserId) return
        if (_browserSessions.value.none { it.id == browserId }) return
        _activeBrowserId.value = browserId
        viewModelScope.launch(Dispatchers.IO) {
            repository.setActiveBrowser(browserId)
            repository.seedDefaultPinnedLinksIfEmpty(browserId)
        }
    }

    fun closeBrowser(browserId: String) {
        val currentList = _browserSessions.value
        if (currentList.size <= 1) {
            // Reset single browser instead of removing the last one
            clearBrowserData()
            return
        }
        val idx = currentList.indexOfFirst { it.id == browserId }
        if (idx < 0) return

        val remaining = currentList.filterNot { it.id == browserId }
        val newActiveId = if (_activeBrowserId.value == browserId) {
            remaining.getOrNull((idx - 1).coerceAtLeast(0))?.id ?: remaining.first().id
        } else {
            _activeBrowserId.value
        }

        _browserSessions.value = remaining
        _activeBrowserId.value = newActiveId

        viewModelScope.launch(Dispatchers.Main) {
            webViewStore.deleteBrowserProfile(browserId)
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBrowser(browserId)
            repository.setActiveBrowser(newActiveId)
        }
    }

    fun addTab(initialUrl: String = "") {
        val browser = currentBrowser() ?: return
        val normalized = if (initialUrl.isBlank()) "" else UrlUtils.normalizeInputToUrl(initialUrl)
        val tabId = UUID.randomUUID().toString()
        val newTab = TabSession(
            id = tabId,
            url = normalized,
            title = if (normalized.isBlank()) "Home" else UrlUtils.extractHost(normalized).ifBlank { normalized },
            loadRequestId = if (normalized.isNotBlank()) System.nanoTime() else 0L
        )
        val newTabs = browser.tabs + newTab
        val newIndex = newTabs.lastIndex

        updateBrowserInState(browser.id) {
            it.copy(tabs = newTabs, activeTabIndex = newIndex)
        }

        viewModelScope.launch(Dispatchers.IO) {
            repository.insertTab(
                TabEntity(
                    id = tabId,
                    browserId = browser.id,
                    orderIndex = newIndex,
                    url = normalized,
                    title = newTab.title
                )
            )
            repository.updateActiveTabIndex(browser.id, newIndex)
        }
    }

    fun openInNewTab(browserId: String, url: String) {
        val normalized = UrlUtils.normalizeInputToUrl(url)
        if (normalized.isBlank()) return
        val browser = _browserSessions.value.firstOrNull { it.id == browserId } ?: return
        val tabId = UUID.randomUUID().toString()
        val newTab = TabSession(
            id = tabId,
            url = normalized,
            title = UrlUtils.extractHost(normalized).ifBlank { normalized },
            loadRequestId = System.nanoTime()
        )
        val newTabs = browser.tabs + newTab
        val newIndex = newTabs.lastIndex
        updateBrowserInState(browserId) {
            it.copy(tabs = newTabs, activeTabIndex = newIndex)
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertTab(
                TabEntity(
                    id = tabId,
                    browserId = browserId,
                    orderIndex = newIndex,
                    url = normalized,
                    title = newTab.title
                )
            )
            repository.updateActiveTabIndex(browserId, newIndex)
        }
    }

    fun switchTab(tabIndex: Int) {
        val browser = currentBrowser() ?: return
        if (tabIndex !in browser.tabs.indices || browser.activeTabIndex == tabIndex) return
        updateBrowserInState(browser.id) { it.copy(activeTabIndex = tabIndex) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateActiveTabIndex(browser.id, tabIndex)
        }
    }

    fun closeTab(tabIndex: Int) {
        val browser = currentBrowser() ?: return
        val targetTab = browser.tabs.getOrNull(tabIndex) ?: return

        if (browser.tabs.size <= 1) {
            val freshTabId = UUID.randomUUID().toString()
            val freshTab = TabSession(id = freshTabId, url = "", title = "Home")
            updateBrowserInState(browser.id) {
                it.copy(tabs = listOf(freshTab), activeTabIndex = 0)
            }
            viewModelScope.launch(Dispatchers.Main) {
                webViewStore.destroyTab(browser.id, targetTab.id)
            }
            viewModelScope.launch(Dispatchers.IO) {
                repository.deleteTab(targetTab.id)
                repository.insertTab(
                    TabEntity(
                        id = freshTabId,
                        browserId = browser.id,
                        orderIndex = 0,
                        url = "",
                        title = "Home"
                    )
                )
                repository.updateActiveTabIndex(browser.id, 0)
            }
            return
        }

        val remaining = browser.tabs.filterIndexed { index, _ -> index != tabIndex }
        val newActiveIndex = when {
            browser.activeTabIndex > tabIndex -> browser.activeTabIndex - 1
            browser.activeTabIndex >= remaining.size -> remaining.lastIndex
            else -> browser.activeTabIndex
        }.coerceAtLeast(0)

        updateBrowserInState(browser.id) {
            it.copy(tabs = remaining, activeTabIndex = newActiveIndex)
        }
        viewModelScope.launch(Dispatchers.Main) {
            webViewStore.destroyTab(browser.id, targetTab.id)
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTab(targetTab.id)
            repository.updateActiveTabIndex(browser.id, newActiveIndex)
        }
    }

    fun navigateToUrl(rawInput: String) {
        val browser = currentBrowser() ?: return
        val tab = browser.activeTab ?: return
        val normalized = UrlUtils.normalizeInputToUrl(rawInput)
        if (normalized.isBlank()) return

        val title = UrlUtils.extractHost(normalized).ifBlank { normalized }
        updateTabInState(browser.id, tab.id) {
            it.copy(
                url = normalized,
                title = title,
                isLoading = true,
                progress = 10,
                loadRequestId = System.nanoTime()
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTabUrlAndTitle(tab.id, normalized, title)
        }
    }

    fun goHome() {
        val browser = currentBrowser() ?: return
        val tab = browser.activeTab ?: return
        updateTabInState(browser.id, tab.id) {
            it.copy(
                url = "",
                title = "Home",
                isLoading = false,
                progress = 0,
                canGoBack = false,
                canGoForward = false,
                loadRequestId = 0L
            )
        }
        viewModelScope.launch(Dispatchers.Main) {
            webViewStore.destroyTab(browser.id, tab.id)
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTabUrlAndTitle(tab.id, "", "Home")
        }
    }

    fun goBack(): Boolean {
        val browser = currentBrowser() ?: return false
        val tab = browser.activeTab ?: return false
        if (tab.url.isBlank()) return false
        if (webViewStore.goBack(browser.id, tab.id)) {
            return true
        }
        // If WebView has no more back history, return to Home
        goHome()
        return true
    }

    fun goForward() {
        val browser = currentBrowser() ?: return
        val tab = browser.activeTab ?: return
        webViewStore.goForward(browser.id, tab.id)
    }

    fun reload() {
        val browser = currentBrowser() ?: return
        val tab = browser.activeTab ?: return
        if (tab.url.isNotBlank()) {
            webViewStore.reload(browser.id, tab.id)
        }
    }

    fun stopLoading() {
        val browser = currentBrowser() ?: return
        val tab = browser.activeTab ?: return
        webViewStore.stopLoading(browser.id, tab.id)
        updateTabInState(browser.id, tab.id) { it.copy(isLoading = false, progress = 100) }
    }

    fun onPageStarted(browserId: String, tabId: String, url: String) {
        updateTabInState(browserId, tabId) {
            it.copy(
                url = if (url.isNotBlank()) url else it.url,
                isLoading = true,
                progress = 15
            )
        }
    }

    fun onPageFinished(browserId: String, tabId: String, url: String, canGoBack: Boolean, canGoForward: Boolean) {
        val safeUrl = url.ifBlank { return }
        val fallbackTitle = UrlUtils.extractHost(safeUrl).ifBlank { safeUrl }
        updateTabInState(browserId, tabId) {
            it.copy(
                url = safeUrl,
                title = if (it.title == "Home" || it.title.isBlank()) fallbackTitle else it.title,
                isLoading = false,
                progress = 100,
                canGoBack = canGoBack,
                canGoForward = canGoForward
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            val currentTab = _browserSessions.value
                .firstOrNull { it.id == browserId }
                ?.tabs?.firstOrNull { it.id == tabId }
            repository.updateTabUrlAndTitle(tabId, safeUrl, currentTab?.title ?: fallbackTitle)
        }
    }

    fun onUrlChanged(browserId: String, tabId: String, url: String, canGoBack: Boolean, canGoForward: Boolean) {
        updateTabInState(browserId, tabId) {
            it.copy(
                url = if (url.isNotBlank()) url else it.url,
                canGoBack = canGoBack,
                canGoForward = canGoForward
            )
        }
    }

    fun onTitleChanged(browserId: String, tabId: String, title: String) {
        if (title.isBlank()) return
        updateTabInState(browserId, tabId) { it.copy(title = title) }
        val currentUrl = _browserSessions.value
            .firstOrNull { it.id == browserId }
            ?.tabs?.firstOrNull { it.id == tabId }?.url.orEmpty()
        if (currentUrl.isNotBlank()) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.updateTabUrlAndTitle(tabId, currentUrl, title)
            }
        }
    }

    fun onProgressChanged(browserId: String, tabId: String, progress: Int) {
        updateTabInState(browserId, tabId) {
            it.copy(progress = progress, isLoading = progress in 1..99)
        }
    }

    fun onMultiProfileStatus(supported: Boolean) {
        if (!supported && _multiProfileSupported.value) {
            _multiProfileSupported.value = false
            _events.tryEmit(BrowserActionEvent.MultiProfileUnavailable)
        }
    }

    fun setUserAgent(type: UserAgentType) {
        val browser = currentBrowser() ?: return
        val (uaString, label) = UserAgentProvider.generateUserAgent(type)
        val nextSeed = kotlin.random.Random.nextLong(100_000L, 999_999_999L)
        applyUserAgentInternal(browser.id, type, uaString, label, nextSeed)
    }

    fun setPhoneProfile(profile: PhoneVersionProfile) {
        val browser = currentBrowser() ?: return
        val mappedType = UserAgentProvider.userAgentTypeForProfile(profile)
        val label = "${profile.osVersionLabel} • ${profile.deviceName}"
        val nextSeed = kotlin.random.Random.nextLong(100_000L, 999_999_999L)
        applyUserAgentInternal(browser.id, mappedType, profile.userAgent, label, nextSeed)
    }

    fun setCustomUserAgentString(rawUa: String, label: String = "Custom UA") {
        val browser = currentBrowser() ?: return
        val cleaned = rawUa.trim()
        if (cleaned.isBlank()) {
            setUserAgent(UserAgentType.DEFAULT)
            return
        }
        val nextSeed = kotlin.random.Random.nextLong(100_000L, 999_999_999L)
        applyUserAgentInternal(browser.id, UserAgentType.CUSTOM_PHONE, cleaned, label, nextSeed)
    }

    fun randomizeDeviceIdentity() {
        val browser = currentBrowser() ?: return
        val currentSpec = PrivacyFingerprintShield.parseUaProfile(browser.customUserAgent, browser.identitySeed)
        val profile = UserAgentProvider.pickRandomMobileProfile(excludeModelCode = currentSpec.model)
        val mappedType = UserAgentProvider.userAgentTypeForProfile(profile)
        val label = "${profile.osVersionLabel} • ${profile.deviceName}"
        val newSeed = kotlin.random.Random.nextLong(100_000L, 999_999_999L)
        if (!appSettings.value.privacyShieldEnabled) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.setPrivacyShield(true)
            }
        }
        applyUserAgentInternal(
            browserId = browser.id,
            type = mappedType,
            uaString = profile.userAgent,
            label = label,
            seed = newSeed,
            forceShieldOn = true,
            customMessage = "Fake Device: $label (${PrivacyFingerprintShield.summaryForSeed(profile.userAgent, newSeed)})"
        )
    }

    private fun applyUserAgentInternal(
        browserId: String,
        type: UserAgentType,
        uaString: String,
        label: String,
        seed: Long,
        forceShieldOn: Boolean = false,
        customMessage: String? = null
    ) {
        updateBrowserInState(browserId) {
            it.copy(
                userAgent = type,
                customUserAgent = uaString,
                selectedProfileLabel = label,
                identitySeed = seed
            )
        }
        val effectiveShield = forceShieldOn || appSettings.value.privacyShieldEnabled
        webViewStore.updateUserAgentForBrowser(browserId, uaString, seed, effectiveShield)
        val activeTab = currentBrowser()?.activeTab
        if (activeTab != null && activeTab.url.isNotBlank()) {
            webViewStore.reload(browserId, activeTab.id)
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBrowserUserAgent(browserId, type.name, uaString, label, seed)
        }
        _events.tryEmit(BrowserActionEvent.Message(customMessage ?: "Device Identity: $label"))
    }

    fun togglePrivacyShield() {
        val next = !appSettings.value.privacyShieldEnabled
        viewModelScope.launch(Dispatchers.IO) {
            repository.setPrivacyShield(next)
        }
        val uaSeedMap = _browserSessions.value.associate { it.id to (it.customUserAgent to it.identitySeed) }
        webViewStore.updatePrivacyShieldForAll(next, uaSeedMap)
        val active = currentBrowser()
        if (active?.activeTab != null && active.activeTab!!.url.isNotBlank()) {
            webViewStore.reload(active.id, active.activeTab!!.id)
        }
        _events.tryEmit(
            BrowserActionEvent.Message(
                if (next) "Fake Device Shield ON" else "Fake Device Shield OFF"
            )
        )
    }

    fun toggleAutoSignup() {
        val next = !appSettings.value.autoSignupEnabled
        TelegramAutomationBus.setAutoEnabled(getApplication(), next)
        viewModelScope.launch(Dispatchers.IO) {
            repository.setAutoSignup(next)
        }
        webViewStore.updateAutoSignupForAll(next)
        _events.tryEmit(
            BrowserActionEvent.Message(
                if (next) "Auto Signup ON" else "Auto Signup OFF"
            )
        )
    }

    fun openAutomationSignupUrl(url: String) {
        if (!appSettings.value.autoSignupEnabled) return
        isFinishingChainStep = false
        val browser = currentBrowser()
        if (browser == null) {
            pendingAutomationUrl = url
            return
        }
        viewModelScope.launch {
            _clearInProgress.value = true
            clearSpecificBrowserOnly(browser.id)
            if (UserAgentProvider.isUnsupportedLegacyUa(browser.customUserAgent)) {
                rotateIdentityForAutomation(browser.id)
            }
            _clearInProgress.value = false
            navigateToUrl(url)
        }
    }

    fun notifyAutomationOtpReady() {
        if (!appSettings.value.autoSignupEnabled) return
        val browser = currentBrowser() ?: return
        val tab = browser.activeTab ?: return
        webViewStore.triggerAutoStep(browser.id, tab.id)
    }

    fun requestOtpFromBridge() {
        if (!appSettings.value.autoSignupEnabled) return
        _events.tryEmit(BrowserActionEvent.OpenTelegramVault("#@PayGoeasy_bot"))
    }

    private fun rotateIdentityForAutomation(browserId: String) {
        val currentUa = _browserSessions.value.firstOrNull { it.id == browserId }?.customUserAgent.orEmpty()
        val currentSeed = _browserSessions.value.firstOrNull { it.id == browserId }?.identitySeed ?: 101L
        val currentSpec = PrivacyFingerprintShield.parseUaProfile(currentUa, currentSeed)
        val profile = UserAgentProvider.pickRandomMobileProfile(excludeModelCode = currentSpec.model)
        val mappedType = UserAgentProvider.userAgentTypeForProfile(profile)
        val label = "${profile.osVersionLabel} • ${profile.deviceName}"
        val newSeed = kotlin.random.Random.nextLong(100_000L, 999_999_999L)
        val shieldOn = appSettings.value.privacyShieldEnabled
        updateBrowserInState(browserId) {
            it.copy(
                userAgent = mappedType,
                customUserAgent = profile.userAgent,
                selectedProfileLabel = label,
                identitySeed = newSeed
            )
        }
        webViewStore.updateUserAgentForBrowser(browserId, profile.userAgent, newSeed, shieldOn)
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBrowserUserAgent(browserId, mappedType.name, profile.userAgent, label, newSeed)
        }
    }

    fun onHumanOrErrorFromBridge(reason: String) {
        if (!appSettings.value.autoSignupEnabled || isFinishingChainStep) return
        val browser = currentBrowser() ?: return
        isFinishingChainStep = true
        val tunnelWasConnected = tunnelState.value is TunnelState.Connected
        if (tunnelWasConnected) {
            freeTunnelManager.markCurrentNodeFlagged()
            freeTunnelManager.rotateIp(
                onRotated = { node, changeCount ->
                    if (node.timezone.isNotBlank()) {
                        applyTimezoneToWebViews(node.timezone)
                    }
                    _events.tryEmit(BrowserActionEvent.Message("Rotated IP #$changeCount (${node.displayHostPort})"))
                },
                onError = {}
            )
        }
        viewModelScope.launch {
            runCatching {
                clearSpecificBrowserOnly(browser.id)
                rotateIdentityForAutomation(browser.id)
                TelegramAutomationBus.resetForNextAttempt(getApplication(), reason)
                _events.tryEmit(BrowserActionEvent.Message("$reason — rotated device & restarting loop", isError = true))
                _events.tryEmit(BrowserActionEvent.OpenTelegramVault("#@Taskl1_bot"))
            }
            isFinishingChainStep = false
        }
    }

    fun onSignupCompletedCandidateFromBridge(browserId: String) {
        if (!appSettings.value.autoSignupEnabled || isFinishingChainStep) return
        viewModelScope.launch {
            val cookies = webViewStore.readCookies(browserId, "https://www.instagram.com/")
            if (!cookies.contains("sessionid=")) return@launch
            if (isFinishingChainStep) return@launch
            isFinishingChainStep = true
            if (tunnelState.value is TunnelState.Connected) {
                freeTunnelManager.rotateIp(
                    onRotated = { node, changeCount ->
                        if (node.timezone.isNotBlank()) {
                            applyTimezoneToWebViews(node.timezone)
                        }
                        _events.tryEmit(BrowserActionEvent.Message("Next IP #$changeCount (${node.displayHostPort})"))
                    },
                    onError = {}
                )
            }
            runCatching {
                TelegramAutomationBus.saveCapturedCookies(getApplication(), cookies)
                clearSpecificBrowserOnly(browserId)
                rotateIdentityForAutomation(browserId)
                _events.tryEmit(BrowserActionEvent.Message("Cookies captured — sending to Taskl1"))
                _events.tryEmit(BrowserActionEvent.OpenTelegramVault("#@Taskl1_bot"))
            }
            isFinishingChainStep = false
        }
    }

    private suspend fun clearSpecificBrowserOnly(browserId: String) {
        runCatching {
            webViewStore.clearBrowserData(browserId)
            val freshTabId = UUID.randomUUID().toString()
            val freshTab = TabSession(id = freshTabId, url = "", title = "Home")
            updateBrowserInState(browserId) {
                it.copy(tabs = listOf(freshTab), activeTabIndex = 0)
            }
            kotlinx.coroutines.withContext(Dispatchers.IO) {
                repository.resetBrowserTabs(
                    browserId,
                    TabEntity(
                        id = freshTabId,
                        browserId = browserId,
                        orderIndex = 0,
                        url = "",
                        title = "Home"
                    )
                )
            }
        }
    }

    fun getCustomTunnelPool(): String = freeTunnelManager.getCustomPoolText()

    fun saveCustomTunnelPool(rawText: String) {
        freeTunnelManager.saveCustomPoolText(rawText)
        _events.tryEmit(
            BrowserActionEvent.Message(
                if (rawText.isBlank()) "Using built-in live IP pool" else "Custom IP pool saved"
            )
        )
    }

    fun toggleTunnel() {
        val current = tunnelState.value
        if (current is TunnelState.Connected || current is TunnelState.Connecting) {
            disconnectTunnel()
            return
        }
        if (!ProxyManager.isSupported()) {
            _events.tryEmit(BrowserActionEvent.Message("Tunnel proxy routing not supported on this WebView", isError = true))
            return
        }
        _events.tryEmit(BrowserActionEvent.Message("Finding fast live IP (no VPN needed)..."))
        freeTunnelManager.startTunnel(
            onConnected = { httpPort, node ->
                val browserId = _activeBrowserId.value
                if (node.timezone.isNotBlank()) {
                    applyTimezoneToWebViews(node.timezone)
                }
                _proxyState.value = ProxyState.Applying(browserId)
                ProxyManager.applyProxy(
                    host = "127.0.0.1",
                    port = httpPort,
                    executor = mainExecutor,
                    onApplied = {
                        _proxyState.value = ProxyState.Active(browserId)
                        val active = currentBrowser()
                        if (active?.activeTab != null && active.activeTab!!.url.isNotBlank()) {
                            webViewStore.reload(active.id, active.activeTab!!.id)
                        }
                        val countryPrefix = node.countryDisplay.takeIf { it.isNotBlank() }?.let { "$it • " }.orEmpty()
                        val tzTag = node.timezone.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
                        _events.tryEmit(
                            BrowserActionEvent.Message("IP Connected: ${countryPrefix}${node.displayHostPort} (${node.protocol.label}, ${node.latencyMs}ms)$tzTag")
                        )
                    },
                    onError = { reason ->
                        freeTunnelManager.stopTunnel()
                        _proxyState.value = ProxyState.Failed(browserId, reason)
                        _events.tryEmit(BrowserActionEvent.Message("Tunnel proxy failed: $reason", isError = true))
                    }
                )
            },
            onError = { reason ->
                _events.tryEmit(BrowserActionEvent.Message(reason, isError = true))
            }
        )
    }

    fun rotateTunnelIp() {
        freeTunnelManager.rotateIp(
            onRotated = { node, changeCount ->
                if (node.timezone.isNotBlank()) {
                    applyTimezoneToWebViews(node.timezone)
                }
                val active = currentBrowser()
                if (active?.activeTab != null && active.activeTab!!.url.isNotBlank()) {
                    webViewStore.reload(active.id, active.activeTab!!.id)
                }
                val countryPrefix = node.countryDisplay.takeIf { it.isNotBlank() }?.let { "$it • " }.orEmpty()
                val tzTag = node.timezone.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
                _events.tryEmit(
                    BrowserActionEvent.Message("New IP #$changeCount: ${countryPrefix}${node.displayHostPort} (${node.protocol.label})$tzTag")
                )
            },
            onError = { reason ->
                _events.tryEmit(BrowserActionEvent.Message(reason, isError = true))
            }
        )
    }

    private fun disconnectTunnel(silent: Boolean = false) {
        freeTunnelManager.stopTunnel()
        val settings = appSettings.value
        if (settings.proxyEnabled && settings.isProxyConfigured) {
            applyGlobalProxy(settings.proxyHost, settings.proxyPort, _activeBrowserId.value, silent = true)
            syncProxyTimezoneAsync(settings.proxyHost)
        } else {
            ProxyManager.clearProxy(mainExecutor) {
                _proxyState.value = if (ProxyManager.isSupported()) ProxyState.Disabled else ProxyState.Unsupported
            }
            syncDirectTimezoneAsync()
        }
        if (!silent) {
            _events.tryEmit(BrowserActionEvent.Message("Free IP disconnected"))
        }
    }

    private fun applyTimezoneToWebViews(timezoneId: String) {
        val uaSeedMap = _browserSessions.value.associate { it.id to (it.customUserAgent to it.identitySeed) }
        viewModelScope.launch(Dispatchers.Main) {
            webViewStore.updateTimezoneForAll(
                timezoneId = timezoneId,
                privacyShieldEnabled = appSettings.value.privacyShieldEnabled,
                uaAndSeedByBrowser = uaSeedMap
            )
        }
    }

    private fun syncDirectTimezoneAsync() {
        viewModelScope.launch(Dispatchers.IO) {
            val tz = freeTunnelManager.resolveDirectTimezone()
            if (tz.isNotBlank()) {
                applyTimezoneToWebViews(tz)
            }
        }
    }

    private fun syncProxyTimezoneAsync(host: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val tz = freeTunnelManager.resolveProxyTimezone(host)
            if (tz.isNotBlank()) {
                applyTimezoneToWebViews(tz)
            }
        }
    }

    fun clearBrowserData() {
        val browser = currentBrowser() ?: return
        if (_clearInProgress.value) return
        _clearInProgress.value = true

        viewModelScope.launch {
            runCatching {
                webViewStore.clearBrowserData(browser.id)
            }.onSuccess {
                val freshTabId = UUID.randomUUID().toString()
                val freshTab = TabSession(id = freshTabId, url = "", title = "Home")
                updateBrowserInState(browser.id) {
                    it.copy(tabs = listOf(freshTab), activeTabIndex = 0)
                }
                viewModelScope.launch(Dispatchers.IO) {
                    repository.resetBrowserTabs(
                        browser.id,
                        TabEntity(
                            id = freshTabId,
                            browserId = browser.id,
                            orderIndex = 0,
                            url = "",
                            title = "Home"
                        )
                    )
                }
                _events.tryEmit(BrowserActionEvent.Message("Browser data cleared"))
            }.onFailure {
                _events.tryEmit(BrowserActionEvent.Message("Couldn't clear browser data", isError = true))
            }
            _clearInProgress.value = false
        }
    }

    fun copyAllCookies() {
        val browser = currentBrowser() ?: return
        val tab = browser.activeTab ?: return
        if (tab.url.isBlank()) {
            _events.tryEmit(BrowserActionEvent.Message("No cookies on Home page"))
            return
        }
        viewModelScope.launch {
            val cookies = webViewStore.readCookies(browser.id, tab.url)
            if (cookies.isBlank()) {
                _events.tryEmit(BrowserActionEvent.Message("No cookies found for this site"))
            } else {
                copyToClipboard("Blast Cookies", cookies)
                _events.tryEmit(BrowserActionEvent.Message("All cookies copied to clipboard"))
            }
        }
    }

    fun copyCookieKey() {
        val browser = currentBrowser() ?: return
        val tab = browser.activeTab ?: return
        if (tab.url.isBlank()) {
            _events.tryEmit(BrowserActionEvent.Message("No cookies on Home page"))
            return
        }
        val targetKey = appSettings.value.cookieKey.ifBlank { "c_user" }
        viewModelScope.launch {
            val cookies = webViewStore.readCookies(browser.id, tab.url)
            val value = UrlUtils.extractCookieValue(cookies, targetKey)
            if (value == null) {
                _events.tryEmit(BrowserActionEvent.Message("Cookie key '$targetKey' not found", isError = true))
            } else {
                copyToClipboard(targetKey, value)
                _events.tryEmit(BrowserActionEvent.Message("Copied $value to clipboard"))
            }
        }
    }

    fun setCookieKey(rawKey: String) {
        val cleaned = rawKey.trim().ifBlank { "c_user" }
        viewModelScope.launch(Dispatchers.IO) {
            repository.setCookieKey(cleaned)
        }
        _events.tryEmit(BrowserActionEvent.Message("Cookie key set to '$cleaned'"))
    }

    fun setSaveConfig(
        fileUri: String,
        format: String,
        separator: String,
        columns: List<SaveColumnConfig>,
        removeDuplicates: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateSaveConfig(fileUri, format, separator, columns, removeDuplicates)
        }
        _events.tryEmit(BrowserActionEvent.Message("Save settings configured"))
    }

    fun resetSaveConfig() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateSaveConfig(
                fileUri = "",
                format = "txt",
                separator = "|",
                columns = defaultSaveColumns(),
                removeDuplicates = true
            )
        }
        _events.tryEmit(BrowserActionEvent.Message("Save settings reset"))
    }

    fun saveToFile() {
        val browser = currentBrowser() ?: return
        val tab = browser.activeTab ?: return
        val settings = appSettings.value

        if (!settings.isSaveConfigured) {
            _events.tryEmit(BrowserActionEvent.Message("Configure save settings first (long-press)"))
            _events.tryEmit(BrowserActionEvent.OpenSaveSettings)
            return
        }

        if (tab.url.isBlank()) {
            _events.tryEmit(BrowserActionEvent.Message("No cookies on Home page"))
            return
        }

        viewModelScope.launch {
            val cookies = webViewStore.readCookies(browser.id, tab.url)
            val keyName = settings.cookieKey.ifBlank { "c_user" }
            val keyValue = UrlUtils.extractCookieValue(cookies, keyName)

            val result = kotlinx.coroutines.withContext(Dispatchers.IO) {
                ExportManager.saveRecord(
                    context = getApplication(),
                    fileUriString = settings.saveFileUri,
                    format = settings.saveFileFormat,
                    separator = settings.saveSeparator,
                    columns = settings.saveColumns,
                    removeDuplicates = settings.saveRemoveDuplicates,
                    cookieKeyValue = keyValue,
                    allCookies = cookies
                )
            }

            when (result) {
                is ExportManager.SaveResult.Success -> {
                    val msg = if (result.replacedDuplicate) "Saved ✓ (updated existing)" else "Saved ✓"
                    _events.tryEmit(BrowserActionEvent.Message(msg))
                }
                is ExportManager.SaveResult.Error -> {
                    _events.tryEmit(BrowserActionEvent.Message(result.message, isError = true))
                }
            }
        }
    }

    fun setProxy(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            clearProxyConfig()
            return
        }
        val parsed = ProxyParser.parse(trimmed)
        if (parsed == null) {
            _events.tryEmit(BrowserActionEvent.Message("Use host:port or host:port:username:password", isError = true))
            return
        }

        val credsSaved = if (parsed.hasCredentials) {
            secureProxyStore.saveCredentials(parsed.username, parsed.password)
        } else {
            secureProxyStore.clearCredentials()
            true
        }
        if (!credsSaved) {
            _events.tryEmit(BrowserActionEvent.Message("Couldn't save proxy credentials securely", isError = true))
            return
        }

        val browserId = _activeBrowserId.value
        if (tunnelState.value !is TunnelState.Off) {
            freeTunnelManager.stopTunnel()
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProxy(parsed.host, parsed.port, parsed.hasCredentials, enabled = true)
        }
        applyGlobalProxy(parsed.host, parsed.port, browserId, silent = false)
        syncProxyTimezoneAsync(parsed.host)
    }

    fun clearProxyConfig() {
        if (tunnelState.value !is TunnelState.Off) {
            freeTunnelManager.stopTunnel()
        }
        secureProxyStore.clearCredentials()
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProxy("", 0, hasCredentials = false, enabled = false)
        }
        ProxyManager.clearProxy(mainExecutor) {
            _proxyState.value = if (ProxyManager.isSupported()) ProxyState.Disabled else ProxyState.Unsupported
        }
        syncDirectTimezoneAsync()
        _events.tryEmit(BrowserActionEvent.Message("Proxy cleared"))
    }

    fun toggleProxy() {
        val settings = appSettings.value
        if (!ProxyManager.isSupported()) {
            _proxyState.value = ProxyState.Unsupported
            _events.tryEmit(BrowserActionEvent.Message("Proxy override not supported", isError = true))
            return
        }
        if (!settings.isProxyConfigured) {
            _events.tryEmit(BrowserActionEvent.Message("Configure a proxy address first"))
            _events.tryEmit(BrowserActionEvent.OpenProxySettings)
            return
        }
        if (tunnelState.value !is TunnelState.Off) {
            freeTunnelManager.stopTunnel()
        }
        val nextEnabled = !settings.proxyEnabled
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProxyEnabled(nextEnabled)
        }
        if (nextEnabled) {
            applyGlobalProxy(settings.proxyHost, settings.proxyPort, _activeBrowserId.value, silent = false)
            syncProxyTimezoneAsync(settings.proxyHost)
        } else {
            ProxyManager.clearProxy(mainExecutor) {
                _proxyState.value = ProxyState.Disabled
                _events.tryEmit(BrowserActionEvent.Message("Proxy disabled"))
            }
            syncDirectTimezoneAsync()
        }
    }

    private fun applyGlobalProxy(host: String, port: Int, browserId: String, silent: Boolean) {
        if (!ProxyManager.isSupported()) {
            _proxyState.value = ProxyState.Unsupported
            return
        }
        _proxyState.value = ProxyState.Applying(browserId)
        ProxyManager.applyProxy(
            host = host,
            port = port,
            executor = mainExecutor,
            onApplied = {
                _proxyState.value = ProxyState.Active(browserId)
                if (!silent) {
                    _events.tryEmit(BrowserActionEvent.Message("Proxy active ($host:$port)"))
                }
            },
            onError = { reason ->
                _proxyState.value = ProxyState.Failed(browserId, reason)
                _events.tryEmit(BrowserActionEvent.Message(reason, isError = true))
            }
        )
    }

    fun handleProxyHttpAuth(handler: HttpAuthHandler): Boolean {
        val settings = appSettings.value
        if (!settings.proxyEnabled || !settings.proxyHasCredentials) return false
        val creds = secureProxyStore.loadCredentials() ?: return false
        handler.proceed(creds.username, creds.password)
        return true
    }

    fun currentProxyInputDisplay(): String {
        val settings = appSettings.value
        if (!settings.isProxyConfigured) return ""
        val base = "${settings.proxyHost}:${settings.proxyPort}"
        return if (settings.proxyHasCredentials) {
            val creds = secureProxyStore.loadCredentials()
            if (creds != null) "$base:${creds.username}:${creds.password}" else base
        } else {
            base
        }
    }

    fun notifyMessage(message: String, isError: Boolean = false) {
        _events.tryEmit(BrowserActionEvent.Message(message, isError))
    }

    private fun copyToClipboard(label: String, text: String) {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    private fun updateBrowserInState(browserId: String, transform: (BrowserSession) -> BrowserSession) {
        _browserSessions.update { list ->
            list.map { if (it.id == browserId) transform(it) else it }
        }
    }

    private fun updateTabInState(browserId: String, tabId: String, transform: (TabSession) -> TabSession) {
        updateBrowserInState(browserId) { browser ->
            browser.copy(
                tabs = browser.tabs.map { if (it.id == tabId) transform(it) else it }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        freeTunnelManager.stopTunnel()
        webViewStore.releaseAll()
    }
}
