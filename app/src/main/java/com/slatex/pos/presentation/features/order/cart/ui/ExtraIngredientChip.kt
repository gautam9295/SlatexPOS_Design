package com.slatex.pos.presentation.features.order.cart.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.slatex.pos.R
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.domain.order.models.cart.ItemExtraModel
import com.slatex.pos.theme.AppDimens
import kotlin.compareTo
import kotlin.sequences.ifEmpty

@Composable
fun ExtraChip(
    item: ItemExtraModel,
    onRemove: (ItemExtraModel) -> Unit
) {

    Surface(
        shape = RoundedCornerShape(AppDimens.dialogCornerRadius),
        color = Color.LightGray
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = AppDimens.padding10,
                vertical = AppDimens.padding6
            )
        ) {
            Text(
                text = "${item.extraIngredientName.ifEmpty { item.extraIngredientParentName }} (${item.price.toPriceString()})",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(Modifier.width(AppDimens.padding6))

            // Quantity circle

            Badge(
                modifier = Modifier
                    .size(AppDimens.iconSize20),
                containerColor = Color.Black,
                contentColor = Color.White
            ) {
                Text(
                    text = item.extraQty.toString(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }


//            Spacer(Modifier.width(AppDimens.padding6))

            // Close button
//            Icon(
//                painter = painterResource(R.drawable.ic_close),
//                contentDescription = "Remove",
//                modifier = Modifier
//                    .size(AppDimens.iconSize16)
//                    .clickable { onRemove(item) }
//            )
        }
    }
}
