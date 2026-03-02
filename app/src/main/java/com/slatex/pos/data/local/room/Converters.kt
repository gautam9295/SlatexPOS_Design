package com.slatex.pos.data.local.room

import android.graphics.Rect
import androidx.room.TypeConverter
import com.brine.printer.model.extra.PrinterExtraData
import com.brine.printer.model.ticket.TicketData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.slatex.pos.domain.dto.print.PrintCashDrawerData
import com.slatex.pos.domain.dto.print.PrintCashierData
import com.slatex.pos.domain.dto.print.PrintSummaryData
import com.slatex.pos.domain.dto.print.PrintTimeCardData
import com.slatex.pos.domain.dto.print.SummaryProvider
import com.slatex.pos.domain.dto.response.order.OrderDiscountItem
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.OrderItemsStepItem
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderTaxesItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.BranchStepItem
import com.slatex.pos.domain.dto.response.sync.BranchStepPriceItem
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.dto.response.sync.TableList
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas.RectDto

class Converters {

    private val gson = Gson()

    @TypeConverter
    fun listToJsonString(value: List<String>?): String = gson.toJson(value)

    @TypeConverter
    fun jsonStringToList(value: String) = gson.fromJson(value, Array<String>::class.java).toList()


    @TypeConverter
    fun fromCheckInCheckOut(value: CheckInCheckOut?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toCheckInCheckOut(value: String?): CheckInCheckOut? {
        val type = object : TypeToken<CheckInCheckOut>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromEmployeeBreakInOutList(value: List<BreakInBreakOut>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toEmployeeBreakInOutList(value: String?): List<BreakInBreakOut>? {
        val type = object : TypeToken<List<BreakInBreakOut>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromRect(rect: Rect): String? {
        return rect?.let { "${it.left},${it.top},${it.right},${it.bottom}" }
    }

    // Convert String back to Rect
    @TypeConverter
    fun toRect(rectString: String?): Rect? {
        return rectString?.let {
            val parts = it.split(",")
            if (parts.size == 4) {
                Rect(
                    parts[0].toInt(),
                    parts[1].toInt(),
                    parts[2].toInt(),
                    parts[3].toInt()
                )
            } else {
                null
            }
        }
    }


    @TypeConverter
    fun fromRectDto(rect: RectDto?): String? {
        return rect?.let {
            "${it.left},${it.top},${it.right},${it.bottom}"
        }
    }

    @TypeConverter
    fun toRectDto(rectString: String?): RectDto? {
        return rectString?.let {
            val parts = it.split(",")
            if (parts.size == 4) {
                RectDto(
                    left = parts[0].toInt(),
                    top = parts[1].toInt(),
                    right = parts[2].toInt(),
                    bottom = parts[3].toInt()
                )
            } else null
        }
    }

    @TypeConverter
    fun fromStepItemList(value: List<OrderItemsStepItem>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStepItemList(value: String?): List<OrderItemsStepItem>? {
        val type = object : TypeToken<List<OrderItemsStepItem>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromBranchStepItemList(value: List<BranchStepItem>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toBranchStepItemList(value: String?): List<BranchStepItem> {
        val type = object : TypeToken<List<BranchStepItem>>() {}.type
        return gson.fromJson(value, type) ?: listOf()
    }

    @TypeConverter
    fun fromBranchStepPriceItemList(value: List<BranchStepPriceItem>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toBranchStepPriceItemList(value: String): List<BranchStepPriceItem> {
        val listType = object : TypeToken<List<BranchStepPriceItem>>() {}.type
        return gson.fromJson(value, listType) ?: listOf()
    }

    @TypeConverter
    fun fromTicketData(ticketData: TicketData?): String {
        return gson.toJson(ticketData)
    }

    @TypeConverter
    fun toTicketData(data: String): TicketData? {
        return gson.fromJson(data, TicketData::class.java)
    }

    @TypeConverter
    fun fromAllOrderData(data: AllOrderData?): String {
        return gson.toJson(data)
    }

    @TypeConverter
    fun toAllOrderData(data: String): AllOrderData? {
        return gson.fromJson(data, object : TypeToken<AllOrderData>() {}.type)
    }

    @TypeConverter
    fun fromPrinterDetail(printerDetail: PrinterDetail?): String {
        return Gson().toJson(printerDetail)
    }


    @TypeConverter
    fun fromPrinterExtraDetail(fPrinterExtraData: PrinterExtraData?): String {
        return Gson().toJson(fPrinterExtraData)
    }

    @TypeConverter
    fun toPrinterDetail(data: String): PrinterDetail? {
        val type = object : TypeToken<PrinterDetail>() {}.type
        return Gson().fromJson(data, type)
    }

    @TypeConverter
    fun toPrinterExtraDetail(data: String): PrinterExtraData? {
        val type = object : TypeToken<PrinterExtraData>() {}.type
        return Gson().fromJson(data, type)
    }

    @TypeConverter
    fun fromBranchDetail(printerDetail: BranchDetail?): String {
        return Gson().toJson(printerDetail)
    }

    @TypeConverter
    fun toBranchDetail(data: String): BranchDetail? {
        val type = object : TypeToken<BranchDetail>() {}.type
        return Gson().fromJson(data, type)
    }


    @TypeConverter
    fun fromTableList(printerDetail: TableList?): String {
        return Gson().toJson(printerDetail)
    }

    @TypeConverter
    fun toTableList(data: String): TableList? {
        val type = object : TypeToken<TableList>() {}.type
        return Gson().fromJson(data, type)
    }

    @TypeConverter
    fun fromPrintTimeCardData(timeCardData: PrintTimeCardData?): String {
        return Gson().toJson(timeCardData)
    }

    @TypeConverter
    fun toPrintTimeCardData(data: String): PrintTimeCardData? {
        val type = object : TypeToken<PrintTimeCardData>() {}.type
        return Gson().fromJson(data, type)
    }
    @TypeConverter
    fun fromPrintCashierTicketData(printCashierTicketData: PrintCashierData?): String {
        return Gson().toJson(printCashierTicketData)
    }

    @TypeConverter
    fun toPrintCashierTicketData(data: String): PrintCashierData? {
        val type = object : TypeToken<PrintCashierData>() {}.type
        return Gson().fromJson(data, type)
    }

    @TypeConverter
    fun fromPrintCashDrawerData(printCashDrawerData: PrintCashDrawerData?): String {
        return Gson().toJson(printCashDrawerData)
    }

    @TypeConverter
    fun toPrintCashDrawerData(data: String): PrintCashDrawerData? {
        val type = object : TypeToken<PrintCashDrawerData>() {}.type
        return Gson().fromJson(data, type)
    }

    private val gsonSummary = SummaryProvider.gson
    // PrintSummaryData
    @TypeConverter
    fun fromPrintSummaryData(summaryData: PrintSummaryData?): String {
        return gsonSummary.toJson(summaryData)
    }

    @TypeConverter
    fun toPrintSummaryData(data: String): PrintSummaryData? {
        val type = object : TypeToken<PrintSummaryData>() {}.type
        return gsonSummary.fromJson(data, type)
    }

    @TypeConverter
    fun fromOrderItemsItemList(value: List<OrderItemsItem>): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toOrderItemsItemList(value: String?): List<OrderItemsItem> {
        val type = object : TypeToken<List<OrderItemsItem>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }


    @TypeConverter
    fun fromOrderTaxesItemList(value: List<OrderTaxesItem>): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toOrderTaxesItemList(value: String?): List<OrderTaxesItem> {
        val type = object : TypeToken<List<OrderTaxesItem>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromOrderDiscountItemList(value: List<OrderDiscountItem>): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toOrderDiscountItemList(value: String?): List<OrderDiscountItem> {
        val type = object : TypeToken<List<OrderDiscountItem>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromOrderPaymentDetailsItemList(value: List<OrderPaymentDetailsItem>): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toOrderPaymentDetailsItemList(value: String?): List<OrderPaymentDetailsItem> {
        val type = object : TypeToken<List<OrderPaymentDetailsItem>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromSplitOptionPaymentsList(value: List<SplitOptionPayments>): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toSplitOptionPaymentsList(value: String?): List<SplitOptionPayments> {
        val type = object : TypeToken<List<SplitOptionPayments>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }
}