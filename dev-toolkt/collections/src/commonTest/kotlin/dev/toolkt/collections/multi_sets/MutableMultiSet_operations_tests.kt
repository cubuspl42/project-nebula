package dev.toolkt.collections.multi_sets

import kotlin.test.Test
import kotlin.test.assertEquals

@Suppress("ClassName")
class MutableMultiSet_operations_tests {
    @Test
    fun test_plus() {
        val multiSet1 = mutableMultiSetOf(1, 1, 1, 3, 5, 5, 7)
        val multiSet2 = mutableMultiSetOf(2, 2, 3, 4, 6, 7, 7, 8)

        val sumMultiSet = multiSet1 + multiSet2

        assertEquals(
            expected = MultiSet.ofCounts(
                1 to 3,
                2 to 2,
                3 to 2,
                4 to 1,
                5 to 2,
                6 to 1,
                7 to 3,
                8 to 1,
            ),
            actual = sumMultiSet,
        )
    }
}
