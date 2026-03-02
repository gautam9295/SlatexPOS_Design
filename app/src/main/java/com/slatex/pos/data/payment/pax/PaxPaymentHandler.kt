package com.slatex.pos.data.payment.pax

import com.slatex.pos.data.payment.common.PaymentBaseRepo
import com.google.gson.Gson
import com.slatex.pos.core.utils.Constants.PAYMENT_Failed
import com.slatex.pos.core.utils.Constants.PAYMENT_Initiated
import com.slatex.pos.core.utils.Constants.PAYMENT_Success
import com.slatex.pos.core.utils.DateUtil.getCurrentDateTimeUtc
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestamp
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.OrderTransactionHistoryDao
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.domain.data.nsd.MessageType
import com.slatex.pos.domain.data.payment.PaymentCallback
import com.slatex.pos.domain.data.payment.PaymentHandler
import com.slatex.pos.domain.data.payment.PaymentRequest
import com.slatex.pos.domain.data.payment.PaymentResponse
import com.slatex.pos.domain.dto.customer_facing.PaxPaymentRequestModel
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderTransactionHistory
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.PaxPaymentResponseEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaxPaymentHandler @Inject constructor(
    private val myPrefs: MyPrefs,
    private val tcpManager: TcpManager,
    private val paymentBaseRepo: PaymentBaseRepo,
    private val orderTransactionHistoryDao: OrderTransactionHistoryDao
) : PaymentHandler {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val gson = Gson()

    // Active payment requests (keyed by transactionSession or orderPaymentId)
    private val activePayments = mutableMapOf<String, PaymentContext>()

    init {
        // Subscribe ONCE
        EventBusCustom.subscribe<PaxPaymentResponseEvent>(
            tag = EventType.PAX_PAYMENT_EVENT,
            scope = scope
        ) { event ->
            handlePaymentResponse(event)
        }
    }

    override fun processPayment(
        request: PaymentRequest,
        callback: PaymentCallback
    ) {
        request.requestData?.let { requestData ->

            val orderTransactionHistory = OrderTransactionHistory(
                restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0],
                branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
                employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
                terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
                userId = 0,
                orderType = "",
                paymentToken = "",
                transactionId = "",
                transactionSession = requestData.transactionSession,
                transactionRequest = gson.toJson(requestData),
                transactionResponse = "",
                orderPaymentId = requestData.orderPaymentId,
                sessionId = requestData.sessionId,
                paidAmount = requestData.amount ?: 0.0,
                tipsAmount = requestData.tipsAmount ?: 0.0,
                refundedAmount = requestData.refundedAmount ?: 0.0,
                refundedTips = requestData.refundedTips ?: 0.0,
                masterPaymentId = requestData.masterPaymentId ?: 0,
                paymentStatus = PAYMENT_Initiated,
                localDateTime = getCurrentDateTimeUtc(),
                timestamp = getCurrentTimestamp(),
                isSync = true,
            )

            val insertedId =
                orderTransactionHistoryDao.insertTransactionHistory(orderTransactionHistory).toInt()

            // Save in active map so we can handle response later
            activePayments[requestData.transactionSession] = PaymentContext(
                requestData = requestData,
                insertedId = insertedId,
                callback = callback
            )

            if (myPrefs[MyPrefs.IS_PAX_DEVICE_AVAILABLE, "0"] == "1") {
                scope.launch {
                    val modelToPass = PaxPaymentRequestModel(
                        terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
                        transactionType = requestData.transactionType.toInt(),
                        requestData = orderTransactionHistory
                    )
                    val eventString = gson.toJson(modelToPass)
                    tcpManager.sendEvent(eventString, MessageType.PAX_PAYMENT_REQUEST)
                }
            }
        }
    }

    private fun handlePaymentResponse(event: PaxPaymentResponseEvent) {
        val sessionId = event.data.requestData?.transactionSession
            ?: return

        val context = activePayments[sessionId] ?: return
        val requestData = context.requestData
        val insertedId = context.insertedId
        val callback = context.callback

        if (event.data.transactionStatus) {
            Logger.i("Approved Amount :: ${event.data.responseData?.resultData?.amount}")
            val rawAmount = event.data.responseData?.resultData?.amount ?: "0"

            // Try parsing safely, default to 0.0 if invalid
            val approvedAmount = rawAmount.toDoubleOrNull()?.div(100) ?: 0.0

            val baseAmount = requestData.amount ?: 0.0
            val tipAmount = approvedAmount - baseAmount
            if (requestData.transactionType == "0") {
                requestData.transactionId = event.data.responseData?.resultData?.refNum ?: ""
            }
            val updatedRequestData =
                if (tipAmount > 0.0)
                    requestData.copy(tipsAmount = tipAmount)
                else
                    requestData

            Logger.i("requestData :: $updatedRequestData")

            callback.onSuccess(
                PaymentResponse.Success(
                    message = event.data.responseData?.message
                        ?: "Payment successfully completed",
                    orderPaymentDetailsItem = updatedRequestData
                )
            )
        } else {
            orderTransactionHistoryDao.updateTransactionHistoryById(
                id = insertedId,
                transactionId = event.data.responseData?.resultData?.refNum ?: "",
                transactionResponse = gson.toJson(event.data.responseData) ?: "",
                paymentStatus = PAYMENT_Failed,
                localDateTime = getCurrentDateTimeUtc(),
                sessionId = requestData.sessionId ?: "",
                isSync = false
            )
            callback.onFailure(
                PaymentResponse.Failure(
                    errorMessage = event.data.responseData?.message ?: "Something went wrong!"
                )
            )
        }

        // Remove from active requests so it doesn't get processed multiple times
        activePayments.remove(sessionId)
    }

    private data class PaymentContext(
        val requestData: OrderPaymentDetailsItem,
        val insertedId: Int,
        val callback: PaymentCallback
    )
}
