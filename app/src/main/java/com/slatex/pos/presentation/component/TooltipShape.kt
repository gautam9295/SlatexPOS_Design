package com.slatex.pos.presentation.component

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

class TooltipShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            // Rounded rectangle part
            val cornerRadius = CornerRadius(16f, 16f)
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, 0f, size.width, size.height - 20f),
                    topLeft = cornerRadius,
                    topRight = cornerRadius,
                    bottomLeft = cornerRadius,
                    bottomRight = cornerRadius
                )
            )
            // Triangle part (tooltip tail)
            moveTo(size.width / 2 - 20f, size.height - 20f)
            lineTo(size.width / 2, size.height)
            lineTo(size.width / 2 + 20f, size.height - 20f)
            close()
        }
        return Outline.Generic(path)
    }
}