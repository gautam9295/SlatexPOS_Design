package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class KotSetting(
    @SerializedName("font_size")
    val fontSize: String? = null,

    @SerializedName("ordered_items")
    val orderedItems: String? = null,

    @SerializedName("is_space_between_item")
    val isSpaceBetweenItem: String? = null,

    @SerializedName("is_line_between_item")
    val isLineBetweenItem: Int? = null,

    @SerializedName("is_left_right_space_line")
    val isLeftRightSpaceLine: String? = null,

    @SerializedName("leave_extra_space_on_the_top")
    val leaveExtraSpaceOnTheTop: String? = null,

    @SerializedName("is_kot_stepname_display")
    val isKotStepnameDisplay: String? = null,// 0= Show, 1=Hide, 2=Show Name In Bold, 3=Show Modifiers Item Only

    @SerializedName("is_kot_customer_info_display")
    val isKotCustomerDisplay: String? = null, // 0= Hide, 1=Top side, 2=Bottom Side

    @SerializedName("is_kot_printer_name_display")
    val isKotPrinterNameDisplay: String? = null,

    @SerializedName("is_kot_server_name_display")
    val isKotServerNameDisplay: String? = null,

    @SerializedName("is_display_invoice_no")
    val isDisplayInvoiceNo: String? = null,

    @SerializedName("is_print_cancel_kot")
    val isPrintCancelKot: String? = null,

    @SerializedName("is_consolidate_applicable")
    val isConsolidateApplicable: String? = null, // 1= Combine else split by kot id

    @SerializedName("is_kot_line_between_stepname")
    val isKotLineBetweenStepName: String? = null, // 1= Combine else split by kot id

    @SerializedName("is_future_order_kot_type")
    val isFutureOrderKotType: String? = null, // (0 = Order Time, 1 = Schedule Time Print)

    @SerializedName("is_kot_number_of_pax_display")
    val isKotNumberOfPaxDisplay: String? = null, // (0 = Not Display, 1 = Display Number of PAX)

) : Parcelable