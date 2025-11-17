package dev.toolkt.collections.data_structures.binary_tree

/**
 * A generic balanced binary tree that supports direct, unconstrained manipulation of the tree's structure, while
 * guaranteeing that it remains internally consistent. See [BinaryTree] for the read-only interface. See
 * [MutableBalancedBinaryTree] for the interface for a balanced ordered binary tree.
 *
 * The structure of the tree can be manipulated arbitrarily. It's up to the user to guarantee that the tree structure
 * doesn't break auxiliary constraints, if present. In particular, if the tree is an ordered binary tree balanced
 * according to a certain balancing strategy, then it's up to the user to correctly use the provided operations
 * (rotations in particular) as required by the given strategy.
 *
 * @param PayloadT The type of the payload stored in the tree's nodes
 * @param ColorT The type of the color stored in the tree's nodes. The exact meaning of "color" is unspecified.
 */
interface MutableBinaryTree<PayloadT, ColorT> : BinaryTree<PayloadT, ColorT> {
    companion object {
        /**
         * Creates an empty [MutableBinaryTree] instance.
         */
        fun <PayloadT, ColorT> create(): MutableBinaryTree<PayloadT, ColorT> =
            MutableBinaryTreeImpl.create()
    }

    /**
     * Set the payload of the node corresponding to the given [nodeHandle].
     */
    fun setPayload(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
        payload: PayloadT,
    )

    /**
     * Set the color of the node corresponding to the given [nodeHandle] to [newColor]
     */
    fun setColor(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
        newColor: ColorT,
    )

    /**
     * Attach a new leaf with the given [payload] and [color] at the given free [location].
     *
     * @return A handle to the attached leaf
     * @throws IllegalArgumentException if the location is taken
     */
    fun attach(
        location: BinaryTree.Location<PayloadT, ColorT>,
        payload: PayloadT,
        color: ColorT,
    ): BinaryTree.NodeHandle<PayloadT, ColorT>

    /**
     * Remove the leaf corresponding to the given [leafHandle] from the tree.
     *
     * @throws IllegalArgumentException if the node is not really a leaf
     * @return The location where the leaf was before being cut off
     */
    fun cutOff(
        leafHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
    ): BinaryTree.Location<PayloadT, ColorT>

    /**
     * Remove a node corresponding to the given [nodeHandle] from the tree by replacing it with its only child.
     *
     * @throws IllegalArgumentException if the node is a leaf or has two children
     * @return A handle to the elevated child of the removed node
     */
    fun collapse(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
    ): BinaryTree.NodeHandle<PayloadT, ColorT>

    /**
     * Remove a node corresponding to the given [nodeHandle] from the tree by replacing it with its only child on the
     * given [side].
     *
     * @throws IllegalArgumentException if the node is a leaf, has one child (but on the other side), or has two children
     * @return A handle to the in-order neighbour descendant on the given [side]
     */
    fun collapse(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
        side: BinaryTree.Side,
    ): BinaryTree.NodeHandle<PayloadT, ColorT>

    /**
     * Swap the node corresponding to the [nodeHandle] with its in-order neighbour descendant on the given [side].
     *
     * Doesn't affect the colors from the tree's structure perspective, meaning that the first node will have the second
     * node's original color after the swap and the second node will have the first node's original color.
     *
     * Both nodes will still be reachable by their original handles after the swap.
     *
     * @throws IllegalStateException if the node doesn't have any children on the given [side]
     * @return A handle to the in-order neighbour descendant on the given [side] that the [nodeHandle] was swapped with
     */
    fun swap(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
        side: BinaryTree.Side,
    ): BinaryTree.NodeHandle<PayloadT, ColorT>

    /**
     * Rotate the subtree starting at node corresponding to [pivotNodeHandle] in the given direction.
     *
     * @return A handle to the new root of the subtree after the rotation
     * @throws IllegalStateException if the pivot has no child on the respective side
     */
    fun rotate(
        pivotNodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
        direction: BinaryTree.RotationDirection,
    ): BinaryTree.NodeHandle<PayloadT, ColorT>
}

internal fun <PayloadT, ColorT> MutableBinaryTree<PayloadT, ColorT>.paint(
    nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
    newColor: ColorT,
) {
    val color = getColor(nodeHandle = nodeHandle)

    if (color == newColor) {
        throw IllegalStateException("The node is already painted $newColor")
    }

    setColor(
        nodeHandle = nodeHandle,
        newColor = newColor,
    )
}
