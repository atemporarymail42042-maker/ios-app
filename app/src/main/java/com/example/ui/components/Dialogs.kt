package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MonoFontFamily

@Composable
fun AddBrowserDialog(
    suggestedName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(suggestedName) { mutableStateOf(suggestedName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New browser") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Name this browser. It gets its own tabs and user agent, separate from other browsers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Browser name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_browser_name_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                modifier = Modifier.testTag("confirm_add_browser_button")
            ) {
                Text("Add browser")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CloseBrowserDialog(
    browserName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Close $browserName") },
        text = {
            Text("This browser and its tab will be closed.")
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("confirm_close_browser_button")
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ClearDataDialog(
    browserName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear Data for $browserName") },
        text = {
            Text("All cookies, cache, web storage, and tabs for $browserName will be cleared.")
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("confirm_clear_data_button")
            ) {
                Text("Clear Data")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CookieKeyDialog(
    currentKey: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var keyInput by remember(currentKey) { mutableStateOf(currentKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cookie Key") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter the cookie name to extract (e.g. c_user, xs, datr, sessionid).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text("Cookie key") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cookie_key_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(keyInput) },
                modifier = Modifier.testTag("confirm_cookie_key_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ProxySettingsDialog(
    currentProxy: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onClearProxy: () -> Unit
) {
    var proxyInput by remember(currentProxy) { mutableStateOf(currentProxy) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Proxy Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Routes browser traffic through a proxy. Tap the Proxy button in the bottom menu to toggle on/off.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = proxyInput,
                    onValueChange = { proxyInput = it },
                    label = { Text("Proxy address") },
                    placeholder = { Text("ip:port  or  ip:port:user:pass") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("proxy_address_input")
                )
                Text(
                    text = "Saved credentials are encrypted via Android KeyStore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(proxyInput) },
                modifier = Modifier.testTag("save_proxy_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            if (currentProxy.isNotBlank()) {
                TextButton(
                    onClick = onClearProxy,
                    modifier = Modifier.testTag("clear_proxy_button")
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            }
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun MultiProfileUnavailableDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("⚠ Isolated Profiles Unavailable") },
        text = {
            Text(
                "This device's WebView does not support isolated browser profiles. Update Android System WebView from Google Play Store to enable this feature."
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}

@Composable
fun PrivacyShieldDialog(
    enabled: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (enabled) "Fake Device Shield: ON" else "Fake Device Shield: OFF")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Replaces your real phone hardware and software with realistic fake device specs so websites never see your original phone:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• Spoofs phone model, brand, OS & Client Hints\n" +
                        "• Reports realistic fake GPU (Adreno / Mali / Apple)\n" +
                        "• Spoofs CPU cores, RAM, screen size & battery\n" +
                        "• Randomizes Canvas, Audio & Media device IDs\n" +
                        "• Blocks WebRTC real IP leaks, GPS, File & Telemetry\n" +
                        "• Tap 'New Device' anytime for a brand-new identity",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onToggle()
                    onDismiss()
                },
                modifier = Modifier.testTag("toggle_privacy_shield_confirm_button")
            ) {
                Text(if (enabled) "Turn OFF" else "Turn ON")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun TunnelStatusDialog(
    tunnelState: com.example.browser.TunnelState,
    customPoolText: String,
    onToggleTunnel: () -> Unit,
    onRotateIp: () -> Unit,
    onSaveCustomPool: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var poolInput by remember(customPoolText) { mutableStateOf(customPoolText) }

    val statusText = when (tunnelState) {
        com.example.browser.TunnelState.Off ->
            "Disconnected — tap Connect Free IP to route browser traffic through verified HTTP/HTTPS/SOCKS5 IPs (Instagram compatible)."
        is com.example.browser.TunnelState.Connecting ->
            "Connecting (${tunnelState.progress}%): ${tunnelState.summary}"
        is com.example.browser.TunnelState.Connected -> {
            val countryLine = tunnelState.activeNode.countryDisplay
                .takeIf { it.isNotBlank() }
                ?.let { "Country: $it\n" }
                .orEmpty()
            "${countryLine}Connected via ${tunnelState.activeNode.displayHostPort} " +
                "(${tunnelState.activeNode.protocol.label}, ${tunnelState.activeNode.latencyMs}ms) • " +
                "IP #${tunnelState.ipChangeCount} (${tunnelState.poolSize} live IPs in pool)."
        }
        is com.example.browser.TunnelState.Error ->
            "Error: ${tunnelState.message}"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Free IP Tunnel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (tunnelState is com.example.browser.TunnelState.Connected) {
                    Text(
                        text = "Tap 'Change IP' to switch instantly to another verified live IP in the pool.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = poolInput,
                    onValueChange = { poolInput = it },
                    label = { Text("Custom proxy pool (optional, 1 per line)") },
                    placeholder = {
                        Text(
                            "http://ip:port\nsocks5://user:pass@ip:port\nip:port:user:pass",
                            fontFamily = MonoFontFamily
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tunnel_custom_pool_input")
                )
                Text(
                    text = "Leave blank to auto-fetch live IPs, or paste your own HTTP/HTTPS/SOCKS5 proxies and tap Save Pool.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            if (tunnelState is com.example.browser.TunnelState.Connected) {
                Button(
                    onClick = {
                        onRotateIp()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("tunnel_dialog_new_ip_button")
                ) {
                    Text("Change IP")
                }
            } else {
                Button(
                    onClick = {
                        if (poolInput.trim() != customPoolText.trim()) {
                            onSaveCustomPool(poolInput)
                        }
                        onToggleTunnel()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("tunnel_dialog_toggle_button")
                ) {
                    Text(
                        if (tunnelState is com.example.browser.TunnelState.Connecting) "Cancel" else "Connect Free IP"
                    )
                }
            }
        },
        dismissButton = {
            if (poolInput.trim() != customPoolText.trim()) {
                TextButton(
                    onClick = { onSaveCustomPool(poolInput) },
                    modifier = Modifier.testTag("tunnel_dialog_save_pool_button")
                ) {
                    Text("Save Pool")
                }
            }
            if (tunnelState is com.example.browser.TunnelState.Connected) {
                TextButton(
                    onClick = {
                        onToggleTunnel()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("tunnel_dialog_disconnect_button")
                ) {
                    Text("Disconnect", color = MaterialTheme.colorScheme.error)
                }
            }
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
