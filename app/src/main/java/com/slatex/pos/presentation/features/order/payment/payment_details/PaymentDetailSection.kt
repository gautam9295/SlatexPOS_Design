package com.slatex.pos.presentation.features.order.payment.payment_details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.slatex.pos.R
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.toPriceDouble
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.order.enums.PaymentTransactionType
import com.slatex.pos.presentation.component.dividers.CustomDivider
import com.slatex.pos.presentation.component.swipe.ActionIcon
import com.slatex.pos.presentation.component.swipe.SwipeToRevealSide
import com.slatex.pos.presentation.component.swipe.SwipeableItemWithActions
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AppRed
import com.slatex.pos.theme.ButtonGreenColor
import com.slatex.pos.theme.TakeAwayTabBadgeColor
import com.slatex.pos.theme.TakeAwayTabBgColor
import com.slatex.pos.theme.WebTabBgColor
import com.slatex.pos.theme.orderCardCompletedStatusColour

@Composable
fun PaymentDetailSection(
    modifier: Modifier = Modifier,
    itemList: List<OrderPaymentDetailsItem>,
    paymentDetailSectionAction: (PaymentDetailSectionAction) -> Unit = {},
) {
    // 🔥 Map once, not per recomposition of each row
    val uiList = remember(itemList) {
        itemList.map { it.toUiModel() }
    }

    Column(modifier = modifier) {
        PaymentDetailHeader()

        CustomDivider(
            modifier = Modifier.padding(horizontal = AppDimens.padding8),
        )

        PaymentDetailListSection(
            itemList = uiList,
            paymentDetailSectionAction = paymentDetailSectionAction
        )
    }
}


@Composable
fun PaymentDetailHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                vertical = AppDimens.padding8,
                horizontal = AppDimens.padding16
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(5f),
            text = "Mode",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold
            ),
        )
        Text(
            modifier = Modifier.weight(2.5f),
            text = "Amount",
            style = MaterialTheme.typography.bodyMedium.copy(
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            ),
        )
        Text(
            modifier = Modifier.weight(2.5f),
            text = "Tip",
            style = MaterialTheme.typography.bodyMedium.copy(
                textAlign = TextAlign.End,
                fontWeight = FontWeight.Bold
            ),
        )
    }
}

@Composable
fun PaymentDetailListSection(
    modifier: Modifier = Modifier,
    itemList: List<PaymentDetailUiModel>,
    paymentDetailSectionAction: (PaymentDetailSectionAction) -> Unit
) {
    var openedItemId by remember { mutableStateOf<Pair<String, SwipeToRevealSide>?>(null) }
    var swipeResetKey by remember { mutableIntStateOf(0) }

    val listState = rememberLazyListState()

    LazyColumn(
        modifier = modifier.clipToBounds(),
        state = listState
    ) {
        itemsIndexed(
            items = itemList,
            key = { _, item -> item.id }
        ) { index, item ->

            val backgroundColor = if (index % 2 == 0) Color.White else AppBgWhite

            val differenceInAmount = (item.totalAmount.toPriceDouble()) - (item.refundDeletedAmount.toPriceDouble())
            val differenceInTip = (item.tipAmount.toPriceDouble()) - (item.refundDeletedTipAmount.toPriceDouble())

            SwipeableItemWithActions(
                modifier = Modifier.fillMaxWidth(),
                revealedSide = if (openedItemId?.first == item.id)
                    openedItemId?.second ?: SwipeToRevealSide.START
                else
                    SwipeToRevealSide.NONE,
                isSwipeEnabled = item.isSwipeEnabled  && (differenceInAmount > 0.0 || differenceInTip > 0.0),
                resetKey = swipeResetKey,
                startActions = {
                    RefundAction {
                        paymentDetailSectionAction(
                            PaymentDetailSectionAction.Refund(item.id)
                        )
                        swipeResetKey++
                        openedItemId = null
                    }
                },
                endActions = {
                    DeleteAction {
                        paymentDetailSectionAction(
                            PaymentDetailSectionAction.Delete(item.id)
                        )
                        swipeResetKey++
                        openedItemId = null
                    }
                },
                onExpanded = { side ->
                    openedItemId = item.id to side
                },
                onCollapsed = {
                    if (openedItemId?.first == item.id) {
                        openedItemId = null
                    }
                }
            ) {
                PaymentTransactionItem(
                    ui = item,
                    modifier = Modifier.background(backgroundColor)
                )
            }
        }
    }
}

@Composable
fun PaymentTransactionItem(
    ui: PaymentDetailUiModel,
    modifier: Modifier = Modifier
) {
    val isRefund = ui.transactionType == PaymentTransactionType.REFUND
    val isDeleted = ui.transactionType == PaymentTransactionType.DELETE

    val modeAndPriceColor =
        if (isDeleted || isRefund) Color.Gray else AppDarkBlue
    val type = MaterialTheme.typography.bodyLarge
    val amountStyle = remember(isDeleted, modeAndPriceColor) {
        type.copy(
            fontWeight = FontWeight.Bold,
            color = if (isDeleted) Color.Red else modeAndPriceColor,
            textDecoration = if (isDeleted) TextDecoration.LineThrough else null
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                vertical = AppDimens.padding12,
                horizontal = AppDimens.padding16
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(5f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = ui.mode,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = modeAndPriceColor
                )
                Spacer(Modifier.width(AppDimens.padding8))
                StatusChip(type = ui.transactionType)
            }
        }

        Column(
            modifier = Modifier.weight(2.5f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(ui.totalAmount, style = amountStyle)

            if (ui.refundDeletedAmount.isNotEmpty()) {
                Text(
                    text = "(${ui.refundDeletedAmount})",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Red
                )
            }
        }

        Column(
            modifier = Modifier.weight(2.5f),
            horizontalAlignment = Alignment.End
        ) {
            Text(ui.tipAmount, style = amountStyle)

            if (ui.refundDeletedTipAmount.isNotEmpty()) {
                Text(
                    text = "(${ui.refundDeletedTipAmount})",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Red
                )
            }
        }
    }
}

@Composable
private fun StatusChip(type: PaymentTransactionType) {
    val (text, color) = when (type) {
        PaymentTransactionType.REFUND -> "Refund" to AppRed
        PaymentTransactionType.DELETE -> "Deleted" to AppRed
        else -> "Paid" to ButtonGreenColor
    }

    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(AppDimens.radius6))
            .padding(horizontal = AppDimens.padding6, vertical = AppDimens.padding3)
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall
        )
    }
}


@Composable
fun RefundAction(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ActionIcon(
        modifier = modifier.fillMaxHeight(),
        backgroundColor = WebTabBgColor,
        icon = R.drawable.ic_back_arrow,
        contentDescription = "Refund",
        tint = orderCardCompletedStatusColour,
        onClick = onClick
    )
}
@Composable
fun DeleteAction(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ActionIcon(
        modifier = modifier.fillMaxHeight(),
        backgroundColor = TakeAwayTabBgColor,
        icon = R.drawable.ic_delete_icon,
        contentDescription = "Delete",
        tint = TakeAwayTabBadgeColor,
        onClick = onClick
    )
}


