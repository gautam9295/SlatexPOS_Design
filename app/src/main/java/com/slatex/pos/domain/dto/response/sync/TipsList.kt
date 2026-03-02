package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "tips_list")
data class TipsList(
    @SerializedName("tips_id")
    @PrimaryKey(autoGenerate = true) val tipsID: Int? = null,

    @SerializedName("tips_type")
    val tipsType: String? = null,
    /* (0 = Percent, 1= Amount )*/

    @SerializedName("tips_title")
    val tipsTitle: String? = null,

    @SerializedName("tips_value")
    val tipsValue: Int? = null
) : Parcelable
