package dev.toolkt.reactive.test_utils.event_stream

import dev.toolkt.platform.PlatformWeakReference
import dev.toolkt.reactive.EventStream
import dev.toolkt.reactive.test_utils.JsGarbageCollectorUtils.awaitCollection

internal object JsEventStreamTestUtils {
    suspend fun <EventT> ensureCollectible(
        buildEventStream: () -> EventStream<EventT>,
    ) {
        val (subjectEventStreamWeakRef, subjectVertexWeakRef) = run {
            val subjectEventStream = buildEventStream()

            Pair(
                PlatformWeakReference(subjectEventStream), PlatformWeakReference(subjectEventStream.vertex)
            )
        }

        subjectEventStreamWeakRef.awaitCollection()

        subjectVertexWeakRef.awaitCollection()
    }
}
