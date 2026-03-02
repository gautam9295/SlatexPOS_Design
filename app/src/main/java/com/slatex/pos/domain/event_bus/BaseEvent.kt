package com.slatex.pos.domain.event_bus

/**
 * It actually has no functionality. Just limits
 * developer to not create a bad formatted event.
 * Developer cannot use the event bus without
 * creating an event object inherits from [BaseEvent]
 * class.
 *
 * Created by Sagar on 29.02.2024.
*/
abstract class BaseEvent
