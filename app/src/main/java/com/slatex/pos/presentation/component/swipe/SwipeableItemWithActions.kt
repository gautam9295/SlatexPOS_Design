package com.slatex.pos.presentation.component.swipe

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun SwipeableItemWithActions(
    revealedSide: SwipeToRevealSide,
    startActions: @Composable RowScope.() -> Unit = {},
    endActions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier,
    isSwipeEnabled: Boolean = true,
    resetKey: Int? = null,
    onExpanded: (SwipeToRevealSide) -> Unit = {},
    onCollapsed: () -> Unit = {},
    content: @Composable () -> Unit
) {
    var startWidth by remember { mutableFloatStateOf(0f) }
    var endWidth by remember { mutableFloatStateOf(0f) }

    val offset = remember { Animatable(0f) }

    val onExpandedState by rememberUpdatedState(onExpanded)
    val onCollapsedState by rememberUpdatedState(onCollapsed)

    // ===============================
    // External state sync
    // ===============================
    LaunchedEffect(revealedSide, startWidth, endWidth) {
        val target = when (revealedSide) {
            SwipeToRevealSide.START -> startWidth
            SwipeToRevealSide.END -> -endWidth
            SwipeToRevealSide.NONE -> 0f
        }
        if (offset.targetValue != target) {
            offset.animateTo(target)
        }
    }

    // ===============================
    // Reset handling
    // ===============================
    LaunchedEffect(resetKey) {
        if (resetKey != null) {
            offset.animateTo(0f)
            onCollapsedState()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {

        // START ACTIONS
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .onSizeChanged { startWidth = it.width.toFloat() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            startActions()
        }

        // END ACTIONS
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .onSizeChanged { endWidth = it.width.toFloat() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            endActions()
        }

        // MAIN CONTENT
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offset.value.roundToInt(), 0) }
                .pointerInput(isSwipeEnabled, startWidth, endWidth) {
                    if (!isSwipeEnabled) return@pointerInput
                    coroutineScope {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                val newOffset = (offset.value + dragAmount)
                                    .coerceIn(-endWidth, startWidth)

                                // ✅ Correct coroutine scope (PointerInputScope)
                                launch {
                                    offset.snapTo(newOffset)
                                }
                            },
                            onDragEnd = {
                                launch {
                                    val revealThreshold = 0.65f
                                    val closeThreshold = 0.25f

                                    when {
                                        offset.value > startWidth * revealThreshold -> {
                                            offset.animateTo(startWidth)
                                            onExpandedState(SwipeToRevealSide.START)
                                        }

                                        offset.value < -endWidth * revealThreshold -> {
                                            offset.animateTo(-endWidth)
                                            onExpandedState(SwipeToRevealSide.END)
                                        }

                                        offset.value.absoluteValue <
                                                max(startWidth, endWidth) * closeThreshold -> {
                                            offset.animateTo(0f)
                                            onCollapsedState()
                                        }

                                        else -> {
                                            offset.animateTo(0f)
                                            onCollapsedState()
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
        ) {
            content()
        }
    }
}


@Stable
enum class SwipeToRevealSide {
    NONE, START, END
}