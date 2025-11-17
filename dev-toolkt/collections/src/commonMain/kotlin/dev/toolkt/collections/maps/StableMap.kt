package dev.toolkt.collections.maps

/**
 * A read-only map providing stable handles to its entries.
 */
interface StableMap<K, out V> : Map<K, V> {
    interface EntryHandle<K, out V> {
        /**
         * The key of the entry corresponding to this handle. The entry's key is immutable.
         */
        val key: K
    }

    /**
     * Returns a handle to the entry corresponding to the given key. The handle is valid right after being resolved.
     *
     * Guarantees linear time complexity or better.
     *
     * @return the handle to the entry corresponding to the key, or null if there is no such entry
     */
    fun resolve(
        key: K,
    ): EntryHandle<K, @UnsafeVariance V>?

    fun getValueVia(
        entryHandle: EntryHandle<K, @UnsafeVariance V>,
    ): V?
}
