package com.slatex.pos.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens

@Composable
fun MultiSelectSegmentedSwitch(
    optionsList: List<String>,
    selectedIndexes: Set<Int>,
    onOptionSelected: (Set<Int>) -> Unit
) {
    Row(
        modifier = Modifier
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(AppDimens.radius8),
                clip = false // ⭐ shadow outside
            )
            .clip(RoundedCornerShape(AppDimens.radius8)) // ⭐ clip content
            .background(Color.White)
    ) {
        optionsList.forEachIndexed { index, text ->
            val isSelected = selectedIndexes.contains(index)

            Box(
                modifier = Modifier
                    .background(
                        color = if (isSelected) AppDarkBlue else Color.White,
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val updatedSelection = selectedIndexes.toMutableSet()
                        if (isSelected) {
                            updatedSelection.remove(index)
                        } else {
                            updatedSelection.add(index)
                        }
                        onOptionSelected(updatedSelection)
                    }
                    .padding(
                        horizontal = AppDimens.padding24,
                        vertical = AppDimens.padding10
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    color = if (isSelected) Color.White else Color.Black,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
