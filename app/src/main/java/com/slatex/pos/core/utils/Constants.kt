package com.slatex.pos.core.utils

object Constants {
    const val APP_SPLIT_PRIMARY = 0.62f
    const val APP_SPLIT_SECONDARY = 0.38f

    /*Table Option*/
    const val TABLE_ALL = 1
    const val TABLE_VACANT = 2
    const val TABLE_HOLD = 3
    const val TABLE_MERGED = 4
    const val TABLE_OCCUPIED = 5

    const val DIS_AMOUNT = 1
    const val DIS_PERCENTAGE = 2

    //Cart Constants
    const val NAME_WEIGHT = 0.6f
    const val NAME_SMALL_WEIGHT = 0.4f
    const val PRICE_TYPE_WEIGHT = 0.2f
    const val QTY_WEIGHT = 0.18f
    const val PRICE_WEIGHT = 0.22f
    //Cart Constants


    /*Action Type*/
    const val ACTION_NOTES = 1
    const val ACTION_ITEM_VOID = 2
    const val ACTION_ORDER_VOID = 3
    const val ACTION_ITEM_COMLIMENTARY = 4
    const val ACTION_ORDER_COMLIMENTARY = 5
    const val ACTION_ITEM_SEAT = 6
    const val ACTION_ITEM_DISCOUNT = 7
    const val ACTION_FULL_ORDER = 8
    const val ACTION_PAYMENT = 9
    const val ACTION_ORDER_PAYMENT_STATUS = 9
    const val ACTION_PAYMENT_REFUND = 10
    const val ACTION_PAYMENT_DELETE = 11
    const val ACTION_CASHDRAWER_OPEN = 12
    const val ACTION_CASHDRAWER_CLOSED = 13
    const val ACTION_CASHDRAWER_CASHDROP = 14
    const val ACTION_CASHDRAWER_CASHOUT = 15
    const val ACTION_CASHDRAWER_CASHIN = 16
    const val ACTION_TIMECARD_CHECKIN = 17
    const val ACTION_TIMECARD_CHECKOUT = 18
    const val ACTION_TIMECARD_BRECKIN = 19
    const val ACTION_TIMECARD_BRECKOUT = 20
    const val ACTION_DEFAUIL_ORDER = 21
    const val ACTION_BRANCH_ORDER_TYPE = 22
    const val ACTION_ORDER_INVOICE = 23
    const val ACTION_ORDER_MODE = 24


    /*Order in Payment OrderTransactionHistory */
    const val PAYMENT_Initiated = 0
    const val PAYMENT_Success = 1
    const val PAYMENT_Failed = 2
}