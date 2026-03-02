package com.slatex.pos.domain.dto.response.local_sync


import com.google.gson.Gson
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_CASHDROP
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_CASHIN
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_CASHOUT
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_CLOSED
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_OPEN
import com.slatex.pos.core.utils.Constants.ACTION_ITEM_COMLIMENTARY
import com.slatex.pos.core.utils.Constants.ACTION_ITEM_DISCOUNT
import com.slatex.pos.core.utils.Constants.ACTION_ITEM_SEAT
import com.slatex.pos.core.utils.Constants.ACTION_ITEM_VOID
import com.slatex.pos.core.utils.Constants.ACTION_NOTES
import com.slatex.pos.core.utils.Constants.ACTION_ORDER_COMLIMENTARY
import com.slatex.pos.core.utils.Constants.ACTION_ORDER_MODE
import com.slatex.pos.core.utils.Constants.ACTION_ORDER_PAYMENT_STATUS
import com.slatex.pos.core.utils.Constants.ACTION_ORDER_VOID
import com.slatex.pos.core.utils.Constants.ACTION_PAYMENT
import com.slatex.pos.core.utils.Constants.ACTION_PAYMENT_DELETE
import com.slatex.pos.core.utils.Constants.ACTION_PAYMENT_REFUND
import com.slatex.pos.core.utils.Constants.ACTION_TIMECARD_BRECKIN
import com.slatex.pos.core.utils.Constants.ACTION_TIMECARD_BRECKOUT
import com.slatex.pos.core.utils.Constants.ACTION_TIMECARD_CHECKIN
import com.slatex.pos.core.utils.Constants.ACTION_TIMECARD_CHECKOUT
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetails
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.order.OrderDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.OrderMode
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import org.json.JSONArray
import org.json.JSONObject
import kotlin.collections.isNotEmpty

class OrderActionJson(private val actionType : Int, private val sessionId : String, private val itemCartModel : ItemCartModel?,
                      private val orderDetailsItem : OrderDetailsItem?, private val orderPaymentDetailsItem : OrderPaymentDetailsItem?,
                      private val paymentStatus : Int?, private val seatList: ArrayList<SplitOptionPayments>,
                      private val paymentTransactionSession :String?, private val refundAmount : Double?,
                      private val refundTips : Double?, private val isDelete : Boolean?,
                      private val cashDrawerDetails : CashDrawerDetails?, private val cashDrawerHistory : CashDrawerHistory?,
                      private val checkInCheckOut : CheckInCheckOut?, private val breakInBreakOut : BreakInBreakOut?,
                      private val orderMode: OrderMode?

){
    fun toJson(): String {
        val json = JSONObject()
        val gson = Gson()

        when (actionType) {
            ACTION_NOTES -> {
                json.put("session_id", sessionId)
                json.put("item_id", itemCartModel!!.itemID)
                json.put("local_generate_order_item_id", itemCartModel.localGeneratedItemId)
                json.put("special_notes", itemCartModel.itemNotes)
            }
            ACTION_ITEM_VOID -> {
                json.put("session_id", sessionId)
                json.put("item_id", itemCartModel!!.itemID)
                json.put("local_generate_order_item_id", itemCartModel.localGeneratedItemId)
                json.put("is_void_item", itemCartModel.isVoidItem)
                json.put("delete_comment", itemCartModel.isVoidReasons)
            }
            ACTION_ORDER_VOID -> {
                json.put("session_id", sessionId)
                json.put("order_notes", orderDetailsItem!!.orderNotes)
                json.put("payment_status", orderDetailsItem.paymentStatus)
            }
            ACTION_ITEM_COMLIMENTARY -> {
                val perItemPrice = if (itemCartModel!!.isExtraIngradientAvailable == "1")
                    itemCartModel.totalWithExtraPrice
                else
                    itemCartModel.itemPrice

                json.put("session_id", sessionId)
                json.put("local_generate_order_item_id", itemCartModel.localGeneratedItemId)
                json.put("is_complementary", itemCartModel.isComplementary)
                json.put("total_item_price", itemCartModel.totalPrice)
                json.put("price", itemCartModel.itemPrice)
                json.put("per_item_total_price", perItemPrice)
            }

            ACTION_ORDER_COMLIMENTARY -> {
                json.put("session_id", sessionId)
                json.put("payment_status", orderDetailsItem!!.paymentStatus)
            }

            ACTION_ITEM_SEAT -> {
                json.put("session_id", sessionId)
                json.put("item_id", itemCartModel!!.itemID)
                json.put("local_generate_order_item_id", itemCartModel.localGeneratedItemId)
                json.put("guest", itemCartModel.seatNo)

            }

            ACTION_ITEM_DISCOUNT -> {
                val perItemPrice = if (itemCartModel!!.isExtraIngradientAvailable == "1")
                    itemCartModel.totalWithExtraPrice
                else
                    itemCartModel.itemPrice

                json.put("session_id", sessionId)
                json.put("item_id", itemCartModel.itemID)
                json.put("local_generate_order_item_id", itemCartModel.localGeneratedItemId)
                json.put("discount_amount_or_percent", itemCartModel.itemDisType)
                json.put("discount_value", itemCartModel.itemDiscount)
                json.put("final_discount_amount", itemCartModel.itemTotalDiscount)
                json.put("total_item_price", itemCartModel.totalPrice)
                json.put("price", itemCartModel.itemPrice)
                json.put("per_item_total_price", perItemPrice)
            }

            ACTION_PAYMENT -> {
                json.put("session_id", sessionId)
                json.put("payment_status", paymentStatus)
                if (orderPaymentDetailsItem != null){
                    val paymentDetailsJson = JSONObject().apply {
                        put("order_payment_room_id", orderPaymentDetailsItem.orderPaymentRoomId)
                        put("order_payment_id", orderPaymentDetailsItem.orderPaymentId)
                        put("payment_mode", orderPaymentDetailsItem.paymentMode)
                        put("amount", orderPaymentDetailsItem.amount)
                        put("refunded_date_time", orderPaymentDetailsItem.refundedDateTime)
                        put("order_date_time", orderPaymentDetailsItem.orderDateTime)
                        put("restaurant_id", orderPaymentDetailsItem.restaurantId)
                        put("master_payment_id", orderPaymentDetailsItem.masterPaymentId)
                        put("refunded_tips", orderPaymentDetailsItem.refundedTips)
                        put("session_id", orderPaymentDetailsItem.sessionId)
                        put("custom_payment_mode", orderPaymentDetailsItem.customPaymentMode)
                        put("refunded_id", orderPaymentDetailsItem.refundedId)
                        put("total_bill", orderPaymentDetailsItem.totalBill)
                        put("refunded_amount", orderPaymentDetailsItem.refundedAmount)
                        put("receivable_amount", orderPaymentDetailsItem.receivableAmount)
                        put("changes_dues_amount", orderPaymentDetailsItem.changesDuesAmount)
                        put("branch_payment_id", orderPaymentDetailsItem.branchPaymentId)
                        put("transaction_card_no", orderPaymentDetailsItem.transactionCardNo)
                        put("branch_id", orderPaymentDetailsItem.branchId)
                        put("authorization_code", orderPaymentDetailsItem.authorizationCode)
                        put("item_type", orderPaymentDetailsItem.itemType)
                        put("employee_id", orderPaymentDetailsItem.employeeId)
                        put("guest", orderPaymentDetailsItem.guest)
                        put("order_id", orderPaymentDetailsItem.orderId)
                        put("tips_amount", orderPaymentDetailsItem.tipsAmount)
                        put("terminal_id", orderPaymentDetailsItem.terminalId)
                        put("m_split_option_id", orderPaymentDetailsItem.mSplitOptionId)
                        put("local_generate_order_payment_id", orderPaymentDetailsItem.localGenerateOrderPaymentId)
                        put("transaction_session", orderPaymentDetailsItem.transactionSession)
                        put("transaction_type", orderPaymentDetailsItem.transactionType)
                        put("refund_reason", orderPaymentDetailsItem.refundReason)
                        put("deleted_amount", orderPaymentDetailsItem.deletedAmount)
                        put("deleted_tips", orderPaymentDetailsItem.deletedTips)
                        put("split_option_session_id", orderPaymentDetailsItem.splitOptionSessionId)
                        put("cashdrawer_session_id", orderPaymentDetailsItem.cashDrawerSessionId)
                    }
                    val paymentArray = JSONArray().apply {
                        put(paymentDetailsJson)
                    }

                    json.put("order_payment_details", paymentArray)

                    if (seatList.isNotEmpty()){
                        val splitOptionArray = JSONArray()
                        for (seat in seatList) {
                            val seatJson = JSONObject().apply {
                                put("available_amount", seat.availableAmount)
                                put("m_split_option_id", seat.mSplitOptionId)
                                put("received_amount", seat.receivedAmount)
                                put("seat_item_id", seat.seatItemId)
                                put("session_id", seat.sessionId)
                                put("split_option_payment_room_id", seat.splitOptionPaymentRoomId)
                                put("split_option_session_id", seat.splitOptionSessionId)
                                put("total_amount", seat.totalAmount)
                            }
                            splitOptionArray.put(seatJson)
                        }
                        json.put("split_option_payments", splitOptionArray)
                    }
                }



            }

            ACTION_ORDER_PAYMENT_STATUS -> {
                json.put("session_id", sessionId)
                json.put("payment_status", paymentStatus)

            }

            ACTION_PAYMENT_REFUND -> {
                json.put("session_id", sessionId)
                json.put("payment_status", paymentStatus)
                json.put("transaction_session", paymentTransactionSession)
                json.put("deleted_amount", refundAmount)
                json.put("deleted_tips", refundTips)
                json.put("isDelete", isDelete)
                val paymentDetailsJson = JSONObject().apply {
                    put("order_payment_room_id", orderPaymentDetailsItem!!.orderPaymentRoomId)
                    put("order_payment_id", orderPaymentDetailsItem.orderPaymentId)
                    put("payment_mode", orderPaymentDetailsItem.paymentMode)
                    put("amount", orderPaymentDetailsItem.amount)
                    put("refunded_date_time", orderPaymentDetailsItem.refundedDateTime)
                    put("order_date_time", orderPaymentDetailsItem.orderDateTime)
                    put("restaurant_id", orderPaymentDetailsItem.restaurantId)
                    put("master_payment_id", orderPaymentDetailsItem.masterPaymentId)
                    put("refunded_tips", orderPaymentDetailsItem.refundedTips)
                    put("session_id", orderPaymentDetailsItem.sessionId)
                    put("custom_payment_mode", orderPaymentDetailsItem.customPaymentMode)
                    put("refunded_id", orderPaymentDetailsItem.refundedId)
                    put("total_bill", orderPaymentDetailsItem.totalBill)
                    put("refunded_amount", orderPaymentDetailsItem.refundedAmount)
                    put("receivable_amount", orderPaymentDetailsItem.receivableAmount)
                    put("changes_dues_amount", orderPaymentDetailsItem.changesDuesAmount)
                    put("branch_payment_id", orderPaymentDetailsItem.branchPaymentId)
                    put("transaction_card_no", orderPaymentDetailsItem.transactionCardNo)
                    put("branch_id", orderPaymentDetailsItem.branchId)
                    put("authorization_code", orderPaymentDetailsItem.authorizationCode)
                    put("item_type", orderPaymentDetailsItem.itemType)
                    put("employee_id", orderPaymentDetailsItem.employeeId)
                    put("guest", orderPaymentDetailsItem.guest)
                    put("order_id", orderPaymentDetailsItem.orderId)
                    put("tips_amount", orderPaymentDetailsItem.tipsAmount)
                    put("terminal_id", orderPaymentDetailsItem.terminalId)
                    put("m_split_option_id", orderPaymentDetailsItem.mSplitOptionId)
                    put("local_generate_order_payment_id", orderPaymentDetailsItem.localGenerateOrderPaymentId)
                    put("transaction_session", orderPaymentDetailsItem.transactionSession)
                    put("transaction_type", orderPaymentDetailsItem.transactionType)
                    put("refund_reason", orderPaymentDetailsItem.refundReason)
                    put("deleted_amount", orderPaymentDetailsItem.deletedAmount)
                    put("deleted_tips", orderPaymentDetailsItem.deletedTips)
                    put("split_option_session_id", orderPaymentDetailsItem.splitOptionSessionId)
                    put("cashdrawer_session_id", orderPaymentDetailsItem.cashDrawerSessionId)
                }
                val paymentArray = JSONArray().apply {
                    put(paymentDetailsJson)
                }

                json.put("order_payment_details", paymentArray)

            }

            ACTION_PAYMENT_DELETE -> {
                json.put("session_id", sessionId)
                json.put("payment_status", paymentStatus)
                json.put("transaction_session", paymentTransactionSession)
                json.put("deleted_amount", refundAmount)
                json.put("deleted_tips", refundTips)
                json.put("isDelete", isDelete)
                val paymentDetailsJson = JSONObject().apply {
                    put("order_payment_room_id", orderPaymentDetailsItem!!.orderPaymentRoomId)
                    put("order_payment_id", orderPaymentDetailsItem.orderPaymentId)
                    put("payment_mode", orderPaymentDetailsItem.paymentMode)
                    put("amount", orderPaymentDetailsItem.amount)
                    put("refunded_date_time", orderPaymentDetailsItem.refundedDateTime)
                    put("order_date_time", orderPaymentDetailsItem.orderDateTime)
                    put("restaurant_id", orderPaymentDetailsItem.restaurantId)
                    put("master_payment_id", orderPaymentDetailsItem.masterPaymentId)
                    put("refunded_tips", orderPaymentDetailsItem.refundedTips)
                    put("session_id", orderPaymentDetailsItem.sessionId)
                    put("custom_payment_mode", orderPaymentDetailsItem.customPaymentMode)
                    put("refunded_id", orderPaymentDetailsItem.refundedId)
                    put("total_bill", orderPaymentDetailsItem.totalBill)
                    put("refunded_amount", orderPaymentDetailsItem.refundedAmount)
                    put("receivable_amount", orderPaymentDetailsItem.receivableAmount)
                    put("changes_dues_amount", orderPaymentDetailsItem.changesDuesAmount)
                    put("branch_payment_id", orderPaymentDetailsItem.branchPaymentId)
                    put("transaction_card_no", orderPaymentDetailsItem.transactionCardNo)
                    put("branch_id", orderPaymentDetailsItem.branchId)
                    put("authorization_code", orderPaymentDetailsItem.authorizationCode)
                    put("item_type", orderPaymentDetailsItem.itemType)
                    put("employee_id", orderPaymentDetailsItem.employeeId)
                    put("guest", orderPaymentDetailsItem.guest)
                    put("order_id", orderPaymentDetailsItem.orderId)
                    put("tips_amount", orderPaymentDetailsItem.tipsAmount)
                    put("terminal_id", orderPaymentDetailsItem.terminalId)
                    put("m_split_option_id", orderPaymentDetailsItem.mSplitOptionId)
                    put("local_generate_order_payment_id", orderPaymentDetailsItem.localGenerateOrderPaymentId)
                    put("transaction_session", orderPaymentDetailsItem.transactionSession)
                    put("transaction_type", orderPaymentDetailsItem.transactionType)
                    put("refund_reason", orderPaymentDetailsItem.refundReason)
                    put("deleted_amount", orderPaymentDetailsItem.deletedAmount)
                    put("deleted_tips", orderPaymentDetailsItem.deletedTips)
                    put("split_option_session_id", orderPaymentDetailsItem.splitOptionSessionId)
                    put("cashdrawer_session_id", orderPaymentDetailsItem.cashDrawerSessionId)
                }
                val paymentArray = JSONArray().apply {
                    put(paymentDetailsJson)
                }

                json.put("order_payment_details", paymentArray)

            }
            ACTION_CASHDRAWER_OPEN, ACTION_CASHDRAWER_CLOSED -> {
                cashDrawerDetails?.let {
                    json.put("cashdrawer_details", gson.toJson(it))
                }
            }
            ACTION_CASHDRAWER_CASHDROP, ACTION_CASHDRAWER_CASHOUT,ACTION_CASHDRAWER_CASHIN  -> {
                cashDrawerHistory?.let {
                    json.put("cashdrawer_history", gson.toJson(it))
                }
            }
            ACTION_TIMECARD_CHECKIN, ACTION_TIMECARD_CHECKOUT -> {
                checkInCheckOut?.let {
                    val jsonElement = gson.toJsonTree(it) // it = your data class
                    json.put("check_in_check_out", JSONObject(jsonElement.toString()))
                }
            }

            ACTION_TIMECARD_BRECKIN, ACTION_TIMECARD_BRECKOUT -> {
                breakInBreakOut?.let {
                    val jsonElement = gson.toJsonTree(it) // it = your data class
                    json.put("employee_break_in_out", JSONObject(jsonElement.toString()))
                }

            }

            ACTION_ORDER_MODE -> {
                orderMode?.let {
                    val jsonElement = gson.toJsonTree(it) // it = your data class
                    json.put("order_mode", JSONObject(jsonElement.toString()))
                }

            }

            else -> {
//                json.put("action", "UNKNOWN")
//                json.put("description", "Unknown action type")
            }
        }

        return json.toString()
    }
}