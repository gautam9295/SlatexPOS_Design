package com.slatex.pos.domain.dto.response.sync

import android.graphics.Rect
import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas.RectDto
import kotlinx.parcelize.Parcelize


@Parcelize
@Stable
@Entity(tableName = "canvas_items")
data class CanvasItem(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "tableNO")
    @SerializedName("tableNO")
    val tableNO: Int,

    @ColumnInfo(name = "tableName")
    @SerializedName("tableName")
    val tableName: String,

    @ColumnInfo(name = "tableOption")
    @SerializedName("tableOption")
    var tableOption: String,

    @ColumnInfo(name = "rect")
    @SerializedName("rect")
    val rect: RectDto,

    @ColumnInfo(name = "floorNo")
    @SerializedName("floorNo")
    val floorNo: Int,

    @ColumnInfo(name = "bitmap")
    @SerializedName("bitmap")
    val bitmap: String?,

    @ColumnInfo(name = "isBooked")
    @SerializedName("isBooked")
    var isBooked: Boolean?,

    @ColumnInfo(name = "home_bitmap")
    @SerializedName("home_bitmap")
    var homeBitmap: String?,

    @ColumnInfo(name = "disable")
    @SerializedName("disable")
    val disable: Boolean?,

    @ColumnInfo(name = "orderDetailRoomID")
    @SerializedName("orderDetailRoomID")
    var sessionId: String,

    @ColumnInfo(name = "seatingCapacity")
    @SerializedName("seatingCapacity")
    var seatingCapacity: Int,

    ) : Parcelable