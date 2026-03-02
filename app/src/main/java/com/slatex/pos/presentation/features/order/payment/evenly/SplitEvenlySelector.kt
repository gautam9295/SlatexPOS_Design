package com.slatex.pos.presentation.features.order.payment.evenly

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AppRed
import com.slatex.pos.theme.ButtonGreenColor


@Composable
fun SplitEvenlySelector(
    modifier: Modifier = Modifier,
    selectedItem: SplitOptionPayments?,
    items: List<SplitOptionPayments>,
    showCombineAddMore: Boolean = true,
    onActionPerform : (SplitEvenlyAction)-> Unit
) {

    Column(
        modifier = modifier
            .background(Color.White)
            .padding(horizontal = AppDimens.padding10)
    ) {

        if (showCombineAddMore) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.padding10)
            ) {


                CustomButton(
                    text = "Combine",
                    modifier = Modifier.weight(1f)
                ) {
                    onActionPerform(SplitEvenlyAction.Combine)
                }

                CustomButton(
                    text = "Add More",
                    modifier = Modifier.weight(1f)
                ) {
                    onActionPerform(SplitEvenlyAction.AddMore)
                }
            }
        }

        Spacer(Modifier.height(AppDimens.padding10))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(AppDimens.padding8),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
        ) {
            itemsIndexed(items) { index, item ->
                val (amountToPass, isPaid) =
                    if ((item.availableAmount ?: 0.0) > 0.0) {
                        (item.availableAmount ?: 0.0) to false
                    } else {
                        (item.receivedAmount ?: 0.0) to true
                    }

                SplitEvenlyItem(
                    index = index,
                    isSelected = item.splitOptionSessionId == selectedItem?.splitOptionSessionId,
                    amount = amountToPass,
                    isPaid = isPaid
                ) {
                    onActionPerform(SplitEvenlyAction.Select(item))
                }
            }
        }
    }
}


@Composable
private fun SplitEvenlyItem(
    index: Int,
    isSelected: Boolean,
    amount: Double,
    isPaid: Boolean = false,
    onClick: () -> Unit
) {
    val bg = if (isSelected) AppDarkBlue else AppBgWhite
    val countTextColor = if (isSelected) AppDarkBlue else Color.White
    val textColor = if (isSelected) Color.White else AppDarkBlue
    val price = amount.toPriceString()

    val (statusText, statusColor) = if (isPaid) {
        "Paid" to ButtonGreenColor
    } else {
        "Pending" to AppRed
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(AppDimens.radius6))
            .clickable(onClick = {
                if (!isPaid) {
                    onClick()
                }
            })
            .padding(AppDimens.padding10),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        Box(
            modifier = Modifier
                .size(AppDimens.iconSize30)
                .background(textColor, RoundedCornerShape(AppDimens.radius6)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = String.format("%02d", index + 1),
                color = countTextColor,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.width(AppDimens.padding10))

        Text(
            modifier = Modifier.weight(1f),
            text = price,
            color = textColor,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.width(AppDimens.padding10))

        Box(
            modifier = Modifier
                .background(statusColor.copy(alpha = 0.1f), RoundedCornerShape(AppDimens.radius6))
                .padding(horizontal = AppDimens.padding6, vertical = AppDimens.padding3)
        ) {
            Text(
                text = statusText,
                color = statusColor,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}


fun previewSplitPayments(): List<SplitOptionPayments> {
    return listOf(
        SplitOptionPayments(
            seatItemId = 1,
            totalAmount = 80.0,
            availableAmount = 80.0,
            receivedAmount = 0.0,
            sessionId = "S1"
        )
    )
}
