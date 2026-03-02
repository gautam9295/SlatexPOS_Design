package com.slatex.pos.presentation.features.dashboard.settings.floormanagement.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.slatex.pos.domain.dto.response.sync.FloorList
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PrimaryLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloorListContent(
    modifier: Modifier = Modifier,
    selectedFloorItem: FloorList?,
    floorList: List<FloorList>,
    onItemClick: (FloorList) -> Unit
) {
    Box(
        modifier = modifier
            .background(Color.White)
            .padding(AppDimens.padding8)
    ) {
        if (floorList.isEmpty()) {
            Text(
                modifier = Modifier.fillMaxSize(),
                text = "No Data Found",
                style = MaterialTheme.typography.titleLarge.copy(
                    textAlign = TextAlign.Center, color = PrimaryLight, fontWeight = FontWeight.Bold
                )
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = AppDimens.padding8),
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding6)
            ) {

                items(floorList) { item ->
                    val isSelected = selectedFloorItem == item

                    val bgColor = when {
                        item.isBook -> AppBgWhite
                        isSelected -> AppDarkBlue
                        else -> AppBgWhite
                    }

                    val fontColor = when {
                        item.isBook -> Color.Red
                        isSelected -> Color.White
                        else -> PrimaryLight
                    }

                    FloorItemBox(
                        modifier = Modifier,
                        title = item.floorTitle ?: "",
                        bgColor = bgColor,
                        fontColor = fontColor,
                        onItemClick = { onItemClick(item) })

                }
            }
        }
    }
}