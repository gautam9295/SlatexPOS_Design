package com.slatex.pos.presentation.features.dashboard.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.slatex.pos.R
import com.slatex.pos.presentation.component.button.CustomOutlinedButton
import com.slatex.pos.presentation.component.textfield.CustomIconTextField
import com.slatex.pos.theme.AppDimens

@Composable
fun SearchBarRow(
    searchQuery: String,
    selectedStatus: String,
    statusColorMap: Map<String, Color>,
    showFilterMenu: Boolean,
    onSearchChange: (String) -> Unit,
    onMenuItemClick: (String) -> Unit,
    onHistoryClick: () -> Unit,
    onStatusClick: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CustomIconTextField(
            modifier = Modifier.weight(6f),
            value = searchQuery,
            leadingIcon = R.drawable.ic_search,
            placeholder = "Search",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            onValueChange = onSearchChange
        )

        Spacer(modifier = Modifier.width(AppDimens.padding16))

        CustomOutlinedButton(
            modifier = Modifier.weight(2f),
            text = "Order History",
            onClick = onHistoryClick
        )

        Spacer(modifier = Modifier.width(AppDimens.padding16))

        Box(modifier = Modifier.weight(2.2f)) {
            CustomOutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                text = selectedStatus,
                icon = R.drawable.ic_order_filter_icon,
                onClick = onStatusClick
            )

            DropdownMenu(
                modifier = Modifier.background(Color.White),
                expanded = showFilterMenu,
                onDismissRequest = onDismissRequest
            ) {
                statusColorMap.forEach { (status, color) ->
                    DropdownMenuItem(
                        onClick = { onMenuItemClick(status) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = AppDimens.padding3)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(AppDimens.padding8)
                                        .rotate(45f)
                                        .background(color, RectangleShape)
                                )
                                Spacer(modifier = Modifier.width(AppDimens.padding8))
                                Text(status)
                            }
                        }
                    )
                }
            }
        }
    }
}
