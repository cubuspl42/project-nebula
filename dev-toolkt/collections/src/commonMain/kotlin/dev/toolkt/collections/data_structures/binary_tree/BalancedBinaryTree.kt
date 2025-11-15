package dev.toolkt.collections.data_structures.binary_tree

/**
 * A generic **ordered** binary tree, guaranteed to remain balanced. Methods in this interface support only read-only
 * access to the tree; read/write access is supported through the [MutableBalancedBinaryTree] interface. See [BinaryTree]
 * for the read-only interface.
 *
 * Maintaining balance (by definition) implies that the only meaningful aspect of the tree is its in-order traversal
 * sequence (now simply called _order_), hence "ordered binary tree". At the same time, this interface doesn't put any
 * constraints on the nature of this order. In particular, the order may or may not be a function of the payloads.
 *
 * @param PayloadT The type of the payload stored in the tree's nodes
 * @param ColorT The type of the color stored in the tree's nodes. The exact meaning of "color" depends on the specific
 * balancing strategy.
 */
interface BalancedBinaryTree<out PayloadT, out ColorT> : BinaryTree<PayloadT, ColorT>
