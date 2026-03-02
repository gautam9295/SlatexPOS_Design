package com.slatex.pos.presentation.component.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.slatex.pos.R
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PrimaryLight
import com.slatex.pos.theme.SlatexPosTheme

@Composable
fun CustomIconTextButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: Int,
    bgColor: Color = PrimaryLight,
    textColor: Color = Color.White,
    iconColor: Color = Color.White,
    border: BorderStroke? = null, // 👈 optional border
    spacerWidth: Dp = AppDimens.padding16,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(AppDimens.radius8),
        border = border, // 👈 applied here
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            disabledContainerColor = bgColor.copy(alpha = 0.6f),
            contentColor = iconColor,
            disabledContentColor = iconColor.copy(alpha = 0.6f)
        )
    ) {
        Icon(
            modifier = Modifier.size(AppDimens.iconSize20),
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = iconColor
        )
        Spacer(modifier = Modifier.width(spacerWidth))
        Text(
            text = text,
            color = textColor,
            modifier = Modifier.padding(vertical = AppDimens.padding6),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold
            )
        )
    }
}


@Preview
@Composable
fun CustomIconTextButtonPreview() {
    SlatexPosTheme {
        CustomIconTextButton(
            modifier = Modifier,
            text = "hello",
            icon = R.drawable.ic_close,
            bgColor = Color.Red,
            onClick = {},
        )
    }
}
