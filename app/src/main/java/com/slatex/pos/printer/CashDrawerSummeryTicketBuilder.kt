package com.slatex.pos.printer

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
import com.slatex.pos.BuildConfig
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.getCurrencySymbol
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.print.CashDrawerPrintModel
import com.slatex.pos.domain.dto.print.DeletePrintModel
import com.slatex.pos.domain.dto.print.RefundPrintModel
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.InvoiceSetting
import com.slatex.pos.printer.TicketBuilder.addDashLine
import com.slatex.pos.printer.TicketBuilder.buildKeyValueWrappedLines
import com.slatex.pos.printer.TicketBuilder.printColumnLine
import com.slatex.pos.printer.model.ColumnType
import com.slatex.pos.printer.model.ItemLine
import kotlin.math.abs
import kotlin.math.absoluteValue

object CashDrawerSummeryTicketBuilder {
    fun buildCashierTicketData(
        printerExtraData: PrinterExtraData,
        branchDetail: BranchDetail,
        openBy: String? = null,
        openDate: String? = null,
        balanceList: List<Triple<Int, String, String>>,
        cashDrawerPrintModel: ArrayList<CashDrawerPrintModel>,
        refundPrintModel: ArrayList<RefundPrintModel>,
        deletePrintModel: ArrayList<DeletePrintModel>,
        transactionHistoryList: ArrayList<CashDrawerHistory>,
        differentBalance: Double,
        countClosingBalance: Double
    ): TicketData {
        val myPrefs = MyPrefs()

        return TicketData.TicketDataBuilder().apply {
            setPrinterData(printerExtraData)
            withLine(
                StringLine(
                    "Cash Report",
                    StyleLine(
                        fontSize = FontSize.FONT_SIZE_MEDIUM
                    )
                )
            )
            addDashLine()
            withLine(
                StringLine(
                    "TERMINAL-${myPrefs[MyPrefs.TERMINAL_ID, 0]}",
                    StyleLine(
                        fontSize = FontSize.FONT_SIZE_MEDIUM
                    )
                )
            )
            withFeedLine(FeedLine())
            //commonToAdd(branchDetail, this)
            val dateApi = myPrefs[MyPrefs.androidDisplayDate, ""].split(" ")[0]
            val date = DateUtil.getShortCurrentDate("$dateApi hh:mm a")
            withLine(
                StringLine(
                    date,
                    StyleLine(textStyle = TextStyle(bold = true))
                )
            )
            withFeedLine(FeedLine())
            withLine(
                StringLine(
                    "Cashier Print",
                    StyleLine(
                        fontSize = FontSize.FONT_SIZE_MEDIUM
                    )
                )
            )

            withFeedLine(FeedLine())
            withLine(
                StringLine(
                    "Cash Vault Summary",
                    StyleLine(
                        fontSize = FontSize.FONT_SIZE_MEDIUM
                    )
                )
            )
            withFeedLine(FeedLine())

            withLine(
                StringLine(
                    "Opened By : $openBy",
                    StyleLine(alignStyle = AlignStyle.LEFT, textStyle = TextStyle(bold = true))
                )
            )
            withLine(
                StringLine(
                    "Open Date : $openDate",
                    StyleLine(alignStyle = AlignStyle.LEFT)
                )
            )
            val openingBalanceList =
                balanceList.find { it.second == "Opening Balance" }?.third ?: "0"
            val lastBalanceList = balanceList.find { it.second == "Balance" }?.third ?: "0"
//            withLine(
//                StringLine(
//                    "Opening Balance : $openingBalanceList",
//                    StyleLine(alignStyle = AlignStyle.LEFT)
//                )
//            )
//
//            withLine(
//                StringLine(
//                    "Closing Balance : $lastBalanceList",
//                    StyleLine(alignStyle = AlignStyle.LEFT)
//                )
//            )
//            withLine(
//                StringLine(
//                    "Difference Balance : ${if (differentBalance < 0) "-" else ""}$currency${differentBalance.absoluteValue.roundOffString()}",
//                    StyleLine(alignStyle = AlignStyle.LEFT)
//                )
//            )
            withFeedLine(FeedLine())
            withLine(
                StringLine(
                    "Transaction Summary",
                    StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                )
            )
            addDashLine()
            val totalsColumns = listOf(ColumnType.NAME, ColumnType.QTY, ColumnType.AMOUNT)
            val headerItemLine = ItemLine(name = " ", qty = "Count", price = "", amount = "Amt")
            val fixedWidths = mapOf(ColumnType.AMOUNT to 10, ColumnType.QTY to 5)
            printColumnLine(
                itemLine = headerItemLine,
                columns = totalsColumns,
                fixedWidths = fixedWidths,
                totalWidth = totalTextLengthRemaining,
                withLine = ::withLine,
                qtyGravity = 0,
                priceAmountGravity = false
            )
            addDashLine()

            val (totalSalesCount, totalSaleAmount) = getAmountSum("Sale", transactionHistoryList)
            val (totalTipsCount, totalTipsAmount) = getTipsAmountSum("Sale", transactionHistoryList)
            val (cashInCount, cashInAmount) = getAmountSum("1", transactionHistoryList)
            val (cashOutCount, cashOutAmount) = getAmountSum("2", transactionHistoryList)
            val (cashDropCount, cashDropAmount) = getAmountSum("3", transactionHistoryList)
            val (totalRefundCount, totalRefundAmount) = getAmountSum(
                "Refund",
                transactionHistoryList
            )
            val (totalRefundTipsCount, totalRefundedTipsAmount) = getRefundTipsAmountSum(
                "Refund",
                transactionHistoryList
            )
            val (totalDeleteCount, totalDeleteAmount) = getAmountSum(
                "Delete",
                transactionHistoryList
            )
            val lastBalance = balanceList.find { it.second == "Balance" }?.third ?: "0"
            val listToPrint = listOf(
                ItemLine(
                    name = "Opening Balance",
                    qty = "-",
                    amount = "$openingBalanceList"
                ),
                ItemLine(
                    name = "Cash In",
                    qty = cashInCount.toString(),
                    amount = cashInAmount.toPriceString()
                ),
                ItemLine(
                    name = "Cash Out",
                    qty = cashOutCount.toString(),
                    amount = cashOutAmount.toPriceString()
                ),
                ItemLine(
                    name = "Cash Drop",
                    qty = cashDropCount.toString(),
                    amount = cashDropAmount.toPriceString()
                ),
                ItemLine(
                    name = "Total Sales",
                    qty = totalSalesCount.toString(),
                    amount = (totalSaleAmount + totalDeleteAmount).toPriceString()
                ),
                ItemLine(
                    name = "Total Tips",
                    qty = totalTipsCount.toString(),
                    amount = totalTipsAmount.toPriceString()
                ),
                ItemLine(
                    name = "Total Refunds",
                    qty = totalRefundCount.toString(),
                    amount = abs(totalRefundAmount).toPriceString()
                ),
                ItemLine(
                    name = "Total Refunded Tips",
                    qty = totalRefundTipsCount.toString(),
                    amount = abs(totalRefundedTipsAmount).toPriceString()
                ),
                /* ItemLine(
                     name = "Total Delete",
                     qty = totalDeleteCount.toString(),
                     amount = "$currency${totalDeleteAmount.roundOffString()}"
                 ),*/
                //ItemLine(name = "Balance", qty = 0.toString(), amount = "$lastBalance"),
                ItemLine(name = "Closing Balance", qty = "-", amount = "$lastBalanceList"),
                // ItemLine(name = "Count Balance", qty = "-", amount = "$lastBalanceList"),
                ItemLine(
                    name = "Count Balance",
                    qty = "-",
                    amount = countClosingBalance.toPriceString()
                ),
                // ItemLine(name = "Input Balance", qty = "-", amount = "$currency${countClosingBalance.roundOffString()}"),
                ItemLine(
                    name = "Difference Balance",
                    qty = "-",
                    amount = "${if (differentBalance < 0) "-" else ""}${differentBalance.absoluteValue.toPriceString()}"
                ),
            )
            listToPrint.forEach {
                printColumnLine(
                    itemLine = it,
                    columns = totalsColumns,
                    fixedWidths = fixedWidths,
                    totalWidth = totalTextLengthRemaining,
                    withLine = ::withLine,
                    qtyGravity = 1,
                    priceAmountGravity = false
                )
            }
            withFeedLine(FeedLine())
            if (cashDrawerPrintModel.isNotEmpty()) {
                withLine(
                    StringLine(
                        "Payment Summary",
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                addDashLine()
//                val fixedWidthsPaymentSummery = mapOf(ColumnType.AMOUNT to 10, ColumnType.QTY to 1)
                cashDrawerPrintModel.forEach { cashDrawerPrintModel1 ->
                    if (cashDrawerPrintModel1.amount != "0") {
                        printColumnLine(
                            itemLine = ItemLine(
                                name = "Payment Mode",
                                qty = ":",
                                price = "",
                                amount = cashDrawerPrintModel1.name
                            ),
                            columns = totalsColumns,
                            fixedWidths = fixedWidths,
                            totalWidth = totalTextLengthRemaining,
                            withLine = ::withLine,
                            qtyGravity = 1,
                            priceAmountGravity = false
                        )
                        printColumnLine(
                            itemLine = ItemLine(
                                name = "Sale",
                                qty = ":",
                                price = "",
                                amount = "${getCurrencySymbol()}${cashDrawerPrintModel1.amount}"
                            ),
                            columns = totalsColumns,
                            fixedWidths = fixedWidths,
                            totalWidth = totalTextLengthRemaining,
                            withLine = ::withLine,
                            qtyGravity = 1,
                            priceAmountGravity = false
                        )

                    }
                    withFeedLine(FeedLine())
                }
            }

            if (refundPrintModel.size != 0) {
                withLine(
                    StringLine(
                        "Refund Summary",
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                addDashLine()
                refundPrintModel.forEach { refundPrintModel1 ->
                    if (refundPrintModel1.amount != "0") {
                        printColumnLine(
                            itemLine = ItemLine(
                                name = "Payment Mode",
                                qty = ":",
                                price = "",
                                amount = refundPrintModel1.name
                            ),
                            columns = totalsColumns,
                            fixedWidths = fixedWidths,
                            totalWidth = totalTextLengthRemaining,
                            withLine = ::withLine,
                            qtyGravity = 1,
                            priceAmountGravity = false
                        )
                        printColumnLine(
                            itemLine = ItemLine(
                                name = "Amount",
                                qty = ":",
                                price = "",
                                amount = "${getCurrencySymbol()}${refundPrintModel1.amount}"
                            ),
                            columns = totalsColumns,
                            fixedWidths = fixedWidths,
                            totalWidth = totalTextLengthRemaining,
                            withLine = ::withLine,
                            qtyGravity = 1,
                            priceAmountGravity = false
                        )

                    }
                    withFeedLine(FeedLine())
                }
            }
            if (deletePrintModel.size != 0) {
                withLine(
                    StringLine(
                        "Delete Summary",
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                addDashLine()
                deletePrintModel.forEach { deletePrintModel1 ->
                    if (deletePrintModel1.amount != "0") {
                        printColumnLine(
                            itemLine = ItemLine(
                                name = "Payment Mode",
                                qty = ":",
                                price = "",
                                amount = deletePrintModel1.name
                            ),
                            columns = totalsColumns,
                            fixedWidths = fixedWidths,
                            totalWidth = totalTextLengthRemaining,
                            withLine = ::withLine,
                            qtyGravity = 1,
                            priceAmountGravity = false
                        )
                        printColumnLine(
                            itemLine = ItemLine(
                                name = "Amount",
                                qty = ":",
                                price = "",
                                amount = "${getCurrencySymbol()}${deletePrintModel1.amount}"
                            ),
                            columns = totalsColumns,
                            fixedWidths = fixedWidths,
                            totalWidth = totalTextLengthRemaining,
                            withLine = ::withLine,
                            qtyGravity = 1,
                            priceAmountGravity = false
                        )

                    }
                    withFeedLine(FeedLine())
                }
            }
            addDashLine()
            val terminalName = myPrefs[MyPrefs.TERMINAL_ID, 0].toString()
            val version =
                "V." + BuildConfig.VERSION_NAME.split("-").first() + "(T-" + terminalName + ")"
            val footerLines = buildKeyValueWrappedLines(date, version, totalTextLengthRemaining)
            footerLines.forEach {
                withLine(
                    StringLine(
                        it,
                        StyleLine(fontSize = FontSize.FONT_SIZE_SMALL, alignStyle = AlignStyle.LEFT)
                    )
                )
            }
            withFeedCutLine(FeedCutLine())
        }.build()
    }

    fun getAmountSum(
        type: String,
        transactionHistoryList: ArrayList<CashDrawerHistory>
    ): Pair<Int, Double> {
        val filteredList = transactionHistoryList.filter { it.typeOfPayment == type }
        val count = filteredList.size
        val sum = filteredList.sumOf { it.amount ?: 0.0 } // Handle null amounts
        return Pair(count, sum)
    }

    fun getRefundTipsAmountSum(
        type: String,
        transactionHistoryList: ArrayList<CashDrawerHistory>
    ): Pair<Int, Double> {
        val filteredList = transactionHistoryList.filter { it.typeOfPayment == type }
        val count = filteredList.size
        val sum = filteredList.sumOf { it.tipsAmount ?: 0.0 } // Handle null amounts
        return Pair(count, sum)
    }

    fun getTipsAmountSum(
        type: String,
        transactionHistoryList: ArrayList<CashDrawerHistory>
    ): Pair<Int, Double> {
        val totalDeletedTips = transactionHistoryList.filter { it.typeOfPayment == "Delete" }
            .sumOf { it.tipsAmount ?: 0.0 }
        val filteredList = transactionHistoryList.filter { it.typeOfPayment == type }
        val count = filteredList.size
        val totalTips = filteredList.sumOf { it.tipsAmount ?: 0.0 }
        val sum = totalTips + totalDeletedTips
        return Pair(count, sum)
    }


    fun buildCashDrawerTicketData(
        printerExtraData: PrinterExtraData,
        branchDetail: BranchDetail,
        openBy: String? = null,
        openDate: String? = null,
        balanceList: List<Triple<Int, String, String>>,
        totalTrans: String? = null,
        cashDrawerPrintModel: ArrayList<CashDrawerPrintModel>
    ): TicketData {
        return TicketData.TicketDataBuilder().apply {
            try {
                val myPrefs = MyPrefs()
                setPrinterData(printerExtraData)
                withLine(
                    StringLine(
                        "Cash Vault",
                        StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM
                        )
                    )
                )
                addDashLine()
                withLine(
                    StringLine(
                        "TERMINAL-${myPrefs[MyPrefs.TERMINAL_ID, 0]}",
                        StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM
                        )
                    )
                )
                withFeedLine(FeedLine())
                //commonToAdd(branchDetail, this)
                val dateApi = myPrefs[MyPrefs.androidDisplayDate, ""].split(" ")[0]
                val date = DateUtil.getShortCurrentDate("$dateApi hh:mm a")
                /* val date =
                     DateFormatter().getShortCurrentDate(DateFormatter.DISPLAY_FULL_DATE_FORMAT)*/
                withLine(
                    StringLine(
                        date,
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                withFeedLine(FeedLine())
                val totalsColumns = listOf(ColumnType.NAME, ColumnType.QTY, ColumnType.AMOUNT)
                val fixedWidths = mapOf(ColumnType.AMOUNT to 19, ColumnType.QTY to 1)
                val openingBalance =
                    balanceList.find { it.second == "Opening Balance" }?.third ?: "0"
                val lastBalance = balanceList.find { it.second == "Balance" }?.third ?: "0"
                val cashIn = balanceList.find { it.second == "Cash In" }?.third ?: "0"
                val cashOut = balanceList.find { it.second == "Cash Out" }?.third ?: "0"
                val cashDrop = balanceList.find { it.second == "Cash Drop" }?.third ?: "0"
                val sell = balanceList.find { it.second == "Sale" }?.third ?: "0"
                val tips = balanceList.find { it.second == "Tips" }?.third ?: "0"
                val refund = balanceList.find { it.second == "Refund" }?.third ?: "0"
                val refundTips = balanceList.find { it.second == "Refunded Tips" }?.third ?: "0"
                val delete = balanceList.find { it.second == "Delete" }?.third ?: "0"
                // val totalSale = sell.replace("$", "").toDouble()-delete.replace("$", "").toDouble()
                val listToPrint = listOf(
                    ItemLine(name = "Opened By", qty = ":", amount = "$openBy"),
                    ItemLine(name = "Open Date", qty = ":", amount = "$openDate"),
                    ItemLine(name = "Opening Balance", qty = ":", amount = "$openingBalance"),
                    ItemLine(name = "Closing Balance", qty = ":", amount = "$lastBalance"),
                    ItemLine(name = "Difference", qty = ":", amount = "${getCurrencySymbol()} 0.00"),
                    ItemLine(name = "Cash In", qty = ":", amount = "$cashIn"),
                    ItemLine(name = "Cash Out", qty = ":", amount = "$cashOut"),
                    ItemLine(name = "Cash Drop", qty = ":", amount = "$cashDrop"),
                    ItemLine(name = "Total Transactions", qty = ":", amount = "$totalTrans"),
                    ItemLine(name = "Total Sales", qty = ":", amount = "$sell"),
                    ItemLine(name = "Total Tips", qty = ":", amount = "$tips"),
                    ItemLine(name = "Total Refunds", qty = ":", amount = "$refund"),
                    ItemLine(name = "Total Refunds Tips", qty = ":", amount = "$refundTips"),
                    /*   ItemLine(name = "Total Delete", qty = ":", amount = "$delete"),*/
                )

                listToPrint.forEach {
                    printColumnLine(
                        itemLine = it,
                        columns = totalsColumns,
                        fixedWidths = fixedWidths,
                        totalWidth = totalTextLengthRemaining,
                        withLine = ::withLine,
                        qtyGravity = 1,
                        priceAmountGravity = true,
                        boldText = it.name == "Opened By"
                    )
                }

                if (cashDrawerPrintModel.size != 0) {
                    withLine(
                        StringLine(
                            "Payment Summary",
                            StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                        )
                    )
                    addDashLine()
                    cashDrawerPrintModel.forEach { cashDrawerPrintModel1 ->
                        if (cashDrawerPrintModel1.amount != "0") {
                            printColumnLine(
                                itemLine = ItemLine(
                                    name = "Payment Mode",
                                    qty = ":",
                                    price = "",
                                    amount = cashDrawerPrintModel1.name
                                ),
                                columns = totalsColumns,
                                fixedWidths = fixedWidths,
                                totalWidth = totalTextLengthRemaining,
                                withLine = ::withLine,
                                qtyGravity = 1,
                                priceAmountGravity = false
                            )
                            printColumnLine(
                                itemLine = ItemLine(
                                    name = "Amount",
                                    qty = ":",
                                    price = "",
                                    amount = "${getCurrencySymbol()}${cashDrawerPrintModel1.amount}"
                                ),
                                columns = totalsColumns,
                                fixedWidths = fixedWidths,
                                totalWidth = totalTextLengthRemaining,
                                withLine = ::withLine,
                                qtyGravity = 1,
                                priceAmountGravity = false
                            )

                        }
                        withFeedLine(FeedLine())
                    }
                }

                addDashLine()
                val terminalName = myPrefs[MyPrefs.TERMINAL_ID, 0].toString()
                val version =
                    "V." + BuildConfig.VERSION_NAME.split("-").first() + "(T-" + terminalName + ")"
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
                Logger.e(
                    tag = "CashDrawerSummeryTicketBuilder",
                    msg = e.localizedMessage.toString()
                )
            }
        }.build()
    }

    fun commonToAdd(
        branchDetail: BranchDetail,
        builder: TicketData.TicketDataBuilder
    ) {
        val myPrefs = MyPrefs()

        builder.apply {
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
            Logger.e( tag ="formattedAddress1>", msg = addressSequence.toString())
            // Ensure the address does not contain unnecessary spaces or newlines
            if (!addressSequence.isNullOrEmpty()) {
                withLine(
                    StringLine(
                        addressSequence.toString(),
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
            val terminalName = myPrefs[MyPrefs.TERMINAL_ID, 0].toString()
            withLine(
                StringLine(
                    "TERMINAL-$terminalName",
                    StyleLine(
                        fontSize = FontSize.FONT_SIZE_MEDIUM
                    )
                )
            )
            withFeedLine(FeedLine())
        }
    }

    fun openCashDrawerViaPrinter(
        printerExtraData: PrinterExtraData,
    ): TicketData {
        return TicketData.TicketDataBuilder().apply {
            setPrinterData(printerExtraData)
            openCashDrawer()
        }.build()
    }
}