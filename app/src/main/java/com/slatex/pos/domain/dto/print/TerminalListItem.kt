package com.slatex.pos.domain.dto.print


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class TerminalListItem(
    @SerializedName("branch_terminal_id") var branchTerminalId: Int? = null,
    @SerializedName("terminal_id") var terminalId: Int? = null,
    @SerializedName("username") var username: String? = null,
    @SerializedName("is_selected") var isSelected : Boolean = false
) : Parcelable