package com.slatex.pos.presentation.features.dashboard.home.failed_print.dialog

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.extensions.toItemCartModel
import com.slatex.pos.core.utils.extensions.toSectionListByCourse
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.domain.order.models.cart.SectionRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
@HiltViewModel
class FailedPrintDialogViewModel @Inject constructor(
    private val myPrefs: MyPrefs
) : ViewModel() {

    private val _uiState = MutableStateFlow(FailedPrintDialogState())
    val uiState = _uiState.asStateFlow()

    private val currentCartItems = mutableListOf<ItemCartModel>()

    fun setData(allOrderData: AllOrderData) {
        viewModelScope.launch {
            currentCartItems.clear()

            val items = allOrderData.orderItems
            items.forEachIndexed { index, dbItem ->
                currentCartItems.add(dbItem.toItemCartModel(emptyList(), index))
            }
            val listToUse = convertItemCartToSectionWise(currentCartItems)
            _uiState.value = FailedPrintDialogState(
                items = listToUse
            )
        }
    }

    fun convertItemCartToSectionWise(cartItems: List<ItemCartModel>): List<SectionRow> {
        val isDisplayCourseApplicable = myPrefs[MyPrefs.isDisplayCourseApplicable, "0"]

        val tempList = if (isDisplayCourseApplicable == "1") {
            cartItems.toSectionListByCourse()
        } else {
            cartItems.sortedBy { it.itemIndex }
                .mapIndexed { index, it -> SectionRow.Item(index, it) }
        }
        return tempList
    }

}