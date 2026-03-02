package com.slatex.pos.domain.dto.print

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.slatex.pos.domain.dto.response.summary.SummaryItem

object SummaryProvider {
    val gson: Gson by lazy {
        val summaryItemAdapterFactory: RuntimeTypeAdapterFactory<SummaryItem> =
            RuntimeTypeAdapterFactory
                .of(SummaryItem::class.java, "type") // discriminator field
                .registerSubtype(SummaryItem.Header::class.java, "Header")
                .registerSubtype(SummaryItem.Item::class.java, "Item")
                .registerSubtype(SummaryItem.TableHeader::class.java, "TableHeader")
                .registerSubtype(SummaryItem.TableRow::class.java, "TableRow")
                .registerSubtype(SummaryItem.KeyValue::class.java, "KeyValue")
                .registerSubtype(SummaryItem.Divider::class.java, "Divider")

        GsonBuilder()
            .registerTypeAdapterFactory(summaryItemAdapterFactory)
            .create()
    }
}
