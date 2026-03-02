package com.slatex.pos.domain.dto.response.summary

import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import com.google.gson.annotations.SerializedName

@Parcelize
data class OrderSummary(

	@field:SerializedName("title")
	val title: String? = null,

	@field:SerializedName("list")
	val list: List<SummaryListItem?>? = null
) : Parcelable