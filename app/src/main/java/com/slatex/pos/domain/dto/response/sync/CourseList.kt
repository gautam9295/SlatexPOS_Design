package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Stable

data class CourseList(
    @SerializedName("title")
    val title: String? = null,

    @SerializedName("m_items_course_id")
    val mItemsCourseId: Int? = null
) : Parcelable