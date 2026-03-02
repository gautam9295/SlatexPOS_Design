package com.slatex.pos.presentation.component.appbar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.slatex.pos.R
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.button.CustomIconButton
import com.slatex.pos.presentation.component.button.CustomOutlinedButton
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import kotlin.collections.isNotEmpty
@Composable
fun CommonAppBar(
    title: String,
    onBack: () -> Unit,
    actions: List<AppBarAction> = emptyList(),
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppDimens.padding24),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // 🔙 Back Button
        CustomIconButton(
            modifier = Modifier.size(AppDimens.iconSize40),
            icon = R.drawable.ic_back_arrow,
            iconSize = AppDimens.iconSize16,
            iconColor = Color.White,
            bgColor = AppDarkBlue,
            onClick = onBack
        )

        // 🏷️ Title
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .weight(1f)
                .padding(start = AppDimens.padding24)
        )

        // ⚡ Dynamic Action Buttons
        if (actions.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppDimens.padding12),
                verticalAlignment = Alignment.CenterVertically
            ) {
                actions.forEach { action ->
                    when (action) {

                        is AppBarAction.Filled -> {
                            CustomButton(
                                border = action.border,
                                horizontalPadding = AppDimens.padding16,
                                text = action.text,
                                bgColor = action.bgColor,
                                textColor = action.textColor,
                                onClick = action.onClick
                            )
                        }

                        is AppBarAction.Outlined -> {
                            CustomOutlinedButton(
                                modifier = modifier.background(action.bgColor),
                                borderColor = action.borderColor,
                                text = action.text,
                                onClick = action.onClick
                            )
                        }
                    }
                }
            }
        }
    }
}

sealed class AppBarAction {

    data class Filled(
        val text: String,
        val bgColor: Color,
        val border : BorderStroke? = null,
        val textColor: Color,
        val onClick: () -> Unit
    ) : AppBarAction()

    data class Outlined(
        val text: String,
        val bgColor: Color,
        val borderColor: Color,
        val textColor: Color,
        val onClick: () -> Unit
    ) : AppBarAction()
}