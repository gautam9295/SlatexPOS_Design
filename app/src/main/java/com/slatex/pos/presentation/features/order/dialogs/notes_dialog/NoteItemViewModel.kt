package com.slatex.pos.presentation.features.order.dialogs.notes_dialog

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.presentation.features.order.dialogs.void_dialog.VoidItemUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
@Stable
class NoteItemViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val orderRepo: OrderRepo,
) : ViewModel() {


    private val _uiState = MutableStateFlow(NoteItemUiState())
    val uiState: StateFlow<NoteItemUiState> = _uiState


    fun onNotesChanged(text: String) {
        _uiState.update {
            it.copy(notesText = text)
        }
    }

    fun onSubmit(onResult: (String) -> Unit) {
        val state = _uiState.value
        onResult(state.notesText)
        _uiState.update {
            it.copy(notesText = "")
        }
    }


    fun clearUiState() {
        _uiState.update {
            it.copy(notesText = "")
        }
    }
}
