package com.slatex.pos.presentation.component.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.AppDimens

@Composable
fun OutlineIconButton(
    modifier: Modifier = Modifier,
    icon: Int,
    iconTint: Color,
    borderColor: Color,
    contentDescription: String = "",
    backgroundColor: Color = Color.Transparent,
    size: Dp = AppDimens.iconSize40,
    cornerRadius: Dp = AppDimens.radius12,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val width = size * 1.5f  // 50% extra width

    Box(
        modifier = modifier
            .size(height = size, width = width)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(cornerRadius)
            )
            .then(
                if (enabled) {
                    Modifier.clickable { onClick() }
                } else {
                    Modifier
                }
            )
            .alpha(if (enabled) 1f else 0.5f), // ✅ visual disabled effect
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(AppDimens.iconSize20),
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = if (enabled) iconTint else iconTint.copy(alpha = 0.5f)
        )
    }
}

