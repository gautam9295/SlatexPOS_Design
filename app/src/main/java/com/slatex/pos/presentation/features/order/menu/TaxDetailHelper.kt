package com.slatex.pos.presentation.features.order.menu

import com.slatex.pos.domain.dto.response.sync.TaxDetails

object TaxDetailHelper {
    fun getApplicableTaxes(
        allTaxes : List<TaxDetails>,
        orderType: String,
        tableId: String?,
        menuIds: List<String>
    ): List<TaxDetails> {

        return allTaxes.filter { tax ->

            // 1️⃣ Order type check
            val orderTypeMatched =
                tax.taxType?.contains(orderType) == true

            if (!orderTypeMatched) return@filter false

            // 2️⃣ Table applicability
            val tableMatched = tax.isApplicableForTable(tableId)


            // 3️⃣ Menu applicability
            val menuMatched = tax.isApplicableForMenu(menuIds)

            tableMatched && menuMatched
        }
    }

    fun TaxDetails.isApplicableForTable(tableId: String?): Boolean =
        isAllTableApplicable == "1" ||
                (!tableId.isNullOrEmpty() && tableIds?.contains(tableId) == true)

    fun TaxDetails.isApplicableForMenu(menuIds: List<String>): Boolean =
        isAllMenuApplicable == "1" ||
                menuIds.any { this.menuIds?.contains(it) == true }


}