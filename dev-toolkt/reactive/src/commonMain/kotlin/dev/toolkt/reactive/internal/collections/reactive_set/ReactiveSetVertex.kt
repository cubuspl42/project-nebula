package dev.toolkt.reactive.internal.collections.reactive_set

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_set.utils.NewContentSetView

sealed interface ReactiveSetVertex<out ElementT> : ReactiveCollectionVertex<ElementT> {
    data class SetChange<out ElementT>(
        override val addedElements: Set<ElementT>,
        override val removedElements: Set<ElementT>,
    ) : CollectionChange<ElementT> {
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
        ): SetChange<ElementT>? = of(
            addedElements = addedElements.filterTo(mutableSetOf(), predicate),
            removedElements = removedElements.filterTo(mutableSetOf(), predicate),
        )

        val sizeDelta: Int
            get() = addedElements.size - removedElements.size
    }

    interface SetObserver<in ElementT> {
        fun handleChange(
            propagationContext: Transactions.PropagationContext,
            change: SetChange<ElementT>?,
        )
    }

    interface SetObserverHandle : CollectionObserverHandle

    fun registerSetObserver(
        propagationContext: Transactions.PropagationContext,
        observer: SetObserver<ElementT>,
    ): SetObserverHandle

    fun unregisterSetObserver(
        handle: SetObserverHandle,
    )

    companion object {
        fun <ElementT> buildOldBagView(
            oldSetView: Set<ElementT>,
        ): List<TaggedEntry<ElementT>> = oldSetView.map {
            TaggedEntry.ofSetElement(it)
        }
    }

    fun buildContainsVertex(
        propagationContext: Transactions.PropagationContext,
        element: @UnsafeVariance ElementT,
    ): CellVertex<Boolean>

    val ongoingSetChange: SetChange<ElementT>?

    override fun getOldContentView(
        propagationContext: Transactions.PropagationContext,
    ): Set<ElementT>
}

fun <ElementT> ReactiveSetVertex<ElementT>.getNewContentView(
    propagationContext: Transactions.PropagationContext,
): Set<ElementT> {
    val oldContentView = getOldContentView(
        propagationContext = propagationContext,
    )

    return when (val ongoingChange = this.ongoingSetChange) {
        null -> oldContentView

        else -> NewContentSetView(
            oldContentView = oldContentView,
            ongoingSetChange = ongoingChange,
        )
    }
}
