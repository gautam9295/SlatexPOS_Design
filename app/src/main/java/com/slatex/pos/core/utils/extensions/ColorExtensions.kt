package com.slatex.pos.core.utils.extensions

import androidx.compose.ui.graphics.Color
import com.slatex.pos.theme.AppBgWhite
import android.graphics.Color as AndroidColor

fun String?.toComposeColor(default: Color = AppBgWhite): Color {
    return if (!this.isNullOrEmpty()) {
        try {
            Color(AndroidColor.parseColor(this))
        } catch (e: IllegalArgumentException) {
            default
        }
    } else {
        default
    }
}
