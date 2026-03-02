package com.slatex.pos.presentation.features.order.payment.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.slatex.pos.flavor.FlavorManager
import com.slatex.pos.theme.AppDimens
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.Image
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import com.slatex.pos.theme.AppBgWhite

@Composable
fun PaymentSuccessDialog(
    amount: String,
    changeAmount: String,
    onDismiss: () -> Unit
) {

    Dialog(onDismissRequest = onDismiss) {

        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding100)
        ) {

            Box {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(AppDimens.padding16)
                        .clickable { onDismiss() },
                    tint = Color.Black
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppDimens.padding24),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppDimens.padding12)
                ) {

                    Image(
                        painter = painterResource(
                            id = FlavorManager.getFingerPrintImage()
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(AppDimens.timeCardIconSize150)
                    )

                    Text(
                        text = "Thank You",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = amount,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.6f),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Change due",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = changeAmount,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Text(
                        text = "Please visit again!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
