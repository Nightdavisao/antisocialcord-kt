package night.milkyway.antisocialcord.internal.utils

/**
 * Bounded FIFO queue for serialized frames. A frame is only removed once [drain] has sent it successfully.
 */
internal class FrameQueue(private val capacity: Int) {
    init {
        require(capacity > 0) { "capacity must be positive" }
    }

    private val frames = ArrayDeque<String>()

    /**
     * Adds a frame to the queue, dropping the oldest one if the queue is full.
     * @return whether the oldest frame was dropped
     */
    @Synchronized
    fun add(frame: String): Boolean {
        val dropped = frames.size >= capacity
        if (dropped) {
            frames.removeFirst()
        }
        frames.addLast(frame)
        return dropped
    }

    /**
     * Sends queued frames in order until the queue is empty or [send] returns false.
     */
    @Synchronized
    fun drain(send: (String) -> Boolean) {
        while (true) {
            val frame = frames.firstOrNull() ?: return
            if (!send(frame)) return
            frames.removeFirst()
        }
    }
}
