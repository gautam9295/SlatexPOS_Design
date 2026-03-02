package com.slatex.pos.presentation.features.dashboard.home.order_history

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.DateUtil.formatDate
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@Stable
class OrderHistoryViewModel @Inject constructor(
    private val repo: OrderRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderHistoryUiState())
    val uiState: StateFlow<OrderHistoryUiState> = _uiState

    private val _events = MutableSharedFlow<OrderHistoryEvent>()
    val events = _events.asSharedFlow()

    /* ---------------- INITIAL ---------------- */

    fun loadInitial(context: Context) {
        fetchOrders(context, page = 0, isPagination = false)
    }

    fun loadNextPage(context: Context) {
        val state = _uiState.value
        if (!state.canPaginate || state.isPageLoading || state.hasReachedEnd) return
        fetchOrders(context, page = state.pageNo + 1, isPagination = true)
    }

    /* ---------------- SEARCH ---------------- */

    fun onSearchChange(context: Context, value: String) {
        _uiState.update {
            it.copy(
                searchQuery = value,
                showTypeMenu = false,
                showStatusMenu = false
            )
        }

        val trimmed = value.trim()

        if (trimmed.length >= 3) {
            reload(context, trimmed)
        } else if (trimmed.isEmpty()) {
            reload(context, "")
        }
    }

    /* ---------------- FILTERS ---------------- */

    fun onOrderTypeSelected(context: Context, type: OrderTypeFilter) {
        _uiState.update {
            it.copy(
                selectedOrderType = type,
                showTypeMenu = false
            )
        }
        reload(context)
    }

    fun onOrderStatusSelected(context: Context, status: OrderStatusFilter) {
        _uiState.update {
            it.copy(
                selectedOrderStatus = status,
                showStatusMenu = false
            )
        }
        reload(context)
    }

    fun toggleTypeMenu() {
        _uiState.update {
            it.copy(
                showTypeMenu = !it.showTypeMenu,
                showStatusMenu = false
            )
        }
    }

    fun toggleStatusMenu() {
        _uiState.update {
            it.copy(
                showStatusMenu = !it.showStatusMenu,
                showTypeMenu = false
            )
        }
    }

    fun dismissMenus() {
        _uiState.update {
            it.copy(showTypeMenu = false, showStatusMenu = false)
        }
    }

    /* ---------------- DATE FILTER ---------------- */

    fun onDateSelected(context: Context, date: String) {
        _uiState.update {
            it.copy(selectedDate = date)
        }
        reload(context)
    }

    /* ---------------- DATA ---------------- */

    private fun reload(context: Context, search: String? = null) {
        _uiState.update {
            it.copy(
                pageNo = 0,
                orders = emptyList(),
                hasReachedEnd = false,
                canPaginate = true,
                isEmpty = false,
                searchQuery = search ?: it.searchQuery
            )
        }
        fetchOrders(context, page = 0, isPagination = false)
    }

    private fun fetchOrders(
        context: Context,
        page: Int,
        isPagination: Boolean
    ) {
        viewModelScope.launch {

            if (!isOnline(context)) {
                sendError("No Internet Connection")
                return@launch
            }

            _uiState.update {
                if (isPagination)
                    it.copy(isPageLoading = true)
                else
                    it.copy(isInitialLoading = true)
            }

            val state = _uiState.value

            val formattedDate =
                if (state.selectedDate != null) formatDate(state.selectedDate) else ""

            when (
                val result = repo.getOrderHistory(
                    RequestParameters.getOrderHistoryRequest(
                        reqFilterType = state.selectedOrderStatus.apiValue,
                        date = formattedDate,
                        orderType = state.selectedOrderType.apiValue,
                        search = state.searchQuery,
                        pageNo = page
                    )
                )
            ) {
                is NetworkResponse.Success -> {
                    val newItems = result.data.result.orEmpty()
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            isPageLoading = false,
                            pageNo = page,
                            hasReachedEnd = newItems.isEmpty(),
                            canPaginate = newItems.isNotEmpty(),
                            isEmpty = !isPagination && newItems.isEmpty(),
                            orders = if (isPagination)
                                it.orders + newItems
                            else newItems
                        )
                    }
                }

                is NetworkResponse.Error -> {
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            isPageLoading = false
                        )
                    }
                    sendError(result.error.message.orEmpty())
                }
            }
        }
    }

    private fun sendError(msg: String) {
        viewModelScope.launch {
            _events.emit(
                OrderHistoryEvent.ShowSnackbar(
                    SnackbarVisualsCustom(message = msg)
                )
            )
        }
    }

    fun onCancelClick(context: Context) {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedOrderType = OrderTypeFilter.ORDER_TYPE,
                selectedOrderStatus = OrderStatusFilter.ORDER_STATUS,
                selectedDate = null,
                pageNo = 0,
                orders = emptyList(),
                hasReachedEnd = false,
                canPaginate = true,
                isEmpty = false,
                showTypeMenu = false,
                showStatusMenu = false
            )
        }

        fetchOrders(
            context = context,
            page = 0,
            isPagination = false
        )
    }

    fun printItem(
        allOrderData: AllOrderData,
        seatNo: List<Int>? = null,
        printBySeat: Boolean? = null,
        combine: Boolean? = null
    ) {
        viewModelScope.launch {
            repo.handleInvoicePrinterList(
                allOrderData,
                seatNo,
                printBySeat,
                combine
            )
        }
    }
}
