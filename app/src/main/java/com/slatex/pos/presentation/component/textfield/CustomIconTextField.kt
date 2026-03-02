package com.slatex.pos.presentation.component.textfield

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.slatex.pos.theme.AppDimens

@Composable
fun CustomIconTextField(
    modifier: Modifier = Modifier,
    leadingIcon: Int,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String? = null,
    bgColor: Color = Color.White,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    maxLength: Int = Integer.MAX_VALUE,
    minLines: Int = 1,
    maxLines: Int = 1,
    singleLine: Boolean = true,
    readOnly: Boolean = false,
    enabled: Boolean = true
) {
    CustomTextField(
        value = value,
        leadingIcon = {
            Icon(
                modifier = Modifier.size(AppDimens.iconSize20),
                painter = painterResource(id = leadingIcon),
                contentDescription = "Contact Number",
            )
        },
        onValueChange = onValueChange,
        placeholder = placeholder,
        bgColor = bgColor,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        maxLength = maxLength,
        minLines = minLines,
        maxLines = maxLines,
        singleLine = singleLine,
        readOnly = readOnly,
        enabled = enabled,
        modifier = modifier
    )
}