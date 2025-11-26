package dev.toolkt.reactive.internal.collections.reactive_set.utils

class FilteredSetView<ElementT>(
    private val baseSet: Set<ElementT>,
    private val predicate: (ElementT) -> Boolean,
) : AbstractSet<ElementT>() {
    override val size: Int
        get() = baseSet.count(predicate)

    override fun contains(element: ElementT): Boolean = when {
        !predicate(element) -> false
        else -> baseSet.contains(element)
    }

    override fun iterator(): Iterator<ElementT> = asSequence().iterator()

    private fun asSequence(): Sequence<ElementT> = baseSet.asSequence().filter(predicate)
}
