package dev.toolkt.collections.multi_sets


interface MutableMultiSet<E> : MultiSet<E>, MutableCollection<E> {
    /**
     * Adds a number of occurrences of the specified element to the [MultiSet]. If the element is already in the
     * multi-set, then increments its count as reported by [getCount].
     *
     * @param element the element to add
     * @param count the number of occurrences to add, may be zero, in which case no change is made to the multi-set
     * @return the number of occurrences of the element before this operation (possibly zero)
     */
    fun add(
        element: E,
        count: Int,
    ): Int
}

fun <E> mutableMultiSetOf(
    vararg elements: E,
): MutableMultiSet<E> = MutableMultiSetImpl.of(elements)
