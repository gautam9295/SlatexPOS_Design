package com.slatex.pos.presentation.features.order.cart.ui

import androidx.compose.runtime.Stable
import com.slatex.pos.core.utils.Constants.DIS_PERCENTAGE
import com.slatex.pos.core.utils.extensions.roundOffString
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.sync.GratuityDetails
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.order.enums.ChargesType
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.domain.order.models.cart.SectionRow
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.order.cart.usecase.PosCalculationResult
import com.slatex.pos.presentation.features.order.payment.ui.CommonDialogData

@Stable
data class CartUiState(

    val allOrderData: AllOrderData? = null,
    val searchQuery: String = "",
    val maxDays: Int = 0,
    // header
    val headerExpanded: Boolean = false,

    // footer

    val expanded: Boolean = false,

    val subTotalCount: Int = 0,
    val subTotalAmount: String = "$0.00",
    val grandTotal: String = "$0.00",
    // Charges
    val discountChargesModel: CartChargesModel = CartChargesModel.default(),
    val packagingChargesModel: CartChargesModel = CartChargesModel.default(),
    val deliveryChargesModel: CartChargesModel = CartChargesModel.default(),
    val gratuityChargesModel: CartChargesModel = CartChargesModel.default(),
    val displayGratuityLayout: Boolean = false,
    val taxesList: List<TaxDetails> = emptyList(),

    val cartItemList: List<SectionRow> = emptyList(),

    val showComplimentaryOrderDialog: Boolean = false,
    val showScheduleOrderDialog: Boolean = false,
    val showComplimentaryItemDialog: Boolean = false,
    val showVoidItemDialog: Boolean = false,
    val showNotesItemDialog: Boolean = false,
    val showDiscountItemDialog: Boolean = false,
    val showVoidOrderDialog: Boolean = false,
    val selectedItemForSwipeGesture: ItemCartModel? = null,

    val showCustomerInfoDialog: Boolean = false,
    val displayPaymentDetails: Boolean = false,

    val showRefundPaymentDialog: Boolean = false,
    val selectedPaymentForRefund: OrderPaymentDetailsItem? = null,
    val isRefundDeleteMode: Boolean = false,
    val alertDialog: CommonDialogData? = null,
)

sealed class CartSectionEvent {
    data object NavigateBack : CartSectionEvent()
    data object NavigatePayment : CartSectionEvent()

    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : CartSectionEvent()

}

data class CartChargesModel(
    val isChecked: Boolean,
    val finalAmount: String,
    val isPercentage: Boolean,
    val enteredValue: String,
    val showNumpadPopup: Boolean,
) {
    companion object
}

fun CartChargesModel.updateFromNumpad(
    value: String?,
    needToDismiss: Boolean
) = copy(
    enteredValue = value?.takeIf { it.isNotEmpty() } ?: enteredValue,
    showNumpadPopup = needToDismiss
)


fun CartChargesModel.Companion.default() = CartChargesModel(
    isChecked = false,
    finalAmount = 0.0.toPriceString(),
    isPercentage = true,
    enteredValue = 0.0.roundOffString(),
    showNumpadPopup = false,
)

fun CartUiState.updateChargesModel(
    type: ChargesType,
    updater: CartChargesModel.() -> CartChargesModel
): CartUiState = when (type) {
    ChargesType.DISCOUNT -> copy(discountChargesModel = discountChargesModel.updater())
    ChargesType.PACKAGING -> copy(packagingChargesModel = packagingChargesModel.updater())
    ChargesType.DELIVERY -> copy(deliveryChargesModel = deliveryChargesModel.updater())
    ChargesType.GRATUITY -> copy(gratuityChargesModel = gratuityChargesModel.updater())
}


fun AllOrderData.toDiscountModel(): CartChargesModel {
    val discount = orderDiscount.firstOrNull()

    return if (discount?.discountAmount != null && discount.discountAmount != 0.0) {
        CartChargesModel(
            isChecked = true,
            finalAmount = discount.finalDiscountAmount.toPriceString(),
            isPercentage = (discount.typeOfDiscount?.toIntOrNull() ?: 0) == DIS_PERCENTAGE,
            enteredValue = (discount.discountAmount ?: 0.0).roundOffString(),
            showNumpadPopup = false
        )
    } else {
        CartChargesModel.default()
    }
}

fun AllOrderData.toPackagingModel(): CartChargesModel {
    if (orderType != OrderType.TAKEAWAY.type &&
        orderType != OrderType.DELIVERY.type
    ) return CartChargesModel.default()

    return if (packagingTotalCharges != null && packagingTotalCharges != 0.0) {
        CartChargesModel(
            isChecked = true,
            finalAmount = packagingTotalCharges.toPriceString(),
            isPercentage = (packagingChargesAmountOrPercent?.toIntOrNull() ?: 0) == DIS_PERCENTAGE,
            enteredValue = (packagingChargesValue ?: 0.0).roundOffString(),
            showNumpadPopup = false
        )
    } else {
        CartChargesModel.default()
    }
}

fun AllOrderData.toDeliveryModel(): CartChargesModel {
    if (orderType != OrderType.DELIVERY.type)
        return CartChargesModel.default()

    return if (deliveryTotalCharges != null && deliveryTotalCharges != 0.0) {
        CartChargesModel(
            isChecked = true,
            finalAmount = deliveryTotalCharges.toPriceString(),
            isPercentage = (deliveryChargesAmountOrPercent?.toIntOrNull() ?: 0) == DIS_PERCENTAGE,
            enteredValue = (deliveryChargesValue ?: 0.0).roundOffString(),
            showNumpadPopup = false
        )
    } else {
        CartChargesModel.default()
    }
}

fun AllOrderData.toGratuityModel(defaultGratuity: GratuityDetails?): CartChargesModel {
    if (orderType != OrderType.DINE_IN.type)
        return CartChargesModel.default()

    val gratuityTaxes = orderTaxes.filter { it.taxName == "Gratuity" }

    return if (gratuityTaxes.any { it.taxAmount != 0.0 }) {
        if (gratuityTaxes.firstOrNull()?.isTaxCalculate == 1) {
            CartChargesModel(
                isChecked = gratuityTaxes.firstOrNull()?.isTaxCalculate == 1,
                finalAmount = gratuityTaxes.sumOf { it.taxAmount ?: 0.0 }.toPriceString(),
                isPercentage = true,
                enteredValue = (gratuityTaxes.first().taxPercentage ?: 0.0).roundOffString(),
                showNumpadPopup = false
            )
        } else {
            CartChargesModel.default()
        }

    } else if (defaultGratuity != null) {
        CartChargesModel(
            isChecked = true,
            finalAmount = (0.0).toPriceString(),
            isPercentage = true,
            enteredValue = (defaultGratuity.gratuityPercent ?: 0.0).roundOffString(),
            showNumpadPopup = false
        )
    } else {
        CartChargesModel.default()
    }
}


sealed interface SwipeButtonsEvent {
    data class Complimentary(val item: ItemCartModel) : SwipeButtonsEvent
    data class Void(val item: ItemCartModel) : SwipeButtonsEvent
    data class Notes(val item: ItemCartModel) : SwipeButtonsEvent
    data class Discount(val item: ItemCartModel) : SwipeButtonsEvent
}

sealed interface OrderDetailButtonEvent {
    data object TransferOrder : OrderDetailButtonEvent
    data object Complimentary : OrderDetailButtonEvent
    data object CustomerInfo : OrderDetailButtonEvent
    data object Schedule : OrderDetailButtonEvent
}


sealed interface OrderFooterEvent {
    data class Cancel(val showDiscardDialog: Boolean) : OrderFooterEvent
    data object Void : OrderFooterEvent
    data object Send : OrderFooterEvent
    data object Pay : OrderFooterEvent

    // payment
    data object Kot : OrderFooterEvent
    data object Print : OrderFooterEvent
    data class More(val displayPaymentDetails: Boolean) : OrderFooterEvent

}
