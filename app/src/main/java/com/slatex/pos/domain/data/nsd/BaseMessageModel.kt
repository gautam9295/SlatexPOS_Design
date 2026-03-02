package com.slatex.pos.domain.data.nsd


data class BaseMessageModel(
    val type: String,
    val data: String = "",
    val statusModel: ServerStatusModel? = null,
    val askingForDataRequestModel : AskingForDataRequestModel?= null
)
