package com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.viewinterop.AndroidView
import com.slatex.pos.R
import com.slatex.pos.core.utils.extensions.createBitmapFromLayout
import com.slatex.pos.core.utils.extensions.toBase64
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.FloorManagementViewModel
import kotlinx.coroutines.launch


@Composable
fun DragDropScreen(
    viewModel: FloorManagementViewModel,
    modifier: Modifier = Modifier,
    canvasList: List<CanvasItem>,
    listener: CanvasActionListener
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 🔑 shared canvas size
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { canvasSize = it }
    ) {

        AndroidView(
            factory = {
                DragDropHostView(context).apply {

                    onDrop = { table, x, y ->

                        scope.launch {

                            val bitmap = createBitmapFromLayout(
                                context,
                                R.layout.table_layout_item,
                                table
                            ) ?: return@launch

                            val bmpW = bitmap.width
                            val bmpH = bitmap.height

                            val safeX = x.coerceIn(0, canvasSize.width - bmpW)
                            val safeY = y.coerceIn(0, canvasSize.height - bmpH)

                            val proposedRect = RectDto(
                                left = safeX,
                                top = safeY,
                                right = safeX + bmpW,
                                bottom = safeY + bmpH
                            )

                            // ❌ OUTSIDE CANVAS
                            if (
                                proposedRect.left < 0 ||
                                proposedRect.top < 0 ||
                                proposedRect.right > canvasSize.width ||
                                proposedRect.bottom > canvasSize.height
                            ) {
                                viewModel.sendError("Cannot place outside canvas")
                                return@launch
                            }

                            // ❌ OVERLAP
                            val isOverlapping = viewModel.hasOverlap(
                                proposedRect,
                                floorNo = table.branchTableFloorId
                            )
                            if (isOverlapping) {
                                viewModel.sendError("Cannot place here! Overlaps with another item")
                                return@launch
                            } else {
                                // ✅ SAFE TO ADD
                                val item = CanvasItem(
                                    tableNO = table.tableId ?: 0,
                                    tableName = table.tableName ?: "",
                                    floorNo = table.branchTableFloorId,
                                    tableOption = "1",
                                    rect = proposedRect,
                                    bitmap = bitmap.toBase64(),
                                    homeBitmap = bitmap.toBase64(),
                                    isBooked = false,
                                    disable = canvasList.size == 1,
                                    sessionId = "",
                                    seatingCapacity = table.seatingCapacity
                                )
                                viewModel.markFloorDirty(table.branchTableFloorId)

                                viewModel.insertCanvasList(canvasList + item)
                                listener.onSave(canvasList + item)
                            }


                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        DragDropCanvas(
            modifier = Modifier.fillMaxSize(),
            canvasList = canvasList,
            viewModel = viewModel,
            listener = listener
        )
    }
}


