package com.salim.asanaksms.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.salim.asanaksms.data.model.TemplateParamEntry
import com.salim.asanaksms.data.model.TemplateParameterHelper
import com.salim.asanaksms.ui.components.AsanakCard
import com.salim.asanaksms.ui.components.AsanakGradientButton
import com.salim.asanaksms.ui.components.AsanakGradientHeader
import com.salim.asanaksms.ui.components.ResultBanner
import com.salim.asanaksms.ui.theme.AsanakMuted
import com.salim.asanaksms.ui.viewmodel.MainUiState

@Composable
fun TemplateSendScreen(
    state: MainUiState,
    onSendTemplate: (
        templateId: String,
        destination: String,
        parameters: List<TemplateParamEntry>,
        sendToBlacklist: Boolean
    ) -> Unit
) {
    var templateId by remember(state.selectedTemplateIdForSend) {
        mutableStateOf(state.selectedTemplateIdForSend)
    }
    var destination by remember { mutableStateOf("") }
    var sendToBlacklist by remember { mutableStateOf(false) }
    val parameters = remember {
        mutableStateListOf(
            TemplateParamEntry(key = "otp", value = "")
        )
    }

    LaunchedEffect(state.selectedTemplateIdForSend, state.selectedTemplateTextForSend) {
        if (state.selectedTemplateTextForSend.isNotBlank()) {
            val extracted = TemplateParameterHelper.extractParameterNames(state.selectedTemplateTextForSend)
            if (extracted.isNotEmpty()) {
                parameters.clear()
                extracted.forEach { name ->
                    parameters.add(TemplateParamEntry(key = name, value = ""))
                }
            }
        }
    }

    val previewJson = remember(parameters.toList()) {
        TemplateParameterHelper.buildParametersJson(parameters.toList())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsanakGradientHeader(
            title = "ارسال بر اساس الگو",
            subtitle = "POST /webservice/v2rest/template"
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
                    value = templateId,
                    onValueChange = { templateId = it },
                    label = { Text("شناسه الگو (template_id)") },
                    placeholder = { Text("12345") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("شماره گیرنده (destination)") },
                    placeholder = { Text("09121234567") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "پارامترهای الگو (نام پارامتر + مقدار)",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(6.dp))

                parameters.forEachIndexed { index, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = entry.key,
                            onValueChange = { parameters[index] = entry.copy(key = it) },
                            label = { Text("نام پارامتر") },
                            placeholder = { Text("otp") },
                            singleLine = true,
                            modifier = Modifier.weight(0.45f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = entry.value,
                            onValueChange = { parameters[index] = entry.copy(value = it) },
                            label = { Text("مقدار") },
                            placeholder = { Text("1234") },
                            singleLine = true,
                            modifier = Modifier.weight(0.55f)
                        )
                        if (parameters.size > 1) {
                            IconButton(onClick = { parameters.removeAt(index) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف پارامتر")
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { parameters.add(TemplateParamEntry(key = "", value = "")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Text("  افزودن پارامتر جدید")
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "خروجی JSON پارامترها: $previewJson",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = AsanakMuted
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
                    text = "ارسال پیامک الگویی",
                    icon = Icons.AutoMirrored.Outlined.Send,
                    loading = state.isSendingTemplate,
                    enabled = templateId.isNotBlank() && destination.isNotBlank(),
                    onClick = {
                        onSendTemplate(templateId, destination, parameters.toList(), sendToBlacklist)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
