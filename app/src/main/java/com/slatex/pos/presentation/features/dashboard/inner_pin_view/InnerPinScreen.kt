package com.slatex.pos.presentation.features.dashboard.inner_pin_view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.presentation.component.Keypad
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens

@Composable
fun InnerPinScreen(
    title: String,
    viewModel: InnerPinViewModel = hiltViewModel(),
    onPinSuccess: (EmpList) -> Unit
) {

    val state by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    // One-time events
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is InnerPinEvent.ShowSnackbar -> {
                    snackBarHostState.showSnackbar(event.snackbar)
                }

                is InnerPinEvent.PinSuccess -> {
                    onPinSuccess(event.empDetails)
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBgWhite)
            .padding(AppDimens.padding16)
    ) {
        SnackbarHost(hostState = snackBarHostState) {
            SweetToastUtil.displayToastTypeWise(it.visuals as SnackbarVisualsCustom)
        }
        // ---------------- LEFT COLUMN (TITLE) ----------------

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        // ---------------- RIGHT COLUMN ----------------

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            // -------- PIN DOTS --------
            Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.padding12)) {
                repeat(4) { index ->
                    val filled = index < state.pin.length
                    Box(
                        modifier = Modifier
                            .size(AppDimens.iconSize20)
                            .background(
                                if (filled) Color.Black else Color.LightGray,
                                CircleShape
                            )
                    )
                }

                if (state.pin.length == 4) {
                    viewModel.onSubmit()
                }
            }

            Spacer(modifier = Modifier.height(AppDimens.padding50))

            // -------- KEYPAD --------
            Keypad(
                onNumberClick = viewModel::onNumberClick,
                onDeleteClick = viewModel::onDeleteClick,
                onDoneClick = viewModel::onSubmit
            )
        }
    }


}




