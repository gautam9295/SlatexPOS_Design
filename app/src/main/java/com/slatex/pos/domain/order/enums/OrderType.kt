package com.slatex.pos.domain.order.enums

enum class OrderType(val type: Int,val title : String) {
    DINE_IN(0,"Dine In"),
    TAKEAWAY(1,"Takeaway"),
    DELIVERY(2,"Delivery");

    companion object {
        fun from(value: Int): OrderType = OrderType.entries.find { it.type == value } ?: DINE_IN
    }
}