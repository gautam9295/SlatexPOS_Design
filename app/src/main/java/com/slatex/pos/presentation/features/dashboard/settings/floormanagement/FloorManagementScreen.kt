package com.slatex.pos.presentation.features.dashboard.settings.floormanagement


import android.content.ClipData
import android.graphics.Rect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.gson.Gson
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.TableList
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.appbar.AppBarAction
import com.slatex.pos.presentation.component.appbar.CommonAppBar
import com.slatex.pos.presentation.component.dialog.CustomAlertDialog
import com.slatex.pos.presentation.component.layout.SvgImageFromPath
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas.CanvasActionListener
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas.DragDropScreen
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas.RectDto
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.ui.FloorListContent
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.FloorImageTintColor

@Composable
fun FloorManagementScreen(
    onBack: () -> Unit,
    viewModel: FloorManagementViewModel = hiltViewModel()
) {

    val canvasList by viewModel.canvasBasedOnFloor.collectAsStateWithLifecycle()
    val tableList by viewModel.tableFilterList.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is FloorManagementEvent.ShowSnackbar ->{
                    snackBarHostState.showSnackbar(event.snackbarData)
                }
                is FloorManagementEvent.NavigateBack -> {
                    onBack()
                }
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            viewModel.onFloorScreenDispose(uiState.selectedFloor?.branchTableFloorId)
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBgWhite)
    ) {

        CommonAppBar(
            modifier = Modifier,
            title = "Floor Management",
            onBack = {viewModel.onBackPressed(uiState.selectedFloor?.branchTableFloorId)},
            actions = listOf(
                AppBarAction.Filled(
                    text = "Clear",
                    border = BorderStroke(1.dp, Color.LightGray),
                    bgColor = Color.White,
                    textColor = Color.Black,
                    onClick = { viewModel.displayClearFloorDialog(true) }
                ),
                AppBarAction.Filled(
                    text = "Save",
                    bgColor = AppDarkBlue,
                    textColor = Color.White,
                    onClick = {
                        viewModel.displaySaveFloorDialog(true)
                    }
                )
            )
        )


        if (uiState.isLoading) {
            LoadingView(onDismiss = {})
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .padding(horizontal = AppDimens.padding12, vertical = AppDimens.padding6)
        ) {
            FloorListContent(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(.15f),
                selectedFloorItem = uiState.selectedFloor,
                floorList = uiState.floorList,
                onItemClick = { floor ->
                    viewModel.onFloorClicked(floor)
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = AppDimens.padding8)
                    .weight(.85f)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    DragDropScreen(
                        modifier = Modifier
                            .padding(bottom = AppDimens.padding8)
                            .weight(0.8f)
                            .background(Color.White)
                            .fillMaxWidth(),
                        canvasList = canvasList,
                        viewModel = viewModel,
                        listener = object : CanvasActionListener {
                            override fun onItemAdded(item: CanvasItem, x: Float, y: Float) {

                            }

                            override fun onItemDragged(item: CanvasItem, newX: Int, newY: Int) {


                                val width = item.rect.width()
                                val height = item.rect.height()

                                val newRect = Rect(newX, newY, newX + width, newY + height)

                                val updatedItem = CanvasItem(
                                    tableNO = item.tableNO,
                                    tableName = item.tableName,
                                    tableOption = item.tableOption,
                                    rect = RectDto.fromRect(newRect),
                                    floorNo = item.floorNo,
                                    bitmap = item.bitmap,
                                    isBooked = item.isBooked,
                                    homeBitmap = item.homeBitmap,
                                    disable = item.disable,
                                    sessionId = item.sessionId,
                                    seatingCapacity = item.seatingCapacity
                                )
                                viewModel.updateCanvasItem(updatedItem)

                            }

                            override fun onSelected(item: CanvasItem) {

                            }

                            override fun onDragFinish(item: CanvasItem) {
                                viewModel.updateCanvasItem(item)
                            }

                            override fun onLongPress(item: CanvasItem) {
                                Logger.i("Long Press Item ${item.tableName}  ${item.rect}")
                                viewModel.updateSelectedCanvasItem(item)

                            }

                            override fun onSave(item: List<CanvasItem>) {
                            }

                        }
                    )

                    LazyRow(
                        modifier = Modifier
                            .weight(0.2f)
                            .fillMaxWidth()
                            .background(AppBgWhite),
                        contentPadding = PaddingValues(
                            vertical = AppDimens.padding8
                        )
                    ) {

                        items(
                            items = tableList,
                            key = { it.tableId ?: 0 }
                        ) { item ->
                            DraggableTableItem(item)
                        }
                    }
                }
            }
        }


        if (uiState.showRunningOrdersDialog) {
            CustomAlertDialog(
                title = "Order Running",
                body = "Running Orders Detected Across Floor Layouts.",
                positiveButtonText = "Okay",
                negativeButtonText = "",
                onDismiss = {
                    viewModel.displayOrderRunningDialog(false)
                },
                positiveCallback = {
                    // implement logout here
                    viewModel.displayOrderRunningDialog(false)
                }
            )
        }

        if (uiState.showClearFloorDialog) {
            CustomAlertDialog(
                title = "Clear All",
                body = "Do you want to clear this floor?",
                positiveButtonText = "Yes",
                negativeButtonText = "No",
                onDismiss = {
                    viewModel.displayClearFloorDialog(false)
                },
                positiveCallback = {
                    // implement logout here
                    viewModel.updateTableSetting(
                        context,
                        uiState.selectedFloor?.branchTableFloorId ?: 0,
                        "[]"
                    )
                }
            )
        }

        if (uiState.showSaveFloorDialog) {
            CustomAlertDialog(
                title = "Update Floor",
                body = "Are you sure Update Table for this Floor?",
                positiveButtonText = "Yes",
                negativeButtonText = "No",
                onDismiss = {
                    viewModel.displaySaveFloorDialog(false)
                },
                positiveCallback = {


                    val gson = Gson()
                    val floorLayoutJson = gson.toJson(canvasList)
                    Logger.d("Save Json ${floorLayoutJson.take(50000)}")
                    viewModel.updateTableSetting(
                        context,
                        uiState.selectedFloor?.branchTableFloorId ?: 0,
                        floorLayoutJson
                    )
                }
            )
        }

        if (uiState.showLongPressDialog) {
            CustomAlertDialog(
                title = "Clear Table",
                body = "Do you want to clear this table?",
                positiveButtonText = "Yes",
                negativeButtonText = "No",
                onDismiss = {
                    viewModel.disMissLongPressDialog(false)
                },
                positiveCallback = {
                    viewModel.markFloorDirty(uiState.clickedCanvasItem?.floorNo ?: 0)
                    viewModel.clearCanvasItem(
                        uiState.clickedCanvasItem?.floorNo ?: 0,
                        uiState.clickedCanvasItem?.tableNO ?: 0
                    )
                }
            )
        }

        if (uiState.showDiscardChangesDialog) {
            CustomAlertDialog(
                title = "Unsaved Changes",
                body = "You have unsaved changes. Do you want to discard them?",
                positiveButtonText = "Discard",
                negativeButtonText = "Keep",
                onDismiss = {
                    viewModel.keepChanges()
                },
                positiveCallback = {
                    viewModel.discardChanges()
                },
                negativeCallback = {
                    viewModel.keepChanges()
                }
            )
        }
    }
        // SNACKBAR OVERLAY (BoxScope is ACTIVE here)
        SnackbarHost(
            hostState = snackBarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter) // ✅ now valid
                .padding(bottom = AppDimens.padding16)
                .pointerInput(Unit) {} // ✅ allows back button clicks
        ) {
            SweetToastUtil.displayToastTypeWise(it.visuals as SnackbarVisualsCustom)
        }

    }




}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DraggableTableItem(item: TableList) {
    val gson = remember { Gson() }

    Box(
        modifier = Modifier
            .size(AppDimens.imageSize100)
            .padding(horizontal = AppDimens.padding6)
            .dragAndDropSource(
                transferData = {
                    DragAndDropTransferData(
                        clipData = ClipData.newPlainText(
                            "item",
                            gson.toJson(item)
                        )
                    )
                }
            ),
        contentAlignment = Alignment.Center
    ) {

        SvgImageFromPath(
            filePath = item.tableLocalPath,
            tint = FloorImageTintColor,
            modifier = Modifier.fillMaxSize()
        )

        Text(
            text = item.tableName.orEmpty(),
            color = Color.Black,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}






