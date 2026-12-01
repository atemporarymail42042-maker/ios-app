package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.browser.AutomationBridgeState
import com.example.browser.AutomationPhase
import com.example.browser.TelegramAutomationScript
import com.example.browser.TelegramBridgeClient
import com.example.browser.UrlUtils
import com.example.ui.theme.BlastBrowserTheme
import com.example.ui.theme.BlastEmeraldBright
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

class TelegramActivity : ComponentActivity() {

    private var telegramWebView: WebView? = null
    private val pendingTargetHash = mutableStateOf("")
    private val intentTriggerCounter = mutableIntStateOf(0)
    private val bridgeState = mutableStateOf(AutomationBridgeState())
    private val logEntries = mutableStateListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ensureIsolatedDataDirectory()
        extractIntentTarget(intent)
        bridgeState.value = TelegramBridgeClient.getState(this)

        setContent {
            LaunchedEffect(Unit) {
                while (true) {
                    val latest = TelegramBridgeClient.getState(this@TelegramActivity)
                    if (latest != bridgeState.value) {
                        bridgeState.value = latest
                        pushStateToWebView()
                    }
                    delay(1000L)
                }
            }

            BlastBrowserTheme {
                TelegramVaultScreen()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractIntentTarget(intent)
        bridgeState.value = TelegramBridgeClient.getState(this)
        pushStateToWebView()
    }

    override fun onResume() {
        super.onResume()
        bridgeState.value = TelegramBridgeClient.getState(this)
        pushStateToWebView()
    }

    override fun onPause() {
        super.onPause()
        runCatching { CookieManager.getInstance().flush() }
    }

    override fun onDestroy() {
        telegramWebView?.apply {
            stopLoading()
            loadUrl("about:blank")
            destroy()
        }
        telegramWebView = null
        super.onDestroy()
    }

    private fun ensureIsolatedDataDirectory() {
        if (suffixConfigured) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                WebView.setDataDirectorySuffix("telegram_vault")
            }
        }
        suffixConfigured = true
    }

    private fun extractIntentTarget(intent: Intent?) {
        val hash = intent?.getStringExtra(EXTRA_TARGET_HASH).orEmpty().trim()
        if (hash.isNotBlank()) {
            pendingTargetHash.value = if (hash.startsWith("#")) hash else "#$hash"
            intentTriggerCounter.intValue += 1
        }
    }

    private fun appendLog(msg: String, level: String = "INFO") {
        val line = "[$level] $msg"
        runOnUiThread {
            if (logEntries.size > 100) {
                logEntries.removeAt(0)
            }
            logEntries.add(line)
        }
    }

    private fun pushStateToWebView() {
        val wv = telegramWebView ?: return
        val json = bridgeState.value.toJsonString()
        val quoted = JSONObject.quote(json)
        wv.post {
            wv.evaluateJavascript(
                "if (typeof window.__tgSyncBridgeState === 'function') { window.__tgSyncBridgeState($quoted); }",
                null
            )
        }
    }

    private fun switchBackToMainBrowser(
        action: String = MainActivity.ACTION_RETURN_FROM_TELEGRAM,
        signupUrl: String? = null
    ) {
        runCatching { CookieManager.getInstance().flush() }
        val intent = Intent(this, MainActivity::class.java).apply {
            this.action = action
            if (!signupUrl.isNullOrBlank()) {
                putExtra(MainActivity.EXTRA_AUTOMATION_URL, signupUrl)
            }
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createIsolatedTelegramWebView(
        context: Context,
        onPageProgress: (Int) -> Unit,
        onShowFileChooser: (ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams) -> Boolean
    ): WebView {
        val existing = telegramWebView
        if (existing != null) return existing

        val wv = WebView(context).apply {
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
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = true
                allowContentAccess = true
            }
        }

        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(wv, true)

        wv.addJavascriptInterface(TelegramJsBridge(), "AndroidTgBridge")

        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString().orEmpty()
                return when (val res = UrlUtils.handleNavigationUrl(context, url)) {
                    is UrlUtils.UrlInterceptResult.AllowWebView -> false
                    is UrlUtils.UrlInterceptResult.LoadFallbackUrl -> {
                        view?.loadUrl(res.url)
                        true
                    }
                    is UrlUtils.UrlInterceptResult.HandledExternally -> true
                    is UrlUtils.UrlInterceptResult.Blocked -> true
                }
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                onPageProgress(15)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                onPageProgress(100)
                runCatching { CookieManager.getInstance().flush() }
                if (url != null && url.contains("web.telegram.org")) {
                    val latest = TelegramBridgeClient.getState(this@TelegramActivity)
                    bridgeState.value = latest
                    view?.evaluateJavascript(
                        TelegramAutomationScript.buildInstallScript(latest.toJsonString()),
                        null
                    )
                }
            }
        }

        wv.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                onPageProgress(newProgress)
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                if (filePathCallback == null || fileChooserParams == null) return false
                return onShowFileChooser(filePathCallback, fileChooserParams)
            }
        }

        val initialHash = pendingTargetHash.value
        val startUrl = if (initialHash.isNotBlank()) {
            "$TELEGRAM_BASE_URL$initialHash"
        } else {
            TELEGRAM_BASE_URL
        }
        pendingTargetHash.value = ""
        wv.loadUrl(startUrl)
        telegramWebView = wv
        return wv
    }

    private inner class TelegramJsBridge {
        @JavascriptInterface
        fun getStateJson(): String {
            val latest = TelegramBridgeClient.getState(this@TelegramActivity)
            bridgeState.value = latest
            return latest.toJsonString()
        }

        @JavascriptInterface
        fun logEvent(msg: String, level: String) {
            appendLog(msg, level)
        }

        @JavascriptInterface
        fun onUsernameCaptured(username: String) {
            val next = TelegramBridgeClient.saveUsername(this@TelegramActivity, username)
            bridgeState.value = next
            appendLog("Username captured: $username", "SUCCESS")
        }

        @JavascriptInterface
        fun onEmailCaptured(email: String, blockedOtpsJson: String) {
            val next = TelegramBridgeClient.saveEmail(this@TelegramActivity, email, blockedOtpsJson)
            bridgeState.value = next
            appendLog("Email captured: $email -> Opening Instagram signup", "SUCCESS")
            runOnUiThread {
                switchBackToMainBrowser(
                    action = MainActivity.ACTION_AUTOMATION_SIGNUP,
                    signupUrl = INSTAGRAM_SIGNUP_URL
                )
            }
        }

        @JavascriptInterface
        fun updateBlockedOtps(blockedOtpsJson: String) {
            val next = TelegramBridgeClient.updateBlockedOtps(this@TelegramActivity, blockedOtpsJson)
            bridgeState.value = next
        }

        @JavascriptInterface
        fun onOtpCaptured(otp: String, blockedOtpsJson: String) {
            val next = TelegramBridgeClient.saveOtp(this@TelegramActivity, otp, blockedOtpsJson)
            bridgeState.value = next
            appendLog("OTP captured: $otp -> Returning to Instagram", "SUCCESS")
            runOnUiThread {
                switchBackToMainBrowser(action = MainActivity.ACTION_AUTOMATION_OTP_READY)
            }
        }

        @JavascriptInterface
        fun onCookiesConfirmed() {
            val next = TelegramBridgeClient.confirmCookiesSent(this@TelegramActivity)
            bridgeState.value = next
            appendLog("Cookies confirmed! Restarting cycle...", "SUCCESS")
        }
    }

    @Composable
    private fun TelegramVaultScreen() {
        val state = bridgeState.value
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        var progress by remember { mutableIntStateOf(0) }
        var showLogs by remember { mutableStateOf(false) }
        var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

        val fileChooserLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetMultipleContents()
        ) { uris ->
            pendingFileCallback?.onReceiveValue(if (uris.isEmpty()) null else uris.toTypedArray())
            pendingFileCallback = null
        }

        // Intent target triggers below sync cleanly with the top-level license & bridge loop

        // Navigate to target bot chat when launched via MainActivity automation intent
        val triggerCount = intentTriggerCounter.intValue
        LaunchedEffect(triggerCount) {
            val hash = pendingTargetHash.value
            val wv = telegramWebView
            if (hash.isNotBlank() && wv != null) {
                pendingTargetHash.value = ""
                val latest = TelegramBridgeClient.getState(this@TelegramActivity)
                bridgeState.value = latest
                val quotedState = JSONObject.quote(latest.toJsonString())
                wv.evaluateJavascript(
                    """
                    (function() {
                      if (typeof window.__tgSyncBridgeState === 'function') {
                        window.__tgSyncBridgeState($quotedState);
                      } else if (typeof window.__tgCheckAndDispatch === 'function') {
                        setTimeout(function() { window.__tgCheckAndDispatch(); }, 400);
                      }
                    })();
                    """.trimIndent(),
                    null
                )
            }
        }

        BackHandler {
            val wv = telegramWebView
            if (wv != null && wv.canGoBack()) {
                wv.goBack()
            } else {
                switchBackToMainBrowser()
            }
        }

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { switchBackToMainBrowser() },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tg_back_to_browser_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to Main Browser"
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = BlastEmeraldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Telegram Vault",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Isolated • Direct IP • Protected from Clear",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            val pillLabel = when {
                                !state.autoEnabled -> "Auto OFF"
                                state.phase == AutomationPhase.RUNNING_TASKL1 -> "Taskl1..."
                                state.phase == AutomationPhase.RUNNING_PAYGO -> "PayGo..."
                                state.phase == AutomationPhase.IG_SIGNUP -> "IG Active"
                                state.phase == AutomationPhase.NEED_OTP -> "Get OTP..."
                                state.phase == AutomationPhase.OTP_READY -> "OTP Ready"
                                state.phase == AutomationPhase.SEND_COOKIES -> "Sending..."
                                else -> "Chain Start"
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (state.autoEnabled) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (state.autoEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    }
                                ),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        val latest = TelegramBridgeClient.getState(this@TelegramActivity)
                                        bridgeState.value = latest
                                        if (!latest.autoEnabled) {
                                            scope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar("Turn ON 'Auto' in Main Browser first")
                                            }
                                        } else {
                                            val started = TelegramBridgeClient.startChain(this@TelegramActivity)
                                            bridgeState.value = started
                                            appendLog("Chain Start pressed", "SUCCESS")
                                            val quoted = JSONObject.quote(started.toJsonString())
                                            telegramWebView?.evaluateJavascript(
                                                "if (typeof window.__tgSyncBridgeState === 'function') { window.__tgSyncBridgeState($quoted); } if (typeof window.__tgForceStartChain === 'function') { window.__tgForceStartChain(); }",
                                                null
                                            )
                                        }
                                    }
                                    .testTag("tg_chain_start_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = pillLabel,
                                        tint = if (state.autoEnabled) BlastEmeraldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = pillLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (state.autoEnabled) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }

                            IconButton(
                                onClick = { telegramWebView?.reload() },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tg_reload_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reload Telegram"
                                )
                            }

                            IconButton(
                                onClick = { showLogs = !showLogs },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tg_logs_toggle_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Terminal,
                                    contentDescription = "Toggle automation logs",
                                    tint = if (showLogs) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (progress in 1..99) {
                            LinearProgressIndicator(
                                progress = { progress / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("telegram_webview"),
                        factory = { ctx ->
                            FrameLayout(ctx).also { container ->
                                val wv = createIsolatedTelegramWebView(
                                    context = ctx,
                                    onPageProgress = { progress = it },
                                    onShowFileChooser = { callback, params ->
                                        pendingFileCallback?.onReceiveValue(null)
                                        pendingFileCallback = callback
                                        val accept = params.acceptTypes.firstOrNull { it.isNotBlank() } ?: "*/*"
                                        fileChooserLauncher.launch(accept)
                                        true
                                    }
                                )
                                (wv.parent as? FrameLayout)?.removeView(wv)
                                container.addView(wv)
                            }
                        }
                    )
                }

                AnimatedVisibility(visible = showLogs) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                if (state.autoEnabled) BlastEmeraldBright else MaterialTheme.colorScheme.outline,
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Automation Logs (${if (state.autoEnabled) "Auto ON" else "Auto OFF"})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Clear",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable { logEntries.clear() }
                                        .padding(4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(logEntries) { entry ->
                                    Text(
                                        text = entry,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val TELEGRAM_BASE_URL = "https://web.telegram.org/k/"
        const val INSTAGRAM_SIGNUP_URL = "https://www.instagram.com/accounts/signup/phone"
        const val EXTRA_TARGET_HASH = "extra_target_hash"

        @Volatile
        private var suffixConfigured = false

        fun createIntent(context: Context, targetHash: String = ""): Intent {
            return Intent(context, TelegramActivity::class.java).apply {
                if (targetHash.isNotBlank()) {
                    putExtra(EXTRA_TARGET_HASH, targetHash)
                }
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
        }
    }
}
