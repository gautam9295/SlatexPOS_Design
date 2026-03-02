package com.slatex.pos.data.remote

import com.slatex.pos.domain.dto.response.auth.LoginResponse
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetailResponse
import com.slatex.pos.domain.dto.response.event.DataEventResponse
import com.slatex.pos.domain.dto.response.local_sync.UploadEventResponse
import com.slatex.pos.domain.dto.response.order.GenerateInvoiceNo
import com.slatex.pos.domain.dto.response.order.OrderResponse
import com.slatex.pos.domain.dto.response.summary.SummaryResponse
import com.slatex.pos.domain.dto.response.sync.OrderMode
import com.slatex.pos.domain.dto.response.sync.SyncResponse
import com.slatex.pos.domain.order.models.AllOrderData
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

interface ApiService {

    companion object {
        const val AUTHENTICATE = "/terminal/authenticateTerminalLogin"
        const val LOGOUT = "/terminal/logoutTerminal"
        const val SYNC_TERMINAL = "/terminal/syncTerminal"
        const val GET_ORDER_LIST = "/terminal/getOrderEventList"
        const val UPLOAD_ORDER = "/terminal/uploadOrder"
        const val GENERATE_TICKET_INVOICE = "/terminal/generateTicketInvoice"
        const val RESYNC_EVENT_LIST = "/terminal/reSyncEventList"
        const val GET_CASHDRAWER_DETAILS = "cashdrawer/getRunningcashdrawerdata"

        const val GET_SUMMARY = "/summary/getSummary"
        const val UPDATE_TERMINAL_SETTING = "/terminal/updateTerminalsetting"
        const val UPDATE_ORDER_MODE = "/terminal/addUpdateOrderMode"
        const val GET_ORDER_HISTORY = "/terminal/getOrderHistoryList"
        const val UPDATE_TABLE_SETTING = "/terminal/updateTablesetting"
        const val EVENT_WISE_SYNC_TERMINAL = "/terminal/eventwiseSyncTerminal"
        const val UPDATE_PRINTER_SETTINGS = "/terminal/updatePrinterSetting"

        const val PAYMENT_REFUND_TRANSACTION = "/payments/refundtransaction"

    }


    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(AUTHENTICATE)
    suspend fun login(@FieldMap params: Map<String, String>): NetworkResponse<AppResponse<LoginResponse>>

    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(SYNC_TERMINAL)
    suspend fun syncTerminal(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<SyncResponse>>

    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(GET_ORDER_LIST)
//    suspend fun getOrderList(@FieldMap params: Map<String, @JvmSuppressWildcards Any>): NetworkResponse<AppResponse<OrderResponse>>
    suspend fun getOrderList(@FieldMap params: Map<String, @JvmSuppressWildcards Any>): NetworkResponse<AppResponse<List<AllOrderData>>>

    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(GET_CASHDRAWER_DETAILS)
    suspend fun getCashDrawerDetails(@FieldMap params: Map<String, @JvmSuppressWildcards Any>): NetworkResponse<AppResponse<CashDrawerDetailResponse>>

    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(RESYNC_EVENT_LIST)
    suspend fun reSyncEventList(@FieldMap params: Map<String, @JvmSuppressWildcards Any>): NetworkResponse<AppResponse<List<DataEventResponse>>>


    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(LOGOUT)
    suspend fun logOut(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<LoginResponse>>

    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(UPLOAD_ORDER)
    suspend fun uploadOrder(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<UploadEventResponse>>


    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(GENERATE_TICKET_INVOICE)
    suspend fun generateTicketInvoice(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<List<GenerateInvoiceNo>>>

    @FormUrlEncoded
    @POST(GET_SUMMARY)
    suspend fun getSummary(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<SummaryResponse>>


    @FormUrlEncoded
    @POST(UPDATE_TERMINAL_SETTING)
    suspend fun updateTerminalSetting(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<LoginResponse>>


    @FormUrlEncoded
    @POST(UPDATE_ORDER_MODE)
    suspend fun updateOrderMode(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<OrderMode>>

    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(GET_ORDER_HISTORY)
    suspend fun getOrderHistory(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<List<AllOrderData>>>

    @FormUrlEncoded
    @Headers("Content-Type: application/x-www-form-urlencoded")
    @POST(UPDATE_TABLE_SETTING)
    suspend fun updateTableSetting(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<LoginResponse>>


    @FormUrlEncoded
    @POST(EVENT_WISE_SYNC_TERMINAL)
    suspend fun eventWiseSyncTerminal(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ):NetworkResponse<AppResponse<SyncResponse>>


    @FormUrlEncoded
    @POST(UPDATE_PRINTER_SETTINGS)
    suspend fun updatePrinterSetting(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<LoginResponse>>


    @FormUrlEncoded
    @POST(PAYMENT_REFUND_TRANSACTION)
    suspend fun paymentRefund(
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): NetworkResponse<AppResponse<LoginResponse>>
}