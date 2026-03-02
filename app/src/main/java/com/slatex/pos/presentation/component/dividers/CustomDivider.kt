package com.slatex.pos.presentation.component.dividers

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.slatex.pos.theme.AppDimens

@Composable
fun CustomDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = AppDimens.dividerThickness,
    color: Color = DividerDefaults.color,
    isVertical: Boolean = false
) {
    if (isVertical) {
        VerticalDivider(
            modifier = modifier.fillMaxHeight(),
            thickness = thickness,
            color = color
        )
    } else {
        HorizontalDivider(
            modifier = modifier.fillMaxWidth(),
            thickness = thickness,
            color = color
        )
    }
}