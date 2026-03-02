package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "branch_step_ref")
data class BranchStepRef(
    @SerializedName("branch_items_steps_id")
    @PrimaryKey(autoGenerate = true) val branchItemsStepsId: Int? = 0,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = 0,

    @SerializedName("branch_id")
    val branchId: Int? = 0,

    @SerializedName("menu_item_id")
    val menuItemId: Int? = 0,

    @SerializedName("category_step_id")
    val categoryStepId: Int? = 0,

    @SerializedName("sequence")
    val sequence: Int? = 0,

    @SerializedName("is_parent")
    val isParent: String? = null,

    @SerializedName("parent_category_step_id")
    val parentCategoryStepId: Int? = 0,
) : Parcelable