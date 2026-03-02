package com.slatex.pos.presentation.features.dashboard.home.failed_print.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.features.order.cart.ui.CartListSection
import com.slatex.pos.presentation.features.order.dialogs.notes_dialog.DialogHeaderRow
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens

@Composable
fun FailedPrintDialog(
    viewModel: FailedPrintDialogViewModel = hiltViewModel(),
    allOrderData: AllOrderData,
    onDismiss: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    LaunchedEffect(Unit) {
        viewModel.setData(allOrderData)
    }

    Dialog(onDismissRequest = {
        onDismiss()
    }) {
        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding16)
        ) {
            Column(
                modifier = Modifier
                    .background(color = Color.White)
                    .wrapContentHeight()
                    .padding(AppDimens.padding16)
            ) {
                DialogHeaderRow(
                    title = "Item Info",
                    icon = R.drawable.ic_close,
                    onIconClick = {
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(AppDimens.padding16))
                CartListSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(
                            max = screenHeight * 0.6f // ✅ dynamic height
                        ),
                    isPaymentScreen = true,
                    cartItems = uiState.items,
                    onItemClick = {},
                    onSwipeButtonsEvent = {},
                    onCounterEvent = { model, event -> }
                )
            }
        }
    }
}