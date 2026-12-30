package com.salim.asanaksms.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.salim.asanaksms.data.local.AccountCredentials
import com.salim.asanaksms.data.local.CredentialsStore
import com.salim.asanaksms.data.local.ExcelCsvParser
import com.salim.asanaksms.data.model.MsgStatusItem
import com.salim.asanaksms.data.model.P2pResultItem
import com.salim.asanaksms.data.model.P2pSmsItem
import com.salim.asanaksms.data.model.SentLogEntry
import com.salim.asanaksms.data.model.TemplateItem
import com.salim.asanaksms.data.model.TemplateParamEntry
import com.salim.asanaksms.data.model.TemplateParameterHelper
import com.salim.asanaksms.data.repository.ApiResult
import com.salim.asanaksms.data.repository.AsanakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class UiBanner(
    val isError: Boolean,
    val title: String,
    val message: String
)

data class MainUiState(
    val credentials: AccountCredentials = AccountCredentials(),
    val smsCredit: Long? = null,
    val rialCredit: Double? = null,
    val templates: List<TemplateItem> = emptyList(),
    val statusResults: List<MsgStatusItem> = emptyList(),
    val p2pResults: List<P2pResultItem> = emptyList(),
    val importedP2pItems: List<P2pSmsItem> = emptyList(),
    val importedP2pVersion: Int = 0,
    val history: List<SentLogEntry> = emptyList(),
    val selectedTemplateIdForSend: String = "",
    val selectedTemplateTextForSend: String = "",
    val lastStatusQuery: String = "",
    val isLoadingCredit: Boolean = false,
    val isLoadingTemplates: Boolean = false,
    val isSendingSms: Boolean = false,
    val isSendingTemplate: Boolean = false,
    val isSendingP2p: Boolean = false,
    val isCheckingStatus: Boolean = false,
    val banner: UiBanner? = null
)

class MainViewModel(
    private val store: CredentialsStore,
    private val repository: AsanakRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MainUiState(
            credentials = store.loadCredentials(),
            history = store.loadHistory()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.credentials.isConfigured) {
            refreshBalances()
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(banner = null) }
    }

    fun saveCredentials(username: String, password: String, defaultSource: String) {
        val creds = AccountCredentials(
            username = username.trim(),
            password = password,
            defaultSource = defaultSource.trim()
        )
        store.saveCredentials(creds)
        _uiState.update {
            it.copy(
                credentials = creds,
                banner = UiBanner(false, "ذخیره شد", "اطلاعات حساب با رمزنگاری محلی ذخیره شد.")
            )
        }
        if (creds.isConfigured) {
            refreshBalances()
        }
    }

    fun refreshBalances() {
        val creds = _uiState.value.credentials
        if (!creds.isConfigured) {
            _uiState.update {
                it.copy(banner = UiBanner(true, "نیاز به تنظیم حساب", "نام کاربری و رمز وب‌سرویس را در تب تنظیمات وارد کنید."))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCredit = true, banner = null) }
            val creditRes = repository.getCredit(creds)
            val rialRes = repository.getRialCredit(creds)

            _uiState.update { state ->
                var banner: UiBanner? = null
                val newCredit = if (creditRes is ApiResult.Success) {
                    creditRes.data.credit
                } else {
                    if (creditRes is ApiResult.Error) {
                        banner = UiBanner(true, "خطای getcredit (${creditRes.code})", creditRes.message)
                    }
                    state.smsCredit
                }
                val newRial = if (rialRes is ApiResult.Success) {
                    rialRes.data.credit
                } else {
                    if (banner == null && rialRes is ApiResult.Error) {
                        banner = UiBanner(true, "خطای getrialcredit (${rialRes.code})", rialRes.message)
                    }
                    state.rialCredit
                }
                state.copy(
                    smsCredit = newCredit,
                    rialCredit = newRial,
                    isLoadingCredit = false,
                    banner = banner ?: UiBanner(false, "به‌روزرسانی انجام شد", "اعتبار تعدادی و ریالی از سرور آسانک دریافت شد.")
                )
            }
        }
    }

    fun sendSms(
        source: String,
        destination: String,
        message: String,
        sendToBlacklist: Boolean
    ) {
        val creds = _uiState.value.credentials
        if (!creds.isConfigured) {
            requireCredentialsBanner()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingSms = true, banner = null) }
            when (val res = repository.sendSms(creds, source, destination, message, sendToBlacklist)) {
                is ApiResult.Success -> {
                    appendHistory("sendsms", destination, res.data, message)
                    _uiState.update {
                        it.copy(
                            isSendingSms = false,
                            banner = UiBanner(
                                false,
                                "پیامک ارسال شد",
                                "شناسه پیامک: ${res.data.joinToString(", ")}"
                            )
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSendingSms = false,
                            banner = UiBanner(true, "خطای ارسال (${res.code})", res.message)
                        )
                    }
                }
            }
        }
    }

    fun sendTemplateSms(
        templateIdRaw: String,
        destination: String,
        parameters: List<TemplateParamEntry>,
        sendToBlacklist: Boolean
    ) {
        val creds = _uiState.value.credentials
        if (!creds.isConfigured) {
            requireCredentialsBanner()
            return
        }
        val templateId = templateIdRaw.trim().toIntOrNull()
        if (templateId == null) {
            _uiState.update {
                it.copy(banner = UiBanner(true, "شناسه الگو نامعتبر", "شناسه الگو (template_id) باید عدد صحیح باشد."))
            }
            return
        }
        val cleanEntries = parameters.filter { it.key.trim().isNotEmpty() }
        val paramsJson = TemplateParameterHelper.buildParametersJson(cleanEntries)
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingTemplate = true, banner = null) }
            when (val res = repository.sendTemplate(creds, templateId, destination, paramsJson, sendToBlacklist)) {
                is ApiResult.Success -> {
                    val summary = cleanEntries.joinToString(" | ") { "${it.key.trim()}=${it.value.trim()}" }
                    appendHistory("template #$templateId", destination, res.data, summary)
                    _uiState.update {
                        it.copy(
                            isSendingTemplate = false,
                            banner = UiBanner(
                                false,
                                "ارسال الگویی موفق",
                                "شناسه پیامک: ${res.data.joinToString(", ")}"
                            )
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSendingTemplate = false,
                            banner = UiBanner(true, "خطای الگو (${res.code})", res.message)
                        )
                    }
                }
            }
        }
    }

    fun sendP2p(items: List<P2pSmsItem>) {
        val creds = _uiState.value.credentials
        if (!creds.isConfigured) {
            requireCredentialsBanner()
            return
        }
        val validItems = items.filter {
            it.source.isNotBlank() && it.destination.isNotBlank() && it.message.isNotBlank()
        }
        if (validItems.isEmpty()) {
            _uiState.update {
                it.copy(banner = UiBanner(true, "اطلاعات ناقص", "حداقل یک ردیف کامل با خط فرستنده، گیرنده و متن وارد کنید."))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingP2p = true, banner = null) }
            when (val res = repository.sendP2p(creds, validItems)) {
                is ApiResult.Success -> {
                    val allIds = res.data.flatMap { it.messageId }
                    appendHistory("p2psendsms (${validItems.size})", validItems.joinToString(",") { it.destination }, allIds, "ارسال نظیر به نظیر")
                    _uiState.update {
                        it.copy(
                            isSendingP2p = false,
                            p2pResults = res.data,
                            banner = UiBanner(
                                false,
                                "ارسال P2P انجام شد",
                                "تعداد شناسه‌های دریافتی: ${allIds.size}"
                            )
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSendingP2p = false,
                            banner = UiBanner(true, "خطای P2P (${res.code})", res.message)
                        )
                    }
                }
            }
        }
    }

    fun loadTemplates() {
        val creds = _uiState.value.credentials
        if (!creds.isConfigured) {
            requireCredentialsBanner()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTemplates = true, banner = null) }
            when (val res = repository.getTemplateList(creds)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingTemplates = false,
                            templates = res.data,
                            banner = UiBanner(false, "لیست الگوها دریافت شد", "${res.data.size} الگوی فعال یافت شد.")
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingTemplates = false,
                            banner = UiBanner(true, "خطای دریافت الگوها (${res.code})", res.message)
                        )
                    }
                }
            }
        }
    }

    fun checkMessageStatus(msgIdsCsv: String) {
        val creds = _uiState.value.credentials
        if (!creds.isConfigured) {
            requireCredentialsBanner()
            return
        }
        if (msgIdsCsv.isBlank()) {
            _uiState.update {
                it.copy(banner = UiBanner(true, "ورودی خالی", "یک یا چند شناسه پیامک (با کاما جدا شده) وارد کنید."))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingStatus = true, lastStatusQuery = msgIdsCsv.trim(), banner = null) }
            when (val res = repository.getMessageStatus(creds, msgIdsCsv)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isCheckingStatus = false,
                            statusResults = res.data,
                            banner = UiBanner(false, "استعلام موفق", "${res.data.size} وضعیت دریافت شد.")
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCheckingStatus = false,
                            banner = UiBanner(true, "خطای استعلام (${res.code})", res.message)
                        )
                    }
                }
            }
        }
    }

    fun preselectTemplate(template: TemplateItem) {
        _uiState.update {
            it.copy(
                selectedTemplateIdForSend = template.id.toString(),
                selectedTemplateTextForSend = template.template
            )
        }
    }

    fun importP2pFromUri(context: Context, uri: Uri) {
        val defaultSource = _uiState.value.credentials.defaultSource
        val parsed = ExcelCsvParser.parseUri(context, uri, defaultSource)
        parsed.onSuccess { result ->
            if (result.items.isEmpty()) {
                _uiState.update {
                    it.copy(
                        banner = UiBanner(
                            true,
                            "فایل بدون ردیف معتبر",
                            "ستون‌های destination و message در فایل ${result.fileName} یافت نشد."
                        )
                    )
                }
            } else {
                _uiState.update { state ->
                    val skippedNote = if (result.skippedRows > 0) " (${result.skippedRows} ردیف ناقص رد شد)" else ""
                    state.copy(
                        importedP2pItems = result.items,
                        importedP2pVersion = state.importedP2pVersion + 1,
                        banner = UiBanner(
                            false,
                            "فایل بارگذاری شد",
                            "${result.items.size} ردیف از ${result.fileName} اضافه شد$skippedNote."
                        )
                    )
                }
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(
                    banner = UiBanner(
                        true,
                        "خطا در خواندن فایل اکسل/CSV",
                        err.localizedMessage ?: "فرمت فایل نامعتبر است."
                    )
                )
            }
        }
    }

    fun clearHistory() {
        store.clearHistory()
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun appendHistory(type: String, destination: String, ids: List<Long>, preview: String) {
        val entry = SentLogEntry(
            id = UUID.randomUUID().toString(),
            type = type,
            destination = destination,
            messageIds = ids,
            preview = preview.take(80),
            timestampMillis = System.currentTimeMillis()
        )
        store.appendHistory(entry)
        _uiState.update { it.copy(history = store.loadHistory()) }
    }

    private fun requireCredentialsBanner() {
        _uiState.update {
            it.copy(
                banner = UiBanner(
                    isError = true,
                    title = "اطلاعات حساب تنظیم نشده",
                    message = "لطفاً ابتدا نام کاربری و رمز وب‌سرویس را در بخش تنظیمات ثبت کنید."
                )
            )
        }
    }

    class Factory(
        private val store: CredentialsStore,
        private val repository: AsanakRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(store, repository) as T
        }
    }
}
