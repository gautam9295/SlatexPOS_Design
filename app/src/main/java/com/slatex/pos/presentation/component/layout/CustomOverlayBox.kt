package com.slatex.pos.presentation.component.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import com.slatex.pos.theme.AppDimens

@Composable
fun BoxScope.CustomOverlayBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .matchParentSize()
            .background(
                color = Color.Black.copy(alpha = 0.15f),
                shape = RoundedCornerShape(AppDimens.radius6)
            )
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent()
                    }
                }
            }
    )
}