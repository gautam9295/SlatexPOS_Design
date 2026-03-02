package com.slatex.pos.presentation.features.dashboard.new_order

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.slatex.pos.R
import com.slatex.pos.presentation.component.tablayout.FlowTab
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AllTabBadgeColor
import com.slatex.pos.theme.AllTabBgColor
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.SlatexPosTheme

@Composable
fun OrderTypeTab(
    modifier: Modifier = Modifier,
    icon: Int,
    label: String,
    isSelected: Boolean,
    backgroundColor: Color,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(AppDimens.radius8))
            .background(if (isSelected) AppDarkBlue else backgroundColor)
            .clickable { onClick() }
            .padding(horizontal = AppDimens.padding8, vertical =AppDimens.padding12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Count Badge
        Badge(
            modifier = Modifier
                .height(AppDimens.iconSize24)
                .padding(horizontal = AppDimens.padding3)
                .wrapContentWidth(),
            containerColor = if (isSelected) Color.White else badgeColor
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                modifier = Modifier
                    .padding(horizontal = AppDimens.padding3)
                    .size(AppDimens.iconSize20),
                tint = if (isSelected) Color.Black else Color.White
            )
        }

        Spacer(modifier = Modifier.width(AppDimens.padding6))

        // Label
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (isSelected) Color.White else Color.Black,
                fontWeight = FontWeight.SemiBold
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FlowTabPreview() {
    SlatexPosTheme {
        OrderTypeTab(
            icon = R.drawable.ic_order_header_dinein,
            label = "Dine In",
            isSelected = false,
            badgeColor = AllTabBadgeColor,
            backgroundColor = AllTabBgColor,
            onClick = {}
        )

    }
}


