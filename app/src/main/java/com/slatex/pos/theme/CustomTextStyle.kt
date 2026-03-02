package com.slatex.pos.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

object CustomTextStyle {
    private val fontFamily = FontFamily.SansSerif

    @Composable
    fun smallTextStyle(color: Color = Color.Black): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 11.sp,
            fontFamily = fontFamily
        )
    }
    @Composable
    fun smallBoldTextStyle(color: Color = Color.Black): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 11.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold
        )
    }

    @Composable
    fun mediumTextStyle(color: Color = Color.Black): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 16.sp,
            fontFamily = fontFamily
        )
    }
    @Composable
    fun mediumBoldTextStyle(color: Color = Color.Black): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 16.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold
        )
    }

    @Composable
    fun largeTextStyle(color: Color = Color.Black): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 18.sp,
            fontFamily = fontFamily
        )
    }
    @Composable
    fun largeBoldTextStyle(color: Color = Color.Black): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 18.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold
        )
    }

    @Composable
    fun buttonTextStyle(color: Color = Color.White): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 16.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold
        )
    }

    @Composable
    fun textButtonTextStyle(color: Color = Color.Black): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 16.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold
        )
    }

    @Composable
    fun tfHintTextStyle(color: Color = Hint): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 15.sp,
            fontFamily = fontFamily
        )
    }

    @Composable
    fun tfLabelTextStyle(color: Color = Color.Black): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 16.sp,
            fontFamily = fontFamily
        )
    }

    @Composable
    fun drawerHeaderTextStyle(color: Color = Color.White): TextStyle {
        return TextStyle(
            color = color,
            fontSize = 26.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Start
        )
    }


}