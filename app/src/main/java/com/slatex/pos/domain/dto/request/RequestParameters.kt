package com.slatex.pos.domain.dto.request

import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.model.offline_event.OfflineOrderStore
import retrofit2.http.Field
import retrofit2.http.Header

object RequestParameters {
    private val myPrefs = MyPrefs()

    private fun addCommon(hashMap: HashMap<String, String>) {
        hashMap["branch_terminal_id"] = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0].toText()
        hashMap["terminal_id"] = myPrefs[MyPrefs.TERMINAL_ID, 0].toText()
        hashMap["branch_id"] = myPrefs[MyPrefs.BRANCH_ID, 0].toText()
    }

    fun commonRequest(): HashMap<String, String> {
        val hashMap = HashMap<String, String>()
        addCommon(hashMap)
        return hashMap
    }

    fun loginRequest(username: String, password: String): HashMap<String, String> {
        val hashMap = HashMap<String, String>()
        hashMap["user_name"] = username
        hashMap["password"] = password
        return hashMap
    }

    fun getCashDrawerDetails(
        branchCashDrawerId: String,
        cashDrawerSessionId: String
    ): HashMap<String, String> {
        val hashMap = HashMap<String, String>()
        addCommon(hashMap)
        hashMap["branch_cashdrawer_id"] = branchCashDrawerId
        hashMap["cashdrawer_session_id"] = cashDrawerSessionId
        return hashMap
    }

    fun reSyncEventList(
        lastSyncTimestamp: String
    ): HashMap<String, String> {
        val hashMap = HashMap<String, String>()
        addCommon(hashMap)
        hashMap["last_sync_timestamp"] = lastSyncTimestamp
        return hashMap
    }

    fun generateTicketInvoice(
        employeeId: String,
        restaurantId: String,
        requestJson: String
    ): HashMap<String, String> {
        val hashMap = HashMap<String, String>()
        addCommon(hashMap)
        hashMap["employee_id"] = employeeId
        hashMap["restaurant_id"] = restaurantId
        hashMap["request_json"] = requestJson
        return hashMap
    }

    fun uploadOrder(request: OfflineOrderStore): HashMap<String, String> {
        val hashMap = HashMap<String, String>()
        addCommon(hashMap)
        request.apply {
            hashMap["local_generate_order_offline_sync_history_id"] =
                localGenerateOrderOfflineSyncHistoryId
            hashMap["restaurant_id"] = restaurantId.toString()
            hashMap["employee_id"] = employeeId.toString()
            hashMap["session_id"] = sessionId ?: ""
            hashMap["order_offline_json"] = orderOfflineJson ?: ""
            hashMap["local_sync_date_time"] = localSyncDateTime ?: ""
            hashMap["local_sync_timestamp"] = localSyncTimestamp ?: ""
            hashMap["app_version"] = appVersion ?: ""
            hashMap["last_ticket_no"] = lastTicketNo ?: ""
            hashMap["last_kot_number_id"] = lastKotNumberId ?: ""
//            hashMap["offline_sync_ids"] = offlineSyncIds.toString()
            hashMap["m_offline_sync_type_id"] = mOfflineSyncTypeId.toString()
        }
        return hashMap
    }


    fun getOrderListRequest(offset: Int): HashMap<String, String> {
        val hashMap = HashMap<String, String>()
        addCommon(hashMap)
        hashMap["req_filter_type"] = "0"
        hashMap["session_id"] = ""
        hashMap["fileter_date"] = DateUtil.getCurrentDateGmt()
        hashMap["filter_order_type"] = ""
        hashMap["search_key"] = ""
        hashMap["is_call_from_orderhistory"] = "0"
        hashMap["paging_offset"] = offset.toString()
        return hashMap
    }

    fun getSummaryRequest(reqTerminalId: Int, fromDate: String): HashMap<String, Any> {
        val hashMap = HashMap<String, Any>()
        hashMap["branch_id"] = myPrefs[MyPrefs.BRANCH_ID, 0]
        hashMap["terminal_id"] = myPrefs[MyPrefs.TERMINAL_ID, 0]
        hashMap["employee_id"] = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0]
        hashMap["restaurant_id"] = myPrefs[MyPrefs.RESTAURANT_ID, 0]
        hashMap["req_terminal_id"] = reqTerminalId
        hashMap["from_date"] = fromDate
        return hashMap
    }


    fun updateTerminalSettingsRequest(
        typeOfNumber: Int,
        primaryId: Int,
        value: String
    ): HashMap<String, Any> {
        val hashMap = HashMap<String, Any>()
        hashMap["branch_terminal_id"] = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0]
        hashMap["branch_id"] = myPrefs[MyPrefs.BRANCH_ID, 0]
        hashMap["terminal_id"] = myPrefs[MyPrefs.TERMINAL_ID, 0]
        hashMap["restaurant_id"] = myPrefs[MyPrefs.RESTAURANT_ID, 0]
        hashMap["type_of_number"] = typeOfNumber
        hashMap["primary_id"] = primaryId
        hashMap["value"] = value
        return hashMap
    }


    fun updateOrderModeRequest(
        mOrderModeId: Int,
        orderModeTitle: String,
        description: String,
        isActive: String
    ): HashMap<String, Any> {
        val hashMap = HashMap<String, Any>()
        hashMap["terminal_id"] = myPrefs[MyPrefs.TERMINAL_ID, 0]
        hashMap["branch_id"] = myPrefs[MyPrefs.BRANCH_ID, 0]
        hashMap["restaurant_id"] = myPrefs[MyPrefs.RESTAURANT_ID, 0]
        hashMap["employee_id"] = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0]
        hashMap["m_order_mode_id"] = mOrderModeId
        hashMap["order_mode_title"] = orderModeTitle
        hashMap["description"] = description
        hashMap["is_active"] = isActive
        return hashMap
    }


    fun getOrderHistoryRequest(
        reqFilterType: Int,
        date: String,
        orderType: String,
        search: String,
        pageNo: Int
    ): HashMap<String, Any> {
        val hashMap = HashMap<String, Any>()
        hashMap["branch_terminal_id"] = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0]
        hashMap["branch_id"] = myPrefs[MyPrefs.BRANCH_ID, 0]
        hashMap["terminal_id"] = myPrefs[MyPrefs.TERMINAL_ID, 0]
        hashMap["req_filter_type"] = reqFilterType
        hashMap["session_id"] = "" // as in old it is directly passed blank
        hashMap["fileter_date"] = date
        hashMap["filter_order_type"] = orderType
        hashMap["search_key"] = search
        hashMap["is_call_from_orderhistory"] = 1 // as in old it is directly passed blank
        hashMap["paging_offset"] = pageNo

        return hashMap
    }


    fun updateTableSettingsRequest(
        floorId: Int,
        floorLayoutJson: String
    ): HashMap<String, Any> {
        val hashMap = HashMap<String, Any>()
        hashMap["branch_terminal_id"] = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0]
        hashMap["branch_id"] = myPrefs[MyPrefs.BRANCH_ID, 0]
        hashMap["terminal_id"] = myPrefs[MyPrefs.TERMINAL_ID, 0]
        hashMap["branch_table_floor_id"] = floorId
        hashMap["floor_layout_json"] = floorLayoutJson
        return hashMap
    }


    fun eventWiseSyncRequest(
        mEventSyncListId: Int
    ): HashMap<String, Any> {
        val hashMap = HashMap<String, Any>()
        hashMap["branch_terminal_id"] = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0]
        hashMap["branch_id"] = myPrefs[MyPrefs.BRANCH_ID, 0]
        hashMap["terminal_id"] = myPrefs[MyPrefs.TERMINAL_ID, 0]
        hashMap["m_event_sync_list_id"] = mEventSyncListId
        return hashMap
    }


    fun updatePrinterSettingsRequest(
        printerId: Int,
        invoicePrinterType: Int,
        kotPrintType: Int,
        allowOrderType: String,
        isCashDrawerPrint: Int
    ): HashMap<String, Any> {
        val hashMap = HashMap<String, Any>()
        hashMap["branch_terminal_id"] = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0]
        hashMap["branch_id"] = myPrefs[MyPrefs.BRANCH_ID, 0]
        hashMap["terminal_id"] = myPrefs[MyPrefs.TERMINAL_ID, 0]
        hashMap["restaurant_id"] = myPrefs[MyPrefs.RESTAURANT_ID, 0]
        hashMap["printer_id"] = printerId
        hashMap["invoice_printer_type"] = invoicePrinterType
        hashMap["kot_print_type"] = kotPrintType
        hashMap["allow_order_type"] = allowOrderType
        hashMap["is_cashdrawer_print"] = isCashDrawerPrint
        return hashMap
    }

    fun paymentRefundRequest(
        sessionId: String,
        paymentsFromWebsite: List<OrderPaymentDetailsItem>,
        refundType: Int
    ): HashMap<String, Any> {
        val hashMap = HashMap<String, Any>()
        hashMap["branch_id"] = myPrefs[MyPrefs.BRANCH_ID, 0]
        hashMap["terminal_id"] = myPrefs[MyPrefs.TERMINAL_ID, 0]
        hashMap["employee_id"] = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0]
        hashMap["session_id"] = sessionId
        hashMap["transaction_session"] =  paymentsFromWebsite.first().transactionSession
        hashMap["master_payment_id"] = (paymentsFromWebsite.first().masterPaymentId ?: 0).toString()
        hashMap["refund_amount"] = paymentsFromWebsite.first().amount ?: 0.00
        hashMap["tips_amount"] = paymentsFromWebsite.first().tipsAmount ?: 0.00
        hashMap["order_payment_id"] = paymentsFromWebsite.first().orderPaymentId ?: 0
        hashMap["refund_type"] = refundType
        hashMap["transaction_id"] = paymentsFromWebsite.first().transactionId ?: ""
        hashMap["payment_token"] = paymentsFromWebsite.first().transactionId ?: ""
        return hashMap
    }


}