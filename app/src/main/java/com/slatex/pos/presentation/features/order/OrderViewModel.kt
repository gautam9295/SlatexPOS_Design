package com.slatex.pos.presentation.features.order

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.managers.WebsiteOrderManager
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.domain.data.nsd.MessageType
import com.slatex.pos.domain.dto.customer_facing.ChangeCFScreenModel
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.domain.order.enums.OrderType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.domain.order.models.cart.ItemCartModel
import com.slatex.pos.presentation.component.SnackbarController.sendEvent
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.features.base.BaseViewModel
import com.slatex.pos.presentation.features.order.cart.ui.OrderDetailButtonEvent
import com.slatex.pos.presentation.features.order.cart.ui.OrderFooterEvent
import com.slatex.pos.presentation.features.order.dialogs.open_item_dialog.OpenItemResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
@HiltViewModel
class OrderViewModel @Inject constructor(
    private val myPrefs : MyPrefs,
    private val repo: OrderRepo,
    private val tcpManager: TcpManager,
    private val websiteOrderManager: WebsiteOrderManager
) : BaseViewModel() {

    private val _orderEvents = MutableSharedFlow<OrderEvent>()
    val orderEvents = _orderEvents.asSharedFlow()

    private fun sendEvent(event: OrderEvent) {
        viewModelScope.launch {
            _orderEvents.emit(event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        clearState()
    }

    fun clearState() {
//        repo.clearCart()
        _uiState.value = OrderUiState()
    }

    fun openOrderScreen() {
        viewModelScope.launch {
            val modelToPass = ChangeCFScreenModel(myPrefs[MyPrefs.TERMINAL_ID, 0], 1)
            val eventString = Gson().toJson(modelToPass)
            tcpManager.sendEvent(eventString, MessageType.CHANGE_CUSTOMER_FACING_SCREEN)
        }
    }

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState = _uiState.asStateFlow()


    // region Order Footer

    fun onOrderFooterEvent(event: OrderFooterEvent) {
        when (event) {
            is OrderFooterEvent.Cancel -> {
                if (event.showDiscardDialog) {
                    _uiState.update {
                        it.copy(
                            showCancelOrderDialog = true
                        )
                    }
                } else {
                    sendEvent(OrderEvent.NavigateBack)
                }
            }

            is OrderFooterEvent.Pay -> {
                displayPaymentScreen(true)
            }

            is OrderFooterEvent.Send -> {
                sendEvent(OrderEvent.NavigateBack)
            }

            is OrderFooterEvent.Void -> {
                //Handled at child level
            }

            else -> {}
        }
    }

    fun displayCancelOrderDialog(showCancelOrderDialog: Boolean) {
        _uiState.update {
            it.copy(
                showCancelOrderDialog = showCancelOrderDialog,
            )
        }
    }

    fun displayPaymentScreen(isPaymentScreen: Boolean) {
        _uiState.update {
            it.copy(
                isPaymentScreen = isPaymentScreen,
            )
        }
    }

    fun onCancelOrderClick() {
        sendEvent(OrderEvent.NavigateBack)
    }


    fun onItemItemClick(item: ItemListItem, allOrderData: AllOrderData) {
        // handle item click
        if (item.itemWeightType?.toIntOrNull() != 0) {
            displayWeightDialog(true, item)
        } else {
            if (_uiState.value.showWeightDialog) {
                displayWeightDialog(false, null)
            }
            if (item.isExtraIngredientAvailable == "1") {
                sendEvent(
                    OrderEvent.NavigateToExtraIngredient(
                        menuItem = item,
                        itemCartModel = null,
                        OrderType.from(allOrderData.orderType)
                    )
                )
            } else {
                repo.insertOrUpdateItemOnMenuItemClick(item)
            }
        }
    }

    fun onWeightDialogSubmit(weightValue: Double, totalValue: Double, item: ItemListItem) {
        viewModelScope.launch {
            repo.insertWeightItem(weightValue, totalValue, item)
            displayWeightDialog(false, null)
        }
    }

    fun displayWeightDialog(showWeightDialog: Boolean, selectedWeightItem: ItemListItem?) {
        _uiState.update {
            it.copy(
                showWeightDialog = showWeightDialog,
                selectedWeightItem = selectedWeightItem
            )
        }
    }


    fun displayOpenItemDialog(showOpenItemDialog: Boolean) {
        _uiState.update { it.copy(showOpenItemDialog = showOpenItemDialog) }
    }

    fun onOpenItemSubmit(item: OpenItemResult) {
        repo.insertOpenItem(item)
        _uiState.update { it.copy(showOpenItemDialog = false) }
    }


    fun handleAcceptOrder(allOrderData: AllOrderData) {
        viewModelScope.launch {
            websiteOrderManager.handleAcceptOrder(allOrderData)
        }
    }


    fun handleRejectOrder(allOrderData: AllOrderData, context: Context) {
        viewModelScope.launch {
            if (isOnline(context)) {
                val paymentsFromWebsite = allOrderData.orderPaymentDetails
                if (paymentsFromWebsite.isNotEmpty()) {
                    if (paymentsFromWebsite.first().masterPaymentId == 2 || paymentsFromWebsite.first().masterPaymentId == 4) {

                        when (val result = websiteOrderManager.paymentRefund(
                            RequestParameters.paymentRefundRequest(
                                allOrderData.sessionId,
                                paymentsFromWebsite,
                                0
                            )
                        )) {
                            is NetworkResponse.Success -> {
                                websiteOrderManager.handleRejectOrder(allOrderData)
                                showSnackBar(
                                    result.data.message,
                                    snackBarType = SnackbarType.SUCCESS
                                )
                            }

                            is NetworkResponse.Error -> {
                                showSnackBar(result.error.message.toString())
                            }
                        }
                    } else {
                        websiteOrderManager.handleRejectOrder(allOrderData)
                    }
                }
            } else {
                showSnackBar("No Internet Connection")
            }
            sendEvent(OrderEvent.NavigateBack)
        }
    }

//endregion
}

@Stable
data class OrderUiState(
    // Dialog states
    val isPaymentScreen: Boolean = false,
    val showWeightDialog: Boolean = false,
    val selectedWeightItem: ItemListItem? = null,
    val showOpenItemDialog: Boolean = false,
    val showCancelOrderDialog: Boolean = false,
)

sealed class OrderEvent {
    data class NavigateToExtraIngredient(
        val menuItem: ItemListItem?,
        val itemCartModel: ItemCartModel?,
        val orderType: OrderType
    ) : OrderEvent()

    data object NavigateBack : OrderEvent()
}