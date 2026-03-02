package com.slatex.pos.domain.dto.response.local_sync

import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetails
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.order.OrderDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.OrderMode
import com.slatex.pos.domain.order.models.cart.ItemCartModel


data class EventDataParsingModel(
    var sessionId: String,
    var actionType: Int,
    var fullOrderGson: String? = null,
    val timeStamp : Long? = null,

    var mOfflineSyncTypeId : Int? = null,
    var paymentStatus: Int? = null,
    var itemCartModel: ItemCartModel? = null,
    var orderDetailsItem: OrderDetailsItem? = null,
    var orderPaymentDetailsItem: OrderPaymentDetailsItem? = null,
    var seatList: ArrayList<SplitOptionPayments>? = null,
    var paymentTransactionSession: String? = null,
    var refundAmount: Double? = null,
    var refundTips: Double? = null,
    var isDelete: Boolean? = null,
    var cashDrawerDetails: CashDrawerDetails? = null,
    var cashDrawerHistory: CashDrawerHistory? = null,
    var checkInCheckOut: CheckInCheckOut? = null,
    var breakInBreakOut: BreakInBreakOut? = null,
    var orderValue: String? = null,
    var orderMode: OrderMode? = null
)
