package com.slatex.pos.printer

import android.content.Context
import com.slatex.pos.BuildConfig
import com.slatex.pos.R
import com.slatex.pos.printer.model.ColumnType
import com.slatex.pos.printer.model.ItemLine
import com.brine.printer.model.extra.LineCalculation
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
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.sync.PrinterDetail

object TicketBuilder {


    fun buildTestTicketData(context: Context, printerDetail: PrinterDetail): TicketData {
        return TicketData.TicketDataBuilder().apply {
            try {
                setPrinterData(printerExtraData = printerDetail.toPrinterExtraData(isTestPrint = true))
//            val startSpace = "".padEnd(3)
                val terminalName = MyPrefs().get(MyPrefs.TERMINAL_ID, 0).toString()
                val version =
                    "V." + BuildConfig.VERSION_NAME.split("-")[0] + "(T-" + terminalName + ")"
                val date =
                    DateUtil.getShortCurrentDate(DateUtil.DISPLAY_FULL_DATE_FORMAT)
                withLine(
                    StringLine(
                        "TERMINAL-$terminalName",
                        StyleLine(fontSize = FontSize.FONT_SIZE_LARGE)
                    )
                )
                withFeedLine(FeedLine())
                withLine(
                    StringLine(
                        "$date",
                        StyleLine(alignStyle = AlignStyle.LEFT)
                    )
                )
               /* withLine(
                    StringLine(
                        "12345678901234567890123456789012345678901234567890",
                        StyleLine(alignStyle = AlignStyle.LEFT, fontSize = FontSize.FONT_SIZE_SMALL)
                    )
                )
                withLine(
                    StringLine(
                        "12345678901234567890123456789012345678901234567890",
                        StyleLine(alignStyle = AlignStyle.LEFT, fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                withLine(
                    StringLine(
                        "12345678901234567890123456789012345678901234567890",
                        StyleLine(alignStyle = AlignStyle.LEFT, fontSize = FontSize.FONT_SIZE_MODERATE)
                    )
                )
                withLine(
                    StringLine(
                        "12345678901234567890123456789012345678901234567890",
                        StyleLine(alignStyle = AlignStyle.LEFT, fontSize = FontSize.FONT_SIZE_LARGE)
                    )
                )*/
                withLine(
                    StringLine(
                        "Name : ${printerDetail.printerName ?: "N/A"}",
                        StyleLine(alignStyle = AlignStyle.LEFT)
                    )
                )
                withLine(
                    StringLine(
                        "Address : ${printerDetail.ipAddress ?: "N/A"}",
                        StyleLine(alignStyle = AlignStyle.LEFT)
                    )
                )
                withLine(
                    StringLine(
                        "KOT Printable : ${
                            if (printerDetail.isAcceptKot.toString() == "1") context.getString(
                                R.string.yes
                            ) else context.getString(R.string.no)
                        }",
                        StyleLine(alignStyle = AlignStyle.LEFT)
                    )
                )
                withLine(
                    StringLine(
                        "Number of KOT Print : ${printerDetail.kotCount ?: 0}",
                        StyleLine(alignStyle = AlignStyle.LEFT)
                    )
                )
                withLine(
                    StringLine(
                        "Invoice Printable : ${
                            if (printerDetail.isAcceptInvoice.toString() == "1")
                                context.getString(R.string.yes)
                            else
                                context.getString(R.string.no)
                        }",
                        StyleLine(alignStyle = AlignStyle.LEFT)
                    )
                )
                withLine(
                    StringLine(
                        "Number of Invoice Print : ${printerDetail.invoiceCount ?: 0}",
                        StyleLine(alignStyle = AlignStyle.LEFT)
                    )
                )
                withFeedLine(FeedLine())
                withFeedCutLine(FeedCutLine())
            } catch (e: Exception) {
                Logger.e(tag = "TicketBuilder", msg = e.localizedMessage.toString())
            }
        }.build()
    }

    fun TicketData.TicketDataBuilder.addDashLine(leftSpace: Int = LineCalculation.leftSpace, dash: String = "-"/*"─"*/) {
        withLine(
            StringLine(
//                "─".repeat(totalTextLength - leftSpace),
                dash.repeat(LineCalculation.totalTextLength - leftSpace),
                StyleLine(
                    alignStyle = AlignStyle.LEFT,
                    extraLeftSpace = leftSpace,
                    fontSize = FontSize.FONT_SIZE_SMALL
                )
            )
        )
    }

    fun buildKeyValueWrappedLines(key: String, value: String, totalLength: Int): List<String> {
        val gap = "  " // Two spaces
        val combinedLength = key.length + gap.length + value.length

        return if (combinedLength <= totalLength) {
            listOf(key + gap + value.padStart(totalLength - key.length - gap.length))
        } else {
            // Fallback to wrapped format
            val lines = mutableListOf<String>()
            var keyIndex = 0
            var valueIndex = 0

            val keyChunkSize = totalLength / 2
            val valueChunkSize = totalLength - keyChunkSize

            while (keyIndex < key.length || valueIndex < value.length) {
                val keyPart = key.drop(keyIndex).take(keyChunkSize)
                val valuePart = value.drop(valueIndex).take(valueChunkSize)

                val paddedKey = keyPart.padEnd(keyChunkSize)
                val paddedValue = valuePart.padStart(valueChunkSize)

                lines.add(paddedKey + paddedValue)

                keyIndex += keyChunkSize
                valueIndex += valueChunkSize
            }

            lines
        }
    }

    fun printColumnLine(
        itemLine: ItemLine,
        columns: List<ColumnType>,
        fixedWidths: Map<ColumnType, Int>,
        totalWidth: Int,
        withLine: (StringLine) -> Unit,
        boldText: Boolean = false,
        qtyGravity: Int = 0, // 0 - Left, 1 - Center And 2 - Right
        priceAmountGravity: Boolean = true, // true - Left And false - Right
        itemFontSize: FontSize = FontSize.FONT_SIZE_SMALL,
    ) {
        val spaceCount = columns.size - 1
        val usedWidth = columns.sumOf { fixedWidths[it] ?: 0 }
        val remainingWidth = totalWidth - usedWidth - spaceCount

        val columnWidths = columns.map { column ->
            when (column) {
                ColumnType.NAME -> remainingWidth.coerceAtLeast(0)
                else -> fixedWidths[column] ?: 0
            }
        }

        val columnTexts = columns.map { column ->
            val rawText = when (column) {
                ColumnType.QTY -> itemLine.qty
                ColumnType.NAME -> itemLine.name
                ColumnType.PRICE -> itemLine.price
                ColumnType.AMOUNT -> itemLine.amount
            }
            rawText
        }

        // Wrap each column's text into chunks that fit its width
//        val wrappedColumns: List<List<String>> = columnTexts.mapIndexed { index, text ->
//            val width = columnWidths[index]
//            wrapText(text, width)
//        }
        val wrappedColumns: List<List<String>> = columnTexts.mapIndexed { index, text ->
            val width = columnWidths[index]
            val column = columns[index]
            if (column == ColumnType.NAME) {
                wrapTextByWord(text, width) // <- custom function for word wrap
            } else {
                wrapText(text, width)       // <- default (char-based) wrap
            }
        }


        // Determine the maximum number of lines needed
        val maxLines = wrappedColumns.maxOf { it.size }

        // Print each line
        for (lineIndex in 0 until maxLines) {
            val line = buildString {
                columns.forEachIndexed { columnIndex, column ->
                    val width = columnWidths[columnIndex]
                    val textChunk = wrappedColumns[columnIndex].getOrNull(lineIndex) ?: ""
                    val aligned = when (column) {
                        ColumnType.QTY -> alignText(textChunk, width, qtyGravity)
                        ColumnType.PRICE, ColumnType.AMOUNT ->
                            if (priceAmountGravity) textChunk.padEnd(width) else textChunk.padStart(
                                width
                            )

                        else -> textChunk.padEnd(width)
                    }
                    append(aligned)
                    if (columnIndex != columns.lastIndex) append(" ")
                }
            }

            withLine(
                StringLine(
                    line,
                    StyleLine(
                        alignStyle = AlignStyle.LEFT,
                        textStyle = TextStyle(bold = boldText),
                        fontSize = itemFontSize
                    )
                )
            )
        }
    }


    private fun wrapText(text: String, width: Int): List<String> {
        if (text.length <= width) return listOf(text)
        val result = mutableListOf<String>()
        var i = 0
        while (i < text.length) {
            result.add(text.substring(i, (i + width).coerceAtMost(text.length)))
            i += width
        }
        return result
    }

    fun wrapTextByWord(text: String, maxWidth: Int): List<String> {
        if (text.length <= maxWidth) return listOf(text)

        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()

        for (word in words) {
            if ((currentLine.length + word.length + if (currentLine.isEmpty()) 0 else 1) <= maxWidth) {

                if (currentLine.isNotEmpty()) currentLine.append(" ")
                currentLine.append(word)
            } else {
                lines.add(currentLine.toString())
                currentLine = StringBuilder(word)
            }
        }
        if (currentLine.isNotEmpty()) lines.add(currentLine.toString())
        return lines
    }


    private fun alignText(text: String, width: Int, gravity: Int): String {
        return when {
            text.length >= width -> text.take(width)
            gravity == 1 -> { // Center
                val padStart = (width - text.length) / 2
                val padEnd = width - text.length - padStart
                " ".repeat(padStart) + text + " ".repeat(padEnd)
            }

            gravity == 0 -> text.padEnd(width) // Left
            else -> text.padStart(width)       // Right
        }
    }

    fun PrinterDetail.toPrinterExtraData(isTestPrint: Boolean = false): PrinterExtraData {
        return PrinterExtraData(
            allowOrderType = allowOrderType,
            branchId = branchId,
            brandId = brandId,
            brandName = brandName,
            invoiceCount = invoiceCount,
            ipAddress = ipAddress,
            isAcceptInvoice = isAcceptInvoice,
            isAcceptKot = isAcceptKot,
            isActive = isActive,
            isBillerPrinterApplicable = isBillerPrinterApplicable,
            isCashdrawerPrint = isCashdrawerPrint,
            isDelete = isDelete,
            isDeliveryPrint = isDeliveryPrint,
            isKotAllMenuAccess = isKotAllMenuAccess,
            isServerPrintApplicable = isServerPrintApplicable,
            isTakeawayPrint = isTakeawayPrint,
            kotCategoryIds = kotCategoryIds,
            kotCount = kotCount,
            kotItemIds = kotItemIds,
            kotMenuIds = kotMenuIds,
            macAddress = macAddress,
            modelName = modelName,
            modelNo = modelNo,
            portNumber = portNumber,
            printerId = printerId,
            printerName = printerName,
            printerPageId = printerPageId,
            printerPageName = printerPageName,
            printerRefName = printerRefName,
            printerType = printerType,
            printerTypeName = printerTypeName,
            restaurantId = restaurantId,
            terminalId = terminalId,
            invoicePrintType = invoicePrintType,
            kotPrintType = kotPrintType,
            isTestPrint = isTestPrint
        )
    }

    fun Int?.printerType() : String {
         return when(this) {
            1 -> "BT:"
            3 -> "USB:"
            else -> "TCP:"
        }
    }
}


