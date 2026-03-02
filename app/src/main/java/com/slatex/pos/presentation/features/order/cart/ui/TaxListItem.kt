package com.slatex.pos.presentation.features.order.cart.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.slatex.pos.R
import com.slatex.pos.core.utils.Constants
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import com.slatex.pos.presentation.component.RoundCheckboxWithText
import com.slatex.pos.theme.AppDimens

@Composable
fun TaxListItem(
    model: TaxDetails,
    onCheckChanged : (TaxDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(vertical = AppDimens.padding6),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppDimens.padding6)
    ) {

        RoundCheckboxWithText(
            text = model.displayName.toText() + "(${model.taxPercent.toText()}%)",
            textColor = Color.White,
            checkedIcon = R.drawable.ic_checked_white,
            unCheckedIcon = R.drawable.ic_uncheck_white,
            tintColor = Color.White,
            checked = model.isTaxEnabled,
            onCheckedChange = {
                onCheckChanged(model)
            },
            modifier = Modifier.weight(
                if (!model.isTaxEnabled) {
                    1f
                } else {
                    Constants.NAME_WEIGHT
                }
            )
        )

        if (model.isTaxEnabled) {

            Text(
                modifier = Modifier.weight(Constants.PRICE_WEIGHT),
                text = model.totalAmountAfterTax.toPriceString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End
                ),
            )
        }
    }
}

