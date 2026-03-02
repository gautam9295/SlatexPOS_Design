package com.slatex.pos.presentation.features.dashboard.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slatex.pos.domain.dto.response.summary.SummaryItem
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.Orange


@Composable
fun OrderTypeSummaryMainCard(
    entries: List<List<SummaryItem.KeyValue>>
) {
    // Map by order type value (Dine In / Take Away / Delivery)
    val orderTypeMap = entries.mapNotNull { list ->
        val orderType = list.firstOrNull {
            it.key.equals("Order Type", true)
        }?.value

        orderType?.let { it to list }
    }.toMap()


    // Maintain required order
    val orderedLists = listOfNotNull(
        orderTypeMap["Dine-In"],
        orderTypeMap["Takeaway"],
        orderTypeMap["Delivery"]
    )

    if (orderedLists.isEmpty()) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .border(
                1.dp,
                Color.LightGray,
                RoundedCornerShape(AppDimens.radius8)
            )
            .background(
                Color.White,
                RoundedCornerShape(AppDimens.radius8)
            )
    ) {

        orderedLists.forEachIndexed { index, items ->

            OrderTypeColumn(
                items = items,
                modifier = Modifier.weight(1f)
            )

            // Divider only between columns
            if (index != orderedLists.lastIndex) {
                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    thickness = 1.dp,
                    color = Color.LightGray
                )
            }
        }
    }
}

@Composable
fun OrderTypeColumn(
    items: List<SummaryItem.KeyValue>,
    modifier: Modifier = Modifier
) {
    fun find(key: String) = items.firstOrNull { it.key.equals(key, true) }

    val headerItem = find("Order Type")

    val contentItems = listOfNotNull(
        find("Order Count"),
        find("Sale"),
        find("Tips")
    )

    Column(modifier = modifier) {

        // HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppDimens.headerSize64)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            headerItem?.let {
                OrderTypeHeaderRow(it)
            }
        }

        // CONTENT
        contentItems.forEach {
            OrderTypeContentRow(it)
        }
    }
}

@Composable
fun OrderTypeHeaderRow(item: SummaryItem.KeyValue) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.padding12),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = item.value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun OrderTypeContentRow(item: SummaryItem.KeyValue) {

    val valueColor = when (item.key.lowercase()) {
        "sale" -> Orange
        "tips" -> Color.Green
        else -> Color.Black
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = AppDimens.padding12,
                vertical = AppDimens.padding8
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.key,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.DarkGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}