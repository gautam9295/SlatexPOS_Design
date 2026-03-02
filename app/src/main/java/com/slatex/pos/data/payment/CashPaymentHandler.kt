package com.slatex.pos.data.payment

import com.slatex.pos.data.payment.common.PaymentBaseRepo
import com.slatex.pos.domain.data.payment.PaymentCallback
import com.slatex.pos.domain.data.payment.PaymentHandler
import com.slatex.pos.domain.data.payment.PaymentRequest
import com.slatex.pos.domain.data.payment.PaymentResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CashPaymentHandler @Inject constructor(
    private val paymentBaseRepo: PaymentBaseRepo
) : PaymentHandler {
    override fun processPayment(request: PaymentRequest, callback: PaymentCallback) {
        request.requestData?.let { cashRequestData ->
            paymentBaseRepo.insertOrderPaymentDetails(cashRequestData)
            callback.onSuccess(
                PaymentResponse.Success(
                    orderPaymentDetailsItem = cashRequestData,
                    message = "CashPaymentHandler payment successful"
                )
            )
        }
    }
}
