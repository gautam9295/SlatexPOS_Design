package com.slatex.pos.core.utils

import com.brine.printer.model.ticket.FeedCutLine
import com.brine.printer.model.ticket.FeedLine
import com.brine.printer.model.ticket.ImageLine
import com.brine.printer.model.ticket.OpenCashDrawer
import com.brine.printer.model.ticket.StringLine
import com.brine.printer.model.ticket.StringLineKeyValue
import com.brine.printer.model.ticket.TicketData
import com.brine.printer.model.ticket.TicketLine
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.slatex.pos.domain.order.models.cart.SectionRow
import kotlin.jvm.java

object GsonUtils {
    val typeAdapterFactory: RuntimeTypeAdapterFactory<TicketLine> =
        RuntimeTypeAdapterFactory(TicketLine::class.java, "type")
            .registerSubtype(StringLine::class.java, "StringLine")
            .registerSubtype(StringLineKeyValue::class.java, "StringLineKeyValue")
            .registerSubtype(FeedLine::class.java, "FeedLine")
            .registerSubtype(FeedCutLine::class.java, "FeedCutLine")
            .registerSubtype(ImageLine::class.java, "ImageLine")
            .registerSubtype(OpenCashDrawer::class.java, "OpenCashDrawer")

    // ✅ SectionRow Adapter (NEW)
    private val sectionRowAdapter: RuntimeTypeAdapterFactory<SectionRow> =
        RuntimeTypeAdapterFactory(SectionRow::class.java, "type")
            .registerSubtype(SectionRow.Header::class.java, "Header")
            .registerSubtype(SectionRow.Item::class.java, "Item")

    val gson: Gson = GsonBuilder()
        .registerTypeAdapterFactory(typeAdapterFactory)
        .registerTypeAdapterFactory(sectionRowAdapter)   // ⭐ IMPORTANT
        .create()

    fun jsonToTicket(json: String): TicketData =
        gson.fromJson(json, TicketData::class.java)

    inline fun <reified T> fromJson(json: String): T =
        gson.fromJson(json, object : TypeToken<T>() {}.type)

    fun toJson(obj: Any): String = gson.toJson(obj)


}
