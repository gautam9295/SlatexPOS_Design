package com.slatex.pos.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.SlatexPosTheme

@Composable
fun CustomTextButton(modifier: Modifier = Modifier, text: String, onClick: () -> Unit) {

    TextButton(
        modifier = modifier
            .fillMaxWidth()
            .background(AppDarkBlue, shape = RoundedCornerShape(AppDimens.radius8)),
        onClick = onClick
    ) {
        Text(
            modifier = Modifier.padding(vertical = AppDimens.padding7),
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Preview
@Composable
fun CustomTextButtonPreview() {
    SlatexPosTheme {
        CustomTextButton(text = "Submit") {

        }
    }
}
