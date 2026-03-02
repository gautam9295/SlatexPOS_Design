package com.slatex.pos.data.managers

import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Constants.TABLE_ALL
import com.slatex.pos.core.utils.Constants.TABLE_OCCUPIED
import com.slatex.pos.core.utils.extensions.toBase64
import com.slatex.pos.core.utils.extensions.toBitmap
import com.slatex.pos.data.local.room.dao.CanvasItemDao
import com.slatex.pos.data.repositories.table_layout.TableUpdateRepository
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.TableCanvasUpdateEvent
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class TableUpdateManager @Inject constructor(
    private val repo: TableUpdateRepository
) {

    suspend fun releaseTable(
        allOrderData: AllOrderData
    ) {
        val tableId = allOrderData.tableId ?: return

        repo.getCanvasItemByOrderId(tableId)?.let { selectedCanvas ->
            // Update canvas state
            selectedCanvas.apply {
                isBooked = false
                tableOption = TABLE_ALL.toString()
                sessionId = allOrderData.sessionId
                homeBitmap = this.toBitmap(MyApp.appContext).toBase64()
            }

            // Persist updates
            repo.updateItem(selectedCanvas)

        }
    }

    suspend fun bookTable(
        allOrderData: AllOrderData
    ) {
        val tableId = allOrderData.tableId ?: return

        repo.getCanvasItemByOrderId(tableId)?.let { selectedCanvas ->

            when (PaymentStatus.from(allOrderData.paymentStatus)) {
                PaymentStatus.PLACED, PaymentStatus.PARTIALLY_PAID -> {

                    selectedCanvas.apply {
                        isBooked = true
                        tableOption = TABLE_OCCUPIED.toString()
                        sessionId = allOrderData.sessionId
                        homeBitmap = this.toBitmap(MyApp.appContext).toBase64()
                    }
                }

                else -> {
                    selectedCanvas.apply {
                        isBooked = false
                        tableOption = TABLE_ALL.toString()
                        sessionId = allOrderData.sessionId
                        homeBitmap = this.toBitmap(MyApp.appContext).toBase64()
                    }
                }
            }

            repo.updateItem(selectedCanvas)
            EventBusCustom.post(
                tag = EventType.TABLE_CANVAS_UPDATE_EVENT,
                event = TableCanvasUpdateEvent(
                    allOrderData.sessionId,
                    tableId
                )
            )
        }
    }
}
