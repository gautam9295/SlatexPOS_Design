package com.slatex.pos.presentation.features.order.cart.ui

import android.R.attr.checked
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.slatex.pos.R
import com.slatex.pos.core.utils.Constants
import com.slatex.pos.domain.order.enums.ChargesType
import com.slatex.pos.presentation.component.NumpadWithAnchor
import com.slatex.pos.presentation.component.RoundCheckboxWithText
import com.slatex.pos.presentation.component.button.CustomToggleButtonGroup
import com.slatex.pos.presentation.component.textfield.DummyTextField
import com.slatex.pos.theme.AppDimens

@Composable
fun ChargesListItem(
    modifier: Modifier = Modifier,
    model: ChargesListItemDto,
    onEvent: (ChargesEvent) -> Unit,
) {
    val disabledAlpha = if (model.enabled) 1f else 0.25f

    Row(
        modifier = modifier
            .padding(vertical = AppDimens.padding6)
            .alpha(disabledAlpha),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppDimens.padding6)
    ) {

        RoundCheckboxWithText(
            text = model.title,
            textColor = Color.White,
            checkedIcon = R.drawable.ic_checked_white,
            unCheckedIcon = R.drawable.ic_uncheck_white,
            tintColor = Color.White,
            checked = model.isChecked,
            onCheckedChange = {
                if (model.enabled) {
                    onEvent(ChargesEvent.Checked(model.chargesType, it))
                }
            },
            modifier = Modifier.weight(
                if (!model.isChecked) {
                    1f
                } else {
                    if (model.chargesType == ChargesType.GRATUITY) {
                        Constants.NAME_WEIGHT
                    } else {
                        Constants.NAME_SMALL_WEIGHT
                    }
                }
            )
        )

        if (model.isChecked) {

            if (model.chargesType != ChargesType.GRATUITY) {
                CustomToggleButtonGroup(
                    modifier = Modifier.weight(Constants.PRICE_TYPE_WEIGHT),
                    options = listOf("$", "%"),
                    selectedIndex = if (model.isPercentage) 1 else 0,
                    onClick = {
                        if (model.enabled) {
                            onEvent(
                                ChargesEvent.TypeChanged(
                                    model.chargesType,
                                    it == 1
                                )
                            )
                        }
                    }
                )
            }

            NumpadWithAnchor(
                modifier = Modifier.weight(Constants.QTY_WEIGHT),
                showPopup = model.showNumpadPopUp && model.enabled,
                livePreview = true,
                maxLength = 4,
                anchor = { onPlaced ->
                    DummyTextField(
                        modifier = Modifier
                            .onGloballyPositioned(onPlaced)
                            .clickable(enabled = model.enabled) {
                                onEvent(
                                    ChargesEvent.NumpadResult(
                                        model.chargesType,
                                        null,
                                        true
                                    )
                                )
                            },
                        text = model.enteredValue
                    )
                },
                defaultValue = model.enteredValue,
                onDone = { value, needToDismiss ->
                    if (model.enabled) {
                        onEvent(
                            ChargesEvent.NumpadResult(
                                model.chargesType,
                                value,
                                !needToDismiss
                            )
                        )
                    }
                },
                onDismiss = {
                    if (model.enabled) {
                        onEvent(
                            ChargesEvent.NumpadResult(
                                model.chargesType,
                                null,
                                false
                            )
                        )
                    }
                }
            )

            Text(
                modifier = Modifier.weight(Constants.PRICE_WEIGHT),
                text = model.finalAmount,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End
                ),
            )
        }
    }
}


@Immutable
data class ChargesListItemDto(
    val title: String,
    val chargesType: ChargesType,
    val isChecked: Boolean,
    val enteredValue: String,
    val finalAmount: String,
    val isPercentage: Boolean,
    val showNumpadPopUp: Boolean,
    val enabled: Boolean = true
)

sealed interface ChargesEvent {
    data class Checked(val type: ChargesType, val checked: Boolean) : ChargesEvent
    data class TypeChanged(val type: ChargesType, val isPercentage: Boolean) : ChargesEvent
    data class NumpadResult(val type: ChargesType, val value: String?, val needToDismiss: Boolean) :
        ChargesEvent
}

fun CartUiState.getChargesModel(type: ChargesType) = when (type) {
    ChargesType.DISCOUNT -> discountChargesModel
    ChargesType.PACKAGING -> packagingChargesModel
    ChargesType.DELIVERY -> deliveryChargesModel
    ChargesType.GRATUITY -> gratuityChargesModel
}

fun CartUiState.toChargesListItemDto(type: ChargesType , enabled:Boolean=true): ChargesListItemDto {
    val model = getChargesModel(type)
    return ChargesListItemDto(
        title = type.title,
        chargesType = type,
        isChecked = model.isChecked,
        enteredValue = model.enteredValue,
        finalAmount = model.finalAmount,
        isPercentage = model.isPercentage,
        showNumpadPopUp = model.showNumpadPopup,
        enabled = enabled

    )

}