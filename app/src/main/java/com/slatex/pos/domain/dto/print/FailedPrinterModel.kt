package com.slatex.pos.domain.dto.print

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.google.gson.annotations.SerializedName
import com.slatex.pos.data.local.room.Converters
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.dto.response.sync.TableList
import com.slatex.pos.domain.order.models.AllOrderData
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
@Entity(tableName = "failed_printer")
data class FailedPrinterModel(
    @field:SerializedName("failed_printer_id")
    @PrimaryKey(autoGenerate = true) var failedPrinterID: Int = 0,

    @field:SerializedName("failed_printer_type")
    var failedPrinterType: String = "",

    @field:SerializedName("failed_printer_date_time")
    var failedPrinterDateTime: String = "",

    @field:SerializedName("ticket_data")
    var ticketData: String? = null,

    @field:SerializedName("allOrder_data")
    @TypeConverters(Converters::class)
    var allOrderData: @RawValue AllOrderData? = null,


    @field:SerializedName("printer_details")
    @TypeConverters(Converters::class)
    var printerDetail: PrinterDetail? = null,

    @field:SerializedName("branch_detail")
    @TypeConverters(Converters::class)
    var branchDetail: @RawValue BranchDetail? = null,

    @field:SerializedName("order_type")
    var orderType: String = "",

    @field:SerializedName("allOrder_data")
    @TypeConverters(Converters::class)
    var tableList: @RawValue TableList? = null,

    @field:SerializedName("isCombineSeat")
    var isCombineSeat: Boolean = false,

    @field:SerializedName("seatNo")
    var seatNo: String? = null,

    @field:SerializedName("isAdded")
    var isAdded: Int? = null,

    @field:SerializedName("isConsolidateKot")
    var isConsolidateKot: String? = null,

    @field:SerializedName("printTimeCardData")
    @TypeConverters(Converters::class)
    var timeCardData: @RawValue PrintTimeCardData? = null,

    @field:SerializedName("printSummaryData")
    @TypeConverters(Converters::class)
    var summaryData: @RawValue PrintSummaryData? = null,

    @field:SerializedName("oldOrderType")
    var fOldOrderType: String? = null,

    @field:SerializedName("isConsolidateKot")
    var fNewOrderType: String? = null,

    @field:SerializedName("printCashierTicketData")
    @TypeConverters(Converters::class)
    var printCashierTicketData: @RawValue PrintCashierData? = null,

    @field:SerializedName("printCashDrawerData")
    @TypeConverters(Converters::class)
    var printCashDrawerData: @RawValue PrintCashDrawerData? = null,

    ) : Parcelable