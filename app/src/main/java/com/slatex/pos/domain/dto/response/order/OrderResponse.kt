package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class OrderResponse(

    @SerializedName("order_discount")
    val orderDiscount: List<OrderDiscountItem>? = null,

    @SerializedName("order_taxes")
    val orderTaxes: List<OrderTaxesItem>? = null,

    @SerializedName("order_payment_details")
    val orderPaymentDetails: List<OrderPaymentDetailsItem>? = null,

    @SerializedName("order_items_step")
    val orderItemsStep: List<OrderItemsStepItem>? = null,

    @SerializedName("order_details")
    val orderDetails: List<OrderDetailsItem>? = null,

    @SerializedName("order_items")
    val orderItems: List<OrderItemsItem>? = null,

    @SerializedName("split_option_payments")
    val splitOptionPayments: List<OrderItemsItem>? = null


) : Parcelable