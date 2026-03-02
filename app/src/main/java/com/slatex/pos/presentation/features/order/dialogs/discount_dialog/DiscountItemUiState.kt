package com.slatex.pos.presentation.features.order.dialogs.discount_dialog

import androidx.compose.runtime.Stable
import com.slatex.pos.domain.order.models.cart.ItemCartModel

@Stable
data class DiscountItemUiState(
    val item: ItemCartModel = ItemCartModel(),
    val selectedDiscountType: Int = 0, // 0 = $, 1 = %
    val discountAmount: Double = 0.00,
    val showNumpadPopup: Boolean = false,
    val showErrorText : Boolean = false
) {


    val isAddEnabled: Boolean
        get() = discountAmount > 0.0
}

sealed class DiscountItemEvent {
    data class OnSubmit(val item: ItemCartModel) : DiscountItemEvent()
    data class OnClear(val item: ItemCartModel) : DiscountItemEvent()
}