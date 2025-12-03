package dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.collections.ReactiveTaggedBagVertex
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.getNewValue
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserver
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices.AbstractStatelessWarmReactiveBagVertex

class FusedWarmReactiveBagVertex<ElementT>(
    private val outerBagVertex: ReactiveTaggedBagVertex<Cell<ElementT>>,
) : AbstractStatelessWarmReactiveBagVertex<ElementT>(), CollectionObserver<TaggedEntry<Cell<ElementT>>> {
    private inner class InnerObserver(
        val innerCellVertex: CellVertex<ElementT>,
    ) : CellVertex.Observer<ElementT> {
        private var selfHandle: CellVertex.ObserverHandle? = null

        val isEnabled: Boolean
            get() = selfHandle != null

        /**
         * Handle the change of an inner cell
         */
        override fun handleUpdate(
            propagationContext: Transactions.PropagationContext,
            update: CellVertex.Update<ElementT>?,
        ) {
            val stableInnerCellObserverByTag = this@FusedWarmReactiveBagVertex.stableInnerCellObserverByTag
                ?: throw IllegalStateException("Cell doesn't seem to be active")

            val builtChange = buildChange(
                propagationContext = propagationContext,
                stableInnerCellObserverByTag = stableInnerCellObserverByTag,
                removedInnerCellTags = this@FusedWarmReactiveBagVertex.removedInnerCellTags,
                addedInnerObserverByTag = this@FusedWarmReactiveBagVertex.addedInnerCellObserverByTag,
            )

            exposeAndPossiblyPropagateCorrectedChange(
                propagationContext = propagationContext,
                change = builtChange,
            )
        }

        fun registerUpstream(
            propagationContext: Transactions.PropagationContext,
        ) {
            this.selfHandle = innerCellVertex.registerObserver(
                propagationContext = propagationContext,
                observer = this,
            )
        }

        fun unregisterUpstream() {
            val selfHandle = this.selfHandle
                ?: throw IllegalStateException("The inner observer doesn't seem to be currently registered")

            innerCellVertex.unregisterObserver(
                handle = selfHandle,
            )

            this.selfHandle = null
        }
    }

    private var upstreamOuterBagObserverHandle: CollectionObserverHandle? = null

    private var stableInnerCellObserverByTag: MutableMap<Any?, InnerObserver>? = null

    private var addedInnerCellObserverByTag: Map<Any?, InnerObserver>? = null

    private var removedInnerCellTags: Set<Any?>? = null

    /**
     * Handle the change of the outer reactive bag
     */
    override fun handleChange(
        propagationContext: Transactions.PropagationContext,
        change: CollectionChange<TaggedEntry<Cell<ElementT>>>?,
    ) {
        val stableInnerCellObserverByTag =
            this.stableInnerCellObserverByTag ?: throw IllegalStateException("Cell doesn't seem to be active")

        // Unsubscribe the previously added inner cell observers

        val previousAddedInnerCellObserverByTag = this.addedInnerCellObserverByTag

        this.addedInnerCellObserverByTag = null

        if (previousAddedInnerCellObserverByTag != null) {
            previousAddedInnerCellObserverByTag.forEach { (_, upstreamNewInnerObserver) ->
                upstreamNewInnerObserver.unregisterUpstream()
            }
        }

        // Re-subscribe the previously removed stable inner cell observers

        val previousRemovedInnerCellTags = this.removedInnerCellTags

        this.removedInnerCellTags = null

        if (previousRemovedInnerCellTags != null) {
            previousRemovedInnerCellTags.forEach { removedInnerCellTag ->
                val upstreamRemovedInnerCellObserver = stableInnerCellObserverByTag[removedInnerCellTag]
                    ?: throw IllegalStateException("Can't find removed inner cell observer for tag $removedInnerCellTag")

                upstreamRemovedInnerCellObserver.registerUpstream(
                    propagationContext = propagationContext,
                )
            }
        }

        // Build and propagate the change

        val builtChange: ReactiveBagVertex.BagChange<ElementT>? = when (change) {
            null -> { // The outer change is revoked, (possibly) fall back to the stable inner cell changes
                buildChange(
                    propagationContext = propagationContext,
                    stableInnerCellObserverByTag = stableInnerCellObserverByTag,
                    removedInnerCellTags = null,
                    addedInnerObserverByTag = null,
                )
            }

            else -> { // The outer change is the original or corrected change
                // Unsubscribe from the removed inner cells and remember their tags

                val freshRemovedInnerCellTags = change.removedElements.asSequence().map { removedTaggedInnerCell ->
                    val removedInnerCellTag = removedTaggedInnerCell.tag

                    val removedInnerCellObserver = stableInnerCellObserverByTag[removedInnerCellTag]
                        ?: throw IllegalStateException("Can't find stable inner cell observer for tag $removedInnerCellTag")

                    removedInnerCellObserver.unregisterUpstream()

                    removedInnerCellTag
                }.toSet()

                this.removedInnerCellTags = freshRemovedInnerCellTags

                // Subscribe to the newly added inner cells

                val freshAddedInnerCellObserverByTag = observeNewInnerCells(
                    propagationContext = propagationContext,
                    outerChange = change,
                )

                this.addedInnerCellObserverByTag = freshAddedInnerCellObserverByTag

                buildChange(
                    propagationContext = propagationContext,
                    stableInnerCellObserverByTag = stableInnerCellObserverByTag,
                    removedInnerCellTags = freshRemovedInnerCellTags,
                    addedInnerObserverByTag = freshAddedInnerCellObserverByTag,
                )
            }
        }

        exposeAndPossiblyPropagateCorrectedChange(
            propagationContext = propagationContext,
            change = builtChange,
        )
    }

    override fun activate(
        propagationContext: Transactions.PropagationContext,
    ): CollectionChange<ElementT>? {
        if (upstreamOuterBagObserverHandle != null || this@FusedWarmReactiveBagVertex.stableInnerCellObserverByTag != null || addedInnerCellObserverByTag != null) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        // Observe the outer bag

        this.upstreamOuterBagObserverHandle = outerBagVertex.registerCollectionObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        val taggedStableInnerCells: Collection<TaggedEntry<Cell<ElementT>>> = outerBagVertex.getOldContentView(
            propagationContext
        )
        val ongoingOuterChange: CollectionChange<TaggedEntry<Cell<ElementT>>>? = outerBagVertex.ongoingCollectionChange

        // Determine the set of tags corresponding to the removed inner cells (these shouldn't be observed!)

        val currentlyRemovedInnerCellTags: MutableSet<Any?> = when (ongoingOuterChange) {
            null -> mutableSetOf()
            else -> ongoingOuterChange.removedElements.mapTo(mutableSetOf()) { removedTaggedCell: TaggedEntry<Cell<ElementT>> ->
                removedTaggedCell.tag
            }
        }

        // Observe the stable inner cells (excluding the ones that are being removed)

        val stableInnerCellObserverByTag: MutableMap<Any?, FusedWarmReactiveBagVertex<ElementT>.InnerObserver> =
            observeInnerCells(
                propagationContext = propagationContext,
                taggedInnerCells = taggedStableInnerCells,
                shouldObserve = {
                    it !in currentlyRemovedInnerCellTags
                },
            )

        this.stableInnerCellObserverByTag = stableInnerCellObserverByTag

        // Observe all inner cells that are being added

        val currentlyAddedInnerCellObserverByTag: Map<Any?, FusedWarmReactiveBagVertex<ElementT>.InnerObserver> =
            when (ongoingOuterChange) {
                null -> emptyMap()
                else -> observeNewInnerCells(
                    propagationContext = propagationContext,
                    outerChange = ongoingOuterChange,
                )
            }

        this.addedInnerCellObserverByTag = currentlyAddedInnerCellObserverByTag

        // Build the current sub-changes of the fused bag related to the (non-removed) stable inner cells that are
        // updating

        return buildChange(
            propagationContext = propagationContext,
            stableInnerCellObserverByTag = stableInnerCellObserverByTag,
            removedInnerCellTags = currentlyRemovedInnerCellTags,
            addedInnerObserverByTag = currentlyAddedInnerCellObserverByTag,
        )
    }

    override fun deactivate() {
        val upstreamObserverHandle =
            this.upstreamOuterBagObserverHandle ?: throw IllegalStateException("Vertex doesn't seem to be active")

        val upstreamStableInnerCellObserverByTag =
            this.stableInnerCellObserverByTag ?: throw IllegalStateException("Vertex doesn't seem to be active")

        this.stableInnerCellObserverByTag = null

        val upstreamNewInnerObserverByTag = this.addedInnerCellObserverByTag

        this.addedInnerCellObserverByTag = null

        outerBagVertex.unregisterCollectionObserver(
            handle = upstreamObserverHandle,
        )

        upstreamStableInnerCellObserverByTag.forEach { (_, stableInnerCellObserver) ->
            if (stableInnerCellObserver.isEnabled) {
                stableInnerCellObserver.unregisterUpstream()
            }
        }

        if (upstreamNewInnerObserverByTag != null) {
            upstreamNewInnerObserverByTag.forEach { (_, newInnerCellObserver) ->
                newInnerCellObserver.unregisterUpstream()
            }
        }
    }

    override fun getOldContentView(
        propagationContext: Transactions.PropagationContext,
    ): Collection<ElementT> {
        val stableInnerCellVertices = when (val upstreamStableInnerCellObserverByTag = stableInnerCellObserverByTag) {
            null -> {
                val oldContentView = outerBagVertex.getOldContentView(
                    propagationContext = propagationContext,
                )

                oldContentView.asSequence().map {
                    val stableInnerCell: Cell<ElementT> = it.element

                    stableInnerCell.getVertex(
                        propagationContext = propagationContext,
                    )
                }
            }

            else -> {
                upstreamStableInnerCellObserverByTag.values.asSequence().map { upstreamStableInnerCellObserver ->
                    upstreamStableInnerCellObserver.innerCellVertex
                }
            }
        }

        return stableInnerCellVertices.map { stableInnerCellVertex ->
            stableInnerCellVertex.getOldValue(
                propagationContext = propagationContext,
            )
        }.toList()
    }

    override fun commit(
        ongoingBagChange: CollectionChange<ElementT>?,
    ) {
        val stableInnerCellObserverByTag =
            this.stableInnerCellObserverByTag ?: throw IllegalStateException("Cell doesn't seem to be active")

        val newInnerObserverByTag = this.addedInnerCellObserverByTag

        if (newInnerObserverByTag != null) {
            stableInnerCellObserverByTag.putAll(newInnerObserverByTag)

            this.addedInnerCellObserverByTag = null
        }

        val removedInnerCellTags = this.removedInnerCellTags


        if (removedInnerCellTags != null) {
            removedInnerCellTags.forEach { removedInnerCellTag ->
                stableInnerCellObserverByTag.remove(removedInnerCellTag)
                    ?: throw IllegalStateException("Can't find removed inner cell observer for tag $removedInnerCellTag")
            }

            this.removedInnerCellTags = null
        }
    }

    private fun observeNewInnerCells(
        propagationContext: Transactions.PropagationContext,
        outerChange: CollectionChange<TaggedEntry<Cell<ElementT>>>,
    ): Map<Any?, FusedWarmReactiveBagVertex<ElementT>.InnerObserver> = observeInnerCells(
        propagationContext = propagationContext,
        taggedInnerCells = outerChange.addedElements,
        shouldObserve = { true },
    )

    private inline fun observeInnerCells(
        propagationContext: Transactions.PropagationContext,
        taggedInnerCells: Collection<TaggedEntry<Cell<ElementT>>>,
        shouldObserve: (cellTag: Any?) -> Boolean,
    ): MutableMap<Any?, FusedWarmReactiveBagVertex<ElementT>.InnerObserver> =
        taggedInnerCells.associateTo(mutableMapOf()) { taggedCell: TaggedEntry<Cell<ElementT>> ->
            val innerCellTag = taggedCell.tag
            val innerCell: Cell<ElementT> = taggedCell.element

            val innerCellVertex: CellVertex<ElementT> = innerCell.getVertex(
                propagationContext = propagationContext,
            )

            val newInnerObserver = InnerObserver(
                innerCellVertex = innerCellVertex,
            ).apply {
                if (shouldObserve(innerCellTag)) {
                    registerUpstream(
                        propagationContext = propagationContext,
                    )
                }
            }

            innerCellTag to newInnerObserver
        }

    private fun buildChange(
        propagationContext: Transactions.PropagationContext,
        stableInnerCellObserverByTag: MutableMap<Any?, FusedWarmReactiveBagVertex<ElementT>.InnerObserver>,
        removedInnerCellTags: Set<Any?>?,
        addedInnerObserverByTag: Map<Any?, FusedWarmReactiveBagVertex<ElementT>.InnerObserver>?,
    ): ReactiveBagVertex.BagChange<ElementT>? {
        val mutableAddedElements = mutableListOf<ElementT>()
        val mutableRemovedElements = mutableListOf<ElementT>()

        stableInnerCellObserverByTag.asSequence().mapNotNull { (_, stableInnerCellObserver) ->
            when {
                stableInnerCellObserver.isEnabled -> stableInnerCellObserver.innerCellVertex
                else -> null
            }
        }.forEach { stableInnerCellVertex ->
            when (val stableInnerCellUpdate = stableInnerCellVertex.ongoingUpdate) {
                null -> {}

                else -> {
                    val stableInnerCellOldValue = stableInnerCellVertex.getOldValue(
                        propagationContext = propagationContext,
                    )

                    mutableRemovedElements.add(stableInnerCellOldValue)
                    mutableAddedElements.add(stableInnerCellUpdate.updatedValue)
                }
            }
        }

        // Build the current sub-changes of the fused bag related to the removed inner cells

        removedInnerCellTags?.forEach { removedInnerCellTag ->
            val removedInnerCellObserver = stableInnerCellObserverByTag[removedInnerCellTag]
                ?: throw IllegalStateException("Can't find removed inner cell observer for tag $removedInnerCellTag")

            val removedInnerCellVertex: CellVertex<ElementT> = removedInnerCellObserver.innerCellVertex

            val removedInnerCellOldValue = removedInnerCellVertex.getOldValue(
                propagationContext = propagationContext,
            )

            mutableRemovedElements.add(removedInnerCellOldValue)
        }

        // Build the current sub-changes of the fused bag related to the added inner cells

        addedInnerObserverByTag?.forEach { (_, newInnerCellObserver) ->
            val addedInnerCellVertex: CellVertex<ElementT> = newInnerCellObserver.innerCellVertex

            val addedInnerCellNewValue = addedInnerCellVertex.getNewValue(
                propagationContext = propagationContext,
            )

            mutableAddedElements.add(addedInnerCellNewValue)
        }

        // Merge all the sub-changes to build the current change of the fused reactive bag

        return ReactiveBagVertex.BagChange.of(
            addedElements = mutableAddedElements,
            removedElements = mutableRemovedElements,
        )
    }
}
