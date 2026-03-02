package com.slatex.pos.presentation.component.textfield

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens

@Composable
fun DummyTextField(
    modifier: Modifier = Modifier,
    text: String,
    backgroundColor: Color = Color.White,          // default = white
    borderWidth: Dp = 0.dp, // default = no border
    verticalPadding:Dp = AppDimens.padding10,
    borderColor: Color = Color.Transparent,
    @DrawableRes leadingIcon: Int? = null           // default = no icon
) {
    Box(
        modifier = modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(
                        width = borderWidth,
                        color = borderColor,
                        shape = RoundedCornerShape(AppDimens.radius8)
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = AppDimens.padding6,
                    vertical = verticalPadding
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (leadingIcon != null)
                Arrangement.Start else Arrangement.Center
        ) {

            if (leadingIcon != null) {
                Icon(
                    painter = painterResource(id = leadingIcon),
                    contentDescription = null,
                    tint = AppDarkBlue,
                    modifier = Modifier
                        .size(AppDimens.iconSize24)
                        .padding(end = AppDimens.padding6)
                )
            }

            Text(
                modifier = Modifier.weight(1f),
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.Black,
                    textAlign = if (leadingIcon != null)
                        TextAlign.Start else TextAlign.Center
                )
            )
        }
    }
}
