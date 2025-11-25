package dev.toolkt.reactive.cell

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.test_utils.TestInputStimulation
import dev.toolkt.reactive.test_utils.TestUtils
import dev.toolkt.reactive.test_utils.cell.CellTestUtils
import kotlin.test.Test

@Suppress("ClassName")
class Cell_switch_tests {
    @Test
    fun test_passiveSample() {
        val innerSourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val outerSourceCell = CellTestUtils.createInputCell(
            initialValue = innerSourceCell,
        )

        val subjectCell = Cell.switch(outerSourceCell)

        CellTestUtils.verifySample(
            subjectCell = subjectCell,
            expectedValue = 10,
        )
    }

    @Test
    fun test_passiveSample_outerConst() {
        val innerSourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val outerSourceCell = Cell.Const(
            constValue = innerSourceCell,
        )

        val subjectCell = Cell.switch(outerSourceCell)

        CellTestUtils.verifySample(
            subjectCell = subjectCell,
            expectedValue = 10,
        )
    }

    @Test
    fun test_update_onlyCurrentInnerUpdates_initial() {
        val innerSourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val outerSourceCell = CellTestUtils.createInputCell(
            initialValue = innerSourceCell,
        )

        val subjectCell = Cell.switch(outerSourceCell)

        CellTestUtils.verifyUpdatesAsExpected(
            subjectCell = subjectCell,
            inputStimulation = innerSourceCell.update(
                newValue = 11,
            ),
            expectedOldValue = 10,
            expectedNewValue = 11,
        )
    }

    @Test
    fun test_update_onlyCurrentInnerUpdates_subsequent() {
        val earlierInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val laterInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 20,
        )

        val outerSourceCell = CellTestUtils.createInputCell(
            initialValue = earlierInnerSourceCell,
        )

        val subjectCell = Cell.switch(outerSourceCell)

        val observingVerifier = CellTestUtils.observeForVerification(
            subjectCell = subjectCell,
        )

        TestUtils.stimulateSeparately(
            outerSourceCell.update(
                newValue = laterInnerSourceCell,
            ),
        )

        observingVerifier.verifyUpdatesAsExpected(
            inputStimulation = laterInnerSourceCell.update(
                newValue = 21,
            ),
            expectedOldValue = 20,
            expectedNewValue = 21,
        )
    }

    @Test
    fun test_update_onlyPreviousInnerUpdates() {
        val earlierInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val laterInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 20,
        )

        val outerSourceCell = CellTestUtils.createInputCell(
            initialValue = earlierInnerSourceCell,
        )

        val subjectCell = Cell.switch(outerSourceCell)

        val observingVerifier = CellTestUtils.observeForVerification(
            subjectCell = subjectCell,
        )

        TestUtils.stimulateSeparately(
            outerSourceCell.update(
                newValue = laterInnerSourceCell,
            ),
        )

        observingVerifier.verifyDoesNotUpdate(
            inputStimulation = earlierInnerSourceCell.update(
                newValue = 11,
            ),
            expectedUnaffectedValue = 20,
        )
    }

    @Test
    fun test_update_onlyOuterUpdates() {
        val earlierInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val laterInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 20,
        )

        val outerSourceCell = CellTestUtils.createInputCell(
            initialValue = earlierInnerSourceCell,
        )

        val subjectCell = Cell.switch(outerSourceCell)

        CellTestUtils.verifyUpdatesAsExpected(
            subjectCell = subjectCell,
            inputStimulation = outerSourceCell.update(
                newValue = laterInnerSourceCell,
            ),
            expectedOldValue = 10,
            expectedNewValue = 20,
        )
    }

    @Test
    fun test_update_outerAndNewInnerUpdate() {
        val earlierInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val laterInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 20,
        )

        val outerSourceCell = CellTestUtils.createInputCell(
            initialValue = earlierInnerSourceCell,
        )

        val subjectCell = Cell.switch(outerSourceCell)

        CellTestUtils.verifyUpdatesAsExpected(
            subjectCell = subjectCell,
            inputStimulation = TestInputStimulation.combine(
                outerSourceCell.update(
                    newValue = laterInnerSourceCell,
                ),
                laterInnerSourceCell.update(
                    newValue = 21,
                ),
            ),
            expectedOldValue = 10,
            expectedNewValue = 21,
        )
    }

    @Test
    fun test_update_outerAndOldInnerUpdate() {
        val earlierInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val laterInnerSourceCell = CellTestUtils.createInputCell(
            initialValue = 20,
        )

        val outerSourceCell = CellTestUtils.createInputCell(
            initialValue = earlierInnerSourceCell,
        )

        val subjectCell = Cell.switch(outerSourceCell)

        CellTestUtils.verifyUpdatesAsExpected(
            subjectCell = subjectCell,
            inputStimulation = TestInputStimulation.combine(
                outerSourceCell.update(
                    newValue = laterInnerSourceCell,
                ),
                earlierInnerSourceCell.update(
                    newValue = 11,
                ),
            ),
            expectedOldValue = 10,
            expectedNewValue = 20,
        )
    }
}
