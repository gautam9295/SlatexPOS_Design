package com.slatex.pos.presentation.features.order.payment.ui.reducers

import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import jakarta.inject.Inject

class PaymentCalculator @Inject constructor() {

    fun payableAmount(
        tendered: Double,
        tip: Double,
        amountDue: Double
    ): Double {
        return if (tip > 0) {
            val afterDeduct = (tendered - tip)
            if (afterDeduct >= amountDue) {
                amountDue
            } else {
                if (tendered <= 0.0){
                    amountDue
                } else {
                    afterDeduct
                }

            }
//            (tendered - tip).takeIf { it >= 0 } ?: amountDue
        } else {
            if (tendered >= amountDue) {
                amountDue
            } else {
                tendered.takeIf { it > 0 } ?: amountDue
            }
        }
    }

    fun isOverPayment(
        paymentDetail: PaymentDetails,
        tendered: Double,
        amountDue: Double
    ): Boolean {
        return tendered > amountDue && paymentDetail.masterPaymentId == 1
    }
}
