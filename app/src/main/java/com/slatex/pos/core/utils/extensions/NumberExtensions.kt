package com.slatex.pos.core.utils.extensions

import java.math.BigDecimal
import java.math.RoundingMode


fun Int?.nullSafe(defaultValue: Int = 0): Int = this ?: defaultValue
fun Float?.nullSafe(defaultValue: Float = 0.0f): Float = this ?: defaultValue
fun Long?.nullSafe(defaultValue: Long = 0L): Long = this ?: defaultValue
fun Double?.nullSafe(defaultValue: Double = 0.0): Double = this ?: defaultValue
fun Boolean?.nullSafe(defaultValue: Boolean = false): Boolean = this ?: defaultValue

fun Int?.toBoolean(): Boolean = (this ?: 0) == 1
fun Boolean?.toBoolean(): Boolean = this ?: false

fun Int?.toText(defaultValue: String = "0"): String {
    return if (this?.toString().isNullOrEmpty() || this == 0) defaultValue
    else this.toString()
}

fun Long?.toText(): String = this?.toString() ?: "0"
fun Long?.toLongNumber(): Long = this ?: 0L
fun Double?.toText(): String = this?.toString() ?: "0.0"

fun Double.roundOff(type: Int = 0): Double {
    val bd = BigDecimal(this.toString())

    val rounded = when (type) {
        0 -> bd.setScale(2, RoundingMode.HALF_UP)
        1 -> bd.setScale(2, RoundingMode.CEILING)
        2 -> bd.setScale(2, RoundingMode.FLOOR)
        else -> BigDecimal.ZERO
    }

    return rounded.toDouble()
}

fun Double.roundOffString(type: Int = 0): String {
    if (this.isNaN() || this.isInfinite()) return "0.00"
    val bd = BigDecimal(this.toString())

    val rounded = when (type) {
        0 -> bd.setScale(2, RoundingMode.HALF_UP)
        1 -> bd.setScale(2, RoundingMode.CEILING)
        2 -> bd.setScale(2, RoundingMode.FLOOR)
        else -> BigDecimal.ZERO
    }

    return rounded.toPlainString()
}

fun Double.toRoundOff3(): String {
    return String.format("%.3f", this)
}
