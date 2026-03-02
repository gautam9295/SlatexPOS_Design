package com.slatex.pos.navigation

import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Immutable
@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object Splash : Screen

    @Serializable
    data object Login : Screen

    @Serializable
    data object Pin : Screen

    @Serializable
    data object Dashboard : Screen

    @Serializable
    data class Order(@Contextual val allOrderData: AllOrderData) : Screen

    @Serializable
    data class ExtraIngredient(
        @Contextual val menuItem: ItemListItem?,
        @Contextual val itemCartModel: ItemCartModel?,
        @Contextual val orderType: OrderType
    ) : Screen

}