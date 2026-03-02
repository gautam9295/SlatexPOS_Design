package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "menu_category_list")
data class CategoryListItem(

    @SerializedName("category_id")
    @PrimaryKey
    val categoryId: Int,

    @SerializedName("menu_id")
    val menuId: Int,

    @SerializedName("restaurant_id")
    val restaurantId: Int,

    @SerializedName("branch_id")
    val branchId: Int,

    @SerializedName("modified_on")
    val modifiedOn: String? = null,

    @SerializedName("category_name")
    val categoryName: String? = null,

    @SerializedName("is_active")
    val isActive: String? = null,

    @SerializedName("master_category_id")
    val masterCategoryId: Int? = null,

    @SerializedName("category_bg_color")
    val categoryBgColor: String? = null,

    @SerializedName("food_type")
    val foodType: String? = null,

    @SerializedName("approved_date")
    val approvedDate: String? = null,

    @SerializedName("created_by")
    val createdBy: Int? = null,

    @SerializedName("creater_id")
    val createrId: Int? = null,

    @SerializedName("category_order")
    val categoryOrder: Int? = null,

    @SerializedName("is_delete")
    val isDelete: String? = null,

    @SerializedName("parent_category_id")
    val parentCategoryId: Int? = null,

    @SerializedName("category_image")
    val categoryImage: String? = null,

    @SerializedName("approved_by")
    val approvedBy: Int? = null,

    @SerializedName("created_on")
    val createdOn: String? = null,

    @SerializedName("rejected_reason")
    val rejectedReason: String? = null,

    @SerializedName("branch_ids")
    val branchIds: String? = null,

    @SerializedName("modified_by")
    val modifiedBy: Int? = null,

    @SerializedName("modifier_id")
    val modifierId: Int? = null,

    @SerializedName("is_approved")
    val isApproved: String? = null,
) : Parcelable