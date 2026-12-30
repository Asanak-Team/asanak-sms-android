package com.salim.asanaksms.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.salim.asanaksms.ui.components.AsanakCard
import com.salim.asanaksms.ui.components.AsanakGradientButton
import com.salim.asanaksms.ui.components.AsanakGradientHeader
import com.salim.asanaksms.ui.components.ResultBanner
import com.salim.asanaksms.ui.viewmodel.MainUiState

@Composable
fun SettingsScreen(
    state: MainUiState,
    onSave: (username: String, password: String, defaultSource: String) -> Unit
) {
    var username by remember(state.credentials.username) {
        mutableStateOf(state.credentials.username)
    }
    var password by remember(state.credentials.password) {
        mutableStateOf(state.credentials.password)
    }
    var defaultSource by remember(state.credentials.defaultSource) {
        mutableStateOf(state.credentials.defaultSource)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsanakGradientHeader(
            title = "تنظیمات حساب آسانک",
            subtitle = "ذخیره‌سازی رمزنگاری‌شده با EncryptedSharedPreferences"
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
                Text("اطلاعات اتصال وب‌سرویس", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("نام کاربری (username)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("رمز عبور وب‌سرویس (password)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = defaultSource,
                    onValueChange = { defaultSource = it },
                    label = { Text("شماره خط پیش‌فرض (source)") },
                    placeholder = { Text("982100000000") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                AsanakGradientButton(
                    text = "ذخیره و بررسی اعتبار",
                    icon = Icons.Outlined.Save,
                    enabled = username.isNotBlank() && password.isNotBlank(),
                    onClick = { onSave(username, password, defaultSource) }
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            AsanakCard {
                Text("آدرس پایه وب‌سرویس", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "https://sms.asanak.ir/webservice/v2rest/",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
