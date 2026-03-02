package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import kotlinx.coroutines.flow.Flow


@Dao
interface CanvasItemDao {

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertItem(item: List<CanvasItem>)

    @Transaction
    @Update
    fun updateItem(item: CanvasItem)

    @Transaction
    @Query("UPDATE canvas_items SET orderDetailRoomId = :sessionId WHERE tableNO = :tableId ")
    fun updateTableIdByCanvas(tableId: Int, sessionId: String): Int

    @Transaction
    @Query("SELECT * FROM canvas_items WHERE tableNO = :orderId")
    fun getCanvasItemByOrderId(orderId: Int): CanvasItem

    @Transaction
    @Query("SELECT * FROM canvas_items WHERE tableNO = :tableNO")
    fun getCanvasItemByTableNo(tableNO: Int): CanvasItem

//    @Transaction
//    fun updateAndVerify(orderId: Int, newTableId: Int): Boolean {
//        val rowsUpdated = updateTableIdByCanvas(orderId, newTableId)
//        val updatedItem = getCanvasItemByOrderId(orderId)
//        return rowsUpdated > 0 && updatedItem.tableNO == newTableId
//    }

    @Transaction
    @Delete
    fun deleteItem(item: CanvasItem)

    @Transaction
    @Query("SELECT * FROM canvas_items WHERE floorNo = :floorId")
    fun getAllItems(floorId: Int): List<CanvasItem>

    @Transaction
    @Query("SELECT * FROM canvas_items WHERE floorNo = :floorId")
    fun getAllFlowItems(floorId: Int): Flow<List<CanvasItem>>

    @Transaction
    @Query("SELECT * FROM canvas_items WHERE isBooked = 1 AND floorNo = :floorID")
    suspend fun getBookedItemsByFloor(floorID: Int): List<CanvasItem>

    @Transaction
    @Query("SELECT * FROM canvas_items WHERE isBooked = 1 AND orderDetailRoomId = :sessionId")
    suspend fun getBookedListOrderID(sessionId: String): List<CanvasItem>


    @Transaction
    @Query("SELECT * FROM canvas_items")
    fun getAllCanvasList(): List<CanvasItem>

    @Transaction
    @Query("SELECT * FROM canvas_items")
    fun getAllCanvasFlowList(): Flow<List<CanvasItem>>

    @Transaction
    @Query("DELETE FROM canvas_items WHERE floorNo = :floorId")
    fun clearAllItems(floorId: Int)

    @Transaction
    @Query("DELETE FROM canvas_items")
    suspend fun clearTable()

    @Transaction
    @Query("DELETE FROM canvas_items WHERE floorNo = :floorId AND tableNO=:tableNO  ")
    fun clearItem(floorId: Int, tableNO: Int)
}