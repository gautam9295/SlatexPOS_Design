package com.slatex.pos.presentation.component.drawer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slatex.pos.presentation.component.drawer.dto.DrawerItem
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AppDimens.drawerRowIconSize

@Composable
fun DrawerRow(
    item: DrawerItem,
    expanded: Boolean,
    selected: Boolean,
    highlightColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    val bg by remember(selected) { derivedStateOf { if (selected) highlightColor else Color.Transparent } }
    val fg by remember(selected) { derivedStateOf { if (selected) Color.White else contentColor } }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(AppDimens.drawerHeight52)
            .clip(RoundedCornerShape(AppDimens.radius12))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = AppDimens.padding8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(item.icon),
            contentDescription = item.title,
            tint = fg,
            modifier = Modifier.size(drawerRowIconSize)
        )

        Spacer(modifier = Modifier.width(AppDimens.padding8))

        // Animate the text's alpha instead of adding/removing it
        val alpha by animateFloatAsState(targetValue = if (expanded) 1f else 0f)

        Box(
            modifier = Modifier
                .weight(1f)
                .alpha(alpha), // keep layout space reserved
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = item.title,
                color = fg,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }

}

