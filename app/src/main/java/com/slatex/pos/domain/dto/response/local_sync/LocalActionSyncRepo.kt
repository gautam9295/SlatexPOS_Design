package com.slatex.pos.domain.dto.response.local_sync


import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalActionSyncRepo @Inject constructor(
    private val orderActionSyncHistoryDao: OrderActionSyncHistoryDao,
) {
    suspend fun insertAction(orderActionSyncModel: OrderActionSyncModel): Int {
        return withContext(Dispatchers.IO) {
            orderActionSyncHistoryDao.insertOrderAction(orderActionSyncModel).toInt()
        }
    }
}