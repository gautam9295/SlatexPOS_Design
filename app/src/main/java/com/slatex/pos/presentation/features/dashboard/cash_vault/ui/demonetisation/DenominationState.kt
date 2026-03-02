package com.slatex.pos.presentation.features.dashboard.cash_vault.ui.demonetisation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import com.slatex.pos.domain.dto.response.sync.TenderPriceDetail

@Stable
class DemonetisationState(
    denominations: List<TenderPriceDetail>
) {
    private val _items = mutableStateListOf<DenominationItem>()
    val items: List<DenominationItem> get() = _items

    init {
//        _items.addAll(denominations)
        _items.addAll(denominations.map {
            DenominationItem(
                value = it.value, quantity = it.quantity, isSelected = false
            )
        })
    }

    fun toggleSelection(index: Int) {
        _items.forEachIndexed { i, item ->
            _items[i] =
                if (i == index) {
                    if (item.isSelected) {
                        // deselect + reset quantity
                        item.copy(isSelected = false, quantity = 0)
                    } else {
                        // select
                        item.copy(isSelected = true, quantity = 1)
                    }
                } else {
                    item
                }
        }
    }

    fun increase(index: Int) {
        update(index) { it + 1 }
    }

    fun decrease(index: Int) {

        val item = _items[index]

        if (item.quantity <= 1) {
            // quantity will become 0 → unselect
            _items[index] = item.copy(
                quantity = 0,
                isSelected = false
            )
        } else {

            _items[index] = item.copy(
                quantity = item.quantity - 1
            )
        }
    }

    fun update(index: Int, quantity: Int) {
        update(index) { quantity }
    }

    fun reset() {
        _items.replaceAll { it.copy(quantity = 0, isSelected = false) }
    }

    fun totalAmount(): Double = _items.filter { it.isSelected }.sumOf { it.value * it.quantity }

    private fun update(index: Int, transform: (Int) -> Int) {
        _items[index] = _items[index].copy(
            quantity = transform(_items[index].quantity)
        )
    }
}
