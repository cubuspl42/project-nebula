package org.example

import kotlin.test.Test
import kotlin.test.assertTrue

class AppTests {
    @Test
    fun testGreeting() {
        val app = App()

        assertTrue(
            app.greeting.startsWith("Hello"),
        )
    }
}
