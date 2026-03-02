package com.slatex.pos.presentation.features.order.dialogs.void_dialog

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.domain.dto.response.sync.ReasonList
import com.slatex.pos.presentation.features.order.dialogs.discount_dialog.DiscountItemEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@Stable
class VoidItemViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val orderRepo: OrderRepo,
) : ViewModel() {


    private val _uiState = MutableStateFlow(VoidItemUiState())
    val uiState: StateFlow<VoidItemUiState> = _uiState

    init {
        val storedReasonList =
            myPrefs.getList(MyPrefs.REASON_LIST, ReasonList::class.java).orEmpty()

        Logger.i("VoidItemDialog storedReasonList: ${storedReasonList.size}")

        val updatedList = storedReasonList + ReasonList(
            sequence = 999,
            reasonName = "Other",
            reasonId = 0
        )

        _uiState.update {
            it.copy(reasons = updatedList)
        }
    }


    /* ---------- USER ACTIONS ---------- */
    fun onReasonSelected(reason: ReasonList) {
        _uiState.update {
            it.copy(
                selectedReason = reason,
                otherReasonText = if (reason.reasonName.equals("Other", true)) {
                    it.otherReasonText
                } else {
                    ""
                }
            )
        }
    }

    fun onOtherReasonChanged(text: String) {
        _uiState.update {
            it.copy(otherReasonText = text)
        }
    }

    fun onSubmit() {
        val state = _uiState.value
        state.selectedReason?.let {
//            onResult(it, state.otherReasonText.takeIf { it.isNotBlank() })
            sendEvent(VoidItemEvent.OnSubmit(state.selectedReason!!, state.otherReasonText))
            clearUiState()
        }
    }


    private val _events = MutableSharedFlow<VoidItemEvent>()
    val events = _events.asSharedFlow()

    private fun sendEvent(event: VoidItemEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun clearUiState() {
        _uiState.update {
            it.copy(selectedReason = null, otherReasonText = "")
        }
    }
}
