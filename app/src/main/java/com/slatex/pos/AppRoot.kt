package com.slatex.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.navigation.NavigationRoot
import com.slatex.pos.navigation.Screen
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.presentation.features.order.dialogs.void_dialog.DialogHeaderRow
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Composable
fun AppRoot(
    printerDialogState: Triple<List<PrinterDetail>, String, String>?,
    onPrinterSelected: (PrinterDetail, String, String) -> Unit,
    onDismissPrinterDialog: () -> Unit
) {

    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        AppSnackBarController.events.collect { event ->
            snackBarHostState.showSnackbar(event)
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHostState
            ) { snackBarData ->
                val vis = (snackBarData.visuals as SnackbarVisualsCustom)
                SweetToastUtil.displayToastTypeWise(vis)

            }
        }
    ) { padding ->
        NavigationRoot(
            modifier = Modifier.padding(padding),
            startDestination = Screen.Splash
        )


        // ✅ Show Dialog
        printerDialogState?.let { (list, address, modelName) ->
            PrinterSelectDialog(
                printerList = list,
                onPrinterClick = { printer ->
                    onPrinterSelected(printer, address, modelName)
                },
                onDismiss = onDismissPrinterDialog
            )
        }
    }
}

@Composable
fun PrinterSelectDialog(
    printerList: List<PrinterDetail>,
    onPrinterClick: (PrinterDetail) -> Unit,
    onDismiss: () -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val maxListHeight = screenHeight * 0.4f

    Dialog(
        onDismissRequest = {

        }
    ) {
        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding16)
        ) {

            Column(
                modifier = Modifier.padding(AppDimens.padding16)
            ) {

                DialogHeaderRow(
                    title = "Select Printer",
                    icon = R.drawable.ic_close,
                    onIconClick = { onDismiss() }
                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxListHeight),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.padding12)
                ) {
                    items(printerList) { printer ->

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(AppDimens.radius8))
                                .background(Color.White)
                                .border(
                                    width = 1.dp,
                                    color = Color.LightGray,
                                    shape = RoundedCornerShape(AppDimens.radius8)
                                )
                                .clickable {
                                    onPrinterClick(printer)
                                }
                                .padding(
                                    vertical = AppDimens.padding16,
                                    horizontal = AppDimens.padding8
                                ),
                        ) {
                            Text(
                                text = "${printer.printerName} (${printer.modelName})",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

            }
        }
    }
}


object AppSnackBarController {

    private val _events = MutableSharedFlow<SnackbarVisualsCustom>()
    val events = _events.asSharedFlow()

    suspend fun show(message: String, type: SnackbarType = SnackbarType.INFO) {
        val snack = SnackbarVisualsCustom(message = message, type = type)
        _events.emit(snack)
    }
}
