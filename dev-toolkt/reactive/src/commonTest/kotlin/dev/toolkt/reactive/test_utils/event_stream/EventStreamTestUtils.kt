package dev.toolkt.reactive.test_utils.event_stream

import dev.toolkt.reactive.EventStream
import dev.toolkt.reactive.MomentContext
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex.Emission
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex.BasicSubscriber
import dev.toolkt.reactive.internal.event_stream.TerminatedEventStreamVertex
import dev.toolkt.reactive.test_utils.TestInputStimulation
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

internal object EventStreamTestUtils {
    fun <EventT> createInputEventStream(): TestInputEventStream<EventT> = TestInputEventStream()

    /**
     * Spawn a stateful event stream, not expecting it to emit during spawn.
     */
    fun <EventT> spawnStatefulEventStream(
        inputStimulation: TestInputStimulation? = null,
        spawn: context(MomentContext) () -> EventStream<EventT>,
    ): EventStream<EventT> = Transactions.execute { propagationContext ->
        val subjectEventStream = with(
            MomentContext(
                propagationContext = propagationContext,
            ),
        ) {
            inputStimulation?.stimulate(
                propagationContext = propagationContext,
            )

            spawn()
        }

        val ongoingEmission = subjectEventStream.vertex.ongoingEmission

        assertNull(
            actual = ongoingEmission,
            message = "Spawned subject event stream has an ongoing emission unexpectedly",
        )

        return@execute subjectEventStream
    }

    /**
     * Spawn a stateful event stream, expecting it to emit during spawn with [expectedEmittedEvent].
     */
    fun <EventT> spawnStatefulEventStreamExpectingEmission(
        inputStimulation: TestInputStimulation? = null,
        expectedEmittedEvent: EventT,
        spawn: context(MomentContext) () -> EventStream<EventT>,
    ): EventStream<EventT> = Transactions.execute { propagationContext ->
        inputStimulation?.stimulate(
            propagationContext = propagationContext,
        )

        val subjectEventStream = with(
            MomentContext(
                propagationContext = propagationContext,
            ),
        ) {
            spawn()
        }

        val subjectVertex = subjectEventStream.vertex

        val ongoingEmission = subjectVertex.ongoingEmission

        assertNotNull(
            actual = ongoingEmission,
            message = "Spawned subject event stream has no ongoing emission unexpectedly",
        )

        assertEquals(
            expected = expectedEmittedEvent,
            actual = ongoingEmission.emittedEvent,
            message = "Spawned subject event stream's emitted event did not match expected event",
        )

        return@execute subjectEventStream
    }

    class SubscribingVerifier<EventT>(
        private val subjectVertex: LiveEventStreamVertex<EventT>,
    ) : BasicSubscriber<EventT> {
        private var receivedEmission: Emission<EventT>? = null

        private var upstreamSubscriberHandle: LiveEventStreamVertex.SubscriberHandle? =
            Transactions.execute { propagationContext ->
                subjectVertex.registerSubscriber(
                    propagationContext = propagationContext,
                    subscriber = this,
                )
            }

        /**
         * Verify that, under the given [inputStimulation], the subject event stream emits [expectedEmittedEvent].
         */
        fun verifyEmitsAsExpected(
            inputStimulation: TestInputStimulation,
            expectedEmittedEvent: EventT,
        ) {
            // Clear the emission potentially received in separate transactions
            receivedEmission = null

            Transactions.execute { propagationContext ->
                inputStimulation.stimulate(
                    propagationContext = propagationContext,
                )
            }

            assertEquals(
                expected = Emission(
                    emittedEvent = expectedEmittedEvent,
                ),
                actual = receivedEmission,
                message = "Received emission mismatch",
            )

            // Clear the emission, as it's not needed after the verification
            receivedEmission = null
        }

        /**
         * Verify that, in spite of the given [inputStimulation], the subject event stream does not emit any event.
         */
        fun verifyDoesNotEmit(
            inputStimulation: TestInputStimulation,
        ) {
            // Clear the emission potentially received in separate transactions
            receivedEmission = null

            Transactions.execute { propagationContext ->
                inputStimulation.stimulate(
                    propagationContext = propagationContext,
                )
            }

            assertNull(
                actual = receivedEmission,
                message = "Subject event stream emitted unexpectedly",
            )
        }

        fun stop() {
            val upstreamSubscriberHandle =
                this.upstreamSubscriberHandle ?: throw IllegalStateException("Verifier is already stopped")

            subjectVertex.unregisterSubscriber(
                handle = upstreamSubscriberHandle,
            )

            this.upstreamSubscriberHandle = null
        }

        override fun handleEmission(
            propagationContext: Transactions.PropagationContext,
            emission: Emission<EventT>?,
        ) {
            receivedEmission = emission
        }
    }

    fun <EventT> subscribeForVerification(
        subjectEventStream: EventStream<EventT>,
    ): SubscribingVerifier<EventT> {
        val subjectVertex = subjectEventStream.vertex as? LiveEventStreamVertex<EventT>
            ?: throw IllegalStateException("Subject event stream vertex is already terminated")

        return SubscribingVerifier(
            subjectVertex = subjectVertex,
        )
    }

    /**
     * Verify that the [subjectEventStream] is terminated (won't ever emit).
     */
    fun <EventT> verifyTerminated(
        subjectEventStream: EventStream<EventT>,
    ) {
        val subjectVertex = subjectEventStream.vertex

        assertIs<TerminatedEventStreamVertex<EventT>>(
            value = subjectVertex,
            message = "Subject event stream is not terminated as expected",
        )
    }

    /**
     * Verify that, under the given [inputStimulation], the [subjectEventStream] emits [expectedEmittedEvent].
     *
     * This utility subscribes to the [subjectEventStream] for the purpose of a single emission verification.
     */
    fun <EventT> verifyEmitsAsExpected(
        subjectEventStream: EventStream<EventT>,
        inputStimulation: TestInputStimulation,
        expectedEmittedEvent: EventT,
    ) {
        val subscribingVerifier = subscribeForVerification(
            subjectEventStream = subjectEventStream,
        )

        subscribingVerifier.verifyEmitsAsExpected(
            inputStimulation = inputStimulation,
            expectedEmittedEvent = expectedEmittedEvent,
        )

        subscribingVerifier.stop()
    }

    /**
     * Verify that, in spite of the given [inputStimulation], the [subjectEventStream] does not emit any event.
     *
     * This utility subscribes to the [subjectEventStream] for the purpose of a single emission verification.
     */
    fun <EventT> verifyDoesNotEmit(
        subjectEventStream: EventStream<EventT>,
        inputStimulation: TestInputStimulation,
    ) {
        val subscribingVerifier = subscribeForVerification(
            subjectEventStream = subjectEventStream,
        )

        subscribingVerifier.verifyDoesNotEmit(
            inputStimulation = inputStimulation,
        )

        subscribingVerifier.stop()
    }

    /**
     * Register a no-op subscriber on the [subjectEventStream].
     */
    fun <EventT> registerNoopSubscriber(
        subjectEventStream: EventStream<EventT>,
    ) {
        val subjectVertex = subjectEventStream.vertex as? LiveEventStreamVertex<EventT>
            ?: throw IllegalStateException("Subject cell vertex is already frozen")

        Transactions.execute { propagationContext ->
            subjectVertex.registerSubscriber(
                propagationContext = propagationContext,
                subscriber = object : BasicSubscriber<EventT> {
                    override fun handleEmission(
                        propagationContext: Transactions.PropagationContext,
                        emission: Emission<EventT>?,
                    ) {
                    }
                },
            )
        }
    }
}
