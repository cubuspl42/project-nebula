package dev.toolkt.reactive

import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.cell.operated_vertices.HeldCellVertex
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.TerminatedEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.operated_vertices.FilteredEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.operated_vertices.MappedEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.operated_vertices.SingleEventStreamVertex

abstract class EventStream<out EventT> {
    internal object Never : EventStream<Nothing>() {
        override val vertex: EventStreamVertex<Nothing> = TerminatedEventStreamVertex()
    }

    internal class Ordinary<EventT>(
        override val vertex: EventStreamVertex<EventT>,
    ) : EventStream<EventT>()

    sealed interface Notification<out EventT>

    sealed interface EmissionNotification<out EventT> : Notification<EventT> {
        companion object {
            fun <EventT : Any> of(
                emittedEvent: EventT,
                isTerminal: Boolean,
            ): EmissionNotification<EventT> = when {
                isTerminal -> TerminalEmissionNotification(
                    emittedTerminalEvent = emittedEvent,
                )

                else -> IntermediateEmissionNotification(
                    emittedEvent = emittedEvent,
                )
            }
        }

        val emittedEvent: EventT
    }

    sealed interface TerminationNotification<out EventT> : Notification<EventT> {
        companion object {
            fun <EventT : Any> of(
                emittedEvent: EventT?,
            ): TerminationNotification<EventT> = when {
                emittedEvent != null -> TerminalEmissionNotification(
                    emittedEvent,
                )

                else -> IsolatedTerminationNotification
            }
        }
    }

    data class IntermediateEmissionNotification<out EventT>(
        override val emittedEvent: EventT,
    ) : EmissionNotification<EventT>

    data class TerminalEmissionNotification<out EventT>(
        val emittedTerminalEvent: EventT,
    ) : EmissionNotification<EventT>, TerminationNotification<EventT> {
        override val emittedEvent: EventT
            get() = emittedTerminalEvent
    }

    data object IsolatedTerminationNotification : TerminationNotification<Nothing>

    interface Subscriber<EventT> {
        fun handleNotification(
            notification: Notification<EventT>,
        )
    }

    interface BasicSubscriber<EventT> {
        fun handleEmission(
            emittedEvent: EventT,
        )

        fun handleTermination()
    }

    /**
     * A subscription to an event stream.
     */
    interface Subscription {
        /**
         * Cancel the subscription.
         *
         * This method must be called from outside the reactive system.
         */
        fun cancel()
    }

    companion object {
        fun <EventT, ResultT> looped(
            block: (EventStream<EventT>) -> Pair<ResultT, EventStream<EventT>>,
        ): ResultT = TODO()

        fun <EventT> merge2(
            eventStream1: EventStream<EventT>,
            eventStream2: EventStream<EventT>,
        ): EventStream<EventT> = TODO()

        fun <EventT> merge3(
            eventStream1: EventStream<EventT>,
            eventStream2: EventStream<EventT>,
            eventStream3: EventStream<EventT>,
        ): EventStream<EventT> = TODO()
    }

    abstract val vertex: EventStreamVertex<EventT>
}

/**
 * Subscribe to this event stream.
 *
 * This method must be called from outside the reactive system.
 */
fun <EventT> EventStream<EventT>.subscribe(
    handle: (EventT) -> Unit,
): EventStream.Subscription? = subscribe(
    object : EventStream.BasicSubscriber<EventT> {
        override fun handleEmission(
            emittedEvent: EventT,
        ) {
            handle(emittedEvent)
        }

        override fun handleTermination() {
        }
    },
)

fun <EventT> EventStream<EventT>.subscribe(
    subscriber: EventStream.Subscriber<EventT>,
): EventStream.Subscription? = TODO()

fun <EventT> EventStream<EventT>.subscribe(
    observer: EventStream.BasicSubscriber<EventT>,
): EventStream.Subscription? = subscribe(
    subscriber = object : EventStream.Subscriber<EventT> {
        override fun handleNotification(
            notification: EventStream.Notification<EventT>,
        ) {
            (notification as? EventStream.EmissionNotification)?.let {
                observer.handleEmission(
                    emittedEvent = it.emittedEvent,
                )
            }

            (notification as? EventStream.TerminationNotification)?.let {
                observer.handleTermination()
            }
        }
    },
)

fun <EventT, TransformedEventT> EventStream<EventT>.map(
    transform: (EventT) -> TransformedEventT,
): EventStream<TransformedEventT> = EventStream.Ordinary(
    vertex = when (val sourceVertex = this.vertex) {
        is LiveEventStreamVertex -> MappedEventStreamVertex(
            sourceVertex = sourceVertex,
            transform = transform,
        )

        is TerminatedEventStreamVertex -> TerminatedEventStreamVertex()
    },
)

fun <EventT, TransformedEventT : Any> EventStream<EventT>.mapNotNull(
    transform: (EventT) -> TransformedEventT?,
): EventStream<TransformedEventT> = TODO()

fun <EventT, TransformedEventT> EventStream<EventT>.mapAt(
    transform: context(MomentContext) (EventT) -> TransformedEventT,
): EventStream<TransformedEventT> = TODO()

fun <EventT, TransformedEventT : Any> EventStream<EventT>.mapNotNullAt(
    transform: context(MomentContext) (EventT) -> TransformedEventT?,
): EventStream<TransformedEventT> = TODO()

fun <EventT> EventStream<EventT>.filter(
    predicate: (EventT) -> Boolean,
): EventStream<EventT> = EventStream.Ordinary(
    vertex = when (val sourceVertex = this.vertex) {
        is LiveEventStreamVertex -> FilteredEventStreamVertex(
            sourceVertex = sourceVertex,
            predicate = predicate,
        )

        is TerminatedEventStreamVertex -> TerminatedEventStreamVertex()
    },
)

fun <EventT> EventStream<EventT>.filterAt(
    predicate: context(MomentContext) (EventT) -> Boolean,
): EventStream<EventT> = TODO()

context(momentContext: MomentContext) fun <EventT> EventStream<EventT>.single(): EventStream<EventT> =
    EventStream.Ordinary(
        vertex = when (val sourceVertex = this.vertex) {
            is LiveEventStreamVertex -> SingleEventStreamVertex(
                propagationContext = momentContext.propagationContext,
                sourceVertex = sourceVertex,
            )

            is TerminatedEventStreamVertex -> TerminatedEventStreamVertex()
        }
    )

context(momentContext: MomentContext) fun <EventT> EventStream<EventT>.take(
    count: Int,
): EventStream<EventT> = TODO()

context(momentContext: MomentContext) fun <EventT> EventStream<EventT>.hold(
    initialValue: EventT,
): Cell<EventT> = Cell.Ordinary(
    vertex = when (val sourceVertex = this.vertex) {
        is LiveEventStreamVertex -> HeldCellVertex(
            propagationContext = momentContext.propagationContext,
            sourceVertex = sourceVertex,
            initialValue = initialValue,
        )

        is TerminatedEventStreamVertex -> PureCellVertex(
            value = initialValue,
        )
    }
)

context(momentContext: MomentContext) fun <EventT, AccT> EventStream<EventT>.accumulate(
    initialAccValue: AccT,
    transform: (accValue: AccT, newEvent: EventT) -> AccT,
): Cell<AccT> = EventStream.looped<AccT, Cell<AccT>> { loopedNewAccValues ->
    val accCell = Cell.define(
        initialValue = initialAccValue,
        newValues = loopedNewAccValues,
    )

    val newAccValues = this@accumulate.mapAt { newEvent ->
        transform(
            accCell.sample(),
            newEvent,
        )
    }

    Pair(
        accCell,
        newAccValues,
    )
}
