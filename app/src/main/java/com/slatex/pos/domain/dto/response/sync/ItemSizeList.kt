package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
data class ItemSizeList (
    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("branch_item_size_id")
    val branchItemSizeId: Int? = null,

    @SerializedName("category_id")
    val categoryId: Int? = null,

    @SerializedName("is_active")
    val isActive: Int? = null,

    @SerializedName("is_delete")
    val isDelete: Int? = null,

    @SerializedName("item_id")
    val itemId: Int? = null,

    @SerializedName("menu_id")
    val menuId: Int? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("number_of_person_to_serve")
    val numberOfPersonToServe: Int? = null,

    @SerializedName("price")
    var price: Double? = null,

    @SerializedName("price_delivery")
    val priceDelivery: Double? = null,

    @SerializedName("price_takeaway")
    val priceTakeaway: Double? = null,

    @SerializedName("restaurant_id")
    val restaurantId: String? = null,

    var isSelected: Boolean = false,

) : Parcelable{
        val formattedPrice: String
        get() = String.format("%.2f", price ?: 0.00)
}