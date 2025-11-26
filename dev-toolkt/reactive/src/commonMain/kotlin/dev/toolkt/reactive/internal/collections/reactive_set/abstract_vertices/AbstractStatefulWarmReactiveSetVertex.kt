package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.Change
import dev.toolkt.reactive.internal.collections.reactive_set.utils.applyTo

abstract class AbstractStatefulWarmReactiveSetVertex<ElementT>(
    initialElements: MutableSet<ElementT>,
) : AbstractWarmReactiveSetVertex<ElementT>() {
    private var _stableElements: MutableSet<ElementT> = initialElements

    final override fun commit(
        ongoingChange: Change<ElementT>?,
    ) {
        if (ongoingChange != null) {
            ongoingChange.applyTo(_stableElements)
        }
    }

    final override fun getOldContentView(): MutableSet<ElementT> = _stableElements
}
