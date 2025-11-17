package dev.toolkt.collections.sets

import dev.toolkt.collections.MutableStableCollection

/**
 * A mutable set providing stable handles to its elements.
 */
interface MutableStableSet<E> : MutableStableCollection<E>, MutableSet<E>, StableSet<E>
