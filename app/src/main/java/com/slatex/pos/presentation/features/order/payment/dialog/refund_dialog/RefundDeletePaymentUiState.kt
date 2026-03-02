package com.slatex.pos.presentation.features.order.payment.dialog.refund_dialog


import androidx.compose.runtime.Stable

@Stable
data class RefundDeletePaymentUiState(
    val refundAmount: String = "",
    val refundTip: String = "",
    val refundReason: String = "",
    val refundDeletePaymentDialog: RefundDeletePaymentDialog = RefundDeletePaymentDialog.NONE,

    //for display purpose only
    val paymentMode :String = "",
    val collectedBy :String = "",
    val collectedOn :String = "",
    val amount :String = "",
    val tipAmount :String = "",
)

enum class RefundDeletePaymentDialog {
    NONE,AMOUNT, TIP
}
