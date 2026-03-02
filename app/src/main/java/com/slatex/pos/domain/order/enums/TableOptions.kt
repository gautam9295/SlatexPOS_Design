package com.slatex.pos.domain.order.enums

enum class TableOptions(val type: Int) {
    ALL(1),
    VACANT(2),
    HOLD(3),
    MERGED(4),
    OCCUPIED(5);

    companion object {
        fun from(value: Int): TableOptions? = TableOptions.entries.find { it.type == value }
    }
}