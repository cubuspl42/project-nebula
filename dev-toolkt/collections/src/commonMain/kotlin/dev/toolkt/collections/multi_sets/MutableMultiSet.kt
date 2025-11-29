package dev.toolkt.collections.multi_sets

interface MutableMultiSet<E> : MultiSet<E>, MutableCollection<E>

fun <E> mutableMultiSetOf(
    vararg elements: E,
): MutableMultiSet<E> = MutableMultiSetImpl.of(elements)
