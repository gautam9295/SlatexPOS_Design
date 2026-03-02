package com.slatex.pos.presentation.features.dashboard.settings.floormanagement.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PrimaryLight

@Composable
fun FloorItemBox(
    modifier: Modifier = Modifier,
    title: String,
    bgColor: Color = AppBgWhite,
    fontColor: Color = PrimaryLight,
    onItemClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AppDimens.pinKeypadIconSize64),
        shape = RoundedCornerShape(AppDimens.radius6),
        colors = CardDefaults.cardColors(
            containerColor = bgColor
        ),
        onClick = onItemClick
    ) {
        Text(
            text = title,
            modifier = Modifier
                .padding(AppDimens.padding14),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = fontColor,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
