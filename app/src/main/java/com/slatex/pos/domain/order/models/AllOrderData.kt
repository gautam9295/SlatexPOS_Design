package com.slatex.pos.domain.order.models

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.slatex.pos.domain.dto.response.order.OrderDiscountItem
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.order.OrderTaxesItem
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import kotlinx.parcelize.Parcelize

@Stable
@Entity(tableName = "AllOrderData")
@Parcelize
data class AllOrderData(

    /* ===================== Order Identity ===================== */

    @SerializedName("order_id")
    val orderId: Int? = null,

    @SerializedName("ticket_no")
    val ticketNo: String? = null,

    @SerializedName("invoice_no")
    var invoiceNo: String? = null,

    @SerializedName("local_generate_order_id")
    val localGenerateOrderId: String,

    @PrimaryKey
    @SerializedName("session_id")
    val sessionId: String,

    @SerializedName("invoice_print_count")
    var invoicePrintCount: Int? = null,

    /* ===================== Restaurant / Branch ===================== */

    @SerializedName("restaurant_id")
    val restaurantId: Int,

    @SerializedName("branch_id")
    val branchId: Int,

    @SerializedName("terminal_id")
    val terminalId: Int? = null,

    /* ===================== Order Mode / Type ===================== */

    @SerializedName("order_type")
    val orderType: Int,

    @SerializedName("m_order_mode_id")
    val mOrderModeId: Int = 1,

    @SerializedName("m_order_mode_name")
    val mOrderModeName: String = "POS",

    @SerializedName("is_quick_order")
    val isQuickOrder: String? = null,

    @SerializedName("is_later_order")
    val isLaterOrder: String? = null,

    @SerializedName("is_test_order_mode")
    val isTestOrderMode: String? = null,

    /* ===================== Customer ===================== */

    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("user_name")
    val userName: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("phone_number")
    val phoneNumber: String? = null,

    /* ===================== Address ===================== */

    @SerializedName("street_1")
    val street1: String? = null,

    @SerializedName("street_2")
    val street2: String? = null,

    @SerializedName("landmark")
    val landmark: String? = null,

    @SerializedName("city")
    val city: String? = null,

    @SerializedName("city_name")
    val cityName: String? = null,

    @SerializedName("state")
    val state: String? = null,

    @SerializedName("pincode")
    val pinCode: String? = null,

    @SerializedName("user_delivery_latitude")
    val userDeliveryLatitude: String? = null,

    @SerializedName("user_delivery_longitude")
    val userDeliveryLongitude: String? = null,

    /* ===================== Table / Seating ===================== */

    @SerializedName("table_id")
    val tableId: Int? = null,

    @SerializedName("table_name")
    val tableName: String? = null,

    @SerializedName("seating_capacity")
    val seatingCapacity: Int = 0,

    /* ===================== Timing ===================== */

    @SerializedName("order_date_time")
    val orderDateTime: String? = null,

    @SerializedName("order_start_time")
    val orderStartTime: String? = null,

    @SerializedName("order_collection_datetime")
    val orderCollectionDatetime: String? = null,

    @SerializedName("order_accept_date_time")
    val orderAcceptDateTime: String? = null,

    /* ===================== Totals ===================== */

    @SerializedName("sub_total_bill")
    var subTotalBill: Double = 0.0,

    @SerializedName("total_discount")
    var totalDiscount: Double = 0.0,

    @SerializedName("total_order_tax")
    val totalOrderTax: Double = 0.0,

    @SerializedName("round_of_bill_amount")
    var roundOfBillAmount: Double = 0.0,

    @SerializedName("total_bill")
    var totalBill: Double = 0.0,

    /* ===================== Charges ===================== */

    @SerializedName("delivery_charges_value")
    var deliveryChargesValue: Double? = null,

    @SerializedName("delivery_charges_amount_or_percent")
    val deliveryChargesAmountOrPercent: String? = null,

    @SerializedName("delivery_total_charges")
    var deliveryTotalCharges: Double? = null,

    @SerializedName("packaging_charges_value")
    var packagingChargesValue: Double? = null,

    @SerializedName("packaging_charges_amount_or_percent")
    val packagingChargesAmountOrPercent: String? = null,

    @SerializedName("packaging_total_charges")
    var packagingTotalCharges: Double? = null,

    /* ===================== Payment & Status ===================== */

    @SerializedName("payment_status")
    var paymentStatus: Int = 0,

    @SerializedName("employee_id")
    var employeeId: Int = 0,

    @SerializedName("is_accept_order")
    var isAcceptOrder: String? = null,

    @SerializedName("is_order_forgive_tax")
    val isOrderForgiveTax: String? = null, //Not In Use

    @SerializedName("authorize_employee_id_for_forgive_tax")
    val authorizeEmployeeIdForForgiveTax: Int? = null, //Not In Use

    @SerializedName("authorize_employee_id_for_complementary")
    val authorizeEmployeeIdForComplementary: Int? = null, //Not In Use

    /* ===================== Notes ===================== */

    @SerializedName("customer_notes")
    val customerNotes: String? = null, //enter by user

    @SerializedName("order_notes")
    val orderNotes: String? = null,//Void Order Reason

    /* ===================== Invoice / PDF ===================== */

    @SerializedName("order_pdf_invoice_name")
    val orderPdfInvoiceName: String? = null,

    /* ===================== Lists (ALWAYS LAST) ===================== */

    @SerializedName("order_items")
    var orderItems: List<OrderItemsItem> = emptyList(),

    @SerializedName("order_taxes")
    var orderTaxes: List<OrderTaxesItem> = emptyList(),

    @SerializedName("order_discount")
    var orderDiscount: List<OrderDiscountItem> = emptyList(),

    @SerializedName("order_payment_details")
    val orderPaymentDetails: List<OrderPaymentDetailsItem> = emptyList(),

    @SerializedName("split_option_payments")
    val splitOptionPayments: List<SplitOptionPayments> = emptyList()

) : Parcelable

