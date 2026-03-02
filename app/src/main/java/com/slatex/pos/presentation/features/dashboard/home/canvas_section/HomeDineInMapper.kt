package com.slatex.pos.presentation.features.dashboard.home.canvas_section

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.slatex.pos.core.utils.extensions.toBitmap
import com.slatex.pos.domain.dto.response.sync.CanvasItem


fun CanvasItem.toUiModel(): CanvasUiItem {
    val bitmap = homeBitmap
        ?.toBitmap()
        ?.copy(Bitmap.Config.ARGB_8888, true)
        ?.asImageBitmap()
        ?: ImageBitmap(1, 1)

    return CanvasUiItem(
        tableNo = tableNO,
        floorNo = floorNo,
        image = bitmap,
        offsetX = rect.left.toFloat(),
        offsetY = rect.top.toFloat(),
        isBooked = isBooked == true,
        original = this
    )
}

data class CanvasUiItem(
    val tableNo: Int,
    val floorNo: Int,
    val image: ImageBitmap,
    val offsetX: Float,
    val offsetY: Float,
    val isBooked: Boolean,
    val original: CanvasItem
)

