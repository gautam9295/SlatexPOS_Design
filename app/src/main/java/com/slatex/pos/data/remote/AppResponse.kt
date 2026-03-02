package com.slatex.pos.data.remote

import com.google.gson.annotations.SerializedName


data class AppResponse<T>(

    @SerializedName(value = "STATUS", alternate = ["status", "Status"])
    val status: Int = 0,

    @SerializedName(value = "MESSAGE", alternate = ["message", "Message"])
    val message: String = "",

    @SerializedName(value = "RESULT", alternate = ["result", "Result"])
    val result: T? = null
)
