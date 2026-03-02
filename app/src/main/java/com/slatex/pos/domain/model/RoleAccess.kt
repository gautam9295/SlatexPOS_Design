package com.slatex.pos.domain.model

enum class RoleAccess(val id: Int) {
    CreateOrder(10),
    ModifyOrder(11),
    ReprintKot(13),
    VoidItem(15),
    VoidOrderRole(16),
    ComplimentaryItem(17),
    ComplimentaryOrder(18),
    ApplyDiscountsItem(19),
    ApplyDiscountsOrder(20),
    ModifyGratuity(23),
    RemoveGratuity(24),
    ReprintInvoice(27),
    ModifyDiscount(28),
    OrderRefund(29),
    BranchSummary(39),
    SplitbySeat(41),
    PrintInvoiceBeforePayment(42), // not used
    CashIn(43),
    TestOrderModeEnableDisable(44),
    QuickOrder(45),
    RemoveTaxes(46),
    CashOut(48),
    CashDrop(49),
    AllowWithoutClockin(50),
    AllowWithoutBreakIn(51),
    OrderDelete(119),
    SplitbyItem(120),
    SplitEvenly(121),
    ModifyPackaging(122),
    RemovePackaging(123),
    ModifyDelivery(125),
    RemoveDelivery(126),

    ORDER_PLACED(1),
    ORDER_PARTIALLY_PAID(2),
    ORDER_COMPLETED(3),
    ORDER_VOID(4),
    ORDER_REFUNDED (5),
    ORDER_COMPLIMENTARY(6),
    RolePayment(128);


    companion object {
        fun fromId(id: Int): RoleAccess? = entries.firstOrNull { it.id == id }
    }
}

