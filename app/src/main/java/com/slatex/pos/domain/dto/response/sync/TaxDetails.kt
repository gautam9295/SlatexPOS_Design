package com.slatex.pos.domain.dto.response.sync

import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Stable
@Parcelize
@Entity(tableName = "tax_detail")
data class TaxDetails(

    @SerializedName("tax_ref_id")
	@PrimaryKey(autoGenerate = true) var taxRefId: Int? = null,

    @SerializedName("branch_tax_ref_id")
	 var branchTaxRefId: Int? = null,

    @SerializedName("reference_name")
	val referenceName: String? = null,

    @SerializedName("is_tax_apply_for_online_cash_order")
	val isTaxApplyForOnlineCashOrder: String? = null,

    @SerializedName("restaurant_id")
	var restaurantId: Int? = null,

    @SerializedName("master_payment_id")
	val masterPaymentId: Int? = null,

    @SerializedName("is_all_table_applicable")
	val isAllTableApplicable: String? = null,

    @SerializedName("m_taxes_id")
	var mTaxesId: Int? = null,

    @SerializedName("sequence")
	var sequence: Int? = null,

    @SerializedName("is_auto_apply_gratuity")
	val isAutoApplyGratuity: String? = null,

    @SerializedName("depencies_service_charge_ids")
    var depenciesServiceChargeIds: String? = null,

    @SerializedName("display_name")
	var displayName: String? = null,

    @SerializedName("is_all_menu_applicable")
	val isAllMenuApplicable: String? = null,

    @SerializedName("gratuity_minimum_bill")
	val gratuityMinimumBill: Int? = null,

    @SerializedName("menu_ids")
	var menuIds: String? = null,

    @SerializedName("group_tax_id")
	var groupTaxId: String? = null,

    @SerializedName("tax_percent")
	var taxPercent: Double? = null,

    @SerializedName("branch_id")
    var branchId: Int? = null,

    @SerializedName("tax_type")
	val taxType: String? = null,

    @SerializedName("table_ids")
	val tableIds: String? = null,

    @SerializedName("is_tax_apply_for_payment_mode")
	val isTaxApplyForPaymentMode: String? = null,

    @SerializedName("gratuity_minimum_guest")
	val gratuityMinimumGuest: Int? = null,

    var totalAmountAfterTax:Double = 0.00,
    var isTaxEnabled:Boolean = true
) : Parcelable