package com.salim.asanaksms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.salim.asanaksms.ui.screens.DashboardScreen
import com.salim.asanaksms.ui.screens.P2pSendScreen
import com.salim.asanaksms.ui.screens.SendSmsScreen
import com.salim.asanaksms.ui.screens.SettingsScreen
import com.salim.asanaksms.ui.screens.StatusAndTemplatesScreen
import com.salim.asanaksms.ui.screens.TemplateSendScreen
import com.salim.asanaksms.ui.theme.AsanakCanvas
import com.salim.asanaksms.ui.theme.AsanakInk
import com.salim.asanaksms.ui.theme.AsanakMuted
import com.salim.asanaksms.ui.theme.AsanakSmsTheme
import com.salim.asanaksms.ui.theme.AsanakSurface
import com.salim.asanaksms.ui.theme.AsanakYellow
import com.salim.asanaksms.ui.viewmodel.MainViewModel

enum class AppDestination(val label: String, val icon: ImageVector) {
    Dashboard("داشبورد", Icons.Outlined.Dashboard),
    SendSms("ارسال", Icons.AutoMirrored.Outlined.Send),
    Template("الگو", Icons.Outlined.DynamicFeed),
    P2p("P2P", Icons.Outlined.Groups),
    Status("وضعیت", Icons.Outlined.TrackChanges),
    Settings("تنظیمات", Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as AsanakApplication

        setContent {
            AsanakSmsTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val vm: MainViewModel = viewModel(
                        factory = MainViewModel.Factory(app.credentialsStore, app.repository)
                    )
                    AsanakRootApp(viewModel = vm)
                }
            }
        }
    }
}

@Composable
private fun AsanakRootApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(AppDestination.Dashboard) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AsanakCanvas,
        bottomBar = {
            NavigationBar(containerColor = AsanakSurface) {
                AppDestination.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentTab == dest,
                        onClick = {
                            viewModel.clearBanner()
                            currentTab = dest
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label, fontSize = 11.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AsanakInk,
                            selectedTextColor = AsanakInk,
                            indicatorColor = AsanakYellow.copy(alpha = 0.55f),
                            unselectedIconColor = AsanakMuted,
                            unselectedTextColor = AsanakMuted
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val context = androidx.compose.ui.platform.LocalContext.current
            when (currentTab) {
                AppDestination.Dashboard -> DashboardScreen(
                    state = state,
                    onRefreshBalances = viewModel::refreshBalances,
                    onClearHistory = viewModel::clearHistory,
                    onCheckHistoryStatus = { idsCsv ->
                        currentTab = AppDestination.Status
                        viewModel.checkMessageStatus(idsCsv)
                    },
                    onOpenSettings = { currentTab = AppDestination.Settings }
                )
                AppDestination.SendSms -> SendSmsScreen(
                    state = state,
                    onSendSms = viewModel::sendSms
                )
                AppDestination.Template -> TemplateSendScreen(
                    state = state,
                    onSendTemplate = viewModel::sendTemplateSms
                )
                AppDestination.P2p -> P2pSendScreen(
                    state = state,
                    onSendP2p = viewModel::sendP2p,
                    onImportFile = { uri -> viewModel.importP2pFromUri(context, uri) }
                )
                AppDestination.Status -> StatusAndTemplatesScreen(
                    state = state,
                    onCheckStatus = viewModel::checkMessageStatus,
                    onLoadTemplates = viewModel::loadTemplates,
                    onUseTemplate = { template ->
                        viewModel.preselectTemplate(template)
                        currentTab = AppDestination.Template
                    }
                )
                AppDestination.Settings -> SettingsScreen(
                    state = state,
                    onSave = viewModel::saveCredentials
                )
            }
        }
    }
}
