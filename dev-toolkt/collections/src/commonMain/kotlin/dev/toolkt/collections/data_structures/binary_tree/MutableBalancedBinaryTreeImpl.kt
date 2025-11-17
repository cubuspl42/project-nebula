package dev.toolkt.collections.data_structures.binary_tree

import dev.toolkt.collections.data_structures.binary_tree.balancing_strategies.BinaryTreeBalancingStrategy

internal class MutableBalancedBinaryTreeImpl<PayloadT, ColorT> private constructor(
    /**
     * The internal binary tree that actually stores the data and structure of the balanced binary tree. This tree might
     * fall out of balance temporarily during insertions and removals, but the [balancingStrategy] is used to
     * immediately restore balance after each such operation.
     */
    private val internalTree: MutableBinaryTree<PayloadT, ColorT>,
    /**
     * The strategy used for balancing the tree.
     */
    private val balancingStrategy: BinaryTreeBalancingStrategy<PayloadT, ColorT>,
) : MutableBalancedBinaryTree<PayloadT, ColorT>, BinaryTree<PayloadT, ColorT> by internalTree {
    companion object {
        /**
         * Creates a balanced binary tree that uses the given [balancingStrategy] for maintaining balance.
         *
         * @param internalTree Binary tree that's assumed to be balanced according to the [balancingStrategy]. The
         * ownership of this tree is transferred to the [MutableBalancedBinaryTreeImpl] object being created.
         * @param balancingStrategy The strategy to use for balancing the tree.
         */
        fun <PayloadT, ColorT> internalize(
            internalTree: MutableBinaryTree<PayloadT, ColorT>,
            balancingStrategy: BinaryTreeBalancingStrategy<PayloadT, ColorT>,
        ): MutableBalancedBinaryTreeImpl<PayloadT, ColorT> = MutableBalancedBinaryTreeImpl(
            internalTree = internalTree,
            balancingStrategy = balancingStrategy,
        )
    }

    override fun setPayload(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
        payload: PayloadT,
    ) {
        internalTree.setPayload(
            nodeHandle = nodeHandle,
            payload = payload,
        )
    }

    override fun insert(
        location: BinaryTree.Location<PayloadT, ColorT>,
        payload: PayloadT,
    ): BinaryTree.NodeHandle<PayloadT, ColorT> {
        val attachedNodeHandle = internalTree.attach(
            location = location,
            payload = payload,
            color = balancingStrategy.defaultColor,
        )

        // Rebalance the tree after insertion
        balancingStrategy.rebalanceAfterAttach(
            internalTree = internalTree,
            attachedNodeHandle = attachedNodeHandle,
        )

        return attachedNodeHandle
    }

    override fun remove(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
    ): BinaryTree.NodeHandle<PayloadT, ColorT>? = remove(
        nodeHandle = nodeHandle,
        hasRecursed = false,
    )

    private fun remove(
        nodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
        hasRecursed: Boolean,
    ): BinaryTree.NodeHandle<PayloadT, ColorT>? {
        val leftChildHandle = internalTree.getLeftChild(nodeHandle = nodeHandle)
        val rightChildHandle = internalTree.getRightChild(nodeHandle = nodeHandle)

        when {
            leftChildHandle != null -> {
                when {
                    rightChildHandle != null -> { // left: non-null, right: non-null
                        if (hasRecursed) {
                            throw IllegalStateException("Recursion should not happen when removing a node with two children")
                        }

                        // If the node has two children, we can't directly remove it, but we can swap it with its
                        // in-order neighbor. As the node has children on both sides, we can pick the neighbour we prefer.
                        // As the removal procedure has to return a handle to the removed node's predecessor, we choose
                        // the predecessor here (i.e. left side).
                        val predecessorHandle = internalTree.swap(
                            nodeHandle = nodeHandle,
                            side = BinaryTree.Side.Left,
                        )

                        // Recursively call the removal procedure after the node was transplanted to a new location
                        // within the tree. The recursion will stop, as the node to be removed can't have two children
                        // at this point (as it was swapped with the in-order neighbour descendant, which couldn't have
                        // had two children).
                        remove(
                            nodeHandle = nodeHandle,
                            hasRecursed = true,
                        )

                        return predecessorHandle
                    }

                    else -> { // left: non-null, right: null
                        val nodeLocation = internalTree.locate(
                            nodeHandle = nodeHandle,
                        )

                        // The node has a single child on the left side, so we can collapse it
                        val predecessorHandle = internalTree.collapse(
                            nodeHandle = nodeHandle,
                            side = BinaryTree.Side.Left,
                        )

                        val elevatedNodeHandle = internalTree.resolve(
                            location = nodeLocation,
                        ) ?: throw IllegalStateException("Failed to resolve elevated node after collapsing")

                        balancingStrategy.rebalanceAfterCollapse(
                            internalTree = internalTree,
                            elevatedNodeHandle = elevatedNodeHandle,
                        )

                        return predecessorHandle
                    }
                }
            }

            else -> {
                when {
                    rightChildHandle != null -> { // left: null, right: non-null
                        val nodeLocation = internalTree.locate(
                            nodeHandle = nodeHandle,
                        )

                        // The node has a single child on the right side, so we can collapse it
                        val successorHandle = internalTree.collapse(
                            nodeHandle = nodeHandle,
                            side = BinaryTree.Side.Right,
                        )

                        val elevatedNodeHandle = internalTree.resolve(
                            location = nodeLocation,
                        ) ?: throw IllegalStateException("Failed to resolve elevated node after collapsing")

                        balancingStrategy.rebalanceAfterCollapse(
                            internalTree = internalTree,
                            elevatedNodeHandle = elevatedNodeHandle,
                        )

                        // The in-order predecessor (if present) will be directly accessible via the up-link, as the
                        // successor can't have a left child
                        return internalTree.getInOrderPredecessor(
                            nodeHandle = successorHandle,
                        )
                    }

                    else -> { // left: null, right: null
                        val leafColor = internalTree.getColor(
                            nodeHandle = nodeHandle,
                        )

                        // The in-order predecessor (if present) will be directly accessible via the up-link, as a leaf
                        // node has no children
                        val predecessorHandle = internalTree.getInOrderPredecessor(
                            nodeHandle = nodeHandle,
                        )

                        // The node is a leaf, so we can simply cut it off
                        val cutOffLeafLocation = internalTree.cutOff(
                            leafHandle = nodeHandle,
                        )

                        if (cutOffLeafLocation is BinaryTree.RelativeLocation) {
                            balancingStrategy.rebalanceAfterCutOff(
                                internalTree = internalTree,
                                cutOffLeafLocation = cutOffLeafLocation,
                                cutOffLeafColor = leafColor,
                            )
                        }

                        return predecessorHandle
                    }
                }
            }
        }
    }
}
