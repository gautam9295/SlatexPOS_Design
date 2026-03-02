package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class SplitOptionList(
    @SerializedName("sequence")
    val sequence: Int? = null,

    @SerializedName("split_option_name")
    val splitOptionName: String? = null,

    @SerializedName("m_split_option_id")
    val mSplitOptionId: Int? = null,

    @SerializedName("has_role_access")
    val hasRoleAccess: Boolean = true
) : Parcelable