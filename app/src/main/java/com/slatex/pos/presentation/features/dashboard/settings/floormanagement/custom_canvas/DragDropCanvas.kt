package com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas

import android.graphics.Rect
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.FloorManagementViewModel


@Composable
fun DragDropCanvas(
    viewModel: FloorManagementViewModel,
    canvasList: List<CanvasItem>,
    modifier: Modifier = Modifier,
    listener: CanvasActionListener? = null
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    // 🔑 Track current positions of all items (including those being dragged)
    // This map stores the current rect position for each item by tableNO
    // Using mutableStateMapOf to persist across recompositions while allowing updates
    val currentPositions = remember {
        mutableStateMapOf<Int, RectDto>()
    }

    // 🔄 Sync currentPositions with canvasList, but preserve positions of items being dragged
    // This ensures new items are added and removed items are cleaned up
    LaunchedEffect(canvasList) {
        val canvasTableNos = canvasList.map { it.tableNO }.toSet()

        // Remove items that are no longer in canvasList
        currentPositions.keys.removeAll { tableNO -> tableNO !in canvasTableNos }

        // Add/update items from canvasList (only if not already present or if rect changed)
        // Note: We preserve existing entries to maintain drag state
        canvasList.forEach { item ->
            if (!currentPositions.containsKey(item.tableNO)) {
                currentPositions[item.tableNO] = item.rect
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { canvasSize = it }
    ) {

        canvasList.forEach { item ->

            val image = viewModel.imageFor(item) ?: return@forEach

            // 🔥 Local smooth drag state
            var offsetX by remember(item.tableNO, item.rect) {
                mutableStateOf(item.rect.left.toFloat())
            }
            var offsetY by remember(item.tableNO, item.rect) {
                mutableStateOf(item.rect.top.toFloat())
            }


            var lastValidRect by remember(item.tableNO) {
                mutableStateOf(item.rect)
            }

            var isDragBlocked by remember { mutableStateOf(false) }
            var errorShown by remember { mutableStateOf(false) }

            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier
                    .graphicsLayer {
                        translationX = offsetX
                        translationY = offsetY
                    }
                    .pointerInput(item.tableNO) {
                        detectDragGestures(

                            // 🟢 DRAG START
                            onDragStart = {
                                isDragBlocked = false
                                errorShown = false
                                viewModel.markFloorDirty(item.floorNo)
                                lastValidRect = item.rect
                                // Update current position map with initial position
                                currentPositions[item.tableNO] = item.rect
                            },

                            // 🔵 DRAG MOVE
                            onDrag = { change, dragAmount ->
                                change.consume()

                                if (isDragBlocked) return@detectDragGestures

                                val proposedLeft =
                                    (offsetX + dragAmount.x)
                                        .toInt()
                                        .coerceIn(
                                            0,
                                            canvasSize.width - item.rect.width()
                                        )

                                val proposedTop =
                                    (offsetY + dragAmount.y)
                                        .toInt()
                                        .coerceIn(
                                            0,
                                            canvasSize.height - item.rect.height()
                                        )

                                val proposedRect = Rect(
                                    proposedLeft,
                                    proposedTop,
                                    proposedLeft + item.rect.width(),
                                    proposedTop + item.rect.height()
                                )

                                // ✅ Use currentPositions map instead of canvasList for accurate overlap detection
                                // This ensures we check against the actual current positions of all items,
                                // including those that are currently being dragged
                                val overlaps = currentPositions.any { (otherTableNO, otherRect) ->
                                    otherTableNO != item.tableNO &&
                                            Rect.intersects(
                                                otherRect.toRect(),
                                                proposedRect
                                            )
                                }

                                if (overlaps) {
                                    // ❌ BLOCK DRAG + SHOW ERROR ONCE
                                    isDragBlocked = true

                                    if (!errorShown) {
                                        errorShown = true
                                        viewModel.sendError(
                                            "Cannot place here! Overlaps with another table"
                                        )
                                    }

                                    // revert to last valid position
                                    offsetX = lastValidRect.left.toFloat()
                                    offsetY = lastValidRect.top.toFloat()

                                    return@detectDragGestures
                                }

                                // ✅ Smooth movement
                                offsetX = proposedLeft.toFloat()
                                offsetY = proposedTop.toFloat()

                                lastValidRect = item.rect.copy(
                                    left = proposedLeft,
                                    top = proposedTop,
                                    right = proposedLeft + item.rect.width(),
                                    bottom = proposedTop + item.rect.height()
                                )

                                // 🔑 Update current position map with the new position
                                // This ensures other items checking for overlaps will see the updated position
                                currentPositions[item.tableNO] = lastValidRect

                                viewModel.markFloorDirty(item.floorNo)
                                listener?.onItemDragged(
                                    item,
                                    proposedLeft,
                                    proposedTop
                                )
                            },

                            // 🟢 DRAG END
                            onDragEnd = {
                                if (!isDragBlocked) {
                                    val updatedItem = item.copy(
                                        rect = lastValidRect
                                    )

                                    // 🔑 Ensure current position map is updated with final position
                                    currentPositions[item.tableNO] = lastValidRect

                                    viewModel.updateCanvasLocal(updatedItem)
                                    viewModel.markFloorDirty(item.floorNo)
                                    listener?.onDragFinish(updatedItem)
                                    listener?.onSelected(updatedItem)
                                } else {
                                    // 🔑 If drag was blocked, revert to original position in map
                                    currentPositions[item.tableNO] = item.rect
                                }
                            }
                        )
                    }
                    .pointerInput(item.tableNO) {
                        detectTapGestures(
                            onLongPress = {
                                listener?.onLongPress(item)
                            }
                        )
                    }
            )
        }
    }
}

interface CanvasActionListener {
    fun onItemAdded(item: CanvasItem, x: Float, y: Float)
    fun onItemDragged(item: CanvasItem, newX: Int, newY: Int)
    fun onDragFinish(item: CanvasItem)
    fun onSelected(item: CanvasItem)
    fun onLongPress(item: CanvasItem)
    fun onSave(item: List<CanvasItem>)
}
