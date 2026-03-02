package com.slatex.pos.presentation.features.order.extra_ingredient.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.domain.dto.response.sync.BranchStepItem
import com.slatex.pos.domain.dto.response.sync.BranchStepPriceItem
import com.slatex.pos.domain.dto.response.sync.ItemSizeList
import com.slatex.pos.presentation.component.counter.CustomCounter
import com.slatex.pos.presentation.component.counter.CustomCounterEvent
import com.slatex.pos.theme.AppDarkBlue
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PrimaryLight

@Composable
fun ExtraIngItemForSize(
    modifier: Modifier = Modifier,
    item : ItemSizeList,
    onItemClick : (ItemSizeList) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = if(item.isSelected) AppDarkBlue else Color.White,
                shape = RoundedCornerShape(AppDimens.radius6)
            )
            .clickable {
                onItemClick(item)
            }
            .padding(AppDimens.padding10)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = item.name.toText(),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if(item.isSelected) Color.White else PrimaryLight
            )
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = item.price.toPriceString(),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if(item.isSelected) Color.White else PrimaryLight
            )
        )
    }
}

@Composable
fun ExtraIngItemForParentCategory(
    modifier: Modifier = Modifier,
    item : ParentItemUi,
    onItemClick : (BranchStepItem) -> Unit,
    onItemCountUpdate: (Int) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = if(item.item.isSelected) AppDarkBlue else Color.White,
                shape = RoundedCornerShape(AppDimens.radius6)
            )
            .clickable {
                onItemClick(item.item)
            }
            .padding(AppDimens.padding10)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = item.item.extraIngredientName.toText(),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if(item.item.isSelected) Color.White else PrimaryLight
            )
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = item.item.price.toPriceString(),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if(item.item.isSelected) Color.White else PrimaryLight
            )
        )
        if(item.item.isQuantityApplicable  == "1" && item.item.isSelected){
            CustomCounter(
                modifier = Modifier.align(Alignment.End),
                count = item.item.quantity.toText(),
                isRepeat = false,
                onCounterEvent = {
                    when(it){
                        CustomCounterEvent.Minus -> {
                            if(item.item.quantity > 1){
                                val newQuantity = item.item.quantity - 1
                                onItemCountUpdate(newQuantity)
                            }
                        }
                        CustomCounterEvent.Plus -> {
                            val newQuantity = item.item.quantity + 1
                            onItemCountUpdate(newQuantity)
                        }
                        CustomCounterEvent.Repeat -> {}
                    }

                }
            )
        }
    }
}

@Composable
fun ExtraIngItem(
    modifier: Modifier = Modifier,
    item : BranchStepPriceItem,
    onItemClick : (BranchStepPriceItem) -> Unit,
    onItemCountUpdate : (Int) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = if(item.isSelected) AppDarkBlue else Color.White,
                shape = RoundedCornerShape(AppDimens.radius6)
            )
            .clickable {
                onItemClick(item)
            }
            .padding(AppDimens.padding10)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = item.extraIngredientName.toText(),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if(item.isSelected) Color.White else PrimaryLight
            )
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = item.price.toPriceString(),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if(item.isSelected) Color.White else PrimaryLight
            )
        )
        if(item.isQuantityApplicable == "1" && item.isSelected){
            CustomCounter(
                modifier = Modifier.align(Alignment.End),
                count = item.quantity.toText(),
                isRepeat = false,
                onCounterEvent = {
                    when(it){
                        CustomCounterEvent.Minus -> {
                            if(item.quantity > 1){
                                val newQuantity = item.quantity - 1
                                onItemCountUpdate(newQuantity)
                            }
                        }
                        CustomCounterEvent.Plus -> {
                            val newQuantity = item.quantity + 1
                            onItemCountUpdate(newQuantity)
                        }
                        CustomCounterEvent.Repeat -> {}
                    }

                }
            )
        }
    }
}