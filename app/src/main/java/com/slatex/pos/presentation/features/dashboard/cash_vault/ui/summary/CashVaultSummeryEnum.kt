package com.slatex.pos.presentation.features.dashboard.cash_vault.ui.summary

import androidx.compose.runtime.Stable
import com.slatex.pos.core.utils.extensions.toPriceString

enum class CashVaultSummeryEnum(val displayName: String) {
    OPENING_BALANCE("Opening Balance"),
    CASH_IN("Cash In"),
    CASH_OUT("Cash Out"),
    CASH_DROP("Cash Drop"),
    SALE("Sale"),
    TIPS("Tips"),
    REFUND("Refund"),
    REFUNDED_TIPS("Refunded Tips"),
    BALANCE("Balance")
}

@Stable
data class CashVaultSummeryDto(
    val cashVaultSummeryEnum: CashVaultSummeryEnum,
    var amount: String
)

fun getCashVaultSummeryList(): List<CashVaultSummeryDto> {
    return  listOf(
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.OPENING_BALANCE,
            amount = "$0.00"
        ),
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.CASH_IN,
            amount = "$0.00"
        ),
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.CASH_OUT,
            amount = "$0.00"
        ),
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.CASH_DROP,
            amount = "$0.00"
        ),
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.SALE,
            amount = "$0.00"
        ),
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.TIPS,
            amount = "$0.00"
        ),
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.REFUND,
            amount = "$0.00"
        ),
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.REFUNDED_TIPS,
            amount = "$0.00"
        ),
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.BALANCE,
            amount = "$0.00"
        ),
    )
}