package dev.toolkt.reactive

import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.FrozenCellVertex
import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex
import dev.toolkt.reactive.internal.cell.operated_vertices.Mapped2FrozenCellVertex
import dev.toolkt.reactive.internal.cell.operated_vertices.Mapped2WarmCellVertex
import dev.toolkt.reactive.internal.cell.operated_vertices.MappedFrozenCellVertex
import dev.toolkt.reactive.internal.cell.operated_vertices.MappedWarmCellVertex
import dev.toolkt.reactive.internal.cell.operated_vertices.SwitchedCellVertex

interface Cell<out ValueT> {
    fun getVertex(): CellVertex<ValueT>

    class Const<out ValueT>(
        constValue: ValueT,
    ) : Cell<ValueT> {
        private val pureVertex = PureCellVertex(
            value = constValue,
        )

        override fun getVertex(): CellVertex<ValueT> = pureVertex
    }

    class Ordinary<out ValueT> internal constructor(
        buildVertex: () -> CellVertex<ValueT>,
    ) : Cell<ValueT> {
        private val cachedVertex by lazy(buildVertex)

        override fun getVertex(): CellVertex<ValueT> = cachedVertex
    }

    companion object {
        fun <ValueT1, ValueT2, ResultT> map2(
            cell1: Cell<ValueT1>,
            cell2: Cell<ValueT2>,
            transform: (ValueT1, ValueT2) -> ResultT,
        ): Cell<ResultT> {
            val sourceVertex1 = cell1.getVertex()
            val sourceVertex2 = cell2.getVertex()

            return Cell.Ordinary {
                when {
                    sourceVertex1 is FrozenCellVertex && sourceVertex2 is FrozenCellVertex -> Mapped2FrozenCellVertex(
                        sourceVertex1 = sourceVertex1,
                        sourceVertex2 = sourceVertex2,
                        transform = transform,
                    )

                    else -> Mapped2WarmCellVertex(
                        sourceVertex1 = sourceVertex1,
                        sourceVertex2 = sourceVertex2,
                        transform = transform,
                    )
                }
            }
        }

        fun <ValueT1, ValueT2, ValueT3, ResultT> map3(
            cell1: Cell<ValueT1>,
            cell2: Cell<ValueT2>,
            cell3: Cell<ValueT3>,
            transform: (ValueT1, ValueT2, ValueT3) -> ResultT,
        ): Cell<ResultT> = TODO()

        fun <ValueT1, ValueT2, ValueT3, ValueT4, ResultT> map4(
            cell1: Cell<ValueT1>,
            cell2: Cell<ValueT2>,
            cell3: Cell<ValueT3>,
            cell4: Cell<ValueT4>,
            transform: (ValueT1, ValueT2, ValueT3, ValueT4) -> ResultT,
        ): Cell<ResultT> = TODO()

        fun <ValueT> of(
            value: ValueT,
        ): Cell<ValueT> = TODO()

        context(momentContext: MomentContext) fun <ValueT> define(
            initialValue: ValueT,
            newValues: EventStream<ValueT>,
        ): Cell<ValueT> = newValues.hold(
            initialValue = initialValue,
        )

        fun <ValueT> switch(
            outerCell: Cell<Cell<ValueT>>,
        ): Cell<ValueT> = when (val outerSourceVertex = outerCell.getVertex()) {
            is FrozenCellVertex -> outerSourceVertex.computeFrozenValue()

            is WarmCellVertex -> Ordinary {
                SwitchedCellVertex(
                    outerSourceVertex,
                )
            }
        }

        fun <ValueT> divert(
            outerCell: Cell<EventStream<ValueT>>,
        ): EventStream<ValueT> = TODO()
    }
}

context(momentContext: MomentContext) fun <ValueT> Cell<ValueT>.sample(): ValueT = TODO()

fun <ValueT, TransformedValueT> Cell<ValueT>.map(
    transform: (ValueT) -> TransformedValueT,
): Cell<TransformedValueT> = Cell.Ordinary {
    when (val sourceVertex = this.getVertex()) {
        is FrozenCellVertex -> MappedFrozenCellVertex(
            sourceVertex = sourceVertex,
            transform = transform,
        )

        is WarmCellVertex -> MappedWarmCellVertex(
            sourceVertex = sourceVertex,
            transform = transform,
        )
    }
}
