package com.slatex.pos.presentation.features.dashboard.home

import android.content.Context
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.data.managers.WebsiteOrderManager
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.HomeRepo
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.OrderTypeList
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.component.tablayout.dto.TabItem
import com.slatex.pos.presentation.features.base.BaseViewModel
import com.slatex.pos.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepo: HomeRepo,
    private val websiteOrderManager: WebsiteOrderManager
) : BaseViewModel() {

    /* ---------- UI STATE ---------- */

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    /* ---------- EVENTS ---------- */

    private val _homeEvents = MutableSharedFlow<HomeEvent>()
    val homeEvents = _homeEvents.asSharedFlow()

    private fun sendEvent(event: HomeEvent) {
        viewModelScope.launch { _homeEvents.emit(event) }
    }

    /* ---------- ORDERS ---------- */

    val orderList = homeRepo.orders
        .sample(500)
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    /* ---------- INIT ---------- */

    init {
        Logger.i("HomeViewModel => init")

        observeOrderTypes()
        observeOrderCounts()

        // Apply default filters
        selectTab(_uiState.value.selectedTab)
        applyStatus(_uiState.value.selectedStatus)
        onSearchChange(_uiState.value.searchQuery)
    }

    /* ---------- TAB HANDLING ---------- */

    fun selectTab(key: Int) {
        _uiState.update { it.copy(selectedTab = key) }
        homeRepo.updateOrderType(key.toString())
    }

    /* ---------- SEARCH ---------- */

    fun onSearchChange(text: String) {
        _uiState.update { it.copy(searchQuery = text) }
        homeRepo.updateSearchText(text)
    }

    /* ---------- FILTER MENU ---------- */

    fun showFilterMenu(value: Boolean) {
        _uiState.update { it.copy(showFilterMenu = value) }
    }

    /* ---------- STATUS FILTER ---------- */

    fun applyStatus(statusText: String) {

        _uiState.update {
            it.copy(
                selectedStatus = statusText,
                showFilterMenu = false
            )
        }

        val status = when (statusText) {
            "All" -> 0
            "Open" -> 1
            "Paid" -> 3
            "Void" -> 4
            "Refunded" -> 5
            "Complimentary" -> 6
            else -> 0
        }

        homeRepo.updatePaymentStatus(status)
    }

    /* ---------- OBSERVERS ---------- */

    private fun observeOrderTypes() {
        viewModelScope.launch {
            homeRepo.getOrderTypeFlowList().collectLatest { list ->
                val tabs = buildTabs(list)

                _uiState.update { it.copy(tabs = tabs) }

                homeRepo.getOrderFlowListByOrderType(
                    list.map { it.orderType }
                )
            }
        }
    }

    private fun observeOrderCounts() {
        viewModelScope.launch {
            homeRepo.orderTypeCounts
                .asFlow()
                .collectLatest { list ->

                    val countMap =
                        list.associate { it.orderType.toInt() to it.count }

                    _uiState.update { state ->
                        state.copy(
                            tabs = state.tabs.map {
                                it.copy(count = countMap[it.key] ?: 0)
                            }
                        )
                    }
                }
        }
    }

    private fun buildTabs(orderTypes: List<OrderTypeList>): List<TabItem> {

        val typeToTab: Map<Int, (OrderTypeList) -> TabItem> = mapOf(
            0 to { it.toTabItem(0, DineInTabBadgeColor, DineInTabBgColor, "Dine in") },
            1 to { it.toTabItem(1, TakeAwayTabBadgeColor, TakeAwayTabBgColor, "Take away") },
            2 to { it.toTabItem(2, DeliveryTabBadgeColor, DeliveryTabBgColor, "Delivery") },
            3 to { it.toTabItem(3, FutureTabBadgeColor, FutureTabBgColor, "Future") },
            4 to { it.toTabItem(4, WebTabBadgeColor, WebTabBgColor, "Web") }
        )

        return listOf(
            TabItem(-1, "All", 0, false, AllTabBadgeColor, AllTabBgColor)
        ) + orderTypes.mapNotNull { type ->
            typeToTab[type.orderType]?.invoke(type)
        }
    }

    /* ---------- ACCEPT / REJECT ---------- */

    fun orderAcceptRejectEvent(event: OrderAcceptRejectEvent) {
        when (event) {
            is OrderAcceptRejectEvent.Accept ->
                displayAcceptDialog(true, event.allOrderData)

            is OrderAcceptRejectEvent.Reject ->
                displayRejectDialog(true, event.allOrderData)
        }
    }

    fun handleAcceptOrder(order: AllOrderData) {
        viewModelScope.launch {
            websiteOrderManager.handleAcceptOrder(order)
            displayAcceptDialog(false, null)
        }
    }

    fun handleRejectOrder(order: AllOrderData, context: Context) {
        viewModelScope.launch {

            if (!isOnline(context)) {
                showSnackBar("No Internet Connection")
                displayRejectDialog(false, null)
                return@launch
            }

            val payments = order.orderPaymentDetails

            if (payments.isNotEmpty() &&
                (payments.first().masterPaymentId == 2 ||
                        payments.first().masterPaymentId == 4)
            ) {

                when (val result =
                    websiteOrderManager.paymentRefund(
                        RequestParameters.paymentRefundRequest(
                            order.sessionId,
                            payments,
                            0
                        )
                    )) {

                    is NetworkResponse.Success -> {
                        websiteOrderManager.handleRejectOrder(order)
                        showSnackBar(
                            result.data.message,
                            SnackbarType.SUCCESS
                        )
                    }

                    is NetworkResponse.Error ->
                        showSnackBar(result.error.message.toString())
                }
            } else {
                websiteOrderManager.handleRejectOrder(order)
            }

            displayRejectDialog(false, null)
        }
    }

     fun displayAcceptDialog(show: Boolean, order: AllOrderData?) {
        _uiState.update {
            it.copy(
                showAcceptOrderAlertDialog = show,
                allOrderData = order
            )
        }
    }

    private fun displayRejectDialog(show: Boolean, order: AllOrderData?) {
        _uiState.update {
            it.copy(
                showRejectOrderAlertDialog = show,
                allOrderData = order
            )
        }
    }

    /* ---------- TABLE CLICK ---------- */

    fun onTableClicked(item: CanvasItem) {
        viewModelScope.launch {
            val order =
                homeRepo.getLatestAllOrderDataByTableId(item.tableNO)

            sendEvent(HomeEvent.TableClick(item, order))
        }
    }
}

/* ---------- Mapper ---------- */

private fun OrderTypeList.toTabItem(
    key: Int,
    badgeColor: androidx.compose.ui.graphics.Color,
    bgColor: androidx.compose.ui.graphics.Color,
    defaultLabel: String
) = TabItem(
    key = key,
    label = orderTitle ?: defaultLabel,
    count = 0,
    isSelected = false,
    badgeColor = badgeColor,
    bgColor = bgColor
)
