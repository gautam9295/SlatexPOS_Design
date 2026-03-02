package com.slatex.pos.presentation.features.order.dialogs.void_dialog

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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.slatex.pos.R
import com.slatex.pos.domain.dto.response.sync.ReasonList
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.textfield.CustomIconTextField
import com.slatex.pos.presentation.features.order.dialogs.discount_dialog.DiscountItemEvent
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens

@Composable
fun VoidItemDialog(
    title: String = "Void Reasons",
    viewModel: VoidItemViewModel = hiltViewModel(),
    onDismiss: () -> Unit,
    onSubmit: (ReasonList, String?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()


    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is VoidItemEvent.OnSubmit -> onSubmit(event.reasonList ,event.reason)
            }
        }
    }

    Dialog(onDismissRequest = {

        viewModel.clearUiState()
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
                    title = title,
                    icon = R.drawable.ic_close,
                    onIconClick = {
                        viewModel.clearUiState()
                        onDismiss()
                    }
                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))

                /* ---------- REASON GRID ---------- */
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding12),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.padding16),
                    modifier = Modifier.wrapContentSize()
                ) {
                    items(uiState.reasons, key = { it.reasonId ?: 0 }) { reason ->
                        ReasonItemCard(
                            reason = reason,
                            isSelected = uiState.selectedReason?.reasonId == reason.reasonId,
                            onClick = { viewModel.onReasonSelected(reason) }
                        )
                    }
                }

                /* ---------- OTHER REASON ---------- */
                if (uiState.isOtherSelected) {
                    Spacer(modifier = Modifier.height(AppDimens.padding16))

                    CustomIconTextField(
                        leadingIcon = R.drawable.ic_notes,
                        value = uiState.otherReasonText,
                        placeholder = "Description",
                        bgColor = Color.Transparent,
                        onValueChange = viewModel::onOtherReasonChanged,
                        maxLength = 200
                    )
                }

                Spacer(modifier = Modifier.height(AppDimens.padding20))


                CustomButton(
                    text = "Mark As Void",
                    bgColor = AppDarkBlue,
                    enabled = uiState.isSubmitEnabled,
                    onClick = {
                        viewModel.onSubmit()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = AppDimens.padding16,
                            start = AppDimens.padding100,
                            end = AppDimens.padding100
                        )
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
fun ReasonItemCard(
    reason: ReasonList,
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
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = reason.reasonName.orEmpty(),
            color = if (isSelected) Color.White else Color.Black,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
