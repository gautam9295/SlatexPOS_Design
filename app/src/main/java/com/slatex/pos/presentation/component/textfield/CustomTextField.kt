package com.slatex.pos.presentation.component.textfield

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PrimaryLight

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String? = null,
    bgColor: Color = Color.White,
    readOnly: Boolean = false,
    enabled: Boolean? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    maxLength: Int = Integer.MAX_VALUE,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    maxLines: Int = 1,
    singleLine: Boolean = true
) {

    val finalEnabled = enabled ?: true


    BasicTextField(
        value = value,
        onValueChange = {
            if (it.length <= maxLength) onValueChange(it)
        },
        readOnly = readOnly,
        enabled = finalEnabled,
        singleLine = singleLine,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = PrimaryLight),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        minLines = minLines,
        maxLines = maxLines,
        modifier = modifier
            .wrapContentHeight()
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(AppDimens.radius8))
            .border(1.dp, PrimaryLight, RoundedCornerShape(AppDimens.radius8))
            .padding(horizontal = AppDimens.padding10, vertical = AppDimens.padding7),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier.heightIn(min = ButtonDefaults.MinHeight),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {

                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(AppDimens.padding8))
                }

                Box(modifier = Modifier.weight(1f)) {

                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = PrimaryLight.copy(alpha = 0.5f)
                        )
                    }

                    innerTextField()
                }

                if (trailingIcon != null) {
                    Spacer(Modifier.width(AppDimens.padding8))
                    trailingIcon()
                }
            }
        }
    )
}
