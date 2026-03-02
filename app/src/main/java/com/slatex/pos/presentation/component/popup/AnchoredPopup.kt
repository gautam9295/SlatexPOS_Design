package com.slatex.pos.presentation.component.popup

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import com.slatex.pos.theme.AppDimens
import kotlin.math.roundToInt

@Composable
fun AnchoredPopup(
    showPopup: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    popupOffset: DpOffset = DpOffset(0.dp, AppDimens.padding8),
    anchor: @Composable (onAnchorPlaced: (LayoutCoordinates) -> Unit) -> Unit,
    popupContent: @Composable () -> Unit
) {
    var anchorBounds by remember { mutableStateOf<IntRect?>(null) }
    val density = LocalDensity.current

    Box(modifier = modifier) {

        // Anchor
        anchor { coordinates ->
            val bounds = coordinates.boundsInWindow()
            anchorBounds = IntRect(
                left = bounds.left.roundToInt(),
                top = bounds.top.roundToInt(),
                right = bounds.right.roundToInt(),
                bottom = bounds.bottom.roundToInt()
            )
        }

        if (showPopup && anchorBounds != null) {
            Popup(
                onDismissRequest = onDismiss,
                popupPositionProvider = remember(anchorBounds, popupOffset) {
                    object : PopupPositionProvider {

                        override fun calculatePosition(
                            anchorBoundsIgnored: IntRect,
                            windowSize: IntSize,
                            layoutDirection: LayoutDirection,
                            popupContentSize: IntSize
                        ): IntOffset {

                            val anchor = anchorBounds!!
                            val xOffsetPx =
                                with(density) { popupOffset.x.toPx() }.roundToInt()
                            val yOffsetPx =
                                with(density) { popupOffset.y.toPx() }.roundToInt()

                            val spaceBelow = windowSize.height - anchor.bottom
                            val spaceAbove = anchor.top

                            val showBelow =
                                spaceBelow >= popupContentSize.height + yOffsetPx

                            // Horizontal position
                            val rawX = anchor.left + xOffsetPx
                            val maxX = windowSize.width - popupContentSize.width
                            val safeX = rawX.coerceIn(0, maxX)

                            // Vertical position (NO overlap)
                            val y = if (showBelow) {
                                anchor.bottom + yOffsetPx
                            } else {
                                anchor.top - popupContentSize.height - yOffsetPx
                            }

                            return IntOffset(safeX, y)
                        }
                    }
                }
            ) {
                popupContent()
            }
        }
    }
}