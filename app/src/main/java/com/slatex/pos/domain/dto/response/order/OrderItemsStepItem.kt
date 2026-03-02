package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "order_step_item")
data class OrderItemsStepItem(
    @SerializedName("order_stepItem_room_id")
    @PrimaryKey(autoGenerate = true) val orderStepItemRoomId: Int? = null,

    @SerializedName("is_price_applicable")
    val isPriceApplicable: Int? = null,

    @SerializedName("quantity")
    val quantity: Int? = null,

    @SerializedName("child_step_id")
    val childStepId: Int? = null,

    @SerializedName("is_quantity_applicable")
    val isQuantityApplicable: String? = null,
    /*'1 = Quantity Applicable, 0 = Not Applicable'*/

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("extra_ingredient_parent_name")
    val extraIngredientParentName: String? = null,

    @SerializedName("step_id")
    val stepId: Int? = null,

    @SerializedName("extra_ingredient_name")
    val extraIngredientName: String? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("step_name")
    val stepName: String? = null,

    @SerializedName("price")
    val price: Double? = null,

    @SerializedName("child_step_name")
    val childStepName: String? = null,

    @SerializedName("price_type")
    val priceType: String? = null,
    /*0 = Regular, 1 = Left Price, 2 = Right Price, 3 = Whole*/

    @SerializedName("terminal_id")
    val terminalId: Int? = null,

    @SerializedName("quantity_price")
    val quantityPrice: Double? = null,

    @SerializedName("local_generate_order_items_step_id")
    val localGenerateOrderItemsStepId: String? = null,

    @SerializedName("local_generate_order_item_id")
    val localGenerateOrderItemId: String? = null,

    @SerializedName("branch_extra_ingredient_category_steps_item_id")
    val branchExtraIngredientCategoryStepsItemId: Int? = null,

    @SerializedName("branch_extra_ingredient_price_for_parent_item_id")
    val branchExtraIngredientPriceForParentItemId: Int? = null,

    @SerializedName("branch_item_size_id")
    val branchItemSizeId: Int? = null,
    /*Size fro used above id */

    @SerializedName("sequence")
    val sequence: Int? = 0,

    //var sequence: Int?  = 0

) : Parcelable