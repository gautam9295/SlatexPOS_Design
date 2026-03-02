package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class SyncResponse(


    @SerializedName("branch_detail")
    val branchDetail: BranchDetail? = null,

    @SerializedName("terminal_details")
    val terminalDetails: TerminalDetails? = null,

    @SerializedName("emp_list")
    val empList: List<EmpList>? = null,

    /*  @SerializedName("emp_list")
      val roleAccess: List<RoleAccess> = ArrayList(),*/

    @SerializedName("emp_finger_print_zip")
    val empFingerPrintZip: String? = null,

    @SerializedName("menu_detail")
    val menuDetail: MenuDetail? = null,

    /* @SerializedName("printer_setting_detail")
     val printerSettingDetail: PrinterSettingDetail? = null,*/

    @SerializedName("floor_detail")
    val floorList: List<FloorList>? = null,

    @SerializedName("user_detail")
    val userList: List<UserDetails>? = null,

    @SerializedName("table_detail")
    val tableDetail: List<TableList>? = null,

    @SerializedName("reason_list")
    val reasonList: List<ReasonList>? = null,

    @SerializedName("split_option")
    val splitOptionList: List<SplitOptionList>? = null,

    @SerializedName("course_list")
    val courseList: List<CourseList>? = null,

    @SerializedName("order_type_list")
    val orderTypeList: List<OrderTypeList>? = null,

    @SerializedName("role_access")
    val roleAccess: List<RoleAccess>? = null,

    @SerializedName("printer_detail")
    val printerDetail: List<PrinterDetail>? = null,

    @SerializedName("driver_details")
    val driverDetails: List<DriverDetail>? = null,

    @SerializedName("tax_details")
    val taxDetails: List<TaxDetails>? = null,

    @SerializedName("driver_setting")
    val driverSetting: List<DriverSetting>? = null,

    @SerializedName("payment_list")
    val paymentDetails: List<PaymentDetails>? = null,

    @SerializedName("gratuity_details")
    val gratuityDetails: List<GratuityDetails>? = null,

    @SerializedName("tips_list")
    val tipsList: List<TipsList>? = null,

    @SerializedName("tender_price_details")
    val tenderPriceDetail: List<Double>? = null,

    @SerializedName("kot_setting")
    val kotSetting: KotSetting? = null,

    @SerializedName("invoice_setting")
    val invoiceSetting: InvoiceSetting? = null,

    @SerializedName("customer_profile")
    val customerProfile: List<CustomerProfileItem>? = null,

    @SerializedName("master_order_mode")
    val masterOrderMode: List<OrderMode>? = null,

    @SerializedName("promotional_offers")
    val promotionalOffers: List<PromotionalOffers>? = null,

    ) : Parcelable