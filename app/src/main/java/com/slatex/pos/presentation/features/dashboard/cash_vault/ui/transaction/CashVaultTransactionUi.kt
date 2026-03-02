package com.slatex.pos.presentation.features.dashboard.cash_vault.ui.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.slatex.pos.core.utils.DateUtil.utcToLocal
import com.slatex.pos.core.utils.extensions.getStatusDebitCredit
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens


@Composable
fun CashVaultTransactionItem(
    item: CashDrawerHistory,
    modifier: Modifier = Modifier
) {
    // Compute once per item
    val (status, debit, credit) = remember(item) {
        item.getStatusDebitCredit()
    }

    val dateTime = remember(item.localDateTime) {
        item.localDateTime.utcToLocal()
    }

    val invoiceNo = remember(item.invoiceNo) {
        item.invoiceNo?.takeIf { it.isNotBlank() } ?: "-"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
    ) {
        TableCell(dateTime)
        TableCell(status)
        TableCell(invoiceNo)
        TableCell(debit)
        TableCell(credit)
    }
}


@Composable
private fun RowScope.TableCell(
    text: String,
    isHeader: Boolean = false,
    weight: Float = 1f,
    textColor: Color = Color.Black,
    modifier: Modifier = Modifier
) {
    // ✅ Read theme values in composable scope
    val headerStyle = MaterialTheme.typography.titleMedium
    val bodyStyle = MaterialTheme.typography.titleSmall

    // ✅ Safe to remember derived styles
    val textStyle = remember(isHeader, textColor, headerStyle, bodyStyle) {
        if (isHeader) {
            headerStyle.copy(
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center
            )
        } else {
            bodyStyle.copy(
                fontWeight = FontWeight.Normal,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }

    Box(
        modifier = modifier
            .weight(weight)
            .padding(
                horizontal = AppDimens.padding3,
                vertical = AppDimens.padding10
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = textStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Header(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
    ) {
        TableCell("Date & Time", true)
        TableCell("Status", true)
        TableCell("Invoice No", true)
        TableCell("Debit", true)
        TableCell("Credit", true)
    }
}

@Composable
fun TransactionListSection(
    openingBalance : CashDrawerHistory?,
    historyList: List<CashDrawerHistory>,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(Color.White),
        modifier = modifier,
        elevation = CardDefaults.cardElevation(AppDimens.elevation2)
    ) {


        Column(
            modifier = Modifier
        ) {
            Header(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppBgWhite)
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(historyList) { index, item ->
                    val backgroundColor = remember(index) {
                        if (index % 2 == 0) Color.White  else AppBgWhite
                    }
                    CashVaultTransactionItem(
                        item,
                        modifier = Modifier.background(color = backgroundColor),
                    )
                }
                if (openingBalance != null){
                    item {
                        CashVaultTransactionItem(
                            openingBalance,
                            modifier = Modifier.background(color = if(historyList.size%2==0) Color.White else AppBgWhite),
                        )
                    }
                }
            }
        }
    }
}
