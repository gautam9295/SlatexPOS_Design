package com.slatex.pos.domain.order.enums

enum class PaymentTransactionType(val value: String) {
    PAYMENT("0"),
    REFUND("1"),
    DELETE("2"),
    COD_PAYMENT_PENDING("3");

    companion object {
        fun from(value: String): PaymentTransactionType =
            PaymentTransactionType.entries.find { it.value == value } ?: PAYMENT
    }
}
/*(0 = Payment, 1 = Refund, 2 = Delete, 3 = COD Payment Pending)*/
