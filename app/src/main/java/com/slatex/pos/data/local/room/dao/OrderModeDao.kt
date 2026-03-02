package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.OrderMode
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderModeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderModes(orderMode: List<OrderMode>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderMode(orderMode: OrderMode)

    @Query("SELECT * FROM orderMode")
    suspend fun getOrderModes(): List<OrderMode>

    @Query("SELECT * FROM orderMode where isActive = 1 AND restaurantId > 0")
    fun getActiveOrderModeFlowList(): Flow<List<OrderMode>>

    @Query("SELECT * FROM orderMode where restaurantId > 0")
    fun getAllOrderModeFlowList(): Flow<List<OrderMode>>


    @Query("SELECT * FROM orderMode WHERE mOrderModeId = :orderModeId ")
    suspend fun getDataOrderMode(orderModeId:Int): OrderMode

    @Query(" UPDATE orderMode SET orderModeTitle = :name ,description = :description ,isActive = :isOrderModeEnabled WHERE mOrderModeId = :modeId")
    suspend fun updateOrderModeLocal( name: String,description: String,modeId:Int,isOrderModeEnabled : String): Int

    @Query("DELETE FROM orderMode") // Change the table name accordingly
    suspend fun clearTable()

    @Query("SELECT * FROM orderMode WHERE mOrderModeId = :orderModeId")
    suspend fun getDataCheckOrderMode(orderModeId: Int): OrderMode?

}