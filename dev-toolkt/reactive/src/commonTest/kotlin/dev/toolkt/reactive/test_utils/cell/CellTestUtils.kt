package dev.toolkt.reactive.test_utils.cell

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.MomentContext
import dev.toolkt.reactive.sample
import dev.toolkt.reactive.test_utils.TestInputStimulation
import kotlin.test.assertEquals

internal object CellTestUtils {
    fun <ValueT> createInputCell(
        initialValue: ValueT,
    ): TestInputCell<ValueT> = TestInputCell(
        initialValue = initialValue,
    )

    fun <ValueT> verifyPassiveSample(
        subjectCell: Cell<ValueT>,
        expectedValue: ValueT,
    ) {
        val sampledValue = MomentContext.execute {
            subjectCell.sample()
        }

        assertEquals(
            expected = expectedValue,
            actual = sampledValue,
            message = "Passively sampled value mismatch",
        )
    }

    /**
     * Verify that, under the given [inputStimulation], the [subjectCell] updates from [expectedOldValue] to
     * [expectedNewValue].
     */
    fun <ValueT> verifyUpdatesAsExpected(
        subjectCell: Cell<ValueT>,
        inputStimulation: TestInputStimulation,
        expectedOldValue: ValueT,
        expectedNewValue: ValueT,
    ) {
        TODO()
    }

    /**
     * Verify that, in spite of the given [inputStimulation], the [subjectCell] does not update and retains the
     * [expectedUnaffectedValue].
     */
    fun <ValueT> verifyDoesNotUpdate(
        subjectCell: Cell<ValueT>,
        inputStimulation: TestInputStimulation,
        expectedUnaffectedValue: ValueT,
    ) {
        TODO()
    }
}
