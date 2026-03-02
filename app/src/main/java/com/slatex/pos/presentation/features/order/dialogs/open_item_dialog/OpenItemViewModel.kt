package com.slatex.pos.presentation.features.order.dialogs.open_item_dialog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.sync.CourseList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OpenItemViewModel @Inject constructor(
    private val myPrefs: MyPrefs
) : ViewModel() {

    private val _uiState = MutableStateFlow(OpenItemUiState())
    val uiState: StateFlow<OpenItemUiState> = _uiState


    init {
        val storedCourseList =
            myPrefs.getList(MyPrefs.COURSE_LIST, CourseList::class.java).orEmpty()

        Logger.i("VoidItemDialog storedReasonList: ${storedCourseList.size}")


        _uiState.update {
            it.copy(courseList = storedCourseList)
        }
    }
    fun resetState() {
        _uiState.update {
            it.copy(
                selectedCourseIndex = 0,
                itemName = "",
                priceText = "0.00",
                description = "",
                showPricePopup = false
            )
        }
    }

    fun onCategorySelected(index: Int) {
        _uiState.update { it.copy(selectedCourseIndex = index) }
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(itemName = value) }
    }

    fun onPriceChanged(value: String) {
        _uiState.update { it.copy(priceText = value) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun showPricePopup() {
        _uiState.update { it.copy(showPricePopup = true) }
    }

    fun hidePricePopup() {
        _uiState.update { it.copy(showPricePopup = false) }
    }

    private val _events = MutableSharedFlow<OpenItemEvent>()
    val events = _events.asSharedFlow()

    private fun sendEvent(event: OpenItemEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun onSubmit() {
        val state = _uiState.value
        val selectedCourse = state.courseList.getOrNull(state.selectedCourseIndex)
        if (selectedCourse != null) {
            sendEvent(
                OpenItemEvent.OnSubmit(
                    item = OpenItemResult(
                        selectedCourse = selectedCourse,
                        name = state.itemName,
                        price = state.priceText,
                        description = state.description
                    )
                )
            )
            resetState()
        }
    }
}

data class OpenItemResult(
    val selectedCourse: CourseList,
    val name: String,
    val price: String,
    val description: String
)
