package com.slatex.pos.domain.order.models.cart

import android.os.Parcelable
import androidx.compose.runtime.Stable
import com.google.gson.annotations.SerializedName
import com.slatex.pos.presentation.component.swipe.SwipeToRevealSide
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
data class ItemCartModel(

    @SerializedName("itemName")
    var itemName: String = "",

    @SerializedName("isHoldItem")
    var isHoldItem: String = "",

    @SerializedName("itemNotes")
    var itemNotes: String = "",

    @SerializedName("itemDiscountNotes")
    var itemDiscountNotes: String = "",

    @SerializedName("isVoidItem")
    var isVoidItem: Int = 0,

    @SerializedName("isVoidReasons")
    var isVoidReasons: String = "",

    @SerializedName("isComplementary")
    var isComplementary: Int = 0,

    @SerializedName("itemCourseTitle")
    var itemCourseTitle: String = "",

    @SerializedName("isExtraIngradientAvailable")
    var isExtraIngradientAvailable: String = "",

    @SerializedName("itemPreparationTime")
    var itemPreparationTime: String = "",

    @SerializedName("itemDescription")
    var itemDescription: String = "",

    @SerializedName("mItemsCourseId")
    var mItemsCourseId: Int = 0,

    @SerializedName("itemPrice")
    var itemPrice: Double = 0.0,

    @SerializedName("sessionId")
    var sessionId: String = "",

    @SerializedName("itemOriginalPrice")
    var itemOriginalPrice: Double = 0.0,

    @SerializedName("totalPrice")
    var totalPrice: Double = 0.0,

    @SerializedName("itemDiscount")
    var itemDiscount: Double = 0.0,

    @SerializedName("itemTotalDiscount")
    var itemTotalDiscount: Double = 0.0,

    @SerializedName("totalWithExtraPrice")
    var totalWithExtraPrice: Double = 0.0,

    @SerializedName("totalBillDicount")
    var totalBillDicount: Double = 0.0,

    @SerializedName("totalDiscount")
    var totalDiscount: Double = 0.0,

    @SerializedName("itemDis")
    var itemDis: Boolean = false,

    @SerializedName("itemDisType")
    var itemDisType: Int = 0,

    @SerializedName("itemQty")
    var itemQty: Int = 1,

    @SerializedName("weightValue")
    var weightValue: Double = 0.0,

    @SerializedName("weightType")
    var weightType: String = "0",

    @SerializedName("itemCategoryId")
    var itemCategoryId: Int = 0,

    @SerializedName("itemID")
    var itemID: Int = 0,

    @SerializedName("seatNo")
    var seatNo: Int = 0,

    @SerializedName("numberOfPersonToServe")
    var numberOfPersonToServe: Int = 0,

    @SerializedName("menuID")
    var menuID: Int = 0,

    @SerializedName("foodType")
    var foodType: Int = 0,

    @SerializedName("item_type")
    var itemType: Int = 0,

    @SerializedName("item_index")
    var itemIndex: Int = 0,

    @SerializedName("item_packaging")
    var itemPackaging: Double = 0.0,

    @SerializedName("item_delivery")
    var itemDelivery: Double = 0.0,

    @SerializedName("kot_print_count")
    var kotPrintCount: Int = 0,

    @SerializedName("kot_number_id")
    var kotNumberId: String = "",

    @SerializedName("localGeneratedItemId")
    var localGeneratedItemId: String = "",

    @SerializedName("itemExtra")
//    var itemExtra: ArrayList<ItemExtraModel> = ArrayList(),
    var itemExtra: List<ItemCategoryWithIng> = emptyList(),

    @SerializedName("itemTaxList")
    var itemTaxList: ArrayList<ItemTaxModel> = ArrayList()

) : Parcelable {
    @IgnoredOnParcel
    var swipeToRevealSide: SwipeToRevealSide = SwipeToRevealSide.NONE
}

@Stable
@Parcelize
data class ItemCategoryWithIng(
    @SerializedName("stepId")
    val stepId: Int,

    @SerializedName("stepName")
    val stepName: String,

    @SerializedName("childStepId")
    val childStepId: Int,

    @SerializedName("childStepName")
    val childStepName: String,

    @SerializedName("isChildCategory")
    val isChildCategory: Boolean,

    @SerializedName("branchItemSizeId")
    val branchItemSizeId: Int,

    @SerializedName("extraIngredientList")
    val extraIngredientList: List<ItemExtraModel> = emptyList()
): Parcelable