package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "menu_list")
data class MenuListItem(
    @SerializedName("menu_id")
    @PrimaryKey
    val menuId: Int,

    @SerializedName("restaurant_id")
    val restaurantId: Int,

    @SerializedName("branch_id")
    val branchId: Int,

    @SerializedName("menu_description")
	val menuDescription: String? = null,

    @SerializedName("modified_on")
	val modifiedOn: String? = null,

    @SerializedName("menu_order")
	val menuOrder: Int? = null,

    @SerializedName("is_active")
	val isActive: String? = null,

    @SerializedName("master_category_id")
	val masterCategoryId: Int? = null,

    @SerializedName("modified_id")
	val modifiedId: Int? = null,


    @SerializedName("is_add_ons_menu")
	val isAddOnsMenu: String? = null,

    @SerializedName("master_menu_type_id")
	val masterMenuTypeId: String? = null,

    @SerializedName("approved_date")
	val approvedDate: String? = null,

    @SerializedName("menu_image")
	val menuImage: String? = null,

    @SerializedName("created_by")
	val createdBy: Int? = null,

    @SerializedName("parent_menu_id")
	val parentMenuId: Int? = null,

    @SerializedName("is_delete")
	val isDelete: String? = null,

    @SerializedName("created_id")
	val createdId: Int? = null,

    @SerializedName("approved_by")
	val approvedBy: Int? = null,

    @SerializedName("created_on")
	val createdOn: String? = null,

    @SerializedName("rejected_reason")
	val rejectedReason: String? = null,

    @SerializedName("branch_ids")
	val branchIds: String? = null,

    @SerializedName("menu_name")
	val menuName: String? = null,

    @SerializedName("modified_by")
	val modifiedBy: Int? = null,

    @SerializedName("is_approved")
	val isApproved: String? = null,

//    var isSelected: Boolean = false
): Parcelable