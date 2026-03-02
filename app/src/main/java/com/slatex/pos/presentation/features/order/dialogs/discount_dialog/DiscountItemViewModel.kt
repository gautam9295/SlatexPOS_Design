package com.slatex.pos.presentation.features.order.dialogs.discount_dialog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Constants.DIS_AMOUNT
import com.slatex.pos.core.utils.Constants.DIS_PERCENTAGE
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.getItemFinalPrice
import com.slatex.pos.core.utils.extensions.roundOff
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.features.dashboard.home.ui.OrderItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiscountItemViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val orderRepo: OrderRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscountItemUiState())
    val uiState: StateFlow<DiscountItemUiState> = _uiState


    fun resetState() {
        _uiState.value = DiscountItemUiState()
    }

    fun setOldDiscount(item: ItemCartModel) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    item = item,
                    selectedDiscountType = if (item.itemDisType == DIS_PERCENTAGE) 1 else 0,
                    discountAmount = item.itemDiscount.roundOff()
                )
            }
        }
    }

    fun onToggleChanged(type: Int) {
        _uiState.update {
            it.copy(
                selectedDiscountType = type,
                discountAmount = 0.0 // reset on toggle change
            )
        }
    }

    fun onAmountChanged(value: String) {
        val state = _uiState.value
        val itemPrice = state.item.getItemFinalPrice()
        val isValid = if (_uiState.value.selectedDiscountType == 1) {
            (value.toDoubleOrNull() ?: 0.0) <= 99.99
        } else {
            (value.toDoubleOrNull() ?: 0.0) <= itemPrice
        }
        if (isValid) {
            _uiState.update {
                it.copy(discountAmount = value.toDoubleOrNull() ?: 0.0, showErrorText = false)
            }
        }
        else{
            _uiState.update {
                it.copy(showErrorText = true)
            }
        }
    }

    fun showPopup() {
        _uiState.update { it.copy(showNumpadPopup = true) }
    }

    fun hidePopup() {
        _uiState.update { it.copy(showNumpadPopup = false) }
    }

    private val _events = MutableSharedFlow<DiscountItemEvent>()
    val events = _events.asSharedFlow()

    private fun sendEvent(event: DiscountItemEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun onSubmit() {
        viewModelScope.launch {
            val state = _uiState.value
            val item = state.item.copy()

            val qty = item.itemQty
            val hasExtra = item.isExtraIngradientAvailable == "1"
            val basePrice = item.getItemFinalPrice()
            val isInvalidDiscount =
                (state.selectedDiscountType != 1 && state.discountAmount > basePrice) ||
                        (state.selectedDiscountType == 1 && state.discountAmount >= 100)

            _uiState.update {
                it.copy(showErrorText = isInvalidDiscount)
            }
            if (isInvalidDiscount) {
                return@launch
            }

            fun resetDiscount() {
                item.itemDis = false
                item.itemDisType = 0
                item.itemDiscount = 0.0
                item.itemTotalDiscount = 0.0

                item.totalPrice = item.getItemFinalPrice()

                item.itemPrice = item.itemOriginalPrice
            }

            fun applyDiscount() {
                item.itemDis = true
                item.itemDisType =
                    if (state.selectedDiscountType == 1) DIS_PERCENTAGE else DIS_AMOUNT
                item.itemDiscount = state.discountAmount
                val tempPrice = item.getItemFinalPrice()
                val discount = if (item.itemDisType == DIS_PERCENTAGE) {
                    (tempPrice * state.discountAmount) / 100
                } else {
                    state.discountAmount
                }

                item.itemTotalDiscount = discount
                item.totalPrice = tempPrice - discount

            }

            if (state.discountAmount <= 0.0) {
                resetDiscount()
            } else {
                applyDiscount()
            }

            sendEvent(DiscountItemEvent.OnSubmit(item))
            resetState()
        }
    }

    fun onClear() {
        val state = _uiState.value
        val item = state.item

        val updatedItem =
            if (item.itemDis) {
                // discount was applied → remove it completely
                resetDiscount(item)
            } else {
                // no discount → keep item as-is
                item
            }

        sendEvent(
            DiscountItemEvent.OnClear(
                item = updatedItem
            )
        )
        resetState()
    }

    fun resetDiscount(item: ItemCartModel): ItemCartModel {
        val qty = item.itemQty
        val hasExtra = item.isExtraIngradientAvailable == "1"

        return item.copy(
            itemDis = false,
            itemDisType = 0,
            itemDiscount = 0.0,
            itemTotalDiscount = 0.0,
            totalPrice = when {
                hasExtra -> item.totalWithExtraPrice * qty
                (item.weightType.toIntOrNull() ?: 0) != 0 -> item.itemPrice
                else -> item.itemOriginalPrice * qty
            },
            itemPrice = item.itemOriginalPrice
        )
    }
}


