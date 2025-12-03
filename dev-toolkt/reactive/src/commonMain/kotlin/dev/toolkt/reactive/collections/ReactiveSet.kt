package dev.toolkt.reactive.collections

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.MappedWarmReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.PureReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.WarmReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.FilteredFrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.FilteredWarmReactiveSetVertex

interface ReactiveSet<out ElementT> : ReactiveCollection<ElementT> {
    class Const<out ElementT>(
        constElements: Set<ElementT>,
    ) : ReactiveSet<ElementT> {
        override val vertex: ReactiveSetVertex<ElementT> = PureReactiveSetVertex(
            elements = constElements,
        )
    }

    class Ordinary<out ElementT> internal constructor(
        override val vertex: ReactiveSetVertex<ElementT>,
    ) : ReactiveSet<ElementT>

    override val vertex: ReactiveSetVertex<ElementT>
}

fun <ElementT> ReactiveSet<ElementT>.contains(
    element: @UnsafeVariance ElementT,
): Cell<Boolean> = Cell.Ordinary { propagationContext ->
    vertex.buildContainsVertex(
        propagationContext = propagationContext,
        element = element,
    )
}

fun <ElementT, TransformedElementT> ReactiveSet<ElementT>.mapTagged(
    transform: (ElementT) -> TransformedElementT,
): ReactiveTaggedBag<TransformedElementT> = ReactiveTaggedBag.Ordinary(
    taggedVertex = MappedWarmReactiveBagVertex(
        sourceVertex = vertex,
    ) { element ->
        TaggedEntry(
            tag = element,
            element = transform(element),
        )
    },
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
