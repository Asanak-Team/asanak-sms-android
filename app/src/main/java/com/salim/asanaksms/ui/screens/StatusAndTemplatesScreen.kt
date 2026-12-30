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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.salim.asanaksms.data.model.AsanakErrorMapper
import com.salim.asanaksms.data.model.TemplateItem
import com.salim.asanaksms.ui.components.AsanakCard
import com.salim.asanaksms.ui.components.AsanakGradientButton
import com.salim.asanaksms.ui.components.AsanakGradientHeader
import com.salim.asanaksms.ui.components.ResultBanner
import com.salim.asanaksms.ui.theme.AsanakHairline
import com.salim.asanaksms.ui.theme.AsanakInk
import com.salim.asanaksms.ui.viewmodel.MainUiState

@Composable
fun StatusAndTemplatesScreen(
    state: MainUiState,
    onCheckStatus: (String) -> Unit,
    onLoadTemplates: () -> Unit,
    onUseTemplate: (TemplateItem) -> Unit
) {
    var msgIdInput by remember(state.lastStatusQuery) {
        mutableStateOf(state.lastStatusQuery)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsanakGradientHeader(
            title = "وضعیت پیامک و الگوها",
            subtitle = "msgstatus · templatelist"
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
                Text("استعلام وضعیت ارسال (msgstatus)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = msgIdInput,
                    onValueChange = { msgIdInput = it },
                    label = { Text("شناسه پیامک (msgid - چندتا را با کاما جدا کنید)") },
                    placeholder = { Text("123456,123457") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                AsanakGradientButton(
                    text = "استعلام وضعیت",
                    icon = Icons.Outlined.Search,
                    loading = state.isCheckingStatus,
                    onClick = { onCheckStatus(msgIdInput) }
                )

                if (state.statusResults.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    state.statusResults.forEach { item ->
                        HorizontalDivider(color = AsanakHairline)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "MsgID: ${item.msgId} · ${AsanakErrorMapper.deliveryStatusLabel(item.status)}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "ارسال: ${item.sendTime} | تحویل: ${item.deliverTime}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            AsanakCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("لیست الگوها (templatelist)", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(10.dp))
                AsanakGradientButton(
                    text = "دریافت لیست الگوهای حساب",
                    icon = Icons.Outlined.Sync,
                    loading = state.isLoadingTemplates,
                    onClick = onLoadTemplates
                )

                if (state.templates.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    state.templates.forEach { template ->
                        HorizontalDivider(color = AsanakHairline)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("شناسه #${template.id}", style = MaterialTheme.typography.labelLarge)
                            TextButton(onClick = { onUseTemplate(template) }) {
                                Text("استفاده در ارسال", color = AsanakInk)
                            }
                        }
                        Text(template.template, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
