package com.slatex.pos.domain.order.models.cart

import android.os.Parcelable
import androidx.compose.runtime.Stable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
data class ItemExtraModel(

    @SerializedName("stepId")
    var stepId: Int = 0, // parent Category Id

    @SerializedName("stepName")
    var stepName: String = "", // parent Category Name

    @SerializedName("childStepId")
    var childStepId: Int = 0,// child Category Id

    @SerializedName("childStepName")
    var childStepName: String = "", // child Category Name

    @SerializedName("branchExtraIngredientCategoryStepsItemId")
    var branchExtraIngredientCategoryStepsItemId: Int = 0, // Parent Item Id

    @SerializedName("extraIngredientName")
    var extraIngredientName: String = "",

    @SerializedName("branchExtraIngredientPriceForParentItemId")
    var branchExtraIngredientPriceForParentItemId: Int = 0, // Child Item Id


    @SerializedName("extraIngredientParentName")
    var extraIngredientParentName: String = "",

    @SerializedName("isPriceApplicable")
    var isPriceApplicable: Int = 0,

    @SerializedName("isQuantityApplicable")
    var isQuantityApplicable: String = "",

    @SerializedName("price")
    var price: Double = 0.0,

    @SerializedName("priceType")
    var priceType: Int = 0,

    @SerializedName("extraQty")
    var extraQty: Int = 1,

    @SerializedName("quantityPrice")
    var quantityPrice: Double = 0.0,

    @SerializedName("isChild")
    var isChild: Boolean = false,

    @SerializedName("branchItemSizeId")
    var branchItemSizeId: Int = 0,

    @SerializedName("sequence")
    var sequence: Int = 0,

    @SerializedName("localGenerateOrderItemsStepId")
    var localGenerateOrderItemsStepId: String = ""

) : Parcelable
