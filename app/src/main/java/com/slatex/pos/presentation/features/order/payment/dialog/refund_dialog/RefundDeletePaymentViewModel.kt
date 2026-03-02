package com.slatex.pos.presentation.features.order.payment.dialog.refund_dialog

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import com.slatex.pos.core.utils.DateUtil.utcToLocal
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.dto.response.sync.EmpList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import kotlin.String
import kotlin.collections.find

@HiltViewModel
@Stable
class RefundDeletePaymentViewModel @Inject constructor(
    private val myPrefs: MyPrefs
) : ViewModel() {

    private val _uiState = MutableStateFlow(RefundDeletePaymentUiState())
    val uiState: StateFlow<RefundDeletePaymentUiState> = _uiState


    fun loadInitialData(payment: OrderPaymentDetailsItem) {
        val remainingAmount =
            (payment.amount ?: 0.0) - (payment.refundedAmount ?: 0.0) - payment.deletedAmount
        val remainingTips =
            (payment.tipsAmount ?: 0.0) - (payment.refundedTips ?: 0.0) - payment.deletedTips
        val storedEmpList: List<EmpList> =
            MyPrefs().getList(MyPrefs.EMP_LIST, EmpList::class.java)!!
        val matchingEmployee = storedEmpList.find { it.employeeId == payment.employeeId }
        _uiState.update {
            it.copy(
                paymentMode = payment.paymentMode.orEmpty(),
                collectedBy = matchingEmployee?.empName.takeIf { !it.isNullOrEmpty() } ?: "-",
                collectedOn = payment.orderDateTime?.utcToLocal() ?: "",
                amount = remainingAmount.toPriceString(),
                tipAmount = remainingTips.toPriceString(),
            )
        }
    }

    fun onRefundAmountChanged(value: String) {
        _uiState.update { it.copy(refundAmount = value) }
    }

    fun onRefundTipChanged(value: String) {
        _uiState.update { it.copy(refundTip = value) }
    }

    fun onReasonChanged(value: String) {
        _uiState.update { it.copy(refundReason = value) }
    }

    fun showRefundPaymentDialog(value: RefundDeletePaymentDialog) {
        _uiState.update {
            it.copy(refundDeletePaymentDialog = value)
        }
    }

    fun resetState() {
        _uiState.update {
            it.copy(
                refundAmount = "",
                refundTip = "",
                refundReason = "",
                refundDeletePaymentDialog = RefundDeletePaymentDialog.NONE,
            )
        }
    }
}
