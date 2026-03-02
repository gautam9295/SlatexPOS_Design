package com.slatex.pos.domain.data.payment

enum class PaymentType(val type: String) {
    Cash("Cash"),
    Elavon("Elavon"),

    Pax("Pax")
}

fun getPaymentType(
    currentMasterPaymentId: String,
    mPaymentDeviceModelId: String
): PaymentType {
    return when (currentMasterPaymentId) {
        "1" -> PaymentType.Cash
        "2" -> when (mPaymentDeviceModelId) {
            "1" -> PaymentType.Elavon
            "2" -> PaymentType.Pax
            else -> PaymentType.Pax
        }

        else -> PaymentType.Cash
    }
}