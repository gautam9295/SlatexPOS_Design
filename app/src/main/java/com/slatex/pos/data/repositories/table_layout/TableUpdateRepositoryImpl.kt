package com.slatex.pos.data.repositories.table_layout

import com.slatex.pos.data.local.room.dao.CanvasItemDao
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import jakarta.inject.Inject

class TableUpdateRepositoryImpl @Inject constructor(
    private val canvasItemDao: CanvasItemDao,
) : TableUpdateRepository {
    override fun getCanvasItemByOrderId(orderId: Int): CanvasItem {
        return canvasItemDao.getCanvasItemByOrderId(orderId)
    }

    override suspend fun updateItem(canvasItem: CanvasItem) {
        canvasItemDao.updateItem(canvasItem)
    }

}
