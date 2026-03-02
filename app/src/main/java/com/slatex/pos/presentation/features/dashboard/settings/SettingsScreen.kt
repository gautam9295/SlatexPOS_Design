package com.slatex.pos.presentation.features.dashboard.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.presentation.component.CommonChipCard
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens

@Composable
fun SettingScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onTerminalSettingClick: () -> Unit,
    onPrinterSettingClick: () -> Unit,
    onFloorManagementClick: () -> Unit,
    onOrderModeSettingClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBgWhite)
    ) {

        Text(
            text = "Settings",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(AppDimens.padding16)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.padding16),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding16),
            verticalAlignment = Alignment.Top
        ) {
            CommonChipCard(
                title = "Terminal Settings",
                icon = R.drawable.ic_terminal_summary,
                onClick = onTerminalSettingClick
            )

            CommonChipCard(
                title = "Printer Settings",
                icon = R.drawable.ic_printer_settings,
                onClick = onPrinterSettingClick
            )

            CommonChipCard(
                title = "Floor Management",
                icon = R.drawable.ic_floor_settings,
                onClick = onFloorManagementClick
            )

            CommonChipCard(
                title = "Order Mode",
                icon = R.drawable.ic_order_mode_settings,
                onClick = onOrderModeSettingClick
            )
        }


        Spacer(modifier = Modifier.weight(1f))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding16),
            shape = RoundedCornerShape(AppDimens.radius8),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppDimens.padding16),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Left content
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Local Server",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = Modifier.height(AppDimens.padding3))

                    Text(
                        text = uiState.role,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                CustomButton(
                    modifier = Modifier.weight(0.2f),
                    text = "Test",
                    bgColor = AppDarkBlue,
                    onClick = viewModel::onTestClick
                )
            }
        }

    }
}
