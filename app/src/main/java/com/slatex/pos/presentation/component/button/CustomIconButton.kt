package com.slatex.pos.presentation.component.button

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slatex.pos.R
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PinButtonColour
import com.slatex.pos.theme.PrimaryLight
import com.slatex.pos.theme.SlatexPosTheme

@Composable
fun CustomIconButton(
    modifier: Modifier = Modifier,
    icon: Int,
    bgColor: Color = PrimaryLight,
    iconColor: Color = Color.White,
    iconSize: Dp = AppDimens.iconSize24,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .background(bgColor,RoundedCornerShape(AppDimens.radius8))
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = "",
            tint = iconColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Preview
@Composable
fun CustomIconButtonPreview() {
    SlatexPosTheme {
        CustomIconButton(
            icon = R.drawable.ic_checkout_img,
                modifier = Modifier
                        .size(40.dp)
                        .background(PinButtonColour, CircleShape)

        ) {

        }
    }
}
