package com.slatex.pos.presentation.features.dashboard.home.canvas_section

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.presentation.component.appbar.CommonAppBar
import com.slatex.pos.theme.AppBgWhite


@Composable
fun HomeDineInSection(
    modifier: Modifier = Modifier,
    viewModel: HomeDineInViewModel = hiltViewModel(),
    onTableClicked: (CanvasItem) -> Unit,
    isFromDialog: Boolean,
    onBack: () -> Unit
) {
    val floorList by viewModel.floorList.collectAsStateWithLifecycle()
    val selectedFloor by viewModel.selectedFloor.collectAsStateWithLifecycle()
    val canvasUiList by viewModel.canvasUiList.collectAsStateWithLifecycle()
    Column(modifier = modifier) {
        if (isFromDialog) {
            CommonAppBar("Table", onBack = onBack, modifier = Modifier.padding(horizontal = 0.dp))
        }
        Row() {
            HomeFloorListContent(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(Color.White)
                    .weight(.20f),
                selectedFloorItem = selectedFloor,
                floorList = floorList,
                onItemClick = { floor ->
                    viewModel.onFloorClicked(floor)
                }
            )

            HomeCanvas(
                modifier = Modifier
                    .weight(0.80f)
                    .background(AppBgWhite)
                    .fillMaxHeight(),
                canvasList = canvasUiList,
                onClick = { canvasItem ->
                    onTableClicked(canvasItem.original)
                }
            )

        }
    }

}