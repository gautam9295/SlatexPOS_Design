package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "order_type")
data class OrderTypeList(

    @SerializedName("order_type")
    @PrimaryKey
    val orderType: Int,

    @SerializedName("title")
    val orderTitle: String? = null,

    @SerializedName("sequence")
    val orderSequence: String? = null,

) : Parcelable