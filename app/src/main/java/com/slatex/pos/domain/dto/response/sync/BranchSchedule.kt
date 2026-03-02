package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class BranchSchedule(
    @SerializedName("is_open_monday")
    val isOpenMonday: String? = null,

    @SerializedName("monday_open_time")
    val mondayOpenTime: String? = null,

    @SerializedName("monday_close_time")
    val mondayCloseTime: String? = null,

    @SerializedName("is_open_tuesday")
    val isOpenTuesday: String? = null,

    @SerializedName("tuesday_open_time")
    val tuesdayOpenTime: String? = null,

    @SerializedName("tuesday_close_time")
    val tuesdayCloseTime: String? = null,

    @SerializedName("is_open_wednesday")
    val isOpenWednesday: String? = null,

    @SerializedName("wednesday_open_time")
    val wednesdayOpenTime: String? = null,

    @SerializedName("wednesday_close_time")
    val wednesdayCloseTime: String? = null,

    @SerializedName("is_open_thursday")
    val isOpenThursday: String? = null,

    @SerializedName("thursday_open_time")
    val thursdayOpenTime: String? = null,

    @SerializedName("thursday_close_time")
    val thursdayCloseTime: String? = null,

    @SerializedName("is_open_friday")
    val isOpenFriday: String? = null,

    @SerializedName("friday_open_time")
    val fridayOpenTime: String? = null,

    @SerializedName("friday_close_time")
    val fridayCloseTime: String? = null,

    @SerializedName("is_open_saturday")
    val isOpenSaturday: String? = null,

    @SerializedName("saturday_open_time")
    val saturdayOpenTime: String? = null,

    @SerializedName("saturday_close_time")
    val saturdayCloseTime: String? = null,

    @SerializedName("is_open_sunday")
    val isOpenSunday: String? = null,

    @SerializedName("sunday_open_time")
    val sundayOpenTime: String? = null,

    @SerializedName("sunday_close_time")
    val sundayCloseTime: String? = null,

    ) : Parcelable