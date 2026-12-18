package com.example.vpnapp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vpnapp.model.VlessServer

@Composable
fun VpnMainScreen(
    isConnected: Boolean,
    servers: List<VlessServer>,
    selectedServerId: String?,
    vlessInput: String,
    statusMessage: String?,
    onVlessInputChange: (String) -> Unit,
    onImportVless: (String) -> Unit,
    onOpenQrScanner: () -> Unit,
    onToggleVpn: () -> Unit,
    onSelectServer: (String) -> Unit,
    onRenameServer: (String, String) -> Unit,
    onDeleteServer: (String) -> Unit
) {
    val activeServer = servers.find { it.id == selectedServerId } ?: servers.firstOrNull()
    var serverToRename by remember { mutableStateOf<VlessServer?>(null) }
    var renameText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "ВПН",
            style = MaterialTheme.typography.headlineLarge
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = GraphiteCard,
            border = BorderStroke(
                1.dp,
                if (isConnected) NeonGreen.copy(alpha = 0.6f) else GraphiteBorder
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isConnected) NeonGreen else TextSecondary)
                    )
                    Text(
                        text = if (isConnected) "СТАТУС: ПОДКЛЮЧЕНО" else "СТАТУС: ОТКЛЮЧЕНО",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isConnected) NeonGreen else TextSecondary
                    )
                }

                Text(
                    text = activeServer?.name ?: "Сервер не выбран",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (activeServer != null) {
                    Text(
                        text = "${activeServer.host}:${activeServer.port} • ${activeServer.security}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Button(
                    onClick = onToggleVpn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isConnected) GraphiteBorder else NeonGreen,
                        contentColor = if (isConnected) TextPrimary else NeonGreenText
                    )
                ) {
                    Text(
                        text = if (isConnected) "ВЫКЛ" else "ВКЛ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = GraphiteCard,
            border = BorderStroke(1.dp, GraphiteBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ИМПОРТ VLESS",
                        style = MaterialTheme.typography.labelMedium
                    )
                    TextButton(
                        onClick = onOpenQrScanner,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Сканировать QR",
                            tint = NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("QR-код", color = NeonGreen)
                    }
                }

                OutlinedTextField(
                    value = vlessInput,
                    onValueChange = onVlessInputChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "vless://uuid@server:443?...",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = GraphiteBorder,
                        cursorColor = NeonGreen
                    )
                )

                Button(
                    onClick = { onImportVless(vlessInput) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GraphiteBorder,
                        contentColor = TextPrimary
                    )
                ) {
                    Text("Добавить сервер")
                }

                if (!statusMessage.isNullOrBlank()) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (statusMessage.startsWith("Ошибка")) ErrorCoral else NeonGreen
                    )
                }
            }
        }

        Text(
            text = "СЕРВЕРЫ (${servers.size})",
            style = MaterialTheme.typography.labelMedium
        )

        if (servers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Вставьте ссылку vless:// или отсканируйте QR-код",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(servers, key = { it.id }) { server ->
                    val isSelected = server.id == activeServer?.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectServer(server.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = GraphiteCard,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) NeonGreen else GraphiteBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Выбран",
                                tint = if (isSelected) NeonGreen else Color(0xFF343A42)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = server.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${server.host}:${server.port}",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(
                                onClick = {
                                    serverToRename = server
                                    renameText = server.name
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Переименовать",
                                    tint = TextSecondary
                                )
                            }

                            IconButton(onClick = { onDeleteServer(server.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Удалить",
                                    tint = ErrorCoral
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val target = serverToRename
    if (target != null) {
        AlertDialog(
            onDismissRequest = { serverToRename = null },
            containerColor = GraphiteCard,
            title = { Text("Переименовать сервер") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = GraphiteBorder,
                        cursorColor = NeonGreen
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = renameText.trim()
                        if (trimmed.isNotEmpty()) {
                            onRenameServer(target.id, trimmed)
                        }
                        serverToRename = null
                    }
                ) {
                    Text("Сохранить", color = NeonGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { serverToRename = null }) {
                    Text("Отмена", color = TextSecondary)
                }
            }
        )
    }
}
