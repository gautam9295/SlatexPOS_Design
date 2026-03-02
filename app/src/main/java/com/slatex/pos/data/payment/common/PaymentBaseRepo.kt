package com.slatex.pos.data.payment.common

import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentBaseRepo @Inject constructor() {
    private val scope = CoroutineScope(Dispatchers.IO)

    fun insertOrderPaymentDetails(
        orderPaymentDetailsItem: OrderPaymentDetailsItem
    ) {
        scope.launch {
            //Fixme : Update PaymentDetail in all order data

//            authenticationRepository.insertOrderPaymentDetails(orderPaymentDetailsItem)
        }
    }
}