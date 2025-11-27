package dev.toolkt.reactive.collections

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.PureReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.WarmReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.FilteredFrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.FilteredWarmReactiveSetVertex

abstract class ReactiveSet<out ElementT> {
    class Const<out ElementT>(
        constElements: Set<ElementT>,
    ) : ReactiveSet<ElementT>() {
        override val vertex: ReactiveSetVertex<ElementT> = PureReactiveSetVertex(
            elements = constElements,
        )
    }

    internal class Ordinary<out ElementT>(
        override val vertex: ReactiveSetVertex<ElementT>,
    ) : ReactiveSet<ElementT>()

    abstract val vertex: ReactiveSetVertex<ElementT>
}

fun <ElementT> ReactiveSet<ElementT>.contains(
    element: @UnsafeVariance ElementT,
): Cell<Boolean> = Cell.Ordinary(
    vertex.buildContainsVertex(element)
)

val <ElementT> ReactiveSet<ElementT>.size: Cell<Int>
    get() = Cell.Ordinary(
        vertex = vertex.buildSizeVertex(),
    )

fun <ElementT> ReactiveSet<ElementT>.filter(
    predicate: (ElementT) -> Boolean,
): ReactiveSet<ElementT> = ReactiveSet.Ordinary(
    vertex = when (val sourceVertex = this.vertex) {
        is FrozenReactiveSetVertex -> FilteredFrozenReactiveSetVertex(
            sourceVertex = sourceVertex,
            predicate = predicate,
        )

        is WarmReactiveSetVertex -> FilteredWarmReactiveSetVertex(
            sourceVertex = sourceVertex,
            predicate = predicate,
        )
    },
)
