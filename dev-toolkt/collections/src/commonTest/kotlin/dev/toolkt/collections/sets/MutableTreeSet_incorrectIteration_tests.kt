package dev.toolkt.collections.sets

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertIs

@Suppress("ClassName")
class MutableTreeSet_incorrectIteration_tests {
    @Test
    fun testIterator_next_noNextElement() {
        val elements = arrayOf(30, 20, 10, 40)

        val mutableSet = mutableTreeSetOf(*elements)

        val iterator = mutableSet.iterator()

        iterator.next()
        iterator.next()
        iterator.next()
        iterator.next()

        assertIs<NoSuchElementException>(
            value = assertFails {
                iterator.next()
            },
        )

        mutableSet.verifyContent(
            elements = elements.sorted(),
            controlElements = setOf(-10),
        )
    }

    @Test
    fun testIterator_remove_beforeNext() {
        val elements = arrayOf(30, 20, 10, 40)

        val mutableSet = mutableTreeSetOf(*elements)

        val iterator = mutableSet.iterator()

        assertIs<IllegalStateException>(
            value = assertFails {
                iterator.remove()
            },
        )

        mutableSet.verifyContent(
            elements = elements.sorted(),
            controlElements = setOf(-10),
        )
    }

    @Test
    fun testIterator_remove_alreadyCalled() {
        val elements = arrayOf(30, 20, 10, 40)

        val mutableSet = mutableTreeSetOf(*elements)

        val iterator = mutableSet.iterator()

        iterator.next()
        iterator.next()

        // First removal (element: 20)
        iterator.remove()

        mutableSet.verifyContent(
            elements = listOf(10, 30, 40),
            controlElements = setOf(20, -10),
        )
    }
}
