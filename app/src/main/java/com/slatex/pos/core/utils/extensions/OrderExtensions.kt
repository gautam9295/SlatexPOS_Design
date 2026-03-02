package com.slatex.pos.core.utils.extensions

import androidx.compose.ui.graphics.Color
import com.slatex.pos.R
import com.slatex.pos.core.utils.Constants.DIS_PERCENTAGE
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.ORDER_COLLECTION_TIME
import com.slatex.pos.core.utils.DateUtil.TIME_FORMAT
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestamp
import com.slatex.pos.core.utils.DateUtil.utcToLocalHome
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util.getStatusColors
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.order.OrderDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.OrderItemsStepItem
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderTaxesItem
import com.slatex.pos.domain.dto.response.sync.BranchSchedule
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.dto.response.sync.RoleAccess
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.enums.PaymentTransactionType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.domain.order.models.cart.ItemCategoryWithIng
import com.slatex.pos.domain.order.models.cart.ItemExtraModel
import com.slatex.pos.domain.order.models.cart.ItemTaxModel
import com.slatex.pos.domain.order.models.cart.SectionRow
import com.slatex.pos.presentation.features.dashboard.home.OrderUiModel
import com.slatex.pos.theme.orderCardCompletedStatusColour
import com.slatex.pos.theme.orderCardRefundedStatusColour
import com.slatex.pos.theme.orderCardVoidComplemantryStatusColour
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

fun hasRoleAccess(roleId: Int): Boolean {
    try {
        // Get employee data using MyPrefs
        val employeeId = MyPrefs()[MyPrefs.C_EMPLOYEE_ID, 0]

        val storedEmpList: List<EmpList> =
            MyPrefs().getList(MyPrefs.EMP_LIST, EmpList::class.java) ?: return false

        // Get role access data using MyPrefs
        val storedRoleList: List<RoleAccess> =
            MyPrefs().getList(MyPrefs.roleAccess, RoleAccess::class.java) ?: return false

        // Find the employee
        val matchingEmployee = storedEmpList.find { it.employeeId == employeeId } ?: return false

        // Check if employee has the role ID in their access list
        val employeeRoleIds =
            matchingEmployee.mAccessRoleId!!.split(",").map { it.trim().toIntOrNull() }
        if (!employeeRoleIds.contains(roleId)) {
            return false
        }

        // Check if the role is active
        val role = storedRoleList.find { it.mAccessRoleId == roleId } ?: return false
        return role.isActive == "1" && role.isDelete == "0"

    } catch (e: Exception) {
        e.printStackTrace()
        return false
    }
}

fun generateOfflineOrderId(): String {
    val myPrefs = MyPrefs()

    val currentId = myPrefs[MyPrefs.orderIdOfflineCounter, 0].toInt() + 1
    myPrefs[MyPrefs.orderIdOfflineCounter] = currentId
    val terminalID = myPrefs[MyPrefs.TERMINAL_ID, 0]
    return generateFormattedId(terminalID!!, currentId)
}

fun generateOfflinePaymentId(): String {
    val myPrefs = MyPrefs()
    val currentId = myPrefs[MyPrefs.orderPaymentID, 0] + 1
    MyPrefs()[MyPrefs.orderPaymentID] = currentId
    val terminalID = myPrefs[MyPrefs.TERMINAL_ID, 0]
    return generateFormattedId(terminalID, currentId)
}

fun generateOrderId(): String {
    val myPrefs = MyPrefs()
    val currentId = myPrefs[MyPrefs.orderIdCounter, 0] + 1
    myPrefs[MyPrefs.orderIdCounter] = currentId
    val terminalID = myPrefs[MyPrefs.TERMINAL_ID, 0]
    return generateFormattedId(terminalID, currentId)
}


private val atomicCounter = AtomicLong(0)
fun generateFormattedId(a: Int, b: Int): String {
    val timestamp = getCurrentTimestamp()
    val uniqueCounter = atomicCounter.incrementAndGet() // ensures uniqueness even within same ms
    val randomPart = UUID.randomUUID().toString().take(8) // short but unique
    return "${a}_${timestamp}_${b}_${uniqueCounter}"
}

fun Int?.toOrderType(): String = when (this) {
    0 -> "Dine In"
    1 -> "Take Away"
    2 -> "Delivery"
    else -> ""
}

fun String?.toOrderType(): String = when (this) {
    "0" -> "Dine In"
    "1" -> "Take Away"
    "2" -> "Delivery"
    else -> ""
}

fun returnOrderTypeBasedOnModeAndId(mOrderModeId: Int, orderType: Int): String {

    val webTypes = mapOf(
        //        orderType = 1 // web ta
        1 to "WEB (TA)",
        //        orderType = 2 // web dl
        2 to "WEB (DL)"
    )

    val dineTypes = mapOf(
        //        orderType = 0 // dine in
        0 to "DINE IN",
        //        orderType = 1 // take away
        1 to "TAKEAWAY",
        //        orderType = 2 // delivery
        2 to "DELIVERY"
    )

    val typeMap = if (mOrderModeId == 2) webTypes else dineTypes

    return typeMap[orderType] ?: ""
}

fun Int?.toPaymentStatusName(): String = when (this) {
    4 -> "VOID"
    2 -> "OPEN BALANCE"
    3 -> "PAID"
    5 -> "REFUNDED"
    6 -> "COMPLIMENTARY"
    else -> ""
}

fun getCurrencySymbol(): String {
    return MyPrefs()[MyPrefs.CURRENCY_SYMBOL, "$"]
}


fun returnIconBasedOnOrderType(mOrderModeId: Int, orderType: Int): Int {

    if (mOrderModeId == 2) {
        //        orderType = 1 // web ta
        //        orderType = 2 // web dl
        return R.drawable.ic_order_header_web
    }

    val dineIcons = mapOf(
        //        orderType = 0 // dine in
        0 to R.drawable.ic_order_header_dinein,
        //        orderType = 1 // take away
        1 to R.drawable.ic_order_header_takeaway,
        //        orderType = 2 // delivery
        2 to R.drawable.ic_order_header_delivery
    )

    return dineIcons[orderType] ?: -1
}

fun getResetTime(schedule: BranchSchedule, day: String): String {
    return when (day) {
        "Monday" -> schedule.mondayOpenTime ?: "00:00:00"
        "Tuesday" -> schedule.tuesdayOpenTime ?: "00:00:00"
        "Wednesday" -> schedule.wednesdayOpenTime ?: "00:00:00"
        "Thursday" -> schedule.thursdayOpenTime ?: "00:00:00"
        "Friday" -> schedule.fridayOpenTime ?: "00:00:00"
        "Saturday" -> schedule.saturdayOpenTime ?: "00:00:00"
        "Sunday" -> schedule.sundayOpenTime ?: "00:00:00"
        else -> "00:00:00"
    }
}

fun generateTicketNo(): String? {
    return generateKotInvoice(false)
}

fun generateKOTID(): String? {
    return generateKotInvoice(true)
}

fun generateSessionId(): String {
    val timestamp = System.currentTimeMillis()
    val randomValue = (1000..9999).random() // Random 4-digit number
    return "$timestamp$randomValue"
}

fun generateKotInvoice(isKot: Boolean): String? {
    val myPrefs = MyPrefs()

    val terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0]
    val timeZone = ZoneId.of(myPrefs[MyPrefs.TIME_ZONE, "UTC"])
    val nowInstant = Instant.now()
    val nowMillis = nowInstant.toEpochMilli()
    val nowDateTime = LocalDateTime.ofInstant(nowInstant, timeZone)

    val schedule = myPrefs.getObject<BranchSchedule>(MyPrefs.BRANCH_SCHEDULE) ?: return null

    // Fetch last timestamps
    val lastResetMillisTemp = myPrefs[MyPrefs.LAST_TICKET_TIMESTAMP, 0L]
    val lastResetMillis = Instant.ofEpochMilli(lastResetMillisTemp)
        .atZone(timeZone)
        .toInstant().toEpochMilli()

    // Day names
    val today = nowDateTime.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
    val tomorrow =
        nowDateTime.plusDays(1).dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }

    // Get reset times in HH:mm:ss format from schedule
    val todayResetTimeStr = getResetTime(schedule, today)
    val tomorrowResetTimeStr = getResetTime(schedule, tomorrow)

    // Convert scheduled reset times to millis using the correct timezone
    val todayResetMillis =
        LocalDateTime.of(nowDateTime.toLocalDate(), LocalTime.parse(todayResetTimeStr))
            .atZone(timeZone).toInstant().toEpochMilli()
    val tomorrowResetMillis = LocalDateTime.of(
        nowDateTime.toLocalDate().plusDays(1),
        LocalTime.parse(tomorrowResetTimeStr)
    ).atZone(timeZone).toInstant().toEpochMilli()

    // Determine if we should reset the ticket number
    val shouldReset = nowMillis >= todayResetMillis && todayResetMillis >= lastResetMillis

    // Ticket handling
    val ticketKey = if (isKot) MyPrefs.LAST_KOT_NO else MyPrefs.LAST_TICKET_NO
    var lastTicketNo = (myPrefs[ticketKey, ""])
        .substringAfter("-")
        .toIntOrNull() ?: 0

    if (shouldReset) {
        lastTicketNo = 0
        myPrefs[MyPrefs.LAST_KOT_NO] = ""
        myPrefs[MyPrefs.LAST_TICKET_NO] = ""
        myPrefs[MyPrefs.LAST_TICKET_TIMESTAMP] = nowMillis
    }

    val newTicketNo = lastTicketNo + 1
    val ticketPrefix = if (isKot) "#0$terminalId" else "T$terminalId"
    val formattedNumber =
        if (isKot) String.format("%04d", newTicketNo) else String.format("%03d", newTicketNo)
    val newTicketStr = "$ticketPrefix-$formattedNumber"

    if (isKot) {
        Logger.i("generateKOTID: $newTicketStr")
        myPrefs[MyPrefs.LAST_KOT_NO] = newTicketStr
    }

    return newTicketStr
}

fun AllOrderData.toOrderDetailsItem(): OrderDetailsItem {
    return OrderDetailsItem(
        mOrderModeId = mOrderModeId,
        mOrderModeName = mOrderModeName,
        invoicePrintCount = invoicePrintCount,
        totalDiscount = totalDiscount,
        city = city,
        restaurantId = restaurantId,
        userName = userName,
        tableId = tableId,
        subTotalBill = subTotalBill,
        totalBill = totalBill,
        totalOrderTax = totalOrderTax,
        cityName = cityName,
        branchId = branchId,
        ticketNo = ticketNo,
        packagingChargesValue = packagingChargesValue,
        userDeliveryLatitude = userDeliveryLatitude,
        state = state,
        landmark = landmark,
        orderType = orderType.toText(),
        terminalId = terminalId,
        pincode = pinCode,
        authorizeEmployeeIdForComplementary = authorizeEmployeeIdForComplementary,
        orderDateTime = orderDateTime,
        orderStartTime = orderStartTime,
        userDeliveryLongitude = userDeliveryLongitude,
        deliveryChargesValue = deliveryChargesValue,
        paymentStatus = paymentStatus,
        invoiceNo = invoiceNo,
        isAcceptOrder = isAcceptOrder ?: "1",
        sessionId = sessionId,
        customerNotes = customerNotes,
        orderNotes = orderNotes,
        authorizeEmployeeIdForForgiveTax = authorizeEmployeeIdForForgiveTax,
        deliveryChargesAmountOrPercent = deliveryChargesAmountOrPercent,
        street1 = street1,
        userId = userId,
        packagingChargesAmountOrPercent = packagingChargesAmountOrPercent,
        isOrderForgiveTax = isOrderForgiveTax,
        deliveryTotalCharges = deliveryTotalCharges,
        employeeId = employeeId,
        street2 = street2,
        roundOfBillAmount = roundOfBillAmount,
        packagingTotalCharges = packagingTotalCharges,
        phoneNumber = phoneNumber,
        orderPdfInvoiceName = orderPdfInvoiceName,
        orderAcceptDateTime = orderAcceptDateTime,
        orderId = orderId,
        seatingCapacity = seatingCapacity,
        generateOrderId = localGenerateOrderId,
        email = email,
        orderCollectionDatetime = orderCollectionDatetime,
        isTestOrderMode = isTestOrderMode,
        isLaterOrder = isLaterOrder
    )
}

fun ItemListItem.toItemCartModel(
    itemIndex: Int
): ItemCartModel {
    return ItemCartModel(
        itemQty = 1,
        weightType = itemWeightType ?: "",
        itemName = itemName ?: "",
        itemCourseTitle = itemCourseTitle ?: "",
        isExtraIngradientAvailable = isExtraIngredientAvailable ?: "",
        mItemsCourseId = mItemsCourseId ?: 0,
        itemPrice = price ?: 0.0,
        totalPrice = price ?: 0.0,
        itemOriginalPrice = price ?: 0.0,
        itemPreparationTime = itemPreparationTime ?: "",
        menuID = menuId,
        itemID = itemId,
        itemCategoryId = categoryId,
        itemIndex = itemIndex,
        foodType = foodType ?: 0,
        itemType = itemType ?: 0,
        seatNo = 0/*currentSelectedSeat*/,
        numberOfPersonToServe = numberOfPersonToServe ?: 0
    )
}

fun ItemCartModel.toItemCartModel(
    itemIndex: Int
): ItemCartModel {
    return ItemCartModel(
        itemQty = itemQty,
        weightType = weightType,
        weightValue = weightValue,
        itemName = itemName,
        itemCourseTitle = itemCourseTitle,
        isExtraIngradientAvailable = isExtraIngradientAvailable,
        mItemsCourseId = mItemsCourseId,
        itemPrice = itemPrice,
        totalPrice = totalPrice,
        itemOriginalPrice = itemOriginalPrice,
        itemPreparationTime = itemPreparationTime,
        menuID = menuID,
        itemID = itemID,
        itemCategoryId = itemCategoryId,
        itemIndex = itemIndex,
        foodType = foodType,
        itemType = itemType,
        seatNo = seatNo,
        numberOfPersonToServe = numberOfPersonToServe,
        itemNotes = itemNotes,
        itemExtra = itemExtra,

//        isHoldItem = isHoldItem,
//        isVoidItem = isVoidItem,
        isVoidReasons = isVoidReasons,
//        isComplementary = isComplementary,
        sessionId = sessionId,
        itemDiscount = itemDiscount,
        itemTotalDiscount = itemTotalDiscount,
        totalWithExtraPrice = totalWithExtraPrice,
        totalBillDicount = totalBillDicount,
        totalDiscount = totalDiscount,
        itemDis = itemDis,
        itemDisType = itemDisType,
        itemPackaging = itemPackaging,
        itemDelivery = itemDelivery,
        kotPrintCount = 0,
//        kotNumberId = "",
//        localGeneratedItemId = ""
    )
}
fun ItemCartModel.getItemFinalPrice(): Double {
    return when {
        isExtraIngradientAvailable == "1" ->
            totalWithExtraPrice * itemQty

        (weightType.toIntOrNull() ?: 0) != 0 ->
            itemOriginalPrice * weightValue

        else ->
            itemOriginalPrice * itemQty
    }
}

fun OrderItemsItem.toItemCartModel(
    orderTaxes: List<OrderTaxesItem>?,
    itemIndex: Int
): ItemCartModel {
    val preItemTaxes = setPreItemTaxes(orderTaxes, localGenerateOrderItemId)
    val extraItemList = orderItemsStep
        ?.filter { it.localGenerateOrderItemId.toString() == this.localGenerateOrderItemId }
        ?.map { extra ->
            ItemExtraModel().apply {
                stepId = extra.stepId ?: 0
                stepName = extra.stepName.orEmpty()
                childStepId = extra.childStepId ?: 0
                childStepName = extra.childStepName.orEmpty()
                branchExtraIngredientCategoryStepsItemId =
                    extra.branchExtraIngredientCategoryStepsItemId ?: 0
                branchItemSizeId = extra.branchItemSizeId ?: 0
                extraIngredientName = extra.extraIngredientName.orEmpty()
                branchExtraIngredientPriceForParentItemId =
                    extra.branchExtraIngredientPriceForParentItemId ?: 0
                extraIngredientParentName = extra.extraIngredientParentName.orEmpty()
                isPriceApplicable = extra.isPriceApplicable ?: 0
                isQuantityApplicable = extra.isQuantityApplicable.orEmpty()
                localGenerateOrderItemsStepId = extra.localGenerateOrderItemsStepId.orEmpty()
                price = extra.price ?: 0.0
                priceType = extra.priceType?.toIntOrNull() ?: 0
                extraQty = extra.quantity ?: 0
                quantityPrice = extra.quantityPrice ?: 0.0
                sequence = extra.sequence ?: 0
                isChild = (extra.branchExtraIngredientPriceForParentItemId ?: 0) > 0
            }
        }?.sortedBy { it.sequence } ?: emptyList()

    return ItemCartModel(
        localGeneratedItemId = localGenerateOrderItemId,
        itemName = name.orEmpty(),
        itemID = itemId,
        weightType = itemWeightType.orEmpty(),
        weightValue = weight ?: 0.0,
        kotNumberId = kotNumberId.orEmpty(),
        kotPrintCount = kotPrintCount,
        totalPrice = totalItemPrice ?: 0.0,
        isHoldItem = isHoldItem.orEmpty(),
        isComplementary = isComplementary,
        isVoidItem = isVoidItem,
        isVoidReasons = deleteComment.orEmpty(),
        itemNotes = specialNotes.orEmpty(),
        itemPreparationTime = itemPreparationTime.orEmpty(),
        itemCourseTitle = itemCourseTitle.orEmpty(),
        itemDescription = description.orEmpty(),
        mItemsCourseId = mItemsCourseId ?: 0,
        itemTotalDiscount = finalDiscountAmount ?: 0.0,
        itemPrice = price ?: 0.0,
        sessionId = sessionId.orEmpty(),
        totalWithExtraPrice = perItemTotalPrice ?: 0.0,
        itemOriginalPrice = if (itemWeightType?.toIntOrNull() != 0) {
            itemWeightPrice ?: 0.0
        } else {
            price ?: 0.0
        },
        itemDiscount = discountValue ?: 0.0,
        itemDisType = discountAmountOrPercent,
        totalBillDicount = orderDiscount ?: 0.0,
        itemDis = finalDiscountAmount?.let { it != 0.0 } ?: false,
        itemType = itemType ?: 0,
        menuID = menuId ?: 0,
        numberOfPersonToServe = numberOfPersonToServe ?: 0,
        itemQty = quantity ?: 0,
        itemCategoryId = categoryId ?: 0,
        seatNo = guest?.toIntOrNull() ?: 1,
        foodType = foodType ?: 0,
        isExtraIngradientAvailable = isExtraIngradientAvailable.orEmpty(),
        itemIndex = itemIndex,
        itemTaxList = preItemTaxes,
        itemExtra = extraItemList.toGroupedExtras(),
    )
}

//fun List<ItemExtraModel>.toGroupedExtras(): List<ItemCategoryWithIng> {
//    if (isEmpty()) return emptyList()
//
//    return this
//        .asSequence() // better for chained ops on large lists
//        .sortedBy { it.sequence }
//        .groupBy { it.stepId to it.childStepId }
//        .mapNotNull { (_, items) ->
//
//            val first = items.firstOrNull() ?: return@mapNotNull null
//
//            val displayName = first.childStepName
//                .takeIf { it.isNotBlank() }
//                ?: first.stepName
//
//            val formattedItems = items
//                .map { item ->
//                    val qtySuffix =
//                        item.extraQty.takeIf { it > 1 }?.let { "(X$it)" }.orEmpty()
//
//                    item.copy(
//                        extraIngredientName =
//                            item.extraIngredientName + qtySuffix,
//                        extraIngredientParentName =
//                            item.extraIngredientParentName + qtySuffix
//                    )
//                }
//                .distinctBy { it.localGenerateOrderItemsStepId }
//                .sortedBy { it.extraIngredientName }
//
//            ItemCategoryWithIng(
//                stepId = first.stepId,
//                stepName = displayName,
//                childStepId = first.childStepId,
//                childStepName = first.childStepName,
//                isChildCategory = first.isChild,
//                branchItemSizeId = first.branchItemSizeId,
//                extraIngredientList = formattedItems
//            )
//        }
//        .toList()
//}

fun List<ItemExtraModel>.toGroupedExtras(): List<ItemCategoryWithIng> {
    if (isEmpty()) return emptyList()

    return this
        .asSequence()
        .sortedBy { it.sequence }
        .groupBy { it.stepId to it.childStepId }
        .mapNotNull { (_, items) ->

            val first = items.firstOrNull() ?: return@mapNotNull null

            val displayName = first.childStepName
                .takeIf { it.isNotBlank() }
                ?: first.stepName

            val rawItems = items
                .distinctBy { it.localGenerateOrderItemsStepId }
                .sortedBy {
                    it.extraIngredientName
                        .ifEmpty { it.extraIngredientParentName }
                }

            ItemCategoryWithIng(
                stepId = first.stepId,
                stepName = displayName,
                childStepId = first.childStepId,
                childStepName = first.childStepName,
                isChildCategory = first.isChild,
                branchItemSizeId = first.branchItemSizeId,
                extraIngredientList = rawItems // 👈 RAW, no (Xn)
            )
        }
        .toList()
}

fun setPreItemTaxes(
    orderTaxes: List<OrderTaxesItem>?,
    orderItemId: String?
): ArrayList<ItemTaxModel> {

    val filtered =
        orderTaxes?.filter { it.localGenerateOrderItemId.toString() == orderItemId }
    val itemTaxesList = arrayListOf<ItemTaxModel>()
    filtered?.forEach {
        itemTaxesList.add(
            ItemTaxModel(
                itemTax = it.taxAmount ?: 0.0,
                itemTaxName = it.taxName ?: "",
                sequence = it.sequence ?: 0,
                itemTaxPercentage = it.taxPercentage ?: 0.0,
                dependentAmount = it.dependentAmt ?: 0.0,
                itemTaxID = it.mTaxesId ?: 0,
                isTaxEnable = it.isTaxEnabled,
                dependentIds = it.dependentIds ?: "",
                itemTaxBranchId = it.branchTaxRefId ?: 0,
                groupTaxId = it.groupTaxId ?: "",
                menuId = it.menuId
            )
        )
    }
    return itemTaxesList
}

fun List<ItemCartModel>.toSectionListByCourse(): List<SectionRow> {
    return buildList {
        var index = 0
        this@toSectionListByCourse.groupBy { it.itemCourseTitle }.forEach { (courseName, items) ->
            if (items.isNotEmpty()) {
                index += 1
                add(SectionRow.Header(index, courseName))
            }
            items.sortedBy { it.itemIndex }.forEach { item ->
                index += 1
                add(SectionRow.Item(index, item))
            }
        }
    }
}

fun ItemCartModel.recalculateItemTotals(): ItemCartModel {
    val basePrice =
        if (totalWithExtraPrice != 0.0) totalWithExtraPrice else itemPrice

    val subtotal = basePrice * itemQty

    val discount =
        if (itemDisType == DIS_PERCENTAGE)
            subtotal * itemDiscount / 100
        else 0.0

    return copy(
        itemTotalDiscount = discount,
        totalPrice = subtotal - discount
    )
}

fun OrderTaxesItem.toTaxDetails(): TaxDetails {
    return TaxDetails(
        branchId = this.branchId,
        taxRefId = this.branchTaxRefId,
        groupTaxId = this.groupTaxId,
        totalAmountAfterTax = ((this.taxAmount ?: 0.0) + (this.dependentAmt)),
        restaurantId = this.restaurantId ?: 0,
        isTaxEnabled = this.isTaxEnabled,
        taxPercent = this.taxPercentage,
        displayName = this.taxName,
        branchTaxRefId = this.branchTaxRefId,
        mTaxesId = this.mTaxesId,
        depenciesServiceChargeIds = this.dependentIds,
        menuIds = this.menuId,
        sequence = this.sequence
    )
}

fun AllOrderData.normalizedForCompare(): AllOrderData {
    return this.copy(
        orderTaxes = this.orderTaxes.map { it.withoutTaxRefId() }
    )
}
fun AllOrderData.deepCopy(): AllOrderData {
    return this.copy(
        orderItems = this.orderItems.map { it.copy() },
        orderTaxes = this.orderTaxes.map { it.copy() },
        orderDiscount = this.orderDiscount.map { it.copy() },
        orderPaymentDetails = this.orderPaymentDetails.map { it.copy() },
        splitOptionPayments = this.splitOptionPayments.map { it.copy() },
        // copy other nested lists if present
    )
}


fun OrderTaxesItem.withoutTaxRefId(): OrderTaxesItem =
    this.copy(taxRefId = null)

fun List<OrderTaxesItem>.toTaxDetailsList(
    excludeTaxName: String = "Gratuity"
): List<TaxDetails> {

    return this
        .filter { it.taxName != excludeTaxName }
        .groupBy { it.groupTaxId to it.taxName }
        .map { (_, taxItems) ->

            val sampleTax = taxItems.first()

            val totalTaxAmount =
                taxItems.sumOf { it.taxAmount ?: 0.0 }

            val totalDependentAmount =
                taxItems.sumOf { it.dependentAmt ?: 0.0 }

            TaxDetails().apply {
                branchId = sampleTax.branchId
                taxRefId = sampleTax.branchTaxRefId
                groupTaxId = sampleTax.groupTaxId
                totalAmountAfterTax = totalTaxAmount + totalDependentAmount
                restaurantId = sampleTax.restaurantId ?: 0
                isTaxEnabled = sampleTax.isTaxEnabled
                taxPercent = sampleTax.taxPercentage
                displayName = sampleTax.taxName
                branchTaxRefId = sampleTax.branchTaxRefId
                mTaxesId = sampleTax.mTaxesId
                depenciesServiceChargeIds = sampleTax.dependentIds
                menuIds = sampleTax.menuId
                sequence = sampleTax.sequence
            }
        }
}

fun List<ItemCategoryWithIng>.toOrderItemsStepItems(
    parentLocalItemId: String
): List<OrderItemsStepItem> {

    return flatMap { category ->
        category.extraIngredientList.map { extra ->
            OrderItemsStepItem(
                localGenerateOrderItemId = parentLocalItemId,
                localGenerateOrderItemsStepId = extra.localGenerateOrderItemsStepId,

                stepId = category.stepId,
                stepName = category.stepName,
                childStepId = category.childStepId,
                childStepName = category.childStepName,

                branchItemSizeId = category.branchItemSizeId,
                branchExtraIngredientCategoryStepsItemId =
                    extra.branchExtraIngredientCategoryStepsItemId,

                extraIngredientName = extra.extraIngredientName,
                extraIngredientParentName = extra.extraIngredientParentName,

                price = extra.price,
                quantity = extra.extraQty,
                quantityPrice = extra.quantityPrice,
                priceType = extra.priceType.toString(),
                sequence = extra.sequence,

                isPriceApplicable = extra.isPriceApplicable,
                isQuantityApplicable = extra.isQuantityApplicable
            )
        }
    }
}

fun ItemCartModel.toOrderTaxesItems(): List<OrderTaxesItem> {
    return itemTaxList.map { tax ->
        OrderTaxesItem(
            localGenerateOrderItemId = localGeneratedItemId,
            taxAmount = tax.itemTax,
            taxName = tax.itemTaxName,
            sequence = tax.sequence,
            taxPercentage = tax.itemTaxPercentage,
            dependentAmt = tax.dependentAmount,
            mTaxesId = tax.itemTaxID,
            isTaxCalculate = if (tax.isTaxEnable) 1 else 0,
            dependentIds = tax.dependentIds,
            branchTaxRefId = tax.itemTaxBranchId,
            groupTaxId = tax.groupTaxId,
            menuId = tax.menuId
        )
    }
}

fun ItemCartModel.toOrderItemsItem(): OrderItemsItem {
    return OrderItemsItem(
        localGenerateOrderItemId = localGeneratedItemId,
        itemId = itemID,
        menuId = menuID,
        categoryId = itemCategoryId,

        name = itemName,
        description = itemDescription,
        itemCourseTitle = itemCourseTitle,

        quantity = itemQty,
        price = itemPrice,
        totalItemPrice = totalPrice,
        perItemTotalPrice = totalWithExtraPrice,
        weight = weightValue,
        itemWeightType = weightType,

        discountValue = itemDiscount,
        discountAmountOrPercent = itemDisType,
        finalDiscountAmount = itemTotalDiscount,
        orderDiscount = totalBillDicount,

        isComplementary = isComplementary,
        isVoidItem = isVoidItem,
        isHoldItem = isHoldItem,
        isExtraIngradientAvailable = isExtraIngradientAvailable,
        itemType = itemType,
        orderItemsStep = itemExtra.toOrderItemsStepItems(localGeneratedItemId),


        specialNotes = itemNotes,
        deleteComment = isVoidReasons,
        itemPreparationTime = itemPreparationTime,
        numberOfPersonToServe = numberOfPersonToServe,
        foodType = foodType,
        guest = seatNo.toString(),

        kotNumberId = kotNumberId,
        kotPrintCount = kotPrintCount,

        sessionId = sessionId
    )
}

fun OrderPaymentDetailsItem.toCashDrawerHistory(
    allOrderData: AllOrderData,
    branchCashDrawerId: Int
): CashDrawerHistory {
    val transactionTypeEnum = PaymentTransactionType.from(transactionType)
    val signedAmount = when (transactionTypeEnum) {
        PaymentTransactionType.PAYMENT -> (amount ?: 0.0) // Sale
        PaymentTransactionType.REFUND -> -(amount ?: 0.0) // Delete
        PaymentTransactionType.DELETE -> -(amount ?: 0.0) // Refund
        PaymentTransactionType.COD_PAYMENT_PENDING -> (amount ?: 0.0)
    }

    val signedTips = when (transactionTypeEnum) {
        PaymentTransactionType.PAYMENT -> (tipsAmount ?: 0.0)  // Sale
        PaymentTransactionType.REFUND -> -(tipsAmount ?: 0.0) // Delete
        PaymentTransactionType.DELETE -> -(tipsAmount ?: 0.0) // Refund
        PaymentTransactionType.COD_PAYMENT_PENDING -> (tipsAmount ?: 0.0)
    }

    val paymentType = when (transactionTypeEnum) {
        PaymentTransactionType.PAYMENT -> "Sale"
        PaymentTransactionType.REFUND -> "Refund"
        PaymentTransactionType.DELETE -> "Delete"
        PaymentTransactionType.COD_PAYMENT_PENDING -> "Other"
    }

    return CashDrawerHistory(
        cashDrawerSessionId = cashDrawerSessionId,
//        localOrderCashDrawerHistoryId = null,
        branchCashDrawerId = branchCashDrawerId,
        terminalId = terminalId,
        employeeId = employeeId,
        isCreditAmount = null,
        amount = signedAmount,
        tipsAmount = signedTips,
        typeOfPayment = paymentType,
        localDateTime = orderDateTime ?: "",
        invoiceNo = allOrderData.invoiceNo,
        ticketNo = allOrderData.ticketNo,
        masterPaymentId = masterPaymentId
    )
}

fun CashDrawerHistory.getStatusDebitCredit(): Triple<String, String, String> {
    val tips = tipsAmount ?: 0.0
    val totalAmount = (amount + tips).toPriceString()
    val hasTips = tips > 0.0

    val status = when (typeOfPayment) {
        "0" -> "Opening Balance"
        "1" -> "Cash In"
        "2" -> "Cash Out"
        "3" -> "Cash Drop"
        "Sale" -> "Sale${if (hasTips) " + Tips" else ""}"
        "Refund" -> "Refund${if (hasTips) " + Tips" else ""}"
        "Delete" -> "Delete${if (hasTips) " + Tips" else ""}"
        else -> "-"
    }

    val debit = when {
        typeOfPayment == "Sale" || isCreditAmount == "0" -> totalAmount
        else -> "-"
    }

    val credit = when {
        typeOfPayment == "Refund" ||
                typeOfPayment == "Delete" ||
                isCreditAmount == "1" -> totalAmount

        else -> "-"
    }

    return Triple(status, debit, credit)
}

fun OrderPaymentDetailsItem.toRefundItem(
    branchId: Int,
    employeeId: Int,
    terminalId: Int,
    refundReason: String = "Website Order Reject"
): OrderPaymentDetailsItem {
    return OrderPaymentDetailsItem(
        orderPaymentId = 0,
        paymentMode = paymentMode,
        amount = amount,
        receivableAmount = 0.0,
        changesDuesAmount = 0.0,
        refundedDateTime = "",
        orderDateTime = DateUtil.getCurrentDateTimeUtc(),
        restaurantId = restaurantId,
        masterPaymentId = masterPaymentId,
        refundedTips = 0.0,
        sessionId = sessionId,
        customPaymentMode = paymentMode,
        refundedId = "0",
        totalBill = totalBill,
        refundedAmount = 0.0,
        branchPaymentId = branchPaymentId,
        transactionCardNo = "",
        branchId = branchId,
        authorizationCode = "",
        itemType = itemType,
        employeeId = employeeId,
        guest = guest,
        orderId = orderId,
        tipsAmount = tipsAmount,
        terminalId = terminalId,
        mSplitOptionId = mSplitOptionId,
        localGenerateOrderPaymentId = generateOfflinePaymentId().toString(),
        transactionSession = transactionSession,
        transactionType = "1",
        transactionId = transactionId,
        refundReason = refundReason,
        splitOptionSessionId = splitOptionSessionId,
        cashDrawerSessionId = ""
    )
}

/**
 * Creates a new refund (transactionType "1") or delete (transactionType "2") transaction row
 * with the given amount and tips. Used when user partially/fully refunds or deletes a payment.
 */
fun OrderPaymentDetailsItem.toRefundOrDeleteTransaction(
    refundAmount: Double,
    refundTips: Double,
    reason: String,
    isDelete: Boolean,
    cashDrawerSessionId: String,
): OrderPaymentDetailsItem {
    val txType = if (isDelete) "2" else "1"
    return copy(
        orderPaymentRoomId = null,
        orderPaymentId = 0,
        amount = refundAmount,
        tipsAmount = refundTips,
        receivableAmount = 0.0,
        changesDuesAmount = 0.0,
        refundedDateTime = "",
        orderDateTime = DateUtil.getCurrentDateTimeUtc(),
        refundedTips = 0.0,
        refundedId = "0",
        refundedAmount = 0.0,
        transactionCardNo = "",
        authorizationCode = "",
        localGenerateOrderPaymentId = generateOfflinePaymentId(),
        transactionType = txType,
        refundReason = reason.ifBlank { null },
        deletedAmount = 0.0,
        deletedTips = 0.0,
        cashDrawerSessionId = cashDrawerSessionId
    )
}

fun AllOrderData.toUiModel(): OrderUiModel {

    val (backgroundColor, contentColor) =
        getStatusColors(orderType)

    val formattedDate =
        orderDateTime?.utcToLocalHome().orEmpty()

    val millCollectionDateTime =
        if (isLaterOrder == "1") {
            val dateApi = MyPrefs()[MyPrefs.androidDisplayDate, ""].split(" ")[0]
            DateUtil.changeFormat(
                orderCollectionDatetime,
                ORDER_COLLECTION_TIME,
                "$dateApi $TIME_FORMAT"
            )
        } else {
            ""
        }

    val paymentStatusEnum = PaymentStatus.from(paymentStatus)

    val paymentStatusColor = when (paymentStatusEnum) {
        PaymentStatus.REFUNDED -> orderCardRefundedStatusColour
        PaymentStatus.COMPLETED -> orderCardCompletedStatusColour
        PaymentStatus.VOID,
        PaymentStatus.COMPLIMENTARY -> orderCardVoidComplemantryStatusColour
        else -> Color(0xFFEC6C31)
    }

    val addressText = listOfNotNull(
        street1?.takeIf { it.isNotBlank() },
        landmark?.takeIf { it.isNotBlank() },
        cityName?.takeIf { it.isNotBlank() },
        pinCode?.takeIf { it.isNotBlank() }
    )
        .joinToString(", ")
        .takeIf { it.isNotBlank() }

    return OrderUiModel(
        sessionId = sessionId,
        ticketNo = ticketNo.orEmpty(),
        invoiceNo = invoiceNo.orEmpty(),

        headerIcon = returnIconBasedOnOrderType(mOrderModeId, orderType),
        headerTitle = returnOrderTypeBasedOnModeAndId(mOrderModeId, orderType),
        headerBgColor = backgroundColor,
        headerContentColor = contentColor,

        formattedDate = formattedDate,
        millCollectionDateTime = millCollectionDateTime,

        totalAmount = totalBill.toPriceString(),

        tableName = tableName,
        orderModeName = mOrderModeName.orEmpty(),

        paymentStatusName = paymentStatus.toPaymentStatusName(),
        paymentStatusColor = paymentStatusColor,

        userName = userName,
        phoneNumber = phoneNumber,
        addressText = addressText,

        showAcceptRejectButtons =
            mOrderModeId == 2 && isAcceptOrder == "0",

        raw = this
    )
}





