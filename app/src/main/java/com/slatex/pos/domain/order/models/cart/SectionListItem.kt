package com.slatex.pos.domain.order.models.cart

import androidx.compose.runtime.Stable
import com.google.gson.annotations.SerializedName

@Stable
sealed class SectionRow {

    data class Header(
        val id : Int,
        val title: String
    ) : SectionRow()

    data class Item(
        val id : Int,
        val item: ItemCartModel
    ) : SectionRow()
}
