package com.slatex.pos.presentation.features.order.dialogs.weight_dialog


import androidx.compose.runtime.Stable
import androidx.compose.ui.text.font.FontVariation.weight
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.roundOffString
import com.slatex.pos.data.managers.usb.UsbScaleManager
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs

@HiltViewModel
@Stable
class WeightDialogViewModel @Inject constructor(
    private val usbScaleManager: UsbScaleManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeightDialogUiState())
    val uiState: StateFlow<WeightDialogUiState> = _uiState


    fun init(item: ItemListItem) {
        startReadingScaleValue()
        val unit = when (item.itemWeightType) {
            "1" -> "KG"
            "2" -> "LB"
            else -> ""
        }

        _uiState.update {
            it.copy(
                unit = unit,
                itemPrice = item.price ?: 0.0
            )
        }
    }

    fun resetState() {
//        stopReadingScaleValue()
        _uiState.value = WeightDialogUiState()
    }


    fun onAmountChanged(value: String) {
        val weight = value.toDoubleOrNull() ?: 0.0

        _uiState.update {
            it.copy(
                weightValue = value,
                totalPrice = weight * it.itemPrice
            )
        }
    }

    fun onResetButtonClick(){
        viewModelScope.launch {
            usbScaleManager.setZeroPointAdjustment()
            val weight = 0.00
            _uiState.update {
                it.copy(
                    weightValue = weight.roundOffString(),
                    totalPrice = weight * it.itemPrice
                )
            }
        }
    }

    fun showPopup(value: Boolean) {
        _uiState.update {
            it.copy(showPopup = value)
        }
    }

    fun startReadingScaleValue() {
        viewModelScope.launch(Dispatchers.IO) {

            usbScaleManager.scaleReadingFlow
                .filterNotNull()

                // Wait for readings to settle
                .debounce(300)

                // Ignore duplicate values
                .distinctUntilChanged { old, new ->
                    abs(old.weight - new.weight) < 0.001
                }

                .collectLatest { scaleData ->

                    val weight = String.format(
                        Locale.US,
                        "%.${scaleData.numberOfDecimalPlaces}f",
                        scaleData.weight
                    )

                    val unit = scaleData.unit.toString()

                    Logger.i("Stable Scale Value ==> $weight")

                    _uiState.update { state ->
                        state.copy(
                            weightValue = weight,
                            unit = unit,
                            totalPrice = weight.toDouble() * state.itemPrice
                        )
                    }
                }
        }
    }

    fun stopReadingScaleValue() {
        viewModelScope.launch {
            usbScaleManager.disconnectScale()
        }
    }
}
