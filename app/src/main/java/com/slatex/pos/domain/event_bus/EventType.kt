package com.slatex.pos.domain.event_bus

/**
 * Stores event tags inside as constant values. Makes
 * it easy to track the events.
 *
 * Created by Sagar on 29.02.2024.
 */
object EventType {
    const val WIFI_CONNECTION_EVENT = "WIFI_CONNECTION_EVENT"
    const val AUTO_LOCK = "AUTO_LOCK"

    const val START_AUTO_LOCK_CHECK = "START_AUTO_LOCK_CHECK"
    const val LOGOUT_EVENT = "LOGOUT_EVENT"
    const val PAX_PAYMENT_EVENT = "PAX_PAYMENT_EVENT"

    const val PAYMENT_REFUND_DELETE_TRIGGER_EVENT = "PAYMENT_REFUND_DELETE_TRIGGER_EVENT"
    const val ORDER_UPDATED_EVENT = "ORDER_UPDATED_EVENT"
    const val TIME_CARD_SCREEN_UPDATE =  "TIME_CARD_SCREEN_UPDATE"
    const val TABLE_CANVAS_UPDATE_EVENT = "TABLE_CANVAS_UPDATE_EVENT"

    const val DATA_SYNC_EVENT = "DATA_SYNC_EVENT"
    const val HANDLE_KOT_INVOICE_PRINT_EVENT = "HANDLE_KOT_INVOICE_PRINT_EVENT"
}