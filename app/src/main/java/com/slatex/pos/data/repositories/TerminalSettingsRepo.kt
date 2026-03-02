package com.slatex.pos.data.repositories


import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.domain.dto.response.auth.LoginResponse
import com.slatex.pos.domain.dto.response.sync.OrderTypeList
import com.slatex.pos.domain.order.enums.OrderType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TerminalSettingsRepo @Inject constructor(
    private val apiService: ApiService,
    private val myPrefs: MyPrefs
) {
    fun getAllowedOrderTypes(): List<OrderType> {
        val storedList: List<OrderTypeList> =
            myPrefs.getList(MyPrefs.ALLOW_ORDER_TYPE, OrderTypeList::class.java)
                .orEmpty()

        return storedList.filter { it.orderType < 3 } .map { orderType ->
            OrderType.from(orderType.orderType)
        }
    }

    fun getDefaultOrderType(): OrderType =
        when (myPrefs[MyPrefs.DEFAULT_ORDER_TYPE, ""]) {
            "0" -> OrderType.DINE_IN
            "1" -> OrderType.TAKEAWAY
            "2" -> OrderType.DELIVERY
            else -> OrderType.DINE_IN
        }


    fun setDefaultValueBasedOnSelection(value: OrderType) {
        val value = when (value) {
            OrderType.DINE_IN -> "0"
            OrderType.TAKEAWAY -> "1"
            OrderType.DELIVERY -> "2"
        }
        myPrefs[MyPrefs.DEFAULT_ORDER_TYPE] = value
    }

    suspend fun updateTerminalSetting(request: Map<String, Any>): NetworkResponse<AppResponse<LoginResponse>> {
        return apiService.updateTerminalSetting(request)
    }

    fun setAutoLockEnabled(enabled: Boolean) {
        myPrefs[MyPrefs.IS_ACTIVITY_TIMEOUT_ON] = enabled
    }

    fun isAutoLockEnabled(): Boolean =
        myPrefs[MyPrefs.IS_ACTIVITY_TIMEOUT_ON, false]


}
