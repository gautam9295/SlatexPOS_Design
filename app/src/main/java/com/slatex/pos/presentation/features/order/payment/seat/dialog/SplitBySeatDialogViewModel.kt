package com.slatex.pos.presentation.features.order.payment.seat.dialog

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.generateSessionId
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.core.utils.extensions.toIntNumber
import com.slatex.pos.core.utils.extensions.toItemCartModel
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.features.auth.login.LoginEvent
import com.slatex.pos.presentation.features.order.payment.ui.reducers.PaymentTotalReducer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.div
import kotlin.times
import kotlin.toString

@HiltViewModel
@Stable
class SplitBySeatDialogViewModel @Inject constructor(
    private val useCase: BuildSplitSeatDialogUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplitBySeatUiState())
    val uiState: StateFlow<SplitBySeatUiState> = _uiState
    private val _events = MutableSharedFlow<SplitBySeatDialogEvent>()
    val events = _events.asSharedFlow()
    private fun sendEvent(event: SplitBySeatDialogEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun initialize(allOrderData: AllOrderData, initialItems: List<SplitOptionPayments>) {
        val items = buildSeatSplitItems(allOrderData)
        val seats = initialItems.map { it.seatItemId }
        val seatItems = buildInitialSeatMap(items, 1)

        _uiState.update {
            it.copy(
                allOrderData = allOrderData,
                initialItems = initialItems,
                originalItems = items,
                seatItems = seatItems,
                selectedSeat = null,
                selectedItemIds = emptySet()
            )
        }
    }

    private fun buildSeatSplitItems(order: AllOrderData?): List<OrderItemsItem> {
        return order?.orderItems ?: emptyList()
    }

    fun updateSelection(seat: Int?, itemIds: Set<String>) {
        _uiState.update {
            it.copy(
                selectedSeat = seat,
                selectedItemIds = itemIds
            )
        }
    }

    fun moveSelectedItemsToSeat(targetSeat: Int) {
        val state = _uiState.value
        val source = state.selectedSeat ?: return
        val ids = state.selectedItemIds

        if (ids.isEmpty() || source == targetSeat) return

        val updatedSeatItems = normalizeSeats(
            moveItems(state.seatItems, source, targetSeat, ids)
        )

        _uiState.update {
            it.copy(
                seatItems = updatedSeatItems,
                selectedSeat = null,
                selectedItemIds = emptySet()
            )
        }
    }

    fun onSubmitClick() {
        viewModelScope.launch {
            val state = _uiState.value
            state.allOrderData?.let { allOrderData ->
                val (splitList,updateItems) = useCase.invoke(
                    allOrderData = allOrderData,
                    seatItems = state.seatItems
                )
                Logger.i("Split Item List ==> ${Gson().toJson(splitList)}")
                sendEvent(SplitBySeatDialogEvent.Submit(splitList,updateItems))
            }
        }
    }

    fun buildUpdatedItemList(): List<SplitOptionPayments> {
        val state = _uiState.value
        val itemsWithSeat =
            buildUpdatedItemList(state.allOrderData?.orderItems ?: emptyList(), state.seatItems)
        val splitPayments = createSplitPayments(
            allOrderData = state.allOrderData!!,
            items = itemsWithSeat,
            selectedPayOption = 4,
            sessionId = state.allOrderData.sessionId ?: ""
        )
        return splitPayments
    }

    fun createSplitPayments(
        allOrderData: AllOrderData,
        items: List<OrderItemsItem>,
        selectedPayOption: Int,
        sessionId: String?
    ): MutableList<SplitOptionPayments> {
        val groupedSeat = items.groupBy {
            if (it.guest == "0") "1" else it.guest
        }
        val taxMap =
            allOrderData.orderTaxes.groupBy { it.localGenerateOrderItemId }
                .mapValues { entry ->
                    entry.value.sumOf {
                        val isTaxApplicable = it.isTaxCalculate == 1 || it.taxName == "Gratuity"
                        if (isTaxApplicable) {
                            (it.taxAmount ?: 0.0) + (it.dependentAmt ?: 0.0)
                        } else {
                            0.0
                        }
                    }
                }

        val resultSeat = groupedSeat.mapValues { entry ->
            val items = entry.value

            items
                .filter { it.isComplementary != 1 && it.isVoidItem != 1 }
                .sumOf { item ->
                    val itemTotal = (((item.totalItemPrice
                        ?: 0.0) - (item.orderDiscount!!)) + (item.orderPackaging
                        ?: 0.0) + (item.orderDelivery ?: 0.0))
                    val taxTotal =
                        taxMap[item.localGenerateOrderItemId!!]
                            ?: 0.0
                    (itemTotal + taxTotal).roundOff()
                }
        }
        val diff = (allOrderData.totalBill - resultSeat.values.sum().roundOff()).roundOff()
        val adjustedResult = resultSeat.toMutableMap()
        if (diff != 0.0 && adjustedResult.isNotEmpty()) {
            val lastKey = adjustedResult.keys.last()
            adjustedResult[lastKey] = (adjustedResult[lastKey] ?: 0.0) + diff
        }
        val seatList = mutableListOf<SplitOptionPayments>()
        adjustedResult.forEach { (seat, total) ->

            val mItemSeatNo = seat
            val splitAmount = total / 1
            val formattedSplitAmount = splitAmount.roundOff()
            val correctedTotal = formattedSplitAmount * 1
            val difference = total - correctedTotal

            val finalAmount = (formattedSplitAmount + difference).roundOff()
            val splitOptionPayment = SplitOptionPayments(
                totalAmount = finalAmount,
                availableAmount = finalAmount,
                mSplitOptionId = selectedPayOption,
                seatItemId = mItemSeatNo!!.toInt(),
                receivedAmount = 0.0,
                sessionId = sessionId,
                splitOptionSessionId = generateSessionId()
            )

            seatList.add(splitOptionPayment)
        }
        seatList.sortBy { it.seatItemId }

        return seatList
    }


    fun resetState() {
        _uiState.value = SplitBySeatUiState()
    }

    private fun buildInitialSeatMap(
        items: List<OrderItemsItem>,
        defaultSeatNo: Int
    ): Map<Int, List<SeatItemUi>> =
        items.withIndex()
            .groupBy(
                { (_, item) -> (item.guest.toIntNumber().takeIf { it > 0 } ?: defaultSeatNo) },
                { (i, item) ->
                    SeatItemUi(
                        id = item.localGenerateOrderItemId.ifEmpty { "${item.itemId}_$i" },
                        item = item
                    )
                }
            )
            .toSortedMap()

    private fun moveItems(
        current: Map<Int, List<SeatItemUi>>,
        fromSeat: Int,
        toSeat: Int,
        ids: Set<String>
    ): Map<Int, List<SeatItemUi>> {
        val mutable = current.toMutableMap()
        val from = mutable[fromSeat].orEmpty()

        val (moving, staying) = from.partition { it.id in ids }
        if (moving.isEmpty()) return current

        mutable[toSeat] = mutable[toSeat].orEmpty() + moving

        if (staying.isEmpty()) mutable.remove(fromSeat)
        else mutable[fromSeat] = staying

        return mutable.toSortedMap()
    }

    private fun normalizeSeats(
        current: Map<Int, List<SeatItemUi>>
    ): Map<Int, List<SeatItemUi>> {
        val nonEmpty = current.values.filter { it.isNotEmpty() }

        return nonEmpty
            .mapIndexed { index, list -> (index + 1) to list }
            .toMap()
            .toSortedMap()
    }

    private fun buildUpdatedItemList(
        original: List<OrderItemsItem>,
        seatItems: Map<Int, List<SeatItemUi>>
    ): List<OrderItemsItem> {

        val seatById = seatItems.flatMap { (seat, list) ->
            list.map { it.id to seat }
        }.toMap()

        return original
            .mapIndexed { i, item ->
                val id = item.localGenerateOrderItemId.ifEmpty { "${item.itemId}_$i" }
                item.copy(guest = (seatById[id] ?: item.guest).toString())
            }
            .sortedBy { it.guest }
    }

}
