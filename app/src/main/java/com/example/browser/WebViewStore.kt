package com.example.browser

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.os.Message
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.HttpAuthHandler
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.webkit.Profile
import androidx.webkit.ProfileStore
import androidx.webkit.ScriptHandler
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

data class WebViewCallbacks(
    val onPageStarted: (tabId: String, url: String) -> Unit,
    val onPageFinished: (tabId: String, url: String, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    val onUrlChanged: (tabId: String, url: String, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    val onTitleChanged: (tabId: String, title: String) -> Unit,
    val onProgress: (tabId: String, progress: Int) -> Unit,
    val onOpenInNewTab: (browserId: String, url: String) -> Unit,
    val onFileChooser: (callback: ValueCallback<Array<Uri>>, params: WebChromeClient.FileChooserParams) -> Boolean,
    val onProxyHttpAuth: (handler: HttpAuthHandler) -> Boolean,
    val onProxyOrNetworkError: (description: String) -> Unit,
    val onInfoMessage: (message: String) -> Unit,
    val onMultiProfileStatus: (supported: Boolean) -> Unit,
    val onRequestOtpFromTelegram: () -> Unit = {},
    val onHumanOrErrorDetected: (reason: String) -> Unit = {},
    val onSignupCompletedCandidate: (browserId: String) -> Unit = {}
)

class WebViewHolder(
    val browserId: String,
    val tabId: String,
    val webView: WebView
) {
    var lastLoadedRequestId: Long = -1L
    var lastLoadedUrl: String = ""
    var lastUserAgent: String = ""
    var lastIdentitySeed: Long = -1L
    var lastShieldEnabled: Boolean? = null
    var lastTimezone: String = ""
    var autoSignupEnabled: Boolean = false
    var fingerprintScriptHandler: ScriptHandler? = null
    var latestCallbacks: WebViewCallbacks? = null
}

class WebViewStore(private val appContext: Context) {

    private val holders = LinkedHashMap<String, WebViewHolder>()
    @Volatile
    private var activeIpTimezone: String = ""
    private val defaultDeviceUserAgent: String by lazy {
        runCatching { WebSettings.getDefaultUserAgent(appContext) }.getOrDefault(PrivacyFingerprintShield.MASKED_DEFAULT_UA)
    }
    private val realWebViewChromeVersion: String? by lazy {
        PrivacyFingerprintShield.extractChromeVersion(defaultDeviceUserAgent)
    }

    private fun key(browserId: String, tabId: String) = "$browserId:$tabId"

    fun isMultiProfileSupported(): Boolean =
        WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)

    private fun getOrCreateProfile(browserId: String): Profile? {
        if (!isMultiProfileSupported()) return null
        return runCatching {
            ProfileStore.getInstance().getOrCreateProfile("profile_$browserId")
        }.getOrNull()
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun getOrCreateWebView(
        context: Context,
        browserId: String,
        tabId: String,
        customUserAgent: String,
        identitySeed: Long,
        privacyShieldEnabled: Boolean,
        autoSignupEnabled: Boolean = false,
        callbacks: WebViewCallbacks
    ): WebViewHolder {
        val k = key(browserId, tabId)
        val existing = holders[k]
        if (existing != null) {
            val autoChanged = existing.autoSignupEnabled != autoSignupEnabled
            existing.autoSignupEnabled = autoSignupEnabled
            existing.latestCallbacks = callbacks
            applyIdentityAndShield(existing, customUserAgent, identitySeed, privacyShieldEnabled)
            attachClients(existing.webView, browserId, tabId, privacyShieldEnabled, callbacks)
            if (autoChanged && InstagramAutoSignupHelper.isInstagramUrl(existing.webView.url)) {
                val script = if (autoSignupEnabled) {
                    InstagramAutoSignupHelper.buildInstallScript(true)
                } else {
                    InstagramAutoSignupHelper.buildToggleFlagScript(false)
                }
                existing.webView.evaluateJavascript(script, null)
            }
            return existing
        }

        val webView = WebView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                setSupportMultipleWindows(true)
                javaScriptCanOpenWindowsAutomatically = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = false
                allowContentAccess = false
                @Suppress("DEPRECATION")
                allowFileAccessFromFileURLs = false
                @Suppress("DEPRECATION")
                allowUniversalAccessFromFileURLs = false
                setGeolocationEnabled(false)
                @Suppress("DEPRECATION")
                saveFormData = false
            }
        }

        val multiProfileSupported = isMultiProfileSupported()
        callbacks.onMultiProfileStatus(multiProfileSupported)
        if (multiProfileSupported) {
            runCatching {
                WebViewCompat.setProfile(webView, "profile_$browserId")
            }
        }

        val cookieManager = getCookieManagerForBrowser(browserId)
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        val holder = WebViewHolder(browserId, tabId, webView).apply {
            this.autoSignupEnabled = autoSignupEnabled
            this.latestCallbacks = callbacks
        }
        webView.addJavascriptInterface(BlastAutoJsBridge(appContext, holder), "BlastAutoBridge")
        applyIdentityAndShield(holder, customUserAgent, identitySeed, privacyShieldEnabled)
        attachClients(webView, browserId, tabId, privacyShieldEnabled, callbacks)
        holders[k] = holder
        return holder
    }

    private class BlastAutoJsBridge(
        private val appContext: Context,
        private val holder: WebViewHolder
    ) {
        @JavascriptInterface
        fun getStateJson(): String {
            if (!holder.autoSignupEnabled) {
                return "{\"autoEnabled\":false,\"phase\":\"IDLE\",\"igEmail\":\"\",\"igUser\":\"\",\"igOtp\":\"\",\"igLastFilledOtp\":\"\"}"
            }
            return TelegramAutomationBus.snapshot().toJsonString()
        }

        @JavascriptInterface
        fun requestOtp(): Boolean {
            if (!holder.autoSignupEnabled) return false
            val started = TelegramAutomationBus.requestOtp(appContext)
            if (started) {
                holder.webView.post {
                    holder.latestCallbacks?.onRequestOtpFromTelegram?.invoke()
                }
            }
            return started
        }

        @JavascriptInterface
        fun markOtpFilled(otp: String) {
            if (!holder.autoSignupEnabled) return
            TelegramAutomationBus.markOtpFilled(appContext, otp)
        }

        @JavascriptInterface
        fun onHumanVerificationOrError(reason: String) {
            if (!holder.autoSignupEnabled) return
            holder.webView.post {
                holder.latestCallbacks?.onHumanOrErrorDetected?.invoke(reason)
            }
        }

        @JavascriptInterface
        fun onSignupCompletedCandidate() {
            if (!holder.autoSignupEnabled) return
            holder.webView.post {
                holder.latestCallbacks?.onSignupCompletedCandidate?.invoke(holder.browserId)
            }
        }
    }

    fun applyIdentityAndShield(
        holder: WebViewHolder,
        customUserAgent: String,
        identitySeed: Long,
        privacyShieldEnabled: Boolean
    ) {
        val rawTargetUa = when {
            customUserAgent.isNotBlank() -> customUserAgent
            privacyShieldEnabled -> PrivacyFingerprintShield.MASKED_DEFAULT_UA
            else -> defaultDeviceUserAgent
        }
        val targetUa = if (privacyShieldEnabled) {
            PrivacyFingerprintShield.alignUaWithWebViewEngine(rawTargetUa, realWebViewChromeVersion)
        } else {
            rawTargetUa
        }

        val settings = holder.webView.settings
        val targetTimezone = activeIpTimezone
        val uaChanged = holder.lastUserAgent != targetUa
        val seedChanged = holder.lastIdentitySeed != identitySeed
        val shieldChanged = holder.lastShieldEnabled != privacyShieldEnabled
        val tzChanged = holder.lastTimezone != targetTimezone

        if (uaChanged || seedChanged || shieldChanged || tzChanged) {
            settings.userAgentString = targetUa
            holder.lastUserAgent = targetUa
            holder.lastIdentitySeed = identitySeed
            holder.lastShieldEnabled = privacyShieldEnabled
            holder.lastTimezone = targetTimezone

            settings.setGeolocationEnabled(!privacyShieldEnabled)
            settings.allowFileAccess = !privacyShieldEnabled
            settings.allowContentAccess = !privacyShieldEnabled

            if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
                runCatching {
                    WebSettingsCompat.setRequestedWithHeaderOriginAllowList(settings, emptySet())
                }
            }

            if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ENABLE)) {
                runCatching {
                    WebSettingsCompat.setSafeBrowsingEnabled(settings, !privacyShieldEnabled)
                }
            }

            if (privacyShieldEnabled && WebViewFeature.isFeatureSupported(WebViewFeature.USER_AGENT_METADATA)) {
                runCatching {
                    WebSettingsCompat.setUserAgentMetadata(
                        settings,
                        PrivacyFingerprintShield.buildUserAgentMetadata(targetUa, identitySeed)
                    )
                }
            }

            // Re-register document-start JS anti-fingerprinting & fake hardware hook
            runCatching { holder.fingerprintScriptHandler?.remove() }
            holder.fingerprintScriptHandler = null
            if (privacyShieldEnabled && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                runCatching {
                    holder.fingerprintScriptHandler = WebViewCompat.addDocumentStartJavaScript(
                        holder.webView,
                        PrivacyFingerprintShield.buildDocumentStartScript(targetUa, identitySeed, targetTimezone),
                        setOf("*")
                    )
                }
            }
        }
    }

    fun updateUserAgentForBrowser(
        browserId: String,
        customUserAgent: String,
        identitySeed: Long,
        privacyShieldEnabled: Boolean
    ) {
        holders.values
            .filter { it.browserId == browserId }
            .forEach { applyIdentityAndShield(it, customUserAgent, identitySeed, privacyShieldEnabled) }
    }

    fun updatePrivacyShieldForAll(
        privacyShieldEnabled: Boolean,
        uaAndSeedByBrowser: Map<String, Pair<String, Long>>
    ) {
        holders.values.forEach { holder ->
            val pair = uaAndSeedByBrowser[holder.browserId] ?: ("" to 101L)
            applyIdentityAndShield(holder, pair.first, pair.second, privacyShieldEnabled)
        }
    }

    fun updateTimezoneForAll(
        timezoneId: String,
        privacyShieldEnabled: Boolean,
        uaAndSeedByBrowser: Map<String, Pair<String, Long>>
    ) {
        activeIpTimezone = timezoneId.trim()
        holders.values.forEach { holder ->
            val pair = uaAndSeedByBrowser[holder.browserId] ?: ("" to 101L)
            applyIdentityAndShield(holder, pair.first, pair.second, privacyShieldEnabled)
        }
    }

    fun updateAutoSignupForAll(enabled: Boolean) {
        holders.values.forEach { holder ->
            holder.autoSignupEnabled = enabled
            val currentUrl = holder.webView.url
            if (InstagramAutoSignupHelper.isInstagramUrl(currentUrl)) {
                val script = if (enabled) {
                    InstagramAutoSignupHelper.buildInstallScript(true)
                } else {
                    InstagramAutoSignupHelper.buildToggleFlagScript(false)
                }
                holder.webView.evaluateJavascript(script, null)
            }
        }
    }

    fun triggerAutoStep(browserId: String, tabId: String) {
        val holder = holders[key(browserId, tabId)] ?: return
        if (!holder.autoSignupEnabled) return
        holder.webView.post {
            holder.webView.evaluateJavascript(
                "if (typeof window.__blastRunAutoStep === 'function') { window.__blastRunAutoStep(); }",
                null
            )
        }
    }

    private fun attachClients(
        webView: WebView,
        browserId: String,
        tabId: String,
        privacyShieldEnabled: Boolean,
        callbacks: WebViewCallbacks
    ) {
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString().orEmpty()
                return when (val result = UrlUtils.handleNavigationUrl(webView.context, url)) {
                    is UrlUtils.UrlInterceptResult.AllowWebView -> false
                    is UrlUtils.UrlInterceptResult.LoadFallbackUrl -> {
                        view?.loadUrl(result.url)
                        true
                    }
                    is UrlUtils.UrlInterceptResult.HandledExternally -> true
                    is UrlUtils.UrlInterceptResult.Blocked -> {
                        callbacks.onInfoMessage(result.reason)
                        true
                    }
                }
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                val safeUrl = url.orEmpty()
                callbacks.onPageStarted(tabId, safeUrl)
                callbacks.onUrlChanged(
                    tabId,
                    safeUrl,
                    view?.canGoBack() ?: false,
                    view?.canGoForward() ?: false
                )
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val safeUrl = url.orEmpty()
                getCookieManagerForBrowser(browserId).flush()
                val holder = holders[key(browserId, tabId)]
                if (view != null && holder?.autoSignupEnabled == true && InstagramAutoSignupHelper.isInstagramUrl(safeUrl)) {
                    view.evaluateJavascript(InstagramAutoSignupHelper.buildInstallScript(true), null)
                }
                callbacks.onPageFinished(
                    tabId,
                    safeUrl,
                    view?.canGoBack() ?: false,
                    view?.canGoForward() ?: false
                )
            }

            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                val safeUrl = url.orEmpty()
                val holder = holders[key(browserId, tabId)]
                if (view != null && holder?.autoSignupEnabled == true && InstagramAutoSignupHelper.isInstagramUrl(safeUrl)) {
                    view.evaluateJavascript(InstagramAutoSignupHelper.buildInstallScript(true), null)
                }
                callbacks.onUrlChanged(
                    tabId,
                    safeUrl,
                    view?.canGoBack() ?: false,
                    view?.canGoForward() ?: false
                )
            }

            override fun onReceivedHttpAuthRequest(
                view: WebView?,
                handler: HttpAuthHandler?,
                host: String?,
                realm: String?
            ) {
                if (handler != null && callbacks.onProxyHttpAuth(handler)) {
                    return
                }
                super.onReceivedHttpAuthRequest(view, handler, host, realm)
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    val desc = error?.description?.toString().orEmpty()
                    if (desc.contains("PROXY", ignoreCase = true) ||
                        desc.contains("TUNNEL", ignoreCase = true) ||
                        desc.contains("ERR_CONNECTION", ignoreCase = true)
                    ) {
                        callbacks.onProxyOrNetworkError("Connection or proxy failure ($desc)")
                    }
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                callbacks.onProgress(tabId, newProgress)
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) {
                    callbacks.onTitleChanged(tabId, title)
                }
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                // Never expose physical GPS location to websites
                callback?.invoke(origin, false, false)
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
                if (privacyShieldEnabled) {
                    // Block camera, microphone, protected media ID, and sensor access
                    request?.deny()
                } else {
                    super.onPermissionRequest(request)
                }
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                if (filePathCallback == null || fileChooserParams == null) return false
                return callbacks.onFileChooser(filePathCallback, fileChooserParams)
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                val probe = WebView(appContext)
                probe.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(v: WebView?, req: WebResourceRequest?): Boolean {
                        val targetUrl = req?.url?.toString().orEmpty()
                        if (targetUrl.isNotBlank()) {
                            callbacks.onOpenInNewTab(browserId, targetUrl)
                        }
                        probe.destroy()
                        return true
                    }
                }
                transport.webView = probe
                resultMsg.sendToTarget()
                return true
            }
        }

        webView.setDownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
            runCatching {
                val request = DownloadManager.Request(Uri.parse(url)).apply {
                    val fileName = URLUtil.guessFileName(url, contentDisposition, mimetype)
                    setTitle(fileName)
                    setDescription("Downloading file...")
                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    addRequestHeader("User-Agent", userAgent)
                    val cookies = getCookieManagerForBrowser(browserId).getCookie(url)
                    if (!cookies.isNullOrBlank()) {
                        addRequestHeader("Cookie", cookies)
                    }
                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                }
                val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                dm.enqueue(request)
                callbacks.onInfoMessage("Download started")
            }.onFailure {
                callbacks.onInfoMessage("Download failed")
            }
        }
    }

    fun getCookieManagerForBrowser(browserId: String): CookieManager {
        val profile = getOrCreateProfile(browserId)
        return profile?.cookieManager ?: CookieManager.getInstance()
    }

    suspend fun readCookies(browserId: String, url: String): String = withContext(Dispatchers.Main) {
        if (url.isBlank()) return@withContext ""
        runCatching {
            val cm = getCookieManagerForBrowser(browserId)
            cm.flush()
            cm.getCookie(url).orEmpty()
        }.getOrDefault("")
    }

    fun goBack(browserId: String, tabId: String): Boolean {
        val wv = holders[key(browserId, tabId)]?.webView ?: return false
        if (wv.canGoBack()) {
            wv.goBack()
            return true
        }
        return false
    }

    fun goForward(browserId: String, tabId: String): Boolean {
        val wv = holders[key(browserId, tabId)]?.webView ?: return false
        if (wv.canGoForward()) {
            wv.goForward()
            return true
        }
        return false
    }

    fun reload(browserId: String, tabId: String) {
        holders[key(browserId, tabId)]?.webView?.reload()
    }

    fun stopLoading(browserId: String, tabId: String) {
        holders[key(browserId, tabId)]?.webView?.stopLoading()
    }

    fun destroyTab(browserId: String, tabId: String) {
        val holder = holders.remove(key(browserId, tabId)) ?: return
        runCatching { holder.fingerprintScriptHandler?.remove() }
        holder.webView.stopLoading()
        holder.webView.destroy()
    }

    suspend fun clearBrowserData(browserId: String): Boolean = withContext(Dispatchers.Main) {
        val browserHolders = holders.entries.filter { it.value.browserId == browserId }
        browserHolders.forEach { (k, holder) ->
            runCatching { holder.fingerprintScriptHandler?.remove() }
            holder.webView.stopLoading()
            holder.webView.clearCache(true)
            holder.webView.clearHistory()
            holder.webView.clearFormData()
            holder.webView.destroy()
            holders.remove(k)
        }

        val cm = getCookieManagerForBrowser(browserId)
        suspendCancellableCoroutine { cont ->
            cm.removeAllCookies {
                cm.flush()
                runCatching {
                    val profile = getOrCreateProfile(browserId)
                    (profile?.webStorage ?: WebStorage.getInstance()).deleteAllData()
                }
                if (cont.isActive) cont.resume(true)
            }
        }
    }

    fun deleteBrowserProfile(browserId: String) {
        val browserHolders = holders.entries.filter { it.value.browserId == browserId }
        browserHolders.forEach { (k, holder) ->
            runCatching { holder.fingerprintScriptHandler?.remove() }
            holder.webView.stopLoading()
            holder.webView.destroy()
            holders.remove(k)
        }
        if (isMultiProfileSupported()) {
            runCatching {
                ProfileStore.getInstance().deleteProfile("profile_$browserId")
            }
        }
    }

    fun releaseAll() {
        holders.values.forEach { holder ->
            runCatching { holder.fingerprintScriptHandler?.remove() }
            holder.webView.stopLoading()
            holder.webView.destroy()
        }
        holders.clear()
    }
}
