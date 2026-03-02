package com.slatex.pos.presentation.features.dashboard.home.canvas_section

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.slatex.pos.theme.SkyBlueColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeFloorListContent(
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
                    textAlign = TextAlign.Center,
                    color = PrimaryLight,
                    fontWeight = FontWeight.Bold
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
                        isSelected -> AppDarkBlue
                        else -> AppBgWhite
                    }

                    val fontColor = when {
                        isSelected -> Color.White
                        else -> PrimaryLight
                    }

                    val countColor = when {
                        isSelected -> SkyBlueColor
                        else -> AppDarkBlue
                    }

                    HomeItemBox(
                        title = item.floorTitle.orEmpty(),
                        count = item.currentOrderNo,
                        countBgColor = countColor,
                        bgColor = bgColor,
                        fontColor = fontColor,
                        onItemClick = { onItemClick(item) }
                    )
                }
            }
        }
    }
}


@Composable
fun HomeItemBox(
    modifier: Modifier = Modifier,
    title: String,
    count: String,
    countBgColor: Color,
    bgColor: Color = AppBgWhite,
    fontColor: Color = PrimaryLight,
    onItemClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(AppDimens.radius8),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        onClick = onItemClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = AppDimens.padding14,
                    vertical = AppDimens.padding12
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // ✅ Title – wraps to next line naturally
            Text(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = AppDimens.padding8),
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = fontColor,
                    fontWeight = FontWeight.Bold
                )
            )

            // ✅ Count box – size based on content

            Badge(
                modifier = Modifier
                    .height(AppDimens.iconSize24)
                    .padding(horizontal = AppDimens.padding3)
                    .wrapContentWidth(),
                containerColor = countBgColor
            ) {
                Text(
                    text = count,
                    modifier = Modifier.padding(horizontal = AppDimens.padding3),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}


