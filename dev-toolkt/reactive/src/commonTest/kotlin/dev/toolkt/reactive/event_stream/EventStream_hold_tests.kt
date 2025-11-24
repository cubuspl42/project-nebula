package dev.toolkt.reactive.event_stream

import dev.toolkt.reactive.EventStream
import dev.toolkt.reactive.hold
import dev.toolkt.reactive.test_utils.TestUtils
import dev.toolkt.reactive.test_utils.cell.CellTestUtils
import dev.toolkt.reactive.test_utils.event_stream.EventStreamTestUtils
import kotlin.test.Test

@Suppress("ClassName")
class EventStream_hold_tests {
    @Test
    fun test_passiveSample_sourceNever() {
        val subjectCell = TestUtils.spawnStatefulEntity {
            EventStream.Never.hold(initialValue = 10)
        }

        CellTestUtils.verifyPassiveSample(
            subjectCell = subjectCell,
            expectedValue = 10,
        )
    }

    @Test
    fun test_passiveSample_initial() {
        val sourceEventStream = EventStreamTestUtils.createInputEventStream<Int>()

        val subjectCell = TestUtils.spawnStatefulEntity {
            sourceEventStream.hold(initialValue = 10)
        }

        CellTestUtils.verifyPassiveSample(
            subjectCell = subjectCell,
            expectedValue = 10,
        )
    }

    @Test
    fun test_passiveSample_afterSourceEmits() {
        val sourceEventStream = EventStreamTestUtils.createInputEventStream<Int>()

        val subjectCell = TestUtils.spawnStatefulEntity {
            sourceEventStream.hold(initialValue = 10)
        }

        TestUtils.stimulateSeparately(
            inputStimulation = sourceEventStream.emit(
                emittedEvent = 11,
            ),
        )

        CellTestUtils.verifyPassiveSample(
            subjectCell = subjectCell,
            expectedValue = 11,
        )
    }

    @Test
    fun test_update() {
        val sourceEventStream = EventStreamTestUtils.createInputEventStream<Int>()

        val subjectCell = TestUtils.spawnStatefulEntity {
            sourceEventStream.hold(initialValue = 10)
        }

        CellTestUtils.verifyUpdatesAsExpected(
            subjectCell = subjectCell,
            inputStimulation = sourceEventStream.emit(
                emittedEvent = 11,
            ),
            expectedOldValue = 10,
            expectedNewValue = 11,
        )
    }
}
