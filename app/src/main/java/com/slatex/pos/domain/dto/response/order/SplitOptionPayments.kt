package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "split_option_payment")
data class SplitOptionPayments(
    @SerializedName("split_option_payment_room_id")
    @PrimaryKey(autoGenerate = true) var splitOptionPaymentRoomId: Int? = null,

    @SerializedName("total_amount")
    val totalAmount: Double? = null,

    @SerializedName("available_amount")
    var availableAmount: Double? = null, //remaining Amount

    @SerializedName("m_split_option_id")
    val mSplitOptionId: Int? = null,

    @SerializedName("seat_item_id")
    val seatItemId: Int? = null,

    @SerializedName("received_amount")
    var receivedAmount: Double? = null,

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("split_option_session_id")
    val splitOptionSessionId: String? = null,

    ) : Parcelable