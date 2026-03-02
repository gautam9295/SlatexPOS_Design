package com.slatex.pos.domain.data.payment

interface PaymentCallback {
    fun onSuccess(response: PaymentResponse.Success)
    fun onFailure(response: PaymentResponse.Failure)
}
