package dev.toolkt.reactive.test_utils.cell

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.MomentContext
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex
import dev.toolkt.reactive.test_utils.TestInputStimulation
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

internal object CellTestUtils {
    fun <ValueT> createInputCell(
        initialValue: ValueT,
    ): TestInputCell<ValueT> = TestInputCell(
        initialValue = initialValue,
    )

    /**
     * Spawn a stateful cell, not expecting it to update during spawn.
     */
    fun <ValueT : Any> spawnStatefulCell(
        spawn: context(MomentContext) () -> Cell<ValueT>,
    ): Cell<ValueT> = Transactions.execute { propagationContext ->

        val subjectCell = with(
            MomentContext(
                propagationContext = propagationContext,
            ),
        ) {
            spawn()
        }

        val ongoingUpdate = subjectCell.vertex.ongoingUpdate

        assertNull(
            actual = ongoingUpdate,
            message = "Spawned subject cell has an ongoing update unexpectedly",
        )

        return@execute subjectCell
    }

    /**
     * Spawn a stateful cell, expecting it to update during spawn to [expectedUpdatedValue].
     */
    fun <ValueT> spawnStatefulCellUpdating(
        inputStimulation: TestInputStimulation? = null,
        expectedOldValue: ValueT,
        expectedUpdatedValue: ValueT,
        spawn: context(MomentContext) () -> Cell<ValueT>,
    ): Cell<ValueT> = Transactions.execute { propagationContext ->
        inputStimulation?.stimulate(
            propagationContext = propagationContext,
        )

        val subjectCell = with(
            MomentContext(
                propagationContext = propagationContext,
            ),
        ) {
            spawn()
        }

        val subjectVertex = subjectCell.vertex

        val sampledOldValue = subjectVertex.getOldValue()

        assertEquals(
            expected = expectedOldValue,
            actual = sampledOldValue,
            message = "Spawned subject cell's old value did not match expected old value",
        )

        val ongoingUpdate = subjectVertex.ongoingUpdate

        assertNotNull(
            actual = ongoingUpdate,
            message = "Spawned subject cell has no ongoing update unexpectedly",
        )

        assertEquals(
            expected = expectedUpdatedValue,
            actual = ongoingUpdate.updatedValue,
        )

        return@execute subjectCell
    }


    fun <ValueT> verifySample(
        subjectCell: Cell<ValueT>,
        expectedValue: ValueT,
    ) {
        val subjectVertex = subjectCell.vertex

        val sampledValue = Transactions.execute {
            subjectVertex.getOldValue()
        }

        assertEquals(
            expected = expectedValue,
            actual = sampledValue,
            message = "Sampled value of subject cell did not yield the expected value",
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
        verifyReceivedVertexUpdate(
            subjectCell = subjectCell,
            inputStimulation = inputStimulation,
            expectedOldValue = expectedOldValue,
            expectedUpdate = CellVertex.Update(
                updatedValue = expectedNewValue,
            ),
        )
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
        verifyReceivedVertexUpdate(
            subjectCell = subjectCell,
            inputStimulation = inputStimulation,
            expectedOldValue = expectedUnaffectedValue,
            expectedUpdate = null,
        )
    }

    private fun <ValueT> verifyReceivedVertexUpdate(
        subjectCell: Cell<ValueT>,
        inputStimulation: TestInputStimulation,
        expectedOldValue: ValueT,
        expectedUpdate: CellVertex.Update<ValueT>?,
    ) {
        val subjectCellVertex = subjectCell.vertex

        assertIs<WarmCellVertex<ValueT>>(
            value = subjectCellVertex,
            message = "Subject cell vertex is already frozen",
        )

        var receivedUpdate: CellVertex.Update<ValueT>? = null

        Transactions.execute { propagationContext ->
            subjectCellVertex.registerObserver(
                propagationContext = propagationContext,
                observer = object : WarmCellVertex.Observer<ValueT> {
                    override fun handleUpdate(
                        propagationContext: Transactions.PropagationContext,
                        update: CellVertex.Update<ValueT>?,
                    ) {
                        receivedUpdate = update
                    }
                },
            )
        }

        val preSampledValue = Transactions.execute {
            subjectCellVertex.getOldValue()
        }

        assertEquals(
            expected = expectedOldValue,
            actual = preSampledValue,
            message = "Pre-update sampled value mismatch",
        )

        val intraSampledValue = Transactions.execute(
            propagate = { processingContext ->
                inputStimulation.stimulate(
                    propagationContext = processingContext,
                )

                subjectCellVertex.getOldValue()
            },
        )

        assertEquals(
            expected = expectedUpdate,
            actual = receivedUpdate,
            message = "Received update mismatch",
        )

        assertEquals(
            expected = expectedOldValue,
            actual = intraSampledValue,
            message = "Intra-update sampled value mismatch",
        )

        val postSampledValue = Transactions.execute {
            subjectCellVertex.getOldValue()
        }

        val expectedNewValue = when (expectedUpdate) {
            null -> expectedOldValue
            else -> expectedUpdate.updatedValue
        }

        assertEquals(
            expected = expectedNewValue,
            actual = postSampledValue,
            message = "Post-update sampled value mismatch",
        )
    }

    fun <ValueT> registerNoopObserver(
        subjectCell: Cell<ValueT>,
    ) {
        val subjectCellVertex = subjectCell.vertex as? WarmCellVertex<ValueT>
            ?: throw IllegalStateException("Subject cell vertex is already frozen")

        Transactions.execute { propagationContext ->
            subjectCellVertex.registerObserver(
                propagationContext = propagationContext,
                observer = object : WarmCellVertex.Observer<ValueT> {
                    override fun handleUpdate(
                        propagationContext: Transactions.PropagationContext,
                        update: CellVertex.Update<ValueT>?,
                    ) {
                    }
                },
            )
        }
    }
}
