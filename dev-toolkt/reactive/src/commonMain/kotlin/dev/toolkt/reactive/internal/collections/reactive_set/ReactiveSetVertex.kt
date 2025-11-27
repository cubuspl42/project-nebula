package dev.toolkt.reactive.internal.collections.reactive_set

import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.utils.NewContentSetView

sealed interface ReactiveSetVertex<out ElementT> : ReactiveCollectionVertex<ElementT> {
    data class Change<out ElementT>(
        val addedElements: Set<ElementT>,
        val removedElements: Set<ElementT>,
    ) {
        init {
            require(addedElements.isNotEmpty() || removedElements.isNotEmpty()) {
                "A Change must have at least one added or removed element."
            }
        }

        companion object {
            fun <ElementT> of(
                addedElements: Set<ElementT>,
                removedElements: Set<ElementT>,
            ): Change<ElementT>? = when {
                addedElements.isEmpty() && removedElements.isEmpty() -> null

                else -> Change(
                    addedElements = addedElements,
                    removedElements = removedElements,
                )
            }
        }

        fun filter(
            predicate: (ElementT) -> Boolean,
        ): Change<ElementT>? = Change.of(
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

    val ongoingChange: Change<ElementT>?

    fun getOldContentView(): Set<ElementT>
}

fun <ElementT> ReactiveSetVertex<ElementT>.getNewContentView(): Set<ElementT> {
    val oldContentView = getOldContentView()

    return when (val ongoingChange = this.ongoingChange) {
        null -> oldContentView

        else -> NewContentSetView(
            oldContentView = oldContentView,
            ongoingChange = ongoingChange,
        )
    }
}
