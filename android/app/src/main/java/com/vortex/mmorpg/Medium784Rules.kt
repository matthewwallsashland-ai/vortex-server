package com.vortex.mmorpg

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * v7.84: five more medium monsters (1.5-1.8x a regular monster), built on the v7.83 Med783 spec plumbing.
 * Cast kinds 141..160 belong to them (set-piece kinds end at 140). Every monster here is a plain MonsterType that
 * is only appended to the enum; guests build it from its name and see its casts through the usual cast sync.
 *
 *  Crypt Spider   Lv4   fast, spits a web that slows you, now and then drops from the ceiling onto you.
 *  Ghoul Hound    Lv6   a pack of 2-3: lunges at you and howls to speed up its packmates.
 *  Bog Toad       Lv7   hops; a tongue lash that pulls you in, and a belly-flop slam.
 *  Rotting Scarecrow Lv9  calls crows, and a wide scythe sweep.
 *  Tomb Beetle    Lv11  armored shell (front hits barely hurt), curls up and rolls at you, then lies flipped.
 */
object Med784K {
    const val WEB = 141
    const val DROP = 142
    const val HLUNGE = 143
    const val HOWL = 144
    const val TONGUE = 145
    const val SLAM = 146
    const val SCYTHE = 147
    const val CROWS = 148
    const val CURL = 149
    const val ROLL = 150
    const val FIRST = 141
    const val LAST = 160
    fun isCast(k: Int) = k in FIRST..LAST
    fun windup(k: Int): Float = when (k) {
        WEB -> Spider784.WEB_WINDUP
        DROP -> Spider784.DROP_WINDUP
        HLUNGE -> Hound784.LUNGE_WINDUP
        HOWL -> Hound784.HOWL_WINDUP
        TONGUE -> Toad784.TONGUE_WINDUP
        SLAM -> Toad784.SLAM_WINDUP
        SCYTHE -> Scarecrow784.SCYTHE_WINDUP
        CROWS -> Scarecrow784.CROWS_WINDUP
        CURL -> Beetle784.CURL_WINDUP
        ROLL -> Beetle784.ROLL_T
        else -> 0.6f
    }
}

object Spider784 {
    const val NAME = "CRYPT_SPIDER"; const val LABEL = "Cave Spider"
    const val LEVEL = 4; const val HP = 54; const val AC = 14; const val ATK = 5; const val BITE = 6; const val XP = 440
    const val SPEED = 250f; const val SCALE = 1.55f
    // skitter: short fast bursts with a pause
    const val SKITTER_PERIOD = 1.2f; const val SKITTER_BURST = 0.7f; const val SKITTER_FAST = 1.35f; const val SKITTER_SLOW = 0.45f
    fun skitter(t: Float): Float { val p = ((t % SKITTER_PERIOD) + SKITTER_PERIOD) % SKITTER_PERIOD; return if (p < SKITTER_BURST) SKITTER_FAST else SKITTER_SLOW }
    // web spit: a slow shot that slows you
    const val WEB_CD = 5.5f; const val WEB_WINDUP = 0.5f; const val WEB_MIN = 130f; const val WEB_MAX = 560f
    const val WEB_SPEED = 430f; const val WEB_DMG = 3; const val WEB_SLOW = 2.5f; const val WEB_LIFE = 1.6f
    fun canSpit(cd: Float, d: Float, aggroed: Boolean, los: Boolean) = aggroed && cd <= 0f && los && d > WEB_MIN && d < WEB_MAX
    // ceiling drop: it climbs out of sight, a growing shadow marks the spot, then it lands
    const val DROP_CD = 12f; const val DROP_WINDUP = 1.2f; const val DROP_MIN = 220f; const val DROP_MAX = 650f
    const val DROP_CHANCE = 0.4f; const val DROP_R = 95f; const val DROP_DMG = 7; const val DROP_SLOW = 1.2f
    const val DROP_TRACK_END = 0.45f      // it stops following you this long before it lands
    fun canDrop(cd: Float, d: Float, aggroed: Boolean) = aggroed && cd <= 0f && d > DROP_MIN && d < DROP_MAX
    fun tracking(castT: Float) = castT > DROP_TRACK_END
    const val COINS_MIN = 6; const val COINS_MAX = 10; const val GEAR_CHANCE = 0.10f
    /** Crypts and dark interiors: the skull throne crypt, the haunted bell tower, a little in the dragon's tomb. */
    val SPEC = Med783.Spec(NAME, LABEL, MonsterArt783.SPIDER, SCALE, LEVEL - 1, { 3 },
        listOf(1 to 5, 3 to 3, 4 to 2), 0.25f, COINS_MIN, COINS_MAX, GEAR_CHANCE)
}

object Hound784 {
    const val NAME = "GHOUL_HOUND"; const val LABEL = "Moss Hound"
    const val LEVEL = 6; const val HP = 62; const val AC = 14; const val ATK = 6; const val BITE = 7; const val XP = 660
    const val SPEED = 250f; const val SCALE = 1.5f
    const val LUNGE_CD = 6f; const val LUNGE_WINDUP = 0.45f; const val LUNGE_MIN = 110f; const val LUNGE_MAX = 340f
    const val LUNGE_LEN = 300f; const val LUNGE_W = 46f; const val LUNGE_DMG = 8
    fun canLunge(cd: Float, d: Float, aggroed: Boolean, los: Boolean) = aggroed && cd <= 0f && los && d > LUNGE_MIN && d < LUNGE_MAX
    /** How far a lunge at distance d travels: all the way to you, a little past, never more than LUNGE_LEN. */
    fun lungeLen(d: Float) = min(LUNGE_LEN, d + 50f)
    const val HOWL_CD = 14f; const val HOWL_WINDUP = 0.7f; const val HOWL_R = 650f; const val HOWL_BUFF_T = 6f
    fun canHowl(cd: Float, aggroed: Boolean, mates: Int) = aggroed && cd <= 0f && mates >= 1
    const val COINS_MIN = 7; const val COINS_MAX = 12; const val GEAR_CHANCE = 0.12f
    /** A pack of 2-3 (the leader plus 1-2): the graveyard, the dragon's tomb, the vortex gate. */
    val SPEC = Med783.Spec(NAME, LABEL, MonsterArt783.HOUND, SCALE, LEVEL - 1, { 2 },
        listOf(0 to 3, 4 to 3, 7 to 2), 0.55f, COINS_MIN, COINS_MAX, GEAR_CHANCE, 0.45f)
}

object Toad784 {
    const val NAME = "BOG_TOAD"; const val LABEL = "Bog Toad"
    const val LEVEL = 7; const val HP = 80; const val AC = 13; const val ATK = 6; const val BITE = 8; const val XP = 770
    const val SPEED = 150f; const val SCALE = 1.7f
    // hops: a short hurl forward, a long squat
    const val HOP_PERIOD = 1.1f; const val HOP_T = 0.45f; const val HOP_FAST = 1.9f; const val HOP_SLOW = 0.15f
    fun hop(t: Float): Float { val p = ((t % HOP_PERIOD) + HOP_PERIOD) % HOP_PERIOD; return if (p < HOP_T) HOP_FAST else HOP_SLOW }
    const val TONGUE_CD = 8f; const val TONGUE_WINDUP = 0.65f; const val TONGUE_MIN = 170f; const val TONGUE_MAX = 400f
    const val TONGUE_W = 38f; const val TONGUE_DMG = 4; const val TONGUE_PULL = 230f
    fun canTongue(cd: Float, d: Float, aggroed: Boolean, los: Boolean) = aggroed && cd <= 0f && los && d > TONGUE_MIN && d < TONGUE_MAX
    const val SLAM_CD = 10f; const val SLAM_WINDUP = 0.95f; const val SLAM_MIN = 70f; const val SLAM_MAX = 320f
    const val SLAM_R = 135f; const val SLAM_DMG = 10; const val SLAM_SLOW = 1.5f; const val SLAM_LEAP = 260f
    fun canSlam(cd: Float, d: Float, aggroed: Boolean) = aggroed && cd <= 0f && d > SLAM_MIN && d < SLAM_MAX
    /** Where the slam lands: on you, at most SLAM_LEAP from the toad. */
    fun slamSpot(x: Float, y: Float, tx: Float, ty: Float): FloatArray {
        val d = sqrt((tx - x) * (tx - x) + (ty - y) * (ty - y))
        if (d <= SLAM_LEAP || d < 1f) return floatArrayOf(tx, ty)
        return floatArrayOf(x + (tx - x) / d * SLAM_LEAP, y + (ty - y) / d * SLAM_LEAP)
    }
    const val COINS_MIN = 8; const val COINS_MAX = 14; const val GEAR_CHANCE = 0.12f
    /** Wet places: the necromancer's swamp, the witch's garden pond, the soul fountain. */
    val SPEC = Med783.Spec(NAME, LABEL, MonsterArt783.TOAD, SCALE, LEVEL - 1, { 3 },
        listOf(2 to 6, 6 to 3, 5 to 3), 0.3f, COINS_MIN, COINS_MAX, GEAR_CHANCE)
}

object Scarecrow784 {
    const val NAME = "ROTTING_SCARECROW"; const val LABEL = "Straw Scarecrow"
    const val LEVEL = 9; const val HP = 88; const val AC = 13; const val ATK = 6; const val BITE = 7; const val XP = 990
    const val SPEED = 165f; const val SCALE = 1.5f
    const val SCYTHE_CD = 6f; const val SCYTHE_WINDUP = 0.8f; const val SCYTHE_R = 140f; const val SCYTHE_TRIGGER = 160f; const val SCYTHE_DMG = 10
    fun canScythe(cd: Float, d: Float, aggroed: Boolean) = aggroed && cd <= 0f && d < SCYTHE_TRIGGER
    const val CROWS_CD = 16f; const val CROWS_WINDUP = 0.7f; const val CROWS_N = 3; const val CROWS_MAX = 4; const val CROWS_RANGE = 700f
    fun canCrows(cd: Float, d: Float, aggroed: Boolean, crowsAlive: Int) = aggroed && cd <= 0f && d < CROWS_RANGE && crowsAlive < CROWS_MAX
    /** How many crows to call when [alive] are already about: never above CROWS_MAX in all. */
    fun crowsToCall(alive: Int) = max(0, min(CROWS_N, CROWS_MAX - alive))
    const val COINS_MIN = 9; const val COINS_MAX = 15; const val GEAR_CHANCE = 0.14f
    /** Fields and outskirts: the witch's garden, the village by the fountain, the vortex gate's wasteland. */
    val SPEC = Med783.Spec(NAME, LABEL, MonsterArt783.SCARECROW, SCALE, LEVEL - 1, { 2 },
        listOf(6 to 5, 5 to 3, 7 to 2), 0.25f, COINS_MIN, COINS_MAX, GEAR_CHANCE)
}

object Beetle784 {
    const val NAME = "TOMB_BEETLE"; const val LABEL = "Shell Beetle"
    const val LEVEL = 11; const val HP = 100; const val AC = 17; const val ATK = 7; const val BITE = 10; const val XP = 1210
    const val SPEED = 140f; const val SCALE = 1.75f
    // the shell: hits from the front barely hurt; from the side or behind it takes full damage; flipped, extra
    const val FRONT_COS = 0.35f          // within about 70 degrees of where it faces counts as the front
    const val FRONT_TAKEN_PM = 400       // per mille taken from the front (40%)
    const val FLIPPED_TAKEN_PM = 1500    // per mille taken while flipped
    const val TURN_RATE = 1.4f           // rad/s: it turns slowly, so you can get round its side
    fun front(faceA: Float, fromX: Float, fromY: Float, bx: Float, by: Float): Boolean {
        val a = atan2(fromY - by, fromX - bx)
        return cos(a - faceA) > FRONT_COS
    }
    fun taken(dmg: Int, front: Boolean, flipped: Boolean): Int {
        if (flipped) return max(1, (dmg.toLong() * FLIPPED_TAKEN_PM / 1000L).toInt())
        if (front) return max(1, (dmg.toLong() * FRONT_TAKEN_PM / 1000L).toInt())
        return dmg
    }
    /** Turn the facing toward a target angle by at most TURN_RATE*dt (shortest way round). */
    fun turn(faceA: Float, target: Float, dt: Float): Float {
        var d = target - faceA
        while (d > PI.toFloat()) d -= 2f * PI.toFloat()
        while (d < -PI.toFloat()) d += 2f * PI.toFloat()
        val m = TURN_RATE * dt
        return wrap(faceA + d.coerceIn(-m, m))
    }
    fun wrap(a: Float): Float {
        var x = a
        while (x > PI.toFloat()) x -= 2f * PI.toFloat()
        while (x < -PI.toFloat()) x += 2f * PI.toFloat()
        return x
    }
    // the roll
    const val ROLL_CD = 11f; const val CURL_WINDUP = 0.9f; const val ROLL_T = 1.3f; const val ROLL_SPEED = 560f
    const val ROLL_MIN = 200f; const val ROLL_MAX = 650f; const val ROLL_HIT_R = 62f; const val ROLL_DMG = 12
    const val FLIP_T = 2.6f; const val WALL_FLIP_T = 3.4f
    fun canRoll(cd: Float, d: Float, aggroed: Boolean) = aggroed && cd <= 0f && d > ROLL_MIN && d < ROLL_MAX
    fun rollLength() = ROLL_SPEED * ROLL_T
    const val COINS_MIN = 11; const val COINS_MAX = 18; const val GEAR_CHANCE = 0.16f
    /** Tombs: the dragon's tomb and the skull crypt, now and then the vortex gate. */
    val SPEC = Med783.Spec(NAME, LABEL, MonsterArt783.BEETLE, SCALE, LEVEL - 1, { 2 },
        listOf(4 to 4, 1 to 3, 7 to 2), 0.2f, COINS_MIN, COINS_MAX, GEAR_CHANCE)
}
