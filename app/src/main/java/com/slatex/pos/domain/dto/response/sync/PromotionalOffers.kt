package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "promotional_offer")
data class PromotionalOffers(

    @SerializedName("m_promotional_list_id")
    val mPromotionalListId: Int = 0,

    @SerializedName("free_item_ids")
    val freeItemIds: String? = null,

    @SerializedName("reference_name")
    val referenceName: String? = null,

    @SerializedName("buy_qty")
    val buyQty: Int? = null,

    @SerializedName("start_datetime")
    val startDatetime: String? = null,

    @SerializedName("end_datetime")
    val endDatetime: String? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("option_type")
    val optionType: String? = null,

    @SerializedName("master_payment_id")
    val masterPaymentId: Int? = null,

    @SerializedName("free_qty")
    val freeQty: Int? = null,

    @SerializedName("menu_ids")
    val menuIds: String? = null,

    @SerializedName("promotional_description")
    val promotionalDescription: String? = null,

    @SerializedName("sequence")
    val sequence: Int? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("combo_price")
    val comboPrice: String? = null,

    @SerializedName("item_ids")
    val itemIds: String? = null,

    @SerializedName("days_json")
    val daysJson: String? = null,

    @SerializedName("category_ids")
    val categoryIds: String? = null,

    @SerializedName("order_type")
    val orderType: String? = null,

    @SerializedName("branch_promotional_offers_id")
    @PrimaryKey(autoGenerate = true) val branchPromotionalOffersId: Int = 0,

    @SerializedName("is_auto_apply_offer")
    val isAutoApplyOffer: String? = null
) : Parcelable
