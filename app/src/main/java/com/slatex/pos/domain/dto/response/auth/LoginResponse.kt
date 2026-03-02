package com.slatex.pos.domain.dto.response.auth

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class LoginResponse(

    @SerializedName("branch_id")
    val branchId: Int = 0,

    @SerializedName("branch_terminal_id")
    val branchTerminalId: Int = 0,

    @SerializedName("terminal_id")
    val terminalId: Int = 0,

    @SerializedName("auth_access_token")
    val authAccessToken: String
) : Parcelable