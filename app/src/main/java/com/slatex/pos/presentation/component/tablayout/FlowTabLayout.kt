package com.slatex.pos.presentation.component.tablayout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.slatex.pos.presentation.component.tablayout.dto.TabItem
import com.slatex.pos.theme.AppDimens

@Composable
fun FlowTabLayout(
    modifier: Modifier = Modifier,
    tabs: List<TabItem>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    LazyRow(
        modifier = modifier
            .padding(AppDimens.padding8),
        horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
    ) {
        items(tabs, key = { it.key }) { tab ->
            val isSelected = tab.key == selectedTab

            FlowTab(
                count = tab.count,
                label = tab.label,
                isSelected = isSelected,
                backgroundColor = tab.bgColor,
                badgeColor = tab.badgeColor,
                onClick = { onTabSelected(tab.key) }
            )
        }
    }
}
