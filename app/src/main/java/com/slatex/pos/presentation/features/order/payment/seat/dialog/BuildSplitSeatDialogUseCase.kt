package com.slatex.pos.presentation.features.order.payment.seat.dialog

import com.slatex.pos.core.utils.extensions.generateSessionId
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.toIntNumber
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.order.models.AllOrderData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BuildSplitSeatDialogUseCase @Inject constructor() {

    suspend operator fun invoke(
        allOrderData: AllOrderData,
        seatItems: Map<Int, List<SeatItemUi>>,
        selectedPayOption: Int = 4
    ): Pair<List<SplitOptionPayments>, List<OrderItemsItem>> = withContext(Dispatchers.Default) {

        val itemsWithSeat =
            buildUpdatedItemList(
                original = allOrderData.orderItems,
                seatItems = seatItems
            )

        val splitList = createSplitPayments(
            allOrderData = allOrderData,
            items = itemsWithSeat,
            selectedPayOption = selectedPayOption,
            sessionId = allOrderData.sessionId
        )

        return@withContext (Pair(splitList, itemsWithSeat))
    }

    // -------------------------------------------------------

    private fun buildUpdatedItemList(
        original: List<OrderItemsItem>,
        seatItems: Map<Int, List<SeatItemUi>>
    ): List<OrderItemsItem> {

        if (original.isEmpty()) return emptyList()

        val seatById = HashMap<String, Int>(original.size)

        seatItems.forEach { (seat, list) ->
            list.forEach {
                seatById[it.id] = seat
            }
        }

        return original
            .mapIndexed { index, item ->

                val id =
                    item.localGenerateOrderItemId.ifEmpty {
                        "${item.itemId}_$index"
                    }

                val seat =
                    seatById[id]
                        ?: item.guest.toIntNumber()

                item.copy(guest = seat.toString())
            }
            .sortedBy { it.guest }
    }

    // -------------------------------------------------------

    private fun createSplitPayments(
        allOrderData: AllOrderData,
        items: List<OrderItemsItem>,
        selectedPayOption: Int,
        sessionId: String?
    ): List<SplitOptionPayments> {

        if (items.isEmpty()) return emptyList()

        // ---------- Tax Map ----------
        val taxMap = HashMap<String, Double>(allOrderData.orderTaxes.size)

        for (tax in allOrderData.orderTaxes) {

            val isTaxApplicable =
                tax.isTaxCalculate == 1 || tax.taxName == "Gratuity"

            if (!isTaxApplicable) continue

            val key = tax.localGenerateOrderItemId ?: continue

            val value =
                (tax.taxAmount ?: 0.0) + (tax.dependentAmt)

            taxMap[key] = (taxMap[key] ?: 0.0) + value
        }

        // ---------- Seat totals ----------
        val seatTotals = LinkedHashMap<Int, Double>()

        for (item in items) {

            if (item.isComplementary == 1 || item.isVoidItem == 1)
                continue

            val seat =
                if (item.guest == "0") 1
                else item.guest.toIntNumber()

            val itemTotal =
                ((item.totalItemPrice ?: 0.0)
                        - (item.orderDiscount ?: 0.0)
                        + (item.orderPackaging ?: 0.0)
                        + (item.orderDelivery ?: 0.0))

            val taxTotal =
                taxMap[item.localGenerateOrderItemId]
                    ?: 0.0

            val total =
                (itemTotal + taxTotal).roundOff()

            seatTotals[seat] =
                (seatTotals[seat] ?: 0.0) + total
        }

        // ---------- Diff Adjustment ----------
        val calculatedSum =
            seatTotals.values.sum().roundOff()

        val diff =
            (allOrderData.totalBill - calculatedSum)
                .roundOff()

        if (diff != 0.0 && seatTotals.isNotEmpty()) {
            val lastKey = seatTotals.keys.last()
            seatTotals[lastKey] =
                (seatTotals[lastKey] ?: 0.0) + diff
        }

        // ---------- Build Result ----------
        return seatTotals.map { (seat, total) ->

            val formatted = total.roundOff()
            val difference = total - formatted

            val finalAmount =
                (formatted + difference).roundOff()

            SplitOptionPayments(
                totalAmount = finalAmount,
                availableAmount = finalAmount,
                mSplitOptionId = selectedPayOption,
                seatItemId = seat,
                receivedAmount = 0.0,
                sessionId = sessionId,
                splitOptionSessionId = generateSessionId()
            )
        }.sortedBy { it.seatItemId }
    }
}