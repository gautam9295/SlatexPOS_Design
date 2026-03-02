package com.slatex.pos.presentation.component.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

@Composable
fun <T> EqualHeightLazyGrid(
    items: List<T>,
    columns: Int,
    horizontalSpacing: Dp,
    verticalSpacing: Dp,
    key: ((T) -> Any)? = null,   // ✅ optional
    itemContent: @Composable (T, Modifier) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        modifier = Modifier.fillMaxSize()
    ) {

        items(items.chunked(columns),
            key = if (key != null) {
                { row ->
                    row.joinToString("_") { key(it).toString() }
                }
            } else {
                null
            }
            ) { rowItems ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),   // <-- key! tallest item decides height
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
            ) {

                rowItems.forEach { item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()      // <-- equal height
                    ) {
                        itemContent(item, Modifier.fillMaxHeight())
                    }
                }

                // fill empty cells in last row
                if (rowItems.size < columns) {
                    repeat(columns - rowItems.size) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}