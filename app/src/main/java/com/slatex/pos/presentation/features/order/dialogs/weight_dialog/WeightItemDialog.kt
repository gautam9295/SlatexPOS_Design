package com.slatex.pos.presentation.features.order.dialogs.weight_dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import com.slatex.pos.presentation.component.NumpadWithAnchor
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.dividers.CustomDivider
import com.slatex.pos.presentation.component.textfield.CustomTextField
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.StartBreakButtonColor

@Composable
fun WeightItemDialog(
    viewModel: WeightDialogViewModel = hiltViewModel(),
    selectedWeightItem: ItemListItem,
    onDismiss: () -> Unit,
    onSubmit: (weight: String, totalPrice: Double) -> Unit
) {

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(selectedWeightItem) {
        viewModel.init(selectedWeightItem)
    }
    Dialog(onDismissRequest = {
        viewModel.resetState()
        onDismiss()
    }) {
        Surface(
            shape = RoundedCornerShape(AppDimens.radius12),
            tonalElevation = AppDimens.radius8,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding100)
        ) {
            Column(
                modifier = Modifier.padding(AppDimens.padding16),
                verticalArrangement = Arrangement.spacedBy(AppDimens.padding12)
            ) {
                // ================= HEADER =================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Item Weight",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Reset",
                            modifier = Modifier
                                .padding(end = AppDimens.padding12)
                                .clickable { viewModel.onResetButtonClick() },
                            color = StartBreakButtonColor,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "✕",
                            modifier = Modifier.clickable {
                                viewModel.resetState()
                                onDismiss()
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                CustomDivider()

                // ================= ITEM INFO =================

                Text(
                    text = if (uiState.unit.isNotEmpty())
                        "${selectedWeightItem.itemName} (1${uiState.unit} = ${selectedWeightItem.price.toPriceString()})"
                    else
                        selectedWeightItem.itemName.orEmpty(),
                    color = Color.Gray
                )

                // ================= WEIGHT FIELD =================
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Weight",
                        fontWeight = FontWeight.Medium
                    )

                    NumpadWithAnchor(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppDimens.padding8)
                            .weight(0.5f),
                        showPopup = uiState.showPopup,
                        anchor = { onPlaced ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned(onPlaced)
                                    .clickable { viewModel.showPopup(true) }
                            ) {
                                CustomTextField(
                                    modifier = Modifier.fillMaxWidth(),
                                    value = uiState.weightValue,
                                    onValueChange = { viewModel.onAmountChanged(it) },
                                    readOnly = true,
                                    enabled = false,
                                )
                            }
                        },
                        defaultValue = uiState.weightValue,
                        onDone = { value, needToDismiss ->
                            viewModel.onAmountChanged(value)
                            if (needToDismiss) {
                                viewModel.showPopup(false)
                            }
                        },
                        onDismiss = {
                            viewModel.showPopup(false)
                        }
                    )
                    Text(
                        text = uiState.unit.ifEmpty { "" },
                        modifier = Modifier
                            .padding(end = AppDimens.padding8),
                        fontWeight = FontWeight.Medium
                    )
                }


                Text(
                    text = "Total : ${uiState.totalPrice.toPriceString()}",
                    fontWeight = FontWeight.Medium
                )



                CustomButton(
                    text = "Submit",
                    bgColor = AppDarkBlue,
                    enabled = uiState.isSubmitEnabled,
                    onClick = {
                        onSubmit(
                            uiState.weightValue,
                            uiState.totalPrice
                        )
                        viewModel.resetState()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = AppDimens.padding16,
                            start = AppDimens.padding50,
                            end = AppDimens.padding24
                        )
                )
            }
        }
    }
}