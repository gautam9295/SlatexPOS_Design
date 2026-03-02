package com.slatex.pos.domain.order.models.cart

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class ItemTaxModel(

    @SerializedName("orderTaxRoomid")
    var orderTaxRoomId: Int = 0,

    @SerializedName("itemTaxID")
    var itemTaxID: Int = 0,

    @SerializedName("itemTax")
    var itemTax: Double = 0.0,

    @SerializedName("itemTaxName")
    var itemTaxName: String = "",

    @SerializedName("itemTaxPercentage")
    var itemTaxPercentage: Double = 0.0,

    @SerializedName("itemTaxBranchId")
    var itemTaxBranchId: Int = 0,

    @SerializedName("taxRefId")
    var taxRefId: Int = 0,

    @SerializedName("dependentIds")
    var dependentIds: String = "",

    @SerializedName("groupTaxId")
    var groupTaxId: String = "",

    @SerializedName("dependentAmount")
    var dependentAmount: Double = 0.0,

    @SerializedName("menuId")
    var menuId: String = "",

    @SerializedName("isTaxEnable")
    var isTaxEnable: Boolean = true,

    @SerializedName("sequence")
    var sequence: Int = 0

) : Parcelable
