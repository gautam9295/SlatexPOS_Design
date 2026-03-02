package com.slatex.pos.domain.dto.response.sync


import android.os.Parcelable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
@Immutable
@Parcelize
@Entity(tableName = "OrderMode")
data class OrderMode(
    @SerializedName("m_order_mode_id")
    @PrimaryKey @ColumnInfo(name = "mOrderModeId") var mOrderModeId: Int,
    @SerializedName("restaurant_id") @ColumnInfo(name = "restaurantId") var restaurantId: Int? = null,
    @SerializedName("is_active") @ColumnInfo(name = "isActive") var isActive: String? = null,
    @SerializedName("order_mode_title") @ColumnInfo(name = "orderModeTitle") var orderModeTitle: String? = null,
    @SerializedName("description") @ColumnInfo(name = "description") var description: String? = null
) : Parcelable