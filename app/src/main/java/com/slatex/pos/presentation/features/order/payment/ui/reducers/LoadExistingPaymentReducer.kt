package com.slatex.pos.presentation.features.order.payment.ui.reducers

import androidx.compose.ui.graphics.Color
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.features.order.payment.ui.PaymentOptionsSection
import javax.inject.Inject


class LoadExistingPaymentReducer @Inject constructor(
    private val paymentTotalReducer: PaymentTotalReducer,
    private val paymentStatusReducer: PaymentStatusReducer,
    private val splitPaymentUseCase: SplitPaymentUseCase,
    private val myPrefs: MyPrefs
) {

    fun reduce(allOrderData: AllOrderData): PaymentLoadResult {

        val tenderPriceList = myPrefs
            .getList(MyPrefs.demonitisation_currency, String::class.java)
            .orEmpty()
            .map { it.toDoubleOrNull().toPriceString() }

        val totalResult = paymentTotalReducer.reduce(allOrderData)

        val (balanceDueTitle, balanceDueColor, amountDue) =
            reduceBalanceDue(allOrderData, totalResult.total)

        val splitResult = splitPaymentUseCase.processSplitData(allOrderData)

        return PaymentLoadResult(
            balanceDueTitle = balanceDueTitle,
            balanceDueColor = balanceDueColor,
            amountDue = amountDue,
            tenderPriceList = tenderPriceList,
            selectedPaymentOptionId = splitResult.selectedPaymentOptionId,
            splitOptionPayments = splitResult.splitOptionPayments,
            currentPaymentOptionSection =
                when (splitResult.selectedPaymentOptionId) {
                    3 -> PaymentOptionsSection.ShowEvenlySection
                    4 -> PaymentOptionsSection.ShowSplitBySeatSection
                    else -> PaymentOptionsSection.None
                },
        )
    }

    private fun reduceBalanceDue(
        allOrderData: AllOrderData,
        totalAmount: Double
    ): Triple<String, Color, String> {

        return when (val status = PaymentStatus.from(allOrderData.paymentStatus)) {

            PaymentStatus.PLACED,
            PaymentStatus.COMPLETED,
            PaymentStatus.VOID,
            PaymentStatus.REFUNDED,
            PaymentStatus.COMPLIMENTARY -> {
                paymentStatusReducer.reduce(status, totalAmount)
                    .let { Triple(it.first, it.second, totalAmount.toPriceString()) }
            }

            PaymentStatus.PARTIALLY_PAID -> {
                val result = paymentStatusReducer.partialPaidReducer(
                    allOrderData.orderPaymentDetails,
                    null,
                    allOrderData.totalBill
                )

                if (result.status == PaymentStatus.PARTIALLY_PAID && result.pendingAmount > 0) {
                    val pending = result.pendingAmount

                    val (title, color) = paymentStatusReducer.reduce(
                        PaymentStatus.PARTIALLY_PAID,
                        pending
                    )

                    Triple(title, color, pending.toPriceString())

                } else {
                    val (title, color) = paymentStatusReducer.reduce(
                        PaymentStatus.PARTIALLY_PAID,
                        totalAmount
                    )

                    Triple(title, color, totalAmount.toPriceString())
                }
            }
        }
    }
}

data class PaymentLoadResult(
    val balanceDueTitle: String = "",
    val balanceDueColor: Color = Color.Unspecified,
    val amountDue: String = 0.0.toPriceString(),
    val tenderPriceList: List<String> = emptyList(),
    val selectedPaymentOptionId: Int = 0,
    val splitOptionPayments: List<SplitOptionPayments> = emptyList(),
    val currentPaymentOptionSection: PaymentOptionsSection = PaymentOptionsSection.None,
)
