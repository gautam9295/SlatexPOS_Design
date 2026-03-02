package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "customer_profile_item")
data class CustomerProfileItem(
    @PrimaryKey(autoGenerate = true) @SerializedName("id") @ColumnInfo(name = "Id") var id: Long = 0L,
    @ColumnInfo(name = "customerProfileTitle") @SerializedName("customer_profile_title") var customerProfileTitle: String? = null,
    @ColumnInfo(name = "interval") @SerializedName("set_interval") var interval: Int? = null,
    @ColumnInfo(name = "orientation") @SerializedName("orientation") var orientation: String? = null,
    @ColumnInfo(name = "sequence") @SerializedName("sequence") var sequence: Int? = null,
    @ColumnInfo(name = "welcomeImage") @SerializedName("welcome_image") var welcomeImage: String? = null,
    @ColumnInfo(name = "customerScreenType") @SerializedName("customer_screen_type") var customerScreenType: String? = null //0=Welcome 1=Order
) : Parcelable