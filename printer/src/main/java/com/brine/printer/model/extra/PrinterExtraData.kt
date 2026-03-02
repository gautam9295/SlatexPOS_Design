package com.brine.printer.model.extra


import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class PrinterExtraData(
    @SerializedName("allow_order_type") var allowOrderType: String? = null,
    @SerializedName("branch_id") var branchId: Int? = null,
    @SerializedName("brand_id") var brandId: Int? = null,
    @SerializedName("brand_name") var brandName: String? = null,
    @SerializedName("category_id") var categoryId: String? = null,
    @SerializedName("created_by") var createdBy: Int? = null,
    @SerializedName("created_id") var createdId: Int? = null,
    @SerializedName("created_on") var createdOn: String? = null,
    @SerializedName("invoice_count") var invoiceCount: Int? = null,
    @SerializedName("ip_address") var ipAddress: String? = null,
    @SerializedName("is_accept_invoice") var isAcceptInvoice: String? = null,
    @SerializedName("is_accept_kot") var isAcceptKot: String? = null,
    @SerializedName("is_active") var isActive: String? = null,
    @SerializedName("is_biller_printer_applicable") var isBillerPrinterApplicable: String? = null,
    @SerializedName("is_cashdrawer_print") var isCashdrawerPrint: String? = null,
    @SerializedName("is_delete") var isDelete: String? = null,
    @SerializedName("is_delivery_print") var isDeliveryPrint: String? = null,
    @SerializedName("is_kot_all_menu_access") var isKotAllMenuAccess: String? = null,
    @SerializedName("is_server_print_applicable") var isServerPrintApplicable: String? = null,
    @SerializedName("is_takeaway_print") var isTakeawayPrint: String? = null,
    @SerializedName("kot_category_ids") var kotCategoryIds: String? = null,
    @SerializedName("kot_count") var kotCount: Int? = null,
    @SerializedName("kot_item_ids") var kotItemIds: String? = null,
    @SerializedName("kot_menu_ids") var kotMenuIds: String? = null,
    @SerializedName("mac_address") var macAddress: String? = null,
    @SerializedName("menu_id") var menuId: String? = null,
    @SerializedName("model_name") var modelName: String? = null,
    @SerializedName("model_no") var modelNo: Int? = null,
    @SerializedName("modified_by") var modifiedBy: Int? = null,
    @SerializedName("modified_id") var modifiedId: Int? = null,
    @SerializedName("modified_on") var modifiedOn: String? = null,
    @SerializedName("port_number") var portNumber: String? = null,
    @SerializedName("printer_id") var printerId: Int? = null,
    @SerializedName("printer_name") var printerName: String? = null,
    @SerializedName("printer_page_id") var printerPageId: Int? = null,
    @SerializedName("printer_page_name") var printerPageName: String? = null,
    @SerializedName("printer_ref_name") var printerRefName: String? = null,
    @SerializedName("printer_type") var printerType: Int? = null,
    @SerializedName("printer_type_name") var printerTypeName: String? = null,
    @SerializedName("restaurant_id") var restaurantId: Int? = null,
    @SerializedName("terminal_id") var terminalId: Int? = null,
    @SerializedName("invoice_print_type") var invoicePrintType: String? = null,
    @SerializedName("kot_print_type") var kotPrintType: String? = null,
    @SerializedName("is_test_print") var isTestPrint: Boolean = false,

) : Parcelable