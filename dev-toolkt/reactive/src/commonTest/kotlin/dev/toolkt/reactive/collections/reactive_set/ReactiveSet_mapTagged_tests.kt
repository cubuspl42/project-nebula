package dev.toolkt.reactive.collections.reactive_set

import dev.toolkt.collections.multi_sets.multiSetOf
import dev.toolkt.reactive.collections.ReactiveSet
import dev.toolkt.reactive.collections.mapTagged
import dev.toolkt.reactive.test_utils.TestInputStimulation
import dev.toolkt.reactive.test_utils.collections.reactive_bag.ReactiveTaggedBagTestUtils
import dev.toolkt.reactive.test_utils.collections.reactive_set.ReactiveSetTestUtils
import kotlin.math.roundToInt
import kotlin.test.Test

@Suppress("ClassName")
class ReactiveSet_mapTagged_tests {
    @Test
    fun test_passiveSample_sourceConst() {
        val sourceReactiveSet = ReactiveSet.Const(
            constElements = setOf("aA", "bB", "Bb", "cC", "Cc", "dD"),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.uppercase()
        }

        ReactiveTaggedBagTestUtils.verifySampledElements(
            subjectReactiveTaggedBag = subjectReactiveBag,
            expectedElements = multiSetOf("AA", "BB", "BB", "CC", "CC", "DD"),
        )
    }

    @Test
    fun test_passiveSample() {
        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf("aA", "bB", "Bb", "cC", "Cc", "dD"),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.uppercase()
        }

        ReactiveTaggedBagTestUtils.verifySampledElements(
            subjectReactiveTaggedBag = subjectReactiveBag,
            expectedElements = multiSetOf("AA", "BB", "BB", "CC", "CC", "DD"),
        )
    }

    @Test
    fun test_change() {
        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(0.92, 1.18, 2.92, 3.11, 4.97, 5.01),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.roundToInt()
        }

        ReactiveTaggedBagTestUtils.verifyChangesAsExpected(
            subjectReactiveTaggedBag = subjectReactiveBag,
            inputStimulation = sourceReactiveSet.change(
                elementsToAdd = setOf(3.05, 5.77, 6.11),
                elementsToRemove = setOf(3.11, 4.97, 5.01),
            ),
            expectedOldElements = multiSetOf(1, 1, 3, 3, 5, 5),
            expectedAddedElements = multiSetOf(3, 6, 6),
            expectedRemovedElements = multiSetOf(3, 5, 5),
        )
    }

    @Test
    fun test_change_revoked() {
        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(0.92, 1.18, 2.92, 3.11, 4.97, 5.01),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.roundToInt()
        }

        ReactiveTaggedBagTestUtils.verifyDoesNotChangeEffectively(
            subjectReactiveTaggedBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceReactiveSet.change(
                    elementsToAdd = setOf(3.05, 5.77, 6.11),
                    elementsToRemove = setOf(3.11, 4.97, 5.01),
                ),
                sourceReactiveSet.revokeChange(),
            ),
            expectedUnaffectedElements = multiSetOf(1, 1, 3, 3, 5, 5),
        )
    }

    @Test
    fun test_change_corrected() {
        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(0.92, 1.18, 2.92, 3.11, 4.97, 5.01),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.roundToInt()
        }

        ReactiveTaggedBagTestUtils.verifyChangesAsExpected(
            subjectReactiveTaggedBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceReactiveSet.change(
                    elementsToAdd = setOf(3.05, 5.77, 6.11),
                    elementsToRemove = setOf(3.11, 4.97, 5.01),
                ),
                sourceReactiveSet.correctChange(
                    correctedElementsToAdd = setOf(4.08, 6.13, 7.12),
                    correctedElementsToRemove = setOf(0.92, 1.18, 2.92),
                ),
            ),
            expectedOldElements = multiSetOf(1, 1, 3, 3, 5, 5),
            expectedAddedElements = multiSetOf(4, 6, 7),
            expectedRemovedElements = multiSetOf(1, 1, 3),
        )
    }
}
