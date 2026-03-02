package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize


@Parcelize
@Stable
@Entity(tableName = "floor")
data class FloorList(

    @SerializedName("branch_table_floor_id")
    @PrimaryKey(autoGenerate = true) val branchTableFloorId: Int? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = 0,

    @SerializedName("branch_id")
    val branchId: Int? = 0,

    @SerializedName("floor_title")
    val floorTitle: String? = null,

    @SerializedName("floor_description")
    val floorDescription: String? = null,

    @SerializedName("floor_layout_json")
    val floorLayoutJson: String? = null,

    @SerializedName("is_active")
    val isActive: String? = null,

    var isSelected: Boolean = false,
    var isBook : Boolean = false,
    var currentOrderNo: String = "0"

): Parcelable