package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "driver_setting")
data class DriverSetting(

    @SerializedName("extra_charges_takeaway_delivery")
    val extraChargesTakeawayDelivery: Int? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("delivery_charges_value")
    val deliveryChargesValue: Int? = null,

    @SerializedName("branch_delivery_partners_id")
    val branchDeliveryPartnersId: Int? = null,

    @SerializedName("free_delivery_more_than_amount")
    val freeDeliveryMoreThanAmount: Int? = null,

    @SerializedName("geo_fancing_type")
    val geoFancingType: String? = null,

    @SerializedName("delivery_fees_type")
    val deliveryFeesType: String? = null,

    @SerializedName("delivery_area_type")
    val deliveryAreaType: String? = null,

    @SerializedName("partner_api_username")
    val partnerApiUsername: String? = null,

    @SerializedName("free_delivery_within_area_type")
    val freeDeliveryWithinAreaType: String? = null,

    @SerializedName("delivery_charges_amount_or_percent")
    val deliveryChargesAmountOrPercent: String? = null,

    @SerializedName("geo_fancing_delivery_area")
    val geoFancingDeliveryArea: Int? = null,

    @SerializedName("is_delivery_integration")
    val isDeliveryIntegration: String? = null,

    @SerializedName("delivery_charges")
    val deliveryCharges: Int? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("partner_api_key")
    val partnerApiKey: String? = null,

    @SerializedName("extra_charges_takeaway_delivery_value")
    val extraChargesTakeawayDeliveryValue: Int? = null,

    @SerializedName("free_delivery_within_area")
    val freeDeliveryWithinArea: Int? = null,

    @SerializedName("branch_driver_setting_id")
    @PrimaryKey(autoGenerate = true) val branchDriverSettingId: Int? = null,

    @SerializedName("is_geo_fancing_delivery_applicable")
    val isGeoFancingDeliveryApplicable: String? = null,

    @SerializedName("extra_charges_takeaway_del_amount_or_percent")
    val extraChargesTakeawayDelAmountOrPercent: String? = null
) : Parcelable