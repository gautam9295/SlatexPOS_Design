package com.slatex.pos.presentation.features.order.payment.ui.reducers

import androidx.compose.ui.graphics.Color
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.theme.ButtonGreenColor
import com.slatex.pos.theme.orderCardVoidComplemantryStatusColour
import javax.inject.Inject
import kotlin.collections.filter

class PaymentStatusReducer @Inject constructor() {

    fun reduce(
        status: PaymentStatus, totalAmount: Double?
    ): Pair<String, Color> {

        val title = when (status) {

            PaymentStatus.COMPLETED -> "Paid"
            PaymentStatus.VOID -> "Void Order"
            PaymentStatus.REFUNDED -> "Refunded"
            PaymentStatus.COMPLIMENTARY -> "Complimentary"
            else -> {
                "Balance Due"
            }
        }
        val amountText = "$title (${(totalAmount ?: 0.0).toPriceString()})"

        val greenStatuses = setOf(PaymentStatus.COMPLETED, PaymentStatus.COMPLIMENTARY)
        val color = if (status in greenStatuses) {
            ButtonGreenColor
        } else {
            orderCardVoidComplemantryStatusColour
        }
        return Pair(amountText, color)
    }
    
    fun partialPaidReducer(
        oldOrderPaymentList: List<OrderPaymentDetailsItem>,
        newPayment: OrderPaymentDetailsItem?, // now nullable
        totalBill: Double?
    ): PaymentStatusResult {
        var sumA = oldOrderPaymentList.filter { it.transactionType == "0" }
            .sumOf { it.amount ?: 0.0 }
            .roundOff()

        var sumR = oldOrderPaymentList.filter { it.transactionType == "1" }
            .sumOf { it.amount ?: 0.0 }
            .roundOff()

        var sumD = oldOrderPaymentList.filter { it.transactionType == "2" }
            .sumOf { it.amount ?: 0.0 }
            .roundOff()

        newPayment?.let {
            when (it.transactionType) {
                "0" -> sumA += (it.amount ?: 0.0)
                "1" -> sumR += (it.amount ?: 0.0)
                "2" -> sumD += (it.amount ?: 0.0)
            }
        }

        val totalAmount = (totalBill ?: 0.0).roundOff()
        val previousPaid = (sumA - sumD).roundOff()
        val newTotalPaid = ((newPayment?.amount ?: 0.0)).roundOff()
        val pendingAmount = (totalAmount - previousPaid).roundOff()

        val status = when {
            newPayment == null -> { // ✅ Handle when no new payment
                when {
                    totalAmount == 0.0 -> PaymentStatus.PLACED
                    pendingAmount <= 0.0 -> PaymentStatus.COMPLETED
                    previousPaid > 0 && pendingAmount > 0 -> PaymentStatus.PARTIALLY_PAID
                    else -> PaymentStatus.PLACED
                }
            }

            newPayment.transactionType == "1" -> {
                when {
                    sumR >= totalAmount -> PaymentStatus.REFUNDED
                    previousPaid >= totalAmount -> PaymentStatus.COMPLETED
                    else -> PaymentStatus.PARTIALLY_PAID
                }
            } // Refund
            newPayment.transactionType == "2" -> when {
                totalAmount == 0.0 -> PaymentStatus.PLACED
                previousPaid > 0 && pendingAmount > 0 -> PaymentStatus.PARTIALLY_PAID
                else -> PaymentStatus.PLACED
            } // Deleted / Voided

            newPayment.transactionType == "3" -> PaymentStatus.PLACED   // COD pending
            newPayment.transactionType == "0" -> when {
                totalAmount == 0.0 -> PaymentStatus.COMPLETED
                pendingAmount <= 0.0 -> PaymentStatus.COMPLETED
                previousPaid > 0 && pendingAmount > 0 -> PaymentStatus.PARTIALLY_PAID
                else -> PaymentStatus.PLACED
            }

            else -> PaymentStatus.PLACED
        }

        return PaymentStatusResult(
            status = status,
            totalAmount = totalAmount,
            previousPaid = previousPaid,
            newTotalPaid = newTotalPaid,
            pendingAmount = pendingAmount
        )
    }
}

data class PaymentStatusResult(
    val status: PaymentStatus,
    val totalAmount: Double,
    val previousPaid: Double,
    val newTotalPaid: Double,
    val pendingAmount: Double
)