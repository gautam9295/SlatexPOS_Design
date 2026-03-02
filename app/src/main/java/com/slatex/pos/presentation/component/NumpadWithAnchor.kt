package com.slatex.pos.presentation.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.slatex.pos.presentation.component.popup.AnchoredPopup
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AppRed
import com.slatex.pos.theme.CheckInButtonColor
import com.slatex.pos.theme.PrimaryLight

@Composable
fun NumpadWithAnchor(
    modifier: Modifier = Modifier,
    showPopup: Boolean,
    anchor: @Composable ((onAnchorPlaced: (LayoutCoordinates) -> Unit) -> Unit),
    defaultValue: String = "",
    isDouble: Boolean = true,
    livePreview: Boolean = false,
    maxLength: Int = Int.MAX_VALUE,
    onDone: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AnchoredPopup(
        modifier = modifier,
        showPopup = showPopup,
        onDismiss = onDismiss,
        anchor = anchor
    ) {
        NumpadView(
            isDouble = isDouble,
            defaultValue = defaultValue,
            livePreview = livePreview,
            maxLength = maxLength,
            onDone = onDone
        )
    }
}

@Composable
fun NumpadView(
    isDouble: Boolean,
    defaultValue: String = "",
    livePreview: Boolean = false,
    maxLength: Int = Int.MAX_VALUE,
    onDone: (String, Boolean) -> Unit
) {

    var rawDigits by remember { mutableStateOf("") }

    /* ---- initialize from defaultValue ---- */
//    LaunchedEffect(Unit) {
//        if (defaultValue.isNotEmpty()) {
//            val digits = defaultValue.filter(Char::isDigit)
//            if (digits.toIntOrNull() != 0) {
//                rawDigits = digits
//            }
//        }
//    }
    LaunchedEffect(defaultValue) {
        if (/*!livePreview &&*/ defaultValue.isNotEmpty()) {
            rawDigits =
                if (isDouble) {
                    // Convert decimal string → minor units (2 decimal places)
                    val value = defaultValue.toBigDecimalOrNull()
                    value
                        ?.movePointRight(2)
                        ?.toBigInteger()
                        ?.toString()
                        ?.trimStart('0')
                        .orEmpty()
                } else {
                    defaultValue.filter(Char::isDigit)
                        .trimStart('0')
                }
        }
    }


    /* ---- derived display value ---- */
    val displayValue by remember {
        derivedStateOf {
            if (isDouble) formatDecimal(rawDigits) else rawDigits
        }
    }

    /* ---- centralized update ---- */
    fun updateDigits(newValue: String) {
        rawDigits = newValue
        if (!livePreview) {
            onDone(displayValue, false)
        }
    }

    fun addDigit(digit: Int) {
        val digitChar = digit.toString()

        if (!isDouble) {
            if (rawDigits.length >= maxLength) return

            if (rawDigits == "0") {
                if (digit == 0) return
                updateDigits(digitChar)
                return
            }

            if (rawDigits.isEmpty() && digit == 0) return
        } else {
            // maxLength applies only to integer part
            val intLen = (rawDigits.length - 2).coerceAtLeast(0)
            if (intLen >= maxLength) return

            if (rawDigits.all { it == '0' } && digit == 0) return
        }

        updateDigits(rawDigits + digitChar)
    }

    fun deleteLast() {
        if (rawDigits.isNotEmpty()) {
            updateDigits(rawDigits.dropLast(1))
        }
    }

    val rows = remember {
        listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("⌫", "0", "✔")
        )
    }

    Surface(
        modifier = Modifier.width(220.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = AppDimens.elevation8
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            if (livePreview) {
                Box(
                    modifier = Modifier
                        .height(56.dp)
                        .fillMaxWidth()
                        .border(1.dp, PrimaryLight, RoundedCornerShape(AppDimens.radius8))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = displayValue,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = PrimaryLight,
                            textAlign = TextAlign.End,
                            fontFeatureSettings = "tnum" // calculator-style digits
                        )
                    )
                }
            }

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { label ->
                        NumpadButtons(
                            modifier = Modifier.weight(1f),
                            text = label,
                            bgColor = when (label) {
                                "⌫" -> AppRed
                                "✔" -> CheckInButtonColor
                                else -> PrimaryLight
                            },
                            onClick = {
                                when (label) {
                                    "⌫" -> deleteLast()
                                    "✔" -> onDone(displayValue, true)
                                    else -> addDigit(label.toInt())
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NumpadButtons(
    modifier: Modifier = Modifier,
    text: String,
    bgColor: Color = PrimaryLight,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor
        ),
        onClick = onClick
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

private fun formatDecimal(raw: String): String {
    return when {
        raw.isEmpty() -> "0.00"
        raw.length == 1 -> "0.0$raw"
        raw.length == 2 -> "0.$raw"
        else -> {
            val intPart = raw.dropLast(2)
            val decPart = raw.takeLast(2)
            "$intPart.$decPart"
        }
    }
}
