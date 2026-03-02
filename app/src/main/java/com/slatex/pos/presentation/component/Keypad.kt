package com.slatex.pos.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slatex.pos.flavor.FlavorManager
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PinButtonColour

@Composable
fun Keypad(
    isFromDialog: Boolean = false,
    onNumberClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onDoneClick: () -> Unit
) {

    val rowSize: Dp = if (isFromDialog) AppDimens.padding16 else AppDimens.iconSize40
    val iconSize: Dp = if (isFromDialog) AppDimens.iconSize60 else AppDimens.pinKeypadIconSize64


    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(rowSize)) {
                row.forEach { num ->
                    KeypadButton(isFromDialog,num) { onNumberClick(num) }
                }
            }
            Spacer(modifier = Modifier.height(rowSize))
        }

        // bottom row`
        Row(horizontalArrangement = Arrangement.spacedBy(rowSize)) {

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .size(iconSize)
            ) {
                Icon(
                    painter = painterResource(id = FlavorManager.getChangePinDeleteImage()),
                    contentDescription = "Delete"
                )
            }

            KeypadButton(isFromDialog,"0") { onNumberClick("0") }

            IconButton(
                onClick = onDoneClick,
                modifier = Modifier
                    .size(iconSize)
            ) {
                Icon(
                    painter = painterResource(id = FlavorManager.getChangePinDoneImage()),
                    contentDescription = "Done"
                )
            }
        }
    }
}

@Composable
fun KeypadButton(isFromDialog: Boolean = false, text: String, onClick: () -> Unit) {
    val boxSize: Dp = if (isFromDialog) AppDimens.iconSize60 else AppDimens.pinKeypadIconSize64
    Box(
        modifier = Modifier
            .size(boxSize)
            .clip(CircleShape)
            .background(PinButtonColour)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}