package com.slatex.pos.domain.dto.response.local_sync


import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class UploadEventResponse(
    @SerializedName("invoice_no") var invoiceNo: String? = null,
    @SerializedName("order_offline_sync_history_id") var orderOfflineSyncHistoryId: Long? = null
) : Parcelable