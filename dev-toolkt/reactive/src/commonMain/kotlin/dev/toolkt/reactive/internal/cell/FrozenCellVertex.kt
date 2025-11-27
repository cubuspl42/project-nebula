package dev.toolkt.reactive.internal.cell

interface FrozenCellVertex<out ValueT> : CellVertex<ValueT> {
    override val ongoingUpdate: Nothing?

    fun computeFrozenValue(): ValueT
}
