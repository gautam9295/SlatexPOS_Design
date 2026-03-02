package com.slatex.pos.presentation.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.VisualTransformation

import com.slatex.pos.theme.PrimaryLight

@Composable
fun SearchTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
//    label: String? = null,
    placeholder: String? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        placeholder = placeholder?.let {
            {
                Text(it, style = MaterialTheme.typography.bodyLarge)
            }
        },
//        label = {
//            // Only show label when TextField is not focused
//            if (!label.isNullOrEmpty() && !isFocused) {
//                Text(label, style = CustomTextStyle.mediumTextStyle())
//            }
//        },
        onValueChange = { onValueChange(it) },
        isError = isError,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedTextColor = PrimaryLight,
            unfocusedBorderColor = PrimaryLight,
            unfocusedLabelColor = PrimaryLight,
            unfocusedLeadingIconColor = PrimaryLight,
            focusedBorderColor = PrimaryLight,
            cursorColor = PrimaryLight,
        ),
        shape = RoundedCornerShape(50),
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        textStyle = MaterialTheme.typography.bodyLarge,
        maxLines = 1,
        singleLine = true,
        trailingIcon = trailingIcon,
        leadingIcon = leadingIcon,
    )
}
