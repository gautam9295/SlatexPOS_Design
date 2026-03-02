package com.slatex.pos.presentation.features.order.dialogs.discount_dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.slatex.pos.R
import com.slatex.pos.core.utils.extensions.getItemFinalPrice
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.roundOffString
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.component.CustomIconChip
import com.slatex.pos.presentation.component.NumpadWithAnchor
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.button.CustomToggleButtonGroup
import com.slatex.pos.presentation.component.textfield.DummyTextField
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.orderCardVoidComplemantryStatusColour

@Composable
fun DisCountItemDialog(
    viewModel: DiscountItemViewModel = hiltViewModel(),
    item: ItemCartModel,
    onDismiss: () -> Unit,
    onClear: (ItemCartModel) -> Unit,
    onSubmit: (ItemCartModel) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.setOldDiscount(item)
        viewModel.events.collect { event ->
            when (event) {
                is DiscountItemEvent.OnSubmit -> onSubmit(event.item)
                is DiscountItemEvent.OnClear -> onClear(event.item)
            }
        }
    }

    Dialog(onDismissRequest = {
        viewModel.resetState()
        onDismiss()
    }) {
        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding16)
        ) {
            Column(modifier = Modifier.padding(AppDimens.padding16)) {

                DialogHeaderRow(
                    title = "Item Discount",
                    icon = R.drawable.ic_close,
                    onIconClick = {
                        viewModel.resetState()
                        onDismiss()
                    }
                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))
                val price = item.getItemFinalPrice().toPriceString()
                Text(
                    text = "${item.itemName.toText()} (${price})",
                    color = Color.Black,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    CustomToggleButtonGroup(
                        modifier = Modifier.wrapContentWidth(),
                        options = listOf("$", "%"),
                        selectedIndex = uiState.selectedDiscountType,
                        onClick = {
                            viewModel.onToggleChanged(it)
                        }
                    )

                    NumpadWithAnchor(
                        modifier = Modifier.wrapContentWidth(),
                        showPopup = uiState.showNumpadPopup,
                        livePreview = true,
                        maxLength = 4,
                        anchor = { onPlaced ->
                            DummyTextField(
                                modifier = Modifier
                                    .width(AppDimens.padding100)
                                    .onGloballyPositioned(onPlaced)
                                    .clickable { viewModel.showPopup() },
                                text = uiState.discountAmount.roundOffString()
                            )
                        },
                        defaultValue = uiState.discountAmount.roundOffString(),
                        onDone = { value, _ ->
                            viewModel.onAmountChanged(value)
                            viewModel.hidePopup()
                        },
                        onDismiss = viewModel::hidePopup
                    )
                }

                Spacer(modifier = Modifier.height(AppDimens.padding20))

                if (uiState.showErrorText) {
                    CustomIconChip(
                        modifier = Modifier.fillMaxWidth(),
                        text = "“Discount must be less than the item price and cannot exceed 100%.”",
                        backgroundColor = orderCardVoidComplemantryStatusColour
                    )
                    Spacer(modifier = Modifier.height(AppDimens.padding3))
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = AppDimens.padding16
                        ),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding16)
                ) {
                    if (item.itemDis) {
                        CustomButton(
                            text = "Remove",
                            bgColor = AppDarkBlue,
                            enabled = uiState.isAddEnabled,
                            onClick = {
                                viewModel.onClear()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    CustomButton(
                        text = "Add",
                        bgColor = AppDarkBlue,
                        enabled = uiState.isAddEnabled,
                        onClick = {
                            viewModel.onSubmit()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun DialogHeaderRow(
    modifier: Modifier = Modifier,
    title: String,
    icon: Int,
    onIconClick: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier
                .size(AppDimens.iconSize16)
                .clickable { onIconClick() }
        )
    }
}
