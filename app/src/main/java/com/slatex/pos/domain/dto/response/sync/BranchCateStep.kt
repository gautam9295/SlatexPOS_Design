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
@Entity(tableName = "branch_cate_step")
data class BranchCateStep (
    @SerializedName("branch_extra_ingredient_category_steps_id")
    @PrimaryKey
    val branchExtraIngredientCategoryStepsId: Int, //Unique of each

    @SerializedName("parent_extra_ingredient_category_steps")
    val parentExtraIngredientCategorySteps: Int? = 0, // for reference to parent category if this is child category

    @SerializedName("restaurant_id")
    val restaurantId: Int? = 0,

    @SerializedName("branch_id")
    val branchId: Int? = 0,

    @SerializedName("display_name")
    val displayName: String? = null,

    @SerializedName("reference_name")
    val referenceName: String? = null,

    @SerializedName("multi_selection_or_single_selection")
    val multiSelectionOrSingleSelection: String? = null,//1=single,2=multi

    @SerializedName("price_applicable")
    val priceApplicable: String? = null,

    @SerializedName("minimum_item")
    val minimumItem: Int? = 0,

    @SerializedName("maximum_item")
    val maximumItem: Int? = 0,

    @SerializedName("max_free_item")
    val maxFreeItem: Int? = 0,

    @field:SerializedName("is_max_free_item_level")
    val isMaxFreeItemLevel: String? = null, //0 = Category level, 1 = Item level

    @SerializedName("is_mandetory")
    val isMandetory: String? = null,

    @SerializedName("is_parent")
    val isParent: String? = null,

    @SerializedName("is_test_level_applicable")
    val isTestLevelApplicable: String? = null,

    @SerializedName("is_hide_price_for_customer")
    val isHidePriceForCustomer: String? = null,

    @SerializedName("notes")
    val notes: String? = null,

//    @SerializedName("parent_extra_ingredient_steps_id")
//    val parentExtraIngredientStepsId: Int? = 0,
//
//    @SerializedName("parent_import_category_steps_id")
//    val parentImportCategoryStepsId: Int? = 0,
//
//    @SerializedName("from_import_category_steps_id")
//    val fromImportCategoryStepsId: Int? = 0,

    @SerializedName("is_mark_as_size_matrix")
    val isMarkAsSizeMatrix: String? = null,

    @SerializedName("is_active")
    val isActive: String? = null,

    @SerializedName("is_delete")
    val isDelete: String? = null,

    @SerializedName("modified_by")
    val modifiedBy: Int? = 0,

    @SerializedName("modified_on")
    val modifiedOn: String? = null,

    @SerializedName("created_by")
    val createdBy: Int? = 0,

    @SerializedName("created_on")
    val createdOn: String? = null,

    var isSelected: Boolean = false,
    var enable: Boolean = false,

    @SerializedName("parent_items_temp")
    var parentItems : List<BranchStepItem> = emptyList(), //This is For Parent Category's Items

): Parcelable {

    @IgnoredOnParcel
    var isExpanded: Boolean = false

}