package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "order_taxes")
data class OrderTaxesItem(
    @SerializedName("order_tax_room_id")
    @PrimaryKey(autoGenerate = true) var orderTaxRoomId: Int? = null,

    @SerializedName("tax_amount")
    var taxAmount: Double? = null,

    @SerializedName("local_generate_order_taxes_id")
    val localGenerateOrderTaxesId: String? = null,

    @SerializedName("order_date_time")
    var orderDateTime: String? = null,

    @SerializedName("item_id")
    var itemId: Int? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("tax_name")
    var taxName: String? = null,

    @SerializedName("session_id")
    var sessionId: String? = null,

    @SerializedName("group_tax_id")
    var groupTaxId: String? = null,

    @SerializedName("m_taxes_id")
    var mTaxesId: Int? = null,

    @SerializedName("branch_tax_ref_id")
    var branchTaxRefId: Int? = null,

    @SerializedName("order_item_id")
    val orderItemId: Int? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("tax_percentage")
    var taxPercentage: Double? = null,

    @SerializedName("order_taxes_id")
    var orderTaxesId: Int? = null,

    @SerializedName("local_generate_order_item_id")
    var localGenerateOrderItemId: String? = null,

    @SerializedName("order_id")
    val orderId: Int? = null,


    /*@SerializedName("is_tax_calculate")
    var isTaxEnabled: Boolean = false,*/

    @SerializedName("is_tax_calculate")
    var isTaxCalculate: Int = 0,

    @SerializedName("depencies_service_charge_ids")
    var dependentIds: String? = null,

    @SerializedName("sequence")
    val sequence: Int? = null,

    @SerializedName("depencies_tax_amount")
    var dependentAmt: Double = 0.0,


    val taxRefId: Int? = null,
    //var dependentIds:String = "",
    var menuId: String = "",
    //var dependentAmt:Double = 0.0
) : Parcelable {
    var isTaxEnabled: Boolean
        get() = isTaxCalculate == 1  // ✅ Convert to Boolean
        set(value) {
            isTaxCalculate = if (value) 1 else 0 // ✅ Convert back to Int
        }
}