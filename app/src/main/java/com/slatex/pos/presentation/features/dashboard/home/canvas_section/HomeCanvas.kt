package com.slatex.pos.presentation.features.dashboard.home.canvas_section

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer


@Composable
fun HomeCanvas(
    canvasList: List<CanvasUiItem>,
    modifier: Modifier = Modifier,
    onClick: (CanvasUiItem) -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {

        canvasList.forEach { item ->

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = item.offsetX
                        translationY = item.offsetY
                    }
                    .clickable { onClick(item) },
                contentAlignment = Alignment.Center
            ) {

                Image(
                    bitmap = item.image,
                    contentDescription = null
                )

            }
        }
    }
}

