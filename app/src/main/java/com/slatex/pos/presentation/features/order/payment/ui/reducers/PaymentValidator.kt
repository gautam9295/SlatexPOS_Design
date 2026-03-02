package com.slatex.pos.presentation.features.order.payment.ui.reducers

import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Util
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import javax.inject.Inject

class PaymentValidator @Inject constructor(
    private val myPrefs: MyPrefs
) {

    fun validate(
        paymentDetail: PaymentDetails,
        enteredAmount: Double,
        tipAmount: Double
    ): ValidationResult {

        if (enteredAmount != 0.0 && tipAmount != 0.0 && tipAmount >= enteredAmount) {
            return ValidationResult.Error(
                "Invalid Amount Tendered",
                "Please enter Amount Tendered above Tips"
            )
        }

        if (paymentDetail.masterPaymentId == 2 &&
            paymentDetail.mPaymentDeviceModelId == "2" &&
            !Util.isOnline(MyApp.appContext)
        ) {
            return ValidationResult.Error(
                "No Internet Connection",
                "You are currently offline. Please check your internet connection and try again"
            )
        }

        return ValidationResult.Success
    }
}

sealed class ValidationResult {
    object Success : ValidationResult()
    data class Error(val title: String, val message: String) : ValidationResult()
}
