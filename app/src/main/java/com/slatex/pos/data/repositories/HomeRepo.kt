package com.slatex.pos.data.repositories

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.slatex.pos.core.utils.extensions.toUiModel
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderTypeDao
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.domain.dto.response.order.OrderDetailsItem
import com.slatex.pos.domain.dto.response.sync.OrderTypeList
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.OrderFilter
import com.slatex.pos.domain.order.models.OrderTypeCount
import com.slatex.pos.presentation.features.dashboard.home.OrderUiModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeRepo @Inject constructor(
    private val myPrefs: MyPrefs,
    private val apiService: ApiService,
    private val orderTypeDao: OrderTypeDao,
    private val orderDetailsDao: OrderDetailsDao,
    private val allOrderDataDao: AllOrderDataDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)


    fun getOrderTypeFlowList(): Flow<List<OrderTypeList>> {
        return orderTypeDao.getOrderTypeFlowList()
    }

    // -------------------------------------------------------------
    // 🔹 allOrders
    // Holds the full unfiltered list of orders fetched from Room.
    // Always contains the latest data from the database.
    // All filters operate on this list before posting results to UI.
    // -------------------------------------------------------------
    private val _allOrders = MutableStateFlow<List<AllOrderData>>(emptyList())
    private val allOrders get() = _allOrders.value

    // -------------------------------------------------------------
    // 🔹 _filter / filter
    // Holds the currently selected filters (search text, order type,
    // payment status). UI updates filter using this StateFlow, and
    // then applyFilters() recomputes everything.
    // -------------------------------------------------------------
    private val _filter = MutableStateFlow(OrderFilter())
    val filter: StateFlow<OrderFilter> = _filter.asStateFlow()

    // -------------------------------------------------------------
    // 🔹 _orderTypeCounts / orderTypeCounts
    // Holds the count for each tab (All, Pending, Accepted, Later,
    // Rejected, etc). These counts ignore orderType filter so that
    // tabs always show full totals independent of selected tab.
    // -------------------------------------------------------------
    private val _orderTypeCounts = MutableLiveData<List<OrderTypeCount>>(emptyList())
    val orderTypeCounts: LiveData<List<OrderTypeCount>> = _orderTypeCounts

    // -------------------------------------------------------------
    // 🔹 _orders / orders
    // LiveData exposed to UI containing the filtered + sorted list
    // of orders to display. Updated every time applyFilters() runs.
    // -------------------------------------------------------------
    private val _orders = MutableStateFlow<List<OrderUiModel>>(emptyList())
    val orders = _orders.asStateFlow()
    fun getOrderFlowListByOrderType(orderTypeList: List<Int>) {
        scope.launch {
            allOrderDataDao.getOrderFlowListByType(orderTypeList).collectLatest {
                _allOrders.value = it.toList()
//                updatePaymentStatus(PaymentStatus.PLACED.value)
                applyFilters()
            }
        }

    }

    fun getLatestAllOrderDataByTableId(tableId: Int) : AllOrderData? {
        return allOrders.sortedByDescending { it.orderStartTime }.firstOrNull { it.tableId == tableId }
    }

    fun updateSearchText(text: String) {
        _filter.update { it.copy(searchText = text) }
        applyFilters()
    }

    fun updatePaymentStatus(status: Int?) {
        _filter.update { it.copy(paymentStatus = status) }
        applyFilters()
    }

    fun updateOrderType(type: String) {
        _filter.update { it.copy(orderType = type) }
        applyFilters()
    }

    private fun applyFilters() {
        val currentFilter = _filter.value
        val filtered = getFilteredOrders(currentFilter)
        _orders.value = filtered.sortedByDescending { it.orderStartTime }.map { it.toUiModel() }

        // ⛳ When calculating tab counts, ignore the selected orderType
        getOrderTypeCountsWithoutOrderType(currentFilter)
    }

    // ✅ Applies search, paymentStatus, testOrderMode
    private fun getFilteredOrders(filter: OrderFilter): List<AllOrderData> {
        val testOrderMode = getTestOrderMode()
        return allOrders.filter { order ->
            matchesSearch(order, filter.searchText) &&
                    matchesPaymentStatus(order, filter.paymentStatus) &&
                    matchesOrderType(order, filter.orderType) &&
                    order.isTestOrderMode == testOrderMode
        }
    }

    // ✅ For tab counts: Apply only search + paymentStatus + testOrderMode (not orderType!)
    private fun getOrderTypeCountsWithoutOrderType(filter: OrderFilter) {
        val testOrderMode = getTestOrderMode()

        val filtered = allOrders.filter { order ->
            matchesSearch(order, filter.searchText) &&
                    matchesPaymentStatus(order, filter.paymentStatus) &&
                    order.isTestOrderMode == testOrderMode
        }

        val counts = listOf("-1", "0", "1", "2", "3", "4").map { type ->
            val count = filtered.count { order -> matchesOrderType(order, type) }
            OrderTypeCount(orderType = type, count = count)
        }

        _orderTypeCounts.postValue(counts)
    }

    private fun getTestOrderMode(): String {
        val value = myPrefs[MyPrefs.TEST_ORDER, ""]
        return if (value == "1") "1" else "0"
    }

    private fun matchesSearch(order: AllOrderData, searchText: String): Boolean {
        if (searchText.isBlank()) return true
        return listOf(
            order.ticketNo,
            order.userName,
            order.phoneNumber,
            order.invoiceNo,
            order.street1,
            order.landmark,
            order.city,
            order.pinCode
        )
            .any { it?.contains(searchText, ignoreCase = true) == true }
    }

    private fun matchesPaymentStatus(order: AllOrderData, status: Int?): Boolean {
        return when (status) {
//            1 ->
            3, 4, 5, 6 -> order.paymentStatus == status
            0 -> true
            else -> (((order.paymentStatus == 1 || order.paymentStatus == 2) && order.isAcceptOrder == "1") || (order.isAcceptOrder == "0"))
        }
    }

    private fun matchesOrderType(order: AllOrderData, type: String): Boolean {
        return when (type) {
//            "-1" -> if (order.mOrderModeId == 2) order.isLaterOrder != "1" && order.isAcceptOrder != "0"
//            else order.isLaterOrder != "1"

            "0" -> if (order.mOrderModeId == 2) order.orderType == 0 && order.isLaterOrder != "1" && order.isAcceptOrder != "0"
            else order.orderType == 0 && order.isLaterOrder != "1"

            "1" -> if (order.mOrderModeId == 2) order.orderType == 1 && order.isLaterOrder != "1" && order.isAcceptOrder != "0"
            else order.orderType == 1 && order.isLaterOrder != "1"

            "2" -> if (order.mOrderModeId == 2) order.orderType == 2 && order.isLaterOrder != "1" && order.isAcceptOrder != "0"
            else order.orderType == 2 && order.isLaterOrder != "1"

            "3" -> order.isLaterOrder == "1"

            "4" -> order.mOrderModeId == 2 && order.isAcceptOrder == "0"

            else -> true
        }
    }
}