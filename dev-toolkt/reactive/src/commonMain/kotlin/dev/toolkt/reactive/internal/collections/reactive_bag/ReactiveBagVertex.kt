package dev.toolkt.reactive.internal.collections.reactive_bag

import dev.toolkt.reactive.internal.Vertex
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.reactive_set.utils.NewContentSetView

sealed interface ReactiveBagVertex<out ElementT> : Vertex {
    data class Entry<out ElementT>(
        val key: Any?,
        val element: ElementT,
    ) {
        companion object {
            fun <ElementT> ofSetElement(
                element: ElementT,
            ): Entry<ElementT> = Entry(
                key = element,
                element = element,
            )
        }
    }

    data class Change<out ElementT>(
        val addedEntries: Collection<Entry<ElementT>>,
        val removedEntries: Collection<Entry<ElementT>>,
    ) {
        init {
            require(addedEntries.isNotEmpty() || removedEntries.isNotEmpty()) {
                "A change must have at least one added or removed entry."
            }
        }

        companion object {
            fun <ElementT> of(
                addedEntries: Collection<Entry<ElementT>>,
                removedEntries: Collection<Entry<ElementT>>,
            ): Change<ElementT>? = when {
                addedEntries.isEmpty() && removedEntries.isEmpty() -> null

                else -> Change(
                    addedEntries = addedEntries,
                    removedEntries = removedEntries,
                )
            }
        }

        val sizeDelta: Int
            get() = addedEntries.size - removedEntries.size
    }

    fun buildSizeVertex(): CellVertex<Int>

    val ongoingChange: Change<ElementT>?

    fun getOldContentView(): Collection<Entry<ElementT>>
}
