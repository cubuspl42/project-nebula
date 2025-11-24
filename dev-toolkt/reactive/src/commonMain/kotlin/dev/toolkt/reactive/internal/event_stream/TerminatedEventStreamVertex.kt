package dev.toolkt.reactive.internal.event_stream

class TerminatedEventStreamVertex<EventT> : EventStreamVertex<EventT> {
    override val ongoingEmission: Nothing?
        get() = null
}
