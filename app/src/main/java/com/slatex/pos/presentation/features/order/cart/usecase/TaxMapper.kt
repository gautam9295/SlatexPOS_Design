package com.slatex.pos.presentation.features.order.cart.usecase

import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.order.models.AllOrderData

object TaxMapper {

    fun fromExistingOrder(order: AllOrderData): List<TaxDetails> {
        return order.orderTaxes
            .groupBy { it.groupTaxId to it.taxName }
            .mapNotNull { (_, taxes) ->

                val base = taxes.first()

                if (base.taxName == "Gratuity") return@mapNotNull null

                TaxDetails().apply {
                    branchId = base.branchId
                    taxRefId = base.branchTaxRefId
                    groupTaxId = base.groupTaxId
                    branchTaxRefId = base.branchTaxRefId
                    mTaxesId = base.mTaxesId

                    displayName = base.taxName
                    taxPercent = base.taxPercentage
                    isTaxEnabled = base.isTaxEnabled
                    sequence = base.sequence

                    depenciesServiceChargeIds = base.dependentIds
                    menuIds = base.menuId
                    restaurantId = base.restaurantId ?: 0

                    totalAmountAfterTax =
                        taxes.sumOf { it.taxAmount ?: 0.0 } +
                                taxes.sumOf { it.dependentAmt ?: 0.0 }
                }
            }
    }
}
