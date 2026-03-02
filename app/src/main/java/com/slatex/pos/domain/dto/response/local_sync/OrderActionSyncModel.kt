package com.slatex.pos.domain.dto.response.local_sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "order_action_sync_history")
data class OrderActionSyncModel(

    @SerializedName("id")
    val id: Long = 0L,

    @SerializedName("session_id")
    val sessionId: String = "",

    @PrimaryKey()
    @SerializedName("timestamp")
    val timestamp: Long,

    @SerializedName("is_sync")
    var isSync: String = "",

    @SerializedName("is_asked")
    var isAsked: Int = 0,

    @SerializedName("branch_id")
    val branchId: Int = 0,

    @SerializedName("terminal_id")
    val terminalId: Int = 0,

    @SerializedName("employee_id")
    val employeeId: Int = 0,

    @SerializedName("m_offline_sync_type_id")
    val mOfflineSyncTypeId: Int = 0,
    /*1 = Order Process
      2 = Timecard Sync
      3 = Cash Drawer
      */

    @SerializedName("m_sync_type")
    val mSyncType: Int,
//    EventTypeEnum

    /*1 = add_item
      2 = update_item
      3 = void_item
      4 = delete_item
      5 = apply_discount
      6 = add_note
      7 = complimentary
      8 = void_order
      9 = split_payment
      10 = add_tip
      11 = refund_payment
      12 = delete_payment
      13 = toggle_tax
      14 = add_charge
      */

    @SerializedName("order_action_json")
    val orderActionJson: String = "",

    @SerializedName("order_value")
    val orderValue: String = "",
) : Parcelable