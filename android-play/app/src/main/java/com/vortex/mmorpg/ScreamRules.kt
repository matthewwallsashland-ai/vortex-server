package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/**
 * v7.81: the death scream. Pure trigger and volume rules (tested on the JVM by Scream781Test).
 *  - the local hero: once per death (heroDies already runs once per death);
 *  - another online hero: when its shared "dead" flag goes from alive to dead, if it is in the same area and
 *    within hearing range; the volume falls with the distance from the listener;
 *  - never for monsters, and never the first time a remote hero is seen (a hero who joins already dead).
 */
object ScreamRules {
    /** Full volume up to this distance (px), silent past RANGE. */
    const val NEAR = 250f
    const val RANGE = 1300f
    const val MIN_VOL = 0.12f
    /** No more than one remote scream in this many seconds (several deaths at once). */
    const val REMOTE_GAP = 0.35f
    const val LOCAL_VOL = 1f

    /** 1 close by, falling to MIN_VOL at RANGE, 0 beyond. */
    fun volumeAt(dist: Float): Float {
        if (dist >= RANGE) return 0f
        if (dist <= NEAR) return 1f
        val f = (dist - NEAR) / (RANGE - NEAR)
        return max(MIN_VOL, 1f - f * (1f - MIN_VOL))
    }

    /** A remote hero died just now: it was seen before, was alive, is dead now, both in the same area. */
    fun remoteDied(seenBefore: Boolean, wasDead: Boolean, isDead: Boolean, sameArea: Boolean, placed: Boolean): Boolean =
        seenBefore && !wasDead && isDead && sameArea && placed

    /** Volume for a remote death, or 0 if it should not be heard. */
    fun remoteVolume(seenBefore: Boolean, wasDead: Boolean, isDead: Boolean, sameArea: Boolean, placed: Boolean, dist: Float): Float =
        if (remoteDied(seenBefore, wasDead, isDead, sameArea, placed)) volumeAt(dist) else 0f

    /** Slight pitch change per class, so the scream fits the hero a little. */
    fun classRate(cls: String?): Float = when (cls) {
        "WARRIOR", "PALADIN" -> 0.92f
        "CLERIC" -> 0.97f
        "ROGUE", "RANGER" -> 1.06f
        "MAGE", "NECROMANCER" -> 1.10f
        "MONK" -> 1.02f
        "BARD" -> 1.08f
        else -> 1f
    }

    /** Playback rate: the class pitch times a small random change (+-4%) so repeats differ. SoundPool allows 0.5..2. */
    fun rate(cls: String?, rnd: Float): Float = (classRate(cls) * (0.96f + 0.08f * rnd.coerceIn(0f, 1f))).coerceIn(0.5f, 2f)

    fun clampVol(v: Float) = min(1f, max(0f, v))
}
