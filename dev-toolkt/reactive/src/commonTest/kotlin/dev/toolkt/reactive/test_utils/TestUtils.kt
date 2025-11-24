package dev.toolkt.reactive.test_utils

import dev.toolkt.reactive.MomentContext
import dev.toolkt.reactive.internal.Transactions

internal object TestUtils {
    fun <EntityT> spawnStatefulEntity(
        spawn: context(MomentContext) () -> EntityT,
    ): EntityT = Transactions.execute { propagationContext ->
        with(
            MomentContext(
                propagationContext = propagationContext,
            ),
        ) {
            spawn()
        }
    }

    fun stimulateSeparately(
        inputStimulation: TestInputStimulation,
    ) {
        Transactions.execute { propagationContext ->
            inputStimulation.stimulate(
                propagationContext = propagationContext,
            )
        }
    }
}
