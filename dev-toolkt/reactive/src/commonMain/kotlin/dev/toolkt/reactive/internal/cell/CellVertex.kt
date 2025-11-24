package dev.toolkt.reactive.internal.cell

import kotlin.jvm.JvmInline

sealed interface CellVertex<out ValueT> {
    @JvmInline
    value class Update<out ValueT>(
        val updatedValue: ValueT,
    ) {
        fun <TransformedValueT> map(
            transform: (ValueT) -> TransformedValueT,
        ): Update<TransformedValueT> = Update(
            updatedValue = transform(updatedValue),
        )
    }

    val ongoingUpdate: Update<ValueT>?

    fun getOldValue(): ValueT
}
