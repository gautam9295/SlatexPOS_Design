package com.slatex.pos


import android.R.attr.scaleX
import android.R.attr.scaleY
import android.R.attr.translationX
import android.R.attr.translationY
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import android.graphics.Canvas
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.slatex.pos.theme.SlatexPosTheme


@Preview(showSystemUi = true, showBackground = true)
@Composable
fun PopUpWindowPreview() {
    SlatexPosTheme {
        // Example: Decoding drawables into Bitmaps for the dynamic list
        val context = LocalContext.current
        val redBitmap = context.drawableResToBitmap(R.drawable.red_box)
        val blueBitmap = context.drawableResToBitmap(R.drawable.blue_box)
        val yellowBitmap = context.drawableResToBitmap(R.drawable.yellow_box)
        val greenBitmap = context.drawableResToBitmap(R.drawable.green_box)

        val initialItems = listOf(
            DroppedImage(101, redBitmap),
            DroppedImage(102, blueBitmap),
            DroppedImage(103, yellowBitmap),
            DroppedImage(104, greenBitmap),
        )

        DynamicDragDropEditor(
            initialAvailableItems = initialItems,
            imageSizeDp = 110.dp,
            onStateChanged = { available, dropped ->
                // Handle updates here
            }
        )
    }
}


/* -------------------- UPDATED DATA MODEL -------------------- */

data class DroppedImage(
    val id: Long,
    val bitmap: Bitmap?, // Changed from resId to Bitmap
    val position: DpOffset = DpOffset(0.dp, 0.dp)
)

/* -------------------- DYNAMIC COMPONENT -------------------- */

@Composable
fun DynamicDragDropEditor(
    modifier: Modifier = Modifier,
    initialAvailableItems: List<DroppedImage>,
    imageSizeDp: Dp = 100.dp,
    canvasBackgroundColor: Color = Color(0xFFF5F5F5),
    trayBackgroundColor: Color = Color.DarkGray,
    onStateChanged: (available: List<DroppedImage>, dropped: List<DroppedImage>) -> Unit = { _, _ -> }
) {
    val density = LocalDensity.current
    val imageSizePx = with(density) { imageSizeDp.toPx() }

    val availableItems = remember { mutableStateListOf(*initialAvailableItems.toTypedArray()) }
    val droppedItems = remember { mutableStateListOf<DroppedImage>() }

    val positionStateMap = remember { mutableStateMapOf<Long, MutableState<DpOffset>>() }

    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var canvasRootOffset by remember { mutableStateOf(Offset.Zero) }

    val itemRootOffsets = remember { mutableStateMapOf<Long, Offset>() }

    var isDraggingFromTray by remember { mutableStateOf(false) }
    var dragPreviewItem by remember { mutableStateOf<DroppedImage?>(null) }
    var dragPreviewOffset by remember { mutableStateOf(Offset.Zero) }

    // ===== ZOOM + PAN STATE =====
    var canvasScale by remember { mutableStateOf(1f) }
    var canvasPan by remember { mutableStateOf(Offset.Zero) }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        canvasScale = (canvasScale * zoomChange).coerceIn(0.5f, 3f)
        canvasPan += panChange
    }

    fun ensurePositionState(item: DroppedImage) {
        if (!positionStateMap.containsKey(item.id)) {
            positionStateMap[item.id] = mutableStateOf(item.position)
        }
    }

    LaunchedEffect(availableItems.size, droppedItems.size) {
        onStateChanged(
            availableItems.toList(),
            droppedItems.map {
                val pos = positionStateMap[it.id]?.value ?: it.position
                it.copy(position = pos)
            }
        )
    }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {

            /* ---------------- CANVAS WITH ZOOM + PAN ---------------- */
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(canvasBackgroundColor)
                    .onGloballyPositioned { coords ->
                        canvasSize = coords.size
                        canvasRootOffset = coords.positionInRoot()
                    }
                    .transformable(transformState) // ✅ pinch + pan
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                canvasScale = 1f
                                canvasPan = Offset.Zero
                            }
                        )
                    }
                    .graphicsLayer {
                        scaleX = canvasScale
                        scaleY = canvasScale
                        translationX = canvasPan.x
                        translationY = canvasPan.y
                    }
            ) {

                droppedItems.forEach { item ->
                    key(item.id) {
                        ensurePositionState(item)
                        val posState = positionStateMap[item.id]!!

                        Box(
                            modifier = Modifier
                                .offset(posState.value.x, posState.value.y)
                                .size(imageSizeDp)
                                .pointerInput(item.id) {
                                    detectTapGestures(onLongPress = {
                                        droppedItems.remove(item)
                                        positionStateMap.remove(item.id)
                                        availableItems.add(item.copy(position = DpOffset.Zero))
                                    })
                                }
                                .pointerInput(item.id) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()

                                        // ✅ Adjust for zoom
                                        val dx = with(density) {
                                            (dragAmount.x / canvasScale).toDp()
                                        }
                                        val dy = with(density) {
                                            (dragAmount.y / canvasScale).toDp()
                                        }

                                        val newDp = DpOffset(
                                            posState.value.x + dx,
                                            posState.value.y + dy
                                        )

                                        val maxX = with(density) {
                                            canvasSize.width.toDp() - imageSizeDp
                                        }
                                        val maxY = with(density) {
                                            canvasSize.height.toDp() - imageSizeDp
                                        }

                                        val clamped = DpOffset(
                                            newDp.x.coerceIn(0.dp, maxX),
                                            newDp.y.coerceIn(0.dp, maxY)
                                        )

                                        val newPx = Offset(
                                            with(density) { clamped.x.toPx() },
                                            with(density) { clamped.y.toPx() }
                                        )

                                        val overlaps = droppedItems.any { other ->
                                            if (other.id == item.id) false else {
                                                val otherPos =
                                                    positionStateMap[other.id]?.value
                                                        ?: other.position

                                                val otherPx = Offset(
                                                    with(density) { otherPos.x.toPx() },
                                                    with(density) { otherPos.y.toPx() }
                                                )

                                                rectOverlapPx(
                                                    newPx,
                                                    imageSizePx,
                                                    otherPx,
                                                    imageSizePx
                                                )
                                            }
                                        }

                                        if (!overlaps) {
                                            posState.value = clamped
                                        }
                                    }
                                }
                        ) {
                            EditorBitmapItem(bitmap = item.bitmap, label = "Table")
                        }
                    }
                }
            }

            /* ---------------- TRAY ---------------- */
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(trayBackgroundColor)
            ) {
                LazyRow(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(availableItems, key = { it.id }) { item ->
                        Box(
                            modifier = Modifier
                                .size(imageSizeDp)
                                .onGloballyPositioned { coords ->
                                    itemRootOffsets[item.id] = coords.positionInRoot()
                                }
                                .pointerInput(item.id) {
                                    detectDragGestures(
                                        onDragStart = {
                                            isDraggingFromTray = true
                                            dragPreviewItem = item
                                        },
                                        onDrag = { change, _ ->
                                            val topLeft =
                                                itemRootOffsets[item.id] ?: Offset.Zero
                                            dragPreviewOffset =
                                                topLeft + change.position
                                            change.consume()
                                        },
                                        onDragEnd = {
                                            isDraggingFromTray = false

                                            val rawPx =
                                                dragPreviewOffset -
                                                        canvasRootOffset -
                                                        Offset(
                                                            imageSizePx / 2f,
                                                            imageSizePx / 2f
                                                        )

                                            // ✅ Adjust for zoom + pan
                                            val dropPx =
                                                (rawPx - canvasPan) / canvasScale

                                            val dropDp = with(density) {
                                                DpOffset(
                                                    dropPx.x.toDp(),
                                                    dropPx.y.toDp()
                                                )
                                            }

                                            val isInsideCanvas =
                                                dropPx.x in 0f..(canvasSize.width - imageSizePx) &&
                                                        dropPx.y in 0f..(canvasSize.height - imageSizePx)

                                            if (isInsideCanvas) {
                                                val overlaps = droppedItems.any {
                                                    val otherPos =
                                                        positionStateMap[it.id]?.value
                                                            ?: it.position

                                                    val otherPx = Offset(
                                                        with(density) {
                                                            otherPos.x.toPx()
                                                        },
                                                        with(density) {
                                                            otherPos.y.toPx()
                                                        }
                                                    )

                                                    rectOverlapPx(
                                                        dropPx,
                                                        imageSizePx,
                                                        otherPx,
                                                        imageSizePx
                                                    )
                                                }

                                                if (!overlaps) {
                                                    droppedItems.add(
                                                        item.copy(position = dropDp)
                                                    )
                                                    positionStateMap[item.id] =
                                                        mutableStateOf(dropDp)
                                                    availableItems.remove(item)
                                                }
                                            }

                                            dragPreviewItem = null
                                        }
                                    )
                                }
                        ) {
                            EditorBitmapItem(bitmap = item.bitmap, label = "Add")
                        }
                    }
                }
            }
        }

        /* ---------------- DRAG PREVIEW ---------------- */
        if (isDraggingFromTray && dragPreviewItem != null) {
            Box(
                modifier = Modifier
                    .size(imageSizeDp)
                    .zIndex(10f)
                    .offset {
                        IntOffset(
                            (dragPreviewOffset.x - imageSizePx / 2).toInt(),
                            (dragPreviewOffset.y - imageSizePx / 2).toInt()
                        )
                    }
            ) {
                EditorBitmapItem(
                    bitmap = dragPreviewItem!!.bitmap,
                    label = "Moving"
                )
            }
        }
    }
}


/* --- BITMAP RENDERER --- */

@Composable
fun EditorBitmapItem(bitmap: Bitmap?, label: String) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White, RoundedCornerShape(8.dp))
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Fallback if bitmap is null
            Box(Modifier.fillMaxSize().background(Color.Gray))
        }

        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
                .background(Color.Black.copy(0.6f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

/* --- HELPERS --- */

fun rectOverlapPx(pos1: Offset, size1: Float, pos2: Offset, size2: Float): Boolean {
    val r1 = Rect(pos1, Size(size1, size1))
    val r2 = Rect(pos2, Size(size2, size2))
    return r1.overlaps(r2)
}

fun Context.drawableResToBitmap(
    @DrawableRes resId: Int,
    width: Int? = null,
    height: Int? = null
): Bitmap {
    val drawable = ContextCompat.getDrawable(this, resId)
        ?: throw IllegalArgumentException("Drawable not found")

    // If it's already a BitmapDrawable
    if (drawable is BitmapDrawable) {
        return drawable.bitmap
    }

    val w = width ?: drawable.intrinsicWidth.coerceAtLeast(1)
    val h = height ?: drawable.intrinsicHeight.coerceAtLeast(1)

    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)

    return bitmap
}

