package com.slatex.pos.presentation.features.order.payment.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import com.slatex.pos.core.utils.extensions.toComposeColor
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import com.slatex.pos.presentation.component.NumpadWithAnchor
import com.slatex.pos.presentation.component.textfield.CustomTextField
import com.slatex.pos.presentation.features.order.payment.evenly.SplitEvenlyAction
import com.slatex.pos.presentation.features.order.payment.evenly.SplitEvenlySelector
import com.slatex.pos.presentation.features.order.payment.seat.ui.SplitBySeatSection
import com.slatex.pos.presentation.features.order.payment.seat.ui.SplitSeatAction
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.TableUnselected

@Composable
fun PaymentAmountRow(
    modifier: Modifier = Modifier,
    uiState: PaymentUiState,
    paymentModeList: List<PaymentDetails>,
    viewModel: PaymentViewModel,
    onPaymentModeClick: (PaymentDetails) -> Unit,
    onSplitEvenlyAction: (SplitEvenlyAction) -> Unit,
    onSplitSeatAction: (SplitSeatAction) -> Unit
) {

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(AppDimens.padding10),
        horizontalArrangement = Arrangement.spacedBy(AppDimens.padding10)
    ) {
        Column(
            modifier = Modifier
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(AppDimens.radius6)
                )
                .weight(7f)
                .fillMaxHeight()
        ) {
            PaymentAmountTenderSection(
                uiState = uiState,
                viewModel = viewModel
            )

            when (uiState.currentPaymentOptionSection) {
                PaymentOptionsSection.ShowEvenlySection -> {
                    val showButtons =
                        uiState.splitOptionPaymentsEvenly.all { (it.availableAmount ?: 0.0) > 0.0 }
                    SplitEvenlySelector(
                        selectedItem = uiState.selectedSplitEvenlyItem,
                        items = uiState.splitOptionPaymentsEvenly,
                        showCombineAddMore = showButtons,
                        onActionPerform = onSplitEvenlyAction
                    )
                }
                PaymentOptionsSection.ShowSplitBySeatSection -> {
                    val showButtons =
                        uiState.splitOptionPaymentsSeat.all { (it.availableAmount ?: 0.0) > 0.0 }
                    SplitBySeatSection(
                        selectedItem = uiState.selectedSplitSeatItem,
                        items = uiState.splitOptionPaymentsSeat,
                        showSeatBtn = showButtons,
                        onAction = onSplitSeatAction
                    )
                }
                else -> {}
            }
        }
        Box(
            modifier = Modifier
                .weight(3f)
                .fillMaxHeight()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(AppDimens.radius6)
                ),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppDimens.padding10),
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding10)
            ) {
                items(items = paymentModeList, key = {
                    it.branchPaymentId ?: 0
                }) { item ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(AppDimens.radius6))   // 🔑 clip first
                            .background(item.paymentBackgroundColor.toComposeColor())
                            .clickable {
                                onPaymentModeClick(item)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.referenceName.orEmpty(),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(
                                horizontal = AppDimens.padding6,
                                vertical = AppDimens.padding16
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentAmountTenderSection(
    uiState: PaymentUiState,
    viewModel: PaymentViewModel,
    modifier: Modifier = Modifier,
) {

    Column(
        modifier = modifier
            .padding(AppDimens.padding10)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding10),
            verticalAlignment = Alignment.Top
        ) {

            /* -------- Amount Due (25%) -------- */
            Box(modifier = Modifier.weight(3f)) {
                AmountDueColumn(uiState.amountDue)
            }

            /* -------- Tip (25%) -------- */
            Box(modifier = Modifier.weight(3f)) {
                NumpadInputColumn(
                    title = "Tip",
                    value = uiState.tip,
                    showPopup = uiState.paymentDialog == PaymentDialog.Tip,
                    onShowPopup = { viewModel.showPaymentDialog(PaymentDialog.Tip) },
                    onDismissPopup = { viewModel.showPaymentDialog(PaymentDialog.None) },
                    onValueChanged = { viewModel.onTipChanged(it) }
                )
            }

            /* -------- Amount Tendered (50%) -------- */
            Box(modifier = Modifier.weight(4f)) {
                NumpadInputColumn(
                    title = "Amount Tendered",
                    value = uiState.amountTendered,
                    showPopup = uiState.paymentDialog == PaymentDialog.Tendered,
                    onShowPopup = { viewModel.showPaymentDialog(PaymentDialog.Tendered) },
                    onDismissPopup = { viewModel.showPaymentDialog(PaymentDialog.None) },
                    onValueChanged = { viewModel.onAmountTenderChanged(it) }
                )
            }
        }
        Spacer(modifier = Modifier.height(AppDimens.padding10))
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding10),
            verticalArrangement = Arrangement.spacedBy(AppDimens.padding6)
        ) {
            items(uiState.tenderPriceList) { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = AppBgWhite,
                            shape = RoundedCornerShape(AppDimens.radius6)
                        )
                        .clickable {
                            viewModel.onTenderListClick(item)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(
                            horizontal = AppDimens.padding6,
                            vertical = AppDimens.padding16
                        )
                    )
                }
            }
        }
    }
}


@Composable
private fun AmountDueColumn(
    amount: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {

        Text(
            text = "Amount Due",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = AppDimens.padding3, start = AppDimens.padding6)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppDimens.drawerHeight52)
                .background(
                    color = TableUnselected,
                    shape = RoundedCornerShape(AppDimens.radius6)
                )
                .padding(vertical = AppDimens.padding3),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                modifier = Modifier.padding(start = AppDimens.padding7),
                text = amount,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
private fun NumpadInputColumn(
    title: String,
    value: String,
    showPopup: Boolean,
    onShowPopup: () -> Unit,
    onDismissPopup: () -> Unit,
    onValueChanged: (String) -> Unit
) {

    Column {

        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = AppDimens.padding3, start = AppDimens.padding6)
        )

        NumpadWithAnchor(
            showPopup = showPopup,
            isDouble = true,
            livePreview = true,
            maxLength = 7,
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
                        enabled = false
                    )
                }
            },
            defaultValue = value,
            onDone = { newValue, needDismiss ->
                onValueChanged(newValue)
                if (needDismiss) onDismissPopup()
            },
            onDismiss = onDismissPopup
        )
    }
}
