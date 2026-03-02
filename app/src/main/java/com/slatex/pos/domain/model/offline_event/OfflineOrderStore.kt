package com.slatex.pos.domain.model.offline_event

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize


@Parcelize
@Entity(tableName = "offline_order_store")
data class OfflineOrderStore(

    @SerializedName("local_generate_order_offline_sync_history_id")
    @PrimaryKey(autoGenerate = false)
    val localGenerateOrderOfflineSyncHistoryId: String,

    @SerializedName("branch_terminal_id")
    val branchTerminalId: Int? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("terminal_id")
    val terminalId: Int? = null,

    @SerializedName("order_offline_json")
    val orderOfflineJson: String? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("employee_id")
    val employeeId: Int? = null,

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("local_sync_date_time")
    val localSyncDateTime: String? = null,

    @SerializedName("local_sync_timestamp")
    val localSyncTimestamp: String? = null,

    @SerializedName("m_offline_sync_type_id")
    val mOfflineSyncTypeId: Int = 0, //1=Order, 2=TimeCard, 3=CashDrawer, 4=TransactionHistory

    @SerializedName("app_version")
    val appVersion: String? = null,

    @SerializedName("last_ticket_no")
    val lastTicketNo: String? = null,

    @SerializedName("last_kot_number_id")
    val lastKotNumberId: String? = null,

    @SerializedName("is_sync")
    val isSync: Boolean = false,
) : Parcelable