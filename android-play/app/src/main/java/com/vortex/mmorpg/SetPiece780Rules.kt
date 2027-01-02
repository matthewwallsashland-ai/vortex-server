package com.vortex.mmorpg

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * v7.80: the five remaining set-piece bosses, on the v7.79 pattern (SetBoss ids 4..8: the same waking rules,
 * 3 s warning, 90 s grace, 360 px from heroes, one boss at a time, 240 s respawn, boss tiers).
 *  4 Grim Reaper (reaper statue, room 1), 5 Lich King (skull throne, room 2), 6 Bat Queen (bell tower, room 4),
 *  7 Bone Dragon (dragon skeleton, room 5), 8 Void Horror (vortex portal, room 8; never moves).
 * Cast kinds 101..140.
 */
object SB8 {
    fun dist(ax: Float, ay: Float, bx: Float, by: Float) = sqrt((ax - bx) * (ax - bx) + (ay - by) * (ay - by))
    fun angleTo(sx: Float, sy: Float, tx: Float, ty: Float) = atan2(ty - sy, tx - sx)
    /** Is (x, y) inside a cone from (cx, cy) facing [aim] (radians), reach r, half-angle half? */
    fun inCone(cx: Float, cy: Float, aim: Float, r: Float, half: Float, x: Float, y: Float): Boolean {
        val d = dist(cx, cy, x, y)
        if (d > r) return false
        if (d < 1f) return true
        var da = atan2(y - cy, x - cx) - aim
        while (da > PI) da -= (2 * PI).toFloat()
        while (da < -PI) da += (2 * PI).toFloat()
        return abs(da) <= half
    }
    fun spawnPoint(id: Int): FloatArray = when (id) {
        SetBoss.REAPER -> floatArrayOf(R_SPAWN_X, R_SPAWN_Y)
        SetBoss.LICH_KING -> floatArrayOf(LK_SEAT_X, LK_SEAT_Y + 60f)
        SetBoss.BAT_QUEEN -> floatArrayOf(BQ_TOWER_X, BQ_TOWER_Y + 150f)
        SetBoss.BONE_DRAGON -> floatArrayOf(BD_X + 60f, BD_Y + 130f)
        else -> floatArrayOf(VH_X, VH_Y)
    }
    fun leash(id: Int): FloatArray = when (id) {
        SetBoss.REAPER -> floatArrayOf(R_LEASH_X, R_LEASH_Y, R_LEASH)
        SetBoss.LICH_KING -> floatArrayOf(LK_LEASH_X, LK_LEASH_Y, LK_LEASH)
        SetBoss.BAT_QUEEN -> floatArrayOf(BQ_LEASH_X, BQ_LEASH_Y, BQ_LEASH)
        SetBoss.BONE_DRAGON -> floatArrayOf(BD_LEASH_X, BD_LEASH_Y, BD_LEASH)
        else -> floatArrayOf(VH_X, VH_Y, 0f)
    }
    /** Pull a point from (x, y) up to [amt] toward (cx, cy), never past it. */
    fun pullToward(cx: Float, cy: Float, x: Float, y: Float, amt: Float): FloatArray {
        val d = dist(cx, cy, x, y)
        if (d < 1f) return floatArrayOf(x, y)
        val m = min(amt, max(0f, d - 40f))
        return floatArrayOf(x + (cx - x) / d * m, y + (cy - y) / d * m)
    }
    fun pushAway(cx: Float, cy: Float, x: Float, y: Float, amt: Float): FloatArray {
        val d = dist(cx, cy, x, y).coerceAtLeast(0.001f)
        return floatArrayOf(x + (x - cx) / d * amt, y + (y - cy) / d * amt)
    }

    // ===================== 4. the Grim Reaper (room 1, the reaper statue) =====================
    const val STATUE_X = 870f
    const val STATUE_Y = 1020f
    const val R_SPAWN_X = 870f
    const val R_SPAWN_Y = 1110f
    const val R_LEASH_X = 690f
    const val R_LEASH_Y = 900f
    const val R_LEASH = 330f
    const val R_SPEED = 115f
    const val K_R_SWEEP = 101
    const val K_R_HARVEST = 102
    const val K_R_BLINK = 103
    const val K_R_WISPS = 104
    const val SWEEP_WINDUP = 0.8f; const val SWEEP_CD = 3.5f; const val SWEEP_R = 170f; const val SWEEP_HALF = 1.2f; const val SWEEP_DMG = 12
    const val HARVEST_WINDUP = 1.3f; const val HARVEST_CD = 13f; const val HARVEST_R = 320f; const val HARVEST_PULL = 150f; const val REAP_R = 130f; const val REAP_DMG = 14
    const val BLINK_WINDUP = 0.6f; const val BLINK_CD = 9f; const val BLINK_BEHIND = 110f; const val BLINK_R = 90f; const val BLINK_DMG = 8
    const val WISP_WINDUP = 0.7f; const val WISP_CD = 6f; const val WISP_N = 4; const val WISP_SPEED = 300f; const val WISP_DMG = 6; const val WISP_SPREAD = 0.3f
    /** The spot just behind the hero, seen from the boss, kept on the leash. */
    fun behind(bx: Float, by: Float, hx: Float, hy: Float): FloatArray {
        val d = dist(bx, by, hx, hy).coerceAtLeast(0.001f)
        val x = hx + (hx - bx) / d * BLINK_BEHIND; val y = hy + (hy - by) / d * BLINK_BEHIND
        return SetBoss.clampTo(R_LEASH_X, R_LEASH_Y, R_LEASH, x, y)
    }

    // ===================== 5. the Lich King (room 2, the skull throne) =====================
    const val LK_SEAT_X = 1740f
    const val LK_SEAT_Y = 650f
    const val LK_LEASH_X = 1800f
    const val LK_LEASH_Y = 780f
    const val LK_LEASH = 360f
    const val LK_SPEED = 95f
    const val K_LK_GUARDS = 106
    const val K_LK_SPIKES = 107
    const val K_LK_NOVA = 108
    const val GUARD_WINDUP = 1.4f; const val GUARD_CD = 18f; const val GUARD_N = 3; const val GUARD_MAX = 4
    const val SPIKE_WINDUP = 1.1f; const val SPIKE_CD = 7f; const val SPIKE_LEN = 520f; const val SPIKE_W = 54f; const val SPIKE_DMG = 11; const val SPIKE_SLOW = 1.5f; const val SPIKE_SPREAD = 0.35f
    const val NOVA_WINDUP = 1.2f; const val NOVA_CD = 10f; const val NOVA_R = 230f; const val NOVA_DMG = 10; const val NOVA_SLOW = 2.5f
    const val SHIELD_T = 4f; const val SHIELD_CUT = 0.25f; const val SEAT_R = 50f
    /** How many throne retreats are due: one at 66% HP and one at 33%. */
    fun throneDue(hp: Int, max: Int): Int = if (max <= 0) 0 else (if (hp * 3 <= max * 2) 1 else 0) + (if (hp * 3 <= max) 1 else 0)
    fun shieldTaken(dmg: Int, shielded: Boolean) = if (!shielded || dmg <= 1) dmg else max(1, (dmg * SHIELD_CUT).roundToInt())
    fun spikeAngles(aim: Float) = floatArrayOf(aim - SPIKE_SPREAD, aim, aim + SPIKE_SPREAD)
    fun guardSpots(n: Int): List<FloatArray> = (0 until n).map { floatArrayOf(LK_SEAT_X - 110f + it * 110f, LK_SEAT_Y + 110f) }
    fun guardsToRaise(alive: Int, lv: Int) = min(GUARD_MAX - alive, BossTier.adds(GUARD_N, lv)).coerceAtLeast(0)

    // ===================== 6. the Bat Queen (room 4, the bell tower) =====================
    const val BQ_TOWER_X = 4200f
    const val BQ_TOWER_Y = 660f
    const val BQ_LEASH_X = 4200f
    const val BQ_LEASH_Y = 780f
    const val BQ_LEASH = 360f
    const val BQ_SPEED = 150f
    const val K_BQ_SWOOP = 111
    const val K_BQ_SWARM = 112
    const val K_BQ_SCREECH = 113
    const val K_BQ_TOLL = 114
    const val SWOOP_WINDUP = 0.8f; const val SWOOP_CD = 6f; const val SWOOP_LEN = 460f; const val SWOOP_W = 70f; const val SWOOP_DMG = 12
    const val SWARM_WINDUP = 1.0f; const val SWARM_CD = 16f; const val SWARM_N = 3; const val SWARM_MAX = 4
    const val SCREECH_WINDUP = 0.9f; const val SCREECH_CD = 8f; const val SCREECH_R = 380f; const val SCREECH_HALF = 0.6f; const val SCREECH_DMG = 8; const val SCREECH_SLOW = 1.5f
    const val TOLL_WINDUP = 2.0f; const val TOLL_CD = 20f; const val TOLL_R = 360f; const val TOLL_STUN = 1.6f; const val TOLL_DMG = 6
    const val TOLL_X = BQ_TOWER_X
    const val TOLL_Y = BQ_TOWER_Y + 40f
    fun swoopEnd(x: Float, y: Float, tx: Float, ty: Float): FloatArray {
        val d = dist(x, y, tx, ty).coerceAtLeast(0.001f)
        val len = min(SWOOP_LEN, d + 120f)
        return SetBoss.clampTo(BQ_LEASH_X, BQ_LEASH_Y, BQ_LEASH, x + (tx - x) / d * len, y + (ty - y) / d * len)
    }
    fun batsToCall(alive: Int, lv: Int) = min(SWARM_MAX - alive, BossTier.adds(SWARM_N, lv)).coerceAtLeast(0)

    // ===================== 7. the Bone Dragon (room 5, the dragon skeleton) =====================
    const val BD_X = 540f
    const val BD_Y = 2160f
    const val BD_LEASH_X = 600f
    const val BD_LEASH_Y = 2180f
    const val BD_LEASH = 340f
    const val BD_SPEED = 75f
    const val K_BD_BREATH = 116
    const val K_BD_TAIL = 117
    const val K_BD_GUST = 118
    const val K_BD_RAIN = 119
    const val BREATH_WINDUP = 1.1f; const val BREATH_CD = 7f; const val BREATH_R = 460f; const val BREATH_HALF = 0.45f; const val BREATH_DMG = 14
    const val TAIL_WINDUP = 0.9f; const val TAIL_CD = 6f; const val TAIL_R = 210f; const val TAIL_DMG = 12
    const val GUST_WINDUP = 1.0f; const val GUST_CD = 11f; const val GUST_R = 320f; const val GUST_DMG = 6; const val GUST_PUSH = 220f
    const val RAIN_WINDUP = 1.3f; const val RAIN_CD = 9f; const val RAIN_R = 80f; const val RAIN_N = 5; const val RAIN_DMG = 10; const val RAIN_SPREAD = 140f
    /** The bone-rain circles around (x, y): one on the spot and four around it, turned by [seed]. */
    fun rainSpots(x: Float, y: Float, seed: Int): List<FloatArray> {
        val a0 = (seed % 8) * 0.785f
        return listOf(floatArrayOf(x, y)) + (0 until RAIN_N - 1).map { val a = a0 + it * 1.5708f; floatArrayOf(x + cos(a) * RAIN_SPREAD, y + sin(a) * RAIN_SPREAD * 0.8f) }
    }

    // ===================== 8. the Void Horror (room 8, the vortex portal; it never moves) =====================
    const val VH_X = 4230f
    const val VH_Y = 2550f
    const val K_VH_SLAM = 121
    const val K_VH_PULL = 122
    const val K_VH_ORBS = 123
    const val K_VH_SPAWN = 124
    const val VH_REACH = 950f
    const val SLAM_WINDUP = 1.1f; const val SLAM_CD = 4.5f; const val SLAM_R = 90f; const val SLAM_DMG = 15; const val SLAM_SPREAD = 150f
    const val PULL_WINDUP = 1.0f; const val PULL_CD = 15f; const val PULL_T = 3f; const val PULL_R = 700f; const val PULL_SPEED = 85f; const val PULL_CORE = 140f; const val PULL_DMG = 4; const val PULL_TICK = 0.5f
    const val ORB_WINDUP = 0.8f; const val ORB_CD = 6f; const val ORB_N = 4; const val ORB_SPEED = 220f; const val ORB_DMG = 9; const val ORB_SPREAD = 0.22f
    const val VSPAWN_WINDUP = 1.2f; const val VSPAWN_CD = 18f; const val VSPAWN_N = 2; const val VSPAWN_MAX = 4
    /** Walking away beats the pull: heroes move faster than PULL_SPEED. */
    const val HERO_MIN_SPEED = 200f
    fun slamSpots(x: Float, y: Float, seed: Int): List<FloatArray> {
        val a0 = (seed % 6) * 1.047f
        return listOf(floatArrayOf(x, y), floatArrayOf(x + cos(a0) * SLAM_SPREAD, y + sin(a0) * SLAM_SPREAD), floatArrayOf(x + cos(a0 + 2.6f) * SLAM_SPREAD, y + sin(a0 + 2.6f) * SLAM_SPREAD))
    }
    fun spawnsToCall(alive: Int) = min(VSPAWN_MAX - alive, VSPAWN_N).coerceAtLeast(0)
    fun fan(aim: Float, n: Int, spread: Float) = FloatArray(n) { aim + (it - (n - 1) / 2f) * spread }

    val KINDS = listOf(K_R_SWEEP, K_R_HARVEST, K_R_BLINK, K_R_WISPS, K_LK_GUARDS, K_LK_SPIKES, K_LK_NOVA, K_BQ_SWOOP, K_BQ_SWARM, K_BQ_SCREECH, K_BQ_TOLL,
        K_BD_BREATH, K_BD_TAIL, K_BD_GUST, K_BD_RAIN, K_VH_SLAM, K_VH_PULL, K_VH_ORBS, K_VH_SPAWN)
    fun windup(k: Int): Float = when (k) {
        K_R_SWEEP -> SWEEP_WINDUP; K_R_HARVEST -> HARVEST_WINDUP; K_R_BLINK -> BLINK_WINDUP; K_R_WISPS -> WISP_WINDUP
        K_LK_GUARDS -> GUARD_WINDUP; K_LK_SPIKES -> SPIKE_WINDUP; K_LK_NOVA -> NOVA_WINDUP
        K_BQ_SWOOP -> SWOOP_WINDUP; K_BQ_SWARM -> SWARM_WINDUP; K_BQ_SCREECH -> SCREECH_WINDUP; K_BQ_TOLL -> TOLL_WINDUP
        K_BD_BREATH -> BREATH_WINDUP; K_BD_TAIL -> TAIL_WINDUP; K_BD_GUST -> GUST_WINDUP; K_BD_RAIN -> RAIN_WINDUP
        K_VH_SLAM -> SLAM_WINDUP; K_VH_PULL -> PULL_WINDUP; K_VH_ORBS -> ORB_WINDUP; K_VH_SPAWN -> VSPAWN_WINDUP
        else -> 1f
    }
}
