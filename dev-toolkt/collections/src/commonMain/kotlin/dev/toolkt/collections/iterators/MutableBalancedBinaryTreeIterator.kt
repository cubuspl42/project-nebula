package dev.toolkt.collections.iterators

import dev.toolkt.collections.data_structures.binary_tree.BinaryTree
import dev.toolkt.collections.data_structures.binary_tree.MutableBalancedBinaryTree
import dev.toolkt.collections.data_structures.binary_tree.getInOrderSuccessor
import dev.toolkt.collections.data_structures.binary_tree.getLeftMostDescendant
import dev.toolkt.collections.data_structures.binary_tree.hasInOrderSuccessor
import dev.toolkt.collections.data_structures.binary_tree.isEmpty

internal class MutableBalancedBinaryTreeIterator<out PayloadT, out ColorT> private constructor(
    /**
     * The tree being iterated over.
     */
    private val tree: MutableBalancedBinaryTree<PayloadT, ColorT>,
    /**
     * The handle to the _current_ node, which is a baseline for determining the next node in the iteration order. If
     * it's `null`, it means that the iteration is at its initial point (either `next` hasn't been called yet, or every
     * `next` call was followed by a `remove` call).
     */
    private var currentNodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>?,
    /**
     * Indicates whether the most recent `next` call has already been followed by a `remove` call.
     */
    private var wasNodeRemoved: Boolean,
) : MutableIterator<PayloadT> {
    companion object {
        fun <PayloadT, ColorT> iterate(
            tree: MutableBalancedBinaryTree<PayloadT, ColorT>,
        ): MutableIterator<PayloadT> = MutableBalancedBinaryTreeIterator(
            tree = tree,
            currentNodeHandle = null,
            wasNodeRemoved = false,
        )
    }

    override fun remove() {
        if (wasNodeRemoved) {
            throw IllegalStateException("The most recent `next` call has already been followed by a `remove` call")
        }

        val currentNodeHandle = this.currentNodeHandle ?: throw IllegalStateException("`next` has not been called yet")

        val predecessorHandle = tree.remove(
            nodeHandle = currentNodeHandle,
        )

        this.currentNodeHandle = predecessorHandle
        this.wasNodeRemoved = true
    }

    override fun next(): PayloadT {
        val successorHandle = when (val currentNodeHandle = this.currentNodeHandle) {
            null -> tree.getLeftMostDescendant()
            else -> tree.getInOrderSuccessor(
                nodeHandle = currentNodeHandle,
            )
        } ?: throw NoSuchElementException("The iteration has no next element")

        this.wasNodeRemoved = false
        this.currentNodeHandle = successorHandle

        return tree.getPayload(
            nodeHandle = successorHandle,
        )
    }

    override fun hasNext(): Boolean = when (val currentNodeHandle = this.currentNodeHandle) {
        null -> !tree.isEmpty()
        else -> tree.hasInOrderSuccessor(
            nodeHandle = currentNodeHandle,
        )
    }
}
