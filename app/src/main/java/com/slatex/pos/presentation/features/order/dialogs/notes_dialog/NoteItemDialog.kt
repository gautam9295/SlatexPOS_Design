package com.slatex.pos.presentation.features.order.dialogs.notes_dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.slatex.pos.R
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.textfield.CustomIconTextField
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens

@Composable
fun NoteItemDialog(
    title: String = "Item Notes",
    subTitle: String = "Item Name",
    oldNotes: String = "",
    viewModel: NoteItemViewModel = hiltViewModel(),
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.onNotesChanged(oldNotes)
    }

    Dialog(onDismissRequest = {
        viewModel.clearUiState()
        onDismiss()
    }) {
        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding16)
        ) {
            Column(modifier = Modifier.padding(AppDimens.padding16)) {

                DialogHeaderRow(
                    title = title,
                    icon = R.drawable.ic_close,
                    onIconClick = {
                        viewModel.clearUiState()
                        onDismiss()
                    }
                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))
                Text(
                    text = subTitle,
                    color = Color.Black,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))

                CustomIconTextField(
                    leadingIcon = R.drawable.ic_notes,
                    value = uiState.notesText,
                    placeholder = "Notes",
                    bgColor = Color.Transparent,
                    onValueChange = viewModel::onNotesChanged,
                    maxLength = 200
                )


                Spacer(modifier = Modifier.height(AppDimens.padding20))


                CustomButton(
                    text = "Submit",
                    bgColor = AppDarkBlue,
                    enabled = uiState.isSubmitEnabled,
                    onClick = {
                        viewModel.onSubmit(onSubmit)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = AppDimens.padding16,
                            start = AppDimens.padding100,
                            end = AppDimens.padding100
                        )
                )
            }
        }
    }
}


@Composable
fun DialogHeaderRow(
    modifier: Modifier = Modifier,
    title: String,
    icon: Int,
    onIconClick: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier
                .size(AppDimens.iconSize16)
                .clickable { onIconClick() }
        )
    }
}
