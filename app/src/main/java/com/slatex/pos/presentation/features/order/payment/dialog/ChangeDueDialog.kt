package com.slatex.pos.presentation.features.order.payment.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import com.slatex.pos.R
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.button.CustomOutlinedButton
import com.slatex.pos.presentation.features.order.payment.ui.DataForPayment
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import kotlin.math.absoluteValue


@Composable
fun ChangeDueDialog(
    dataForPayment: DataForPayment,
    title: String? = null, // Optional title override (for balance due cases)
    onDismiss: () -> Unit,
    onNoReceipt: () -> Unit,
    onReceipt: () -> Unit
) {
    val isForOverDue = dataForPayment.isForOverDue
    val dialogTitle = title ?: (dataForPayment.paymentDetail.paymentMode ?: "Cash")
    val totalAmount = if (isForOverDue) {
        dataForPayment.payable.toPriceString()
    } else {
        dataForPayment.amountDue.toPriceString()
    }
    val tenderedAmount = dataForPayment.tendered.toPriceString()
    val changeAmount = if (isForOverDue) {
        (dataForPayment.tendered - (dataForPayment.amountDue + dataForPayment.tip)).absoluteValue.toPriceString()
    } else {
        (dataForPayment.amountDue - dataForPayment.tendered).toPriceString()
    }
    Dialog(onDismissRequest = {}) {

        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth(0.75f)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppDimens.padding24),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Image(
                    painter = painterResource(
                        id = R.drawable.ic_done
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(AppDimens.iconSize60)
                )

                Text(
                    text = dialogTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(AppDimens.padding10))
                Text(
                    text = if (isForOverDue) "Change Due" else "Balance Due",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = changeAmount,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(AppDimens.padding20))
                SummaryRow(
                    label = if (isForOverDue) "Total" else "Balance Due",
                    value = totalAmount
                )
                Spacer(modifier = Modifier.height(AppDimens.padding3))
                SummaryRow(
                    label = "Tendered Amount",
                    value = tenderedAmount
                )
                Spacer(modifier = Modifier.height(AppDimens.padding3))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppDimens.padding16),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding16)
                ) {


                    CustomOutlinedButton(
                        modifier = Modifier.weight(1f),
                        text = "No Receipt",
                        onClick = onNoReceipt
                    )
                    CustomButton(
                        text = "Receipt",
                        bgColor = AppDarkBlue,
                        onClick = onReceipt,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(0.7f),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

