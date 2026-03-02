package com.slatex.pos.presentation.component.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PrimaryLight

@Composable
fun CustomOutlinedButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    showIconAtStart: Boolean = true,
    borderColor: Color = AppDarkBlue,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(AppDimens.radius8),
        border = BorderStroke(1.dp, borderColor),
    ) {

        val iconComposable: @Composable (() -> Unit)? = icon?.let {
            {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    tint = borderColor,
                    modifier = Modifier.size(AppDimens.iconSize16)
                )
            }
        }

        // 👉 Icon at start
        if (iconComposable != null && showIconAtStart) {
            iconComposable()
            Spacer(modifier = Modifier.width(AppDimens.padding6))
        }

        Text(
            modifier = Modifier.padding(vertical = AppDimens.padding7),
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = borderColor,
                fontWeight = FontWeight.Bold
            )
        )

        // 👉 Icon at end
        if (iconComposable != null && !showIconAtStart) {
            Spacer(modifier = Modifier.width(AppDimens.padding12))
            iconComposable()
        }
    }
}