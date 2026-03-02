package com.slatex.pos.presentation.features.order.dialogs.notes_dialog

import androidx.compose.runtime.Stable

@Stable
data class NoteItemUiState(
    val notesText: String = ""
) {

    val isSubmitEnabled: Boolean
        get() = notesText != ""
}

