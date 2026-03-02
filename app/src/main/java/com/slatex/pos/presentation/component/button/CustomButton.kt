package com.slatex.pos.presentation.component.button

import android.R.attr.enabled
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.PrimaryLight
import com.slatex.pos.theme.SlatexPosTheme
import com.slatex.pos.theme.AppDimens

@Composable
fun CustomButton(
    modifier: Modifier = Modifier,
    text: String,
    bgColor: Color = AppDarkBlue,
    textColor: Color = Color.White,
    horizontalPadding: Dp = 0.dp,
    enabled: Boolean = true,
    border: BorderStroke? = null,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(AppDimens.radius8),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            disabledContainerColor = bgColor.copy(alpha = 0.6f),
            contentColor = textColor,
            disabledContentColor = textColor.copy(alpha = 0.6f)
        ),
        border = border
    ) {
        Text(
            modifier = Modifier.padding(
                vertical = AppDimens.padding6,
                horizontal = horizontalPadding
            ),
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold
            )
        )
    }
}


@Preview
@Composable
fun CustomButtonPreview() {
    SlatexPosTheme {
        CustomButton(text = "Login") {

        }
    }
}
