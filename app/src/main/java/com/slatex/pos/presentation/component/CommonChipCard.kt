package com.slatex.pos.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.AppDimens

@Composable
fun CommonChipCard(
    title: String,
    icon: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .wrapContentWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(AppDimens.radius12),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Box(
            modifier = Modifier
                .width(AppDimens.commonChipCardWidth200)
                .padding(AppDimens.padding16)
        ) {
            // Main content stacked vertically, aligned to start
            Column(
                horizontalAlignment = Alignment.Start,
            ) {
                Image(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(AppDimens.iconSize40)
                )

                Spacer(modifier = Modifier.height(AppDimens.padding12))

                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                )

                // Add spacer at bottom so arrow has space
                Spacer(modifier = Modifier.height(AppDimens.padding50))
            }

            // Arrow at bottom end
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(AppDimens.iconSize24)
            )
        }

    }
}
