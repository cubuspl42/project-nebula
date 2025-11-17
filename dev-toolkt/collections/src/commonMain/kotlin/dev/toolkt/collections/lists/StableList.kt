package dev.toolkt.collections.lists

import dev.toolkt.collections.StableCollection
import dev.toolkt.collections.StableCollection.Handle

/**
 * A read-only list providing stable handles to its elements.
 */
interface StableList<out E> : StableCollection<E>, List<E> {
    /**
     * Returns a handle to the first instance of the given [element] in the list.
     *
     * Guarantees linear time complexity or better.
     *
     * @return the handle to the element or `null` if the list does not contain such element
     */
    fun findEx(
        element: @UnsafeVariance E,
    ): Handle<@UnsafeVariance E>?

    /**
     * Returns the handle to the element at the specified [index] in the list.
     *
     * Guarantees linear time complexity or better.
     *
     * @return the handle to the element or `null` if the index is out of bounds
     */
    fun getEx(
        index: Int,
    ): Handle<@UnsafeVariance E>?
}
