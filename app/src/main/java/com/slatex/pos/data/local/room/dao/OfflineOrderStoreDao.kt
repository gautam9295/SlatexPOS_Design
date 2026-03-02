package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.model.offline_event.OfflineOrderStore
import kotlinx.coroutines.flow.Flow


@Dao
interface OfflineOrderStoreDao {
    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOfflineOrderStore(item: OfflineOrderStore)

    @Query("SELECT * FROM offline_order_store WHERE (:sessionId = '' OR sessionId = :sessionId)")
    suspend fun getOfflineOrderStore(sessionId: String): List<OfflineOrderStore>

    @Query("SELECT * FROM offline_order_store WHERE isSync = 0")
    suspend fun getNotSyncedOfflineOrderStore(): List<OfflineOrderStore>

    @Query("""
    SELECT * FROM offline_order_store o
    WHERE o.isSync = 0
    AND o.localSyncTimestamp = (
        SELECT MAX(i.localSyncTimestamp)
        FROM offline_order_store i
        WHERE i.sessionId = o.sessionId
        AND i.isSync = 0
    )
    ORDER BY o.localSyncTimestamp ASC
""")
    fun observeLatestUnsyncedPerSession(): Flow<List<OfflineOrderStore>>

    @Query("UPDATE offline_order_store SET isSync = :isSync WHERE localGenerateOrderOfflineSyncHistoryId = :id")
    suspend fun updateIsSyncById(id: String, isSync: Boolean)

    @Query("UPDATE offline_order_store SET isSync = :isSync WHERE sessionId = :sessionId")
    suspend fun updateIsSyncBySessionId(sessionId: String, isSync: Boolean)

    @Query("SELECT COUNT(*) = 0 FROM offline_order_store WHERE isSync = 0")
    suspend fun areAllOrdersSynced(): Boolean

    @Query("SELECT COUNT(*) = 0 FROM offline_order_store WHERE  mOfflineSyncTypeId = 2 AND isSync = 0")
    suspend fun areAllTimeCardEventSynced(): Boolean

    @Query("SELECT localSyncTimestamp FROM offline_order_store WHERE terminalId != :terminalId ORDER BY localSyncTimestamp DESC LIMIT 1")
    fun getLatestEventTimeStamp(terminalId: Int): String?

    @Query("SELECT EXISTS(SELECT 1 FROM offline_order_store WHERE sessionId = :sessionId AND localSyncTimestamp >= :timestamp LIMIT 1)")
    suspend fun hasDataNewerThan(timestamp: String,sessionId: String): Boolean

    @Query("DELETE FROM offline_order_store")
    suspend fun clearOfflineOrderStore()

    @Query("DELETE FROM offline_order_store WHERE sessionId = :sessionId")
    fun deleteOfflineData(sessionId: String)
}