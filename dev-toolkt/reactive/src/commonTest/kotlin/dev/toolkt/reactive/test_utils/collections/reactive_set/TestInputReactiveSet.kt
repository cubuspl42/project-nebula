package dev.toolkt.reactive.test_utils.collections.reactive_set

import dev.toolkt.reactive.collections.ReactiveSet
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetChange
import dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices.AbstractStatefulWarmReactiveSetVertex
import dev.toolkt.reactive.test_utils.TestInputStimulation

internal class TestInputReactiveSet<ElementT>(
    initialElements: Set<ElementT>,
) : ReactiveSet<ElementT> {
    private val _vertex = object : AbstractStatefulWarmReactiveSetVertex<ElementT>(
        initialElements = initialElements.toMutableSet(),
    ) {
        fun change(
            propagationContext: Transactions.PropagationContext,
            elementsToAdd: Set<ElementT>,
            elementsToRemove: Set<ElementT>,
        ) {
            if (ongoingSetChange != null) {
                throw IllegalStateException("Another change is already ongoing")
            }

            _change(
                propagationContext = propagationContext,
                elementsToAdd = elementsToAdd,
                elementsToRemove = elementsToRemove,
            )
        }

        fun correctChange(
            propagationContext: Transactions.PropagationContext,
            correctedElementsToAdd: Set<ElementT>,
            correctedElementsToRemove: Set<ElementT>,
        ) {
            if (ongoingSetChange == null) {
                throw IllegalStateException("No ongoing change to correct")
            }

            _change(
                propagationContext = propagationContext,
                elementsToAdd = correctedElementsToAdd,
                elementsToRemove = correctedElementsToRemove,
            )
        }

        fun revokeChange(
            propagationContext: Transactions.PropagationContext,
        ) {
            if (ongoingSetChange == null) {
                throw IllegalStateException("No ongoing change to revoke")
            }

            exposeAndPropagateChange(
                propagationContext = propagationContext,
                change = null,
            )
        }

        private fun _change(
            propagationContext: Transactions.PropagationContext,
            elementsToAdd: Set<ElementT>,
            elementsToRemove: Set<ElementT>,
        ) {
            val intersection = elementsToAdd.intersect(elementsToRemove)

            if (intersection.isNotEmpty()) {
                throw IllegalArgumentException("Elements cannot be both added and removed: $intersection")
            }

            val oldContentView = getOldContentView(
                propagationContext = propagationContext,
            )

            if (elementsToAdd.any { oldContentView.contains(it) }) {
                throw IllegalArgumentException("New elements contain elements already present in the set")
            }

            if (elementsToRemove.any { !oldContentView.contains(it) }) {
                throw IllegalArgumentException("Elements to remove contain elements not present in the set")
            }

            exposeAndPropagateChange(
                propagationContext = propagationContext,
                change = SetChange(
                    addedElements = elementsToAdd,
                    removedElements = elementsToRemove,
                ),
            )
        }
    }

    fun change(
        elementsToAdd: Set<ElementT>,
        elementsToRemove: Set<ElementT>,
    ): TestInputStimulation = object : TestInputStimulation {
        override fun stimulate(
            propagationContext: Transactions.PropagationContext,
        ) {
            _vertex.change(
                propagationContext = propagationContext,
                elementsToAdd = elementsToAdd,
                elementsToRemove = elementsToRemove,
            )
        }
    }

    fun correctChange(
        correctedElementsToAdd: Set<ElementT>,
        correctedElementsToRemove: Set<ElementT>,
    ): TestInputStimulation = object : TestInputStimulation {
        override fun stimulate(
            propagationContext: Transactions.PropagationContext,
        ) {
            _vertex.correctChange(
                propagationContext = propagationContext,
                correctedElementsToAdd = correctedElementsToAdd,
                correctedElementsToRemove = correctedElementsToRemove,
            )
        }
    }

    fun revokeChange(): TestInputStimulation = object : TestInputStimulation {
        override fun stimulate(
            propagationContext: Transactions.PropagationContext,
        ) {
            _vertex.revokeChange(
                propagationContext = propagationContext,
            )
        }
    }

    override val vertex: ReactiveSetVertex<ElementT>
        get() = _vertex
}
