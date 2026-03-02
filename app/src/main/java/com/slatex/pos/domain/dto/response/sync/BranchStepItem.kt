package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
@Stable
@Parcelize
@Entity(tableName = "branch_step_item")
data class BranchStepItem(
    @SerializedName("branch_extra_ingredient_category_steps_item")
    @PrimaryKey
    val branchExtraIngredientCategoryStepsItem: Int, //Unique Key

    @SerializedName("branch_extra_ingredient_category_steps_id")
    val branchExtraIngredientCategoryStepsId: Int? = 0, //Parent category step id

    @SerializedName("restaurant_id")
    val restaurantId: Int? = 0,

    @SerializedName("branch_id")
    val branchId: Int? = 0,

    @SerializedName("extra_ingredient_name")
    val extraIngredientName: String? = null,

    @SerializedName("restaurant_master_item_id")
    val restaurantMasterItemId: Int? = 0,

    @SerializedName("price")
    var price: Double? = 0.0,

    @SerializedName("price_delivery")
    val priceDelivery: Double? = 0.0,

    @SerializedName("price_takeaway")
    val priceTakeaway: Double? = 0.0,

    @SerializedName("left_price")
    val leftPrice: Double? = 0.0,

    @SerializedName("right_price")
    val rightPrice: Double? = 0.0,

    @SerializedName("is_of_child_category")
    val isOfChildCategory: Int? = 0,

    @SerializedName("parent_id")
    val parentId: Int? = 0,

    @SerializedName("is_price_applicable")
    val isPriceApplicable: String? = null,

    @SerializedName("is_auto_selected_item")
    val isAutoSelectedItem: String? = null,

    @SerializedName("sequence")
    val sequence: Int? = 0,

//    @SerializedName("parent_branch_extra_ingredient_category_steps_item")
//    val parentBranchExtraIngredientCategoryStepsItem: Int? = 0,

    @SerializedName("extra_ingredient_description")
    val extraIngredientDescription: String? = "",

    @SerializedName("is_leaker_applicable")
    val isLeakerApplicable: String? = "",

    @SerializedName("name_for_customer")
    val nameForCustomer: String? = "",

    @SerializedName("max_free_item")
    val maxFreeItem: Int? = 0,

    @SerializedName("is_quantity_applicable")
    val isQuantityApplicable: String? = "",

    @SerializedName("is_not_applicable")
    val isNotApplicable: String? = "",

    @SerializedName("available_stock_count")
    val availableStockCount: Int? = 0,

    @SerializedName("is_active")
    val isActive: String? = "",

    @SerializedName("is_delete")
    val isDelete: String? = "",

    @SerializedName("modified_by")
    val modifiedBy: Int? = 0,

    @SerializedName("modified_on")
    val modifiedOn: String? = null,

    @SerializedName("created_by")
    val createdBy: Int? = 0,

    @SerializedName("created_on")
    val createdOn: String? = null,

    var isSelected : Boolean = false,

    @SerializedName("child_items_temp")
    var childItems : List<BranchStepPriceItem> = emptyList(), //This is For Child Category's Items

//    var isSelected: Boolean = false,
    var quantity: Int = 1,
//    var childrens: List<BranchStepPriceItem> = emptyList(),
    var isPriceCalculate: Boolean = true,
    var freeQty: Int = 0,


    ) : Parcelable {
    val formattedPrice: String
        get() = String.format("%.2f", price ?: 0.00)
}
