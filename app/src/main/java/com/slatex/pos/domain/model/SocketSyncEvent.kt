package com.slatex.pos.domain.model

enum class SocketSyncEvent(val id: Int) {
    BRANCH_SETTING(1),
    TERMINAL(2),
    CUSTOMER_PROFILE(3),
    EMPLOYEE(4),
    TIMECARD_EMPLOYEE(5),
    MENU(6),
    CATEGORY(7),
    ITEM_AND_MODIFIERS(8),
    PRINTER(9),
    KOT_SETTING(10),
    INVOICE_SETTING(11),
    INTEGRATION(12),
    TAX(13),
    GRATUITY(14),
    TIPS(15),
    TABLE(16),
    FLOOR(17),
    ROLE_AND_ACCESS(18),
    PROMOTIONAL(19),
    ORDER_MODE(20);

    companion object {
        fun fromId(id: Int): SocketSyncEvent? = values().find { it.id == id }
    }
}
