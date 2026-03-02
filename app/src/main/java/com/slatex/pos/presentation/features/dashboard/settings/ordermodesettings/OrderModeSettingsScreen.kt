package com.slatex.pos.presentation.features.dashboard.settings.ordermodesettings


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slatex.pos.R
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.SegmentedSwitch
import com.slatex.pos.presentation.component.appbar.AppBarAction
import com.slatex.pos.presentation.component.appbar.CommonAppBar
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.presentation.component.textfield.CustomIconTextField
import com.slatex.pos.theme.AllTabBgColor
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.NotesActionColor
import com.slatex.pos.theme.orderCardContactTextColor

@Composable
fun OrderModeSettingsScreen(
    onBack: () -> Unit,
    viewModel: OrderModeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is OrderModeSettingEvent.ShowSnackbar) {
                snackBarHostState.showSnackbar(event.snackbarData)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBgWhite)
            .imePadding()
    ) {

        CommonAppBar(
            title = "Order Mode",
            onBack = onBack,
            actions = listOf(
                AppBarAction.Outlined(
                    text = "Add New",
                    bgColor = AllTabBgColor,
                    borderColor = NotesActionColor,
                    textColor = NotesActionColor,
                    onClick = { viewModel.onAddNewClicked() }
                ),
                AppBarAction.Filled(
                    text = "Clear",
                    border = BorderStroke(1.dp, Color.LightGray),
                    bgColor = Color.White,
                    textColor = Color.Black,
                    onClick = { viewModel.onClearClicked() }
                ),
                AppBarAction.Filled(
                    text = "Save",
                    bgColor = AppDarkBlue,
                    textColor = Color.White,
                    onClick = { viewModel.onSaveClicked(context) }
                )
            )
        )

        SnackbarHost(hostState = snackBarHostState) {
            SweetToastUtil.displayToastTypeWise(it.visuals as SnackbarVisualsCustom)
        }

        if (uiState.isLoading) {
            LoadingView(onDismiss = {})
        }
        Box(
            modifier = Modifier
                .weight(0.4f)
                .padding(horizontal = AppDimens.padding24)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding12),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.padding12),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.orderModes, key = { it.mOrderModeId }) { item ->
                    OrderModeItem(
                        title = item.orderModeTitle ?: "",
                        isSelected = item == uiState.selectedOrderMode,
                        onClick = {
                            focusManager.clearFocus(force = true)
                            viewModel.onOrderModeSelected(item)
                        }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.5f)
                .padding(AppDimens.padding24)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(AppDimens.padding16)
        ) {


            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Name",
                    style = MaterialTheme.typography.titleLarge.copy(color = orderCardContactTextColor),
                    modifier = Modifier.weight(1f)
                )

                CustomIconTextField(
                    modifier = Modifier.weight(0.7f),
                    leadingIcon = R.drawable.ic_notes,
                    value = uiState.name,
                    placeholder = "Name",
                    onValueChange = viewModel::onNameChanged
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Description",
                    style = MaterialTheme.typography.titleLarge.copy(color = orderCardContactTextColor),
                    modifier = Modifier.weight(1f)
                )

                CustomIconTextField(
                    modifier = Modifier.weight(0.7f),
                    leadingIcon = R.drawable.ic_notes,
                    value = uiState.description,
                    placeholder = "Description",
                    onValueChange = viewModel::onDescriptionChanged,
                    maxLength = 500,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.titleLarge.copy(color = orderCardContactTextColor),
                    modifier = Modifier.weight(1f)
                )

                SegmentedSwitch(
                    optionsList = listOf("Active", "Suspended"),
                    selectedIndex = if (uiState.isActive) 0 else 1,
                    onOptionSelected = { index ->
                        viewModel.onStatusChanged(index == 0)
                    }
                )
            }
        }
    }
}


@Composable
fun OrderModeItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(AppDimens.drawerRowIconSize)
            .fillMaxWidth()
            .background(
                color = if (isSelected) AppDarkBlue else Color.White,
                shape = MaterialTheme.shapes.small
            )
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (isSelected) Color.White else Color.Black,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
