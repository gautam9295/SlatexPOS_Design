package com.slatex.pos.domain.order.enums

enum class PaymentStatus(val value: Int) {
    PLACED(1),
    PARTIALLY_PAID(2),
    COMPLETED(3),

    VOID(4),
    REFUNDED(5),
    COMPLIMENTARY(6);

    companion object {
        fun from(value: Int): PaymentStatus = PaymentStatus.entries.find { it.value == value } ?: PLACED
    }
}
