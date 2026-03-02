package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "menu_item_list")
data class ItemListItem(

    @SerializedName("item_id")
    @PrimaryKey
    val itemId: Int,

    @SerializedName("menu_id")
    val menuId: Int,

    @SerializedName("category_id")
    val categoryId: Int,

    @SerializedName("restaurant_id")
    val restaurantId: Int,

    @SerializedName("branch_id")
    val branchId: Int,

    @SerializedName("is_price_applicable")
    val isPriceApplicable: String? = null,

    @SerializedName("suitable_for_kids")
    val suitableForKids: String? = null,

    @SerializedName("is_extra_ingradient_available")
    val isExtraIngredientAvailable: String? = null,

    @SerializedName("restaurant_master_item_id")
    val restaurantMasterItemId: Int? = null,

    @SerializedName("parent_category_id")
    val parentCategoryId: Int? = null,

    @SerializedName("price")
    val price: Double? = null,

    @SerializedName("price_delivery")
    val priceDelivery: Double? = null,

    @SerializedName("price_takeaway")
    val priceTakeaway: Double? = null,

    @SerializedName("is_item_timing_applicable")
    val isItemTimingApplicable: String? = null,

    @SerializedName("menu_item_type")
    val menuItemType: String? = null,

    @SerializedName("is_recommended_item")
    val isRecommendedItem: String? = null,

    @SerializedName("item_preparation_time")
    val itemPreparationTime: String? = null,

    @SerializedName("is_liquor_applicable")
    val isLiquorApplicable: String? = null,

    @SerializedName("printer_ids")
    val printerIds: String? = null,

    @SerializedName("not_available_item_hours")
    val notAvailableItemHours: Int? = null,

    @SerializedName("food_type")
    val foodType: Int? = null,

    @SerializedName("item_type")
    val itemType: Int? = null,

    @SerializedName("created_by")
    val createdBy: Int? = null,

    @SerializedName("parent_menu_id")
    val parentMenuId: Int? = null,

    @SerializedName("item_bg_color")
    val itemBgColor: String? = null,

    @SerializedName("is_all_menu_branch_selection")
    val isAllMenuBranchSelection: String? = null,

    @SerializedName("approved_by")
    val approvedBy: Int? = null,

    @SerializedName("avg_ratings")
    val avgRatings: Int? = null,

    @SerializedName("is_alcohol_applicable")
    val isAlcoholApplicable: String? = null,

    @SerializedName("name_for_customer")
    val nameForCustomer: String? = null,

    @SerializedName("enabled_half")
    val enabledHalf: String? = null,

    @SerializedName("created_on")
    val createdOn: String? = null,

    @SerializedName("branch_ids")
    val branchIds: String? = null,

    @SerializedName("creator_id")
    val creatorId: Int? = null,

    @SerializedName("is_custom_category_available")
    val isCustomCategoryAvailable: String? = null,

    @SerializedName("item_image")
    val itemImage: String? = null,

    @SerializedName("end_time_item_hours")
    val endTimeItemHours: String? = null,

    @SerializedName("is_menu_timing_applicable")
    val isMenuTimingApplicable: String? = null,

    @SerializedName("master_category_id")
    val masterCategoryId: Int? = null,

    @SerializedName("item_taste")
    val itemTaste: Int? = null,

    @SerializedName("is_favourite")
    val isFavourite: String? = null,

    @SerializedName("approved_date")
    val approvedDate: String? = null,

    @SerializedName("item_order")
    val itemOrder: Int? = null,

    @SerializedName("menu_branch_selection")
    val menuBranchSelection: String? = null,

    @SerializedName("is_jain_food_available")
    val isJainFoodAvailable: String? = null,

    @SerializedName("rejected_reason")
    val rejectedReason: String? = null,

    @SerializedName("receipt_descriptor")
    val receiptDescriptor: String? = null,

    @SerializedName("modified_on")
    val modifiedOn: String? = null,

    @SerializedName("is_custom_item_price_applicable")
    val isCustomItemPriceApplicable: String? = null,

    @SerializedName("is_active")
    val isActive: String? = null,

    @SerializedName("item_font_color")
    val itemFontColor: String? = null,

    @SerializedName("item_name")
    val itemName: String? = null,

    @SerializedName("is_delete")
    val isDelete: String? = null,

    @SerializedName("start_time_item_hours")
    val startTimeItemHours: String? = null,

    @SerializedName("parent_item_id")
    val parentItemId: Int? = null,

    @SerializedName("is_pos_menu_item")
    val isPosMenuItem: String? = null,

    @SerializedName("number_of_person_to_serve")
    val numberOfPersonToServe: Int? = null,

    @SerializedName("modified_by")
    val modifiedBy: Int? = null,

    @SerializedName("modifier_id")
    val modifierId: Int? = null,

    @SerializedName("is_approved")
    val isApproved: String? = null,

    @SerializedName("item_day_limit_json")
    val itemDayLimitJson: String? = null,

    @SerializedName("custom_cate_id")
    val customCateId: String? = null,

    @SerializedName("m_items_course_id")
    val mItemsCourseId: Int? = null,

    @SerializedName("item_course_title")
    val itemCourseTitle: String? = null,

    @SerializedName("item_description")
    val itemDescription: String? = null,

    @SerializedName("is_display_kiosk_menu")
    val isDisplayKioskMenu: String? = null,

    @SerializedName("is_sold_out")
    val isSoldOut: String? = null,

    @SerializedName("is_not_available_item")
    val isNotAvailableItem: String? = null,

    @SerializedName("item_weight_type")
    val itemWeightType: String? = null
    /* (0 = Normal , 1= KG, 2 = LB(Pound))*/

) : Parcelable