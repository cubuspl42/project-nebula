package dev.toolkt.reactive.test_utils

import dev.toolkt.reactive.internal.Transactions

internal interface TestInputStimulation {
    fun stimulate(
        propagationContext: Transactions.PropagationContext,
    )
}
