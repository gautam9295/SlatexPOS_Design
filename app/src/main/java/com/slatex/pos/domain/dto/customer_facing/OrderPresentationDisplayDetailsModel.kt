package com.slatex.pos.domain.dto.customer_facing

import com.slatex.pos.domain.order.models.cart.SectionRow


data class OrderPresentationDisplayDetailsModel(
    val type : OrderPresentationScreenUpdateType,
    val ticketNumber : String? = null,
    val orderType : String? = null,
    val taxes : String? = null,
    val discounts : String? = null,
    val subTotal : String? = null,
    val total : String? = null,
    val cartItems : List<SectionRow> = emptyList(),
    val paymentStatus : String? = null,
    val orderStatus : Int = 0,
    val lastScrollPos : Int? = null
)
enum class OrderPresentationScreenUpdateType {
    CART_TICKET_NUMBER,
    CART_ITEMS,
    CART_AMOUNTS,
    CART_PAYMENT_STATUS,
    WHOLE_DATA,
    CLEAR_DATA
}