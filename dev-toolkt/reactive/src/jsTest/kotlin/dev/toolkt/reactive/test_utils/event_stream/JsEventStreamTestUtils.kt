package dev.toolkt.reactive.test_utils.event_stream

import dev.toolkt.reactive.EventStream

internal object JsEventStreamTestUtils {
    fun <EventT> ensureCollectible(
        buildEventStream: () -> EventStream<EventT>,
    ) {

    }
}
