package com.slatex.pos.presentation.features.dashboard.cash_vault.ui

import com.slatex.pos.core.utils.Constants
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetails
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.dashboard.cash_vault.dto.CashOptions
import com.slatex.pos.presentation.features.dashboard.cash_vault.ui.summary.CashVaultSummeryDto


data class CashVaultUiState(
    val isPinViewVisible: Boolean = true,
    val terminalId: Int = 0,
    val empDetails: EmpList? = null,
    val cashOptionsList: List<CashOptions> = emptyList(),
    val selectedCashOption: CashOptions? = null,
    val denominationTotalAmount: Double = 0.0,
    val cashDrawerDetails: List<CashDrawerDetails> = emptyList(),
    val openedCashDrawerDetail: CashDrawerDetails? = null,
    val showNumpadPopup: Boolean = false,
    val description: String = "",
    val summaryItems: List<CashVaultSummeryDto> = emptyList(),
    val selectedTab: Int = 0,
    val historyList: List<CashDrawerHistory> = emptyList(),
    val dummyOpeningBalanceTransactionHistory : CashDrawerHistory? = null,
    val totalBalance: Double = 0.0
)

sealed class CashVaultEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : CashVaultEvent()
}

enum class CashVaultAction(
    val typeOfPayment: String,
    val isCreditAmount: String,
    val actionType: Int
) {
    CASH_IN(
        typeOfPayment = "1",
        isCreditAmount = "0",
        actionType = Constants.ACTION_CASHDRAWER_CASHIN
    ),
    CASH_OUT(
        typeOfPayment = "2",
        isCreditAmount = "1",
        actionType = Constants.ACTION_CASHDRAWER_CASHOUT
    ),
    CASH_DROP(
        typeOfPayment = "3",
        isCreditAmount = "1",
        actionType = Constants.ACTION_CASHDRAWER_CASHDROP
    )
}
