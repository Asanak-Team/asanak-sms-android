package com.salim.asanaksms.data.repository

import com.google.gson.reflect.TypeToken
import com.salim.asanaksms.data.api.AsanakApiService
import com.salim.asanaksms.data.api.RetrofitClient
import com.salim.asanaksms.data.local.AccountCredentials
import com.salim.asanaksms.data.model.ApiEnvelope
import com.salim.asanaksms.data.model.AsanakErrorMapper
import com.salim.asanaksms.data.model.AuthRequest
import com.salim.asanaksms.data.model.CreditData
import com.salim.asanaksms.data.model.MsgStatusItem
import com.salim.asanaksms.data.model.MsgStatusRequest
import com.salim.asanaksms.data.model.P2pResultItem
import com.salim.asanaksms.data.model.P2pSmsItem
import com.salim.asanaksms.data.model.P2pSmsRequest
import com.salim.asanaksms.data.model.RialCreditData
import com.salim.asanaksms.data.model.SendSmsRequest
import com.salim.asanaksms.data.model.TemplateItem
import com.salim.asanaksms.data.model.TemplateSmsRequest
import retrofit2.Response
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val metaMessage: String = "success") : ApiResult<T>()
    data class Error(val code: Int, val message: String, val rawBody: String? = null) : ApiResult<Nothing>()
}

class AsanakRepository(
    private val api: AsanakApiService = RetrofitClient.api
) {

    suspend fun sendSms(
        credentials: AccountCredentials,
        source: String,
        destination: String,
        message: String,
        sendToBlacklist: Boolean
    ): ApiResult<List<Long>> = execute {
        api.sendSms(
            SendSmsRequest(
                username = credentials.username,
                password = credentials.password,
                source = source.trim(),
                destination = destination.trim(),
                message = message,
                sendToBlacklist = if (sendToBlacklist) 1 else 0
            )
        )
    }

    suspend fun sendTemplate(
        credentials: AccountCredentials,
        templateId: Int,
        destination: String,
        parametersJson: String,
        sendToBlacklist: Boolean
    ): ApiResult<List<Long>> = execute {
        api.sendTemplate(
            TemplateSmsRequest(
                username = credentials.username,
                password = credentials.password,
                templateId = templateId,
                destination = destination.trim(),
                parameters = parametersJson,
                sendToBlacklist = if (sendToBlacklist) 1 else 0
            )
        )
    }

    suspend fun sendP2p(
        credentials: AccountCredentials,
        items: List<P2pSmsItem>
    ): ApiResult<List<P2pResultItem>> = execute {
        api.sendP2p(
            P2pSmsRequest(
                username = credentials.username,
                password = credentials.password,
                data = items
            )
        )
    }

    suspend fun getMessageStatus(
        credentials: AccountCredentials,
        msgIdsCsv: String
    ): ApiResult<List<MsgStatusItem>> = execute {
        api.getMessageStatus(
            MsgStatusRequest(
                username = credentials.username,
                password = credentials.password,
                msgid = msgIdsCsv.trim()
            )
        )
    }

    suspend fun getTemplateList(
        credentials: AccountCredentials
    ): ApiResult<List<TemplateItem>> = execute {
        api.getTemplateList(AuthRequest(credentials.username, credentials.password))
    }

    suspend fun getCredit(
        credentials: AccountCredentials
    ): ApiResult<CreditData> = execute {
        api.getCredit(AuthRequest(credentials.username, credentials.password))
    }

    suspend fun getRialCredit(
        credentials: AccountCredentials
    ): ApiResult<RialCreditData> = execute {
        api.getRialCredit(AuthRequest(credentials.username, credentials.password))
    }

    private suspend fun <T> execute(
        block: suspend () -> Response<ApiEnvelope<T>>
    ): ApiResult<T> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                val body = response.body()
                val meta = body?.meta
                if (meta != null && meta.isSuccess && body.data != null) {
                    ApiResult.Success(body.data, meta.message ?: "success")
                } else {
                    val statusCode = meta?.numericStatus ?: response.code()
                    ApiResult.Error(
                        code = statusCode,
                        message = AsanakErrorMapper.describe(statusCode, meta?.message)
                    )
                }
            } else {
                val errorText = response.errorBody()?.string()
                val parsedMeta = try {
                    val type = object : TypeToken<ApiEnvelope<Any>>() {}.type
                    RetrofitClient.gson.fromJson<ApiEnvelope<Any>>(errorText, type)?.meta
                } catch (_: Exception) {
                    null
                }
                val code = parsedMeta?.numericStatus?.takeIf { it > 0 } ?: response.code()
                ApiResult.Error(
                    code = code,
                    message = AsanakErrorMapper.describe(code, parsedMeta?.message),
                    rawBody = errorText
                )
            }
        } catch (_: IOException) {
            ApiResult.Error(
                code = -1,
                message = "خطا در اتصال به اینترنت یا سرور آسانک (sms.asanak.ir)."
            )
        } catch (e: Exception) {
            ApiResult.Error(
                code = -2,
                message = e.localizedMessage ?: "خطای غیرمنتظره در پردازش پاسخ سرور."
            )
        }
    }
}
