package dev.toolkt.reactive.test_utils.cell

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.test_utils.TestInputStimulation

internal class TestInputCell<ValueT>(
    initialValue: ValueT,
) : Cell<ValueT>() {
    fun update(
        newValue: ValueT,
    ): TestInputStimulation = object : TestInputStimulation {
        override fun stimulate(
            propagationContext: Transactions.PropagationContext,
        ) {
            TODO()
        }
    }
}
