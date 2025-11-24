package dev.toolkt.reactive.event_stream

import dev.toolkt.reactive.async_test_utils.AsyncTest
import dev.toolkt.reactive.async_test_utils.AsyncTestGroup
import dev.toolkt.reactive.hold
import dev.toolkt.reactive.test_utils.TestUtils
import dev.toolkt.reactive.test_utils.cell.CellTestUtils
import dev.toolkt.reactive.test_utils.cell.JsCellTestUtils
import dev.toolkt.reactive.test_utils.event_stream.EventStreamTestUtils

@Suppress("ClassName")
data object EventStream_hold_garbageCollection_testSuite : AsyncTestGroup() {
    override val tests = listOf(
        collectible_nonObserved_test,
        collectible_observed_test,
    )

    data object collectible_nonObserved_test : AsyncTest() {
        override suspend fun execute() {
            val sourceEventStream = EventStreamTestUtils.createInputEventStream<Int>()

            JsCellTestUtils.ensureCollectible {
                CellTestUtils.spawnStatefulCell {
                    sourceEventStream.hold(initialValue = 10)
                }
            }
        }
    }

    data object collectible_observed_test : AsyncTest() {
        override suspend fun execute() {
            val sourceEventStream = EventStreamTestUtils.createInputEventStream<Int>()

            JsCellTestUtils.ensureCollectible {
                val subjectCell = CellTestUtils.spawnStatefulCell {
                    sourceEventStream.hold(initialValue = 10)
                }

                CellTestUtils.registerNoopObserver(
                    subjectCell = subjectCell,
                )

                subjectCell
            }
        }
    }
}
