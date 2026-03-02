package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Modifiers(

    @SerializedName("branch_step_ref")
    val branchStepRef: List<BranchStepRef>? = null,

    @SerializedName("branch_cate_step")
    val branchCateStep: List<BranchCateStep>? = null,

    @SerializedName("branch_step_item")
    val branchStepItem: List<BranchStepItem>? = null,

    @SerializedName("branch_step_price_item")
    val branchStepPriceItem: List<BranchStepPriceItem>? = null,
) : Parcelable