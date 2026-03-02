package com.slatex.pos.printer

import android.annotation.SuppressLint
import com.slatex.pos.BuildConfig
import com.slatex.pos.printer.KotTicketBuilder.addCustomerInfo
import com.slatex.pos.printer.TicketBuilder.addDashLine
import com.slatex.pos.printer.TicketBuilder.buildKeyValueWrappedLines
import com.slatex.pos.printer.TicketBuilder.printColumnLine
import com.slatex.pos.printer.model.ColumnType
import com.slatex.pos.printer.model.ItemLine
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
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.ORDER_COLLECTION_TIME
import com.slatex.pos.core.utils.DateUtil.TIME_FORMAT
import com.slatex.pos.core.utils.DateUtil.utcToLocal
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util.convertAmountToWords
import com.slatex.pos.core.utils.extensions.roundOffString
import com.slatex.pos.core.utils.extensions.toRoundOff3
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.gift_card.IssueGiftCardModel
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderTaxesItem
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.domain.dto.response.sync.InvoiceSetting
import com.slatex.pos.domain.dto.response.sync.KotSetting
import com.slatex.pos.domain.dto.response.sync.TableList
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData

object InvoiceTicketBuilder {

    @SuppressLint("DefaultLocale")
    fun buildTicketData(
        printerExtraData: PrinterExtraData,
        orderDetailsItem: AllOrderData,
        branchDetail: BranchDetail,
        orderType: String,
        isCombineSeat: Boolean = true,
        seatNo: String? = null
    ): TicketData {
        //isCombineSeat : is for print each seat in single print
        //seatNo : is for print each seat in single print

        return TicketData.TicketDataBuilder().apply {
            try {
                val myPrefs = MyPrefs()
                val currency = myPrefs[MyPrefs.CURRENCY_SYMBOL, ""]
                //region Header
                setPrinterData(printerExtraData)
                val invoiceSetting = myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)!!
                val items = orderDetailsItem.orderItems.filter { it.isVoidItem != 2 }
                if ((orderDetailsItem.invoicePrintCount ?: 0) >= 1) {
                    withLine(
                        StringLine(
                            "*** Re Print ***",
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_MEDIUM,
                                textStyle = TextStyle(bold = true)
                            )
                        )
                    )
                }

                if (invoiceSetting.ticketNoShow == "1" || invoiceSetting.ticketNoShow == "2") {
                    withLine(
                        StringLine(
                            "Ticket No: ${orderDetailsItem.ticketNo}",
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_MEDIUM,
                                textStyle = TextStyle(bold = true)
                            )
                        )
                    )
                    withFeedLine(FeedLine())
                }


                if (invoiceSetting.restaurantShow == "1" || invoiceSetting.restaurantShow == "2") {
                    val alignment =
                        if (invoiceSetting.restaurantAlignment == "1") AlignStyle.LEFT else AlignStyle.CENTER
                    val restaurantName = (myPrefs[MyPrefs.RESTAURANT_NAME, ""])
                    withLine(
                        StringLine(
                            restaurantName,
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_MEDIUM,
                                textStyle = TextStyle(bold = invoiceSetting.restaurantShow == "2"),
                                alignStyle = alignment
                            )
                        )
                    )

                }
                if (invoiceSetting.branchShow == "1" || invoiceSetting.branchShow == "2") {
                    val alignment =
                        if (invoiceSetting.branchAlignment == "1") AlignStyle.LEFT else AlignStyle.CENTER
                    val branchName = (myPrefs[MyPrefs.BRANCH_NAME, ""])
                    withLine(
                        StringLine(
                            "$branchName",
                            StyleLine(
                                fontSize = FontSize.FONT_SIZE_MEDIUM,
                                textStyle = TextStyle(bold = invoiceSetting.restaurantShow == "2"),
                                alignStyle = alignment
                            )
                        )
                    )
                }

                if (invoiceSetting.addressShow == "1" || invoiceSetting.addressShow == "2") {
                    val alignment =
                        if (invoiceSetting.addressAlignment == "1") AlignStyle.LEFT else AlignStyle.CENTER
                    val isBold = invoiceSetting.addressShow == "2"

                    val addressMap = mapOf(
                        "1" to (branchDetail.street1 ?: "").trim(),
                        "2" to (branchDetail.street2 ?: "").trim(),
                        "3" to (branchDetail.landmark ?: "").trim(),
                        "4" to (branchDetail.city ?: "").trim(),
                        "5" to (branchDetail.state ?: "").trim(),
                        "6" to (branchDetail.country ?: "").trim(),
                        "7" to (branchDetail.zipcode ?: "").trim()
                    )
                    Logger.i("Address Map : $addressMap")

                    // Show each part of address in new line according to addressDetail order
                    invoiceSetting.addressDetail
                        ?.split(",")
                        ?.map { it.trim() }
                        ?.filter { key -> addressMap[key]?.isNotEmpty() == true }
                        ?.forEach { key ->
                            val addressPart = addressMap[key]!!
                            withLine(
                                StringLine(
                                    addressPart,
                                    StyleLine(
                                        fontSize = FontSize.FONT_SIZE_SMALL,
                                        textStyle = TextStyle(bold = isBold),
                                        alignStyle = alignment
                                    )
                                )
                            )
                        }
                }

                addInfoLine(
                    label = "",
                    value = branchDetail.branchContactNumbers.toString(),
                    showFlag = invoiceSetting.mobileNoShow.toString(),
                    alignmentFlag = invoiceSetting.mobileNoAlignment.toString(),
                    withLine = ::withLine
                )

                addInfoLine(
                    label = "",
                    value = branchDetail.branchEmailAddress.toString(),
                    showFlag = invoiceSetting.emailShow.toString(),
                    alignmentFlag = invoiceSetting.emailAlignment.toString(),
                    withLine = ::withLine
                )

                addInfoLine(
                    label = "",
                    value = branchDetail.branchWebsite.toString(),
                    showFlag = invoiceSetting.websiteShow.toString(),
                    alignmentFlag = invoiceSetting.websiteAlignment.toString(),
                    withLine = ::withLine
                )
                addInfoLine(
                    label = "Service Tax No",
                    value = branchDetail.serviceTaxNumber.toString(),
                    showFlag = invoiceSetting.serviceTaxNoShow.toString(),
                    alignmentFlag = invoiceSetting.serviceTaxNoAlignment.toString(),
                    withLine = ::withLine
                )
                addInfoLine(
                    label = "VAT No",
                    value = branchDetail.vatNumber.toString(),
                    showFlag = invoiceSetting.vatNoShow.toString(),
                    alignmentFlag = invoiceSetting.vatNoAlignment.toString(),
                    withLine = ::withLine
                )
                addInfoLine(
                    label = "GST No",
                    value = branchDetail.gstNumber.toString(),
                    showFlag = invoiceSetting.gstNoShow.toString(),
                    alignmentFlag = invoiceSetting.gstNoAlignment.toString(),
                    withLine = ::withLine
                )
                //CustomerInfo
                if (invoiceSetting.isCustomerInfoDisplay == "1") {
                    if (!orderDetailsItem.userName.isNullOrEmpty() || !orderDetailsItem.phoneNumber.isNullOrEmpty()) {
                        addDashLine()
                        addCustomerInfo(orderDetailsItem)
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

                if (invoiceSetting.isInvoiceServerNameDisplay == "1" || invoiceSetting.isInvoiceServerNameDisplay == "2") {
                    val storedEmpList: List<EmpList> =
                        myPrefs.getList(MyPrefs.EMP_LIST, EmpList::class.java)!!
                    val matchingEmployee =
                        storedEmpList.find { it.employeeId == orderDetailsItem.employeeId }
                    val empName = matchingEmployee?.empName ?: ""
                    if (empName.isNotEmpty()) {
                        withLine(
                            StringLine(
                                "SERVER NAME : ${
                                    if (invoiceSetting.isInvoiceServerNameDisplay == "1") empName.substringBefore(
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
                }

                addDashLine()
                if (invoiceSetting.invoiceTitle != null) {
                    withLine(StringLine(invoiceSetting.invoiceTitle, StyleLine()))
                }
                addInfoLine(
                    label = "INVOICE NO",
                    value = orderDetailsItem.invoiceNo.toString(),
                    showFlag = invoiceSetting.invoiceNoShow.toString(),
                    alignmentFlag = invoiceSetting.invoiceNoAlignment.toString(),
                    withLine = ::withLine,
                    fontSize = FontSize.FONT_SIZE_MEDIUM
                )
                if (orderDetailsItem.orderItems[0].kotNumberId != null) {
                    val kotNumbers = orderDetailsItem.orderItems
                        .map { it.kotNumberId.toString() }
                        .toSet()
                        .joinToString(",")
                    addInfoLine(
                        label = "KOT No",
                        value = kotNumbers,
                        showFlag = invoiceSetting.kotIdsShow.toString(),
                        alignmentFlag = "1",
                        withLine = ::withLine,
                        fontSize = FontSize.FONT_SIZE_SMALL
                    )
                }
                val currentDate = DateUtil.currentDateTime(
                    myPrefs[MyPrefs.androidDisplayDate, ""]
                )

                var orderDateTimeFormated: String? = null
                orderDetailsItem.orderDateTime.let {
                    orderDateTimeFormated = it!!.utcToLocal()
//                orderDateTimeFormated = orderDateFormatedDate.split(" ")[0] // Get only the date part
                }
                addInfoLine(
                    label = "Invoice Date",
                    value = orderDateTimeFormated.toString(),
                    showFlag = invoiceSetting.invoiceDateShow.toString(),
                    alignmentFlag = invoiceSetting.invoiceDateAlignment.toString(),
                    withLine = ::withLine,
                    fontSize = FontSize.FONT_SIZE_SMALL
                )
                addInfoLine(
                    label = "Start Time",
                    value = orderDateTimeFormated.toString(),
                    showFlag = invoiceSetting.orderStartDateShow.toString(),
                    alignmentFlag = invoiceSetting.orderStartDateAlignment.toString(),
                    withLine = ::withLine,
                    fontSize = FontSize.FONT_SIZE_SMALL
                )

                if (!orderDetailsItem.orderCollectionDatetime.isNullOrEmpty()) {
                    val dateApi = myPrefs[MyPrefs.androidDisplayDate, ""].split(" ")[0]
                    val date = DateUtil.changeFormat(
                        orderDetailsItem.orderCollectionDatetime,
                        ORDER_COLLECTION_TIME,
                        "$dateApi $TIME_FORMAT"
                    )
                    addInfoLine(
                        label = "Collection Time",
                        value = date,
                        showFlag = "2",
                        alignmentFlag = "2",
                        withLine = ::withLine,
                        fontSize = FontSize.FONT_SIZE_SMALL
                    )
                }
                addDashLine()
                //endregion
                var qtyGravity = when {
                    invoiceSetting.priceShow == "1" && invoiceSetting.orderedItems == "1" -> 1

                    invoiceSetting.priceShow == "1" && invoiceSetting.orderedItems == "0" -> 0

                    invoiceSetting.priceShow == "0" && invoiceSetting.orderedItems == "1" -> 1

                    invoiceSetting.priceShow == "0" && invoiceSetting.orderedItems == "0" -> 0

                    else -> 0
                }
                val columns = when {
                    invoiceSetting.priceShow == "1" && invoiceSetting.orderedItems == "1" -> {
                        listOf(ColumnType.NAME, ColumnType.QTY, ColumnType.PRICE, ColumnType.AMOUNT)
                    }

                    invoiceSetting.priceShow == "1" && invoiceSetting.orderedItems == "0" -> {
                        listOf(ColumnType.QTY, ColumnType.NAME, ColumnType.PRICE, ColumnType.AMOUNT)
                    }

                    invoiceSetting.priceShow == "0" && invoiceSetting.orderedItems == "1" -> {
                        listOf(ColumnType.NAME, ColumnType.QTY, ColumnType.AMOUNT)
                    }

                    invoiceSetting.priceShow == "0" && invoiceSetting.orderedItems == "0" -> {
                        listOf(ColumnType.QTY, ColumnType.NAME, ColumnType.AMOUNT)
                    }

                    else -> {
                        listOf(ColumnType.QTY, ColumnType.NAME, ColumnType.PRICE, ColumnType.AMOUNT)
                    }
                }
                val header = ItemLine(
                    name = "Item Name",
                    qty = "Qty",
                    price = "Price($currency)",
                    amount = "Amt($currency)"
                )
                val fixedWidths =
                    mapOf(ColumnType.PRICE to 8, ColumnType.AMOUNT to 8, ColumnType.QTY to 3)
                printColumnLine(
                    itemLine = header,
                    columns = columns,
                    fixedWidths = fixedWidths,
                    totalWidth = totalTextLengthRemaining,
                    withLine = ::withLine,
                    qtyGravity = qtyGravity,
                    priceAmountGravity = false,
                    boldText = true
                )
                addDashLine()

//                if (branchDetail.isSeatInvoice == "1") {
                if (isCombineSeat && seatNo == null) {
                    items.groupBy { (it.guest ?: "0").toInt() }
                        .toSortedMap() // <--- Add this to sort by key
                        .let { list ->
                            if (list.isNotEmpty()) {
                                if (list.size > 1) {
                                    list.forEach { seatWiseItems ->
                                        withLine(
                                            StringLine(
                                                "** Seat:${seatWiseItems.key} **",
                                                StyleLine(textStyle = TextStyle(bold = true))
                                            )
                                        )
                                        var subTotalAmount = 0.00
                                        var discountKey = getOrderDiscountKey(orderDetailsItem)
                                        var discountAmount = 0.00
                                        val singleKotAllItemsTaxes = mutableListOf<OrderTaxesItem>()
                                        var packagingAmount = 0.00
                                        var deliveryAmount = 0.00
                                        singleKotAllItemsTaxes.clear()
                                        singleKotAllItemsTaxes.addAll(
                                            getTaxesForItems(
                                                seatWiseItems.value,
                                                orderDetailsItem.orderTaxes
                                            )
                                        )

                                        seatWiseItems.value.forEach { data ->
                                            subTotalAmount =
                                                subTotalAmount + (if (data.isVoidItem == 1 || data.isComplementary == 1) 0.00 else (data.totalItemPrice
                                                    ?: 0.00))

                                            discountAmount =
                                                discountAmount + (data.orderDiscount ?: 0.00)

                                            packagingAmount =
                                                packagingAmount + (data.orderPackaging ?: 0.00)
                                            deliveryAmount =
                                                deliveryAmount + (data.orderDelivery ?: 0.00)
                                            printItemWithExtras(
                                                item = data,
                                                columns = columns,
                                                totalWidth = totalTextLengthRemaining,
                                                fixedWidths = fixedWidths,
                                                ticketDataBuilder = this
                                            )
                                        }
                                        val totalsColumnForSeat =
                                            listOf(
                                                ColumnType.QTY,
                                                ColumnType.NAME,
                                                ColumnType.AMOUNT
                                            )
                                        val fixedWidths =
                                            mapOf(ColumnType.QTY to 3, ColumnType.AMOUNT to 8)
                                        val listToPrintLines = mutableListOf<ItemLine>()
                                        listToPrintLines.add(
                                            ItemLine(
                                                qty = "",
                                                name = "SUBTOTAL",
                                                amount = subTotalAmount.roundOffString()
                                            )
                                        )
                                        if (discountKey.isNotEmpty() && discountAmount > 0.0) {
                                            listToPrintLines.add(
                                                ItemLine(
                                                    qty = "",
                                                    name = discountKey,
                                                    amount = discountAmount.roundOffString()
                                                )
                                            )
                                        }
                                        if (packagingAmount > 0.00) {
                                            listToPrintLines.add(
                                                ItemLine(
                                                    qty = "",
                                                    name = "Packaging",
                                                    amount = packagingAmount.roundOffString()
                                                )
                                            )
                                        }
                                        if (deliveryAmount > 0.00) {
                                            listToPrintLines.add(
                                                ItemLine(
                                                    qty = "",
                                                    name = "Delivery",
                                                    amount = deliveryAmount.roundOffString()
                                                )
                                            )
                                        }
                                        if (singleKotAllItemsTaxes.isNotEmpty()) {
                                            val groupTaxMap =
                                                singleKotAllItemsTaxes.sortedBy { it.sequence }
                                                    .groupBy { it.groupTaxId }
                                            groupTaxMap.forEach { (_, taxItems) ->
                                                val gratuity = taxItems.firstOrNull {
                                                    it.taxName.equals(
                                                        "Gratuity",
                                                        ignoreCase = true
                                                    )
                                                }
                                                val totalTax =
                                                    taxItems.sumOf { (it.taxAmount ?: 0.00) }

                                                gratuity?.let {
                                                    if ((gratuity.taxAmount ?: 0.00) > 0.00) {
                                                        listToPrintLines.add(
                                                            ItemLine(
                                                                qty = "",
                                                                name = (gratuity.taxName ?: ""),
                                                                amount = (totalTax
                                                                    ?: 0.00).roundOffString()
                                                            )
                                                        )
                                                    }
                                                }
                                                val others = taxItems.filter {
                                                    !it.taxName.equals(
                                                        "Gratuity",
                                                        ignoreCase = true
                                                    )
                                                }.sortedBy { it.sequence }
                                                if (others.isNotEmpty()) {
                                                    var taxName = others.first().taxName ?: ""
                                                    var taxAmount =
                                                        others.sumOf {
                                                            (it.taxAmount ?: 0.00) + it.dependentAmt
                                                        }
                                                    Logger.i(
                                                        "" +
                                                                " $taxName ===== Amount : ${taxAmount.roundOffString()}"
                                                    )
                                                    if (taxAmount > 0.00) {
                                                        listToPrintLines.add(
                                                            ItemLine(
                                                                qty = "",
                                                                name = taxName,
                                                                amount = taxAmount.roundOffString()
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                            singleKotAllItemsTaxes.clear()
                                        }

                                        withFeedLine(FeedLine())
                                        listToPrintLines.forEach {
                                            printColumnLine(
                                                itemLine = it,
                                                columns = totalsColumnForSeat,
                                                fixedWidths = fixedWidths,
                                                totalWidth = totalTextLengthRemaining,
                                                withLine = ::withLine,
                                                qtyGravity = 0,
                                                priceAmountGravity = false,
                                                boldText = true
                                            )
                                        }
                                        val orderTaxes = getTaxesForItems(
                                            seatWiseItems.value,
                                            orderDetailsItem.orderTaxes
                                        ).toMutableList()
                                        val totalTax = orderTaxes.sumOf {
                                            (it.taxAmount ?: 0.0) + it.dependentAmt
                                        }
                                        val totalSeatWiseBill =
                                            subTotalAmount - discountAmount + totalTax + packagingAmount + deliveryAmount
                                        Logger.i("seat total $seatNo --> $subTotalAmount --> $discountAmount --> $totalTax --> $packagingAmount --> $deliveryAmount")
                                        withLine(
                                            StringLine(
                                                "TOTAL : ${
                                                    String.format(
                                                        "%s%.2f",
                                                        currency,
                                                        totalSeatWiseBill
                                                    )
                                                }",
                                                StyleLine(textStyle = TextStyle(bold = true))
                                            )
                                        )
                                        withFeedLine(FeedLine())
                                    }
                                } else {
                                    val seatNo = list.firstNotNullOf { it.key }
                                    withLine(
                                        StringLine(
                                            "** Seat:$seatNo **",
                                            StyleLine(textStyle = TextStyle(bold = true))
                                        )
                                    )
                                    items.forEach { item ->
                                        printItemWithExtras(
                                            item = item,
                                            columns = columns,
                                            totalWidth = totalTextLengthRemaining,
                                            fixedWidths = fixedWidths,
                                            ticketDataBuilder = this
                                        )
                                    }
                                }
                            }
                        }
                } else {
                    seatNo.takeIf { !it.isNullOrEmpty() }?.let {
                        withLine(
                            StringLine(
                                "** Seat:${it} **",
                                StyleLine(textStyle = TextStyle(bold = true))
                            )
                        )
                    }

                    items.forEach { item ->
                        printItemWithExtras(
                            item = item,
                            columns = columns,
                            totalWidth = totalTextLengthRemaining,
                            fixedWidths = fixedWidths,
                            ticketDataBuilder = this
                        )
                    }
                }
                addDashLine()
                val totalsColumn = listOf(ColumnType.NAME, ColumnType.QTY, ColumnType.AMOUNT)

                val subTotalItemLine = ItemLine(
                    name = "SUBTOTAL",
                    qty = ":",
                    price = "",
                    amount = String.format(
                        "%s%.2f",
                        currency,
                        orderDetailsItem.subTotalBill
                    )
                )
                printTotals(
                    itemLine = subTotalItemLine,
                    columns = totalsColumn,
                    totalWidth = totalTextLengthRemaining,
                    withLine = ::withLine
                )
                val discountsList = getOrderDiscountsKeyValue(orderDetailsItem)
                discountsList.forEach {
                    val discountLine = ItemLine(
                        name = it.first,
                        qty = ":",
                        price = "",
                        amount = "$currency${it.second.roundOffString()}"
                    )
                    printTotals(
                        itemLine = discountLine,
                        columns = totalsColumn,
                        totalWidth = totalTextLengthRemaining,
                        withLine = ::withLine
                    )
                }

                val groupTax = groupPreTaxesToShow(orderDetailsItem)
                val printKeyValueTaxes = groupTax.getOrderTaxesToPrint(orderDetailsItem)
                printKeyValueTaxes.forEach {
                    printTotals(
                        itemLine = ItemLine(
                            name = it.first,
                            qty = ":",
                            price = "",
                            amount = it.second
                        ),

                        columns = totalsColumn,
                        totalWidth = totalTextLengthRemaining,
                        withLine = ::withLine

                    )
                }
                withFeedLine(FeedLine())
                Logger.i("seat total $seatNo --> ${orderDetailsItem.totalBill}")
                withLine(
                    StringLine(
                        "TOTAL   : ${
                            String.format(
                                "%s%.2f",
                                currency,
                                orderDetailsItem.totalBill
                            )
                        }",
                        StyleLine(
                            textStyle = TextStyle(bold = true),
                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                            alignStyle = AlignStyle.LEFT
                        )
                    )
                )
                if (orderDetailsItem.orderPaymentDetails.isNotEmpty()) {
                    val paymentTransactionList: List<OrderPaymentDetailsItem> =
                        if (!seatNo.isNullOrEmpty()) {
                            orderDetailsItem.orderPaymentDetails.filter { it.guest == seatNo && it.transactionType != "3" }
                        } else {
                            orderDetailsItem.orderPaymentDetails.filter { it.transactionType != "3" }
                        }

                    val (totalTips, totalDeletedTips) = paymentTransactionList.fold(0.0 to 0.0) { acc, item ->
                        val tips = item.tipsAmount ?: 0.0
                        when (item.transactionType) {
                            "0" -> acc.copy(first = acc.first + tips)   // add to totalTips
                            "2", "1" -> acc.copy(second = acc.second + tips) // add to totalDeletedTips
                            else -> acc
                        }
                    }

                    val finalTotalTip = (totalTips - totalDeletedTips)
                    if (finalTotalTip > 0.0) {
                        withLine(
                            StringLine(
                                "TIPS    : $currency${finalTotalTip.roundOffString()}",
                                StyleLine(
                                    textStyle = TextStyle(bold = true),
                                    fontSize = FontSize.FONT_SIZE_MEDIUM,
                                    alignStyle = AlignStyle.LEFT
                                )
                            )
                        )
                    }

                }
                withFeedLine(FeedLine())
                addInfoLine(
                    label = "",
                    value = "(" + convertAmountToWords(orderDetailsItem.totalBill!!.roundOffString()) + ")",
                    showFlag = invoiceSetting.amontInWordShow.toString(),
                    alignmentFlag = "1",
                    withLine = ::withLine,
                    fontSize = FontSize.FONT_SIZE_SMALL
                )
                addDashLine()
                val orderStatus =
                    if (orderDetailsItem.paymentStatus == PaymentStatus.COMPLETED.value || orderDetailsItem.paymentStatus == PaymentStatus.REFUNDED.value) {
                        "STATUS : PAID"
                    } else if (!seatNo.isNullOrEmpty()) {
                        val seatSplitPaymentList =
                            orderDetailsItem.splitOptionPayments.filter { x ->
                                (x.seatItemId ?: 0) == seatNo.toInt()
                            }
                        if (seatSplitPaymentList.isNotEmpty() && seatSplitPaymentList.all { it.availableAmount == 0.0 }) {
                            "STATUS : PAID"
                        } else if (seatSplitPaymentList.isNotEmpty() && seatSplitPaymentList.any { it.receivedAmount != 0.0 }) {
                            "STATUS : PARTIAL PAID"
                        } else {
                            "STATUS : UNPAID"
                        }
                    } else if (orderDetailsItem.paymentStatus == PaymentStatus.PARTIALLY_PAID.value && orderDetailsItem.orderPaymentDetails.filter { it.transactionType != "3" }
                            .isNotEmpty()) {
                        "STATUS : PARTIAL PAID"
                    } else {
                        "STATUS : UNPAID"
                    }
                withLine(
                    StringLine(
                        orderStatus,
                        StyleLine(textStyle = TextStyle(bold = true))
                    )
                )

                if (orderDetailsItem.orderPaymentDetails.isNotEmpty()) {
                    val transactionsColumns =
                        listOf(ColumnType.QTY, ColumnType.NAME, ColumnType.AMOUNT, ColumnType.PRICE)
                    val transactionsHeader = ItemLine(
                        name = "Mode",
                        qty = "Seat",
                        price = "Tip($currency)",
                        amount = "Amt($currency)"
                    )
                    val transactionsFixedWidths =
                        mapOf(ColumnType.QTY to 4, ColumnType.PRICE to 8, ColumnType.AMOUNT to 8)


                    val paymentTransactionList: List<OrderPaymentDetailsItem> =
                        if (!seatNo.isNullOrEmpty()) {
                            orderDetailsItem.orderPaymentDetails.filter { it.guest == seatNo && it.transactionType != "3" }
                        } else {
                            orderDetailsItem.orderPaymentDetails.filter { it.transactionType != "3" }
                        }

                    if (paymentTransactionList.isNotEmpty()) {
                        if (invoiceSetting.isDisplayTransactionSummary == "1") {
                            addDashLine()
                            printColumnLine(
                                itemLine = transactionsHeader,
                                columns = transactionsColumns,
                                fixedWidths = transactionsFixedWidths,
                                totalWidth = totalTextLengthRemaining,
                                withLine = ::withLine,
                                qtyGravity = qtyGravity,
                                priceAmountGravity = false,
                                boldText = true
                            )
                            addDashLine()
                            paymentTransactionList.forEach {
                                val itemLine = ItemLine(
                                    name = (it.paymentMode ?: "") + when (it.transactionType
                                        ?: "") {
                                        "0" -> "(PAID)"
                                        "1" -> "(REFUNDED)"
                                        "2" -> "(DELETED)"
                                        else -> "(COD)"
                                    },
                                    qty = (it.guest ?: ""),
                                    price = (it.tipsAmount ?: 0.00).roundOffString(),
                                    amount = (it.amount ?: 0.00).roundOffString()
                                )

                                // Print the main item line using printColumnLine for wrapping & formatting
                                printColumnLine(
                                    itemLine = itemLine,
                                    columns = transactionsColumns,
                                    fixedWidths = transactionsFixedWidths,
                                    totalWidth = totalTextLengthRemaining,
                                    withLine = ::withLine,
                                    boldText = false,
                                    qtyGravity = qtyGravity,
                                    priceAmountGravity = false
                                )
                            }
                        }
                    }
                }

                if (invoiceSetting.footerMessageShow == "1" && invoiceSetting.footerMessageShow == "1") {
                    addDashLine()
                }
                addInfoLine(
                    label = "",
                    value = "${invoiceSetting.footerMessage}",
                    showFlag = invoiceSetting.footerMessageShow.toString(),
                    alignmentFlag = invoiceSetting.footerMessageAlignment.toString(),
                    withLine = ::withLine,
                    fontSize = FontSize.FONT_SIZE_SMALL
                )
                //CustomerInfo
                if (invoiceSetting.isCustomerInfoDisplay == "2") {
                    if (!orderDetailsItem.userName.isNullOrEmpty() || !orderDetailsItem.phoneNumber.isNullOrEmpty()) {
                        addDashLine()
                        addCustomerInfo(orderDetailsItem)
                    }

                }

//                withLine(
//                    StringLine(
//                        "https://www.google.com",
//                        StyleLine(textStyle = TextStyle(bold = true), isForQr = true)
//                    )
//                )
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
                Logger.e(tag = "InvoiceTicketBuilder", msg = e.localizedMessage.toString())
            }
        }.build()
    }

    fun addInfoLine(
        label: String,
        value: String,
        showFlag: String,
        alignmentFlag: String,
        withLine: (StringLine) -> Unit,
        fontSize: FontSize = FontSize.FONT_SIZE_SMALL
    ) {
        if (showFlag == "1" || showFlag == "2") {
            val alignment = if (alignmentFlag == "1") AlignStyle.LEFT else AlignStyle.CENTER
            val isBold = showFlag == "2"
            val text = if (label.isEmpty()) value else "$label: $value"

            withLine(
                StringLine(
                    text,
                    StyleLine(
                        fontSize = fontSize,
                        textStyle = TextStyle(bold = isBold),
                        alignStyle = alignment
                    )
                )
            )
        }
    }

    fun formatExtraLine(
        text: String,
        columns: List<ColumnType>,
        totalWidth: Int,
//        indentSymbol: String = "└ "
        indentSymbol: String = ""
    ): List<String> {
        val fixedWidths = mapOf(
            ColumnType.PRICE to 8,
            ColumnType.AMOUNT to 8,
            ColumnType.QTY to 3
        )

        val spacingBetweenCols = 1
        val spaceCount = columns.size - 1

        // Space before NAME column
        var prefixLength = 0
        for (column in columns) {
            if (column == ColumnType.NAME) break
            prefixLength += (fixedWidths[column] ?: 0) + spacingBetweenCols
        }

        val usedWidth = columns.sumOf { fixedWidths[it] ?: 0 }
        val nameWidth = totalWidth - usedWidth - spaceCount
        val wrapWidth = nameWidth - indentSymbol.length
        val baseIndent = " ".repeat(prefixLength)

        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var line = StringBuilder()

        for (word in words) {
            if ((line.length + word.length + if (line.isEmpty()) 0 else 1) <= wrapWidth) {
                if (line.isNotEmpty()) line.append(" ")
                line.append(word)
            } else {
                val fullLine = if (lines.isEmpty()) {
                    baseIndent + indentSymbol + line.toString()
                } else {
                    baseIndent + " ".repeat(indentSymbol.length) + line.toString()
                }
                lines.add(fullLine)
                line = StringBuilder(word)
            }
        }

        if (line.isNotEmpty()) {
            val fullLine = if (lines.isEmpty()) {
                baseIndent + indentSymbol + line.toString()
            } else {
                baseIndent + " ".repeat(indentSymbol.length) + line.toString()
            }
            lines.add(fullLine)
        }

        return lines
    }

    fun printItemWithExtras(
        item: OrderItemsItem,
        columns: List<ColumnType>,
        totalWidth: Int,
        fixedWidths: Map<ColumnType, Int>,
        isKot: Boolean = false,
        itemFontSize: FontSize = FontSize.FONT_SIZE_SMALL,
        qtyGravity: Int = 0, // 0 - Left, 1 - Center And 2 - Right
        priceAmountGravity: Boolean = false, // true - Left And false - Right
        ticketDataBuilder: TicketData.TicketDataBuilder
    ) {
        val myPrefs = MyPrefs()
        val currency = myPrefs[MyPrefs.CURRENCY_SYMBOL, ""]
        val totalPrice =
            if (item.isVoidItem == 1 || item.isComplementary == 1) 0.00 else item.totalItemPrice
        val weightType = when (item.itemWeightType?.toIntOrNull()) {
            1 -> "KG"
            2 -> "LB"
            else -> null
        }
        val itemLine = ItemLine(
            name = (item.name ?: "") + if (item.isVoidItem == 1) " (VOID)" else "",
            qty = if (!weightType.isNullOrEmpty()) "#" else item.quantity.toString(),
            price = if (weightType.isNullOrEmpty()) (item.perItemTotalPrice
                ?: 0.00).roundOffString() else (item.itemWeightPrice ?: 0.00).roundOffString(),
            amount = (totalPrice ?: 0.00).roundOffString()
        )

        // Print the main item line using printColumnLine for wrapping & formatting
        printColumnLine(
            itemLine = itemLine,
            columns = columns,
            fixedWidths = fixedWidths,
            totalWidth = totalWidth,
            withLine = {
                ticketDataBuilder.withLine(
                    it.copy(styleLine = it.styleLine.copy(fontSize = itemFontSize))
                )
            },
            boldText = false,
            qtyGravity = qtyGravity,
            priceAmountGravity = priceAmountGravity
        )

        val spacingBetweenCols = 1
        val prefixLength = columns.takeWhile { it != ColumnType.NAME }
            .sumOf { (fixedWidths[it] ?: 0) + spacingBetweenCols }

        //Print Weight, if any
        weightType?.let {
            val weightText = "(${(item.weight ?: 0.00).toRoundOff3()} $it)"
            val weightLines = formatExtraLine(weightText, columns, totalWidth)
            weightLines.forEach { line ->
                ticketDataBuilder.withLine(
                    StringLine(
                        line,
                        StyleLine(
                            alignStyle = AlignStyle.LEFT,
                            fontSize = itemFontSize
                        )
                    )
                )
            }
        }

        // Print Discount, if any
        if (item.discountAmountOrPercent > 0 && !isKot) {
            val discount =
                if (item.discountAmountOrPercent == 1) "($currency${(item.discountValue ?: 00.0).roundOffString()})" else "(%${(item.discountValue ?: 00.0).roundOffString()})"
            val discountLines = formatExtraLine(discount, columns, totalWidth)
            discountLines.forEach { line ->
                ticketDataBuilder.withLine(
                    StringLine(
                        line,
                        StyleLine(
                            alignStyle = AlignStyle.LEFT,
                            fontSize = itemFontSize
                        )
                    )
                )
            }
        }

        // Print extra ingredients
        // 0= Show, 1=Hide, 2=Show Name In Bold, 3=Show Modifiers Item Only
        val modifierShowType =
            if (!isKot) {
                (myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)?.modifiersShow)?.toIntOrNull()
            } else {
                (myPrefs.getObject<KotSetting>(MyPrefs.KOT_SETTING)?.isKotStepnameDisplay)?.toIntOrNull()
            }
        val isNeedToAddKotSpace =
            myPrefs.getObject<KotSetting>(MyPrefs.KOT_SETTING)?.isKotLineBetweenStepName ?: "0"


        if (!item.orderItemsStep.isNullOrEmpty()) {
//            val nameWidth = totalWidth - fixedWidths.entries.sumOf { it.value } - (columns.size - 1)
            val spaceCount = columns.size - 1
            val nameWidth = totalWidth - columns
                .filter { it != ColumnType.NAME }
                .sumOf { fixedWidths[it] ?: 0 } - spaceCount

            if (!isKot) {
                //region Invoice
                when (modifierShowType) {
                    0, 2 -> {
                        // Print extra ingredients
                        val groupedData =
                            item.orderItemsStep.groupBy { it.stepId to it.childStepId }
                                .map { (step, items) ->
                                    val combinedName =
                                        if (items.all {
                                                (it.extraIngredientName ?: "").isNotEmpty()
                                            }) {
                                            items.sortedBy { it.extraIngredientName }
                                                .joinToString(", ") { it ->
                                                    (it.extraIngredientName.takeIf { x -> !x.isNullOrEmpty() }
                                                        ?: it.extraIngredientParentName) + if ((it.quantity
                                                            ?: 0) > 1
                                                    ) "(X${it.quantity})" else ""
                                                }

                                        } else ""
                                    val combinedParentName =
                                        items.sortedBy { it.extraIngredientName }
                                            .joinToString(", ") { item ->
//                                                item.extraIngredientParentName ?: ""
                                                (item.extraIngredientParentName.takeIf { x -> !x.isNullOrEmpty() }
                                                    ?: item.extraIngredientParentName) + if ((item.quantity
                                                        ?: 0) > 1
                                                ) "(X${item.quantity})" else ""
                                            }
                                    items.first().copy(
                                        extraIngredientName = combinedName,
                                        extraIngredientParentName = combinedParentName
                                    )
                                }
                        groupedData.sortedBy { it.sequence ?: 0 }
                            .forEach { stepItem ->
                                val displayName =
                                    stepItem.childStepName!!.ifEmpty { stepItem.stepName }
                                val ingredientText =
                                    stepItem.extraIngredientName!!.ifEmpty { stepItem.extraIngredientParentName }
                                        ?: ""

                                printExtraIngredientBlock(
                                    displayName = "$displayName",
                                    extraIngredientName = ingredientText,
                                    prefixLength = prefixLength,
                                    nameWidth = nameWidth,
                                    ticketDataBuilder = ticketDataBuilder,
                                    indentSymbol = " ",
                                    modifierShowType = modifierShowType,
                                    fontSize = itemFontSize
                                )
                            }

                    }

                    3 -> {
                        val spaceCount = columns.size - 1
                        val nameWidth = totalWidth - columns
                            .filter { it != ColumnType.NAME }
                            .sumOf { fixedWidths[it] ?: 0 } - spaceCount

                        //region CommaSeparated
                        item.orderItemsStep.takeUnless { it.isEmpty() }?.let { items ->
                            val combinedNameList: List<String> = items
                                .sortedBy { it.extraIngredientName.orEmpty() }
                                .map {
                                    val name =
                                        it.extraIngredientName.takeUnless { name -> name.isNullOrEmpty() }
                                            ?: it.extraIngredientParentName
                                    val quantity = it.quantity ?: 0
                                    val suffix = if (quantity > 1) "(X$quantity)" else ""
                                    "$name$suffix"
                                }

                            val joinedString = combinedNameList.joinToString(", ")
                            printOnlyExtraIngredientWithCommaBlock(
                                extraIngredientName = joinedString,
                                prefixLength = prefixLength,
                                nameWidth = nameWidth,
                                ticketDataBuilder,
                                indentSymbol = " ",
                                fontSize = itemFontSize
                            )
                        }
                        //endregion
                    }

                    else -> {
                        Logger.i("modifierShowType == 1 so hide modifier")
                    }
                }
                //endregion
            } else {
                //region Kot
                when (modifierShowType) {
                    0, 2, 3 -> {
                        val groupedData = item.orderItemsStep.sortedBy { it.sequence ?: 0 }
                            .groupBy { it.stepId to it.childStepId }

                        val groupedList = groupedData.entries.toList()
                        groupedList.forEachIndexed { index, singleStepDetail ->
                            val displayName =
                                singleStepDetail.value.first().childStepName?.ifEmpty { singleStepDetail.value.first().stepName }
//                            val ingredients = singleStepDetail.value.map { stepItem ->
//                                (stepItem.extraIngredientName!!.ifEmpty {
//                                    (stepItem.extraIngredientParentName + if ((stepItem.quantity
//                                            ?: 0) > 1
//                                    ) {
//                                        "(X${stepItem.quantity})"
//                                    } else "")
//                                }
//                                    ?: "") + if ((stepItem.quantity ?: 0) > 1) {
//                                    "(X${stepItem.quantity})"
//                                } else ""
//                            }
                            val ingredients = singleStepDetail.value.map { stepItem ->
                                val name = stepItem.extraIngredientName.orEmpty()
                                    .ifEmpty { stepItem.extraIngredientParentName }
                                val quantity = stepItem.quantity ?: 0
                                val qtySuffix = if (quantity > 1) "(X$quantity)" else ""
                                "$name$qtySuffix"
                            }


                            printOnlyExtraIngredientForKot(
                                displayName = "$displayName",
                                extraIngredients = ingredients,
                                prefixLength = prefixLength,
                                nameWidth = nameWidth,
                                ticketDataBuilder = ticketDataBuilder,
                                indentSymbol = "- ",
                                modifierShowType = modifierShowType,
                                isLastStepItem = index == groupedList.lastIndex, // ✅ true for last item
                                addSpace = isNeedToAddKotSpace == "1",
                                fontSize = itemFontSize
                            )
                        }
                    }
                }

                //endregion
            }
        }

        // Print special notes
        item.specialNotes.takeIf { !it.isNullOrEmpty() }?.let {
            val nameWidth = totalWidth - fixedWidths.entries.sumOf { it.value } - (columns.size - 1)
            val cleaned = it.replace("\n", " ").trim()
            printExtraIngredientBlock(
                displayName = "Notes",
                extraIngredientName = cleaned,
                prefixLength = prefixLength,
                nameWidth = nameWidth,
                ticketDataBuilder = ticketDataBuilder,
                fontSize = itemFontSize
            )
        }

    }

    fun printExtraIngredientBlock(
        displayName: String,
        extraIngredientName: String,
        prefixLength: Int,
        nameWidth: Int,
        ticketDataBuilder: TicketData.TicketDataBuilder,
        indentSymbol: String = "",
        modifierShowType: Int? = 2,
        fontSize: FontSize = FontSize.FONT_SIZE_SMALL
    ) {
        val baseIndent = " ".repeat(prefixLength)
        val wrapWidth = nameWidth - indentSymbol.length
        val boldPrefix = "$displayName : "
        val displayLines = TicketBuilder.wrapTextByWord(boldPrefix, wrapWidth)
        val style = StyleLine(
            alignStyle = AlignStyle.LEFT,
            fontSize = fontSize
        )

        displayLines.forEachIndexed { index, lineText ->
            val isLast = index == displayLines.lastIndex

            if (isLast) {
                // Try to fit remaining extraIngredientName
                val spaceLeft = wrapWidth - lineText.length
                val extraWords = extraIngredientName.split(" ")
                val extraInline = StringBuilder()
                var remainingWords = mutableListOf<String>()

                for (word in extraWords) {
                    if ((extraInline.length + word.length + if (extraInline.isEmpty()) 0 else 1) <= spaceLeft) {
                        if (extraInline.isNotEmpty()) extraInline.append(" ")
                        extraInline.append(word)
                    } else {
                        remainingWords.add(word)
                    }
                }

                ticketDataBuilder.withLine(
                    StringLineKeyValue(
                        text1 = baseIndent + indentSymbol + lineText,
                        styleLine1 = style.copy(
                            textStyle = TextStyle(bold = modifierShowType == 2),
                            isForSameLine = true
                        ),
                        text2 = extraInline.toString(),
                        styleLine2 = style.copy(extraLeftSpace = 1)
                    )
                )

                if (remainingWords.isNotEmpty()) {
                    val remainingText = remainingWords.joinToString(" ")
                    val remainingLines = TicketBuilder.wrapTextByWord(remainingText, wrapWidth)
                    remainingLines.forEach { remLine ->
                        ticketDataBuilder.withLine(
                            StringLine(
                                baseIndent + " ".repeat(indentSymbol.length) + remLine,
                                style
                            )
                        )
                    }
                }

            } else {
                ticketDataBuilder.withLine(
                    StringLine(
                        baseIndent + indentSymbol + lineText,
                        style.copy(
                            textStyle = TextStyle(bold = modifierShowType == 2)
                        )
                    )
                )
            }
        }
    }


    /*fun printExtraIngredientBlock(
        displayName: String,
        extraIngredientName: String,
        prefixLength: Int,
        nameWidth: Int,
        ticketDataBuilder: TicketData.TicketDataBuilder,
        indentSymbol: String = "",
        modifierShowType: Int? = 2,
        fontSize: FontSize = FontSize.FONT_SIZE_SMALL
    ) {
        val baseIndent = " ".repeat(prefixLength)
        val wrapWidth = nameWidth - indentSymbol.length
        val fullText = "$displayName : $extraIngredientName"
        Logger.i("printExtraIngredientBlock: $fullText")
        val lines = TicketBuilder.wrapTextByWord(fullText, wrapWidth)
        // Build and print lines
        val boldPrefix = "$displayName :"
        val boldPrefixLength = boldPrefix.length

        lines.forEachIndexed { index, lineText ->
            val content = if (index == 0) baseIndent + indentSymbol + lineText
            else baseIndent + " ".repeat(indentSymbol.length) + lineText

            val style = StyleLine(
                alignStyle = AlignStyle.LEFT,
                fontSize = fontSize
            )

            if (index == 0 && lineText.startsWith(boldPrefix)) {
                val boldPart = "$boldPrefix "
                val normalPart = lineText.removePrefix(boldPrefix).trimStart()

                ticketDataBuilder.withLine(
                    StringLineKeyValue(
                        text1 = baseIndent + indentSymbol + boldPart,
                        styleLine1 = style.copy(
                            textStyle = TextStyle(bold = modifierShowType == 2),
                            isForSameLine = true
                        ),
                        text2 = normalPart,
                        styleLine2 = style.copy(extraLeftSpace = 1)
                    )
                )

            } else {
                ticketDataBuilder.withLine(StringLine(content, style))
            }
        }
    }*/

    fun printOnlyExtraIngredientWithCommaBlock(
        extraIngredientName: String,
        prefixLength: Int,
        nameWidth: Int,
        ticketDataBuilder: TicketData.TicketDataBuilder,
        indentSymbol: String = "",//└
        fontSize: FontSize = FontSize.FONT_SIZE_SMALL
    ) {
        val baseIndent = " ".repeat(prefixLength)
        val wrapWidth = nameWidth - indentSymbol.length
        val lines = TicketBuilder.wrapTextByWord(extraIngredientName, wrapWidth)

        lines.forEachIndexed { index, lineText ->
            val content = if (index == 0) baseIndent + indentSymbol + lineText
            else baseIndent + " ".repeat(indentSymbol.length) + lineText
            val style = StyleLine(alignStyle = AlignStyle.LEFT, fontSize = fontSize)
            ticketDataBuilder.withLine(StringLine(content, style))
        }
    }

    fun printOnlyExtraIngredientForKot(
        displayName: String = "",
        extraIngredients: List<String>,
        prefixLength: Int,
        nameWidth: Int,
        ticketDataBuilder: TicketData.TicketDataBuilder,
        indentSymbol: String = "",
        modifierShowType: Int? = 2,
        isLastStepItem: Boolean = false,
        addSpace: Boolean = false,
        fontSize: FontSize = FontSize.FONT_SIZE_SMALL
    ) {
        val baseIndent = " ".repeat(prefixLength)
        val wrapWidth = nameWidth - indentSymbol.length

        if (displayName.isNotEmpty() && (modifierShowType == 0 || modifierShowType == 2)) {
            if (addSpace) {
                ticketDataBuilder.withFeedLine(FeedLine())
                ticketDataBuilder.addDashLine(LineCalculation.leftSpace + baseIndent.length, "-")
            }
            val displayNameLines = TicketBuilder.wrapTextByWord("$displayName : ", wrapWidth)

            displayNameLines.forEachIndexed { index, lineText ->
                val content = if (index == 0) baseIndent + indentSymbol + lineText
                else baseIndent + " ".repeat(indentSymbol.length) + lineText
                val style = StyleLine(
                    alignStyle = AlignStyle.LEFT,
                    fontSize = fontSize,
                    textStyle = TextStyle(bold = modifierShowType == 2)
                )

                ticketDataBuilder.withLine(StringLine(content, style))
            }
        }

        extraIngredients.forEach { fullText ->
            val extraIngredientsLines = TicketBuilder.wrapTextByWord(fullText, wrapWidth)
            if (addSpace && modifierShowType == 3) {
                ticketDataBuilder.withFeedLine(FeedLine())
            }
            extraIngredientsLines.forEachIndexed { index, lineText ->
                val content = if (index == 0) baseIndent + indentSymbol + lineText
                else baseIndent + " ".repeat(indentSymbol.length) + lineText
                val style = StyleLine(alignStyle = AlignStyle.LEFT, fontSize = fontSize)
                ticketDataBuilder.withLine(StringLine(content, style))
            }
        }
        if (isLastStepItem && addSpace) {
            ticketDataBuilder.withFeedLine(FeedLine())
        }
    }

    fun printOnlyExtraIngredientOneByOneBlock(
        extraIngredientNames: List<String>,
        prefixLength: Int,
        nameWidth: Int,
        ticketDataBuilder: TicketData.TicketDataBuilder,
        indentSymbol: String = "",//└
        fontSize: FontSize = FontSize.FONT_SIZE_SMALL
    ) {
        val baseIndent = " ".repeat(prefixLength)
        val wrapWidth = nameWidth - indentSymbol.length
        val needToAddFeedLine = true
        extraIngredientNames.forEach { line ->
            val lines = TicketBuilder.wrapTextByWord(line, wrapWidth)
            lines.forEachIndexed { index, lineText ->
                val content = if (index == 0) baseIndent + indentSymbol + lineText
                else baseIndent + " ".repeat(indentSymbol.length) + lineText
                val style = StyleLine(alignStyle = AlignStyle.LEFT, fontSize = fontSize)
                ticketDataBuilder.withLine(StringLine(content, style))
                if (needToAddFeedLine) ticketDataBuilder.withFeedLine(FeedLine())
            }
        }
    }

    fun printTotals(
        itemLine: ItemLine,
        columns: List<ColumnType>,
        totalWidth: Int,
        withLine: (StringLine) -> Unit
    ) {
        val fixedWidths = mapOf(
            ColumnType.AMOUNT to 8,
            ColumnType.QTY to 1
        )

        printColumnLine(
            itemLine = itemLine,
            columns = columns,
            fixedWidths = fixedWidths,
            totalWidth = totalWidth,
            withLine = withLine,
            qtyGravity = 1,
            priceAmountGravity = false,
            boldText = false
        )
    }

    fun groupPreTaxesToShow(
        orderDetail: AllOrderData
    ): ArrayList<OrderTaxesItem> {
        val myPrefs = MyPrefs()
        var mOrderType = 0
        val mutableList = orderDetail.orderTaxes.toMutableList()
        when (orderDetail.orderType.toInt()) {
            OrderType.DINE_IN.type -> {
                mOrderType = OrderType.DINE_IN.type
            }

            OrderType.TAKEAWAY.type -> {
                mOrderType = OrderType.TAKEAWAY.type
                if (myPrefs[MyPrefs.otherChargesType, ""] != "0") {
                    val newItem = OrderTaxesItem(
//                        orderTaxRoomId = null, ?              // Auto-generated
                        taxAmount = orderDetail.packagingTotalCharges,                     // Example tax amount
                        localGenerateOrderTaxesId = "123",
                        orderDateTime = "",
                        itemId = 0,
                        restaurantId = 0,
                        taxName = "Packaging",
                        sessionId = "",
                        groupTaxId = "",
                        mTaxesId = 0,
                        branchTaxRefId = 0,
                        orderItemId = 0,
                        branchId = 0,
                        taxPercentage = orderDetail.packagingChargesValue,
                        orderTaxesId = 0,
                        localGenerateOrderItemId = "",
                        orderId = 0,
                        isTaxCalculate = 1,
                        dependentIds = "",
                        sequence = 0,
                        taxRefId = 0,
                        menuId = "",
                        dependentAmt = 0.00
                    )
                    mutableList.add(newItem)
                }
            }

            OrderType.DELIVERY.type -> {
                mOrderType = OrderType.DELIVERY.type
                if (myPrefs[MyPrefs.otherChargesType, ""] != "0") {
                    val newItem = OrderTaxesItem(
//                        orderTaxRoomId = null,               // Auto-generated
                        taxAmount = orderDetail.packagingTotalCharges,                     // Example tax amount
                        localGenerateOrderTaxesId = "123",
                        orderDateTime = "",
                        itemId = 0,
                        restaurantId = 0,
                        taxName = "Packaging",
                        sessionId = "",
                        groupTaxId = "",
                        mTaxesId = 0,
                        branchTaxRefId = 0,
                        orderItemId = 0,
                        branchId = 0,
                        taxPercentage = orderDetail.packagingChargesValue,
                        orderTaxesId = 0,
                        localGenerateOrderItemId = "",
                        orderId = 0,
                        isTaxCalculate = 1,
                        dependentIds = "",
                        sequence = 0,
                        taxRefId = 0,
                        menuId = "",
                        dependentAmt = 0.00
                    )
                    val newItem2 = OrderTaxesItem(
//                        orderTaxRoomId = null,
                        taxAmount = orderDetail.deliveryTotalCharges,
                        localGenerateOrderTaxesId = "123",
                        orderDateTime = "",
                        itemId = 0,
                        restaurantId = 0,
                        taxName = "Delivery",
                        sessionId = "",
                        groupTaxId = "",
                        mTaxesId = 0,
                        branchTaxRefId = 0,
                        orderItemId = 0,
                        branchId = 0,
                        taxPercentage = orderDetail.deliveryChargesValue,
                        orderTaxesId = 0,
                        localGenerateOrderItemId = "",
                        orderId = 0,
                        isTaxCalculate = 1,
                        dependentIds = "",
                        sequence = 0,
                        taxRefId = 0,
                        menuId = "",
                        dependentAmt = 0.00
                    )
                    mutableList.add(newItem)
                    mutableList.add(newItem2)
                }
            }
        }
        var mTaxList: ArrayList<OrderTaxesItem> =
            mutableList.filter { it.isTaxCalculate == 1 } as ArrayList<OrderTaxesItem>
        if (mOrderType != 0) {
            mTaxList =
                ArrayList(mTaxList.filter { it.taxName != "Gratuity" })
        }
        /*val mTaxList: ArrayList<OrderTaxesItem> =
            ArrayList(orderTaxesList.filter { it.taxName != "Gratuity" })*/

        val groupTax = mTaxList.groupBy { it.groupTaxId }
        val groupedTaxList = groupTax.map { (mTaxesId, taxes) ->
            val firstTax = taxes.first().also { it.menuId = "" }

            val totalTaxAmount = taxes.sumOf { it.taxAmount ?: 0.00 }
            val totalDepTaxAmount = taxes.sumOf { it.dependentAmt ?: 0.00 }
            /*val totalTaxPercentage = taxes.sumOf { it.taxPercentage ?: 0.0 }*/

            firstTax.copy(
                taxAmount = totalTaxAmount,
                /* taxPercentage = totalTaxPercentage,*/
                dependentAmt = totalDepTaxAmount,
            )
        } as ArrayList<OrderTaxesItem>

        /*  val packaging =
              mTaxList.filter{ it.taxName.equals("Packaging", ignoreCase = true) }
          val delivery =
              mTaxList.filter { it.taxName.equals("Delivery", ignoreCase = true) }
          val gratuity : OrderTaxesItem? =
              mTaxList.filter { it.taxName.equals("Gratuity", ignoreCase = true) }*/

        val packaging: OrderTaxesItem? =
            mTaxList.filter { it.taxName.equals("Packaging", ignoreCase = true) }
                .takeIf { it.isNotEmpty() }
                ?.let { taxes ->
                    val total = taxes.sumOf { it.taxAmount ?: 0.0 }
                    val first = taxes.first()
                    first.copy(taxAmount = total)
                }

        val delivery: OrderTaxesItem? =
            mTaxList.filter { it.taxName.equals("Delivery", ignoreCase = true) }
                .takeIf { it.isNotEmpty() }
                ?.let { taxes ->
                    val total = taxes.sumOf { it.taxAmount ?: 0.0 }
                    val first = taxes.first()
                    first.copy(taxAmount = total)
                }

        val gratuity: OrderTaxesItem? =
            mTaxList.filter { it.taxName.equals("Gratuity", ignoreCase = true) }
                .takeIf { it.isNotEmpty() }
                ?.let { taxes ->
                    val total = taxes.sumOf { it.taxAmount ?: 0.0 }
                    val first = taxes.first()
                    first.copy(taxAmount = total)
                }

        val others = groupedTaxList.filter {
            !it.taxName.equals("Packaging", ignoreCase = true) &&
                    !it.taxName.equals("Delivery", ignoreCase = true) &&
                    !it.taxName.equals("Gratuity", ignoreCase = true) &&
                    it.isTaxCalculate == 1
        }.sortedBy { it.sequence }

        val orderedGroupedTaxList = arrayListOf<OrderTaxesItem>().apply {
            packaging?.let { add(packaging) }
            delivery?.let { add(delivery) }
            gratuity?.let { add(gratuity) }
            addAll(others)
        }
        return orderedGroupedTaxList
    }

    fun getOrderDiscountsKeyValue(orderDetailsItem: AllOrderData): List<Pair<String, Double>> {
        val listOfDiscounts = mutableListOf<Pair<String, Double>>()
        if (orderDetailsItem.orderDiscount.isNotEmpty()) {
            val myPrefs = MyPrefs()
            val currency = myPrefs[MyPrefs.CURRENCY_SYMBOL, ""]
            orderDetailsItem.orderDiscount.first().let { discount ->
                val amount = discount.finalDiscountAmount ?: 0.0
                if (amount > 0.0) {
                    val isFlatDiscount = (discount.typeOfDiscount ?: "1").toInt() == 1
                    val originalDiscount = discount.discountAmount ?: 0.0

                    val discountKey = if (isFlatDiscount) {
                        "DISCOUNT(${currency}${originalDiscount.roundOffString()})"
                    } else {
                        "DISCOUNT(${originalDiscount.roundOffString()}%)"
                    }

                    if (discountKey.isNotEmpty()) {
                        listOfDiscounts.add(Pair(discountKey, amount))
                    }
                }
            }
        }
        return listOfDiscounts.toList()
    }

    fun getOrderDiscountKey(orderDetailsItem: AllOrderData): String {
        return orderDetailsItem.orderDiscount.takeIf { it.isNotEmpty() }?.let {
            it.first().let {
                val myPrefs = MyPrefs()
                val currency = myPrefs[MyPrefs.CURRENCY_SYMBOL, ""]
                if (it.finalDiscountAmount != null && (it.finalDiscountAmount
                        ?: 0.00) > 0.00
                ) {
                    if ((it.typeOfDiscount ?: "0").toInt() == 1) {
                        "DISCOUNT (${currency}${(orderDetailsItem.orderDiscount.first().discountAmount ?: 0.0)})"

                    } else {
                        "DISCOUNT (${orderDetailsItem.orderDiscount.first().discountAmount}%)"
                    }
                } else {
                    ""
                }
            }
        } ?: ""
    }

    fun ArrayList<OrderTaxesItem>.getOrderTaxesToPrint(orderDetailsItem: AllOrderData): MutableList<Pair<String, String>> {
        val tempList = mutableListOf<Pair<String, String>>()
        val myPrefs = MyPrefs()
        val currency = myPrefs[MyPrefs.CURRENCY_SYMBOL, ""]
        for (tax in this) {
            val taxAmount = (tax.taxAmount?.toDouble() ?: 0.00) + tax.dependentAmt
            val formattedAmount = currency + taxAmount.roundOffString()
            val isOtherChargesEnabled =
                myPrefs[MyPrefs.otherChargesType, ""] != "0"

            val taxLabel = when (tax.taxName) {
                "Packaging" -> {
                    if (isOtherChargesEnabled) {
                        if (orderDetailsItem.packagingChargesAmountOrPercent == "1") {
                            tax.taxName
                        } else {
                            "${tax.taxName}(${tax.taxPercentage}%)"
                        }
                    } else {
                        "${tax.taxName}(${tax.taxPercentage}%)"
                    }
                }

                "Delivery" -> {
                    if (isOtherChargesEnabled) {
                        if (orderDetailsItem.deliveryChargesAmountOrPercent == "1") {
                            tax.taxName
                        } else {
                            "${tax.taxName}(${tax.taxPercentage}%)"
                        }
                    } else {
                        "${tax.taxName}(${tax.taxPercentage}%)"
                    }
                }

                else -> {
                    if (tax.taxPercentage != 0.00) {
                        "${tax.taxName}(${tax.taxPercentage}%)"
                    } else {
                        null
                    }
                }
            }

            taxLabel?.let {
                if (taxAmount > 0.0) {
                    tempList.add(Pair(it, formattedAmount))
                }
            }
        }
        return tempList
    }

    fun getTaxesForItems(
        item: List<OrderItemsItem>,
        orderTaxes: List<OrderTaxesItem>
    ): MutableList<OrderTaxesItem> {
        val listOfItemTax = mutableListOf<OrderTaxesItem>()
        listOfItemTax.clear()
        item.groupBy { it.localGenerateOrderItemId }.forEach {
            orderTaxes.filter { x -> x.localGenerateOrderItemId == it.key && x.isTaxCalculate == 1 }
                .let {
                    listOfItemTax.addAll(it)
                }
        }


        return listOfItemTax
    }


    fun buildGiftCardTicketData(
        printerExtraData: PrinterExtraData,
        issueGiftCardModel: IssueGiftCardModel
    ): TicketData {
        return TicketData.TicketDataBuilder().apply {
            val myPrefs = MyPrefs()
            try {
                setPrinterData(printerExtraData)
                val invoiceSetting = myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)!!
                val terminalName = myPrefs[MyPrefs.TERMINAL_ID, 0].toString()
                val version =
                    "V." + BuildConfig.VERSION_NAME.split("-").first() + "(T-" + terminalName + ")"
                val date = DateUtil.getShortCurrentDate(DateUtil.DISPLAY_FULL_DATE_FORMAT)
                withLine(
                    StringLine(
                        "*** ${"Gift Card"} ***",
                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
                    )
                )
                withFeedLine(FeedLine())
                addDashLine()
                if (invoiceSetting.isGiftcardPrintAuthorizationSlip == "1" && !invoiceSetting.isGiftcardPrintAuthorizationSlip.isNullOrEmpty()) {
                    if (issueGiftCardModel.successfulAllocations!!.isNotEmpty()) {
                        issueGiftCardModel.successfulAllocations.forEach { item ->
                            withLine(
                                StringLine(
                                    "${item!!.giftcardNumber}",
                                    StyleLine(
                                        fontSize = FontSize.FONT_SIZE_MEDIUM,
                                        textStyle = TextStyle(bold = true)
                                    )
                                )
                            )
                            if (!item.giftcardPin.isNullOrEmpty()) {
                                withLine(
                                    StringLine(
                                        "Pin: ${item.giftcardPin}",
                                        StyleLine(
                                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                                            textStyle = TextStyle(bold = true)
                                        )
                                    )
                                )
                            }
                            if (!item.expiryDate.isNullOrEmpty()) {
                                val expiryDate = item.expiryDate.utcToLocal()
                                withLine(
                                    StringLine(
                                        "Ex Date: ${expiryDate}",
                                        StyleLine(
                                            fontSize = FontSize.FONT_SIZE_MEDIUM,
                                            textStyle = TextStyle(bold = true)
                                        )
                                    )
                                )
                            }
                        }

                    }
                }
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
                Logger.e(
                    tag = "buildOrderTypeChangeTicketData",
                    msg = e.localizedMessage.toString()
                )
            }
        }.build()
    }
//    fun buildGiftCardTicketData(
//        printerExtraData: PrinterExtraData,
//        issueGiftCardModel: IssueGiftCardModel
//    ): TicketData {
//        return TicketData.TicketDataBuilder().apply {
//            try {
//                val myPrefs = MyPrefs()
//                setPrinterData(printerExtraData)
//                val invoiceSetting = myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)!!
//                val terminalName = myPrefs.get(MyPrefs.TERMINAL_ID, 0).toString()
//                val version =
//                    "V." + BuildConfig.VERSION_NAME.split("-").first() + "(T-" + terminalName + ")"
//                val date =
//                    DateUtil.getShortCurrentDate(DateUtil.DISPLAY_FULL_DATE_FORMAT)
//                withLine(
//                    StringLine(
//                        "*** ${"Gift Card"} ***",
//                        StyleLine(fontSize = FontSize.FONT_SIZE_MEDIUM)
//                    )
//                )
//                withFeedLine(FeedLine())
//                addDashLine()
//                if (invoiceSetting.isGiftcardPrintAuthorizationSlip == "1" && !invoiceSetting.isGiftcardPrintAuthorizationSlip.isNullOrEmpty()) {
//                    if (issueGiftCardModel.successfulAllocations!!.isNotEmpty()) {
//                        issueGiftCardModel.successfulAllocations.forEach { item ->
//                            withLine(
//                                StringLine(
//                                    "${item!!.giftcardNumber}",
//                                    StyleLine(
//                                        fontSize = FontSize.FONT_SIZE_MEDIUM,
//                                        textStyle = TextStyle(bold = true)
//                                    )
//                                )
//                            )
//                            if (!item.giftcardPin.isNullOrEmpty()) {
//                                withLine(
//                                    StringLine(
//                                        "Pin: ${item.giftcardPin}",
//                                        StyleLine(
//                                            fontSize = FontSize.FONT_SIZE_MEDIUM,
//                                            textStyle = TextStyle(bold = true)
//                                        )
//                                    )
//                                )
//                            }
//                            if (!item.expiryDate.isNullOrEmpty()) {
//                                val expiryDate = item.expiryDate.utcToLocal()
//                                withLine(
//                                    StringLine(
//                                        "Ex Date: ${expiryDate}",
//                                        StyleLine(
//                                            fontSize = FontSize.FONT_SIZE_MEDIUM,
//                                            textStyle = TextStyle(bold = true)
//                                        )
//                                    )
//                                )
//                            }
//                        }
//
//                    }
//                }
//                addDashLine()
//                val footerLines =
//                    buildKeyValueWrappedLines(date, version, totalTextLengthRemaining)
//                footerLines.forEach {
//                    withLine(
//                        StringLine(
//                            it,
//                            StyleLine(
//                                fontSize = FontSize.FONT_SIZE_SMALL,
//                                alignStyle = AlignStyle.LEFT
//                            )
//                        )
//                    )
//                }
//                withFeedLine(FeedLine())
//                withFeedCutLine(FeedCutLine())
//            } catch (e: Exception) {
//                Logger.e(
//                    tag = "buildOrderTypeChangeTicketData",
//                    msg = e.localizedMessage.toString()
//                )
//            }
//        }.build()
//    }

}