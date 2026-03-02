package com.slatex.pos.presentation.features.dashboard.settings.terminalsettings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.presentation.component.appbar.CommonAppBar
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.SegmentedSwitch
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.orderCardContactTextColor

@Composable
fun TerminalSettingsScreen(
    onBack: () -> Unit,
    viewModel: TerminalSettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }


    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is TerminalSettingEvent.ShowSnackbar) {
                snackBarHostState.showSnackbar(event.snackbarData)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(AppBgWhite)) {
        CommonAppBar(
            title = "Terminal Settings",
            onBack = onBack
        )

        SnackbarHost(hostState = snackBarHostState) {
            SweetToastUtil.displayToastTypeWise(it.visuals as SnackbarVisualsCustom)
        }

        if (uiState.isLoading) {
            LoadingView(onDismiss = {})
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = AppDimens.padding24, vertical = AppDimens.padding16),
            verticalArrangement = Arrangement.spacedBy(AppDimens.padding24)
        ) {

            /** 1️⃣ Default Order Type */
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Default Order Type",
                    style = MaterialTheme.typography.titleLarge.copy(color = orderCardContactTextColor),
                    modifier = Modifier.weight(1f)
                )

                SegmentedSwitch(
                    optionsList = uiState.orderTypes.map { it.title },
                    selectedIndex = uiState.selectedOrderTypeIndex,
                    onOptionSelected = { index ->
                        // here type of num is 4 and primary id is terminal id in this case 1 has no meaning
                        viewModel.onOrderTypeSelected(
                            index,
                            context,
                            4,
                            1,
                            uiState.orderTypes[index]
                        )
                    }
                )
            }

            /** 2️⃣ Auto Screen Lock */
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auto Screen Lock in 60 Seconds",
                    style = MaterialTheme.typography.titleLarge.copy(color = orderCardContactTextColor),
                    modifier = Modifier.weight(1f)
                )

                SegmentedSwitch(
                    optionsList = listOf("On", "Off"),
                    selectedIndex = if (uiState.isAutoLockEnabled) 0 else 1,
                    onOptionSelected = { index ->
                        viewModel.onAutoLockChanged(index == 0)
                    }
                )
            }
        }
    }
}