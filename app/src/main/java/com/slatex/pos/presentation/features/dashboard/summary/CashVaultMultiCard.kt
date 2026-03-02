package com.slatex.pos.presentation.features.dashboard.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
fun CashVaultMultiCard(items: List<SummaryItem.KeyValue>) {

    fun find(key: String) = items.firstOrNull { it.key.equals(key, true) }

    val col1Header = listOfNotNull(find("Name"))
    val col1Content = listOfNotNull(
        find("Opening Balance"),
        find("Cash In"),
        find("Cash Out"),
        find("Cash Drop"),
        find("Sales")
    )

    val col2Header = listOfNotNull(
        find("Open Time"),
        find("Opened By")
    )
    val col2Content = listOfNotNull(
        find("Tips"),
        find("Refund"),
        find("Refunded Tips")
    )

    val col3Header = listOfNotNull(
        find("Closed Time"),
        find("Closed By")
    )
    val col3Content = listOfNotNull(
        find("Closing Balance"),
        find("Counted Closing Balance"),
        find("Different Balance"),
        find("Closing Notes")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray, RoundedCornerShape(AppDimens.radius8))
            .background(Color.White, RoundedCornerShape(AppDimens.radius8))
    ) {

        CashVaultColumn(col1Header, col1Content, Modifier.weight(1f))

        VerticalDivider(Modifier.fillMaxHeight(), 1.dp, Color.LightGray)

        CashVaultColumn(col2Header, col2Content, Modifier.weight(1f))

        VerticalDivider(Modifier.fillMaxHeight(), 1.dp, Color.LightGray)

        CashVaultColumn(col3Header, col3Content, Modifier.weight(1f))
    }
}


@Composable
fun CashVaultColumn(
    headerItems: List<SummaryItem.KeyValue>,
    contentItems: List<SummaryItem.KeyValue>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {

        // FIXED HEIGHT HEADER (uniform for all columns)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppDimens.headerSize64)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center
            ) {
                headerItems.forEach {
                    HeaderKeyValueRow(it)
                }
            }
        }

        // CONTENT
        contentItems.forEach {
            ContentKeyValueRow(it)
        }
    }
}


@Composable
fun HeaderKeyValueRow(item: SummaryItem.KeyValue) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.padding12, vertical = AppDimens.padding3),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = item.key,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = item.value,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun ContentKeyValueRow(item: SummaryItem.KeyValue) {

    val numericValue = item.value.toDoubleOrNull()

    val valueColor = when (item.key.lowercase()) {
        "opening balance", "closing balance" -> Orange
        "different balance" -> {
            if ((numericValue ?: 0.0) < 0) Color.Red else Color.Green
        }

        else -> Color.Black
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.padding12, vertical = AppDimens.padding6),
        horizontalArrangement = Arrangement.SpaceBetween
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


