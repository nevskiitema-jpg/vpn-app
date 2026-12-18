package com.example.vpnapp.model

import android.net.Uri
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class VlessServer(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val rawUri: String,
    val uuid: String,
    val host: String,
    val port: Int,
    val security: String = "none",
    val sni: String = "",
    val flow: String = ""
)

object VlessParser {
    fun parse(rawInput: String, customName: String? = null): Result<VlessServer> {
        val clean = rawInput.trim()
        if (!clean.startsWith("vless://", ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("Ссылка должна начинаться с vless://"))
        }

        return try {
            val uri = Uri.parse(clean)
            val uuid = uri.userInfo.orEmpty().trim()
            val host = uri.host.orEmpty().trim()
            val port = if (uri.port > 0) uri.port else 443

            if (uuid.isEmpty() || host.isEmpty()) {
                return Result.failure(IllegalArgumentException("Не удалось прочитать UUID или адрес сервера"))
            }

            val fragmentName = uri.fragment?.let { Uri.decode(it) }?.trim().orEmpty()
            val resolvedName = customName?.trim()?.takeIf { it.isNotEmpty() }
                ?: fragmentName.takeIf { it.isNotEmpty() }
                ?: "$host:$port"

            Result.success(
                VlessServer(
                    name = resolvedName,
                    rawUri = clean,
                    uuid = uuid,
                    host = host,
                    port = port,
                    security = uri.getQueryParameter("security").orEmpty().ifEmpty { "none" },
                    sni = uri.getQueryParameter("sni").orEmpty(),
                    flow = uri.getQueryParameter("flow").orEmpty()
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Ошибка разбора VLESS: ${e.message}"))
        }
    }
}
