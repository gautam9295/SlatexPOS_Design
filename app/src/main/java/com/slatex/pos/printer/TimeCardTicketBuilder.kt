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
import com.slatex.pos.core.utils.DateUtil.toFormattedDate2
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.printer.TicketBuilder.addDashLine
import com.slatex.pos.printer.TicketBuilder.buildKeyValueWrappedLines
import com.slatex.pos.printer.TicketBuilder.printColumnLine
import com.slatex.pos.printer.model.ColumnType
import com.slatex.pos.printer.model.ItemLine
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

object TimeCardTicketBuilder {

    fun buildTicketData(
        printerExtraData: PrinterExtraData,
        branchDetail: BranchDetail,
        empName: String?,
        checkInTime: String?,
        checkOutTime: String?,
        checkInOutList: ArrayList<BreakInBreakOut>?
    ): TicketData {
        return TicketData.TicketDataBuilder().apply {
            try {
                setPrinterData(printerExtraData)
                withFeedLine(FeedLine(2))

                CashDrawerSummeryTicketBuilder.commonToAdd(branchDetail, this)

                withLine(
                    StringLine(
                        "$empName", StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                addDashLine()
                val checkOutTime2 = if (checkOutTime != "0") checkOutTime else "Pending"
                val totalHours =
                    if (checkOutTime != "0") calculateTotalHours(checkInTime, checkOutTime) else "-"

                val totalsColumns = listOf(ColumnType.NAME, ColumnType.QTY, ColumnType.AMOUNT)
                val fixedWidths = mapOf(ColumnType.AMOUNT to 19, ColumnType.QTY to 1)

                val listToPrint = mutableListOf(
                    ItemLine(name = "Clock In", qty = ":", amount = "$checkInTime"),
                    ItemLine(name = "Clock Out", qty = ":", amount = "$checkOutTime2"),
                )
                if (checkOutTime != "0") {
                    ItemLine(name = "Total Hours", qty = ":", amount = "$totalHours")
                }
                listToPrint.forEach {
                    printColumnLine(
                        itemLine = it,
                        columns = totalsColumns,
                        fixedWidths = fixedWidths,
                        totalWidth = totalTextLengthRemaining,
                        withLine = ::withLine,
                        qtyGravity = 1,
                        priceAmountGravity = true,
                    )
                }
                addDashLine(dash = "-")

                checkInOutList?.forEachIndexed { breakIndex, breakInOut ->
                    val rawBreakStart = breakInOut.breakStartTime ?: "0"
                    val rawBreakEnd = breakInOut.breakEndTime ?: "0"

                    val formattedBreakStart =
                        if (rawBreakStart.isNotBlank() && rawBreakStart != "0") rawBreakStart.toFormattedDate2() else "0"
                    val formattedBreakEnd =
                        if (rawBreakEnd.isNotBlank() && rawBreakEnd != "0") rawBreakEnd.toFormattedDate2() else "Pending"

                    val breakDuration =
                        if (rawBreakEnd.isNotBlank() && rawBreakEnd != "0") calculateTotalHours(
                            rawBreakStart,
                            rawBreakEnd
                        ) else "-"

                    if (formattedBreakStart != "0") {

                        printColumnLine(
                            itemLine = ItemLine(
                                name = "Break In",
                                qty = ":",
                                amount = "$formattedBreakStart"
                            ),
                            columns = totalsColumns,
                            fixedWidths = fixedWidths,
                            totalWidth = totalTextLengthRemaining,
                            withLine = ::withLine,
                            qtyGravity = 1,
                            priceAmountGravity = true,
                        )

                        printColumnLine(
                            itemLine = ItemLine(
                                name = "Break Out",
                                qty = ":",
                                amount = "$formattedBreakEnd"
                            ),
                            columns = totalsColumns,
                            fixedWidths = fixedWidths,
                            totalWidth = totalTextLengthRemaining,
                            withLine = ::withLine,
                            qtyGravity = 1,
                            priceAmountGravity = true,
                        )

                        // Print Total Hours only if Break Out is NOT pending
                        if (rawBreakEnd.isNotBlank() && rawBreakEnd != "0") {
                            printColumnLine(
                                itemLine = ItemLine(
                                    name = "Total Hours",
                                    qty = ":",
                                    amount = "$breakDuration"
                                ),
                                columns = totalsColumns,
                                fixedWidths = fixedWidths,
                                totalWidth = totalTextLengthRemaining,
                                withLine = ::withLine,
                                qtyGravity = 1,
                                priceAmountGravity = true,
                            )
                        }

                        // Separator unless it's the last break entry
                        if (breakIndex != checkInOutList.lastIndex) {
                            addDashLine(dash = "-")
                        }
                    }
                }
                withFeedLine(FeedLine())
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
                Logger.e(tag = "TimeCardTicketBuilder", msg = e.localizedMessage.toString())
            }
        }.build()
    }

    private fun calculateTotalHours(startTime: String?, endTime: String?): String {
        if (startTime == null || endTime == null || startTime == "0" || endTime == "0") return "-"

        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        return try {
            val startDate = format.parse(startTime)
            val endDate = format.parse(endTime)

            if (startDate != null && endDate != null) {
                val diff = abs(endDate.time - startDate.time) // Difference in milliseconds
                val hours = diff / (1000 * 60 * 60)
                val minutes = (diff / (1000 * 60)) % 60
                val seconds = (diff / 1000) % 60
                String.format("%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                "-"
            }
        } catch (e: Exception) {
            "-"
        }
    }

}