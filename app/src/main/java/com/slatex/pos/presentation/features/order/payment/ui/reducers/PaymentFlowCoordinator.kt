package com.slatex.pos.presentation.features.order.payment.ui.reducers

import com.slatex.pos.data.managers.EventManager
import com.slatex.pos.data.managers.PhysicalCashDrawerManager
import com.slatex.pos.data.payment.common.PaymentProcessor
import com.slatex.pos.data.repositories.OrderRepo
import com.slatex.pos.domain.data.payment.PaymentCallback
import com.slatex.pos.domain.data.payment.PaymentRequest
import com.slatex.pos.domain.data.payment.PaymentResponse
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.features.order.payment.ui.PaymentUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PaymentFlowCoordinator @Inject constructor(
    private val paymentProcessor: PaymentProcessor,
    private val physicalCashDrawerManager: PhysicalCashDrawerManager,
    private val paymentStatusReducer: PaymentStatusReducer,
    private val repo: OrderRepo,
    private val eventManager: EventManager
) {

    suspend fun processCashPayment(
        state: PaymentUiState,
        paymentDetail: PaymentDetails,
        paymentItem: OrderPaymentDetailsItem,
        request: PaymentRequest,
        onLoading: (Boolean) -> Unit,
        onOrderUpdated: (AllOrderData) -> Unit,
        onError: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        onLoading(true)

        paymentProcessor.processPayment(request, object : PaymentCallback {

            override fun onSuccess(response: PaymentResponse.Success) {
                val newPayment = response.orderPaymentDetailsItem ?: run {
                    onLoading(false)
                    return
                }
                this@withContext.launch {
                    handleSuccess(
                        state,
                        paymentDetail,
                        newPayment,
                        onOrderUpdated
                    )
                }
                onLoading(false)
            }

            override fun onFailure(response: PaymentResponse.Failure) {
                onLoading(false)
                onError(response.errorMessage)
            }
        })

        if (paymentDetail.masterPaymentId == 1) {
            physicalCashDrawerManager.openPhysicalCashDrawer()
        }
    }

    private suspend fun handleSuccess(
        state: PaymentUiState,
        paymentDetail: PaymentDetails,
        newPayment: OrderPaymentDetailsItem,
        onOrderUpdated: (AllOrderData) -> Unit
    ) {
        val order = state.allOrderData ?: return

        val updatedList = order.orderPaymentDetails + newPayment

        val statusResult = paymentStatusReducer.partialPaidReducer(
            order.orderPaymentDetails,
            newPayment,
            order.totalBill
        )

        val updatedOrder = order.copy(
            orderPaymentDetails = updatedList,
            paymentStatus = statusResult.status.value
        )

        repo.storeAllOrderDataInDb(updatedOrder)
        eventManager.buildOrderEvent(updatedOrder)

        onOrderUpdated(updatedOrder)
    }
}
