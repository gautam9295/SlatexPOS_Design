package com.slatex.pos.presentation.features.order.payment.ui.reducers

import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.domain.dto.response.order.OrderTaxesItem
import com.slatex.pos.domain.order.models.AllOrderData
import javax.inject.Inject

class PaymentTotalReducer @Inject constructor() {

    fun reduce(
        allOrderData: AllOrderData
    ): GetTotalModel {
        Logger.i("allOrderData.order_items ==> ${allOrderData.orderItems.size}")
        val orderItems = allOrderData.orderItems
        val orderTaxes = allOrderData.orderTaxes
        val orderDiscounts = allOrderData.orderDiscount

        // ✅ Subtotal (excluding complementary/void items)
        val subTotal = orderItems
            .filter { it.isComplementary == 0 && it.isVoidItem == 0 }
            .sumOf { (it.totalItemPrice ?: 0.0) - (it.orderDiscount ?: 0.0) }
//            .roundOff()

        // ✅ Taxes (grouped)
        val groupTaxList = groupPreTaxesToShow(combineTaxesByMTaxesId(orderTaxes))
        val totalOrderTax = groupTaxList
            .filter { it.isTaxCalculate == 1 }
            .sumOf { ((it.taxAmount ?: 0.0) + it.dependentAmt).roundOff() }
//            .roundOff()

        // ✅ Gratuity
        val gratuityAmount = orderTaxes
            .filter { it.groupTaxId == "0" }
            .sumOf { it.taxAmount ?: 0.0 }
//            .roundOff()

        // ✅ Packaging & Delivery
        val packagingAmount = (allOrderData.packagingTotalCharges ?: 0.0)
//            .roundOff()
        val deliveryAmount = (allOrderData.deliveryTotalCharges ?: 0.0)
//            .roundOff()

        // ✅ Discount (only first, as per your logic)
        val totalDiscount = (orderDiscounts.firstOrNull()?.discountAmount ?: 0.0)
//            .roundOff()

        // ✅ Total
        val totalOrderPrice =
            (subTotal + totalOrderTax + gratuityAmount + packagingAmount + deliveryAmount)
//                .roundOff()

        Logger.i(
            """
        $$$$$$$$$$$$$$$$$$$$$$$$$$$
        Total     --> $totalOrderPrice
        Discount  --> $totalDiscount
        SubTotal  --> $subTotal
        Gratuity  --> $gratuityAmount
        Packaging --> $packagingAmount
        Delivery  --> $deliveryAmount
        Taxes     --> $totalOrderTax
        $$$$$$$$$$$$$$$$$$$$$$$$$$$
        """.trimIndent()
        )

        return GetTotalModel(
            total = totalOrderPrice,
            discount = totalDiscount,
            subTotal = subTotal,
            gratuity = gratuityAmount,
            packaging = packagingAmount,
            delivery = deliveryAmount,
            taxes = totalOrderTax
        )
    }

    private fun groupPreTaxesToShow(orderTaxesList: List<OrderTaxesItem>): ArrayList<OrderTaxesItem> {
        val mTaxList = ArrayList(orderTaxesList.filter { it.taxName != "Gratuity" })
        val groupTax = mTaxList.groupBy { it.groupTaxId }

        val groupedTaxList = groupTax.map { (_, taxes) ->
            val firstTax = taxes.first()
            firstTax.copy(
                taxAmount = taxes.sumOf { it.taxAmount ?: 0.0 },
                taxPercentage = taxes.sumOf { it.taxPercentage ?: 0.0 },
                dependentAmt = taxes.sumOf { it.dependentAmt ?: 0.0 }
            )
        } as ArrayList<OrderTaxesItem>

        groupedTaxList.sortBy { it.sequence }
        return groupedTaxList
    }

    private fun combineTaxesByMTaxesId(orderTaxesItems: List<OrderTaxesItem>): List<OrderTaxesItem> =
        orderTaxesItems.groupBy { it.groupTaxId }.map { (_, taxes) ->
            val firstTax = taxes.first()
            firstTax.copy(
                taxAmount = taxes.sumOf { it.taxAmount ?: 0.0 },
                dependentAmt = taxes.sumOf { it.dependentAmt ?: 0.0 }
            )
        }
}

data class GetTotalModel(
    val total: Double = 0.0,
    val discount: Double = 0.0,
    val subTotal: Double = 0.0,
    val gratuity: Double = 0.0,
    val packaging: Double = 0.0,
    val delivery: Double = 0.0,
    val taxes: Double = 0.0
)