package com.slatex.pos.presentation.features.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.slatex.pos.R
import com.slatex.pos.core.utils.Constants
import com.slatex.pos.presentation.component.Keypad
import com.slatex.pos.theme.AppDimens

@Composable
fun FingerprintPinDialog(
    dashboardViewModel: DashboardViewModel,
    modifier: Modifier = Modifier,
    onClose: () -> Unit
) {
    val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        ),
        onDismissRequest = onClose
    ) {

        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(end = 0.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onClose() },   // <-- outside click dismiss,          // remove padding if any,

            contentAlignment = Alignment.CenterEnd,  // aligns your dialog content to the right
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(Constants.APP_SPLIT_SECONDARY) // 35% of parent width
                    .fillMaxHeight()
                    .padding(vertical = AppDimens.padding24)
                    .padding(AppDimens.padding16)
            ) {

                // ---------- FIRST CARD (30%) ----------
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.30f),
                    shape = RoundedCornerShape(AppDimens.radius12),
                    elevation = CardDefaults.cardElevation(AppDimens.elevation4)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(AppDimens.padding16),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Scan Fingerprint", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(AppDimens.padding16))

                        // Replace with your image
                        Image(
                            painter = painterResource(id = R.drawable.ic_dialog_scan_fingerprint),
                            contentDescription = null,
                            modifier = Modifier.size(AppDimens.imageSize100),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(AppDimens.padding24))


                // ---------- SECOND CARD (70%) ----------
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.70f),
                    shape = RoundedCornerShape(AppDimens.radius12),
                    elevation = CardDefaults.cardElevation(AppDimens.elevation4)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(AppDimens.padding16),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {


                        Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.padding16)) {
                            repeat(4) { index ->
                                val filled = index < state.pin.length
                                Box(
                                    modifier = Modifier
                                        .size(AppDimens.pinBoxSize20)
                                        .clip(CircleShape)
                                        .background(
                                            if (filled) Color.Black else Color.LightGray,
                                            CircleShape
                                        )
                                )
                            }
                            if (state.pin.length == 4) {
                                dashboardViewModel.onSubmit()
                            }
                        }


                        Spacer(modifier = Modifier.height(AppDimens.padding24))

                        // ---- KEYPAD ----
                        Keypad(
                            isFromDialog = true,
                            onNumberClick = dashboardViewModel::onNumberClick,
                            onDeleteClick = dashboardViewModel::onDeleteClick,
                            onDoneClick = dashboardViewModel::onSubmit
                        )
                    }
                }
            }
        }

    }
}