package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "branch_step_price_item")
data class BranchStepPriceItem(
    @SerializedName("branch_extra_ingredient_price_for_parent_item")
    @PrimaryKey
    val branchExtraIngredientPriceForParentItem: Int?=0, //Unique Key

    @SerializedName("extra_ingredient_category_step_id")
    val extraIngredientCategoryStepId: Int? = 0, // Parent Item id


    @SerializedName("extra_ingredient_parent_category_step_id")
    val extraIngredientParentCategoryStepId: Int? = 0,// Child Category Id

    @SerializedName("restaurant_id")
    val restaurantId: Int? = 0,

    @SerializedName("branch_id")
    val branchId: Int? = 0,

    @SerializedName("extra_ingredient_name")
    var extraIngredientName: String? = null,

    @SerializedName("parent_extra_ingredient_id")
    val parentExtraIngredientId: Int? = 0,

    @SerializedName("restaurant_master_item_id")
    val restaurantMasterItemId: Int? = 0,

    @SerializedName("sequence")
    val sequence: Int? = 0,

    @SerializedName("is_price_applicable")
    var isPriceApplicable: String? = "",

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

    @SerializedName("available")
    val available: String? = "",

    @SerializedName("micros_id")
    val microsId: String? = "",

    @SerializedName("is_auto_selected_item")
    val isAutoSelectedItem: String? = "",

    @SerializedName("max_free_item")
    val maxFreeItem: Int? = 0,

    @SerializedName("parent_branch_extra_ingredient_price_for_parent_item")
    val parentBranchExtraIngredientPriceForParentItem: Int? = 0,

    @SerializedName("extra_ingredient_description")
    val extraIngredientDescription: String? = "",

    @SerializedName("is_leaker_applicable")
    val isLeakerApplicable: String? = "",

    @SerializedName("name_for_customer")
    val nameForCustomer: String? = "",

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

    var isSelected: Boolean = false,
    var quantity: Int = 1,
    var freeQty: Int = 0,

    ) : Parcelable