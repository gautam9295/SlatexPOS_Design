package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
@Stable
@Parcelize
@Entity(
    tableName = "order_details",
)
data class OrderDetailsItem(

    @PrimaryKey
    @SerializedName("session_id")
    val sessionId: String,

    @SerializedName("order_type")
    var orderType: String,

    @SerializedName("m_order_mode_id")
    var mOrderModeId: Int? = null, //  1 = pos, 2 = website

    @SerializedName("m_order_mode_name")
    var mOrderModeName: String? = null, //  1 = pos, 2 = website

    @SerializedName("invoice_print_count")
    val invoicePrintCount: Int? = null,

    @SerializedName("total_discount")
    var totalDiscount: Double? = null,

    @SerializedName("city")
    var city: String? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("user_name")
    var userName: String? = null,

    @SerializedName("table_id")
    var tableId: Int? = null,

    @SerializedName("sub_total_bill")
    var subTotalBill: Double? = null,

    @SerializedName("total_bill")
    var totalBill: Double? = null,

    @SerializedName("total_order_tax")
    var totalOrderTax: Double? = null,

    @SerializedName("city_name")
    val cityName: String? = null,

    @SerializedName("branch_id")
    var branchId: Int? = null,

    @SerializedName("ticket_no")
    var ticketNo: String? = null,

    @SerializedName("user_delivery_latitude")
    val userDeliveryLatitude: String? = null,

    @SerializedName("state")
    val state: String? = null,

    @SerializedName("landmark")
    var landmark: String? = null,

    @SerializedName("terminal_id")
    var terminalId: Int? = null,

    @SerializedName("pincode")
    var pincode: String? = null,

    @SerializedName("authorize_employee_id_for_complementary")
    val authorizeEmployeeIdForComplementary: Int? = null,

    @SerializedName("order_date_time")
    var orderDateTime: String? = null,

    @SerializedName("order_start_time")
    var orderStartTime: String? = null,

    @SerializedName("user_delivery_longitude")
    val userDeliveryLongitude: String? = null,

    @SerializedName("payment_status")
    var paymentStatus: Int? = null,

    @SerializedName("invoice_no")
    var invoiceNo: String? = null,

    @SerializedName("is_accept_order")
    var isAcceptOrder: String = "1",

    @SerializedName("customer_notes")
    var customerNotes: String? = null,

    @SerializedName("authorize_employee_id_for_forgive_tax")
    val authorizeEmployeeIdForForgiveTax: Int? = null,

    @SerializedName("street_1")
    var street1: String? = null,

    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("packaging_charges_amount_or_percent")
    var packagingChargesAmountOrPercent: String? = null,
    /*0-No Charges ,1-Amount , 2-Percent*/

    @SerializedName("packaging_charges_value")
    var packagingChargesValue: Double? = null,

    @SerializedName("packaging_total_charges")
    var packagingTotalCharges: Double? = null,

    @SerializedName("delivery_charges_amount_or_percent")
    var deliveryChargesAmountOrPercent: String? = null,

    @SerializedName("delivery_charges_value")
    var deliveryChargesValue: Double? = null,

    @SerializedName("delivery_total_charges")
    var deliveryTotalCharges: Double? = null,

    @SerializedName("is_order_forgive_tax")
    val isOrderForgiveTax: String? = null,

    @SerializedName("employee_id")
    var employeeId: Int? = null,

    @SerializedName("street_2")
    val street2: String? = null,

    @SerializedName("round_of_bill_amount")
    var roundOfBillAmount: Double? = null,

    @SerializedName("phone_number")
    var phoneNumber: String? = null,

    @SerializedName("order_pdf_invoice_name")
    var orderPdfInvoiceName: String? = null,

    @SerializedName("order_accept_date_time")
    var orderAcceptDateTime: String? = null,

    @SerializedName("order_id")
    val orderId: Int? = null,

    @SerializedName("seating_capacity")
    var seatingCapacity: Int = 0,

    @SerializedName("local_generate_order_id")
    val generateOrderId: String = "",

    @SerializedName("email")
    var email: String? = null,

    @SerializedName("is_later_order")
    var isLaterOrder: String? = "0",

    @SerializedName("order_collection_datetime")
    var orderCollectionDatetime: String? = null,

    @SerializedName("order_notes")
    var orderNotes: String? = null,
    /*Order Notes is Void Order Notes*/

    @SerializedName("is_test_order_mode")
    var isTestOrderMode: String? = null,

    @SerializedName("split_option_payments")
    val splitOptionPayments: String? = null,

    @SerializedName("is_quick_order")
    val isQuickOrder: String? = null,


) : Parcelable {
    @Ignore
    val status: Boolean = false

    @Ignore
    var tableName: String = ""
}