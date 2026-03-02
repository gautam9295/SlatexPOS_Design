package com.slatex.pos.domain.data.payment


interface PaymentHandler {
    fun processPayment(
        request: PaymentRequest,
        callback: PaymentCallback
    )
}
