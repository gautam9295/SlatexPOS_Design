package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "order_item")
data class OrderItemsItem(
//    @SerializedName("order_item_room_id")
//    var orderItemRoomId: Int? = null,
    @PrimaryKey
    @SerializedName("local_generate_order_item_id")
    val localGenerateOrderItemId: String,

    @SerializedName("is_hold_item")
    val isHoldItem: String? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("rating")
    val rating: Int? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("table_id")
    val tableId: Int? = null,

    @SerializedName("authorize_employee_id_for_void")
    val authorizeEmployeeIdForVoid: Int? = null,

    @SerializedName("is_void_item")
    val isVoidItem: Int = 0,

    @SerializedName("category_id")
    val categoryId: Int? = null,

    @SerializedName("total_item_price")
    val totalItemPrice: Double? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("discount_amount_or_percent")
    val discountAmountOrPercent: Int = 0,
    /*discount_amount_or_percent - 0-No discount ,1-Amount , 2-Percent*/

    @SerializedName("price")
    val price: Double? = null,

    @SerializedName("item_discount_notes")
    val itemDiscountNotes: String? = null,

    @SerializedName("receipt_descriptor")
    val receiptDescriptor: String? = null,

    @SerializedName("order_type")
    val orderType: Int? = null,

    @SerializedName("menu_id")
    val menuId: Int? = null,

    @SerializedName("terminal_id")
    val terminalId: Int? = null,

    @SerializedName("authorize_employee_id_for_complementary")
    val authorizeEmployeeIdForComplementary: Int? = null,

    @SerializedName("special_notes")
    val specialNotes: String? = null,

    @SerializedName("item_course_title")
    val itemCourseTitle: String? = null,

    @SerializedName("m_items_course_id")
    val mItemsCourseId: Int? = null,

    @SerializedName("quantity")
    val quantity: Int? = null,

    @SerializedName("per_item_total_price")
    val perItemTotalPrice: Double? = null,

    @SerializedName("order_date_time")
    val orderDateTime: String? = null,

    @SerializedName("item_id")
    val itemId: Int,

    @SerializedName("item_preparation_time")
    val itemPreparationTime: String? = null,

    @SerializedName("final_discount_amount")
    val finalDiscountAmount: Double? = null,
    /*Item Wise total discount that going to redeem from Item PriceAll keys are in order items table*/

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("discount_value")
    val discountValue: Double? = null,
    /*Item Wise discount value 10% or 100/-*/

    @SerializedName("authorize_employee_id_for_hold")
    val authorizeEmployeeIdForHold: Int? = null,

    @SerializedName("food_type")
    val foodType: Int? = null,

    @SerializedName("item_type")
    val itemType: Int? = null,

    @SerializedName("delete_comment_reason_id")
    val deleteCommentReasonId: Int? = null,

    @SerializedName("is_complementary")
    val isComplementary: Int = 0,

    @SerializedName("order_item_id")
    val orderItemId: Int? = null,

    @SerializedName("delete_comment")
    val deleteComment: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("number_of_person_to_serve")
    val numberOfPersonToServe: Int? = null,

    @SerializedName("is_modifiers_available")
    val isModifiersAvailable: String? = null,


    @SerializedName("guest")
    val guest: String? = null,

    @SerializedName("order_id")
    val orderId: Int? = null,

    @SerializedName("dis_type")
    val disType: Int? = null,

    @SerializedName("order_discount")
    val orderDiscount: Double? = null,

    @SerializedName("order_delivery")
    var orderDelivery: Double? = null,

    @SerializedName("order_packaging")
    var orderPackaging: Double? = null,

    @SerializedName("item_weight_type")
    val itemWeightType: String? = null,
    /* (0 = Normal , 1= KG, 2 = LB(Pound))*/

    @SerializedName("weight")
    val weight: Double? = null,

    @SerializedName("item_weight_price")
    val itemWeightPrice: Double? = null,

    @SerializedName("employee_id")
    val employeeId: Int? = null,

    @SerializedName("kot_print_count")
    var kotPrintCount: Int = 0,

    @SerializedName("kot_number_id")
    var kotNumberId: String? = null,

    @SerializedName("is_extra_ingradient_available")
    val isExtraIngradientAvailable: String? = null,

    @SerializedName("order_items_step")
    val orderItemsStep: List<OrderItemsStepItem>? = null,

    ) : Parcelable