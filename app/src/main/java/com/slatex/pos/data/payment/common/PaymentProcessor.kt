package com.slatex.pos.data.payment.common

import com.slatex.pos.di.ApplicationScope
import com.slatex.pos.domain.data.payment.PaymentCallback
import com.slatex.pos.domain.data.payment.PaymentHandler
import com.slatex.pos.domain.data.payment.PaymentRequest
import com.slatex.pos.domain.data.payment.PaymentResponse
import com.slatex.pos.domain.data.payment.PaymentType
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject

@ViewModelScoped
class PaymentProcessor @Inject constructor(
    private val handlers: Map<PaymentType, @JvmSuppressWildcards PaymentHandler>
) {

    fun processPayment(
        request: PaymentRequest,
        callback: PaymentCallback
    ) {
//        val handler = handlers[request.paymentType]
//            ?: throw IllegalArgumentException("Payment type ${request.paymentType} is not supported")
        val handler = handlers[request.paymentType]

        if (handler == null) {
            callback.onFailure(
                PaymentResponse.Failure(
                    errorMessage = "Unsupported payment type: ${request.paymentType}"
                )
            )

            return
        }
        handler.processPayment(request, callback)
    }
}