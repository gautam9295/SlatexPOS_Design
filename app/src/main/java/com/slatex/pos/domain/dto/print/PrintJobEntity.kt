package com.slatex.pos.domain.dto.print

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "print_jobs")
data class PrintJobEntity(

    @PrimaryKey(autoGenerate = true) @SerializedName("id") @ColumnInfo(name = "Id") var id: Long = 0L,

    @ColumnInfo(name = "createdAt") @SerializedName("createdAt") val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "ticketDataJson") @SerializedName("ticket_data_json") var ticketDataJson: String,

    @ColumnInfo(name = "printerDetails") @SerializedName("printer_details") var printerDetail: PrinterDetail,

    @ColumnInfo(name = "status") @SerializedName("status") val status: PrintJobStatus = PrintJobStatus.PENDING,

    @ColumnInfo(name = "type") @SerializedName("type") val type: PrintJobType = PrintJobType.KOT,

    @ColumnInfo(name = "allOrderData") @SerializedName("all_order_data") val allOrderData: String? = null,

    ) : Parcelable
