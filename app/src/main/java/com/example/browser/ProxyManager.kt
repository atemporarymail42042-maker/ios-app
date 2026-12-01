package com.example.browser

import androidx.webkit.ProxyConfig
import androidx.webkit.ProxyController
import androidx.webkit.WebViewFeature
import com.example.data.model.ProxySettings
import java.util.concurrent.Executor

object ProxyParser {

    fun parse(rawInput: String): ProxySettings? {
        var cleaned = rawInput.trim()
        if (cleaned.isEmpty()) return null

        // Strip optional scheme prefixes
        val lower = cleaned.lowercase()
        when {
            lower.startsWith("http://") -> cleaned = cleaned.substring(7)
            lower.startsWith("https://") -> cleaned = cleaned.substring(8)
            lower.startsWith("socks5://") -> cleaned = cleaned.substring(9)
            lower.startsWith("socks://") -> cleaned = cleaned.substring(8)
        }
        cleaned = cleaned.trimEnd('/')

        val parts = cleaned.split(':')
        if (parts.size != 2 && parts.size != 4) return null

        val host = parts[0].trim()
        val port = parts[1].trim().toIntOrNull() ?: return null
        if (!isValidProxyHost(host) || port !in 1..65535) return null

        return if (parts.size == 4) {
            ProxySettings(
                host = host,
                port = port,
                username = parts[2].trim(),
                password = parts[3].trim()
            )
        } else {
            ProxySettings(host = host, port = port)
        }
    }

    fun isValidProxyHost(host: String): Boolean {
        if (host.isBlank() || host.length > 253) return false
        if (host.any { it.isWhitespace() || it == '/' || it == '@' }) return false
        return true
    }
}

object ProxyManager {

    fun isSupported(): Boolean = WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)

    fun applyProxy(
        host: String,
        port: Int,
        executor: Executor,
        onApplied: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isSupported()) {
            onError("Proxy override not supported")
            return
        }
        if (host.isBlank() || port !in 1..65535) {
            onError("Configure a proxy address first")
            return
        }
        runCatching {
            val proxyUrl = "$host:$port"
            val config = ProxyConfig.Builder()
                .addProxyRule(proxyUrl)
                .build()
            ProxyController.getInstance().setProxyOverride(config, executor) {
                onApplied()
            }
        }.onFailure { err ->
            onError(err.message ?: "Couldn't apply the proxy")
        }
    }

    fun clearProxy(
        executor: Executor,
        onCleared: () -> Unit
    ) {
        if (!isSupported()) {
            onCleared()
            return
        }
        runCatching {
            ProxyController.getInstance().clearProxyOverride(executor) {
                onCleared()
            }
        }.onFailure {
            onCleared()
        }
    }
}
