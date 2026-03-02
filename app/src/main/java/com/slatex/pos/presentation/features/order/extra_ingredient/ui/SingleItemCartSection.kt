package com.slatex.pos.presentation.features.order.extra_ingredient.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.counter.CustomCounterEvent
import com.slatex.pos.presentation.component.dividers.CustomDivider
import com.slatex.pos.presentation.features.order.cart.ui.CartHeaderSection
import com.slatex.pos.presentation.features.order.cart.ui.CartItem
import com.slatex.pos.presentation.features.order.cart.ui.CartItemFor
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AppRed


@Composable
fun SingleItemCartSection(
    modifier: Modifier = Modifier,
    item: ItemCartModel,
    onCancelClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCounterEvent: (ItemCartModel,CustomCounterEvent) -> Unit,
) {
    Column(
        modifier = modifier.background(color = Color.White)
    ) {
        CartHeaderSection(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = AppDimens.padding8,
                    horizontal = AppDimens.padding16
                )
        )
        CustomDivider(
            modifier = Modifier.padding(horizontal = AppDimens.padding8),
        )
        Spacer(modifier = Modifier.height(AppDimens.padding8))
        CartItem(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.padding8),
            cartItemType = CartItemFor.EXTRA_INGREDIENT,
            item = item,
            onItemClick = {},
            onCounterEvent = onCounterEvent
        )

        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppDimens.padding10),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding10)
        ) {

            CustomButton(
                modifier = Modifier.weight(1f),
                text = "Cancel",
                bgColor = AppRed,
                textColor = Color.White,
                onClick = onCancelClick
            )

            CustomButton(
                modifier = Modifier.weight(1f),
                text = "Save",
                bgColor = AppDarkBlue,
                textColor = Color.White,
                onClick = onSaveClick
            )
        }
    }
}