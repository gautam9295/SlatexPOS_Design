package com.slatex.pos.presentation.features.order.payment.payment_details

import androidx.compose.runtime.Immutable
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.order.enums.PaymentTransactionType

sealed interface PaymentDetailSectionAction {
    data class Refund(val id: String) : PaymentDetailSectionAction
    data class Delete(val id: String) : PaymentDetailSectionAction
}


@Immutable
data class PaymentDetailUiModel(
    val id: String,
    val mode: String,
    val totalAmount: String,
    val refundDeletedAmount: String,
    val tipAmount: String,
    val refundDeletedTipAmount: String,
    val transactionType: PaymentTransactionType,
    val isSwipeEnabled: Boolean
)

fun OrderPaymentDetailsItem.toUiModel(): PaymentDetailUiModel {
    val refundAmount =
        (deletedAmount + (refundedAmount ?: 0.0))
            .takeIf { it > 0.0 }
            ?.toPriceString()
            ?: ""

    val refundTip =
        (deletedTips + (refundedTips ?: 0.0))
            .takeIf { it > 0.0 }
            ?.toPriceString()
            ?: ""

    return PaymentDetailUiModel(
        id = localGenerateOrderPaymentId,
        mode = paymentMode.orEmpty(),
        totalAmount = amount.toPriceString(),
        refundDeletedAmount = refundAmount,
        tipAmount = tipsAmount.toPriceString(),
        refundDeletedTipAmount = refundTip,
        transactionType = PaymentTransactionType.from(transactionType),
        isSwipeEnabled = transactionType == "0"
    )
}
