package com.slatex.pos.domain.dto.print

enum class KotPrintType(val code: Int, val title: String) {
    NEW_ORDER(0, "NEW ORDER"),
    NEW_ITEM(1, "NEW ITEM"),
    VOID_ITEM(2, "VOID ITEM"),
    VOID_ORDER(3, "VOID ORDER"),
    RE_PRINT(4, "RE PRINT"),
    UPDATED_ITEM(5, "UPDATED ITEM");

    companion object {
        fun from(code: Int): KotPrintType =
            KotPrintType.entries.firstOrNull { it.code == code } ?: NEW_ORDER
    }
}
