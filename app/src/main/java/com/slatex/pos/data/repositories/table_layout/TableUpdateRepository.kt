package com.slatex.pos.data.repositories.table_layout

import com.slatex.pos.domain.dto.response.sync.CanvasItem

interface TableUpdateRepository {
    fun getCanvasItemByOrderId(orderId: Int): CanvasItem?
    suspend fun updateItem(canvasItem: CanvasItem)

}
