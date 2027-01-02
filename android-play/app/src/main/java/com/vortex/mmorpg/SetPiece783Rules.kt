package com.vortex.mmorpg

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * v7.83: the eight set-piece bosses (SetBoss ids 1..8) no longer wake when a hero walks into their room.
 * Instead the host (or a solo game) runs one random timer:
 *  - at the start of a run it is 60..150 s (and nothing spawns before FIRST_DELAY = 90 s of the run);
 *  - when it runs out, one boss is picked at random among those unlocked by the highest hero level present,
 *    never the one that came last (when more than one is unlocked), and never one whose spot is within SAFE_D of
 *    a hero; it appears at its own set piece (SetBoss.spawnPoint) with a spawn effect and a shout-out;
 *  - only one boss of any kind is up at a time (a boss that is up holds the timer: it is retried every RETRY s);
 *  - when the boss dies (or fades away, ignored) the next timer is 90..180 s;
 *  - a boss nobody fights fades away after DESPAWN_T seconds, but only when no hero is within IGNORED_D of it.
 * Thornmaw and the four kill-roll bosses are unchanged (they still come from kill rolls).
 * Also here: the shout-out text and its timing, and the off-screen pointer geometry (same on every phone).
 */
object SpawnPlan {
    const val MIN_DELAY = 60f
    const val MAX_DELAY = 150f
    const val GAP_MIN = 90f
    const val GAP_MAX = 180f
    const val RETRY = 5f
    const val DESPAWN_T = 360f
    const val IGNORED_D = 900f
    val FIRST_DELAY get() = SetBoss.FIRST_DELAY
    val SAFE_D get() = SetBoss.SAFE_D

    fun delay(rnd: Float) = MIN_DELAY + (MAX_DELAY - MIN_DELAY) * rnd.coerceIn(0f, 1f)
    fun gap(rnd: Float) = GAP_MIN + (GAP_MAX - GAP_MIN) * rnd.coerceIn(0f, 1f)

    /** The bosses a hero level unlocks. */
    fun unlocked(highestHeroLv: Int): List<Int> = (1..SetBoss.COUNT).filter { SetBoss.MIN_HERO[it] <= highestHeroLv }

    fun safe(id: Int, heroes: List<FloatArray>): Boolean {
        val p = SetBoss.spawnPoint(id)
        return heroes.all { SetBoss.dist(p[0], p[1], it[0], it[1]) >= SAFE_D }
    }

    /** Who may come now: unlocked, not a repeat (when there is a choice), and safe from every hero. */
    fun candidates(highestHeroLv: Int, last: Int, heroes: List<FloatArray>): List<Int> {
        var pool = unlocked(highestHeroLv)
        if (pool.size > 1) pool = pool.filter { it != last }
        return pool.filter { safe(it, heroes) }
    }

    /** Is the timer allowed to spawn something right now? */
    fun due(runT: Float, timer: Float, anyBossUp: Boolean) = runT >= FIRST_DELAY && timer <= 0f && !anyBossUp

    /** The boss to spawn, or NONE: null when nobody is unlocked or every spot is too near a hero. */
    fun pick(highestHeroLv: Int, last: Int, heroes: List<FloatArray>, rnd: Float): Int {
        val c = candidates(highestHeroLv, last, heroes)
        if (c.isEmpty()) return SetBoss.NONE
        return c[min(c.size - 1, (rnd.coerceIn(0f, 0.9999f) * c.size).toInt())]
    }

    /** Should an unfought boss fade away? */
    fun fades(aliveT: Float, nearestHeroD: Float) = aliveT >= DESPAWN_T && nearestHeroD >= IGNORED_D

    // ---------------------------------------------------------------- the shout-out
    const val BANNER_T = 4f
    const val BANNER_IN = 0.35f
    const val BANNER_OUT = 0.8f
    val PLACES = listOf("", "AT THE WITCH'S HUT", "IN THE NECROMANCER'S CIRCLE", "AT THE CURSED FOUNTAIN", "AT THE REAPER STATUE",
        "AT THE SKULL THRONE", "AT THE BELL TOWER", "AT THE DRAGON SKELETON", "AT THE VORTEX PORTAL")
    private fun withThe(t: String) = if (t.startsWith("THE ")) t else "THE " + t
    /** One line of advice that goes into the chat log with the shout-out. */
    val HINTS = listOf("", "Watch where her flasks land.", "Lure him out of the runes.", "Mind the water.", "Watch the scythe's arc.",
        "Wait out his ice shield.", "When the bell rings, get out of the gold ring.", "Keep out of the green breath.", "Walk away from its pull.")
    /** "THE BAT QUEEN HAS RISEN" */
    fun line1(id: Int) = if (id in 1..SetBoss.COUNT) withThe(SetBoss.TITLES[id]) + " HAS RISEN" else ""
    /** "AT THE BELL TOWER!" */
    fun line2(id: Int) = if (id in 1..SetBoss.COUNT) PLACES[id] + "!" else ""
    fun full(id: Int) = if (id in 1..SetBoss.COUNT) line1(id) + " " + line2(id) else ""
    /** The name on the pointer: "BAT QUEEN". */
    fun shortName(id: Int) = if (id in 1..SetBoss.COUNT) SetBoss.TITLES[id].removePrefix("THE ") else ""
    /** 0..1 opacity of the banner [age] seconds after the spawn. */
    fun bannerAlpha(age: Float): Float = when {
        age < 0f || age >= BANNER_T -> 0f
        age < BANNER_IN -> age / BANNER_IN
        age > BANNER_T - BANNER_OUT -> (BANNER_T - age) / BANNER_OUT
        else -> 1f
    }
    /** The banner is announced once per boss: true only the first time [key] is seen. */
    fun firstSight(announced: MutableSet<Int>, key: Int) = announced.add(key)

    // ---------------------------------------------------------------- the pointer
    const val PULSE_T = 5f
    /** Hidden while the boss's centre is this close to (or inside) the screen: the screen shrunk by ON_MARGIN. */
    const val ON_MARGIN = 24f
    fun onScreen(w: Float, h: Float, dx: Float, dy: Float) = abs(dx) <= w / 2f - ON_MARGIN && abs(dy) <= h / 2f - ON_MARGIN
    fun insetX(w: Float, h: Float) = max(90f, min(w, h) * 0.09f)
    fun insetTop(w: Float, h: Float) = max(150f, h * 0.17f)
    fun insetBottom(w: Float, h: Float) = max(110f, h * 0.13f)
    /**
     * Where the arrow goes when the boss (at world offset dx, dy from the screen centre, in pixels) is off screen:
     * [screen x, screen y, angle (radians, pointing at the boss), distance in px]; null when the boss is on screen.
     * The arrow sits on the border of the screen shrunk by the HUD insets.
     */
    fun pointer(w: Float, h: Float, dx: Float, dy: Float): FloatArray? {
        if (onScreen(w, h, dx, dy)) return null
        val d = sqrt(dx * dx + dy * dy)
        val ix = insetX(w, h); val top = insetTop(w, h); val bot = insetBottom(w, h)
        val hw = max(40f, w / 2f - ix)
        val up = max(40f, h / 2f - top); val down = max(40f, h / 2f - bot)
        val hh = if (dy < 0f) up else down
        val t = min(if (abs(dx) < 0.001f) 1e9f else hw / abs(dx), if (abs(dy) < 0.001f) 1e9f else hh / abs(dy))
        return floatArrayOf(w / 2f + dx * t, h / 2f + dy * t, atan2(dy, dx), d)
    }
    /** 0..1 pulse strength: strong for the first PULSE_T seconds after the spawn, then none. */
    fun pulse(age: Float, t: Float): Float = if (age < 0f || age >= PULSE_T) 0f else (0.5f + 0.5f * kotlin.math.sin(t * 9f)) * (1f - 0.4f * age / PULSE_T)
    /** The distance shown on the pointer, in tiles of 60 px, written "37 m". */
    fun distLabel(px: Float) = (px / 60f).toInt().coerceAtLeast(0).toString() + " m"
}

/**
 * v7.83: more normal monsters. "Normal" means everything except the eight set-piece bosses, the kill-roll bosses and
 * whatever a boss summons (those are flagged b65Add); they never count toward the cap.
 *
 *            v7.82                         v7.83
 *  cap       5 + (lv-1)/2, max 8           ceil(1.75 x the v7.82 cap): 9, 11, 13, 14 (Lv 1-2, 3-4, 5-6, 7+)
 *  guests    +2 each, max +6               +3 each, max +9 (hard maximum 24, so a phone host still copes)
 *  refill    one pack every 4 s            every 3 s; every 2 s when 4 or more are missing
 *  dog packs leader + 1 Feral Dog          leader + 1 or 2 Feral Dogs (half and half)
 *  hounds    2 or 3 in all                 3 or 4 in all
 *  start     (full cap at once)            the v7.82 cap for the first 90 s of a run, then the full cap
 * Spawns fill the emptiest room first (rooms are the eight of Mon779.ROOMS), never within 400 px of a hero.
 */
object PopPlan {
    const val OLD_BASE = 5
    const val OLD_MAX = 8
    const val OLD_INTERVAL = 4f
    const val OLD_GUEST_EACH = 2
    const val OLD_GUEST_CAP = 6
    const val FACTOR_PM = 1750          // 1.75 x
    const val GUEST_EACH = 3
    const val GUEST_CAP = 9
    const val HARD_MAX = 24
    const val RAMP_T = 90f              // the v7.82 cap for this long at the start of a run
    const val INTERVAL = 3f
    const val INTERVAL_FAST = 2f
    const val FAST_DEFICIT = 4
    const val PACK_OVER = 3             // a pack may run this far past the cap
    const val SUMMON_ROOM = 4           // boss + adds that may be up besides the normal monsters (as in v7.82 at a full cap)
    const val SPAWN_D = 400f            // never closer than this to a hero

    fun oldTarget(level: Int) = min(OLD_MAX, OLD_BASE + (max(1, level) - 1) / 2)
    fun oldTotal(level: Int, guests: Int) = oldTarget(level) + min(OLD_GUEST_CAP, OLD_GUEST_EACH * max(0, guests))
    fun baseTarget(level: Int) = (oldTarget(level) * FACTOR_PM + 999) / 1000
    fun guestExtra(guests: Int) = min(GUEST_CAP, GUEST_EACH * max(0, guests))
    /** How many normal monsters the arena holds: [runT] is the seconds since the run started. */
    fun target(level: Int, guests: Int, runT: Float): Int =
        if (runT < RAMP_T) oldTotal(level, guests) else min(HARD_MAX, baseTarget(level) + guestExtra(guests))
    fun interval(deficit: Int) = if (deficit >= FAST_DEFICIT) INTERVAL_FAST else INTERVAL
    /** Feral Dogs that run in beside a pack monster: 1 or 2 (v7.82: always 1). */
    fun dogMates(roll: Float) = if (roll < 0.5f) 1 else 2
    /** Extra Bone Hounds beside the leader: 2 or 3 (v7.82: 1 or 2). */
    fun houndExtra(roll: Float) = if (roll < 0.5f) 2 else 3

    /** Rooms ordered emptiest first; ties are shuffled by [roll]. */
    fun roomOrder(counts: IntArray, roll: Float): List<Int> {
        val seed = (roll.coerceIn(0f, 0.9999f) * 1000f).toInt()
        return counts.indices.sortedWith(compareBy({ counts[it] }, { (it * 7919 + seed * 104729) % 97 }))
    }
    /** The room a spawn attempt aims at: the emptiest first, then the next emptiest on each retry. */
    fun pickRoom(counts: IntArray, roll: Float, attempt: Int): Int = roomOrder(counts, roll)[attempt.coerceAtLeast(0) % counts.size]
    /** Heroes closer than SPAWN_D to (x, y)? */
    fun tooClose(x: Float, y: Float, heroes: List<FloatArray>) = heroes.any { sqrt((it[0] - x) * (it[0] - x) + (it[1] - y) * (it[1] - y)) < SPAWN_D }
}
