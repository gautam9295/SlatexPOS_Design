package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "payment_details")
data class PaymentDetails(
    @PrimaryKey(autoGenerate = true) @SerializedName("local_payment_id") val localPaymentId: Int? = null,
    @SerializedName("master_payment_id") var masterPaymentId: Int? = null,//1=Cash 2=Online
    @SerializedName("branch_payment_id") var branchPaymentId: Int? = null,
    @SerializedName("branch_payment_device_model_id") var branchPaymentDeviceModelId: Int? = null,
    @SerializedName("account_id") var accountId: String? = null,
    @SerializedName("bmsPassword") var bmsPassword: String? = null,
    @SerializedName("bmsUsername") var bmsUsername: String? = null,
    @SerializedName("device_name") var deviceName: String? = null,
    @SerializedName("device_reference_name") var deviceReferenceName: String? = null,
    @SerializedName("is_active") var isActive: String? = null,
    @SerializedName("is_live_mode") var isLiveMode: String? = null,
    @SerializedName("m_thirdparty_integration_id") var mThirdPartyIntegrationId: Int? = null,
    @SerializedName("option_type") var optionType: String? = null,
    @SerializedName("payment_background_color") var paymentBackgroundColor: String? = null,
    @SerializedName("payment_mode") var paymentMode: String? = null,
    @SerializedName("payment_terminal_id") var paymentTerminalId: String? = null,
    @SerializedName("pin") var pin: String? = null,
    @SerializedName("reference_name") var referenceName: String? = null,
    @SerializedName("sequence") var sequence: Int? = null,
    @SerializedName("user_id") var userId: String? = null,
    @SerializedName("vendor_id") var vendorId: String? = null,
    @SerializedName("payment_terminal_ip") var paymentTerminalIp: String? = null,
    @SerializedName("payment_terminal_port") var paymentTerminalPort: String? = null,
    @SerializedName("m_payment_device_model_id") var mPaymentDeviceModelId: String? = null // 1=Elavon 2=PaxA3700
) : Parcelable
