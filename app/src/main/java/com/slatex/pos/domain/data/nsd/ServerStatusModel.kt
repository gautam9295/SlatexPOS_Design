package com.slatex.pos.domain.data.nsd


data class ServerStatusModel(
    val status: Boolean,
    val clientList: List<ClientSocketData> = emptyList(),
    val pingTimeStamp: Long
)