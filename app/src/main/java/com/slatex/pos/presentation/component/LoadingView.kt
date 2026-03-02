package com.slatex.pos.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import kotlinx.coroutines.delay

@Composable
fun LoadingView(
    msg: String = "Please wait...",
    isShowCancelBtn: Boolean = false,
    defaultSeconds: Int = 60,
    onDismiss: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(defaultSeconds) }
    // this is used for timing purpose as we need to show after default secs
    var showCancelButton by remember { mutableStateOf(false) }

    // Countdown logic
    LaunchedEffect(isShowCancelBtn) {
        if (isShowCancelBtn) {
            secondsLeft = defaultSeconds
            showCancelButton = false

            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }

            showCancelButton = true
        }
    }

    Dialog(onDismissRequest = { }) {

        Card(
            shape = RoundedCornerShape(AppDimens.padding12),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = AppDimens.elevation4
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(AppDimens.padding20),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

//                // Title
//                Text(
//                    text = "Loading...",
//                    style = MaterialTheme.typography.titleMedium,
//                    color = AppBgWhite
//                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))

                // Progress
                CircularProgressIndicator(
                    strokeWidth = 4.dp,
                    color = AppDarkBlue
                )

                Spacer(modifier = Modifier.height(AppDimens.padding12))

                // Message
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppDarkBlue,
                    textAlign = TextAlign.Center
                )

                // Show Cancel after countdown finished
                if (isShowCancelBtn && showCancelButton) {
                    Spacer(modifier = Modifier.height(AppDimens.padding20))

                    // Cancel Button
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(AppDimens.radius8)
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}