package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.OrderTypeList
import kotlinx.coroutines.flow.Flow


@Dao
interface OrderTypeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderType(orderTypeList: List<OrderTypeList>)

    @Query("SELECT * FROM order_type ORDER BY orderSequence ASC")
    suspend fun getOrderType(): List<OrderTypeList>

    @Query("SELECT * FROM order_type ORDER BY orderSequence ASC")
    fun getOrderTypeFlowList(): Flow<List<OrderTypeList>>

    @Query("SELECT orderTitle FROM order_type WHERE orderType = :orderTypeID")
    suspend fun getOrderTitleById(orderTypeID: Int): String?

    @Query("DELETE FROM order_type") // Change the table name accordingly
    suspend fun clearTable()
}