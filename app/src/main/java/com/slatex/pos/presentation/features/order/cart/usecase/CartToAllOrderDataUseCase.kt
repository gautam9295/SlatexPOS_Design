package com.slatex.pos.presentation.features.order.cart.usecase

import com.slatex.pos.core.utils.Constants.DIS_AMOUNT
import com.slatex.pos.core.utils.Constants.DIS_PERCENTAGE
import com.slatex.pos.core.utils.DateUtil.getCurrentDateTimeUtc
import com.slatex.pos.core.utils.extensions.generateFormattedId
import com.slatex.pos.core.utils.extensions.toPriceDouble
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.order.OrderDiscountItem
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.OrderItemsStepItem
import com.slatex.pos.domain.dto.response.order.OrderTaxesItem
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.features.order.cart.ui.CartChargesModel
import javax.inject.Inject
import kotlin.collections.mapIndexed


class CartToAllOrderDataUseCase @Inject constructor(
    private val myPrefs: MyPrefs
) {

    fun mapToOrder(
        order: AllOrderData,
        gratuityChargesModel: CartChargesModel,
        discountChargesModel: CartChargesModel,//this is for order discount only
        oldOrderDiscount: OrderDiscountItem?,
        cartItems: List<ItemCartModel>,
        oldTaxList: List<OrderTaxesItem>
    ): AllOrderData {

        val terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0]
        val orderDateTime =
            if (!order.orderDateTime.isNullOrEmpty()) order.orderDateTime else getCurrentDateTimeUtc()


        val orderItems = cartItems.mapIndexed { index, cartItem ->
            mapOrderItem(
                order = order,
                cartItem = cartItem,
                terminalId = terminalId,
                index = index,
                orderDateTime = orderDateTime
            )
        }

        val taxes = cartItems.flatMapIndexed { index, cartItem ->
            mapTaxes(
                order = order,
                cartItem = cartItem,
                terminalId = terminalId,
                orderDateTime = orderDateTime,
                localOrderItemId = orderItems[index].localGenerateOrderItemId,
                oldTaxList = oldTaxList
            )
        }
        val gratuityTaxes = mutableListOf<OrderTaxesItem>()
        if (order.orderType == 0 && gratuityChargesModel.finalAmount.toPriceDouble() > 0.0) {

            val validItems = cartItems.filter {
                it.isVoidItem == 0 && it.isComplementary == 0
            }
            val subTotalAmount = validItems.sumOf { it.totalPrice }

            gratuityTaxes += cartItems.flatMapIndexed { index, cartItem ->
                mapGratuity(
                    index = index,
                    subTotalBill = subTotalAmount,
                    order = order,
                    cartItem = cartItem,
                    gratuityChargesModel = gratuityChargesModel,
                    discountChargesModel = discountChargesModel,
                    terminalId = terminalId,
                    orderDateTime = orderDateTime,
                    localOrderItemId = orderItems[index].localGenerateOrderItemId,
                    oldTaxList = oldTaxList
                )
            }
        }

        val discountList = mutableListOf<OrderDiscountItem>()

        if (discountChargesModel.isChecked && discountChargesModel.finalAmount.toPriceDouble() > 0.0) {
            discountList += mapDiscount(
                currentOrder = order,
                oldDiscount = oldOrderDiscount,
                terminalId = terminalId,
                orderDateTime = orderDateTime,
                discountChargesModel
            )
        }

        return order.copy(
            orderItems = orderItems,
            orderTaxes = taxes + gratuityTaxes,
            orderDiscount = discountList
        )
    }

    private fun mapOrderItem(
        order: AllOrderData,
        cartItem: ItemCartModel,
        terminalId: Int,
        index: Int,
        orderDateTime: String
    ): OrderItemsItem {

        val localOrderItemId = cartItem.localGeneratedItemId.ifEmpty {
            generateFormattedId(terminalId, index + 1)
        }

        return OrderItemsItem(
            isHoldItem = cartItem.isHoldItem,
            restaurantId = order.restaurantId,
            rating = 0,
            description = cartItem.itemDescription,
            tableId = order.tableId,
            orderDiscount = cartItem.totalBillDicount,
            authorizeEmployeeIdForVoid = order.employeeId,
            isVoidItem = cartItem.isVoidItem,
            categoryId = cartItem.itemCategoryId,
            totalItemPrice = cartItem.totalPrice,
            branchId = order.branchId,
            discountAmountOrPercent = cartItem.itemDisType,
            price = cartItem.itemPrice,
            itemDiscountNotes = "",
            receiptDescriptor = "",
            orderType = order.orderType,
            menuId = cartItem.menuID,
            terminalId = order.terminalId,
            authorizeEmployeeIdForComplementary = order.employeeId,
            specialNotes = cartItem.itemNotes,
            itemCourseTitle = cartItem.itemCourseTitle,
            mItemsCourseId = cartItem.mItemsCourseId,
            quantity = cartItem.itemQty,
            perItemTotalPrice = if (cartItem.isExtraIngradientAvailable == "1")
                cartItem.totalWithExtraPrice else cartItem.itemPrice,
            orderDateTime = orderDateTime,
            itemId = cartItem.itemID,
            itemPreparationTime = cartItem.itemPreparationTime,
            itemWeightType = cartItem.weightType,
            isExtraIngradientAvailable = cartItem.isExtraIngradientAvailable,
            weight = cartItem.weightValue,
            itemWeightPrice = cartItem.itemOriginalPrice,
            employeeId = order.employeeId,
            finalDiscountAmount = cartItem.itemTotalDiscount,
            sessionId = order.sessionId,
            discountValue = cartItem.itemDiscount,
            authorizeEmployeeIdForHold = order.employeeId,
            foodType = cartItem.foodType,
            itemType = cartItem.itemType,
            deleteCommentReasonId = 0,
            isComplementary = cartItem.isComplementary,
            orderItemId = cartItem.itemID,
            deleteComment = cartItem.isVoidReasons,
            name = cartItem.itemName,
            numberOfPersonToServe = cartItem.numberOfPersonToServe,
            isModifiersAvailable = "",
            localGenerateOrderItemId = localOrderItemId,
            guest = cartItem.seatNo.toString(),
            orderId = order.orderId,
            kotPrintCount = cartItem.kotPrintCount,
            kotNumberId = cartItem.kotNumberId,
            orderItemsStep = mapExtras(
                cartItem = cartItem,
                terminalId = terminalId,
                localOrderItemId = localOrderItemId,
                sessionId = order.sessionId,
                branchId = order.branchId,
                terminalIdValue = terminalId
            )
        )
    }

    private fun mapExtras(
        cartItem: ItemCartModel,
        terminalId: Int,
        localOrderItemId: String,
        sessionId: String,
        branchId: Int,
        terminalIdValue: Int
    ): List<OrderItemsStepItem> {

        return cartItem.itemExtra
            .flatMap { it.extraIngredientList }
            .mapIndexed { index, extra ->
                OrderItemsStepItem(
                    isPriceApplicable = extra.isPriceApplicable,
                    quantity = extra.extraQty,
                    childStepId = extra.childStepId,
                    isQuantityApplicable = extra.isQuantityApplicable,
                    sessionId = sessionId,
                    extraIngredientParentName = extra.extraIngredientParentName,
                    stepId = extra.stepId,
                    extraIngredientName = extra.extraIngredientName,
                    branchId = branchId,
                    stepName = extra.stepName,
                    price = extra.price,
                    childStepName = extra.childStepName,
                    priceType = extra.priceType.toString(),
                    terminalId = terminalIdValue,
                    branchExtraIngredientCategoryStepsItemId = extra.branchExtraIngredientCategoryStepsItemId,
                    branchExtraIngredientPriceForParentItemId = extra.branchExtraIngredientPriceForParentItemId,
                    quantityPrice = extra.price,
                    localGenerateOrderItemsStepId = extra.localGenerateOrderItemsStepId.ifEmpty {
                        generateFormattedId(terminalId, index + 1)
                    },
                    branchItemSizeId = extra.branchItemSizeId,
                    localGenerateOrderItemId = localOrderItemId,
                    sequence = extra.sequence
                )
            }
    }

    private fun mapTaxes(
        order: AllOrderData,
        cartItem: ItemCartModel,
        terminalId: Int,
        orderDateTime: String,
        localOrderItemId: String,
        oldTaxList: List<OrderTaxesItem>
    ): List<OrderTaxesItem> {

        return cartItem.itemTaxList.filter { it.isTaxEnable }.mapIndexed { index, tax ->
            val id = oldTaxList.find {
                it.branchTaxRefId == tax.itemTaxBranchId && it.groupTaxId == tax.groupTaxId &&
                        it.localGenerateOrderItemId == cartItem.localGeneratedItemId &&
                        it.itemId == cartItem.itemID && it.mTaxesId == tax.itemTaxID
            }?.localGenerateOrderTaxesId ?: generateFormattedId(terminalId, index + 1)

            OrderTaxesItem(
                taxAmount = tax.itemTax,
                localGenerateOrderTaxesId = id,
                orderDateTime = orderDateTime,
                menuId = tax.menuId,
                itemId = cartItem.itemID,
                restaurantId = order.restaurantId,
                taxName = tax.itemTaxName,
                sequence = tax.sequence,
                groupTaxId = tax.groupTaxId,
                sessionId = order.sessionId,
                mTaxesId = tax.itemTaxID,
                orderItemId = cartItem.itemID,
                branchId = order.branchId,
                taxPercentage = tax.itemTaxPercentage,
                orderTaxesId = 0,
                localGenerateOrderItemId = localOrderItemId,
                orderId = order.orderId,
                isTaxCalculate = if (tax.isTaxEnable) 1 else 0,
                dependentIds = tax.dependentIds,
                dependentAmt = tax.dependentAmount,
                branchTaxRefId = tax.itemTaxBranchId,
                taxRefId = tax.taxRefId
            )
        }
    }

    private fun mapGratuity(
        index: Int,
        subTotalBill: Double,
        order: AllOrderData,
        cartItem: ItemCartModel,
        gratuityChargesModel: CartChargesModel,
        discountChargesModel: CartChargesModel,
        terminalId: Int,
        orderDateTime: String,
        localOrderItemId: String,
        oldTaxList: List<OrderTaxesItem>
    ): List<OrderTaxesItem> {
        val listToPass = mutableListOf<OrderTaxesItem>()

        val id = oldTaxList.find {
            it.groupTaxId == "0" &&
                    it.localGenerateOrderItemId == cartItem.localGeneratedItemId &&
                    it.itemId == cartItem.itemID
        }?.localGenerateOrderTaxesId ?: generateFormattedId(terminalId, index + 1)
        val oldGratuity = oldTaxList.firstOrNull { it.groupTaxId == "0" }
        val isUncheckedBefore = gratuityChargesModel.isChecked/*if (oldGratuity != null) {
            if (gratuityChargesModel.isChecked && oldGratuity.isTaxCalculate == 1) {
                true
            } else oldGratuity.isTaxCalculate == 0

        } else {
            gratuityChargesModel.isChecked
        }*/


        val gratuityAmount = gratuityChargesModel.finalAmount.toPriceDouble()
        val orderDiscount = discountChargesModel.finalAmount.toPriceDouble()
        val gTax = OrderTaxesItem(
            taxAmount = (gratuityAmount * (cartItem.totalPrice - cartItem.totalBillDicount)) / (subTotalBill - orderDiscount),
            localGenerateOrderTaxesId = id,
            orderDateTime = orderDateTime,
            itemId = cartItem.itemID,
            restaurantId = order.restaurantId,
            taxName = "Gratuity",
            isTaxCalculate = if (isUncheckedBefore) 1 else 0,
            sessionId = order.sessionId,
            mTaxesId = 0,
            orderItemId = cartItem.itemID,
            branchId = 0,
            taxPercentage = gratuityChargesModel.enteredValue.toDoubleOrNull() ?: 0.0,
            orderTaxesId = 0,
            localGenerateOrderItemId = localOrderItemId,
            orderId = order.orderId,
            branchTaxRefId = 0,
            taxRefId = null,
            groupTaxId = "0",
            dependentIds = ""
        )
        listToPass.add(gTax)

        return listToPass
    }

    private fun mapDiscount(
        currentOrder: AllOrderData,
        oldDiscount: OrderDiscountItem?,
        terminalId: Int,
        orderDateTime: String,
        discountChargesModel: CartChargesModel
    ): OrderDiscountItem {
        val localId = if (oldDiscount != null) {
            oldDiscount.localGenerateOrderDiscountId
        } else {
            generateFormattedId(terminalId, (1..99).random())
        }

        return OrderDiscountItem(
            orderPaymentId = 0,
            orderDateTime = orderDateTime,
            restaurantId = currentOrder.restaurantId,
            discountAmount = discountChargesModel.enteredValue.toDoubleOrNull(),
            finalDiscountAmount = discountChargesModel.finalAmount.toDoubleOrNull(),
            sessionId = currentOrder.sessionId,
            typeOfDiscount = if (discountChargesModel.isPercentage) DIS_PERCENTAGE.toString() else DIS_AMOUNT.toString(),
            voucherCode = "",
            tableId = currentOrder.tableId.toString(),
            discountAuthorizeEmployeeId = currentOrder.employeeId,
            isRefunded = "",
            orderDiscountId = 0,
            branchId = currentOrder.branchId,
            userId = currentOrder.userId,
            referenceName = "", //this for promotional
            discountAmountOrPercent = if (discountChargesModel.isPercentage) DIS_PERCENTAGE else DIS_AMOUNT,
            employeeId = currentOrder.employeeId,
            mobileNumber = currentOrder.phoneNumber,
            orderId = currentOrder.orderId,
            terminalId = currentOrder.terminalId,
            localGenerateOrderItemId = "",
            localGenerateOrderDiscountId = localId
        )
    }
}
