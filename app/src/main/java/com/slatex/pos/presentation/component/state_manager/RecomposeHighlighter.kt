package com.slatex.pos.presentation.component.state_manager

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import com.slatex.pos.core.utils.Logger

@Composable
fun RecomposeHighlighter(tag: String) {
    val count = remember { mutableIntStateOf(0) }
    SideEffect { count.intValue++ }

    LaunchedEffect(count.intValue) {
        Logger.d("Recompose", "$tag recomposed ${count.intValue} times")
    }
}
