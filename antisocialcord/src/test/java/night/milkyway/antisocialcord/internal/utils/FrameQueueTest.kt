package night.milkyway.antisocialcord.internal.utils

import night.milkyway.antisocialcord.internal.utils.FrameQueue.Entry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FrameQueueTest {
    @Test
    fun drainsFramesInOrder() {
        val queue = FrameQueue(3).apply {
            add(Entry("a"))
            add(Entry("b"))
            add(Entry("c"))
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
            add(Entry("a"))
            add(Entry("b"))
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
        assertNull(queue.add(Entry("a")))
        assertNull(queue.add(Entry("b")))

        val dropped = queue.add(Entry("c"))
        assertEquals("a", dropped?.frame)

        val sent = mutableListOf<String>()
        queue.drain {
            sent.add(it)
            true
        }
        assertEquals(listOf("b", "c"), sent)
    }

    @Test
    fun returnsDroppedEntrySoItsCallbackCanRun() {
        val queue = FrameQueue(1)
        var dropped = false
        queue.add(Entry("a", onDropped = { dropped = true }))

        val droppedEntry = queue.add(Entry("b"))
        droppedEntry?.onDropped?.invoke()

        assertTrue(dropped)
    }

    @Test
    fun clearReturnsEveryRemainingEntry() {
        val queue = FrameQueue(3).apply {
            add(Entry("a"))
            add(Entry("b"))
        }

        val cleared = queue.clear()

        assertEquals(listOf("a", "b"), cleared.map { it.frame })
        assertNull(queue.add(Entry("c")))
    }
}
