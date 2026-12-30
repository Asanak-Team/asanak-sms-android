package com.salim.asanaksms.data.api

import com.salim.asanaksms.data.model.ApiEnvelope
import com.salim.asanaksms.data.model.AuthRequest
import com.salim.asanaksms.data.model.CreditData
import com.salim.asanaksms.data.model.MsgStatusItem
import com.salim.asanaksms.data.model.MsgStatusRequest
import com.salim.asanaksms.data.model.P2pResultItem
import com.salim.asanaksms.data.model.P2pSmsRequest
import com.salim.asanaksms.data.model.RialCreditData
import com.salim.asanaksms.data.model.SendSmsRequest
import com.salim.asanaksms.data.model.TemplateItem
import com.salim.asanaksms.data.model.TemplateSmsRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

/**
 * Complete Retrofit service mapping all 7 endpoints from Asanak SMS API Postman docs:
 * Base URL: https://sms.asanak.ir/webservice/v2rest/
 */
interface AsanakApiService {

    @Headers("Accept: application/json", "Content-Type: application/json")
    @POST("sendsms")
    suspend fun sendSms(
        @Body request: SendSmsRequest
    ): Response<ApiEnvelope<List<Long>>>

    @Headers("Accept: application/json", "Content-Type: application/json")
    @POST("template")
    suspend fun sendTemplate(
        @Body request: TemplateSmsRequest
    ): Response<ApiEnvelope<List<Long>>>

    @Headers("Accept: application/json", "Content-Type: application/json")
    @POST("p2psendsms")
    suspend fun sendP2p(
        @Body request: P2pSmsRequest
    ): Response<ApiEnvelope<List<P2pResultItem>>>

    @Headers("Accept: application/json", "Content-Type: application/json")
    @POST("msgstatus")
    suspend fun getMessageStatus(
        @Body request: MsgStatusRequest
    ): Response<ApiEnvelope<List<MsgStatusItem>>>

    @Headers("Accept: application/json", "Content-Type: application/json")
    @POST("templatelist")
    suspend fun getTemplateList(
        @Body request: AuthRequest
    ): Response<ApiEnvelope<List<TemplateItem>>>

    @Headers("Accept: application/json", "Content-Type: application/json")
    @POST("getcredit")
    suspend fun getCredit(
        @Body request: AuthRequest
    ): Response<ApiEnvelope<CreditData>>

    @Headers("Accept: application/json", "Content-Type: application/json")
    @POST("getrialcredit")
    suspend fun getRialCredit(
        @Body request: AuthRequest
    ): Response<ApiEnvelope<RialCreditData>>
}
