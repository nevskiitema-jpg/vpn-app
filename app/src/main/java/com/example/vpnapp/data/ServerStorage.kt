package com.example.vpnapp.data

import android.content.Context
import com.example.vpnapp.model.VlessServer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ServerStorage(context: Context) {
    private val prefs = context.getSharedPreferences("vpn_servers_storage", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    fun loadServers(): List<VlessServer> {
        val raw = prefs.getString("servers_json", null) ?: return emptyList()
        return try {
            json.decodeFromString<List<VlessServer>>(raw)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveServers(servers: List<VlessServer>) {
        prefs.edit().putString("servers_json", json.encodeToString(servers)).apply()
    }

    fun loadSelectedId(): String? = prefs.getString("selected_server_id", null)

    fun saveSelectedId(id: String?) {
        prefs.edit().putString("selected_server_id", id).apply()
    }
}
