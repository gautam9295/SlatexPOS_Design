package com.slatex.pos.presentation.features.order.cart.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.slatex.pos.R
import com.slatex.pos.core.utils.Constants
import com.slatex.pos.core.utils.Constants.DIS_PERCENTAGE
import com.slatex.pos.core.utils.extensions.roundOffString
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.core.utils.extensions.toRoundOff3
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.domain.order.models.cart.ItemCategoryWithIng
import com.slatex.pos.presentation.component.CustomIconChip
import com.slatex.pos.presentation.component.counter.CustomCounter
import com.slatex.pos.presentation.component.counter.CustomCounterEvent
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.ButtonGreenColor
import com.slatex.pos.theme.ButtonLightPinkColor
import com.slatex.pos.theme.VoidFilterColor
import com.slatex.pos.theme.WebTabBgColor
import com.slatex.pos.theme.orderCardVoidComplemantryStatusColour

enum class CartItemFor {
    MENU, PAYMENT, EXTRA_INGREDIENT
}
@Composable
fun CartItem(
    modifier: Modifier = Modifier,
    cartItemType: CartItemFor = CartItemFor.MENU,
    item: ItemCartModel,
    onItemClick: (ItemCartModel) -> Unit,
    onCounterEvent: (ItemCartModel, CustomCounterEvent) -> Unit,
) {

    val isWeightedItem = remember(item.weightType) {
        (item.weightType.toIntOrNull() ?: 0) != 0
    }

    val isClickable = remember(item) {
        item.itemExtra.isNotEmpty() || item.isExtraIngradientAvailable == "1"
    }

    val backgroundColor = remember(item) {
        when {
            item.isComplementary == 1 -> WebTabBgColor.copy(alpha = .8f)
            item.isVoidItem == 1 -> ButtonLightPinkColor
            else -> AppBgWhite
        }
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(AppDimens.radius6))
            .clickable(enabled = isClickable) { onItemClick(item) },
        shape = RoundedCornerShape(AppDimens.radius6),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding8)
        ) {

            CartItemHeader(
                cartItemType = cartItemType,
                item = item,
                isWeightedItem = isWeightedItem,
                onCounterEvent = onCounterEvent
            )

            if (item.itemDis) {
                DiscountChip(item)
            }

            if (item.isExtraIngradientAvailable == "1") {
                Spacer(Modifier.height(AppDimens.padding6))
                ItemExtraIngredientSection(
                    modifier = Modifier.fillMaxWidth(),
                    listWithParent = item.itemExtra
                )
            }

            if (item.itemNotes.isNotEmpty()) {
                Spacer(Modifier.height(AppDimens.padding6))
                ItemNotes(item.itemNotes)
            }
        }
    }
}

@Composable
private fun CartItemHeader(
    cartItemType: CartItemFor,
    item: ItemCartModel,
    isWeightedItem: Boolean,
    onCounterEvent: (ItemCartModel, CustomCounterEvent) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = item.itemName,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.weight(Constants.NAME_WEIGHT)
        )

        Box(modifier = Modifier.weight(Constants.QTY_WEIGHT)) {
            QuantityView(cartItemType, item, isWeightedItem, onCounterEvent)
        }

        PriceView(
            modifier = Modifier.weight(Constants.PRICE_WEIGHT),
            item = item,
            isWeightedItem = isWeightedItem
        )
    }
}

@Composable
private fun QuantityView(
    cartItemType: CartItemFor,
    item: ItemCartModel,
    isWeightedItem: Boolean,
    onCounterEvent: (ItemCartModel, CustomCounterEvent) -> Unit
) {
    when (cartItemType) {
        CartItemFor.MENU -> {
            when {
                isWeightedItem -> QuantityText(item.weightValue.toRoundOff3())
                item.isComplementary == 1 || item.isVoidItem == 1 ->
                    QuantityText(item.itemQty.toText())
                else ->
                    CustomCounter(
                        count = item.itemQty.toText(),
                        isRepeat = item.kotNumberId.isNotEmpty()
                    ) { onCounterEvent(item, it) }
            }
        }

        CartItemFor.PAYMENT ->
            QuantityText(
                if (isWeightedItem) item.weightValue.toRoundOff3()
                else item.itemQty.toText()
            )

        CartItemFor.EXTRA_INGREDIENT ->
            if (item.kotNumberId.isNotEmpty()) {
                QuantityText(item.itemQty.toText())
            } else {
                CustomCounter(
                    count = item.itemQty.toText(),
                    isRepeat = false
                ) { onCounterEvent(item, it) }
            }
    }
}

@Composable
private fun QuantityText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun DiscountChip(
    item: ItemCartModel
) {
    val discountText = remember(item.itemDisType, item.itemDiscount) {
        if (item.itemDisType == DIS_PERCENTAGE) {
            "${item.itemDiscount.roundOffString()}%"
        } else {
            item.itemDiscount.toPriceString()
        }
    }

    CustomIconChip(
        text = "Discount: $discountText",
        icon = R.drawable.`ic_discount_filled`,
        iconSize = AppDimens.iconSize20,
        backgroundColor = ButtonGreenColor
    )
}
@Composable
fun ItemNotes(
    notes: String
) {
    Text(
        text = "Notes: $notes",
        style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = FontWeight.Bold,
            color = orderCardVoidComplemantryStatusColour
        )
    )
}


@Composable
private fun PriceView(
    modifier: Modifier,
    item: ItemCartModel,
    isWeightedItem: Boolean
) {
    val originalAmount = remember(item) {
        when {
            item.isExtraIngradientAvailable == "1" ->
                item.totalWithExtraPrice * item.itemQty
            isWeightedItem ->
                item.itemPrice * item.itemQty
            else ->
                item.itemOriginalPrice * item.itemQty
        }
    }

    Column(modifier = modifier) {

        if (item.itemDis) {
            Text(
                text = originalAmount.toPriceString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = TextDecoration.LineThrough,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    color = VoidFilterColor
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text(
            text = item.totalPrice.toPriceString(),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ItemExtraIngredientSection(
    modifier: Modifier = Modifier,
    listWithParent: List<ItemCategoryWithIng>
) {
    Column(modifier = modifier) {
        listWithParent.forEach { category ->

            key(category.stepName) {

                val extrasText = /*remember(category.extraIngredientList) {*/
                    category.extraIngredientList.joinToString(", ") { item ->
                        val name = item.extraIngredientName
                            .ifEmpty { item.extraIngredientParentName }
                        if (item.extraQty > 1) "$name (X${item.extraQty})" else name
                    }
//                }

                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppDimens.padding3),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding6),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.padding3)
                ) {
                    Text(
                        text = "${category.childStepName.ifEmpty { category.stepName }} :",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = extrasText,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.DarkGray)
                    )
                }
            }
        }
    }
}
