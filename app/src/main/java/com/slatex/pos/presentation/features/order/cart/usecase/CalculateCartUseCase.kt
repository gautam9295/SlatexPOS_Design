package com.slatex.pos.presentation.features.order.cart.usecase

import com.slatex.pos.core.utils.Constants.DIS_AMOUNT
import com.slatex.pos.core.utils.Constants.DIS_PERCENTAGE
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.domain.dto.response.sync.GratuityDetails
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.features.order.cart.ui.CartChargesModel
import com.slatex.pos.presentation.features.order.cart.ui.CartUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CalculateCartUseCase @Inject constructor(
    private val prefs: MyPrefs,
//    private val orderRepo: OrderRepo
) {

    suspend operator fun invoke(
        cartItems: List<ItemCartModel>,
        taxList: List<TaxDetails>,
        uiState: CartUiState,
        orderRepo: OrderRepo
    ): PosCalculationResult? = withContext(Dispatchers.IO) {

        val order = /*orderRepo.currentAllOrderData*/uiState.allOrderData ?: return@withContext null

        return@withContext CalculateCartHelper.recalculatePosOrder(
            originalItems = cartItems,
            discountConfig = uiState.discountChargesModel.toDiscountConfig(),
            packagingConfig = uiState.packagingChargesModel.toPackagingConfig(),
            deliveryConfig = uiState.deliveryChargesModel.toDeliveryConfig(),
            gratuityConfig = uiState.gratuityChargesModel.toGratuityConfig(
                orderRepo.getFilteredGratuity(order.seatingCapacity)
            ),
            taxConfig = TaxConfig(
                includeOtherChargesInTax = prefs[MyPrefs.otherChargesType, ""] == "1",
                includeGratuityInTax = prefs[MyPrefs.gratuityTaxableType, ""] == "1",
                orderType = OrderType.from(order.orderType),
                taxes = taxList
            )
        )
    }

    private fun CartChargesModel.toDiscountConfig() = DiscountConfig(
        enabled = isChecked,
        value = enteredValue.toDoubleOrNull() ?: 0.0,
        type = if (isPercentage) DIS_PERCENTAGE else DIS_AMOUNT
    )

    private fun CartChargesModel.toPackagingConfig() = PackagingConfig(
        enabled = isChecked,
        value = enteredValue.toDoubleOrNull() ?: 0.0,
        type = if (isPercentage) DIS_PERCENTAGE else DIS_AMOUNT
    )

    private fun CartChargesModel.toDeliveryConfig() = DeliveryConfig(
        enabled = isChecked,
        value = enteredValue.toDoubleOrNull() ?: 0.0,
        type = if (isPercentage) DIS_PERCENTAGE else DIS_AMOUNT
    )

    private fun CartChargesModel.toGratuityConfig(
        gratuityDetails: GratuityDetails?
    ) = GratuityConfig(
        enabled = isChecked,
        manualPercent = enteredValue.toDoubleOrNull() ?: 0.0,
        gratuityDetails = gratuityDetails
    )
}

