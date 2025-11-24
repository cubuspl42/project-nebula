package dev.toolkt.reactive.internal.event_stream

import kotlin.jvm.JvmInline

sealed interface EventStreamVertex<out EventT> {
    @JvmInline
    value class Emission<out EventT>(
        val emittedEvent: EventT,
    ) {
        fun <TransformedEventT> map(
            transform: (EventT) -> TransformedEventT,
        ): Emission<TransformedEventT> = Emission(
            emittedEvent = transform(emittedEvent),
        )
    }

    val ongoingEmission: Emission<EventT>?
}
