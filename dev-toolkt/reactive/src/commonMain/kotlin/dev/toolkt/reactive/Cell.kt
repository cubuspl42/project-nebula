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

abstract class Cell<out ValueT> {
    class Const<out ValueT>(
        constValue: ValueT,
    ) : Cell<ValueT>() {
        override val vertex: CellVertex<ValueT> = PureCellVertex(
            value = constValue,
        )
    }

    internal class Ordinary<out ValueT>(
        override val vertex: CellVertex<ValueT>,
    ) : Cell<ValueT>()

    sealed interface Notification<out ValueT>

    sealed interface UpdateNotification<out ValueT> : Notification<ValueT> {
        companion object {
            fun <ValueT : Any> of(
                updatedValue: ValueT,
                isFreezing: Boolean,
            ): UpdateNotification<ValueT> = when {
                isFreezing -> FreezingUpdateNotification(
                    updatedFrozenValue = updatedValue,
                )

                else -> IntermediateUpdateNotification(
                    updatedValue = updatedValue,
                )
            }
        }

        val updatedValue: ValueT
    }

    sealed interface FreezeNotification<out ValueT> : Notification<ValueT> {
        companion object {
            fun <ValueT : Any> of(
                updatedValue: ValueT?,
            ): FreezeNotification<ValueT> = when {
                updatedValue != null -> FreezingUpdateNotification(
                    updatedValue,
                )

                else -> LateFreezeNotification
            }
        }
    }

    data class IntermediateUpdateNotification<out ValueT>(
        override val updatedValue: ValueT,
    ) : UpdateNotification<ValueT>

    data class FreezingUpdateNotification<out ValueT>(
        val updatedFrozenValue: ValueT,
    ) : UpdateNotification<ValueT>, FreezeNotification<ValueT> {
        override val updatedValue: ValueT
            get() = updatedFrozenValue
    }

    data object LateFreezeNotification : FreezeNotification<Nothing>

    interface Observer<ValueT> {
        fun handleNotification(
            notification: Notification<ValueT>,
        )
    }

    interface BasicObserver<ValueT> {
        fun handleUpdate(
            updatedValue: ValueT,
        )

        fun handleFreeze()
    }

    interface Observation {
        fun cancel()
    }

    companion object {
        fun <ValueT1, ValueT2, ResultT> map2(
            cell1: Cell<ValueT1>,
            cell2: Cell<ValueT2>,
            transform: (ValueT1, ValueT2) -> ResultT,
        ): Cell<ResultT> {
            val sourceVertex1 = cell1.vertex
            val sourceVertex2 = cell2.vertex

            return Cell.Ordinary(
                vertex = when {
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
                },
            )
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
        ): Cell<ValueT> = when (val outerSourceVertex = outerCell.vertex) {
            is FrozenCellVertex -> outerSourceVertex.computeFrozenValue()

            is WarmCellVertex -> Ordinary(
                vertex = SwitchedCellVertex(
                    outerSourceVertex,
                ),
            )
        }

        fun <ValueT> divert(
            outerCell: Cell<EventStream<ValueT>>,
        ): EventStream<ValueT> = TODO()
    }

    abstract val vertex: CellVertex<ValueT>
}

fun <ValueT> Cell<ValueT>.observe(
    observer: Cell.Observer<ValueT>,
): Cell.Observation? = TODO()

fun <ValueT> Cell<ValueT>.observe(
    observer: Cell.BasicObserver<ValueT>,
): Cell.Observation? = TODO()

context(momentContext: MomentContext) fun <ValueT> Cell<ValueT>.sample(): ValueT = TODO()

fun <ValueT, TransformedValueT> Cell<ValueT>.map(
    transform: (ValueT) -> TransformedValueT,
): Cell<TransformedValueT> = Cell.Ordinary(
    vertex = when (val sourceVertex = this.vertex) {
        is FrozenCellVertex -> MappedFrozenCellVertex(
            sourceVertex = sourceVertex,
            transform = transform,
        )

        is WarmCellVertex -> MappedWarmCellVertex(
            sourceVertex = sourceVertex,
            transform = transform,
        )
    }
)

// TODO: Optimize this
val <ValueT> Cell<ValueT>.newValues: EventStream<ValueT>
    get() = updatedValues

val <ValueT> Cell<ValueT>.updatedValues: EventStream<ValueT>
    get() = TODO()
