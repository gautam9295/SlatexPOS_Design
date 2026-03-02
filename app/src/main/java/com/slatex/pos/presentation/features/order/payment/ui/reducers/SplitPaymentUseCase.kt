package com.slatex.pos.presentation.features.order.payment.ui.reducers

import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import javax.inject.Inject
import kotlin.collections.get

class SplitPaymentUseCase @Inject constructor() {

    fun processSplitData(allOrderData: AllOrderData): SplitResult {
        var selectedPayOption = 0

        if (allOrderData.orderPaymentDetails.isEmpty()) {
            return SplitResult(selectedPayOption, emptyList())
        }

        if (allOrderData.splitOptionPayments.isEmpty()) {
            if (allOrderData.paymentStatus == PaymentStatus.PLACED.value) {
                return SplitResult(0, emptyList())
            }
            return SplitResult(selectedPayOption, emptyList())
        }

//        if (allOrderData.paymentStatus == PaymentStatus.COMPLETED.value) {
            selectedPayOption =
                allOrderData.splitOptionPayments.first().mSplitOptionId ?: 0
//        }

        val sumBySession = calculateSessionSums(allOrderData.orderPaymentDetails)

        val updatedSplits = allOrderData.splitOptionPayments.map { splitPayment ->
            splitPayment.copy(
                availableAmount = calculatePendingAmount(splitPayment, sumBySession)
            )
        }

        return SplitResult(
            selectedPaymentOptionId = selectedPayOption,
            splitOptionPayments = updatedSplits
        )
    }

    private fun calculateSessionSums(
        details: List<OrderPaymentDetailsItem>
    ): Map<String, SessionSums> {

        return details
            .groupBy { it.splitOptionSessionId ?: ""}
            .mapValues { (_, list) ->

                val sumA = list
                    .filter { it.transactionType == "0" }
                    .sumOf { it.amount ?: 0.0 }

                val sumR = list
                    .filter { it.transactionType == "1" }
                    .sumOf { it.amount ?: 0.0 }

                val sumD = list
                    .filter { it.transactionType == "2" }
                    .sumOf { it.amount ?: 0.0 }

                SessionSums(
                    sumA = sumA.roundOff(),
                    sumR = sumR.roundOff(),
                    sumD = sumD.roundOff()
                )
            }
    }

    private fun calculatePendingAmount(
        splitPayment: SplitOptionPayments,
        sessionSums: Map<String, SessionSums>
    ): Double {

        val sessionId = splitPayment.splitOptionSessionId
        val sums = sessionSums[sessionId] ?: SessionSums()

        val totalAmount = splitPayment.totalAmount ?: 0.0
        val grossAmount = (totalAmount - sums.sumR).roundOff()

        val allTotal = sums.sumA - sums.sumR - sums.sumD
        val pendingAmount = (grossAmount - allTotal).roundOff()

        return pendingAmount
    }
}
data class SplitResult(
    val selectedPaymentOptionId: Int,
    val splitOptionPayments: List<SplitOptionPayments>
)
data class SessionSums(
    val sumA: Double = 0.0,
    val sumR: Double = 0.0,
    val sumD: Double = 0.0
)
