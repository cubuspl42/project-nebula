package dev.toolkt.reactive.test_utils.collections.reactive_bag

import dev.toolkt.collections.multi_sets.MultiSet
import dev.toolkt.collections.multi_sets.containsWhole
import dev.toolkt.collections.multi_sets.emptyMultiSet
import dev.toolkt.collections.multi_sets.minus
import dev.toolkt.collections.multi_sets.plus
import dev.toolkt.collections.multi_sets.toMultiSet
import dev.toolkt.reactive.collections.ReactiveTaggedBag
import dev.toolkt.reactive.collections.ReactiveTaggedCollectionVertex
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserver
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.test_utils.TestInputStimulation
import kotlin.jvm.JvmInline
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal object ReactiveTaggedBagTestUtils {
    class ObservingVerifier<ElementT>(
        private val subjectVertex: ReactiveTaggedCollectionVertex<ElementT>,
    ) : CollectionObserver<TaggedEntry<ElementT>> {
        @JvmInline
        value class ReceivedChange<out ElementT>(
            val receivedChange: CollectionChange<TaggedEntry<ElementT>>?,
        )

        sealed class ReceivedChangeVerifier<in ElementT> {
            data object ExpectingNoChangeAtAll : ReceivedChangeVerifier<Any?>() {
                override fun verify(
                    oldKeys: Set<Any?>,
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
                    oldKeys: Set<Any?>,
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
                    oldKeys: Set<Any?>,
                    receivedChange: ReceivedChange<ElementT>?,
                ) {
                    val receivedBagChange = assertNotNull(
                        actual = receivedChange?.receivedChange,
                        message = "Expected an effective change, but received none",
                    )

                    val actualAddedEntries = receivedBagChange.addedElements
                    val actualAddedKeys = actualAddedEntries.toKeySet()
                    val actualAddedElements = actualAddedEntries.toElementMultiset()

                    assertEquals(
                        expected = actualAddedEntries.size,
                        actual = actualAddedKeys.size,
                        message = "Added entries contain duplicate keys",
                    )

                    actualAddedKeys.forEach { addedKey ->
                        assertFalse(
                            actual = oldKeys.contains(addedKey),
                            message = "Added entry key $addedKey was already present in old keys",
                        )
                    }

                    assertEquals(
                        expected = expectedAddedElements,
                        actual = actualAddedElements,
                        message = "Added elements did not match expected added elements",
                    )


                    val actualRemovedEntries = receivedBagChange.removedElements
                    val actualRemovedKeys = actualRemovedEntries.map { it.tag }.toSet()
                    val actualRemovedElements = actualRemovedEntries.map { it.element }.toMultiSet()

                    assertEquals(
                        expected = actualRemovedEntries.size,
                        actual = actualRemovedKeys.size,
                        message = "Removed entries contain duplicate keys",
                    )

                    actualRemovedKeys.forEach { removedKey ->
                        assertTrue(
                            actual = oldKeys.contains(removedKey),
                            message = "Removed entry key $removedKey was not present in old keys",
                        )
                    }

                    assertEquals(
                        expected = expectedRemovedElements,
                        actual = actualRemovedElements,
                        message = "Removed elements did not match expected removed elements",
                    )
                }
            }

            abstract fun verify(
                oldKeys: Set<Any?>,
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
         * Verify that, under the given [inputStimulation], the subject reactive tagged bag changes meeting the
         * expectations.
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

            verifyTransaction(
                inputStimulation = inputStimulation,
                expectedOldElements = expectedOldElements,
                receivedChangeVerifier = ReceivedChangeVerifier.ExpectingEffectiveChange(
                    expectedAddedElements = expectedAddedElements,
                    expectedRemovedElements = expectedRemovedElements,
                ),
            )
        }

        /**
         * Verify that, in spite of the given [inputStimulation], the subject reactive tagged bag does not change. This
         * utility is meant for verifying complete silence. If even a single emission notification is propagated by the
         * subject reactive tagged bag's vertex during the transaction (even if it's later corrected), the verification
         * will fail.
         */
        fun verifyDoesNotChangeAtAll(
            inputStimulation: TestInputStimulation,
            expectedUnaffectedElements: MultiSet<ElementT>,
        ) {
            verifyTransaction(
                inputStimulation = inputStimulation,
                expectedOldElements = expectedUnaffectedElements,
                receivedChangeVerifier = ReceivedChangeVerifier.ExpectingNoChangeAtAll,
            )
        }

        /**
         * Verify that, in spite of the given [inputStimulation], the subject reactive tagged bag does not effectively
         * change. This utility is meant for testing change revoking. If not even a single change notification (later
         * revoked) is propagated by the subject reactive tagged bag's vertex during the transaction, the verification
         * will fail.
         */
        fun verifyDoesNotChangeEffectively(
            inputStimulation: TestInputStimulation,
            expectedUnaffectedElements: MultiSet<ElementT>,
        ) {
            verifyTransaction(
                inputStimulation = inputStimulation,
                expectedOldElements = expectedUnaffectedElements,
                receivedChangeVerifier = ReceivedChangeVerifier.ExpectingIneffectiveChange,
            )
        }

        private fun verifyTransaction(
            inputStimulation: TestInputStimulation,
            expectedOldElements: MultiSet<ElementT>,
            receivedChangeVerifier: ReceivedChangeVerifier<ElementT>,
        ) {
            val preSampledEntries = Transactions.execute { propagationContext ->
                subjectVertex.getOldContentView(
                    propagationContext = propagationContext,
                ).toMultiSet()
            }

            val preSampledKeys = preSampledEntries.toKeySet()
            val preSampledElements = preSampledEntries.toElementMultiset()

            assertEquals(
                expected = preSampledEntries.size,
                actual = preSampledKeys.size,
                message = "Pre-change sampled entries contain duplicate keys",
            )

            assertEquals(
                expected = expectedOldElements,
                actual = preSampledElements,
                message = "Pre-change sampled elements mismatch",
            )

            // Clear the change potentially received in separate transactions
            this.receivedChange = null

            val intraSampledEntries = Transactions.execute(
                propagate = { propagationContext ->
                    inputStimulation.stimulate(
                        propagationContext = propagationContext,
                    )

                    subjectVertex.getOldContentView(
                        propagationContext = propagationContext,
                    ).toMultiSet()
                },
            )

            val actualReceivedChange = this.receivedChange

            // Clear the change, as it's not needed after the verification
            this.receivedChange = null

            receivedChangeVerifier.verify(
                oldKeys = preSampledKeys,
                receivedChange = actualReceivedChange,
            )

            assertEquals(
                expected = preSampledEntries,
                actual = intraSampledEntries,
                message = "Intra-change sampled entries mismatch",
            )

            val addedEntries = actualReceivedChange?.receivedChange?.addedElements?.toMultiSet() ?: emptyMultiSet()
            val removedEntries = actualReceivedChange?.receivedChange?.removedElements?.toMultiSet() ?: emptyMultiSet()

            // The expected new entries are built based on the actual received entries, as the actual received entry
            // (the key consistency and the actual elements) are already verified
            val expectedNewEntries = preSampledEntries + addedEntries - removedEntries

            val postSampledEntries = Transactions.execute { propagationContext ->
                subjectVertex.getOldContentView(
                    propagationContext = propagationContext,
                ).toMultiSet()
            }

            assertEquals(
                expected = expectedNewEntries,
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
            change: CollectionChange<TaggedEntry<ElementT>>?,
        ) {
            receivedChange = ReceivedChange(
                receivedChange = change,
            )
        }
    }

    fun <ElementT> observeForVerification(
        subjectReactiveTaggedBag: ReactiveTaggedBag<ElementT>,
    ): ObservingVerifier<ElementT> = ObservingVerifier(
        subjectVertex = subjectReactiveTaggedBag.taggedVertex,
    )

    /**
     * Verify that the [subjectReactiveTaggedBag] is still warm and its elements match [expectedElements].
     */
    fun <ElementT> verifySampledElements(
        subjectReactiveTaggedBag: ReactiveTaggedBag<ElementT>,
        expectedElements: MultiSet<ElementT>,
    ) {
        val subjectVertex = subjectReactiveTaggedBag.taggedVertex

        val sampledEntries = Transactions.execute { propagationContext ->
            subjectVertex.getOldContentView(
                propagationContext = propagationContext,
            ).toList()
        }

        val sampledKeys = sampledEntries.toKeySet()
        val sampledElements = sampledEntries.toElementMultiset()

        assertEquals(
            expected = sampledEntries.size,
            actual = sampledKeys.size,
            message = "Sampled entries contain duplicate keys",
        )

        assertEquals(
            expected = expectedElements,
            actual = sampledElements,
            message = "Sampled elements did not match expected elements",
        )
    }

    /**
     * A helper wrapper for [ObservingVerifier.verifyChangesAsExpected], which observes the [subjectReactiveTaggedBag] for the
     * purpose of a single change verification.
     */
    fun <ElementT> verifyChangesAsExpected(
        subjectReactiveTaggedBag: ReactiveTaggedBag<ElementT>,
        inputStimulation: TestInputStimulation,
        expectedOldElements: MultiSet<ElementT>,
        expectedAddedElements: MultiSet<ElementT>,
        expectedRemovedElements: MultiSet<ElementT>,
    ) {
        val observingVerifier = observeForVerification(
            subjectReactiveTaggedBag = subjectReactiveTaggedBag,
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
     * A helper wrapper for [ObservingVerifier.verifyDoesNotChangeAtAll], which observes the [subjectReactiveTaggedBag] for the
     * purpose of a single change verification.
     */
    fun <ElementT> verifyDoesNotChangeAtAll(
        subjectReactiveTaggedBag: ReactiveTaggedBag<ElementT>,
        inputStimulation: TestInputStimulation,
        expectedUnaffectedElements: MultiSet<ElementT>,
    ) {
        val observingVerifier = observeForVerification(
            subjectReactiveTaggedBag = subjectReactiveTaggedBag,
        )

        observingVerifier.verifyDoesNotChangeAtAll(
            inputStimulation = inputStimulation,
            expectedUnaffectedElements = expectedUnaffectedElements,
        )

        observingVerifier.stop()
    }

    /**
     * A helper wrapper for [ObservingVerifier.verifyDoesNotChangeEffectively], which observes the [subjectReactiveTaggedBag]
     * for the purpose of a single change verification.
     */
    fun <ElementT> verifyDoesNotChangeEffectively(
        subjectReactiveTaggedBag: ReactiveTaggedBag<ElementT>,
        inputStimulation: TestInputStimulation,
        expectedUnaffectedElements: MultiSet<ElementT>,
    ) {
        val observingVerifier = observeForVerification(
            subjectReactiveTaggedBag = subjectReactiveTaggedBag,
        )

        observingVerifier.verifyDoesNotChangeEffectively(
            inputStimulation = inputStimulation,
            expectedUnaffectedElements = expectedUnaffectedElements,
        )

        observingVerifier.stop()
    }
}

private fun <ElementT> Iterable<TaggedEntry<ElementT>>.toKeySet(): Set<Any?> = map { it.tag }.toSet()

private fun <ElementT> Iterable<TaggedEntry<ElementT>>.toElementMultiset(): MultiSet<ElementT> =
    map { it.element }.toMultiSet()
