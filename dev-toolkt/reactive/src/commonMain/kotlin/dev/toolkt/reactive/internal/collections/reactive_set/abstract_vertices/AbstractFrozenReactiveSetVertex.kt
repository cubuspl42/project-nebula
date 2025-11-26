package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex

abstract class AbstractFrozenReactiveSetVertex<ElementT> : FrozenReactiveSetVertex<ElementT> {
    final override val ongoingChange: Nothing?
        get() = null
}
