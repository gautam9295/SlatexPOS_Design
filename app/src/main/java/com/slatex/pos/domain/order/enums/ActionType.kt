package com.slatex.pos.domain.order.enums

enum class ActionType(val id: Int) {
    NOTES(1),
    ITEM_VOID(2),
    ORDER_VOID(3),
    ITEM_COMPLIMENTARY(4),
    ORDER_COMPLIMENTARY(5),
    ITEM_SEAT(6),
    ITEM_DISCOUNT(7),
    FULL_ORDER(8),
    PAYMENT(9),
    ORDER_PAYMENT_STATUS(9),   // same ID as PAYMENT
    PAYMENT_REFUND(10),
    PAYMENT_DELETE(11),
    CASHDRAWER_OPEN(12),
    CASHDRAWER_CLOSED(13),
    CASHDROP(14),
    CASHOUT(15),
    CASHIN(16),
    TIMECARD_CHECKIN(17),
    TIMECARD_CHECKOUT(18),
    TIMECARD_BREAKIN(19),
    TIMECARD_BREAKOUT(20),
    DEFAULT_ORDER(21),
    BRANCH_ORDER_TYPE(22),
    ORDER_INVOICE(23),
    ORDER_MODE(24);

    companion object {
        private val map = entries.associateBy { it.id }
        fun fromId(id: Int) = map[id]
    }
}
