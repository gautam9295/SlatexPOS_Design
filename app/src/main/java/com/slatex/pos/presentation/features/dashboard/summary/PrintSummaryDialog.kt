package com.slatex.pos.presentation.features.dashboard.summary

import com.slatex.pos.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import com.slatex.pos.domain.dto.response.summary.SummaryGroup
import com.slatex.pos.domain.dto.response.summary.SummaryItem
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.features.order.dialogs.open_item_dialog.DialogHeaderRow
import com.slatex.pos.theme.AppDimens
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue

@Composable
fun PrintSummaryDialog(
    groups: List<SummaryGroup>,
    cashVaultEntries: List<List<SummaryItem.KeyValue>>,
    orderTypeEntries: List<List<SummaryItem.KeyValue>>,
    selectedTabs: Set<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit,
    onPrint: () -> Unit
)
{

    val printableGroups = groups.filter { group ->
        when {
            group.title.equals("CashVault Summary", true) ->
                cashVaultEntries.isNotEmpty()

            group.title.equals("Order Type Summary", true) ->
                orderTypeEntries.isNotEmpty()

            else ->
                group.items.isNotEmpty()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding16)
        ) {
            Column(
                modifier = Modifier.padding(AppDimens.padding16)
            ) {

                /** HEADER **/
                DialogHeaderRow(
                    title = "Print",
                    icon = R.drawable.ic_close,
                    onIconClick = onDismiss
                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))

                /** TAB SELECTION LIST **/
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(AppDimens.padding12),
                    modifier = Modifier.weight(1f, fill = false)
                ) {

                    items(printableGroups) { group ->
                        SelectableSummaryRow(
                            title = group.title,
                            isSelected = selectedTabs.contains(group.title),
                            onClick = { onToggle(group.title) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(AppDimens.padding20))

                /** ACTION BUTTONS **/
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding12)
                ) {

                    CustomButton(
                        text = "Cancel",
                        bgColor = Color.LightGray,
                        textColor = Color.Black,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )

                    CustomButton(
                        text = "Print",
                        bgColor = AppDarkBlue,
                        enabled = selectedTabs.isNotEmpty(),
                        onClick = onPrint,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}






@Composable
fun SelectableSummaryRow(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(
                BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .clickable { onClick() }
            .padding(
                horizontal = AppDimens.padding16,
                vertical = AppDimens.padding12
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            /** TITLE **/
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )

            /** CHECK / UNCHECK ICON **/
            Icon(
                painter = painterResource(
                    id = if (isSelected)
                        R.drawable.ic_checked
                    else
                        R.drawable.ic_uncheck
                ),
                contentDescription = null,
                modifier = Modifier.size(AppDimens.iconSize24)
            )
        }
    }
}

