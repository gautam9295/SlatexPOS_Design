package com.slatex.pos.domain.dto.response.summary

import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import com.google.gson.annotations.SerializedName

@Parcelize
data class CashdrawerHistory(

	@field:SerializedName("title")
	val title: String? = null,

	@field:SerializedName("list")
//	//	val list: List<SummaryListItem?>? = null,
	val list: List<Map<String, String>> = emptyList(),

	@field:SerializedName("table_layout")
	val tableLayout: List<String> = emptyList(), // Ensures non-null List

	@field:SerializedName("is_display")
	val isDisplay: Int? = null
) : Parcelable