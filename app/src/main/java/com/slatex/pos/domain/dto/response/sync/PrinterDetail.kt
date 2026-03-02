package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "printer_detail")
data class PrinterDetail (
    @SerializedName("brand_name")
    val brandName: String? = null,

    @SerializedName("model_name")
    val modelName: String? = null,

    @SerializedName("printer_page_name")
    val printerPageName: String? = null,

    @SerializedName("printer_type_name")
    val printerTypeName: String? = null,

    @SerializedName("printer_id")
    @PrimaryKey(autoGenerate = true) val printerId: Int? = 0,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = 0,

    @SerializedName("branch_id")
     val branchId: Int? = 0,

    @SerializedName("printer_ref_name")
    val printerRefName: String? = null,

    @SerializedName("printer_name")
    val printerName: String? = null,

    @SerializedName("mac_address")
    val macAddress: String? = null,

    @SerializedName("ip_address")
    val ipAddress: String? = null,

    @SerializedName("port_number")
    val portNumber: String? = null,

    @SerializedName("brand_id")
    val brandId: Int? = 0,

    @SerializedName("printer_type")
    val printerType: Int? = 0,// 1= Bluetooth, 2 = WIFI, 3 = USB

    @SerializedName("model_no")
    val modelNo: Int? = 0,

    @SerializedName("printer_page_id")
    val printerPageId: Int? = 0,

    @SerializedName("is_accept_kot")
    val isAcceptKot: String? = null,

    @SerializedName("is_price_display")
    val isPriceDisplay: String? = null,

    @SerializedName("is_acceptance_invoice")
    val isAcceptanceInvoice: String? = null,

    @SerializedName("is_printer")
    val isPrinter: String? = null,

    @SerializedName("kot_count")
    val kotCount: Int? = 0,

    @SerializedName("is_kot_individual_quantity")
    val isKotIndividualQuantity: String? = null,

    @SerializedName("is_kot_all_menu_access")
    val isKotAllMenuAccess: String? = null,

    @SerializedName("kot_menu_ids")
    val kotMenuIds: String? = null,

    @SerializedName("kot_category_ids")
    val kotCategoryIds: String? = null,

    @SerializedName("kot_item_ids")
    val kotItemIds: String? = null,

    @SerializedName("is_kot_all_table_access")
    val isKotAllTableAccess: String? = null,

    @SerializedName("kot_associated_table_ids")
    val kotAssociatedTableIds: String? = null,

    @SerializedName("is_kot_price_display")
    val isKotPriceDisplay: String? = null,

    @SerializedName("is_accept_invoice")
    val isAcceptInvoice: String? = null,

    @SerializedName("invoice_count")
    val invoiceCount: Int? = 0,

    @SerializedName("is_invoice_all_table_access")
    val isInvoiceAllTableAccess: String? = null,

    @SerializedName("invoice_associated_table_ids")
    val invoiceAssociatedTableIds: String? = null,

    @SerializedName("is_invoice_price_display")
    val isInvoicePriceDisplay: String? = null,

    @SerializedName("is_kot_request_on")
    val isKotRequeston: String? = null,

    @SerializedName("kot_request_manager_id")
    val kotRequestManagerId: Int? = 0,

    @SerializedName("is_active")
    val isActive: String? = null,

    @SerializedName("is_delete")
    val isDelete: String? = null,

    @SerializedName("is_biller_printer_applicable")
    val isBillerPrinterApplicable: String? = null,

    @SerializedName("is_server_print_applicable")
    val isServerPrintApplicable: String? = null,

    @SerializedName("is_delivery_print")
    val isDeliveryPrint: String? = null,

    @SerializedName("is_takeaway_print")
    val isTakeawayPrint: String? = null,

    @SerializedName("is_cashdrawer_print")
    var isCashdrawerPrint: String? = null,

    @SerializedName("terminal_id")
    val terminalId: Int? = 0,

    @SerializedName("allow_order_type")
    var allowOrderType: String? = null,

    @SerializedName("invoice_print_type")
    var invoicePrintType: String? = null,
    /*0 = Remove From List,
  1 = Assign Printer, 2 = Default, 3 = Auto*/

    @SerializedName("kot_print_type")
    var kotPrintType: String? = null,
    /*0 = Remove From List,
  1 = Assign Printer, 2 = Default, 3 = Auto*/

    //show visible layout
    var isContentVisible: Boolean = false, // Default to false (GONE)

    //for color change
    var type_of_number:Int = 0,
    var value:String = ""

    ): Parcelable