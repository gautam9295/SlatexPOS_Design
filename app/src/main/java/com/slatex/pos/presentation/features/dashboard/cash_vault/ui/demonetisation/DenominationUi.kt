package com.slatex.pos.presentation.features.dashboard.cash_vault.ui.demonetisation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.slatex.pos.R
import com.slatex.pos.core.utils.extensions.roundOffString
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.presentation.component.NumpadWithAnchor
import com.slatex.pos.presentation.component.textfield.DummyTextField
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import kotlinx.coroutines.flow.distinctUntilChanged


@Composable
fun DenominationCard(
    value: Double,
    quantity: Int,
    isSelected: Boolean,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onNumpadResult: (String) -> Unit,
    onCardClick: () -> Unit
) {
    var showPopup by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier,
        shape = RoundedCornerShape(AppDimens.radius12),
        elevation = CardDefaults.cardElevation(AppDimens.elevation2),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                AppDarkBlue
            else
                Color.White
        )

    ) {
        Column(
            modifier = Modifier
                .heightIn(min = AppDimens.denominationCardHeight)
                .clickable { onCardClick() },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppDimens.padding12),
                text = value.roundOffString(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else Color.Black
                )
            )

            // 🔥 SHOW COUNTER ONLY WHEN SELECTED
            AnimatedVisibility(visible = isSelected) {
                ConstraintLayout(
                    modifier = Modifier
                        .padding(AppDimens.padding6)
                        .fillMaxWidth()
                        .background(
                            color = Color.LightGray,
                            shape = RoundedCornerShape(AppDimens.radius12)
                        )
                ) {
                    val (decrease, qty, increase) = createRefs()

                    IconButton(
                        onClick = onDecrease,
                        modifier = Modifier
                            .size(AppDimens.iconSize40)
                            .constrainAs(decrease) {
                                start.linkTo(parent.start)
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                                width = Dimension.fillToConstraints
                                end.linkTo(qty.start)
                            }
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_minus),
                            contentDescription = null,
                            modifier = Modifier.size(AppDimens.iconSize16)
                        )
                    }

                    NumpadWithAnchor(
                        modifier = Modifier.constrainAs(qty) {
                            start.linkTo(decrease.end)
                            end.linkTo(increase.start)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            width = Dimension.fillToConstraints
                            height = Dimension.fillToConstraints
                        },
                        showPopup = showPopup,
                        livePreview = true,
                        isDouble = false,
                        maxLength = 3,
                        anchor = { onPlaced ->
                            DummyTextField(
                                modifier = Modifier
                                    .onGloballyPositioned(onPlaced)
                                    .padding(vertical = 1.dp)
                                    .background(Color.White)
                                    .wrapContentHeight(Alignment.CenterVertically)
                                    .clickable {
                                        showPopup = !showPopup
                                    },
                                text = quantity.toText()
                            )
                        },
                        defaultValue = quantity.toText(),
                        onDone = { value, _ ->
                            showPopup = !showPopup
                            onNumpadResult(value)
                        },
                        onDismiss = { showPopup = !showPopup }
                    )


                    IconButton(
                        onClick = onIncrease,
                        modifier = Modifier
                            .size(AppDimens.iconSize40)
                            .constrainAs(increase) {
                                start.linkTo(qty.end)
                                end.linkTo(parent.end)
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                                width = Dimension.fillToConstraints
                            }
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_add),
                            contentDescription = null,
                            modifier = Modifier.size(AppDimens.iconSize16)
                        )
                    }
                }
            }

        }
    }
}

@Composable
fun DemonetisationGrid(
    modifier: Modifier = Modifier,
    state: DemonetisationState,
    columns: Int = 3,
    onValueChanged: (Double) -> Unit
) {
    LaunchedEffect(state) {
//        onValueChanged(state.items, state.totalAmount())
        snapshotFlow { state.totalAmount() }
            .distinctUntilChanged()
            .collect { total ->
                onValueChanged(total)
            }
    }
    Box(
        modifier = modifier
            .clipToBounds()
            .background(
                color = AppBgWhite,
                shape = RoundedCornerShape(AppDimens.radius12)
            ),
        contentAlignment = Alignment.Center
    ) {
        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize(),
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(AppDimens.padding12),
            verticalArrangement = Arrangement.spacedBy(AppDimens.padding12),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding12)
        ) {
            itemsIndexed(state.items) { index, item ->
                DenominationCard(
                    value = item.value,
                    quantity = item.quantity,
                    isSelected = item.isSelected,
                    onIncrease = { state.increase(index) },
                    onDecrease = { state.decrease(index) },
                    onNumpadResult = {
                        val value = it.toIntOrNull() ?: 1
                        if (value >= 1) {
                            state.update(index, value)
                        }
                    },
                    onCardClick = {
                        state.toggleSelection(index)
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DenominationCardPreview() {
    DenominationCard(
        value = 100.0,
        quantity = 5,
        isSelected = false,
        onIncrease = {},
        onDecrease = {},
        onNumpadResult = {},
        onCardClick = {}
    )

}