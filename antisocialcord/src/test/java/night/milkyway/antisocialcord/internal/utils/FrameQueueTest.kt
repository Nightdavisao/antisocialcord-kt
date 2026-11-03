package night.milkyway.antisocialcord.internal.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FrameQueueTest {
    @Test
    fun drainsFramesInOrder() {
        val queue = FrameQueue(3).apply {
            add("a")
            add("b")
            add("c")
        }
        val sent = mutableListOf<String>()

        queue.drain {
            sent.add(it)
            true
        }

        assertEquals(listOf("a", "b", "c"), sent)
    }

    @Test
    fun keepsFramesQueuedWhenSendingFails() {
        val queue = FrameQueue(3).apply {
            add("a")
            add("b")
        }
        val firstAttempt = mutableListOf<String>()

        queue.drain {
            firstAttempt.add(it)
            false
        }
        assertEquals(listOf("a"), firstAttempt)

        val secondAttempt = mutableListOf<String>()
        queue.drain {
            secondAttempt.add(it)
            true
        }
        assertEquals(listOf("a", "b"), secondAttempt)
    }

    @Test
    fun dropsOldestFrameWhenFull() {
        val queue = FrameQueue(2)
        assertFalse(queue.add("a"))
        assertFalse(queue.add("b"))
        assertTrue(queue.add("c"))

        val sent = mutableListOf<String>()
        queue.drain {
            sent.add(it)
            true
        }
        assertEquals(listOf("b", "c"), sent)
    }
}
