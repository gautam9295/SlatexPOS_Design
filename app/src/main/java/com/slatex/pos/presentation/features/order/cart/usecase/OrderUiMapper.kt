package com.slatex.pos.presentation.features.order.cart.usecase

import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.domain.dto.response.sync.GratuityDetails
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.features.order.cart.ui.CartUiState
import com.slatex.pos.presentation.features.order.cart.ui.toDeliveryModel
import com.slatex.pos.presentation.features.order.cart.ui.toDiscountModel
import com.slatex.pos.presentation.features.order.cart.ui.toGratuityModel
import com.slatex.pos.presentation.features.order.cart.ui.toPackagingModel

object OrderUiMapper {

    fun map(
        order: AllOrderData,
        gratuities: GratuityDetails?
    ): CartUiState {
        val hasGratuity = order.orderTaxes.any { it.groupTaxId == "0" }
        return CartUiState(
            allOrderData = order,
            subTotalCount = order.orderItems.sumOf { it.quantity ?: 0 },
            subTotalAmount = order.subTotalBill.toPriceString(),
            grandTotal = order.totalBill.toPriceString(),
            displayGratuityLayout = gratuities != null,
            discountChargesModel = order.toDiscountModel(),
            packagingChargesModel = order.toPackagingModel(),
            deliveryChargesModel = order.toDeliveryModel(),
            gratuityChargesModel = order.toGratuityModel( if(hasGratuity) gratuities else null),
            taxesList = TaxMapper.fromExistingOrder(order)
        )
    }


    fun ItemCartModel.matches(
        itemId: Int,
        localItemId: String,
        cartItemIndex: Int?,
        mode: MatchMode
    ): Boolean {

        if (itemID != itemId) return false
        if (isVoidItem != 0 || isComplementary != 0) return false

        when (mode) {

            MatchMode.MENU_CLICK -> {
//                if (itemDis) return false
                if (cartItemIndex != null && itemIndex != cartItemIndex) return false
                return localGeneratedItemId.isEmpty()
            }

            MatchMode.LOAD_FROM_DB -> {
                if (cartItemIndex != null && itemIndex != cartItemIndex) return false
                return localGeneratedItemId == localItemId
            }

            MatchMode.DISCOUNT -> {
                return localGeneratedItemId == localItemId
            }

            MatchMode.REPEAT -> {
                if (cartItemIndex == null) return false
                if (itemIndex != cartItemIndex) return false
                return if (localItemId.isNotEmpty()) {
                    localGeneratedItemId == localItemId
                } else {
                    localGeneratedItemId.isEmpty() && !itemDis
                }
            }
        }
    }
}

enum class MatchMode {
    MENU_CLICK,
    LOAD_FROM_DB,
    DISCOUNT,
    REPEAT,
}