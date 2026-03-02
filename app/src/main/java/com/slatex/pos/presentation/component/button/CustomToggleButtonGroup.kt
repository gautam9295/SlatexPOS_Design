package com.slatex.pos.presentation.component.button

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.orderCardRefundedStatusColour


@Composable
fun CustomToggleButtonGroup(
    modifier: Modifier = Modifier,
    selectedIndex: Int = 0,
    options: List<String>,
    onClick: (Int) -> Unit
) {

    SingleChoiceSegmentedButtonRow(
        modifier = modifier
    ) {

        options.forEachIndexed { index, label ->
            SegmentedButton(
                modifier = Modifier.padding(0.dp),
                icon = {},
                selected = index == selectedIndex,
                onClick = { onClick(index) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = options.size,
                    baseShape = RoundedCornerShape(AppDimens.radius8)
                ),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = orderCardRefundedStatusColour,
                    activeContentColor = Color.White,
                    inactiveContainerColor = Color.White,
                    inactiveContentColor = Color.Black
                ),
                border = SegmentedButtonDefaults.borderStroke(
                    color = Color.Transparent
                )
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                )
            }

        }
    }
}