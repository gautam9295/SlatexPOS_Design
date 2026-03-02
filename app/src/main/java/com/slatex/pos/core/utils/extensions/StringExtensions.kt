package com.slatex.pos.core.utils.extensions


import androidx.core.util.PatternsCompat
import java.util.regex.Pattern

fun String.isValidEmail(): Boolean {
    return Pattern.matches(PatternsCompat.EMAIL_ADDRESS.pattern(), this)
}

fun String?.nullSafe(defaultValue: String = ""): String {
    return this ?: defaultValue
}

fun String?.toText(defaultValue: String = ""): String {
    return if (this.isNullOrEmpty()) defaultValue else this.trim()
}

fun String?.toBoolean(): Boolean {
    return if (this.isNullOrEmpty()) false
    else this.toText() == "1" || this.toText() == "true"
}

fun String?.toIntNumber(): Int {
    return if (this.isNullOrEmpty()) 0 else this.toInt()
}

fun String?.toLongNumber(): Long {
    return if (this.isNullOrEmpty()) 0L else this.toLong()
}

fun String?.toDoubleNumber(): Double {
    return if (this.isNullOrEmpty()) 0.0 else this.toDouble()
}
