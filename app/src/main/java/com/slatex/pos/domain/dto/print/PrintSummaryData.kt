package com.slatex.pos.domain.dto.print

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.slatex.pos.domain.dto.response.summary.SummaryItem
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
data class PrintSummaryData(
    @field:SerializedName("summaryTitle")
    var summaryTitle: String? = null,

    @field:SerializedName("summarySelectedDate")
    var summarySelectedDate: String? = null,

    @field:SerializedName("summaryItem")
    var summaryItem: @RawValue List<SummaryItem>? = null,
) : Parcelable