package com.example.vpnapp.vpn

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import com.example.vpnapp.model.VlessServer

class LocalVpnService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopVpnInterface()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val serverName = intent.getStringExtra(EXTRA_SERVER_NAME) ?: "ВПН"
                startVpnInterface(serverName)
                return START_STICKY
            }
        }
        return START_NOT_STICKY
    }

    private fun startVpnInterface(sessionName: String) {
        if (vpnInterface != null) return
        vpnInterface = Builder()
            .setSession(sessionName)
            .addAddress("10.66.0.2", 32)
            .addRoute("0.0.0.0", 0)
            .addDnsServer("1.1.1.1")
            .setMtu(1400)
            .establish()
    }

    private fun stopVpnInterface() {
        vpnInterface?.close()
        vpnInterface = null
    }

    override fun onDestroy() {
        stopVpnInterface()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.example.vpnapp.action.START"
        const val ACTION_STOP = "com.example.vpnapp.action.STOP"
        const val EXTRA_SERVER_NAME = "extra_server_name"
    }
}

object VpnController {
    fun requestOrStart(
        activity: Activity,
        server: VlessServer,
        requestPermissionCode: Int,
        onPermissionNeeded: () -> Unit,
        onStarted: () -> Unit
    ) {
        val prepareIntent = VpnService.prepare(activity)
        if (prepareIntent != null) {
            onPermissionNeeded()
            activity.startActivityForResult(prepareIntent, requestPermissionCode)
        } else {
            startService(activity, server)
            onStarted()
        }
    }

    fun startService(context: Context, server: VlessServer) {
        val intent = Intent(context, LocalVpnService::class.java).apply {
            action = LocalVpnService.ACTION_START
            putExtra(LocalVpnService.EXTRA_SERVER_NAME, server.name)
        }
        context.startService(intent)
    }

    fun stopService(context: Context) {
        val intent = Intent(context, LocalVpnService::class.java).apply {
            action = LocalVpnService.ACTION_STOP
        }
        context.startService(intent)
    }
}
