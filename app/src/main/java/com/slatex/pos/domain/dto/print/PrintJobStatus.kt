package com.slatex.pos.domain.dto.print

enum class PrintJobStatus {
    PENDING, PROCESSING, SUCCESS, FAILED
}

enum class PrintJobType {
    KOT, INVOICE, TIMECARD, SUMMARY, TABLE_CHANGE, ORDER_TYPE_CHANGE, CASHIER, CASH_VAULT
}
