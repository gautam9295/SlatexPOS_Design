package com.slatex.pos.presentation.features.order.payment.evenly

import com.slatex.pos.core.utils.extensions.generateFormattedId
import com.slatex.pos.core.utils.extensions.generateSessionId
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.presentation.features.order.payment.ui.PaymentUiState
import javax.inject.Inject


class SplitEvenlyReducer @Inject constructor(
    private val myPrefs: MyPrefs
) {

    fun reduce(
        state: PaymentUiState,
        action: SplitEvenlyAction
    ): PaymentUiState {
        val terminalID = myPrefs[MyPrefs.TERMINAL_ID, 0]
        return when (action) {

            is SplitEvenlyAction.Select ->
                state.copy(
                    amountDue = action.item.availableAmount.toPriceString(),
                    selectedSplitEvenlyItem = action.item
                )

            is SplitEvenlyAction.Combine -> {
                val combined = state.splitOptionPaymentsEvenly.first().copy(
                    totalAmount = state.allOrderData?.totalBill ?: 0.0,
                    availableAmount = state.allOrderData?.totalBill ?: 0.0
                )
                state.copy(
                    splitOptionPaymentsEvenly = listOf(combined),
                    amountDue = combined.availableAmount.toPriceString(),
                    selectedSplitEvenlyItem = combined
                )
            }

            is SplitEvenlyAction.AddMore -> {
                val currentList = state.splitOptionPaymentsEvenly
                val newCount = currentList.size + 1

                val totalAmount = (state.allOrderData?.totalBill ?: 0.0).roundOff()

                // Base split rounded to 2 decimals
                val baseAmount = (totalAmount / newCount).roundOff()

                // Calculate remaining cents after equal distribution
                val distributedTotal = baseAmount * newCount
                val remaining = (totalAmount - distributedTotal).roundOff()

                val updatedList = buildList {

                    currentList.forEachIndexed { index, item ->

                        // If this is going to be the last item (existing last before adding new one)
                        val isLastExisting = index == currentList.lastIndex

                        val finalAmount =
                            if (isLastExisting) (baseAmount + remaining).roundOff()
                            else baseAmount

                        add(
                            item.copy(
                                totalAmount = finalAmount,
                                seatItemId = index + 1,
                                availableAmount = (finalAmount - (item.receivedAmount ?: 0.0))
                                    .coerceAtLeast(0.0)
                            )
                        )
                    }

                    // Add new seat (always treated as last)
                    val newSeatAmount =
                        if (currentList.isEmpty()) totalAmount
                        else baseAmount

                    add(
                        currentList.firstOrNull()?.copy(
                            splitOptionSessionId = generateFormattedId(terminalID, newCount),
                            seatItemId = newCount,
                            totalAmount = newSeatAmount,
                            receivedAmount = 0.0,
                            availableAmount = newSeatAmount
                        ) ?: run {
                            // Fallback if list was empty
                            SplitOptionPayments(
                                splitOptionSessionId = generateFormattedId(terminalID, newCount),
                                seatItemId = newCount,
                                totalAmount = totalAmount,
                                receivedAmount = 0.0,
                                availableAmount = totalAmount
                            )
                        }
                    )
                }

                val firstPending = updatedList.firstOrNull { (it.availableAmount ?: 0.0) > 0.0 }

                state.copy(
                    splitOptionPaymentsEvenly = updatedList,
                    selectedSplitEvenlyItem = firstPending,
                    amountDue = (firstPending?.availableAmount
                        ?: state.allOrderData?.totalBill
                        ?: 0.0).toPriceString()
                )

//                val currentList = state.splitOptionPaymentsEvenly
//                val newCount = currentList.size + 1
//
//                val totalAmount = (state.allOrderData?.totalBill ?: 0.0).roundOff()
//                val perItem = totalAmount / newCount
//
//                val updatedList = buildList {
//                    // Update existing seats
//                    currentList.forEachIndexed { index, item ->
//                        add(
//                            item.copy(
//                                totalAmount = perItem,
//                                seatItemId = index + 1,
//                                // Do NOT touch receivedAmount
//                                availableAmount = (perItem - (item.receivedAmount ?: 0.0))
//                                    .coerceAtLeast(0.0)
//                            )
//                        )
//                    }
//
//                    // Add new seat (fresh, unpaid)
//                    add(
//                        currentList.first().copy(
//                            splitOptionSessionId = generateFormattedId(terminalID,newCount),
//                            seatItemId = newCount,
//                            totalAmount = perItem,
//                            receivedAmount = 0.0,
//                            availableAmount = perItem
//                        )
//                    )
//                }
//
//                state.copy(
//                    splitOptionPaymentsEvenly = updatedList,
//                    selectedSplitEvenlyItem = updatedList.first { (it.availableAmount ?: 0.0) > 0.0 },
//                    amountDue = (updatedList.firstOrNull { (it.availableAmount ?: 0.0) > 0.0 }?.availableAmount ?: state.allOrderData?.totalBill ?: 0.0).toPriceString()
//                )
            }
        }
    }
}
