package com.slatex.pos.domain.dto.response.gift_card


import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class IssueGiftCardModel(
    @SerializedName("common_fields") val commonFields: CommonFields? = null,
    @SerializedName("failed_allocations") val failedAllocations: List<FailedAllocation?>? = null,
    @SerializedName("successful_allocations") val successfulAllocations: List<SuccessfulAllocation?>? = null,
    @SerializedName("total_failed") val totalFailed: Int? = null,
    @SerializedName("total_requested") val totalRequested: Int? = null,
    @SerializedName("total_successful") val totalSuccessful: Int? = null
) : Parcelable {
    @Parcelize
    data class CommonFields(
        @SerializedName("branch_giftcard_config_id") val branchGiftcardConfigId: String? = null,
        @SerializedName("branch_giftcard_denomination_id") val branchGiftcardDenominationId: String? = null,
        @SerializedName("branch_id") val branchId: String? = null,
        @SerializedName("branch_payment_id") val branchPaymentId: String? = null,
        @SerializedName("custom_payment_mode") val customPaymentMode: String? = null,
        @SerializedName("employee_id") val employeeId: Int? = null,
        /*@SerializedName("m_giftcard_merchant_id") val mGiftcardMerchantId: Any? = null,*/
        @SerializedName("master_payment_id") val masterPaymentId: String? = null,
        @SerializedName("payment_mode") val paymentMode: String? = null,
        @SerializedName("payment_status") val paymentStatus: String? = null,
        @SerializedName("terminal_id") val terminalId: String? = null
    ) : Parcelable

    @Parcelize
    data class FailedAllocation(
        @SerializedName("giftcard_number") val giftcardNumber: String? = null,
        @SerializedName("index") val index: Int? = null,
        @SerializedName("reason") val reason: String? = null
    ) : Parcelable

    @Parcelize
    data class SuccessfulAllocation(
        @SerializedName("giftcard_number") val giftcardNumber: String? = null,
        @SerializedName("index") val index: Int? = null,
        @SerializedName("giftcard_pin") val giftcardPin: String? = null,
        @SerializedName("expiry_date") val expiryDate: String? = null,
        @SerializedName("customer_name") val customerName: String? = null
    ) : Parcelable
}