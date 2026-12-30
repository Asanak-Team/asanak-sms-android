package com.salim.asanaksms.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.salim.asanaksms.data.model.P2pSmsItem
import com.salim.asanaksms.ui.components.AsanakCard
import com.salim.asanaksms.ui.components.AsanakGradientButton
import com.salim.asanaksms.ui.components.AsanakGradientHeader
import com.salim.asanaksms.ui.components.ResultBanner
import com.salim.asanaksms.ui.theme.AsanakMuted
import com.salim.asanaksms.ui.viewmodel.MainUiState

private data class P2pDraftRow(
    val source: String,
    val destination: String,
    val message: String,
    val sendToBlacklist: Boolean
)

@Composable
fun P2pSendScreen(
    state: MainUiState,
    onSendP2p: (List<P2pSmsItem>) -> Unit,
    onImportFile: (Uri) -> Unit
) {
    val rows = remember {
        mutableStateListOf(
            P2pDraftRow(
                source = state.credentials.defaultSource,
                destination = "",
                message = "",
                sendToBlacklist = false
            )
        )
    }

    LaunchedEffect(state.importedP2pVersion) {
        if (state.importedP2pVersion > 0 && state.importedP2pItems.isNotEmpty()) {
            rows.clear()
            state.importedP2pItems.forEach { item ->
                rows.add(
                    P2pDraftRow(
                        source = item.source,
                        destination = item.destination,
                        message = item.message,
                        sendToBlacklist = item.sendToBlacklist == 1
                    )
                )
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportFile(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsanakGradientHeader(
            title = "ارسال نظیر به نظیر (P2P)",
            subtitle = "POST /webservice/v2rest/p2psendsms"
        )

        if (state.banner != null) {
            ResultBanner(
                isError = state.banner.isError,
                title = state.banner.title,
                message = state.banner.message,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            AsanakCard {
                Text("بارگذاری از فایل اکسل یا CSV", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "ستون‌های پیشنهادی: source , destination , message , send_to_blacklist (یا فارسی: فرستنده، گیرنده، متن). فایل‌های .xlsx و .csv پشتیبانی می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AsanakMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        filePicker.launch(
                            arrayOf(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                "text/csv",
                                "text/comma-separated-values",
                                "text/plain",
                                "*/*"
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.UploadFile, contentDescription = null)
                    Text("  انتخاب فایل اکسل (.xlsx) یا CSV")
                }
            }
        }

        rows.forEachIndexed { index, row ->
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                AsanakCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("پیامک شماره ${index + 1}", style = MaterialTheme.typography.titleMedium)
                        if (rows.size > 1) {
                            IconButton(onClick = { rows.removeAt(index) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف ردیف")
                            }
                        }
                    }
                    OutlinedTextField(
                        value = row.source,
                        onValueChange = { rows[index] = row.copy(source = it) },
                        label = { Text("خط فرستنده (source)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = row.destination,
                        onValueChange = { rows[index] = row.copy(destination = it) },
                        label = { Text("گیرنده (destination)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = row.message,
                        onValueChange = { rows[index] = row.copy(message = it) },
                        label = { Text("متن پیامک (message)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("لیست سیاه (send_to_blacklist)", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = row.sendToBlacklist,
                            onCheckedChange = { rows[index] = row.copy(sendToBlacklist = it) }
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    rows.add(
                        P2pDraftRow(
                            source = state.credentials.defaultSource,
                            destination = "",
                            message = "",
                            sendToBlacklist = false
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Text("  افزودن ردیف P2P")
            }

            AsanakGradientButton(
                text = "ارسال گروهی P2P (${rows.size} مورد)",
                icon = Icons.AutoMirrored.Outlined.Send,
                loading = state.isSendingP2p,
                onClick = {
                    onSendP2p(
                        rows.map {
                            P2pSmsItem(
                                source = it.source.trim(),
                                destination = it.destination.trim(),
                                message = it.message,
                                sendToBlacklist = if (it.sendToBlacklist) 1 else 0
                            )
                        }
                    )
                }
            )
        }

        if (state.p2pResults.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("نتایج آخرین ارسال P2P", style = MaterialTheme.typography.titleMedium)
                state.p2pResults.forEachIndexed { idx, res ->
                    AsanakCard {
                        Text("ردیف ${idx + 1} · خطا: ${res.error}", style = MaterialTheme.typography.labelLarge)
                        Text(res.description, style = MaterialTheme.typography.bodySmall)
                        if (res.messageId.isNotEmpty()) {
                            Text(
                                "MsgID: ${res.messageId.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
