package dev.toolkt.reactive.collections.reactive_bag

import dev.toolkt.collections.multi_sets.emptyMultiSet
import dev.toolkt.collections.multi_sets.multiSetOf
import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.collections.ReactiveSet
import dev.toolkt.reactive.collections.fuse
import dev.toolkt.reactive.collections.mapTagged
import dev.toolkt.reactive.test_utils.TestInputStimulation
import dev.toolkt.reactive.test_utils.TestUtils
import dev.toolkt.reactive.test_utils.cell.CellTestUtils
import dev.toolkt.reactive.test_utils.collections.reactive_bag.ReactiveBagTestUtils
import dev.toolkt.reactive.test_utils.collections.reactive_set.ReactiveSetTestUtils
import kotlin.test.Test

@Suppress("ClassName")
class ReactiveTaggedBag_fuse_tests {
    private class MyEntity(
        val innerCell: Cell<String>,
    )

    @Test
    fun test_passiveSample_outerConst() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceInnerCell4 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity4 = MyEntity(innerCell = sourceInnerCell4)

        val sourceReactiveSet = ReactiveSet.Const(
            constElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
                sourceEntity4,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifySampledElements(
            subjectReactiveBag = subjectReactiveBag,
            expectedElements = multiSetOf("a", "a", "b", "c"),
        )
    }

    @Test
    fun test_passiveSample_someInnerConst() {
        val sourceInnerCell1 = Cell.Const(
            constValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = Cell.Const(
            constValue = "c",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceInnerCell4 = CellTestUtils.createInputCell(
            initialValue = "d",
        )

        val sourceEntity4 = MyEntity(innerCell = sourceInnerCell4)

        val sourceReactiveSet = ReactiveSet.Const(
            constElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
                sourceEntity4,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifySampledElements(
            subjectReactiveBag = subjectReactiveBag,
            expectedElements = multiSetOf("a", "b", "c", "d"),
        )
    }

    @Test
    fun test_passiveSample_outerConstAndAllInnerConst() {
        val sourceInnerCell1 = Cell.Const(
            constValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = Cell.Const(
            constValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = Cell.Const(
            constValue = "c",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSet.Const(
            constElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifySampledElements(
            subjectReactiveBag = subjectReactiveBag,
            expectedElements = multiSetOf("a", "b", "c"),
        )
    }

    @Test
    fun test_passiveSample() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceInnerCell4 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity4 = MyEntity(innerCell = sourceInnerCell4)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
                sourceEntity4,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifySampledElements(
            subjectReactiveBag = subjectReactiveBag,
            expectedElements = multiSetOf("a", "a", "b", "c"),
        )
    }

    @Test
    fun test_update_outerChanges() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceInnerCell4 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity4 = MyEntity(innerCell = sourceInnerCell4)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = sourceReactiveSet.change(
                elementsToAdd = setOf(sourceEntity4),
                elementsToRemove = setOf(sourceEntity2),
            ),
            expectedOldElements = multiSetOf("a", "b", "c"),
            expectedAddedElements = multiSetOf("a"),
            expectedRemovedElements = multiSetOf("b"),
        )
    }

    @Test
    fun test_update_outerChanges_revoked() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyDoesNotChangeEffectively(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceReactiveSet.change(
                    elementsToAdd = setOf(sourceEntity2),
                    elementsToRemove = emptySet(),
                ),
                sourceReactiveSet.revokeChange(),
            ),
            expectedUnaffectedElements = multiSetOf("a"),
        )
    }

    @Test
    fun test_update_outerChanges_corrected() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceReactiveSet.change(
                    elementsToAdd = setOf(sourceEntity2),
                    elementsToRemove = emptySet(),
                ),
                sourceReactiveSet.correctChange(
                    correctedElementsToAdd = setOf(sourceEntity3),
                    correctedElementsToRemove = emptySet(),
                ),
            ),
            expectedOldElements = multiSetOf("a"),
            expectedAddedElements = multiSetOf("c"),
            expectedRemovedElements = emptyMultiSet(),
        )
    }

    @Test
    fun test_update_singleCurrentInnerUpdates_initial() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b1",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = sourceInnerCell2.update(
                newValue = "b2",
            ),
            expectedOldElements = multiSetOf("a", "b1", "c"),
            expectedAddedElements = multiSetOf("b2"),
            expectedRemovedElements = multiSetOf("b1"),
        )
    }

    @Test
    fun test_update_multipleCurrentInnerUpdate_initial() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a1",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceInnerCell4 = CellTestUtils.createInputCell(
            initialValue = "d",
        )

        val sourceEntity4 = MyEntity(innerCell = sourceInnerCell4)

        val sourceInnerCell5 = CellTestUtils.createInputCell(
            initialValue = "e1",
        )

        val sourceEntity5 = MyEntity(innerCell = sourceInnerCell5)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
                sourceEntity4,
                sourceEntity5,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell1.update(
                    newValue = "a2",
                ),
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
                sourceInnerCell5.update(
                    newValue = "e2",
                ),
            ),
            expectedOldElements = multiSetOf("a1", "b", "c1", "d", "e1"),
            expectedAddedElements = multiSetOf("a2", "c2", "e2"),
            expectedRemovedElements = multiSetOf("a1", "c1", "e1"),
        )
    }

    @Test
    fun test_update_currentInnerUpdate_outerConst() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a1",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSet.Const(
            constElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell1.update(
                    newValue = "a2",
                ),
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
            ),
            expectedOldElements = multiSetOf("a1", "b", "c1"),
            expectedAddedElements = multiSetOf("a2", "c2"),
            expectedRemovedElements = multiSetOf("a1", "c1"),
        )
    }

    @Test
    fun test_update_currentInnerUpdate_subsequent() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b1",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        val observingVerifier = ReactiveBagTestUtils.observeForVerification(
            subjectReactiveBag = subjectReactiveBag,
        )

        TestUtils.stimulateSeparately(
            sourceReactiveSet.change(
                elementsToAdd = setOf(
                    sourceEntity2,
                    sourceEntity3,
                ),
                elementsToRemove = emptySet(),
            ),
        )

        observingVerifier.verifyChangesAsExpected(
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell2.update(
                    newValue = "b2",
                ),
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
            ),
            expectedOldElements = multiSetOf("a", "b1", "c1"),
            expectedAddedElements = multiSetOf("b2", "c2"),
            expectedRemovedElements = multiSetOf("b1", "c1"),
        )
    }

    @Test
    fun test_update_currentInnerUpdate_someRevoked() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a1",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell1.update(
                    newValue = "a2",
                ),
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
                sourceInnerCell3.revokeUpdate(),
            ),
            expectedOldElements = multiSetOf("a1", "b", "c1"),
            expectedAddedElements = multiSetOf("a2"),
            expectedRemovedElements = multiSetOf("a1")
        )
    }

    @Test
    fun test_update_currentInnerUpdate_allRevoked() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a1",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyDoesNotChangeEffectively(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell1.update(
                    newValue = "a2",
                ),
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
                sourceInnerCell3.revokeUpdate(),
                sourceInnerCell1.revokeUpdate(),
            ),
            expectedUnaffectedElements = multiSetOf("a1", "b", "c1"),
        )
    }

    @Test
    fun test_update_currentInnerUpdate_corrected() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a1",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell1.update(
                    newValue = "a2",
                ),
                sourceInnerCell3.update(
                    newValue = "c2.1",
                ),
                sourceInnerCell2.update(
                    newValue = "b2.1",
                ),
                sourceInnerCell3.correctUpdate(
                    correctedNewValue = "c2.2",
                ),
                sourceInnerCell2.correctUpdate(
                    correctedNewValue = "b2.2",
                ),
            ),
            expectedOldElements = multiSetOf("a1", "b", "c1"),
            expectedAddedElements = multiSetOf("a2", "b2.2", "c2.2"),
            expectedRemovedElements = multiSetOf("a1", "b", "c1"),
        )
    }

    @Test
    fun test_update_removedInnerUpdates() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b1",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
            ),
        )

        TestUtils.stimulateSeparately(
            sourceReactiveSet.change(
                elementsToAdd = emptySet(),
                elementsToRemove = setOf(sourceEntity2),
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyDoesNotChangeAtAll(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = sourceInnerCell2.update(
                newValue = "b2",
            ),
            expectedUnaffectedElements = multiSetOf("a"),
        )
    }

    @Test
    fun test_update_outerChangesAndCurrentInnerUpdate() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a1",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceInnerCell4 = CellTestUtils.createInputCell(
            initialValue = "d",
        )

        val sourceEntity4 = MyEntity(innerCell = sourceInnerCell4)

        val sourceInnerCell5 = CellTestUtils.createInputCell(
            initialValue = "e",
        )

        val sourceEntity5 = MyEntity(innerCell = sourceInnerCell5)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
                sourceEntity4,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell1.update(
                    newValue = "a2",
                ),
                sourceReactiveSet.change(
                    elementsToAdd = setOf(sourceEntity5),
                    elementsToRemove = setOf(sourceEntity2),
                ),
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
            ),
            expectedOldElements = multiSetOf("a1", "b", "c1", "d"),
            expectedAddedElements = multiSetOf("a2", "c2", "e"),
            expectedRemovedElements = multiSetOf("a1", "b", "c1"),
        )
    }

    @Test
    fun test_update_outerChangesAndJustRemovedInnerUpdate() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a1",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
                sourceEntity3,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell1.update(
                    newValue = "a2",
                ),
                sourceReactiveSet.change(
                    elementsToAdd = emptySet(),
                    elementsToRemove = setOf(
                        sourceEntity1,
                        sourceEntity3,
                    ),
                ),
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
            ),
            expectedOldElements = multiSetOf("a1", "b", "c1"),
            expectedAddedElements = emptyMultiSet(),
            expectedRemovedElements = multiSetOf("a1", "c1"),
        )
    }

    @Test
    fun test_update_outerChangesAndJustAddedInnerUpdate() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b1",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell2.update(
                    newValue = "b2",
                ),
                sourceReactiveSet.change(
                    elementsToAdd = setOf(
                        sourceEntity2,
                        sourceEntity3,
                    ),
                    elementsToRemove = setOf(),
                ),
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
            ),
            expectedOldElements = multiSetOf("a"),
            expectedAddedElements = multiSetOf("b2", "c2"),
            expectedRemovedElements = emptyMultiSet(),
        )
    }

    @Test
    fun test_update_outerChangesAndChangedInnerUpdate_outerChangeRevoked() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
                sourceReactiveSet.change(
                    elementsToAdd = setOf(sourceEntity3),
                    elementsToRemove = setOf(sourceEntity1),
                ),
                sourceInnerCell1.update(
                    newValue = "a2",
                ),
                sourceReactiveSet.revokeChange(),
            ),
            expectedOldElements = multiSetOf("a", "b"),
            expectedAddedElements = multiSetOf("a2"),
            expectedRemovedElements = multiSetOf("a"),
        )
    }

    @Test
    fun test_update_outerChangesAndCurrentInnerUpdateAndChangedInnerUpdate_outerChangeRevoked() {
        val sourceInnerCell1 = CellTestUtils.createInputCell(
            initialValue = "a1",
        )

        val sourceEntity1 = MyEntity(innerCell = sourceInnerCell1)

        val sourceInnerCell2 = CellTestUtils.createInputCell(
            initialValue = "b1",
        )

        val sourceEntity2 = MyEntity(innerCell = sourceInnerCell2)

        val sourceInnerCell3 = CellTestUtils.createInputCell(
            initialValue = "c1",
        )

        val sourceEntity3 = MyEntity(innerCell = sourceInnerCell3)

        val sourceReactiveSet = ReactiveSetTestUtils.createInputReactiveSet(
            initialElements = setOf(
                sourceEntity1,
                sourceEntity2,
            ),
        )

        val subjectReactiveBag = sourceReactiveSet.mapTagged {
            it.innerCell
        }.fuse()

        ReactiveBagTestUtils.verifyChangesAsExpected(
            subjectReactiveBag = subjectReactiveBag,
            inputStimulation = TestInputStimulation.combine(
                sourceInnerCell1.update(
                    newValue = "a2",
                ),
                sourceInnerCell2.update(
                    newValue = "b2",
                ),
                sourceReactiveSet.change(
                    elementsToAdd = setOf(sourceEntity3),
                    elementsToRemove = setOf(sourceEntity2),
                ),
                sourceInnerCell3.update(
                    newValue = "c2",
                ),
                // Revoke the outer change after the (temporarily) removed inner cell update, to verify that the vertex
                // falls back to adding the new value ("b2") of the un-removed inner cell
                sourceReactiveSet.revokeChange(),
            ),
            expectedOldElements = multiSetOf("a1", "b1"),
            expectedAddedElements = multiSetOf("a2", "b2"),
            expectedRemovedElements = multiSetOf("a1", "b1"),
        )
    }
}
