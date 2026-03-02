package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class ReasonList(

    @SerializedName("sequence")
    val sequence: Int? = null,

    @SerializedName("reason_name")
    val reasonName: String? = null,

    @SerializedName("reason_id")
    val reasonId: Int? = null
) : Parcelable
