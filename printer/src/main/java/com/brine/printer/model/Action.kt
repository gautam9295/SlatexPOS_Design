package com.brine.printer.model

import com.brine.printer.model.ticket.TicketData

sealed class Action {
    class Connect(val timeout: Int? = null) : Action()
    class Print(val ticketData: TicketData?, val timeout: Int? = null) : Action()
    object Disconnect : Action()

    override fun toString(): String {
        return "${this.javaClass.simpleName} Action"
    }
}
