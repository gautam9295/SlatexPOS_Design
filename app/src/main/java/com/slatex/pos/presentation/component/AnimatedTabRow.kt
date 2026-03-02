package com.slatex.pos.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabPosition
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.PrimaryLight

@Composable
fun AnimatedTabRow(
    modifier: Modifier = Modifier.wrapContentHeight(),
    list: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
) {
    val animatedSelectedIndex = remember { mutableIntStateOf(selectedIndex) }

    TabRow(
        selectedTabIndex = animatedSelectedIndex.intValue,
        modifier = modifier
            .border(width = 1.dp, color = PrimaryLight, shape = RoundedCornerShape(50))
            .clip(RoundedCornerShape(50)),
        divider = {}, // No divider
        indicator = { tabPositions: List<TabPosition> ->
            // Animate the indicator moving between tabs
            val currentTabPosition = tabPositions[animatedSelectedIndex.value]
            val indicatorOffset by animateDpAsState(
                targetValue = currentTabPosition.left
            )
            Box(
                Modifier
                    .fillMaxHeight()
                    .wrapContentSize(align = Alignment.CenterStart)
                    .offset(x = indicatorOffset)
                    .width(currentTabPosition.width)
                    .background(color = Color.White, shape = RoundedCornerShape(50))
            )
        },
        containerColor = PrimaryLight
    ) {
        list.forEachIndexed { index, text ->
            val selected = animatedSelectedIndex.intValue == index
            val backgroundColor by animateColorAsState(
                targetValue = if (selected) Color.White else PrimaryLight
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) PrimaryLight else Color.White
            )

            Tab(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(backgroundColor),
                selected = selected,
                onClick = {
                    animatedSelectedIndex.value = index
                    onTabSelected(index)
                },
                text = {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor
                    )
                }
            )
        }
    }
}
