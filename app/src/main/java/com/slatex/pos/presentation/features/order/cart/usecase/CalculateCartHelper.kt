package com.slatex.pos.presentation.features.order.cart.usecase

import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.domain.dto.response.sync.GratuityDetails
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.collections.sumOf

object CalculateCartHelper {
    fun recalculatePosOrder(
        originalItems: List<ItemCartModel>,
        discountConfig: DiscountConfig,
        packagingConfig: PackagingConfig,
        deliveryConfig: DeliveryConfig,
        gratuityConfig: GratuityConfig,
        taxConfig: TaxConfig
    ): PosCalculationResult {

        /* ---------------- DISCOUNT ---------------- */

        val discountResult = CalculateCartLogics.calculateDiscount(
            items = originalItems,
            discountValue = discountConfig.value,
            discountType = discountConfig.type,
            isDiscountEnabled = discountConfig.enabled
        )

        /* ---------------- PACKAGING ---------------- */

        val packagingResult = CalculateCartLogics.calculatePackaging(
            items = discountResult.updatedItems,
            packagingValue = packagingConfig.value,
            packagingType = packagingConfig.type,
            isPackagingEnabled = packagingConfig.enabled
        )

        /* ---------------- DELIVERY ---------------- */

        val deliveryResult = CalculateCartLogics.calculateDelivery(
            items = packagingResult.updatedItems,
            deliveryValue = deliveryConfig.value,
            deliveryType = deliveryConfig.type,
            isDeliveryEnabled = deliveryConfig.enabled
        )

        /* ---------------- GRATUITY ---------------- */

        val gratuityResult = CalculateCartLogics.calculateGratuity(
            items = deliveryResult.updatedItems,
            gratuityDetails = gratuityConfig.gratuityDetails,
            isGratuityEnabled = gratuityConfig.enabled,
            manualPercent = gratuityConfig.manualPercent
        )

        /* ---------------- TAXES ---------------- */

        val taxResult = CalculateCartLogics.calculateTaxesCommon(
            items = deliveryResult.updatedItems,
            taxes = taxConfig.taxes,
            orderType = taxConfig.orderType,
            includeOtherChargesInTax = taxConfig.includeOtherChargesInTax,
            includeGratuityInTax = taxConfig.includeGratuityInTax,
            gratuityPercent = gratuityResult.appliedPercent ?: 0.0
        )

        /* ---------------- GRAND TOTAL ---------------- */

        val itemsTotal =
            taxResult.updatedItems
                .filter { it.isVoidItem == 0 && it.isComplementary == 0 }
                .sumOf {
                    (it.totalPrice.roundOff() -
                            it.totalBillDicount +
                            it.itemPackaging +
                            it.itemDelivery)
                }

        val totalTax = taxResult.groupedTaxes.sumOf { it.totalAmountAfterTax.roundOff() }

        val grandTotal =
            itemsTotal +
                    gratuityResult.gratuityAmount.roundOff() +
                    totalTax

        return PosCalculationResult(
            items = taxResult.updatedItems,
            discountAmount = discountResult.totalDiscount,
            packagingAmount = packagingResult.totalPackaging,
            deliveryAmount = deliveryResult.totalDelivery,
            gratuityAmount = gratuityResult.gratuityAmount,
            taxes = taxResult.groupedTaxes,
            grandTotal = grandTotal
        )
    }


    fun logCalculation(posCalculationResult: PosCalculationResult) {
        val subTotal =
            posCalculationResult.items.filter { it.isVoidItem == 0 && it.isComplementary == 0 }
                .sumOf { it.totalPrice }

        val taxBreakdown = posCalculationResult.taxes
            .joinToString(separator = "\n") {
                "${it.displayName.toText().padEnd(10)} : ${it.totalAmountAfterTax}"
            }
        Logger.i(
            """
    =========================================
                Calculate For Cart
    =========================================
    SubTotal   : $subTotal
    Discount   : ${posCalculationResult.discountAmount}
    Packaging  : ${posCalculationResult.packagingAmount}
    Delivery   : ${posCalculationResult.deliveryAmount}
    Gratuity   : ${posCalculationResult.gratuityAmount}
    Taxes:
    $taxBreakdown
    -----------------------------------------
    Total      : ${posCalculationResult.grandTotal}
    =========================================
    """.trimIndent()
        )
    }
}

data class DiscountConfig(
    val enabled: Boolean,
    val value: Double,
    val type: Int // DIS_AMOUNT / DIS_PERCENTAGE
)

data class PackagingConfig(
    val enabled: Boolean,
    val value: Double,
    val type: Int
)

data class DeliveryConfig(
    val enabled: Boolean,
    val value: Double,
    val type: Int
)

data class GratuityConfig(
    val enabled: Boolean,
    val manualPercent: Double? = null,
    val gratuityDetails: GratuityDetails?
)

data class TaxConfig(
    val taxes: List<TaxDetails>,
    val orderType: OrderType,
    val includeOtherChargesInTax: Boolean,
    val includeGratuityInTax: Boolean
)

data class PosCalculationResult(
    val items: List<ItemCartModel>,
    val discountAmount: Double,
    val packagingAmount: Double,
    val deliveryAmount: Double,
    val gratuityAmount: Double,
    val taxes: List<TaxDetails>,
    val grandTotal: Double
)
