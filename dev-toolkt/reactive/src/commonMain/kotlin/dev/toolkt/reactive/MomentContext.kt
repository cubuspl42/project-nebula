package dev.toolkt.reactive

import dev.toolkt.reactive.internal.Transactions

class MomentContext internal constructor(
    internal val propagationContext: Transactions.PropagationContext,
)
