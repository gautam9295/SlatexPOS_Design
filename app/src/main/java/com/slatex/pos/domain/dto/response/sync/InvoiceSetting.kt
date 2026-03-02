package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class InvoiceSetting(
    @SerializedName("printer_setting_id")
    val printerSettingId: Int = 0,

    @SerializedName("restaurant_id")
    val restaurantId: Int = 0,

    @SerializedName("branch_id")
    val branchId: Int = 0,

    @SerializedName("restaurant_show")
    val restaurantShow: String? = null,

    @SerializedName("restaurant_alignment")
    val restaurantAlignment: String? = null,

    @SerializedName("branch_show")
    val branchShow: String? = null,

    @SerializedName("branch_alignment")
    val branchAlignment: String? = null,

    @SerializedName("address_show")
    val addressShow: String? = null,

    @SerializedName("address_detail")
    val addressDetail: String? = null,

    @SerializedName("address_alignment")
    val addressAlignment: String? = null,

    @SerializedName("mobile_no_show")
    val mobileNoShow: String? = null,

    @SerializedName("mobile_no_alignment")
    val mobileNoAlignment: String? = null,

    @SerializedName("email_show")
    val emailShow: String? = null,

    @SerializedName("email_alignment")
    val emailAlignment: String? = null,

    @SerializedName("website_show")
    val websiteShow: String? = null,

    @SerializedName("website_alignment")
    val websiteAlignment: String? = null,

    @SerializedName("order_start_date_show")
    val orderStartDateShow: String? = null,

    @SerializedName("order_start_date_alignment")
    val orderStartDateAlignment: String? = null,

    @SerializedName("invoice_date_show")
    val invoiceDateShow: String? = null,

    @SerializedName("invoice_date_alignment")
    val invoiceDateAlignment: String? = null,

    @SerializedName("invoice_title")
    val invoiceTitle: String? = null,

    @SerializedName("invoice_no_show")
    val invoiceNoShow: String? = null,

    @SerializedName("invoice_no_alignment")
    val invoiceNoAlignment: String? = null,

    @SerializedName("ticket_no_show")
    val ticketNoShow: String? = null,

    @SerializedName("price_show")
    val priceShow: String? = null,

    @SerializedName("is_display_customer_info")
    val isCustomerInfoDisplay: String? = null,

    @SerializedName("ordered_items")
    val orderedItems: String? = null,

    @SerializedName("kot_ids_show")
    val kotIdsShow: String? = null,

    @SerializedName("modifiers_show")
    val modifiersShow: String? = null, // 0= Show, 1=Hide, 2=Show Name In Bold, 3=Show Modifiers Item Only

    @SerializedName("is_display_transaction_summary")
    val isDisplayTransactionSummary: String? = null,

    @SerializedName("service_tax_no_show")
    val serviceTaxNoShow: String? = null,

    @SerializedName("service_tax_no_alignment")
    val serviceTaxNoAlignment: String? = null,

    @SerializedName("vat_no_show")
    val vatNoShow: String? = null,

    @SerializedName("vat_no_alignment")
    val vatNoAlignment: String? = null,

    @SerializedName("gst_no_show")
    val gstNoShow: String? = null,

    @SerializedName("gst_no_alignment")
    val gstNoAlignment: String? = null,

    @SerializedName("is_print_logo")
    val isPrintLogo: String? = null,

    @SerializedName("amont_in_word_show")
    val amontInWordShow: String? = null,

    @SerializedName("footer_message_show")
    val footerMessageShow: String? = null,

    @SerializedName("footer_message")
    val footerMessage: String? = null,

    @SerializedName("footer_message_alignment")
    val footerMessageAlignment: String? = null,

    @SerializedName("is_failed_print_popup_applicable")
    val isFailedPrintPopupApplicable: String? = null,

    @SerializedName("font_size")
    val fontSize: String? = null,

    @SerializedName("is_auto_invoice_print")
    val isAutoInvoicePrint: String? = null,

    @SerializedName("is_seat_invoice")
    val isSeatInvoice: String? = null,

    @SerializedName("is_invoice_server_name_display")
    val isInvoiceServerNameDisplay: String? = null,

    @SerializedName("is_giftcard_print_authorization_slip")
    val isGiftcardPrintAuthorizationSlip: String? = null,
    /*1 = Giftcard Print Authorization On Slip, 0 = Normal*/

    @SerializedName("is_giftcard_number_display")
    val isGiftcardNumberDisplay: String? = null,
    /*1 = Full Giftcard No, 2 = Last 4 Digit Display, 0 = Do not Display Giftcard no*/

) : Parcelable