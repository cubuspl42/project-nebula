package dev.toolkt.collections.maps

import dev.toolkt.collections.data_structures.binary_tree.BinaryTree
import dev.toolkt.collections.data_structures.binary_tree.MutableBalancedBinaryTree
import dev.toolkt.collections.data_structures.binary_tree.balancing_strategies.red_black.RedBlackColor
import dev.toolkt.collections.data_structures.binary_tree.lookup.findBy
import dev.toolkt.collections.iterators.MutableBalancedBinaryTreeIterator
import dev.toolkt.collections.maps.StableMap.EntryHandle
import kotlin.jvm.JvmInline

class MutableTreeMap<K : Comparable<K>, V> internal constructor(
    private val entryTree: MutableBalancedBinaryTree<MutableMap.MutableEntry<K, V>, RedBlackColor> = MutableBalancedBinaryTree.createRedBlack(),
) : AbstractMutableStableMap<K, V>() {
    internal class MutableMapEntry<K, V>(
        override val key: K,
        initialValue: V,
    ) : MutableMap.MutableEntry<K, V> {
        companion object {
            fun <K : Comparable<K>, V> selectKey(
                entry: MutableMap.MutableEntry<K, V>,
            ): K = entry.key
        }

        private var mutableValue: V = initialValue

        override val value: V
            get() = mutableValue

        override fun setValue(newValue: V): V {
            val previousValue = mutableValue

            mutableValue = newValue

            return previousValue
        }
    }

    @JvmInline
    internal value class TreeMapHandle<K : Comparable<K>, V> internal constructor(
        internal val nodeHandle: EntryNodeHandle<K, V>,
    ) : EntryHandle<K, V> {
        override val key: K
            get() = nodeHandle.getPayload().key
    }

    private class EntrySet<K : Comparable<K>, V, ColorT>(
        private val entryTree: MutableBalancedBinaryTree<MutableMap.MutableEntry<K, V>, ColorT>,
    ) : AbstractMutableCollection<MutableMap.MutableEntry<K, V>>(), MutableSet<MutableMap.MutableEntry<K, V>> {
        override val size: Int
            get() = entryTree.size

        override fun iterator(): MutableIterator<MutableMap.MutableEntry<K, V>> =
            MutableBalancedBinaryTreeIterator.iterate(tree = entryTree)

        override fun add(element: MutableMap.MutableEntry<K, V>): Boolean {
            // Following the behavior of the built-in `MutableMap.entries`
            throw UnsupportedOperationException()
        }
    }

    override val entries: MutableSet<MutableMap.MutableEntry<K, V>> = EntrySet(
        entryTree = entryTree,
    )

    override val size: Int
        get() = entryTree.size

    override fun put(
        key: K,
        value: V,
    ): V? {
        val (location, existingNodeHandle) = findByKey(key = key)

        return when (existingNodeHandle) {
            null -> {
                entryTree.insert(
                    location = location,
                    payload = MutableMapEntry(
                        key = key,
                        initialValue = value,
                    ),
                )

                null
            }

            else -> {
                val existingEntry = entryTree.getPayload(existingNodeHandle)
                val previousValue = existingEntry.value

                existingEntry.setValue(value)

                previousValue
            }
        }
    }

    override fun addEntryEx(
        key: K,
        value: V,
    ): EntryHandle<K, V>? {
        val (location, existingNodeHandle) = findByKey(key = key)

        if (existingNodeHandle != null) {
            return null
        }

        val insertedNodeHandle = entryTree.insert(
            location = location,
            payload = MutableMapEntry(
                key = key,
                initialValue = value,
            ),
        )

        return insertedNodeHandle.pack()
    }

    override fun setValueVia(
        entryHandle: EntryHandle<K, V>,
        newValue: V,
    ): V? {
        val nodeHandle = entryHandle.unpack() ?: return null

        val entry = entryTree.getPayload(nodeHandle = nodeHandle)

        return entry.setValue(newValue)
    }

    override fun removeEntryVia(
        entryHandle: EntryHandle<K, V>,
    ): V? {
        val nodeHandle = entryHandle.unpack() ?: return null
        val removedEntry = entryTree.getPayload(nodeHandle = nodeHandle)

        entryTree.remove(nodeHandle = nodeHandle)

        return removedEntry.value
    }

    override fun resolve(
        key: K,
    ): EntryHandle<K, V>? {
        val (_, nodeHandle) = findByKey(key = key)
        return nodeHandle?.pack()
    }

    override fun getValueVia(
        entryHandle: EntryHandle<K, V>,
    ): V? {
        val nodeHandle = entryHandle.unpack() ?: return null
        return entryTree.getPayload(nodeHandle = nodeHandle).value
    }

    private fun findByKey(
        key: K,
    ): Pair<EntryLocation<K, V>, EntryNodeHandle<K, V>?> {
        val location = entryTree.findBy(
            key = key,
            selector = MutableMapEntry.Companion::selectKey,
        )

        val existingNodeHandle = entryTree.resolve(
            location = location,
        )

        return Pair(location, existingNodeHandle)
    }
}

fun <K : Comparable<K>, V> mutableTreeMapOf(
    vararg pairs: Pair<K, V>,
): MutableTreeMap<K, V> {
    val map = MutableTreeMap<K, V>()

    for ((key, value) in pairs) {
        map[key] = value
    }

    return map
}

private typealias EntryLocation<K, V> = BinaryTree.Location<MutableMap.MutableEntry<K, V>, RedBlackColor>

private typealias EntryNodeHandle<K, V> = BinaryTree.NodeHandle<MutableMap.MutableEntry<K, V>, RedBlackColor>

private fun <K : Comparable<K>, V> EntryHandle<K, V>.unpack(): EntryNodeHandle<K, V>? {
    this as? MutableTreeMap.TreeMapHandle<K, V> ?: throw IllegalArgumentException(
        "Handle is not a TreeMapHandle: $this"
    )

    return when {
        nodeHandle.isValid -> nodeHandle
        else -> null
    }
}

private fun <K : Comparable<K>, V> EntryNodeHandle<K, V>.pack(): EntryHandle<K, V> = MutableTreeMap.TreeMapHandle(
    nodeHandle = this,
)
