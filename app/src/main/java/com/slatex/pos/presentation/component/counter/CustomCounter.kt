package com.slatex.pos.presentation.component.counter

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.slatex.pos.R
import com.slatex.pos.domain.order.enums.ChargesType
import com.slatex.pos.presentation.features.order.cart.ui.ChargesEvent
import com.slatex.pos.theme.AppDimens


@Composable
fun CustomCounter(
    modifier: Modifier = Modifier,
    count: String,
    isRepeat: Boolean,
    onCounterEvent: (CustomCounterEvent) -> Unit,
) {
    Row(
        modifier = modifier
            .padding(AppDimens.padding3)
            .wrapContentHeight()
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(AppDimens.radius8)
            )
            .clip(RoundedCornerShape(AppDimens.radius8)),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // LEFT BUTTON
        CounterIconButton(
            icon = R.drawable.ic_minus,
            onClick = {
                onCounterEvent(CustomCounterEvent.Minus)
            },
            backgroundColor = Color.LightGray
        )

        Text(
            modifier = Modifier
                .size(AppDimens.iconSize24)
                .background(Color.White),
            text = count,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = Color.Black
            ),
        )


        // RIGHT BUTTON
        CounterIconButton(
            icon = if (isRepeat) R.drawable.ic_repeat else R.drawable.ic_add,
            onClick = {
                if (isRepeat) onCounterEvent(CustomCounterEvent.Repeat) else onCounterEvent(
                    CustomCounterEvent.Plus
                )
            },
            backgroundColor = Color.LightGray
        )
    }
}


@Composable
private fun CounterIconButton(
    icon: Int,
    onClick: () -> Unit,
    backgroundColor: Color
) {
    Box(
        modifier = Modifier
            .size(AppDimens.iconSize24)
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.size(AppDimens.iconSize16)
        )
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CustomCounterPreview(modifier: Modifier = Modifier) {

    CustomCounter(
        count = "1",
        isRepeat = false,
        onCounterEvent = {}
    )
}

sealed interface CustomCounterEvent {
    data object Minus : CustomCounterEvent
    data object Plus : CustomCounterEvent
    data object Repeat : CustomCounterEvent
}