package com.slatex.pos.domain.data.payment

import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem


sealed class PaymentResponse {
    data class Success(
        val message: String,
        val orderPaymentDetailsItem: OrderPaymentDetailsItem?=null,
        /*  val elavonSuccess: ECLTransactionOutcome?=null,*/
    ) : PaymentResponse()

    data class Failure(
//        val errorCode: String,
        val errorMessage: String
    ) : PaymentResponse()
}