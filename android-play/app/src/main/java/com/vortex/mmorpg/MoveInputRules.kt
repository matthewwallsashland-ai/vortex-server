package com.vortex.mmorpg

/**
 * v7.87: the movement joystick as a small state machine (no Android types), so the
 * respawn bug can be reproduced and checked off the phone.
 *
 * Bug (v7.86 and earlier): while you were down the death screen swallowed every touch,
 * including the lift of the finger that held the joystick. The joystick kept its pointer
 * and its direction, so after the respawn the hero walked off in that direction, and a new
 * touch on the left half could not take the joystick back (it only starts when no pointer holds it).
 */
class MoveInputRules {
    var pointer = -1
        private set
    var ox = 0f
        private set
    var oy = 0f
        private set
    var x = 0f
        private set
    var y = 0f
        private set
    /** v7.87: pointer ids that were already down when the input was cleared. They are ignored until lifted. */
    private val stale = HashSet<Int>()

    val held: Boolean get() = pointer != -1
    fun isStale(pid: Int) = pid in stale
    val staleCount: Int get() = stale.size

    /** The first finger of a new gesture (ACTION_DOWN): nothing from before can still be down. */
    fun newGesture() { stale.clear() }

    /** A finger went down. [blocked] = the game does not take movement now (dead, menu, overlay). */
    fun down(pid: Int, px: Float, py: Float, leftHalf: Boolean, blocked: Boolean) {
        if (blocked) { stale.add(pid); return }
        if (pid in stale) return
        if (pointer == -1 && leftHalf) {
            pointer = pid; ox = px; oy = py; x = 0f; y = 0f
        }
    }

    /** The fingers moved. */
    fun move(ids: IntArray, xs: FloatArray, ys: FloatArray, joyR: Float, blocked: Boolean) {
        if (blocked) return
        for (i in ids.indices) {
            val pid = ids[i]
            if (pid in stale || pid != pointer) continue
            var dx = (xs[i] - ox) / joyR
            var dy = (ys[i] - oy) / joyR
            val len = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
            if (len > 1f) { dx /= len; dy /= len }
            x = dx; y = dy
        }
    }

    /** A finger was lifted (or the gesture was cancelled). Always honoured, even while blocked. */
    fun up(pid: Int) {
        stale.remove(pid)
        if (pid == pointer) { pointer = -1; x = 0f; y = 0f }
    }

    /**
     * Death, respawn, menu or overlay: forget the joystick. [downIds] are the pointer ids still
     * touching the screen; they stay ignored until they are lifted.
     */
    fun clear(downIds: IntArray = IntArray(0)) {
        if (pointer != -1) stale.add(pointer)
        for (id in downIds) stale.add(id)
        pointer = -1; x = 0f; y = 0f
    }

    /** Safety net: a joystick pointer that is no longer on the screen is dropped. */
    fun dropIfGone(liveIds: IntArray) {
        if (pointer != -1 && liveIds.none { it == pointer }) { pointer = -1; x = 0f; y = 0f }
        stale.retainAll(liveIds.toHashSet())
    }
}
