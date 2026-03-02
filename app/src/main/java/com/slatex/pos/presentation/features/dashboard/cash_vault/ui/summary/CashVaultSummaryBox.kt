package com.slatex.pos.presentation.features.dashboard.cash_vault.ui.summary

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens

@Composable
fun CashVaultSummaryBox(
    amount: String,
    cashVaultSummeryEnum: CashVaultSummeryEnum
) {

    Card(
        modifier = Modifier,
        shape = RoundedCornerShape(AppDimens.radius12),
        elevation = CardDefaults.cardElevation(AppDimens.elevation2),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )

    ) {
        Column(
            modifier = Modifier
                .heightIn(min = AppDimens.denominationCardHeight)
                .padding(horizontal = AppDimens.padding10),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppDimens.padding12),
                text = amount,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = cashVaultSummeryEnum.displayName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.Black
                )
            )
        }
    }
}

@Composable
fun CashVaultSummaryGrid(
    modifier: Modifier = Modifier,
    columns: Int = 5,
    items: List<CashVaultSummeryDto>
) {
    Box(
        modifier = modifier.clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize(),
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(AppDimens.padding12),
            verticalArrangement = Arrangement.spacedBy(AppDimens.padding12),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding12)
        ) {
            items(items, key = { it.cashVaultSummeryEnum }) { item ->
                CashVaultSummaryBox(
                    amount = item.amount,
                    cashVaultSummeryEnum = item.cashVaultSummeryEnum
                )
            }
        }
    }
}

@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL,
    device = Devices.AUTOMOTIVE_1024p, // Landscape device
)
@Composable
fun CashVaultSummaryBoxPreview() {
    val items = listOf(
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.OPENING_BALANCE,
            amount = "$100.00"
        ),
        CashVaultSummeryDto(
            cashVaultSummeryEnum = CashVaultSummeryEnum.CASH_IN,
            amount = "$100.00"
        )
    )
    CashVaultSummaryGrid(
        items = items
    )
}