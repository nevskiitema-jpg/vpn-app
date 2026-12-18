package com.example.vpnapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.vpnapp.data.ServerStorage
import com.example.vpnapp.model.VlessParser
import com.example.vpnapp.model.VlessServer
import com.example.vpnapp.ui.QrScannerScreen
import com.example.vpnapp.ui.VpnMainScreen
import com.example.vpnapp.ui.VpnTheme
import com.example.vpnapp.vpn.VpnController

class MainActivity : ComponentActivity() {
    private val vpnPermissionCode = 1001
    private var pendingStartServer: VlessServer? = null
    private var onVpnStartedCallback: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storage = ServerStorage(this)

        setContent {
            VpnTheme {
                var servers by remember { mutableStateOf(storage.loadServers()) }
                var selectedServerId by remember {
                    mutableStateOf(
                        storage.loadSelectedId() ?: servers.firstOrNull()?.id
                    )
                }
                var isConnected by remember { mutableStateOf(false) }
                var vlessInput by remember { mutableStateOf("") }
                var statusMessage by remember { mutableStateOf<String?>(null) }
                var showQrScanner by remember { mutableStateOf(false) }

                fun persist(newServers: List<VlessServer>, newSelectedId: String?) {
                    servers = newServers
                    selectedServerId = newSelectedId
                    storage.saveServers(newServers)
                    storage.saveSelectedId(newSelectedId)
                }

                fun addServerFromRaw(raw: String, sourceLabel: String) {
                    VlessParser.parse(raw).fold(
                        onSuccess = { parsed ->
                            val updated = listOf(parsed) + servers
                            val nextSelected = selectedServerId ?: parsed.id
                            persist(updated, nextSelected)
                            vlessInput = ""
                            statusMessage = "Добавлено ($sourceLabel): ${parsed.name}"
                        },
                        onFailure = { err ->
                            statusMessage = "Ошибка: ${err.message}"
                        }
                    )
                }

                if (showQrScanner) {
                    QrScannerScreen(
                        onQrScanned = { scannedText ->
                            showQrScanner = false
                            vlessInput = scannedText
                            addServerFromRaw(scannedText, "QR")
                        },
                        onClose = { showQrScanner = false }
                    )
                } else {
                    VpnMainScreen(
                        isConnected = isConnected,
                        servers = servers,
                        selectedServerId = selectedServerId,
                        vlessInput = vlessInput,
                        statusMessage = statusMessage,
                        onVlessInputChange = { vlessInput = it },
                        onImportVless = { raw -> addServerFromRaw(raw, "вручную") },
                        onOpenQrScanner = { showQrScanner = true },
                        onToggleVpn = {
                            if (isConnected) {
                                VpnController.stopService(this@MainActivity)
                                isConnected = false
                                statusMessage = "VPN отключён"
                            } else {
                                val target = servers.find { it.id == selectedServerId }
                                    ?: servers.firstOrNull()
                                if (target == null) {
                                    statusMessage = "Ошибка: сначала добавьте сервер VLESS"
                                    return@VpnMainScreen
                                }
                                selectedServerId = target.id
                                storage.saveSelectedId(target.id)
                                pendingStartServer = target
                                onVpnStartedCallback = { isConnected = true }
                                VpnController.requestOrStart(
                                    activity = this@MainActivity,
                                    server = target,
                                    requestPermissionCode = vpnPermissionCode,
                                    onPermissionNeeded = {},
                                    onStarted = { isConnected = true }
                                )
                            }
                        },
                        onSelectServer = { id ->
                            selectedServerId = id
                            storage.saveSelectedId(id)
                            val chosen = servers.find { it.id == id }
                            if (isConnected && chosen != null) {
                                VpnController.startService(this@MainActivity, chosen)
                                statusMessage = "Переключено на: ${chosen.name}"
                            }
                        },
                        onRenameServer = { id, newName ->
                            val updated = servers.map {
                                if (it.id == id) it.copy(name = newName) else it
                            }
                            persist(updated, selectedServerId)
                        },
                        onDeleteServer = { id ->
                            val updated = servers.filterNot { it.id == id }
                            val nextSelected = if (selectedServerId == id) {
                                updated.firstOrNull()?.id
                            } else {
                                selectedServerId
                            }
                            if (isConnected && selectedServerId == id) {
                                VpnController.stopService(this@MainActivity)
                                isConnected = false
                            }
                            persist(updated, nextSelected)
                        }
                    )
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == vpnPermissionCode) {
            val server = pendingStartServer
            pendingStartServer = null
            if (resultCode == RESULT_OK && server != null) {
                VpnController.startService(this, server)
                onVpnStartedCallback?.invoke()
            }
            onVpnStartedCallback = null
        }
    }
}
