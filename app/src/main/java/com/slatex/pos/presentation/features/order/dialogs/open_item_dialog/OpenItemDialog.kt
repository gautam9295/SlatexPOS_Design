package com.slatex.pos.presentation.features.order.dialogs.open_item_dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.slatex.pos.R
import com.slatex.pos.presentation.component.NumpadWithAnchor
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.textfield.CustomIconTextField
import com.slatex.pos.presentation.component.textfield.DummyTextField
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens

@Composable
fun OpenItemDialog(
    viewModel: OpenItemViewModel = hiltViewModel(),
    onDismiss: () -> Unit,
    onSubmit: (OpenItemResult) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is OpenItemEvent.OnSubmit -> {
                    onSubmit(event.item)
                }
            }
        }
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
                .padding(AppDimens.padding16)
        ) {
            Column(modifier = Modifier.padding(AppDimens.padding16)) {

                DialogHeaderRow(
                    title = "Open Item",
                    icon = R.drawable.ic_close,
                    onIconClick = {
                        viewModel.resetState()
                        onDismiss()
                    }
                )

                Spacer(modifier = Modifier.height(AppDimens.padding12))

                /** Category LazyRow */
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
                ) {
                    itemsIndexed(uiState.courseList) { index, course ->
                        OpenItemCategoryCard(
                            title = course.title ?: "",
                            isSelected = uiState.selectedCourseIndex == index,
                            onClick = { viewModel.onCategorySelected(index) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(AppDimens.padding16))

                /** Name + Price (70 / 30) */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
                ) {

                    CustomIconTextField(
                        modifier = Modifier.weight(0.7f),
                        leadingIcon = R.drawable.ic_item,
                        value = uiState.itemName,
                        placeholder = "Item Name",
                        bgColor = Color.Transparent,
                        onValueChange = viewModel::onNameChanged
                    )

                    NumpadWithAnchor(
                        modifier = Modifier.weight(0.3f),
                        showPopup = uiState.showPricePopup,
                        livePreview = true,
                        maxLength = 6,
                        anchor = { onPlaced ->
                            DummyTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned(onPlaced)
                                    .clickable { viewModel.showPricePopup() },
                                text = uiState.priceText,
                                borderWidth = 1.dp,
                                backgroundColor = Color.Transparent,
                                verticalPadding = AppDimens.padding16,
                                borderColor = Color.Black,
                                leadingIcon = R.drawable.ic_doller_round
                            )
                        },
                        defaultValue = uiState.priceText,
                        onDone = { value, _ ->
                            viewModel.onPriceChanged(value)
                            viewModel.hidePricePopup()
                        },
                        onDismiss = viewModel::hidePricePopup
                    )
                }

                Spacer(modifier = Modifier.height(AppDimens.padding12))

                /** Description */
                CustomIconTextField(
                    leadingIcon = R.drawable.ic_notes,
                    value = uiState.description,
                    placeholder = "Description",
                    bgColor = Color.Transparent,
                    onValueChange = viewModel::onDescriptionChanged,
                    maxLength = 200
                )

                Spacer(modifier = Modifier.height(AppDimens.padding20))

                CustomButton(
                    text = "Add Item",
                    bgColor = AppDarkBlue,
                    enabled = uiState.isAddEnabled,
                    onClick = viewModel::onSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.CenterHorizontally)

                )
            }
        }
    }
}

@Composable
fun DialogHeaderRow(
    modifier: Modifier = Modifier,
    title: String,
    icon: Int,
    onIconClick: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier
                .size(AppDimens.iconSize16)
                .clickable { onIconClick() }
        )
    }
}

@Composable
fun OpenItemCategoryCard(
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
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .clip(shape = RoundedCornerShape(AppDimens.radius8))
            .clickable { onClick() }
            .padding(horizontal = AppDimens.padding16),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = AppDimens.padding24),
            color = if (isSelected) Color.White else Color.Black,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}
