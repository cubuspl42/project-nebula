package dev.toolkt.reactive.internal.collections.reactive_set.utils

import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import kotlin.test.Test
import kotlin.test.assertEquals

@Suppress("ClassName")
class reactiveSetChangeUtils_tests {
    @Test
    fun test_applyTo_onlyAdded() {
        val mutableSet = mutableSetOf(1, 2, 3, 4)

        val change = ReactiveSetVertex.SetChange(
            addedElements = setOf(5, 6),
            removedElements = emptySet(),
        )

        change.applyTo(mutableSet)

        assertEquals(
            expected = setOf(1, 2, 3, 4, 5, 6),
            actual = mutableSet,
        )
    }

    @Test
    fun test_applyTo_onlyRemoved() {
        val mutableSet = mutableSetOf(1, 2, 3, 4)

        val change = ReactiveSetVertex.SetChange(
            addedElements = emptySet(),
            removedElements = setOf(2, 3),
        )

        change.applyTo(mutableSet)

        assertEquals(
            expected = setOf(1, 4),
            actual = mutableSet,
        )
    }

    @Test
    fun test_applyTo_mixed() {
        val mutableSet = mutableSetOf(1, 2, 3, 4)

        val change = ReactiveSetVertex.SetChange(
            addedElements = setOf(5, 6),
            removedElements = setOf(2, 3),
        )

        change.applyTo(mutableSet)

        assertEquals(
            expected = setOf(1, 4, 5, 6),
            actual = mutableSet,
        )
    }
}
