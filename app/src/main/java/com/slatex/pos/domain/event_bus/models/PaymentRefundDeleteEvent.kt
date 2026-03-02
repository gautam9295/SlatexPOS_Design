package com.slatex.pos.domain.event_bus.models

import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.event_bus.BaseEvent

data class PaymentRefundDeleteEvent(
    val selectedPaymentForRefund: OrderPaymentDetailsItem,
    val refundAmount: Double,
    val refundTips: Double,
    val reason: String,
    val isDelete: Boolean,
    val cashDrawerSessionId: String,
) : BaseEvent()
