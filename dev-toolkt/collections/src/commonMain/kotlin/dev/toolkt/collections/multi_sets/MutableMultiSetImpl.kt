package dev.toolkt.collections.multi_sets

class MutableMultiSetImpl<E>() : AbstractMutableCollection<E>(), MutableMultiSet<E> {
    private class MutableCount {
        private var _count = 0

        fun get(): Int = _count

        fun increase() {
            _count += 1
        }

        fun decrease() {
            if (_count == 0) {
                throw IllegalStateException("MutableCount cannot be decreased below zero")
            }

            _count -= 1
        }
    }

    private inner class MutableIteratorImpl(
        private val entryIterator: MutableIterator<Map.Entry<E, MutableCount>>,
    ) : MutableIterator<E> {
        /**
         * The entry currently being visited by the iterator.
         */
        private var _currentlyVisitedEntry: Map.Entry<E, MutableCount>? = null

        /**
         * The number of remaining visits for the currently visited entry.
         */
        private var _remainingVisitCount = 0

        /**
         * A flag indicating whether [remove] has been called after the last [next].
         */
        private var _wasRemoved = false

        override fun remove() {
            if (_wasRemoved) {
                throw IllegalStateException("remove() has already been called after the last next()")
            }

            when (val currentlyVisitedEntry = _currentlyVisitedEntry) {
                null -> {
                    throw IllegalStateException("next() has not been called yet")
                }

                else -> {
                    val (_, mutableCount) = currentlyVisitedEntry

                    if (mutableCount.get() == 0) {
                        throw ConcurrentModificationException("Element count is already zero")
                    }

                    mutableCount.decrease()

                    if (mutableCount.get() == 0) {
                        entryIterator.remove()
                    }

                    _size -= 1
                    _wasRemoved = true
                }
            }
        }

        override fun next(): E {
            val nextElement = when (val currentlyVisitedEntry = _currentlyVisitedEntry) {
                null -> {
                    nextFromNextEntry()
                }

                else -> {
                    val (element, mutableCount) = currentlyVisitedEntry

                    if (mutableCount.get() < _remainingVisitCount) {
                        throw ConcurrentModificationException("Element count has been modified concurrently")
                    }

                    if (_remainingVisitCount > 0) {
                        _remainingVisitCount -= 1

                        element
                    } else {
                        nextFromNextEntry()
                    }
                }
            }

            _wasRemoved = false

            return nextElement
        }

        override fun hasNext(): Boolean = when (_currentlyVisitedEntry) {
            null -> entryIterator.hasNext()

            else -> when {
                _remainingVisitCount > 0 -> true
                else -> entryIterator.hasNext()
            }
        }

        private fun nextFromNextEntry(): E {
            val nextEntry = entryIterator.next()
            val (element, mutableCount) = nextEntry

            val initialCount = mutableCount.get()

            if (initialCount == 0) {
                throw IllegalStateException("Element count is zero")
            }

            _currentlyVisitedEntry = nextEntry
            _remainingVisitCount = initialCount - 1

            return element
        }
    }

    companion object {
        fun <E> of(
            elements: Array<out E>,
        ): MutableMultiSet<E> = MutableMultiSetImpl<E>().apply {
            elements.forEach {
                add(it)
            }
        }

        fun <E> of(
            elements: Iterable<E>,
        ): MutableMultiSet<E> = MutableMultiSetImpl<E>().apply {
            elements.forEach {
                add(it)
            }
        }
    }

    private val _mutableCountByElement: MutableMap<E, MutableCount> = mutableMapOf()

    private var _size = 0

    override val size: Int
        get() = _size

    override fun iterator(): MutableIterator<E> = MutableIteratorImpl(
        entryIterator = _mutableCountByElement.entries.iterator(),
    )

    override fun add(element: E): Boolean {
        val mutableCount = _mutableCountByElement.getOrPut(element) {
            MutableCount()
        }

        mutableCount.increase()

        _size += 1

        return true
    }

    override fun remove(element: E): Boolean {
        val mutableCount = _mutableCountByElement[element] ?: return false

        mutableCount.decrease()

        if (mutableCount.get() == 0) {
            _mutableCountByElement.remove(element)
        }

        _size -= 1

        return true
    }

    override fun getCount(element: E): Int = when (val mutableCount = _mutableCountByElement[element]) {
        null -> 0
        else -> mutableCount.get()
    }
}

private fun <T> repeated(
    value: T,
    count: Int,
): Sequence<T> = generateSequence { value }.take(count)
