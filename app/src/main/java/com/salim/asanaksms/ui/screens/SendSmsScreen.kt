package com.salim.asanaksms.ui.screens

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.salim.asanaksms.ui.components.AsanakCard
import com.salim.asanaksms.ui.components.AsanakGradientButton
import com.salim.asanaksms.ui.components.AsanakGradientHeader
import com.salim.asanaksms.ui.components.ResultBanner
import com.salim.asanaksms.ui.viewmodel.MainUiState
import kotlin.math.ceil

@Composable
fun SendSmsScreen(
    state: MainUiState,
    onSendSms: (source: String, destination: String, message: String, sendToBlacklist: Boolean) -> Unit
) {
    var source by remember(state.credentials.defaultSource) {
        mutableStateOf(state.credentials.defaultSource)
    }
    var destination by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var sendToBlacklist by remember { mutableStateOf(false) }

    val isPersian = message.any { it.code > 127 }
    val perSegment = if (isPersian) 70 else 160
    val multiSegment = if (isPersian) 67 else 153
    val segments = when {
        message.isEmpty() -> 0
        message.length <= perSegment -> 1
        else -> ceil(message.length.toDouble() / multiSegment).toInt()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsanakGradientHeader(
            title = "ارسال تکی و گروهی",
            subtitle = "POST /webservice/v2rest/sendsms"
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
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("شماره خط فرستنده (source)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("شماره گیرنده / گیرندگان (با کاما جدا کنید)") },
                    placeholder = { Text("09120000000,09350000000") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("متن پیامک (message)") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${message.length} کاراکتر · $segments صفحه · ${if (isPersian) "فارسی" else "انگلیسی"}",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ارسال به لیست سیاه (send_to_blacklist)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = sendToBlacklist,
                        onCheckedChange = { sendToBlacklist = it }
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                AsanakGradientButton(
                    text = "ارسال پیامک",
                    icon = Icons.AutoMirrored.Outlined.Send,
                    loading = state.isSendingSms,
                    enabled = source.isNotBlank() && destination.isNotBlank() && message.isNotBlank(),
                    onClick = { onSendSms(source, destination, message, sendToBlacklist) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
