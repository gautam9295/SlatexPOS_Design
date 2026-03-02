package com.slatex.pos.presentation.features.order.payment.dialog.refund_dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.presentation.component.NumpadWithAnchor
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.textfield.CustomTextField
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens


@Composable
fun RefundDeletePaymentDialog(
    payment: OrderPaymentDetailsItem,
    isDeleteMode: Boolean = false,
    onDismiss: () -> Unit,
    onSubmit: (refundAmount: String, refundTip: String, reason: String) -> Unit,
    viewModel: RefundDeletePaymentViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()

    val title = if (isDeleteMode) "Delete Payment" else "Refund Payment"
    val amountPlaceholder = if (isDeleteMode) "Enter delete amount" else "Enter refund amount"
    val tipPlaceholder = if (isDeleteMode) "Enter delete tips" else "Enter refund tips"
    val reasonPlaceholder = if (isDeleteMode) "Enter delete reason" else "Enter refund reason"
    val submitButtonText = if (isDeleteMode) "Delete Payment" else "Refund Payment"

    LaunchedEffect(Unit) {
        viewModel.loadInitialData(payment)
        viewModel.resetState()
    }

    Dialog(
        onDismissRequest = {}) {

        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(AppDimens.padding24),
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding16)
            ) {

                /* ---------- HEADER ---------- */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "✕",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            viewModel.resetState()
                            onDismiss()
                        }
                    )
                }

                /* ---------- INFO ROW 1 (3 COLUMNS) ---------- */
                Row(modifier = Modifier.fillMaxWidth()) {

                    InfoColumn(
                        modifier = Modifier.weight(1f),
                        label = "Payment mode",
                        value = uiState.paymentMode
                    )

                    InfoColumn(
                        modifier = Modifier.weight(1f),
                        label = "Collected by",
                        value = uiState.collectedBy
                    )

                    InfoColumn(
                        modifier = Modifier.weight(1f),
                        label = "Collected on",
                        value = uiState.collectedOn
                    )
                }


                /* ---------- INFO ROW 2 (2 COLUMNS) ---------- */
                Row(modifier = Modifier.fillMaxWidth()) {

                    Spacer(modifier = Modifier.weight(1f))

                    InfoColumn(
                        modifier = Modifier.weight(1f),
                        label = "Amount",
                        value = uiState.amount
                    )

                    InfoColumn(
                        modifier = Modifier.weight(1f),
                        label = "Tip amount",
                        value = uiState.tipAmount
                    )
                }

                /* ---------- INPUT ROW ---------- */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding16)
                ) {

                    RefundNumpadField(
                        modifier = Modifier.weight(1f),
                        value = uiState.refundAmount,
                        placeholder = amountPlaceholder,
                        showPopup = uiState.refundDeletePaymentDialog == RefundDeletePaymentDialog.AMOUNT,
                        onShowPopup = { viewModel.showRefundPaymentDialog(RefundDeletePaymentDialog.AMOUNT) },
                        onDismissPopup = { viewModel.showRefundPaymentDialog(RefundDeletePaymentDialog.NONE) },
                        onValueChanged = viewModel::onRefundAmountChanged
                    )

                    RefundNumpadField(
                        modifier = Modifier.weight(1f),
                        value = uiState.refundTip,
                        placeholder = tipPlaceholder,
                        showPopup = uiState.refundDeletePaymentDialog == RefundDeletePaymentDialog.TIP,
                        onShowPopup = { viewModel.showRefundPaymentDialog(RefundDeletePaymentDialog.TIP) },
                        onDismissPopup = { viewModel.showRefundPaymentDialog(RefundDeletePaymentDialog.NONE) },
                        onValueChanged = viewModel::onRefundTipChanged
                    )
                }

                /* ---------- REASON ---------- */
                CustomTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = uiState.refundReason,
                    onValueChange = viewModel::onReasonChanged,
                    placeholder = reasonPlaceholder
                )

                /* ---------- ACTION ---------- */
                CustomButton(
                    text = submitButtonText,
                    bgColor = AppDarkBlue,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    onClick = {
                        onSubmit(
                            uiState.refundAmount,
                            uiState.refundTip,
                            uiState.refundReason
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun InfoColumn(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}


@Composable
private fun RefundNumpadField(
    modifier: Modifier,
    value: String,
    placeholder: String,
    showPopup: Boolean,
    onShowPopup: () -> Unit,
    onDismissPopup: () -> Unit,
    onValueChanged: (String) -> Unit
) {

    NumpadWithAnchor(
        modifier = modifier,
        showPopup = showPopup,
        anchor = { onPlaced ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned(onPlaced)
                    .clickable { onShowPopup() }
            ) {
                CustomTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = value,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    placeholder = placeholder
                )
            }
        },
        defaultValue = value,
        onDone = { newValue, dismiss ->
            onValueChanged(newValue)
            if (dismiss) onDismissPopup()
        },
        onDismiss = onDismissPopup
    )
}


