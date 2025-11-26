package dev.toolkt.reactive.internal.collections.reactive_set

import dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices.AbstractFrozenReactiveSetVertex

class PureReactiveSetVertex<ElementT>(
    val elements: Set<ElementT>,
) : AbstractFrozenReactiveSetVertex<ElementT>() {
    override fun getOldContentView(): Set<ElementT> = elements
}
