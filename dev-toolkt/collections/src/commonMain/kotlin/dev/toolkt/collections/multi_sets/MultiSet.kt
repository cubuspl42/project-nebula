package dev.toolkt.collections.multi_sets

interface MultiSet<E> : Collection<E> {
    interface Entry<E> {
        val element: E
        val count: Int
    }

    val entrySet: Set<Entry<E>>

    fun getCount(element: E): Int
}

fun <E> multiSetOf(
    vararg elements: E,
): MultiSet<E> = MutableMultiSetImpl.of(elements)

fun <E> emptyMultiSet(): MutableMultiSet<E> = MutableMultiSetImpl.of<E>(emptyList())

fun <E> Collection<E>.toMultiSet(): MultiSet<E> = MutableMultiSetImpl.of(this)
