package com.slatex.pos.presentation.features.order.cart.usecase

import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.roundOffString
import com.slatex.pos.core.utils.extensions.toPriceDouble
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.core.utils.extensions.toSectionListByCourse
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.customer_facing.OrderPresentationDisplayDetailsModel
import com.slatex.pos.domain.dto.customer_facing.OrderPresentationScreenUpdateType
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.domain.order.models.cart.SectionRow
import com.slatex.pos.presentation.features.order.cart.ui.CartUiState
import javax.inject.Inject

class CartToAllOrderDataReducer @Inject constructor(
    private val myPrefs: MyPrefs,
    private val cartToAllOrderDataUseCase: CartToAllOrderDataUseCase,
) {

    suspend fun reduce(
        currentState: CartUiState,
        result: PosCalculationResult,
        currentAllOrderDataFromRepo: AllOrderData?,
    ): ReducedCartState {

        val cartListToPass = convertItemCartToSectionWise(result.items)

        val validItems = result.items.filter {
            it.isVoidItem == 0 && it.isComplementary == 0
        }

        val subTotalAmount = validItems.sumOf { it.totalPrice }
        val subTotalCount = result.items.sumOf { it.itemQty }

        val discountChargesModel =
            currentState.discountChargesModel.copy(
                finalAmount = result.discountAmount.toPriceString()
            )

        val packagingChargesModel =
            currentState.packagingChargesModel.copy(
                finalAmount = result.packagingAmount.toPriceString()
            )

        val deliveryChargesModel =
            currentState.deliveryChargesModel.copy(
                finalAmount = result.deliveryAmount.toPriceString()
            )

        val gratuityChargesModel =
            currentState.gratuityChargesModel.copy(
                finalAmount = result.gratuityAmount.toPriceString()
            )

        val oldTaxes = currentAllOrderDataFromRepo?.orderTaxes ?: emptyList()
        val oldOrderDiscount = currentAllOrderDataFromRepo?.orderDiscount?.firstOrNull()

        val newAllOrderData = currentState.allOrderData?.let {
            cartToAllOrderDataUseCase.mapToOrder(
                order = it,
                gratuityChargesModel = gratuityChargesModel,
                discountChargesModel = discountChargesModel,
                oldOrderDiscount = oldOrderDiscount,
                cartItems = result.items,
                oldTaxList = oldTaxes
            ).copy(
                packagingChargesValue = packagingChargesModel.enteredValue.toPriceDouble(),
                packagingTotalCharges = result.packagingAmount,
                deliveryChargesValue = deliveryChargesModel.enteredValue.toPriceDouble(),
                deliveryTotalCharges = result.deliveryAmount,
                subTotalBill = subTotalAmount,
                totalBill = result.grandTotal,
                totalDiscount = result.discountAmount
            )
        }

        val totalOrderTax = result.taxes
            .filter { it.isTaxEnabled }
            .sumOf { it.totalAmountAfterTax.roundOff() }

        val charges =
            result.packagingAmount + result.deliveryAmount + result.gratuityAmount

        val presentationModel = newAllOrderData?.let { allOrderData ->
            OrderPresentationDisplayDetailsModel(
                type = OrderPresentationScreenUpdateType.WHOLE_DATA,
                ticketNumber = allOrderData.ticketNo,
                orderType = allOrderData.orderType.toString(),
                taxes = (charges + totalOrderTax).roundOffString(),
                discounts = result.discountAmount.roundOffString(),
                subTotal = subTotalAmount.roundOffString(),
                total = result.grandTotal.roundOffString(),
                cartItems = cartListToPass,
                paymentStatus = PaymentStatus.from(allOrderData.paymentStatus).name,
                orderStatus = allOrderData.paymentStatus
            )
        }

        return ReducedCartState(
            newUiState = currentState.copy(
                allOrderData = newAllOrderData,
                discountChargesModel = discountChargesModel,
                packagingChargesModel = packagingChargesModel,
                deliveryChargesModel = deliveryChargesModel,
                gratuityChargesModel = gratuityChargesModel,
                cartItemList = cartListToPass,
                subTotalCount = subTotalCount,
                subTotalAmount = subTotalAmount.toPriceString(),
                grandTotal = result.grandTotal.toPriceString(),
                taxesList = result.taxes
            ),
            presentationModel = presentationModel,
            calculationResult = result
        )
    }

    fun convertItemCartToSectionWise(cartItems: List<ItemCartModel>): List<SectionRow> {
        val isDisplayCourseApplicable = myPrefs[MyPrefs.isDisplayCourseApplicable, "0"]

        val tempList = if (isDisplayCourseApplicable == "1") {
            cartItems.toSectionListByCourse()
        } else {
            cartItems.sortedBy { it.itemIndex }
                .mapIndexed { index, it -> SectionRow.Item(index, it) }
        }
        return tempList
    }
}

data class ReducedCartState(
    val newUiState: CartUiState,
    val presentationModel: OrderPresentationDisplayDetailsModel?,
    val calculationResult: PosCalculationResult
)