package dev.toolkt.reactive.internal.collections.reactive_set.utils

import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex

class NewContentSetView<ElementT>(
    private val oldContentView: Set<ElementT>,
    private val ongoingSetChange: ReactiveSetVertex.SetChange<ElementT>,
) : AbstractSet<ElementT>() {
    override val size: Int
        get() = oldContentView.size + ongoingSetChange.sizeDelta

    override fun contains(element: ElementT): Boolean = when {
        ongoingSetChange.removedElements.contains(element) -> false
        else -> oldContentView.contains(element) || ongoingSetChange.addedElements.contains(element)
    }

    override fun iterator(): Iterator<ElementT> = asSequence().iterator()

    private fun asSequence(): Sequence<ElementT> = oldContentView.asSequence().filter {
        !ongoingSetChange.removedElements.contains(it)
    } + ongoingSetChange.addedElements.asSequence()
}
