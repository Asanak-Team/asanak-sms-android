package com.salim.asanaksms.data.model

import com.google.gson.annotations.SerializedName

/**
 * Shared response envelope returned by all Asanak SMS v2rest endpoints.
 */
data class ApiMeta(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null
) {
    val numericStatus: Int
        get() = status?.toIntOrNull() ?: -1

    val isSuccess: Boolean
        get() = numericStatus == 200
}

data class ApiEnvelope<T>(
    @SerializedName("meta") val meta: ApiMeta? = null,
    @SerializedName("data") val data: T? = null
)

// 1. POST /sendsms (single / multiple)
data class SendSmsRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("source") val source: String,
    @SerializedName("destination") val destination: String,
    @SerializedName("message") val message: String,
    @SerializedName("send_to_blacklist") val sendToBlacklist: Int = 0
)

// 2. POST /template
// Asanak expects `parameters` as a JSON stringified object, e.g. "{\"otp\": 1234, \"site\": \"www.asanak.com\"}"
data class TemplateSmsRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("template_id") val templateId: Int,
    @SerializedName("destination") val destination: String,
    @SerializedName("parameters") val parameters: String,
    @SerializedName("send_to_blacklist") val sendToBlacklist: Int = 0
)

data class TemplateParamEntry(
    val key: String = "",
    val value: String = ""
)

object TemplateParameterHelper {
    private val placeholderRegex = Regex("""%([a-zA-Z0-9_\u0600-\u06FF]+)%|\{\{([a-zA-Z0-9_\u0600-\u06FF]+)\}\}|\{([a-zA-Z0-9_\u0600-\u06FF]+)\}""")

    fun extractParameterNames(templateText: String): List<String> {
        if (templateText.isBlank()) return emptyList()
        return placeholderRegex.findAll(templateText)
            .mapNotNull { match ->
                match.groupValues.drop(1).firstOrNull { it.isNotBlank() }?.trim()
            }
            .distinct()
            .toList()
    }

    fun buildParametersJson(entries: List<TemplateParamEntry>): String {
        val obj = com.google.gson.JsonObject()
        for (entry in entries) {
            val k = entry.key.trim()
            if (k.isEmpty()) continue
            val v = entry.value.trim()
            // Preserve phone numbers / codes starting with 0 as strings; convert plain ints like 1234 to numbers
            val shouldBeNumber = v.matches(Regex("""^-?(0|[1-9][0-9]*)$"""))
            if (shouldBeNumber) {
                v.toLongOrNull()?.let { obj.addProperty(k, it) } ?: obj.addProperty(k, v)
            } else {
                obj.addProperty(k, v)
            }
        }
        return obj.toString()
    }
}

// 3. POST /p2psendsms
data class P2pSmsItem(
    @SerializedName("source") val source: String,
    @SerializedName("destination") val destination: String,
    @SerializedName("message") val message: String,
    @SerializedName("send_to_blacklist") val sendToBlacklist: Int = 0
)

data class P2pSmsRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("data") val data: List<P2pSmsItem>
)

data class P2pResultItem(
    @SerializedName("messageId") val messageId: List<Long> = emptyList(),
    @SerializedName("error") val error: Int = 0,
    @SerializedName("description") val description: String = ""
)

// 4. POST /msgstatus
data class MsgStatusRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("msgid") val msgid: String
)

data class MsgStatusItem(
    @SerializedName("MsgID") val msgId: Long = 0L,
    @SerializedName("Status") val status: Int = 0,
    @SerializedName("SendTime") val sendTime: String = "",
    @SerializedName("DeliverTime") val deliverTime: String = ""
)

// 5, 6, 7. POST /templatelist, /getcredit, /getrialcredit
data class AuthRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

data class TemplateItem(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("template") val template: String = ""
)

data class CreditData(
    @SerializedName("credit") val credit: Long = 0L
)

data class RialCreditData(
    @SerializedName("credit") val credit: Double = 0.0
)

data class SentLogEntry(
    val id: String,
    val type: String,
    val destination: String,
    val messageIds: List<Long>,
    val preview: String,
    val timestampMillis: Long
)

object AsanakErrorMapper {
    fun describe(metaStatus: Int, serverMessage: String?): String {
        val localized = when (metaStatus) {
            1001 -> "قالب نامعتبر/غیرفعال است یا شماره گیرنده در لیست سیاه قرار دارد."
            1002 -> "شماره خط فرستنده (source) فعال نیست."
            1003 -> "لیست شناسه پیامک‌ها (msgid) دارای خطا است."
            1004 -> "خطای داخلی سرور آسانک رخ داد."
            1006 -> "اعتبار پیامکی حساب کافی نیست."
            1008 -> "اطلاعات ورودی یا نام کاربری/رمز عبور وب‌سرویس نامعتبر است."
            1009 -> "سقف اعتبار روزانه وب‌سرویس شما کافی نیست."
            1012 -> "نام کاربری یا رمز عبور وب‌سرویس اشتباه است."
            1015 -> "رمز عبور وب‌سرویس نیاز به به‌روزرسانی دارد."
            429 -> "تعداد درخواست‌ها به سقف مجاز رسیده است. کمی صبر کنید."
            500 -> "خطای داخلی سرور (500)."
            else -> null
        }
        return when {
            localized != null && !serverMessage.isNullOrBlank() -> "$localized ($serverMessage)"
            localized != null -> localized
            !serverMessage.isNullOrBlank() -> serverMessage
            else -> "خطای ناشناخته در ارتباط با وب‌سرویس آسانک."
        }
    }

    fun deliveryStatusLabel(code: Int): String = when (code) {
        1 -> "در صف ارسال"
        2 -> "ارسال شده به مخابرات"
        4 -> "نرسیده به مخابرات"
        6 -> "تحویل شده به گوشی"
        8 -> "تحویل نشده"
        10 -> "مسدود / لیست سیاه"
        11 -> "در حال ارسال"
        12 -> "خطای نامشخص"
        else -> "وضعیت کد $code"
    }
}
