package com.slatex.pos.presentation.component.bottomsheet

enum class TimeCardState {
    Init,       // default
    CheckInOptions,     // show Check In button
    CheckOutOptions,    // show check out option
    BreakOptions,       // show Start Break / Check Out
    BreakEndOptions,    // when user is on break -> show Stop Break / Check Out
   /*---------------------------------------------------------------------------*/
    CheckInSuccess,     // success card after check-in (user must tap X to dismiss)
    BreakStartSuccess,  // success card after starting break
    BreakEndSuccess,    // success card after ending break
    CheckOutSuccess     // success card after checkout
}