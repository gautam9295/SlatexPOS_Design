package com.slatex.pos.core.utils.extensions


fun Double?.toPriceString(): String {
    val currencySymbol = getCurrencySymbol()
    val price = this ?: 0.00
    return "$currencySymbol${price.roundOffString()}"
}
fun String.toPriceDouble(): Double {
    val currencySymbol = getCurrencySymbol()
    return this
        .replace(currencySymbol, "")
        .trim()
        .toDoubleOrNull() ?: 0.0
}
