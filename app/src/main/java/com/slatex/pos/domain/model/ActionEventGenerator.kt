package com.slatex.pos.domain.model

import com.slatex.pos.core.utils.Constants.ACTION_FULL_ORDER
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestamp
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.local_sync.EventDataParsingModel
import com.slatex.pos.domain.dto.response.local_sync.OrderActionJson
import com.slatex.pos.domain.dto.response.local_sync.OrderActionSyncModel

object ActionEventGenerator {
    fun createEvent(eventDataParsingModel: EventDataParsingModel) : OrderActionSyncModel {
        val myPrefs = MyPrefs()
        val orderActionSyncModel = OrderActionSyncModel(
            branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
            terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
            sessionId = eventDataParsingModel.sessionId,
            employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
            timestamp = eventDataParsingModel.timeStamp ?: getCurrentTimestamp(),
            orderActionJson = when (eventDataParsingModel.actionType) {
                ACTION_FULL_ORDER -> eventDataParsingModel.fullOrderGson ?: ""
                else -> {
                    OrderActionJson(
                        eventDataParsingModel.actionType,
                        eventDataParsingModel.sessionId,
                        eventDataParsingModel.itemCartModel,
                        eventDataParsingModel.orderDetailsItem,
                        eventDataParsingModel.orderPaymentDetailsItem,
                        eventDataParsingModel.paymentStatus ?: 0,
                        eventDataParsingModel.seatList ?: arrayListOf(),
                        eventDataParsingModel.paymentTransactionSession ?: "",
                        eventDataParsingModel.refundAmount ?: 0.00,
                        eventDataParsingModel.refundTips ?: 0.00,
                        eventDataParsingModel.isDelete ?: false,
                        eventDataParsingModel.cashDrawerDetails,
                        eventDataParsingModel.cashDrawerHistory,
                        eventDataParsingModel.checkInCheckOut,
                        eventDataParsingModel.breakInBreakOut,
                        eventDataParsingModel.orderMode
                    ).toJson()
                }
            },
            mOfflineSyncTypeId = (if (eventDataParsingModel.mOfflineSyncTypeId == null) {
                1
            } else {
                eventDataParsingModel.mOfflineSyncTypeId
            })!!,
            mSyncType = eventDataParsingModel.actionType,
            isSync = "0",
            orderValue = eventDataParsingModel.orderValue ?: ""
        )
        return orderActionSyncModel
    }

}