package dev.toolkt.reactive.internal.collections.reactive_bag

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetChange

interface ReactiveBagVertex<out ElementT> : ReactiveCollectionVertex<ElementT> {
    data class BagChange<out ElementT>(
        val addedEntries: Collection<TaggedEntry<ElementT>>,
        val removedEntries: Collection<TaggedEntry<ElementT>>,
    ) {
        companion object {
            fun <ElementT> ofSetChange(
                setChange: SetChange<ElementT>,
            ): BagChange<ElementT> = BagChange(
                addedEntries = setChange.addedElements.map {
                    TaggedEntry.ofSetElement(it)
                },
                removedEntries = setChange.removedElements.map {
                    TaggedEntry.ofSetElement(it)
                },
            )

            fun <ElementT> of(
                addedEntries: Collection<TaggedEntry<ElementT>>,
                removedEntries: Collection<TaggedEntry<ElementT>>,
            ): BagChange<ElementT>? = when {
                addedEntries.isEmpty() && removedEntries.isEmpty() -> null

                else -> BagChange(
                    addedEntries = addedEntries,
                    removedEntries = removedEntries,
                )
            }
        }

        init {
            require(addedEntries.isNotEmpty() || removedEntries.isNotEmpty()) {
                "A change must have at least one added or removed entry."
            }
        }

        fun <TransformedElementT> map(
            transform: (ElementT) -> TransformedElementT,
        ): BagChange<TransformedElementT> = BagChange(
            addedEntries = addedEntries.map { it.map(transform) },
            removedEntries = removedEntries.map { it.map(transform) },
        )

        val sizeDelta: Int
            get() = addedEntries.size - removedEntries.size
    }

    interface BagObserver<in ElementT> {
        fun handleChange(
            propagationContext: Transactions.PropagationContext,
            change: BagChange<ElementT>?,
        )
    }

    interface BagObserverHandle

    fun registerBagObserver(
        propagationContext: Transactions.PropagationContext,
        observer: BagObserver<ElementT>,
    ): BagObserverHandle

    fun unregisterBagObserver(
        handle: BagObserverHandle,
    )

    val ongoingBagChange: BagChange<ElementT>?

    fun getOldBagView(): Collection<TaggedEntry<ElementT>>
}
