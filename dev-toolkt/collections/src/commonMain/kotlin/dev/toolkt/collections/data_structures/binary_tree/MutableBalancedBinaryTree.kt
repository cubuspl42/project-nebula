package dev.toolkt.collections.data_structures.binary_tree

import dev.toolkt.collections.data_structures.binary_tree.balancing_strategies.red_black.RedBlackColor
import dev.toolkt.collections.data_structures.binary_tree.balancing_strategies.red_black.RedBlackTreeBalancingStrategy
import dev.toolkt.core.utils.iterable.uncons

/**
 * A generic balanced **ordered** binary tree that supports adding, removing and updating the payloads, while
 * guaranteeing that the tree remains balanced. See [BinaryTree] for the read-only interface.
 *
 * Maintaining balance (by definition) implies that the only meaningful aspect of the tree is its in-order traversal
 * sequence (now simply called _order_), hence "ordered binary tree". At the same time, this interface doesn't put any
 * constraints on the nature of this order. In particular, the order may or may not be a function of the payloads.
 *
 * @param PayloadT The type of the payload stored in the tree's nodes
 * @param ColorT The type of the color stored in the tree's nodes. The exact meaning of "color" depends on the specific
 * balancing strategy.
 */
interface MutableBalancedBinaryTree<PayloadT, ColorT> : BalancedBinaryTree<PayloadT, ColorT> {
    companion object {
        /**
         * Creates mutable red-black tree, taking ownership of the given [internalTree].
         *
         * @param internalTree Binary tree that's assumed to be balanced according to the [RedBlackTreeBalancingStrategy].
         * The ownership of this tree is transferred to the [MutableBalancedBinaryTree] object being created. The
         * constructed object will not behave correctly if this tree is not properly balanced or if the ownership is not
         * truly transferred.
         */
        internal fun <PayloadT> internalizeRedBlack(
            internalTree: MutableBinaryTree<PayloadT, RedBlackColor>,
        ): MutableBalancedBinaryTree<PayloadT, RedBlackColor> = MutableBalancedBinaryTreeImpl.internalize(
            internalTree = internalTree,
            balancingStrategy = RedBlackTreeBalancingStrategy(),
        )

        /**
         * Creates an empty mutable red-black tree.
         */
        fun <PayloadT> createRedBlack(): MutableBalancedBinaryTree<PayloadT, RedBlackColor> =
            MutableBalancedBinaryTreeImpl.internalize(
                internalTree = MutableBinaryTree.create(),
                balancingStrategy = RedBlackTreeBalancingStrategy(),
            )
    }

    /**
     * Set the payload of the node corresponding to the given [nodeHandle].
     */
    fun setPayload(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
        payload: PayloadT,
    )

    /**
     * Insert a new node with the given [payload] at the given free [location].
     *
     * May result in the tree re-balancing.
     *
     * @return A handle to the new inserted node
     * @throws IllegalArgumentException if the location is taken
     */
    fun insert(
        location: BinaryTree.Location<PayloadT, ColorT>,
        payload: PayloadT,
    ): BinaryTree.NodeHandle<PayloadT, ColorT>

    /**
     * Removes a node corresponding to the given [nodeHandle] from the tree without otherwise affecting the tree's order.
     *
     * May result in the tree re-balancing.
     *
     * @throws IllegalArgumentException if the node is not a leaf
     * @return The node handle to the predecessor of the removed node, or `null` if the removed node had no predecessor
     */
    fun remove(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
    ): BinaryTree.NodeHandle<PayloadT, ColorT>?
}

tailrec fun <PayloadT, ColorT> MutableBalancedBinaryTree<PayloadT, ColorT>.insertAll(
    location: BinaryTree.Location<PayloadT, ColorT>,
    payloads: List<PayloadT>,
) {
    val (firstPayload, trailingPayloads) = payloads.uncons() ?: return

    val insertedNodeHandle = insert(
        location = location,
        payload = firstPayload,
    )

    insertAll(
        location = getNextInOrderFreeLocation(
            nodeHandle = insertedNodeHandle,
            side = BinaryTree.Side.Right,
        ),
        payloads = trailingPayloads,
    )
}

fun <PayloadT, ColorT> MutableBalancedBinaryTree<PayloadT, ColorT>.takeOut(
    nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
): PayloadT {
    val takenPayload = getPayload(nodeHandle = nodeHandle)

    remove(nodeHandle = nodeHandle)

    return takenPayload
}

fun <PayloadT, ColorT> MutableBalancedBinaryTree<PayloadT, ColorT>.insertRelative(
    nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
    side: BinaryTree.Side,
    payload: PayloadT,
): BinaryTree.NodeHandle<PayloadT, ColorT> {
    val location = getNextInOrderFreeLocation(
        nodeHandle = nodeHandle,
        side = side,
    )

    return insert(
        location = location,
        payload = payload,
    )
}
