package dev.toolkt.reactive.test_utils.cell

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.CommittableVertex
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.CellVertex.Update
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractWarmCellVertex
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex
import dev.toolkt.reactive.test_utils.TestInputStimulation

internal class TestInputCell<ValueT>(
    initialValue: ValueT,
) : Cell<ValueT>() {
    private val _vertex = object : AbstractWarmCellVertex<ValueT>(), CommittableVertex {
        private var _value: ValueT = initialValue

        override fun getOldValue(): ValueT = _value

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

        override fun commit(
            ongoingUpdate: Update<ValueT>?,
        ) {
            if (ongoingUpdate != null) {
                _value = ongoingUpdate.updatedValue
            }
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

    override val vertex: CellVertex<ValueT>
        get() = _vertex
}
