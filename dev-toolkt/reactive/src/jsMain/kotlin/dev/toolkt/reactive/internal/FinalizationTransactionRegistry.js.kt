package dev.toolkt.reactive.internal

import dev.toolkt.js.FinalizationRegistry

actual object FinalizationTransactionRegistry {
    private val finalizationRegistry = FinalizationRegistry<Transaction<Any?>, Nothing> { transaction ->
        // The FinalizationRegistry API guarantees that the cleanup functions will be called in a separate job, so it's
        // safe to just execute the transaction in-place.
        transaction.execute()
    }

    actual fun register(
        target: Any,
        finalizationTransaction: Transaction<Any?>,
    ) {
        finalizationRegistry.register(
            target = target,
            heldValue = finalizationTransaction,
        )
    }
}
