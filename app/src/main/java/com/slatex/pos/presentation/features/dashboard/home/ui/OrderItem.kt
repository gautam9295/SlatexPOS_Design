package com.slatex.pos.presentation.features.dashboard.home.ui

data class OrderItem(
    val type: String,
    val id: String,
    val date: String,
    val time: String,
    val amount: String,
    val invoiceId: String,
    val status: String,
    val customerName: String,
    val phone: String,
    val address: String
)