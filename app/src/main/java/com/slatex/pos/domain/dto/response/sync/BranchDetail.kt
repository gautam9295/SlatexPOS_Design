package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "branch_detail")
data class BranchDetail(

    @SerializedName("max_waiting_time_applicable")
    val maxWaitingTimeApplicable: String? = null,

    @SerializedName("country")
    val country: String? = null,

    @SerializedName("is_timecard_authorise_manager_applicable")
    val isTimecardAuthoriseManagerApplicable: String? = null,

    @SerializedName("city")
    val city: String? = null,

    @SerializedName("currency_symbol")
    val currencySymbol: String? = null,

    @SerializedName("currency_code")
    val currencyCode: String? = null,

    @SerializedName("currency_text")
    val currencyText: String? = null,

    @SerializedName("currency_text_second")
    val currencyTextSecond: String? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("vat_number")
    val vatNumber: String? = null,

    @SerializedName("is_extra_charge_takeaway_delivery")
    val isExtraChargeTakeawayDelivery: String? = null,

    @SerializedName("is_bar_available")
    val isBarAvailable: String? = null,

    @SerializedName("tin_number")
    val tinNumber: String? = null,

    @SerializedName("is_clockin_clockout_applicable")
    val isClockinClockoutApplicable: String? = null,

    @SerializedName("is_forgive_tax_applicable")
    val isForgiveTaxApplicable: String? = null,

    @SerializedName("is_allow_order_without_breakin")
    val isAllowOrderWithoutBreakin: String? = null,

    @SerializedName("branch_id")
    @PrimaryKey(autoGenerate = true) val branchId: Int? = null,

    @SerializedName("max_waiting_time")
    val maxWaitingTime: String? = null,

    @SerializedName("branch_contact_numbers")
    val branchContactNumbers: String? = null,

    @SerializedName("is_takeaway_customer_popup_display")
    val isTakeawayCustomerPopupDisplay: String? = null,

    @SerializedName("is_summary_kot_print")
    val isSummaryKotPrint: String? = null,

    @SerializedName("street1")
    val street1: String? = null,

    @SerializedName("street2")
    val street2: String? = null,

    @SerializedName("state")
    val state: String? = null,

    @SerializedName("landmark")
    val landmark: String? = null,

    @SerializedName("is_allow_order_without_clockin")
    val isAllowOrderWithoutClockin: String? = null,

    @SerializedName("is_send_notify_sms_applicable")
    val isSendNotifySmsApplicable: Int? = null,

    @SerializedName("is_indivisual_kot_print")
    val isIndivisualKotPrint: String? = null,

    @SerializedName("branch_menu_last_updated_on")
    val branchMenuLastUpdatedOn: String? = null,

    @SerializedName("service_tax_number")
    val serviceTaxNumber: String? = null,

    @SerializedName("branch_email_address")
    val branchEmailAddress: String? = null,

    @SerializedName("is_waiting_reservation_applicable")
    val isWaitingReservationApplicable: String? = null,

//	@SerializedName("is_auto_invoice_print")
//	val isAutoInvoicePrint: String? = null,
//
//	@SerializedName("is_seat_invoice")
//	val isSeatInvoice: String? = null,

    @SerializedName("is_take_away_delivery_applicable")
    val isTakeAwayDeliveryApplicable: String? = null,

    @SerializedName("branch_website")
    val branchWebsite: String? = null,

    @SerializedName("table_color_code")
    val tableColorCode: String? = null,

    @SerializedName("zipcode")
    val zipcode: String? = null,

    @SerializedName("is_table_wise_menu_applicable")
    val isTableWiseMenuApplicable: String? = null,

    @SerializedName("is_branch_online_active")
    val isBranchOnlineActive: String? = null,

    @SerializedName("gst_number")
    val gstNumber: String? = null,

    @SerializedName("branch_legal_email_address")
    val branchLegalEmailAddress: String? = null,

    @SerializedName("gratuity_taxable_type")
    val gratuityTaxableType: String? = null,
    /*  (0 = Disable Gratuity , 1 = Taxable (Gratuity amount apply all taxes), 2 = Not Taxable -(Gratuity amount not apply any taxes))*/

    @SerializedName("other_charges_type")
    val otherChargesType: String? = null,
    /* (0 = Disable Other Charges, 1 = Taxable (other charges (packaging,delivery) amount apply all taxes), 2 = Not Taxable -(other charges (packaging,delivery) amount not apply any taxes))*/

    @SerializedName("default_packaging_charges")
    val defaultPackagingCharges: String? = null,

    @SerializedName("default_delivery_charges")
    val defaultDeliveryCharges: String? = null,


    @SerializedName("android_date_format")
    val androidDateFormat: String? = null,

    @SerializedName("round_type_amount")
    val roundTypeAmount: String? = null,
    /*0 = Full Round off 10.5 = 11, 1 = Round up - 10.5054  = 10.51, 2 = Round down 10.50555 =10.50*/

    @SerializedName("is_display_course_applicable")
    val isDisplayCourseApplicable: String? = null,
    /*1  Display Course name in Item Cart  0 = Do not display course name*/


    @SerializedName("is_test_order_mode")
    val isTestOrderMode: String? = null,
    /*1  Display Course name in Item Cart  0 = Do not display course name*/

    @SerializedName("time_zone")
    val timeZone: String? = null,

    @SerializedName("allow_cashdrawer_payment_ids")
    val allowCashdrawerPaymentIds: String? = null,

    @SerializedName("m_module_list_id")
    val mModuleListId: String? = null,

    @Embedded
    @SerializedName("schedule")
    val schedule: BranchSchedule? = null,

    @SerializedName("online_order_print_terminal_id")
    val onlineOrderPrintTerminalId: Int? = null,

    @SerializedName("allow_advance_order_days")
    val allowAdvanceOrderDays: Int? = null,

    ) : Parcelable {
    @Ignore
    @SerializedName("demonitisation_currency")
    val demonitisationcurrency: List<String> = emptyList()

    @Ignore
    @SerializedName("default_preparation_time")
    val defaultPreparationTime: String? = null

    @Ignore
    @SerializedName("customer_info_validation")
    val customerInfoValidation: String? = null

    @Ignore
    @SerializedName("generate_ticket_no_type")
    val generateTicketNoType: String? = null
    @Ignore
    @SerializedName("is_auto_accept_order_applicable")
    val isAutoAcceptOrderApplicable : String? = null

    @Ignore
    @SerializedName("is_giftcard_refund_applicable")
    val isGiftcardRefundApplicable : String? = "0"
}