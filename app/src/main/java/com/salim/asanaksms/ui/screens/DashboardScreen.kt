package com.salim.asanaksms.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.salim.asanaksms.data.model.SentLogEntry
import com.salim.asanaksms.ui.components.AsanakCard
import com.salim.asanaksms.ui.components.AsanakGradientButton
import com.salim.asanaksms.ui.components.AsanakGradientHeader
import com.salim.asanaksms.ui.components.ResultBanner
import com.salim.asanaksms.ui.theme.AsanakAmber
import com.salim.asanaksms.ui.theme.AsanakHairline
import com.salim.asanaksms.ui.theme.AsanakInk
import com.salim.asanaksms.ui.theme.AsanakMuted
import com.salim.asanaksms.ui.viewmodel.MainUiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    state: MainUiState,
    onRefreshBalances: () -> Unit,
    onClearHistory: () -> Unit,
    onCheckHistoryStatus: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val numberFormatter = NumberFormat.getNumberInstance(Locale.US)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AsanakGradientHeader(
                title = "آسانک پیامک",
                subtitle = "پنل کامل وب‌سرویس v2rest · ۷ متد رسمی"
            )
        }

        if (state.banner != null) {
            item {
                ResultBanner(
                    isError = state.banner.isError,
                    title = state.banner.title,
                    message = state.banner.message,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsanakCard(modifier = Modifier.weight(1f)) {
                    Text("اعتبار پیامک", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.smsCredit?.let { numberFormatter.format(it) } ?: "—",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = AsanakInk
                    )
                    Text("متد getcredit", style = MaterialTheme.typography.bodySmall)
                }

                AsanakCard(modifier = Modifier.weight(1f)) {
                    Text("اعتبار ریالی", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.rialCredit?.let { numberFormatter.format(it) } ?: "—",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = AsanakInk
                    )
                    Text("متد getrialcredit", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                AsanakGradientButton(
                    text = if (state.credentials.isConfigured) "به‌روزرسانی اعتبار حساب" else "تنظیم نام کاربری و رمز وب‌سرویس",
                    icon = Icons.Outlined.Refresh,
                    loading = state.isLoadingCredit,
                    onClick = {
                        if (state.credentials.isConfigured) onRefreshBalances() else onOpenSettings()
                    }
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تاریخچه ارسال‌های اخیر", style = MaterialTheme.typography.titleMedium)
                if (state.history.isNotEmpty()) {
                    TextButton(onClick = onClearHistory) {
                        Text("پاک کردن", color = AsanakMuted)
                    }
                }
            }
        }

        if (state.history.isEmpty()) {
            item {
                AsanakCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "هنوز پیامی از این دستگاه ارسال نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AsanakMuted
                    )
                }
            }
        } else {
            items(state.history, key = { it.id }) { entry ->
                HistoryRow(
                    entry = entry,
                    onClick = {
                        if (entry.messageIds.isNotEmpty()) {
                            onCheckHistoryStatus(entry.messageIds.joinToString(","))
                        }
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun HistoryRow(
    entry: SentLogEntry,
    onClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
    val canCheckStatus = entry.messageIds.isNotEmpty()
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clickable(enabled = canCheckStatus, onClick = onClick)
    ) {
        AsanakCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(entry.type, style = MaterialTheme.typography.labelLarge)
                Text(
                    dateFormat.format(Date(entry.timestampMillis)),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("گیرنده: ${entry.destination}", style = MaterialTheme.typography.bodySmall)
            if (entry.preview.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(entry.preview, style = MaterialTheme.typography.bodyMedium)
            }
            if (canCheckStatus) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = AsanakHairline)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MsgID: ${entry.messageIds.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AsanakInk
                    )
                    Text(
                        text = "بررسی وضعیت",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = AsanakAmber
                    )
                }
            }
        }
    }
}
