package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class TerminalDetails(

    @SerializedName("is_inactivity_timer_applicable")
    val isInactivityTimerApplicable: String? = null,

    @SerializedName("is_website_order_display")
    val isWebsiteOrderDisplay: String? = null,

    @SerializedName("branch_legal_name")
    val branchLegalName: String? = null,

    @SerializedName("branch_terminal_id")
    val branchTerminalId: Int? = null,

    @SerializedName("branch_name")
    val branchName: String? = null,

    @SerializedName("is_auto_print_applicable")
    val isAutoPrintApplicable: String? = null,

    @SerializedName("auth_access_token")
    val authAccessToken: String? = null,

    @SerializedName("terminal_id")
    @PrimaryKey(autoGenerate = true) val terminalId: Int? = null,

    @SerializedName("restaurant_name")
    val restaurantName: String? = null,

    @SerializedName("branch_cashdrawer_id")
    val branchCashDrawerId: Int? = null,

    @SerializedName("cashdrawer_name")
    val cashDrawerName: String? = null,

    @SerializedName("branch_printer_id")
    val branchPrinterId: List<BranchPrinterId> = emptyList(),

    @SerializedName("default_order_type")
    val defaultOrderType: String? = null,

    @SerializedName("last_ticket_no")
    val lastTicketNo: String? = null,

    @SerializedName("last_ticket_timestamp")
    val lastTicketTimestamp: Long? = null,

    @SerializedName("last_event_timestamp")
    val lastEventTimestamp: Long? = null,

    @SerializedName("order_offline_sync_history_id")
    val lastActionIdFromServer: Long? = null,

    @SerializedName("allow_to_access_order_type")
    val allowToAccessOrderType: String? = null,

    @SerializedName("last_kot_number_id")
    val lastKOTid: String? = null,

    @SerializedName("is_local_server")
    val isLocalServer: String? = null,

    ) : Parcelable