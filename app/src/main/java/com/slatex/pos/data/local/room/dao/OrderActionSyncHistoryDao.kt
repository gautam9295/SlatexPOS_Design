package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.dto.response.local_sync.OrderActionSyncModel


@Dao
interface OrderActionSyncHistoryDao {

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrderAction(item: OrderActionSyncModel): Long

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderMultipleActions(list: List<OrderActionSyncModel>)

    @Query("SELECT * FROM order_action_sync_history WHERE (:sessionId = '' OR sessionId = :sessionId)")
    suspend fun getOrderAction(sessionId: String): List<OrderActionSyncModel>

    @Query("SELECT * FROM order_action_sync_history WHERE isSync IS '0' ORDER BY timestamp ASC")
    suspend fun getSingleOrderByAscending(): OrderActionSyncModel?

    @Query("SELECT * FROM order_action_sync_history WHERE sessionId=:sessionId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getSingleOrderLastAction(sessionId: String): OrderActionSyncModel?

    @Query("UPDATE order_action_sync_history SET isSync = 1 WHERE sessionId =:sessionId AND timestamp=:timestamp")
    suspend fun updateEventStatusProcessed(sessionId: String, timestamp: Long): Int

    @Query("DELETE FROM order_action_sync_history")
    suspend fun clearOrderAction()

    @Query("SELECT timestamp FROM order_action_sync_history WHERE terminalId != :terminalId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestEventTimeStamp(terminalId: Int): Long?

    @Query(
        """
    SELECT * FROM order_action_sync_history AS main
    WHERE timestamp > :timestamp AND timestamp = (
        SELECT MAX(timestamp) 
        FROM order_action_sync_history AS sub 
        WHERE sub.sessionId = main.sessionId
    )
    """
    )
    suspend fun getLatestEventsBySessionAfter(timestamp: Long): List<OrderActionSyncModel>


    @Query("SELECT EXISTS(SELECT 1 FROM order_action_sync_history WHERE sessionId = :sessionId AND timestamp >= :timestamp LIMIT 1)")
    suspend fun hasDataNewerThan(timestamp: Long,sessionId: String): Boolean


}