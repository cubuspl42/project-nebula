package dev.toolkt.reactive.test_utils.cell

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.CommittableVertex
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.CellVertex.Update
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractStatefulWarmCellVertex
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractWarmCellVertex
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex
import dev.toolkt.reactive.test_utils.TestInputStimulation

internal class TestInputCell<ValueT>(
    initialValue: ValueT,
) : Cell<ValueT>() {
    private val _vertex = object : AbstractStatefulWarmCellVertex<ValueT>(
        initialValue = initialValue,
    ), CommittableVertex {
        fun exposeAndPropagateUpdatedValue(
            propagationContext: Transactions.PropagationContext,
            updatedValue: ValueT,
        ) {
            exposeAndPropagateUpdate(
                propagationContext = propagationContext,
                update = Update(
                    updatedValue = updatedValue,
                ),
            )
        }

        fun exposeAndPropagateNullUpdate(
            propagationContext: Transactions.PropagationContext,
        ) {
            exposeAndPropagateUpdate(
                propagationContext = propagationContext,
                update = null,
            )
        }
    }

    fun update(
        newValue: ValueT,
    ): TestInputStimulation = object : TestInputStimulation {
        override fun stimulate(
            propagationContext: Transactions.PropagationContext,
        ) {
            _vertex.exposeAndPropagateUpdatedValue(
                propagationContext = propagationContext,
                updatedValue = newValue,
            )
        }
    }

    fun revokeUpdate(): TestInputStimulation = object : TestInputStimulation {
        override fun stimulate(
            propagationContext: Transactions.PropagationContext,
        ) {
            _vertex.exposeAndPropagateNullUpdate(
                propagationContext = propagationContext,
            )
        }
    }

    override val vertex: CellVertex<ValueT>
        get() = _vertex
}
