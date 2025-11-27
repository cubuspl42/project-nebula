package dev.toolkt.reactive.internal.collections.reactive_set

import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.utils.NewContentSetView

sealed interface ReactiveSetVertex<out ElementT> : ReactiveCollectionVertex<ElementT> {
    data class SetChange<out ElementT>(
        val addedElements: Set<ElementT>,
        val removedElements: Set<ElementT>,
    ) {
        init {
            require(addedElements.isNotEmpty() || removedElements.isNotEmpty()) {
                "A SetChange must have at least one added or removed element."
            }
        }

        companion object {
            fun <ElementT> of(
                addedElements: Set<ElementT>,
                removedElements: Set<ElementT>,
            ): SetChange<ElementT>? = when {
                addedElements.isEmpty() && removedElements.isEmpty() -> null

                else -> SetChange(
                    addedElements = addedElements,
                    removedElements = removedElements,
                )
            }
        }

        fun filter(
            predicate: (ElementT) -> Boolean,
        ): SetChange<ElementT>? = SetChange.of(
            addedElements = addedElements.filterTo(mutableSetOf(), predicate),
            removedElements = removedElements.filterTo(mutableSetOf(), predicate),
        )

        val sizeDelta: Int
            get() = addedElements.size - removedElements.size
    }

    fun asReactiveBagVertex(): ReactiveBagVertex<ElementT>

    fun buildContainsVertex(
        element: @UnsafeVariance ElementT,
    ): CellVertex<Boolean>

    val ongoingSetChange: SetChange<ElementT>?

    fun getOldContentView(): Set<ElementT>
}

fun <ElementT> ReactiveSetVertex<ElementT>.getNewContentView(): Set<ElementT> {
    val oldContentView = getOldContentView()

    return when (val ongoingChange = this.ongoingSetChange) {
        null -> oldContentView

        else -> NewContentSetView(
            oldContentView = oldContentView,
            ongoingSetChange = ongoingChange,
        )
    }
}
