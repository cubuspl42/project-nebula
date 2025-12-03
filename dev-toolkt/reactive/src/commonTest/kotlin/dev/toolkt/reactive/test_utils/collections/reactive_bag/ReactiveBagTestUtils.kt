package dev.toolkt.reactive.test_utils.collections.reactive_bag

import dev.toolkt.collections.multi_sets.MultiSet
import dev.toolkt.collections.multi_sets.containsWhole
import dev.toolkt.collections.multi_sets.minus
import dev.toolkt.collections.multi_sets.plus
import dev.toolkt.collections.multi_sets.toMultiSet
import dev.toolkt.reactive.collections.ReactiveBag
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserver
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle
import dev.toolkt.reactive.test_utils.TestInputStimulation
import kotlin.jvm.JvmInline
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

internal object ReactiveBagTestUtils {
    class ObservingVerifier<ElementT>(
        private val subjectVertex: ReactiveCollectionVertex<ElementT>,
    ) : CollectionObserver<ElementT> {
        @JvmInline
        value class ReceivedChange<out ElementT>(
            val receivedChange: CollectionChange<ElementT>?,
        )

        sealed class ReceivedChangeVerifier<in ElementT> {
            data object ExpectingNoChangeAtAll : ReceivedChangeVerifier<Any?>() {
                override fun verify(
                    receivedChange: ReceivedChange<Any?>?,
                ) {
                    assertNull(
                        actual = receivedChange,
                        message = "Expected no change at all, but received a change",
                    )
                }
            }

            data object ExpectingIneffectiveChange : ReceivedChangeVerifier<Any?>() {
                override fun verify(
                    receivedChange: ReceivedChange<Any?>?,
                ) {
                    assertEquals(
                        expected = ReceivedChange(
                            receivedChange = null,
                        ),
                        actual = receivedChange,
                        message = "Expected an ineffective change",
                    )
                }
            }

            data class ExpectingEffectiveChange<ElementT>(
                val expectedAddedElements: MultiSet<ElementT>,
                val expectedRemovedElements: MultiSet<ElementT>,
            ) : ReceivedChangeVerifier<ElementT>() {
                override fun verify(
                    receivedChange: ReceivedChange<ElementT>?,
                ) {
                    val receivedBagChange = assertNotNull(
                        actual = receivedChange?.receivedChange,
                        message = "Expected an effective change, but received none",
                    )

                    assertEquals(
                        expected = expectedAddedElements,
                        actual = receivedBagChange.addedElements.toMultiSet(),
                        message = "Added elements did not match expected added elements",
                    )

                    assertEquals(
                        expected = expectedRemovedElements,
                        actual = receivedBagChange.removedElements.toMultiSet(),
                        message = "Removed elements did not match expected removed elements",
                    )
                }
            }

            abstract fun verify(
                receivedChange: ReceivedChange<ElementT>?,
            )
        }

        private var receivedChange: ReceivedChange<ElementT>? = null

        private var upstreamObserverHandle: CollectionObserverHandle? = Transactions.execute { propagationContext ->
            subjectVertex.registerCollectionObserver(
                propagationContext = propagationContext,
                observer = this,
            )
        }

        /**
         * Verify that, under the given [inputStimulation], the subject reactive bag changes meeting the expectations.
         */
        fun verifyChangesAsExpected(
            inputStimulation: TestInputStimulation,
            expectedOldElements: MultiSet<ElementT>,
            expectedAddedElements: MultiSet<ElementT>,
            expectedRemovedElements: MultiSet<ElementT>,
        ) {
            if (!expectedOldElements.containsWhole(expectedRemovedElements)) {
                throw IllegalArgumentException("Expected old elements must contain all expected removed elements")
            }


            val expectedNewElements = expectedOldElements + expectedAddedElements - expectedRemovedElements

            verifyTransaction(
                inputStimulation = inputStimulation,
                expectedOldElements = expectedOldElements,
                expectedNewElements = expectedNewElements,
                receivedChangeVerifier = ReceivedChangeVerifier.ExpectingEffectiveChange(
                    expectedAddedElements = expectedAddedElements,
                    expectedRemovedElements = expectedRemovedElements,
                ),
            )
        }

        /**
         * Verify that, in spite of the given [inputStimulation], the subject reactive bag does not change. This utility is
         * meant for verifying complete silence. If even a single emission notification is propagated by the subject
         * reactiveBag's vertex during the transaction (even if it's later corrected), the verification will fail.
         */
        fun verifyDoesNotChangeAtAll(
            inputStimulation: TestInputStimulation,
            expectedUnaffectedElements: MultiSet<ElementT>,
        ) {
            verifyTransaction(
                inputStimulation = inputStimulation,
                expectedOldElements = expectedUnaffectedElements,
                expectedNewElements = expectedUnaffectedElements,
                receivedChangeVerifier = ReceivedChangeVerifier.ExpectingNoChangeAtAll,
            )
        }

        /**
         * Verify that, in spite of the given [inputStimulation], the subject reactive bag does not effectively change.
         * This utility is meant for testing change revoking. If not even a single change notification (later revoked)
         * is propagated by the subject reactive bag's vertex during the transaction, the verification will fail.
         */
        fun verifyDoesNotChangeEffectively(
            inputStimulation: TestInputStimulation,
            expectedUnaffectedElements: MultiSet<ElementT>,
        ) {
            verifyTransaction(
                inputStimulation = inputStimulation,
                expectedOldElements = expectedUnaffectedElements,
                expectedNewElements = expectedUnaffectedElements,
                receivedChangeVerifier = ReceivedChangeVerifier.ExpectingIneffectiveChange,
            )
        }

        private fun verifyTransaction(
            inputStimulation: TestInputStimulation,
            expectedOldElements: MultiSet<ElementT>,
            expectedNewElements: MultiSet<ElementT>,
            receivedChangeVerifier: ReceivedChangeVerifier<ElementT>,
        ) {
            val preSampledElements = Transactions.execute { propagationContext ->
                subjectVertex.getOldContentView(
                    propagationContext = propagationContext,
                ).toMultiSet()
            }

            assertEquals(
                expected = expectedOldElements,
                actual = preSampledElements,
                message = "Pre-change sampled elements mismatch",
            )

            // Clear the change potentially received in separate transactions
            this.receivedChange = null

            val intraSampledElements = Transactions.execute(
                propagate = { propagationContext ->
                    inputStimulation.stimulate(
                        propagationContext = propagationContext,
                    )

                    subjectVertex.getOldContentView(propagationContext).toMultiSet()
                },
            )

            receivedChangeVerifier.verify(
                receivedChange = this.receivedChange,
            )

            // Clear the change, as it's not needed after the verification
            this.receivedChange = null

            assertEquals(
                expected = preSampledElements,
                actual = intraSampledElements,
                message = "Intra-change sampled entries mismatch",
            )

            val postSampledEntries = Transactions.execute { propagationContext ->
                subjectVertex.getOldContentView(
                    propagationContext = propagationContext,
                ).toMultiSet()
            }

            assertEquals(
                expected = expectedNewElements,
                actual = postSampledEntries,
                message = "Post-change sampled entries mismatch",
            )
        }

        fun stop() {
            val upstreamObserverHandle =
                this.upstreamObserverHandle ?: throw IllegalStateException("Verifier is already stopped")

            subjectVertex.unregisterCollectionObserver(
                handle = upstreamObserverHandle,
            )

            this.upstreamObserverHandle = null
        }

        override fun handleChange(
            propagationContext: Transactions.PropagationContext,
            change: CollectionChange<ElementT>?,
        ) {
            receivedChange = ReceivedChange(
                receivedChange = change,
            )
        }
    }

    fun <ElementT> observeForVerification(
        subjectReactiveBag: ReactiveBag<ElementT>,
    ): ObservingVerifier<ElementT> = ObservingVerifier(
        subjectVertex = subjectReactiveBag.vertex,
    )

    /**
     * Verify that the [subjectReactiveBag] is still warm and its elements match [expectedElements].
     */
    fun <ElementT> verifySampledElements(
        subjectReactiveBag: ReactiveBag<ElementT>,
        expectedElements: MultiSet<ElementT>,
    ) {
        val subjectVertex = subjectReactiveBag.vertex

        val sampledElements = Transactions.execute { propagationContext ->
            subjectVertex.getOldContentView(
                propagationContext = propagationContext,
            ).toMultiSet()
        }

        assertEquals(
            expected = expectedElements,
            actual = sampledElements,
            message = "Sampled elements did not match expected elements",
        )
    }

    /**
     * A helper wrapper for [ObservingVerifier.verifyChangesAsExpected], which observes the [subjectReactiveBag] for the
     * purpose of a single change verification.
     */
    fun <ElementT> verifyChangesAsExpected(
        subjectReactiveBag: ReactiveBag<ElementT>,
        inputStimulation: TestInputStimulation,
        expectedOldElements: MultiSet<ElementT>,
        expectedAddedElements: MultiSet<ElementT>,
        expectedRemovedElements: MultiSet<ElementT>,
    ) {
        val observingVerifier = observeForVerification(
            subjectReactiveBag = subjectReactiveBag,
        )

        observingVerifier.verifyChangesAsExpected(
            inputStimulation = inputStimulation,
            expectedOldElements = expectedOldElements,
            expectedAddedElements = expectedAddedElements,
            expectedRemovedElements = expectedRemovedElements,
        )

        observingVerifier.stop()
    }

    /**
     * A helper wrapper for [ObservingVerifier.verifyDoesNotChangeAtAll], which observes the [subjectReactiveBag] for the
     * purpose of a single change verification.
     */
    fun <ElementT> verifyDoesNotChangeAtAll(
        subjectReactiveBag: ReactiveBag<ElementT>,
        inputStimulation: TestInputStimulation,
        expectedUnaffectedElements: MultiSet<ElementT>,
    ) {
        val observingVerifier = observeForVerification(
            subjectReactiveBag = subjectReactiveBag,
        )

        observingVerifier.verifyDoesNotChangeAtAll(
            inputStimulation = inputStimulation,
            expectedUnaffectedElements = expectedUnaffectedElements,
        )

        observingVerifier.stop()
    }

    /**
     * A helper wrapper for [ObservingVerifier.verifyDoesNotChangeEffectively], which observes the [subjectReactiveBag]
     * for the purpose of a single change verification.
     */
    fun <ElementT> verifyDoesNotChangeEffectively(
        subjectReactiveBag: ReactiveBag<ElementT>,
        inputStimulation: TestInputStimulation,
        expectedUnaffectedElements: MultiSet<ElementT>,
    ) {
        val observingVerifier = observeForVerification(
            subjectReactiveBag = subjectReactiveBag,
        )

        observingVerifier.verifyDoesNotChangeEffectively(
            inputStimulation = inputStimulation,
            expectedUnaffectedElements = expectedUnaffectedElements,
        )

        observingVerifier.stop()
    }
}
