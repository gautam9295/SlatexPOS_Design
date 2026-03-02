package com.slatex.pos.presentation.features.order.menu.ui

import androidx.compose.runtime.Stable
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.order.enums.ChargesType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.auth.login.LoginEvent

@Stable
data class MenuUiState(
    val selectedMenuId: Int? = null,
    val selectedCategoryId: Int? = null,
    val searchQuery: String = "",

    // Dialog states
    val showOpenItemDialog: Boolean = false,
    val showWeightDialog: Boolean = false,
    val showComplimentaryItemDialog: Boolean = false,
    val showVoidItemDialog: Boolean = false,
    val showNotesItemDialog: Boolean = false,
    val selectedItemNotesName: String = "",
    val showDiscountItemDialog: Boolean = false,
    val selectedItemDiscountName: String = ""
)