package dev.toolkt.collections.multi_sets

interface MultiSet<out E> : Collection<E> {
    interface Entry<out E> {
        val element: E
        val count: Int
    }

    companion object {
        fun <E> ofCounts(
            vararg pairs: Pair<E, Int>,
        ): MultiSet<E> = mutableMultiSetOf<E>().apply {
            pairs.forEach { (element, count) ->
                add(
                    element = element,
                    count = count,
                )
            }
        }
    }

    val entrySet: Set<Entry<E>>

    fun getCount(element: @UnsafeVariance E): Int
}

fun <E> multiSetOf(
    vararg elements: E,
): MultiSet<E> = MutableMultiSetImpl.of(elements)

fun <E> emptyMultiSet(): MutableMultiSet<E> = MutableMultiSetImpl.of<E>(emptyList())

fun <E> Collection<E>.toMultiSet(): MultiSet<E> = MutableMultiSetImpl.of(this)
