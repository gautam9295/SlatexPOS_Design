package com.slatex.pos.presentation.features.order.cart.usecase

import com.slatex.pos.core.utils.Constants.DIS_AMOUNT
import com.slatex.pos.core.utils.Constants.DIS_PERCENTAGE
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.domain.dto.response.sync.GratuityDetails
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.domain.order.models.cart.ItemTaxModel

object CalculateCartLogics {

    fun calculateDiscount(
        items: List<ItemCartModel>,
        discountValue: Double,
        discountType: Int, // DIS_AMOUNT or DIS_PERCENTAGE
        isDiscountEnabled: Boolean
    ): DiscountResult {

        if (!isDiscountEnabled || items.isEmpty()) {
            return DiscountResult(
                totalDiscount = 0.0,
                updatedItems = items.map { it.copy(totalBillDicount = 0.0) }
            )
        }

        val validItems =
            items.filter { it.isVoidItem == 0 && it.isComplementary == 0 }

        if (validItems.isEmpty()) {
            return DiscountResult(0.0, items)
        }

        val subTotal = validItems.sumOf { it.totalPrice }

        var totalDiscount = 0.0

        val updatedItems = items.map { item ->

            if (item.isVoidItem == 1 || item.isComplementary == 1) {
                item.copy(totalBillDicount = 0.0)
            } else {

                val itemDiscount = when (discountType) {

                    DIS_AMOUNT -> {
                        if (subTotal == 0.0) 0.0
                        else (discountValue * item.totalPrice) / subTotal
                    }

                    DIS_PERCENTAGE -> {
                        (item.totalPrice * discountValue) / 100
                    }

                    else -> 0.0
                }

                totalDiscount += itemDiscount
                item.copy(totalBillDicount = itemDiscount)
            }
        }

        return DiscountResult(
            totalDiscount = totalDiscount,
            updatedItems = updatedItems
        )
    }

    private fun distributeCharge(
        items: List<ItemCartModel>,
        value: Double,
        type: Int,
        enabled: Boolean,
        setter: (ItemCartModel, Double) -> ItemCartModel
    ): Pair<Double, List<ItemCartModel>> {

        if (!enabled || items.isEmpty()) {
            return 0.0 to items.map { setter(it, 0.0) }
        }

        val validIndexed = items.withIndex()
            .filter { it.value.isVoidItem == 0 && it.value.isComplementary == 0 }

        if (validIndexed.isEmpty()) {
            return 0.0 to items
        }

        val sumTotal = validIndexed.sumOf { it.value.totalPrice }
        val sumDiscount = validIndexed.sumOf { it.value.totalBillDicount }
        val totalAfterDiscount = sumTotal - sumDiscount

        val calculated = DoubleArray(items.size)
        var runningTotal = 0.0

        validIndexed.forEach { indexed ->

            val item = indexed.value

            var charge = when (type) {

                DIS_AMOUNT -> when {
                    totalAfterDiscount > 0 ->
                        value * (item.totalPrice - item.totalBillDicount) / totalAfterDiscount

                    sumTotal > 0 ->
                        value * item.totalPrice / sumTotal

                    else -> 0.0
                }

                DIS_PERCENTAGE ->
                    ((item.totalPrice - item.totalBillDicount) * value) / 100

                else -> 0.0
            }

            charge = charge
            calculated[indexed.index] = charge
            runningTotal += charge
        }

        // 🎯 Remainder adjustment
        val expectedTotal = if (type == DIS_AMOUNT) value else runningTotal
        val remainder = (expectedTotal - runningTotal).roundOff()

        if (remainder != 0.0) {
            val lastIndex = validIndexed.last().index
            calculated[lastIndex] = (calculated[lastIndex] + remainder).roundOff()
        }

        var finalTotal = 0.0

        val updatedItems = items.mapIndexed { index, item ->

            if (item.isVoidItem == 1 || item.isComplementary == 1) {
                setter(item, 0.0)
            } else {
                val charge = calculated[index]
                finalTotal += charge
                setter(item, charge)
            }
        }

        return finalTotal.roundOff() to updatedItems
    }


    fun calculatePackaging(
        items: List<ItemCartModel>,
        packagingValue: Double,
        packagingType: Int,
        isPackagingEnabled: Boolean
    ): PackagingResult {

        val (total, updated) = distributeCharge(
            items,
            packagingValue,
            packagingType,
            isPackagingEnabled
        ) { item, charge ->
            item.copy(itemPackaging = charge)
        }

        return PackagingResult(total, updated)
    }

    fun calculateDelivery(
        items: List<ItemCartModel>,
        deliveryValue: Double,
        deliveryType: Int,
        isDeliveryEnabled: Boolean
    ): DeliveryResult {

        val (total, updated) = distributeCharge(
            items,
            deliveryValue,
            deliveryType,
            isDeliveryEnabled
        ) { item, charge ->
            item.copy(itemDelivery = charge)
        }

        return DeliveryResult(total, updated)
    }


    fun calculateGratuity(
        items: List<ItemCartModel>,
        gratuityDetails: GratuityDetails?,
        isGratuityEnabled: Boolean,
        manualPercent: Double? = null
    ): GratuityResult {

        if (items.isEmpty()) {
            return GratuityResult(
                gratuityAmount = 0.0,
                appliedPercent = null,
                isGratuityApplied = false
            )
        }

        val validItems =
            items.filter { it.isVoidItem == 0 && it.isComplementary == 0 }

        if (validItems.isEmpty()) {
            return GratuityResult(0.0, null, false)
        }

        val totalAfterDiscount =
            validItems.sumOf { it.totalPrice - it.totalBillDicount }

        if (gratuityDetails == null) {
            return GratuityResult(
                gratuityAmount = 0.0,
                appliedPercent = null,
                isGratuityApplied = false
            )
        }

        val gratuityPercent =
            manualPercent ?: gratuityDetails.gratuityPercent ?: 0.0

        val gratuityAmount =
            (totalAfterDiscount * gratuityPercent) / 100

        return GratuityResult(
            gratuityAmount = gratuityAmount,
            appliedPercent = gratuityPercent,
            isGratuityApplied = isGratuityEnabled
        )
    }
    fun calculateTaxesCommon(
        items: List<ItemCartModel>,
        taxes: List<TaxDetails>,
        orderType: OrderType,
        includeOtherChargesInTax: Boolean,
        includeGratuityInTax: Boolean,
        gratuityPercent: Double = 0.0
    ): TaxCalculationResult {

        val taxMap = mutableMapOf<String, TaxDetails>()

        val updatedItems = items.map { it.copy(itemTaxList = ArrayList()) }

        val validItems =
            updatedItems.filter { it.isVoidItem == 0 && it.isComplementary == 0 }

        validItems.forEach { item ->

            val applicableTaxes =
                taxes.filter { tax ->
                    tax.menuIds.isNullOrBlank() ||
                            tax.menuIds
                                ?.split(",")
                                ?.mapNotNull { it.trim().toIntOrNull() }
                                ?.contains(item.menuID) == true
                }

            applicableTaxes.forEach { tax ->
                // ❌ TAX DISABLED → insert zero tax & skip calculation
                if (!tax.isTaxEnabled) {

                    item.itemTaxList.add(
                        ItemTaxModel(
                            itemTaxID = tax.mTaxesId ?: 0,
                            itemTax = 0.0,
                            itemTaxName = tax.displayName.orEmpty(),
                            sequence = tax.sequence ?: 0,
                            itemTaxPercentage = tax.taxPercent ?: 0.0,
                            isTaxEnable = false,
                            dependentIds = tax.depenciesServiceChargeIds.orEmpty(),
                            itemTaxBranchId = tax.branchTaxRefId ?: 0,
                            taxRefId = tax.taxRefId ?: 0,
                            groupTaxId = tax.groupTaxId.orEmpty(),
                            dependentAmount = 0.0,
                            menuId = tax.menuIds.orEmpty()
                        )
                    )

                    val key = tax.groupTaxId.orEmpty()
                    val existing = taxMap[key]

                    taxMap[key] =
                        existing?.copy(
                            totalAmountAfterTax = existing.totalAmountAfterTax
                        )
                            ?: tax.copy(totalAmountAfterTax = 0.0)

                    return@forEach // ⛔ skip calculation
                }


                // ✅ NORMAL TAX CALCULATION CONTINUES BELOW
                val baseAmount = item.totalPrice - item.totalBillDicount

                val taxableAmount = when (orderType) {

                     OrderType.TAKEAWAY -> {
                        val packaging =
                            if (includeOtherChargesInTax) item.itemPackaging else 0.0
                        baseAmount + packaging
                    }

                    OrderType.DELIVERY -> {
                        val charges =
                            if (includeOtherChargesInTax)
                                item.itemPackaging + item.itemDelivery
                            else 0.0
                        baseAmount + charges
                    }

                    OrderType.DINE_IN -> { // DINE-IN
                        val gratuity =
                            if (includeGratuityInTax)
                                (baseAmount * gratuityPercent) / 100
                            else 0.0
                        baseAmount + gratuity
                    }
                }

                val taxAmount =
                    (taxableAmount * (tax.taxPercent ?: 0.0)) / 100

                val dependencyTax =
                    applicableTaxes.find {
                        it.isTaxEnabled &&
                                it.depenciesServiceChargeIds
                                    ?.split(",")
                                    ?.contains(tax.branchTaxRefId.toString()) == true
                    }

                val dependentAmount =
                    if (dependencyTax != null && dependencyTax.isTaxEnabled) {
                        ((taxableAmount * (dependencyTax.taxPercent ?: 0.0)) / 100) *
                                (tax.taxPercent ?: 0.0) / 100
                    } else 0.0

                item.itemTaxList.add(

                    ItemTaxModel(
                        itemTaxID = tax.mTaxesId ?: 0,
                        itemTax = taxAmount,
                        itemTaxName = tax.displayName.orEmpty(),
                        sequence = tax.sequence ?: 0,
                        itemTaxPercentage = tax.taxPercent ?: 0.0,
                        isTaxEnable = tax.isTaxEnabled,
                        dependentIds = tax.depenciesServiceChargeIds.orEmpty(),
                        itemTaxBranchId = tax.branchTaxRefId ?: 0,
                        taxRefId = tax.taxRefId ?: 0,
                        groupTaxId = tax.groupTaxId.orEmpty(),
                        dependentAmount = dependentAmount,
                        menuId = tax.menuIds.orEmpty()
                    )
                )

                val key = tax.groupTaxId.orEmpty()
                val existing = taxMap[key]

                taxMap[key] =
                    if (existing == null) {
                        tax.copy(totalAmountAfterTax = taxAmount + dependentAmount)
                    } else {
                        existing.copy(
                            totalAmountAfterTax =
                                existing.totalAmountAfterTax + taxAmount + dependentAmount
                        )
                    }
            }
        }

        return TaxCalculationResult(
            updatedItems = updatedItems,
            groupedTaxes = taxMap.values.toList()
        )
    }

//    fun applyDiscount() {
//
//        val result = calculateDiscount(
//            items = itemCartModel,
//            discountValue = discountInput,
//            discountType = selectionTotalDisType,
//            isDiscountEnabled = isDiscountSwitchOn
//        )
//
//        itemCartModel = result.updatedItems
//        isDiscountAmount = result.totalDiscount.roundOff()
//
//        if (orderType == "0") {
//            applyGratuity()
//        } else {
//            applyPackaging()
//        }
//    }


//    fun applyPackaging() {
//
//        val result = calculatePackaging(
//            items = itemCartModel,
//            packagingValue = packagingInput,
//            packagingType = selectionPackageType,
//            isPackagingEnabled = isPackagingSwitchOn
//        )
//
//        itemCartModel = result.updatedItems
//        packagingAmount = result.totalPackaging.roundOff()
//
//        if (orderType == "2") {
//            applyDelivery(false)
//        } else {
//            calculateTaxes(taxList)
//        }
//    }

//    fun applyDelivery(isEditOrder: Boolean) {
//
//        val result = calculateDelivery(
//            items = itemCartModel,
//            deliveryValue = deliveryInput,
//            deliveryType = selectionDeliveryType,
//            isDeliveryEnabled = isDeliverySwitchOn
//        )
//
//        itemCartModel = result.updatedItems
//        deliveryAmount = result.totalDelivery.roundOff()
//
//        calculateTaxes(taxList)
//
//        if (isEditOrder) {
//            viewModel.updateDelivery(
//                orderDetailsList.first().sessionId.orEmpty(),
//                selectionDeliveryType.toString(),
//                deliveryInput,
//                deliveryAmount
//            )
//        }
//    }

//    fun applyGratuity() {
//
//        val result = calculateGratuity(
//            items = itemCartModel,
//            gratuityList = gratuityDataList,
//            seatingCapacity = seatingCapacity,
//            isGratuityEnabled = isGratuitySwitchOn,
//            manualPercent = gratuityInput // null if empty
//        )
//
//        gratuityAmount = result.gratuityAmount.roundOff()
//
//        if (!result.isGratuityApplied && !sessionId.isNullOrEmpty()) {
//            viewModel.deleteGratuityBySessionId(sessionId)
//        }
//
//        calculateTaxes(taxList)
//    }


}

data class TempChargesDiscountDto(
    val typeIsPercentage : Boolean,
    val value : Double
)
data class DiscountResult(
    val totalDiscount: Double,
    val updatedItems: List<ItemCartModel>
)

data class PackagingResult(
    val totalPackaging: Double,
    val updatedItems: List<ItemCartModel>
)
data class GratuityResult(
    val gratuityAmount: Double,
    val appliedPercent: Double?,
    val isGratuityApplied: Boolean
)

data class DeliveryResult(
    val totalDelivery: Double,
    val updatedItems: List<ItemCartModel>
)
data class TaxCalculationResult(
    val updatedItems: List<ItemCartModel>,
    val groupedTaxes: List<TaxDetails>
)


