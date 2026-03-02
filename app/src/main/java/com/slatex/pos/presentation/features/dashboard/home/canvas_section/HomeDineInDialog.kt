package com.slatex.pos.presentation.features.dashboard.home.canvas_section

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.theme.AppBgWhite


@Composable
fun HomeDineInDialog(
    allOrderData: AllOrderData,
    onTableClicked: (AllOrderData) -> Unit,
    onClose: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        HomeDineInSection(
            modifier = Modifier
                .fillMaxSize()
                .background(AppBgWhite),
            isFromDialog = true,
            onBack = onClose,
            onTableClicked = {
                val new = allOrderData.copy(
                    tableId = it.tableNO,
                    tableName = it.tableName,
                    seatingCapacity = if(allOrderData.seatingCapacity <= 0) it.seatingCapacity else allOrderData.seatingCapacity
                )
                if (it.isBooked == false) {
                    onTableClicked(new)
                }
            },
        )
    }
}