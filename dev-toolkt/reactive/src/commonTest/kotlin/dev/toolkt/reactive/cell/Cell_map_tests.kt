package dev.toolkt.reactive.cell

import dev.toolkt.reactive.map
import dev.toolkt.reactive.test_utils.cell.CellTestUtils
import kotlin.test.Ignore
import kotlin.test.Test

@Suppress("ClassName")
class Cell_map_tests {
    @Test
    @Ignore // TODO: Implement `Cell.map`
    fun test_passiveSample() {
        val sourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val subjectCell = sourceCell.map { it.toString() }

        CellTestUtils.verifyPassiveSample(
            subjectCell = subjectCell,
            expectedValue = "10",
        )
    }

    @Test
    @Ignore // TODO: Implement `Cell.map`
    fun test_update() {
        val sourceCell = CellTestUtils.createInputCell(
            initialValue = 10,
        )

        val subjectCell = sourceCell.map { it.toString() }

        CellTestUtils.verifyUpdatesAsExpected(
            subjectCell = subjectCell,
            inputStimulation = sourceCell.update(
                newValue = 11,
            ),
            expectedOldValue = "10",
            expectedNewValue = "11",
        )
    }
}
