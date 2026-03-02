package com.slatex.pos.presentation.features.order.payment.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.core.utils.extensions.toPriceDouble
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.button.CustomIconButton
import com.slatex.pos.presentation.component.dialog.CustomAlertDialog
import com.slatex.pos.presentation.component.layout.CustomOverlayBox
import com.slatex.pos.presentation.features.dashboard.summary.TabCard
import com.slatex.pos.presentation.features.order.dialogs.payment_options_dialog.InvoicePrintOptionsDialog
import com.slatex.pos.presentation.features.order.payment.dialog.ChangeDueDialog
import com.slatex.pos.presentation.features.order.payment.dialog.PaymentSuccessDialog
import com.slatex.pos.presentation.features.order.payment.seat.dialog.SplitBySeatDialog
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens

@Composable
fun PaymentScreen(
    viewModel: PaymentViewModel = hiltViewModel(),
    allOrderData: AllOrderData,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val paymentModeList by viewModel.paymentModeState.collectAsStateWithLifecycle()

//    LaunchedEffect(Unit) {
//        viewModel.loadExistingData(allOrderData)
//    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBgWhite)
    ) {

        /* ---------- Header ---------- */
        Row(
            modifier = Modifier
                .padding(vertical = AppDimens.padding12)
                .fillMaxWidth()
                .padding(horizontal = AppDimens.padding12),
            verticalAlignment = Alignment.CenterVertically
        ) {

            CustomIconButton(
                modifier = Modifier.size(AppDimens.iconSize40),
                icon = R.drawable.ic_back_arrow,
                iconSize = AppDimens.iconSize16,
                iconColor = Color.White,
                bgColor = AppDarkBlue,
                onClick = onBack
            )

            Text(
                text = "Payment",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = AppDimens.padding24)
            )

            Card(
                modifier = Modifier
                    .padding(start = AppDimens.padding24),
                shape = RoundedCornerShape(AppDimens.radius6),
                colors = CardDefaults.cardColors(
                    containerColor = uiState.balanceDueColor
                ),
            ) {
                Text(
                    text = uiState.balanceDueTitle,
                    modifier = Modifier
                        .wrapContentWidth()
                        .padding(vertical = AppDimens.padding8, horizontal = AppDimens.padding40),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        /* ---------- Order Info ---------- */
        OrderInfoCard(
            allOrderData = allOrderData,
            modifier = Modifier.padding(vertical = AppDimens.padding10)
        )

        // Split options column
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = modifier
                    .padding(horizontal = AppDimens.padding10)
                    .fillMaxWidth()
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(AppDimens.radius6)
                    )
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = AppDimens.padding8,
                            vertical = AppDimens.padding12
                        ),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding6)
                ) {
                    itemsIndexed(
                        items = uiState.paymentOptionList,
                        key = { _, paymentOption ->
                            paymentOption.splitOptionName ?: ""
                        }) { _, paymentOption ->
                        TabCard(
                            title = paymentOption.splitOptionName.orEmpty(),
                            hasRoleAccess = paymentOption.hasRoleAccess,
                            selected = paymentOption.mSplitOptionId == uiState.selectedPaymentOptionId,
                            onClick = {
                                if (paymentOption.hasRoleAccess) {
                                    viewModel.onPaymentOptionSelected(paymentOption)
                                }
                            }
                        )
                    }
                }
            }
            val showPayOptionOverlay =
                when (PaymentStatus.from(uiState.allOrderData?.paymentStatus ?: 1)) {
                    PaymentStatus.PLACED -> false
                    PaymentStatus.PARTIALLY_PAID -> true
                    PaymentStatus.COMPLETED -> true
                    PaymentStatus.VOID -> true
                    PaymentStatus.REFUNDED -> true
                    PaymentStatus.COMPLIMENTARY -> true
                }
            if (showPayOptionOverlay) {
                CustomOverlayBox(
                    modifier = Modifier
                        .padding(horizontal = AppDimens.padding10)
                )
            }
        }
        // Payment Amount Row
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            /* ---------- Payment Amount Card ---------- */
            PaymentAmountRow(
                uiState = uiState,
                paymentModeList = paymentModeList,
                viewModel = viewModel,
                onPaymentModeClick = {
                    viewModel.handlePaymentClick(it)
                },
                onSplitEvenlyAction = {
                    viewModel.onSplitEvenlyAction(it)
                },
                onSplitSeatAction = {
                    viewModel.onSplitItemAction(it)
                }
            )

            val paymentStarted =
                when (PaymentStatus.from(uiState.allOrderData?.paymentStatus ?: 1)) {
                    PaymentStatus.PLACED -> false
                    PaymentStatus.PARTIALLY_PAID -> false
                    PaymentStatus.COMPLETED -> true
                    PaymentStatus.VOID -> true
                    PaymentStatus.REFUNDED -> true
                    PaymentStatus.COMPLIMENTARY -> true
                }
            if (paymentStarted) {

                CustomOverlayBox(
                    modifier = Modifier
                        .padding(AppDimens.padding10)
                )
            }
        }

        // region dialog
        when (val data = uiState.paymentDialog) {
            PaymentDialog.None -> Unit
            PaymentDialog.Tip -> Unit
            is PaymentDialog.Tendered -> Unit
            is PaymentDialog.SplitBySeat -> {
                if (uiState.allOrderData != null) {
                    SplitBySeatDialog(
                        initialItem = uiState.splitOptionPaymentsSeat,
                        allOrderData = uiState.allOrderData!!,
//                        items = uiState.updatedSplitBySeatItems.ifEmpty { uiState.splitBySeatItems },
                        onDismiss = { viewModel.showPaymentDialog(PaymentDialog.None) },
                        onDone = { splitItems, updatedItems ->
                            viewModel.onSplitBySeatDialogDone(splitItems, updatedItems)
                        }
                    )
                }
            }

            is PaymentDialog.ChangeDue -> {
                ChangeDueDialog(
                    dataForPayment = data.dataForPayment,
                    title = data.title,
                    onDismiss = {
                        viewModel.showPaymentDialog(PaymentDialog.None)
                    },
                    onNoReceipt = {
                        if (data.isForOverDue && data.paymentDetail != null) {
                            viewModel.onChangeDueDialogButtonClick(
                                isReceipt = false,
                                dataForPayment = data.dataForPayment
                            )
                        } else {
                            //balance Due
                            if (data.allOrderData != null) {
                                viewModel.onBalanceDueDialogButtonClick(
                                    isReceipt = false,
                                    updatedOrder = data.allOrderData,
                                    dataForPayment = data.dataForPayment
                                )
                            }
                        }
                    },
                    onReceipt = {
                        if (data.isForOverDue && data.paymentDetail != null) {
                            viewModel.onChangeDueDialogButtonClick(
                                isReceipt = true,
                                dataForPayment = data.dataForPayment
                            )
                        } else {
                            //balance Due
                            if (data.allOrderData != null) {
                                viewModel.onBalanceDueDialogButtonClick(
                                    isReceipt = true,
                                    updatedOrder = data.allOrderData,
                                    dataForPayment = data.dataForPayment
                                )
                            }
                        }
                    }
                )
            }

            is PaymentDialog.PaymentSuccess -> {
                PaymentSuccessDialog(
                    amount = "$87.00",
                    changeAmount = "$0.00",
                    onDismiss = {
                        viewModel.showPaymentDialog(PaymentDialog.None)
                    }
                )
            }

        }
        // end region

        // region invoice Print dialog

        if (uiState.allOrderData != null) {
            when (val state = uiState.invoicePrintOptionDialog) {
                is InvoicePrintOptionDialog.SeatInvoice -> {
                    InvoicePrintOptionsDialog(
                        title = "Invoice Print Options",
                        paymentList = state.seats,
                        onDismiss = { viewModel.dismissInvoicePrintOptionDialog() },
                        onCombine = {
                            viewModel.onInvoicePrintDialogEvent(
                                InvoicePrintOptionDialogButtonEvent.Combine(
                                    uiState.allOrderData!!
                                )
                            )
                        },
                        onPrintBySeat = {
                            viewModel.onInvoicePrintDialogEvent(
                                InvoicePrintOptionDialogButtonEvent.PrintBySeat(
                                    uiState.allOrderData!!
                                )
                            )
                        },
                        onPrintSelectedSeats = { seatNoList ->
                            viewModel.onInvoicePrintDialogEvent(
                                InvoicePrintOptionDialogButtonEvent.PrintSelectedSeats(
                                    uiState.allOrderData!!,
                                    seatNoList
                                )
                            )

                        }
                    )
                }

                else -> Unit
            }
        }
        // end region

    }
    uiState.alertDialog?.let {
        CustomAlertDialog(
            title = it.title,
            body = it.message,
            positiveButtonText = it.positiveText,
            negativeButtonText = it.negativeText.takeIf { it != null } ?: "",
            positiveCallback = it.onPositiveClick,
            negativeCallback = it.onNegativeClick,
            onDismiss = {}
        )
    }

    uiState.loadingDialog?.let {
        LoadingView(
            msg = it.message,
            isShowCancelBtn = it.isCancelable,
            onDismiss = {
                viewModel.dismissLoadingDialog()
            }
        )
    }
}

@Composable
fun OrderInfoCard(
    allOrderData: AllOrderData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = AppDimens.padding8
            ),
        shape = RoundedCornerShape(AppDimens.radius6),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding8),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f),
            ) {
                // 🧾 Invoice
                IconWithText(
                    modifier = Modifier,
                    icon = R.drawable.ic_order_invoice,
                    text = allOrderData.invoiceNo?.takeIf { it.isNotBlank() } ?: "-"
                )
                // 🎟 Ticket
                IconWithText(
                    modifier = Modifier,
                    icon = R.drawable.ic_ticket,
                    text = allOrderData.ticketNo?.takeIf { it.isNotBlank() }
                        ?.let { "# $it" } ?: "-"
                )
            }

            // 🍽 Table (visible only if tableId != 0)
            if (allOrderData.tableId != null && allOrderData.tableId != 0) {
                IconWithText(
                    modifier = Modifier.weight(1f),
                    icon = R.drawable.ic_order_header_dinein,
                    text = allOrderData.tableName ?: "-"
                )
            }


            Column(
                modifier = Modifier.weight(1f),
            ) {
                // 👤 User
                IconWithText(
                    icon = R.drawable.ic_user,
                    text = allOrderData.userName?.takeIf { it.isNotBlank() }
                        ?: "Customer Name",
                    modifier = Modifier,
                )

                // 📞 Phone
                IconWithText(
                    icon = R.drawable.ic_phone,
                    text = allOrderData.phoneNumber?.takeIf { it.isNotBlank() }
                        ?: "(XXX) XXX XXXX",
                    modifier = Modifier
                )
            }
        }
    }
}


@Composable
private fun IconWithText(
    modifier: Modifier,
    icon: Int,
    text: String,
) {
    Row(
        modifier = modifier
            .padding(end = AppDimens.padding6),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            painter = painterResource(icon),
            contentDescription = "",
            tint = Color.Black,
            modifier = Modifier.size(AppDimens.iconSize16)
        )

        Spacer(modifier = Modifier.width(AppDimens.padding8))

        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.Black,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            modifier = Modifier.padding(start = AppDimens.padding3)
        )
    }
}

