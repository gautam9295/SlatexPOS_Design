package com.slatex.pos.printer

import com.brine.printer.model.extra.LineCalculation.totalTextLengthRemaining
import com.brine.printer.model.extra.PrinterExtraData
import com.brine.printer.model.ticket.AlignStyle
import com.brine.printer.model.ticket.FeedCutLine
import com.brine.printer.model.ticket.FeedLine
import com.brine.printer.model.ticket.FontSize
import com.brine.printer.model.ticket.StringLine
import com.brine.printer.model.ticket.StyleLine
import com.brine.printer.model.ticket.TicketData
import com.slatex.pos.BuildConfig
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.InvoiceSetting
import com.slatex.pos.printer.TicketBuilder.addDashLine
import com.slatex.pos.printer.TicketBuilder.buildKeyValueWrappedLines
import com.slatex.pos.printer.TicketBuilder.printColumnLine
import com.slatex.pos.printer.model.ColumnType
import com.slatex.pos.printer.model.ItemLine


object ChangeDueTicketBuilder {

    fun buildTicketData(
        printerExtraData: PrinterExtraData,
        branchDetail: BranchDetail,
        changeDue: String? = null,
        balanceDue: String? = null,
        tenderedAmt: String? = null
    ): TicketData {
        return TicketData.TicketDataBuilder().apply {
            try {
                val myPrefs = MyPrefs()
                setPrinterData(printerExtraData)
                withFeedLine(FeedLine(2))
                withLine(
                    StringLine(
                        myPrefs[MyPrefs.RESTAURANT_NAME, ""],
                        StyleLine(alignStyle = AlignStyle.CENTER)
                    )
                )
                withLine(
                    StringLine(
                        myPrefs[MyPrefs.BRANCH_NAME, ""],
                        StyleLine(alignStyle = AlignStyle.CENTER)
                    )
                )
                val invoiceSetting = myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)

                val addressMap = mapOf(
                    "1" to branchDetail.street1!!.trim(),
                    "2" to branchDetail.street2!!.trim(),
                    "3" to branchDetail.landmark!!.trim(),
                    "4" to branchDetail.city!!.trim(),
                    "5" to branchDetail.state!!.trim(),
                    "6" to branchDetail.country!!.trim(),
                    "7" to branchDetail.zipcode!!.trim()
                )
                // Convert sequence string (comma-separated values) into an ordered address string
                val addressSequence = invoiceSetting!!.addressDetail
                    ?.split(",")
                    ?.mapNotNull {
                        it.trim().takeIf { key -> addressMap[key]?.isNotEmpty() == true }
                            ?.let { key -> addressMap[key] }
                    }
                    ?.joinToString(", ")
                Logger.e(tag = "formattedAddress1>", msg = addressSequence.toString())
                // Ensure the address does not contain unnecessary spaces or newlines
                if (!addressSequence.isNullOrEmpty()) {
                    withLine(
                        StringLine(
                            addressSequence,
                            StyleLine()
                        )
                    )
                }
                withLine(
                    StringLine(
                        "Phone: ${branchDetail.branchContactNumbers}",
                        StyleLine()
                    )
                )
                withLine(
                    StringLine(
                        "Email: ${branchDetail.branchEmailAddress}",
                        StyleLine()
                    )
                )
                withLine(
                    StringLine(
                        "Website: ${branchDetail.branchWebsite}",
                        StyleLine()
                    )
                )
                addDashLine()

                withLine(
                    StringLine(
                        "Cash Payment",
                        StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM
                        )
                    )
                )
                withFeedLine(FeedLine())

                withLine(
                    StringLine(
                        "Change Due $changeDue",
                        StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM
                        )
                    )
                )
                withFeedLine(FeedLine())
                val totalsColumns = listOf(ColumnType.NAME, ColumnType.QTY, ColumnType.AMOUNT)
                val fixedWidths = mapOf(ColumnType.AMOUNT to 19, ColumnType.QTY to 1)

                printColumnLine(
                    itemLine = ItemLine(name = "Balance Due", qty = ":", amount = "$balanceDue"),
                    columns = totalsColumns,
                    fixedWidths = fixedWidths,
                    totalWidth = totalTextLengthRemaining,
                    withLine = ::withLine,
                    qtyGravity = 1,
                    priceAmountGravity = true,
                )

                printColumnLine(
                    itemLine = ItemLine(
                        name = "Tendered Amount",
                        qty = ":",
                        amount = "$tenderedAmt"
                    ),
                    columns = totalsColumns,
                    fixedWidths = fixedWidths,
                    totalWidth = totalTextLengthRemaining,
                    withLine = ::withLine,
                    qtyGravity = 1,
                    priceAmountGravity = true,
                )
                withFeedLine(FeedLine())
                addDashLine()
                val terminalName = myPrefs[MyPrefs.TERMINAL_ID, 0].toString()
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
                Logger.e(tag = "ChangeDueTicketBuilder", msg = e.localizedMessage.toString())
            }
        }.build()
    }
}