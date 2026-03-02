package com.slatex.pos.printer

import com.brine.printer.model.extra.LineCalculation
import com.brine.printer.model.extra.LineCalculation.totalTextLengthRemaining
import com.brine.printer.model.extra.PrinterExtraData
import com.brine.printer.model.ticket.AlignStyle
import com.brine.printer.model.ticket.FeedCutLine
import com.brine.printer.model.ticket.FeedLine
import com.brine.printer.model.ticket.FontSize
import com.brine.printer.model.ticket.StringLine
import com.brine.printer.model.ticket.StringLineKeyValue
import com.brine.printer.model.ticket.StyleLine
import com.brine.printer.model.ticket.TextStyle
import com.brine.printer.model.ticket.TicketData
import com.slatex.pos.BuildConfig
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.ORDER_COLLECTION_TIME
import com.slatex.pos.core.utils.DateUtil.TIME_FORMAT
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util.getOrderTypeBasedOnOrderMode
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.domain.dto.response.sync.KotSetting
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.dto.response.sync.TableList
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.printer.InvoiceTicketBuilder.addInfoLine
import com.slatex.pos.printer.InvoiceTicketBuilder.printItemWithExtras
import com.slatex.pos.printer.TicketBuilder.addDashLine
import com.slatex.pos.printer.TicketBuilder.buildKeyValueWrappedLines
import com.slatex.pos.printer.TicketBuilder.printColumnLine
import com.slatex.pos.printer.model.ColumnType
import com.slatex.pos.printer.model.ItemLine

object KotTicketBuilder {

    fun buildTicketData(
        printerExtraData: PrinterExtraData,
        orderDetailsItem: AllOrderData,
        orderType: String,
        isAdded: Int,
        isConsolidateKot: String,
        currentPrinter: PrinterDetail
    ): TicketData {
        return TicketData.TicketDataBuilder().apply {
            try {
                setPrinterData(printerExtraData)
                val kotSetting = MyPrefs().getObject<KotSetting>(MyPrefs.KOT_SETTING)!!
                val terminalName = MyPrefs().get(MyPrefs.TERMINAL_ID, 0).toString()
                val version =
                    "V." + BuildConfig.VERSION_NAME.split("-").first() + "(T-" + terminalName + ")"
                val date =
                    DateUtil.getShortCurrentDate(DateUtil.DISPLAY_FULL_DATE_FORMAT)

                //Header
                withFeedLine(FeedLine((kotSetting.leaveExtraSpaceOnTheTop ?: "0").toInt()))
                val orderTypeMap = mapOf(
                    0 to "NEW ORDER",
                    1 to "NEW ITEM",
                    2 to "VOID ITEM",
                    3 to "VOID ORDER",
                    4 to "RE PRINT",
                    5 to "UPDATED ITEM"
                )
                orderTypeMap[isAdded]?.let { title ->
                    withLine(
                        StringLine(
                            "*** $title ***",
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_LARGE,
                                textStyle = TextStyle(bold = true)
                            )
                        )
                    )
                    withFeedLine(FeedLine())
                }

                if (isConsolidateKot.isNotEmpty()) {
                    withLine(
                        StringLine(
                            isConsolidateKot,
                            StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                        )
                    )
                } else if (orderDetailsItem.orderItems.first().kotNumberId != null) {
                    withLine(
                        StringLine(
                            "${orderDetailsItem.orderItems.first().kotNumberId}",
                            StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                        )
                    )
                }

                if (kotSetting.isDisplayInvoiceNo == "1" && !orderDetailsItem.invoiceNo.isNullOrEmpty()) {
                    withLine(
                        StringLine(
                            "${orderDetailsItem.invoiceNo}",
                            StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                        )
                    )
                }
                withLine(
                    StringLine(
                        "Ticket No: ${orderDetailsItem.ticketNo}",
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                //CustomerInfo
                if (kotSetting.isKotCustomerDisplay == "1"){
                    if(!orderDetailsItem.userName.isNullOrEmpty() || !orderDetailsItem.phoneNumber.isNullOrEmpty()){
                        addDashLine()
                        addCustomerInfo( orderDetailsItem)
                    }

                }
                addDashLine()

                withLine(
                    StringLine(
                        orderType,
                        StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = true)
                        )
                    )
                )
                if (orderDetailsItem.mOrderModeId > 1) {
                    withFeedLine(FeedLine())
                    withLine(
                        StringLine(
                            orderDetailsItem.mOrderModeName,
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_MEDIUM,
                                textStyle = TextStyle(bold = true)
                            )
                        )
                    )
                }
                if (orderDetailsItem.orderType == OrderType.DINE_IN.type) {
                    var tableInfo = ""
                    if (orderDetailsItem.tableId != 0 && !orderDetailsItem.tableName.isNullOrEmpty()) {
                        val filterName = orderDetailsItem.tableName
                        tableInfo = "Table No: $filterName"
                    } else {
                        tableInfo = if (orderDetailsItem.tableId != 0) {
                            "Table No: ${orderDetailsItem.tableId}"
                        } else {
                            ""
                        }
                    }
                    if (tableInfo.isNotEmpty()) {
                        withLine(
                            StringLine(
                                tableInfo,
                                StyleLine(
                                    fontSize = FontSize.FONT_SIZE_MEDIUM,
                                    textStyle = TextStyle(bold = true)
                                )
                            )
                        )
                    }
                }


                if(kotSetting.isKotNumberOfPaxDisplay == "1" && orderDetailsItem.orderType == OrderType.DINE_IN.type){
                    withLine(
                        StringLine(
                            "Number Of Pax: ${orderDetailsItem.seatingCapacity}",
                            StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                        )
                    )
                }

                if (kotSetting.isKotServerNameDisplay == "1" || kotSetting.isKotServerNameDisplay == "2") {
                    val storedEmpList: List<EmpList> =
                        MyPrefs().getList(MyPrefs.EMP_LIST, EmpList::class.java)!!
                    val matchingEmployee =
                        storedEmpList.find { it.employeeId == orderDetailsItem.employeeId }
                    val empName = matchingEmployee?.empName ?: "Employee Not Found"


                    val isAutoAcceptOrderApplicable =
                        MyPrefs().get(MyPrefs.AUTO_ACCEPT_WEBSITE_ORDER, "0")
                    if (isAutoAcceptOrderApplicable != "1" || orderDetailsItem.mOrderModeId != 2) {
                        withLine(
                            StringLine(
                                "Server: ${if (kotSetting.isKotServerNameDisplay == "1") empName.substringBefore(" ") else empName}",
                                StyleLine(
                                    fontSize = FontSize.FONT_SIZE_MEDIUM,
                                    textStyle = TextStyle(bold = true)
                                )
                            )
                        )
                    }
                }
                addDashLine()
                //Header

                //Item Header
                val totalsColumns = if (kotSetting.orderedItems != "0") {
                    listOf(ColumnType.NAME, ColumnType.QTY)
                } else {
                    listOf(ColumnType.QTY, ColumnType.NAME)
                }

                val itemFontSize = when (kotSetting.fontSize) {
                    "2" -> {
                        FontSize.FONT_SIZE_MEDIUM
                    }

                    "3" -> {
                        FontSize.FONT_SIZE_MODERATE
                    }

                    "4" -> {
                        FontSize.FONT_SIZE_LARGE
                    }

                    else -> {
                        FontSize.FONT_SIZE_SMALL
                    }
                }

                val fixedWidths = mapOf(ColumnType.QTY to 3)
                val headerItemLine = ItemLine(qty = "Qty", name = "Item Name")

                LineCalculation.setCharacterSizeAsPerPageSize(printerExtraData, itemFontSize)

                printColumnLine(
                    itemLine = headerItemLine,
                    columns = totalsColumns,
                    fixedWidths = fixedWidths,
                    totalWidth = totalTextLengthRemaining,
                    withLine = ::withLine,
                    qtyGravity = if (kotSetting.orderedItems != "0") 2 else 0,
                    priceAmountGravity = true,
                    boldText = true,
                    itemFontSize = itemFontSize
                )
                LineCalculation.setCharacterSizeAsPerPageSize(printerExtraData)
                addDashLine()
                //Item Header
                //Items Body
                orderDetailsItem.orderItems.forEach { item ->
                    LineCalculation.setCharacterSizeAsPerPageSize(printerExtraData, itemFontSize)
                    printItemWithExtras(
                        item = item,
                        columns = totalsColumns,
                        totalWidth = totalTextLengthRemaining,
                        fixedWidths = fixedWidths,
                        isKot = true,
                        itemFontSize = itemFontSize,
                        qtyGravity = if (kotSetting.orderedItems != "0") 2 else 0,
                        ticketDataBuilder = this
                    )
                    if (kotSetting.isSpaceBetweenItem == "1") {
                        withFeedLine(FeedLine())
                    }
                    if (kotSetting.isLineBetweenItem == 1) {
                        LineCalculation.setCharacterSizeAsPerPageSize(printerExtraData)
                        addDashLine()
                    }
                }
                //Items Body
                LineCalculation.setCharacterSizeAsPerPageSize(printerExtraData)
                if (kotSetting.isLineBetweenItem != 1) {
                    addDashLine()
                }
                if (!orderDetailsItem.orderCollectionDatetime.isNullOrEmpty()) {
                    val dateApi = MyPrefs().get(MyPrefs.androidDisplayDate, "")!!.split(" ")[0]
                    val date = DateUtil.changeFormat(
                        orderDetailsItem.orderCollectionDatetime,
                        ORDER_COLLECTION_TIME,
                        "$dateApi $TIME_FORMAT"
                    )
                    withLine(
                        StringLine(
                            "Collection Time : $date",
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_MEDIUM,
                                textStyle = TextStyle(bold = true)
                            )
                        )
                    )
                    addDashLine()
                }
                //CustomerInfo
                if (kotSetting.isKotCustomerDisplay == "2"){
                    addCustomerInfo(orderDetailsItem)
                    addDashLine()
                }
                if (kotSetting.isKotPrinterNameDisplay == "1") {
                    withLine(
                        StringLine(
                            text = printerExtraData.printerName,
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_SMALL,
                                alignStyle = AlignStyle.LEFT
                            )
                        )
                    )
                }

                val footerLines =
                    buildKeyValueWrappedLines(date, version, totalTextLengthRemaining)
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

                withFeedLine(FeedLine())
                withFeedCutLine(FeedCutLine())
            } catch (e: Exception) {
                Logger.e(tag = "KotTicketBuilder", msg = e.localizedMessage.toString())
            }
        }.build()
    }

    fun TicketData.TicketDataBuilder.addCustomerInfo(
        allOrderData: AllOrderData,
    ) {
        if (!allOrderData.userName.isNullOrEmpty()) {
            withLine(
                StringLine(
                    allOrderData.userName,
                    StyleLine(
                        textStyle = TextStyle(bold = true),
                        alignStyle = AlignStyle.LEFT,
                        fontSize = FontSize.FONT_SIZE_MEDIUM
                    )
                )
            )
        }

        if (!allOrderData.phoneNumber.isNullOrEmpty()) {
            withLine(
                StringLine(
                    allOrderData.phoneNumber,
                    StyleLine(
                        textStyle = TextStyle(bold = true),
                        alignStyle = AlignStyle.LEFT,
                        fontSize = FontSize.FONT_SIZE_MEDIUM
                    )
                )
            )
        }
    }

    fun buildOrderTypeChangeTicketData(
        printerExtraData: PrinterExtraData,
        orderDetailsItem: AllOrderData,
        oldOrderType: String,
        newOrderType: String
    ): TicketData {
        return TicketData.TicketDataBuilder().apply {
            try {
                setPrinterData(printerExtraData)
                val kotSetting = MyPrefs().getObject<KotSetting>(MyPrefs.KOT_SETTING)!!
                val terminalName = MyPrefs().get(MyPrefs.TERMINAL_ID, 0).toString()
                val version =
                    "V." + BuildConfig.VERSION_NAME.split("-").first() + "(T-" + terminalName + ")"
                val date =
                    DateUtil.getShortCurrentDate(DateUtil.DISPLAY_FULL_DATE_FORMAT)
                withLine(
                    StringLine(
                        "== ${"Change Order Type"} ==",
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                withFeedLine(FeedLine())
                withLine(
                    StringLine(
                        "Ticket No: ${orderDetailsItem.ticketNo}",
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                withFeedLine(FeedLine())
                if (kotSetting.isDisplayInvoiceNo == "1" && !orderDetailsItem.invoiceNo.isNullOrEmpty()) {
                    withLine(
                        StringLine(
                            "${orderDetailsItem.invoiceNo}",
                            StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                        )
                    )
                    withFeedLine(FeedLine())
                }
                if (kotSetting.isKotServerNameDisplay == "1" || kotSetting.isKotServerNameDisplay == "2") {
                    val storedEmpList: List<EmpList> =
                        MyPrefs().getList(MyPrefs.EMP_LIST, EmpList::class.java)!!
                    val matchingEmployee =
                        storedEmpList.find { it.employeeId == orderDetailsItem.employeeId }
                    val empName = matchingEmployee?.empName ?: "Employee Not Found"

                    withLine(
                        StringLine(
                            "Server: ${
                                if (kotSetting.isKotServerNameDisplay == "1") empName.substringBefore(
                                    " "
                                ) else empName
                            }",
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_MEDIUM,
                                textStyle = TextStyle(bold = true)
                            )
                        )
                    )
                    withFeedLine(FeedLine())
                }
                if (orderDetailsItem.orderItems[0].kotNumberId != null) {
                    val kotNumbers = orderDetailsItem.orderItems
                        .map { it.kotNumberId.toString() }
                        .toSet()
                        .joinToString(",")
                    addInfoLine(
                        label = "KOT No",
                        value = kotNumbers,
                        showFlag = "2",
                        alignmentFlag = "2",
                        withLine = ::withLine,
                        fontSize = FontSize.FONT_SIZE_SMALL
                    )
                    withFeedLine(FeedLine())
                }
                addDashLine()
                withLine(
                    StringLineKeyValue(
                        text1 = "From : ",
                        styleLine1 = StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = false)
                        ),
                        text2 = getOrderTypeBasedOnOrderMode(oldOrderType),
                        styleLine2 = StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = true)
                        )
                    )
                )
                withFeedLine(FeedLine())
                withLine(
                    StringLineKeyValue(
                        text1 = "To : ",
                        styleLine1 = StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = false)
                        ),
                        text2 = getOrderTypeBasedOnOrderMode(newOrderType),
                        styleLine2 = StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = true)
                        )
                    )
                )
                addDashLine()
                val footerLines =
                    buildKeyValueWrappedLines(date, version, totalTextLengthRemaining)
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
                withFeedLine(FeedLine())
                withFeedCutLine(FeedCutLine())
            } catch (e: Exception) {
                Logger.e(tag = "buildOrderTypeChangeTicketData", msg = e.localizedMessage.toString())
            }
        }.build()
    }

    fun buildTableChangeTicketData(
        printerExtraData: PrinterExtraData,
        orderDetailsItem: AllOrderData,
        oldTable: String,
        newTable: String
    ): TicketData {
        return TicketData.TicketDataBuilder().apply {
            try {
                setPrinterData(printerExtraData)
                val kotSetting = MyPrefs().getObject<KotSetting>(MyPrefs.KOT_SETTING)!!
                val terminalName = MyPrefs().get(MyPrefs.TERMINAL_ID, 0).toString()
                val version =
                    "V." + BuildConfig.VERSION_NAME.split("-").first() + "(T-" + terminalName + ")"
                val date =
                    DateUtil.getShortCurrentDate(DateUtil.DISPLAY_FULL_DATE_FORMAT)
                withLine(
                    StringLine(
                        "*** ${"Change Table"} ***",
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                withLine(
                    StringLine(
                        getOrderTypeBasedOnOrderMode((orderDetailsItem.orderType.toText())),
                        StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = true)
                        )
                    )
                )
                withLine(
                    StringLine(
                        "Ticket No: ${orderDetailsItem.ticketNo}",
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                if (kotSetting.isKotServerNameDisplay == "1" || kotSetting.isKotServerNameDisplay == "2") {
                    val storedEmpList: List<EmpList> =
                        MyPrefs().getList(MyPrefs.EMP_LIST, EmpList::class.java)!!
                    val matchingEmployee =
                        storedEmpList.find { it.employeeId == orderDetailsItem.employeeId }
                    val empName = matchingEmployee?.empName ?: "Employee Not Found"

                    withLine(
                        StringLine(
                            "Server: ${
                                if (kotSetting.isKotServerNameDisplay == "1") empName.substringBefore(
                                    " "
                                ) else empName
                            }",
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_MEDIUM,
                                textStyle = TextStyle(bold = true)
                            )
                        )
                    )
                }
                addDashLine()
                if (kotSetting.isDisplayInvoiceNo == "1" && !orderDetailsItem.invoiceNo.isNullOrEmpty()) {
                    withLine(
                        StringLine(
                            "${orderDetailsItem.invoiceNo}",
                            StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                        )
                    )
                    withFeedLine(FeedLine())
                }

                withLine(
                    StringLineKeyValue(
                        text1 = "From : ",
                        styleLine1 = StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = false)
                        ),
                        text2 = oldTable,
                        styleLine2 = StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = true)
                        )
                    )
                )
                withLine(
                    StringLineKeyValue(
                        text1 = "To : ",
                        styleLine1 = StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = false)
                        ),
                        text2 = newTable,
                        styleLine2 = StyleLine(
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            textStyle = TextStyle(bold = true)
                        )
                    )
                )
                addDashLine()
                val footerLines =
                    buildKeyValueWrappedLines(date, version, totalTextLengthRemaining)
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
                withFeedLine(FeedLine())
                withFeedCutLine(FeedCutLine())
            } catch (e: Exception) {
                Logger.e(tag = "buildOrderTypeChangeTicketData", msg = e.localizedMessage.toString())
            }
        }.build()
    }
}