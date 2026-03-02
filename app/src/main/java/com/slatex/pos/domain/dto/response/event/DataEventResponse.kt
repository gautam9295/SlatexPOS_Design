package com.slatex.pos.domain.dto.response.event

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class DataEventResponse(

	@field:SerializedName("local_sync_timestamp")
	val localSyncTimestamp: String? = null,

	@field:SerializedName("order_offline_sync_history_id")
	val orderOfflineSyncHistoryId: Long? = null,

	@field:SerializedName("m_offline_sync_type_id")
	val mOfflineSyncTypeId: Int? = null,

	@field:SerializedName("app_version")
	val appVersion: Int? = null,

	@field:SerializedName("terminal_auth_token")
	val terminalAuthToken: String? = null,

	@field:SerializedName("restaurant_id")
	val restaurantId: Int? = null,

	@field:SerializedName("session_id")
	val sessionId: String? = null,

	@field:SerializedName("local_sync_date_time")
	val localSyncDateTime: String? = null,

	@field:SerializedName("m_order_mode_id")
	val mOrderModeId: Int? = null,

	@field:SerializedName("offline_sync_ids")
	val offlineSyncIds: String? = null,

	@field:SerializedName("local_generate_order_offline_sync_history_id")
	val localGenerateOrderOfflineSyncHistoryId: String? = null,

//	@field:SerializedName("order_offline_sync_history_id")
//	val serverLastSyncId: Long? = null,

	@field:SerializedName("date_time")
	val dateTime: String? = null,

	@field:SerializedName("branch_id")
	val branchId: Int? = null,

	@field:SerializedName("employee_id")
	val employeeId: Int? = null,

	@field:SerializedName("sync_status")
	val syncStatus: String? = null,

	@field:SerializedName("order_offline_json")
	val orderOfflineJson: String? = null,

	@field:SerializedName("terminal_id")
	val terminalId: Int? = null
): Parcelable