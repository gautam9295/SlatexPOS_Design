package com.slatex.pos.printer

import com.slatex.pos.BuildConfig
import com.slatex.pos.printer.TicketBuilder.addDashLine
import com.slatex.pos.printer.TicketBuilder.buildKeyValueWrappedLines
import com.brine.printer.model.extra.LineCalculation.totalTextLengthRemaining
import com.brine.printer.model.extra.PrinterExtraData
import com.brine.printer.model.ticket.AlignStyle
import com.brine.printer.model.ticket.FeedCutLine
import com.brine.printer.model.ticket.FeedLine
import com.brine.printer.model.ticket.FontSize
import com.brine.printer.model.ticket.StringLine
import com.brine.printer.model.ticket.StyleLine
import com.brine.printer.model.ticket.TextStyle
import com.brine.printer.model.ticket.TicketData
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.toFormattedDate
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.summary.SummaryItem

object SummeryTicketBuilder {
    val currency = MyPrefs().get(MyPrefs.CURRENCY_SYMBOL, "").toString()
    fun buildTicketData(
        printerExtraData: PrinterExtraData,
        summaryTitle: String,
        summarySelectedDate: String,
        allSummary: List<SummaryItem>
    ): TicketData {
        return TicketData.TicketDataBuilder().apply {
            try {

                setPrinterData(printerExtraData)
                withFeedLine(FeedLine(2))
                withLine(
                    StringLine(
                        MyPrefs().get(MyPrefs.BRANCH_NAME, ""),
                        StyleLine(alignStyle = AlignStyle.CENTER)
                    )
                )
                addDashLine()
                withLine(
                    StringLine(
                        summaryTitle,
                        StyleLine(
                            alignStyle = AlignStyle.CENTER,
                            textStyle = TextStyle(bold = true),
                            fontSize = FontSize.FONT_SIZE_MEDIUM
                        )
                    )
                )
                if (summaryTitle.contains("Terminal", ignoreCase = true)) {
                    val terminalName = MyPrefs().get(MyPrefs.TERMINAL_ID, 0).toString()
                    withLine(
                        StringLine(
                            "Terminal-$terminalName",
                            StyleLine(
                                alignStyle = AlignStyle.CENTER,
                                textStyle = TextStyle(bold = true),
                                fontSize = FontSize.FONT_SIZE_MEDIUM
                            )
                        )
                    )
                }

                var summarySelectedDateOnly: String? = null
                summarySelectedDate.let {
                    val formattedDate =
                        summarySelectedDate.toFormattedDate(inputFormat = "yyyy-MM-dd")
                    summarySelectedDateOnly = formattedDate.split(" ")[0] // Get only the date part
                }
                if (!summarySelectedDateOnly.isNullOrEmpty()) {
                    withLine(
                        StringLine(
                            "$summarySelectedDateOnly",
                            StyleLine(
                                alignStyle = AlignStyle.CENTER,
                                textStyle = TextStyle(bold = true),
                                fontSize = FontSize.FONT_SIZE_MEDIUM
                            )
                        )
                    )
                }

                allSummary.forEach { item ->
                    when (item) {
                        is SummaryItem.Header -> {
                            addDashLine()
                            withFeedLine(FeedLine())
                            // Display Header Title
                            withLine(
                                StringLine(
                                    item.title,
                                    StyleLine(
                                        alignStyle = AlignStyle.CENTER,
                                        textStyle = TextStyle(bold = true),
                                        fontSize = FontSize.FONT_SIZE_MEDIUM
                                    )
                                )
                            )
                            addDashLine()
                        }

                        is SummaryItem.KeyValue -> {
                            val stringList = listOf("Count", "By", "Name", "Time", "Notes", "Mode", "Type")
                            val shouldSkipCurrency = stringList.any {
                                Regex("\\b${Regex.escape(it)}\\b", RegexOption.IGNORE_CASE).containsMatchIn(item.key)
                            }
                            val itemsLines = buildKeyValueWrappedLines(
                                item.key,
                                "${if (shouldSkipCurrency) "" else currency}${item.value}",
                                totalTextLengthRemaining
                            )

                            Logger.i("print---->${itemsLines}")
                            itemsLines.forEach {
                                withLine(
                                    StringLine(
                                        it,
                                        StyleLine(alignStyle = AlignStyle.LEFT)
                                    )
                                )
                            }
                        }

                        is SummaryItem.Divider -> {
                            withLine(
                                StringLine(
                                    "-".repeat(totalTextLengthRemaining),
                                    StyleLine(alignStyle = AlignStyle.LEFT)
                                )
                            )
                        }

                        else -> {
                            // Handle other cases if needed
                        }
                    }
                }
                addDashLine()

                val terminalName = MyPrefs().get(MyPrefs.TERMINAL_ID, 0).toString()
                val version =
                    "V." + BuildConfig.VERSION_NAME.split("-").first() + "(T-" + terminalName + ")"
                val date =
                    DateUtil.getShortCurrentDate(DateUtil.DISPLAY_FULL_DATE_FORMAT)
                val footerLines = buildKeyValueWrappedLines(date, version, totalTextLengthRemaining)
                footerLines.forEach {
                    withLine(
                        StringLine(
                            it,
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_SMALL,
                                alignStyle = AlignStyle.LEFT
                            )
                        )
                    )
                }

                withFeedCutLine(FeedCutLine())
            } catch (e: Exception) {
                Logger.e(tag = "SummeryTicketBuilder", msg = e.localizedMessage.toString())
            }
        }.build()
    }
}