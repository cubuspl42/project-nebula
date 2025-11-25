package dev.toolkt.reactive.internal.cell

import dev.toolkt.reactive.internal.Vertex
import kotlin.jvm.JvmInline

sealed interface CellVertex<out ValueT> : Vertex {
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

fun <ValueT> CellVertex<ValueT>.getNewValue(): ValueT = when (val ongoingUpdate = this.ongoingUpdate) {
    null -> getOldValue()
    else -> ongoingUpdate.updatedValue
}
