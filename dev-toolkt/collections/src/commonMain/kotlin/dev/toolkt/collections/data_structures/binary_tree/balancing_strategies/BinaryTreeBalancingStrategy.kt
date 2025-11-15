package dev.toolkt.collections.data_structures.binary_tree.balancing_strategies

import dev.toolkt.collections.data_structures.binary_tree.BinaryTree
import dev.toolkt.collections.data_structures.binary_tree.MutableBinaryTree

internal abstract class BinaryTreeBalancingStrategy<PayloadT, ColorT> {
    data class RebalanceResult<PayloadT, ColorT>(
        /**
         * The highest location that was reached during rebalancing
         */
        val finalLocation: BinaryTree.Location<PayloadT, ColorT>,
        /**
         * The number of tree levels that were affected by the rebalancing, relative to the node that was pointed as its
         * starting point.
         */
        val retractionHeight: Int,
    )

    abstract val defaultColor: ColorT

    abstract fun rebalanceAfterAttach(
        internalTree: MutableBinaryTree<PayloadT, ColorT>,
        attachedNodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
    ): RebalanceResult<PayloadT, ColorT>

    abstract fun rebalanceAfterCutOff(
        internalTree: MutableBinaryTree<PayloadT, ColorT>,
        cutOffLeafLocation: BinaryTree.RelativeLocation<PayloadT, ColorT>,
        cutOffLeafColor: ColorT,
    ): RebalanceResult<PayloadT, ColorT>

    abstract fun rebalanceAfterCollapse(
        internalTree: MutableBinaryTree<PayloadT, ColorT>,
        elevatedNodeHandle: BinaryTree.NodeHandle<PayloadT, ColorT>,
    ): RebalanceResult<PayloadT, ColorT>
}
