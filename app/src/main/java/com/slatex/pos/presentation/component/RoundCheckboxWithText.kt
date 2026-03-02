package com.slatex.pos.presentation.component

import android.R.attr.checked
import android.R.attr.text
import android.R.attr.textColor
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.slatex.pos.R
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PrimaryLight

@Composable
fun RoundCheckboxWithText(
    text: String,
    checked: Boolean,
    checkedIcon: Int = R.drawable.ic_checked,
    unCheckedIcon: Int = R.drawable.ic_uncheck,
    onCheckedChange: (Boolean) -> Unit,
    textColor: Color = Color.Black,
    tintColor: Color = PrimaryLight,
    textStyle: TextStyle? = null,   // 👈 optional textStyle
    modifier: Modifier = Modifier
) {

    val finalTextStyle = textStyle
        ?: MaterialTheme.typography.bodyMedium.copy(color = textColor)

    Row(
        modifier = modifier
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                onCheckedChange(!checked)
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = if (checked) checkedIcon else unCheckedIcon),
            contentDescription = null,
            tint = tintColor,
            modifier = Modifier.size(AppDimens.iconSize24)
        )

        Spacer(modifier = Modifier.width(AppDimens.padding6))

        Text(
            text = text,
            style = finalTextStyle
        )
    }
}



@Preview(showBackground = true)
@Composable
fun RoundCheckboxWithTextPreview() {
    RoundCheckboxWithText(
        text = "Remember me",
        checked = true,
        onCheckedChange = { }
    )
}