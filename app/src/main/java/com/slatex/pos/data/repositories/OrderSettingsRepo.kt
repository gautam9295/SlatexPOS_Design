package com.slatex.pos.data.repositories

import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.OrderModeDao
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.domain.dto.response.sync.OrderMode
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderSettingsRepo @Inject constructor(
    private val apiService: ApiService,
    private val myPrefs: MyPrefs,
    private val orderModeDao: OrderModeDao
) {
    fun getAllOrderModeFlowList(): Flow<List<OrderMode>> {
        return orderModeDao.getAllOrderModeFlowList()
    }

    suspend fun updateOrderMode(request: Map<String, Any>): NetworkResponse<AppResponse<OrderMode>> {
        return apiService.updateOrderMode(request)
    }

    suspend fun insertOrderMode(orderMode: OrderMode) {
        return orderModeDao.insertOrderMode(orderMode)
    }

    suspend fun updateOrderModeLocal(
        name: String,
        description: String,
        modeId: Int,
        isOrderModeEnabled: String
    ): Int {
        return orderModeDao.updateOrderModeLocal(name, description, modeId, isOrderModeEnabled)
    }

    fun getRestaurantId(): Int =
        myPrefs[MyPrefs.RESTAURANT_ID, 0]

}
