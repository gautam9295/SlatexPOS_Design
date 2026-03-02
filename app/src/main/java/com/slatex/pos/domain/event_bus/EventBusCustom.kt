package com.slatex.pos.domain.event_bus

import com.slatex.pos.domain.event_bus.EventBusCustom.bus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * [EventBusCustom] is a pipeline that receives events. It triggers
 * subscriptions if any posted event subscribed the posted event's tag.
 * It can be used in different scopes, developer can pass desired
 * scope in [EventBusCustom.subscribe] method.
 *
 *      // Subscribing an event
 *      override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
 *           super.onViewCreated(view, savedInstanceState)
 *           EventBus.subscribe<DataEvent>(
 *               scope = CoroutineScope(Dispatchers.IO),
 *               tag = EventType.TAG_DATA
 *           ){
 *               data = it.data
 *            }
 *
 *      ...
 *
 *      // Posting an event
 *      override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
 *           super.onViewCreated(view, savedInstanceState)
 *           EventBus.post(event = DataEvent(str), tag = EventType.TAG_DATA)
 *
 *      ...
 *
 * Look for [DataEvent][DataEvent] for passed event in the example above.
 *
 *
 * Created by Sagar on 29.02.2024.
 */
object EventBusCustom {


    private val _bus = MutableSharedFlow<Pair<String, BaseEvent>>()
    val bus = _bus.asSharedFlow()

    // scope to use for data emitting.
    private val ioScope = CoroutineScope(Dispatchers.IO)


    /**
     * Sends data to shared flow which named [bus]. Bus contains
     * a pair of [tag] and [event] data.
     *
     * @param tag event's id
     * @param event the event to send
     */
    fun post(tag: String, event: BaseEvent) {
        val value = Pair(tag, event)
        ioScope.launch {
            _bus.emit(value)
        }
    }

    /**
     * Subscribes the event tagged by passed [tag]. Uses default coroutine
     * scope if any [scope] not passed. Invokes higher order function
     * if tagged event triggered and its type compromises with triggered event.
     *
     * @param scope defines the scope that [action] will launch
     * @param tag event's tag to filter with other events
     * @param action higher order function to be invoked if event triggered
     */
    inline fun <reified T : BaseEvent> subscribe(
        scope: CoroutineScope = CoroutineScope(Dispatchers.Default),
        tag: String,
        crossinline action: (T) -> Unit
    ) {
        scope.launch {
            bus.collectLatest {
                if (tag == it.first && it.second is T)
                    action(it.second as T)
            }

        }
    }
}
