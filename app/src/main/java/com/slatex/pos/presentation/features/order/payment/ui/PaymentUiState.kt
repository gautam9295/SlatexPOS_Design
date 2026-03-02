package com.slatex.pos.presentation.features.order.payment.ui

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import com.slatex.pos.core.utils.extensions.hasRoleAccess
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import com.slatex.pos.domain.dto.response.sync.SplitOptionList
import com.slatex.pos.domain.model.RoleAccess
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.theme.orderCardVoidComplemantryStatusColour

@Stable
data class PaymentUiState(
    val allOrderData: AllOrderData? = null,
    val balanceDueTitle: String = "",
    val balanceDueColor: Color = orderCardVoidComplemantryStatusColour,
    val amountDue: String = "",
    val tip: String = "",
    val amountTendered: String = "",
    val paymentDialog: PaymentDialog = PaymentDialog.None,
    val tenderPriceList: List<String> = emptyList(),
    val paymentOptionList: List<SplitOptionList> = emptyList(),
    val selectedPaymentOptionId: Int = 0, // 0=FastCash,1=SplitBySeat,2=SplitByItem,3=SplitByEvenly
    val currentPaymentOptionSection: PaymentOptionsSection = PaymentOptionsSection.None, // for showing  payment sections according to selected Option

    val alertDialog: CommonDialogData? = null,
    val loadingDialog: LoadingDialogData? = null,

    val splitOptionPaymentsEvenly: List<SplitOptionPayments> = emptyList(),
    val selectedSplitEvenlyItem: SplitOptionPayments? = null,

    val splitOptionPaymentsSeat: List<SplitOptionPayments> = emptyList(),
    val selectedSplitSeatItem: SplitOptionPayments? = null,
    val invoicePrintOptionDialog: InvoicePrintOptionDialog = InvoicePrintOptionDialog.None,
)

data class CommonDialogData(
    val title: String = "",
    val message: String = "",
    val positiveText: String = "OK",
    val negativeText: String? = null,
    val onPositiveClick: (() -> Unit)? = null,
    val onNegativeClick: (() -> Unit)? = null
)

data class LoadingDialogData(
    val message: String = "",
    val isCancelable: Boolean = false
)

data class DataForPayment(
    val amountDue: Double,
    val tip: Double,
    val amountTender: Double,
    val tendered: Double,//if amountTender is  > 0 else amountDue
    val payable: Double,
    val isForOverDue: Boolean = false,
    val paymentDetail: PaymentDetails,
    val paymentType: SplitType,
    val selectedSplitItem: SplitOptionPayments? = null,
    val skipPrint: Boolean = false,
    val isGiftCard: Boolean = false,
    val giftCardNo: String = "",
)

enum class SplitType(val id: Int) {
    SplitByEvenly(3), SplitBySeat(4), FastCash(0);

    companion object {
        fun from(value: Int): SplitType = SplitType.entries.find { it.id == value } ?: FastCash
    }
}

enum class SplitOptionRole(
    val title: String,
    val roleId: Int
) {
    SplitBySeat("Split by Seat", RoleAccess.SplitbySeat.id),
    SplitByItem("Split by Item", RoleAccess.SplitbyItem.id),
    SplitEvenly("Split Evenly", RoleAccess.SplitEvenly.id)
}

fun resolveRoleAccess(title: String): Boolean {
    return SplitOptionRole.entries
        .firstOrNull { it.title.equals(title, ignoreCase = true) }
        ?.let { hasRoleAccess(it.roleId) }
        ?: true // default allow if not mapped
}

sealed interface PaymentOptionsSection {

    object None : PaymentOptionsSection

    object ShowEvenlySection : PaymentOptionsSection

    object ShowSplitBySeatSection : PaymentOptionsSection
}

sealed interface PaymentDialog {

    object None : PaymentDialog

    object Tip : PaymentDialog //This is for numpad

    object Tendered : PaymentDialog //This is for numpad

    data class ChangeDue(
        val title: String,
        val paymentDetail: PaymentDetails?,
        val allOrderData: AllOrderData?,
        val isForOverDue: Boolean,
        val dataForPayment: DataForPayment
    ) : PaymentDialog

    data class PaymentSuccess(
        val receiptNo: String
    ) : PaymentDialog

    object SplitBySeat : PaymentDialog //This is for numpad

}

sealed interface InvoicePrintOptionDialog {
    object None : InvoicePrintOptionDialog

    data class SeatInvoice(
        val seats: List<Int>
    ) : InvoicePrintOptionDialog
}

sealed interface InvoicePrintOptionDialogButtonEvent {
    data class Combine(
        val allOrderData: AllOrderData
    ) : InvoicePrintOptionDialogButtonEvent

    data class PrintBySeat(
        val allOrderData: AllOrderData
    ) : InvoicePrintOptionDialogButtonEvent

    data class PrintSelectedSeats(
        val allOrderData: AllOrderData,
        val seatNoList: List<Int>
    ) : InvoicePrintOptionDialogButtonEvent
}