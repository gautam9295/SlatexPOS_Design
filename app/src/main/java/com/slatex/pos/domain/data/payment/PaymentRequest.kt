package com.slatex.pos.domain.data.payment

import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.event_bus.BaseEvent

data class PaymentRequest(
    val paymentType: PaymentType,
    val requestData: OrderPaymentDetailsItem?,
//    val branchPaymentId: String,
//    val branchPaymentType: String?,
//    val orderAmount: Double? = 0.0,
//    val tipAmount: String? = "0.0",
//    val invoiceId: String? = "",
//    val sessionId: String? = "",
//    val masterPaymentApiId: Int? = 0,
//    val terminalId: String? = null,
): BaseEvent()