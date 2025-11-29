package dev.toolkt.collections.multi_sets

import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Verifies the consistency of a [MultiSet] against expected elements and control elements.
 */
fun <E : Comparable<E>> MultiSet<E>.verifyContent(
    /**
     * Expected elements in the multi-set (in any order).
     */
    expectedCountByElement: Map<E, Int>,
    /**
     * Control elements that should not be present in the multi-set.
     */
    unexpectedElements: Set<E>,
) {
    val expectedSize = expectedCountByElement.values.sum()

    assertEquals(
        expected = expectedSize,
        actual = size,
        message = "Actual size does not match expected size",
    )

    val actualCountByElement: Map<E, Int> = this.getCountByElement()

    assertEquals(
        expected = expectedCountByElement,
        actual = actualCountByElement,
        message = "Actual count by element does not match expected count by element",
    )

    expectedCountByElement.forEach { (element, expectedCount) ->
        val actualCount = this.getCount(element)

        assertEquals(
            expected = expectedCount,
            actual = actualCount,
            message = "Actual count for element '$element' does not match expected count",
        )
    }

    assertTrue(
        actual = expectedCountByElement.all { (element, _) -> this.contains(element) },
    )

    assertTrue(
        actual = unexpectedElements.none { actualCountByElement.containsKey(it) },
    )

    assertTrue(
        actual = unexpectedElements.none { this.contains(it) },
    )
}

private fun <E> Iterable<E>.getCountByElement(): Map<E, Int> = this.groupBy { it }.mapValues { (_, list) -> list.size }
