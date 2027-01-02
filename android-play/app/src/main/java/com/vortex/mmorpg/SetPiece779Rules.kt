package com.vortex.mmorpg

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * v7.79: monsters that match the set pieces.
 *  - The Gravedigger Ghoul takes the old tavern bruiser's place (same enum entry BRAWLER, so saves and the
 *    online messages, which carry enum names, stay compatible). It swipes with its shovel and lunges.
 *  - Four new regular monsters, appended to MonsterType: Cultist, Gargoyle, Will-o'-Wisp, Bone Hound.
 *    They join the normal spawn mix by hero level and appear in the rooms that fit them.
 *  - The Imp only comes from the Great Witch.
 */
object Mon779 {
    const val TILE = 60f
    const val GHOUL_LABEL = "Shovel Goblin"
    val NEW_NAMES = listOf("CULTIST", "GARGOYLE", "WILL_O_WISP", "BONE_HOUND")

    // ---- Gravedigger Ghoul: a shovel swipe in melee, and a short telegraphed lunge ----
    const val GHOUL_SWIPE_CD = 4.5f
    const val GHOUL_SWIPE_R = 95f
    const val GHOUL_SWIPE_DMG = 5
    const val GHOUL_LUNGE_CD = 7f
    const val GHOUL_LUNGE_MIN = 130f
    const val GHOUL_LUNGE_MAX = 320f
    const val GHOUL_LUNGE_WINDUP = 0.5f
    const val GHOUL_LUNGE_LEN = 180f
    const val GHOUL_LUNGE_HIT = 75f
    const val GHOUL_LUNGE_DMG = 6

    // ---- Cultist: keeps its distance and casts purple bolts ----
    const val CULT_KEEP = 300f
    const val CULT_BOLT_CD = 2.8f
    const val CULT_BOLT_RANGE = 620f
    const val CULT_BOLT_SPEED = 380f
    const val CULT_BOLT_DMG = 5
    const val CULT_WINDUP = 0.55f
    /** Back off when the hero is closer than this, step in when farther than CULT_KEEP + this. */
    fun cultistStep(d: Float): Int = if (d < CULT_KEEP - 60f) -1 else if (d > CULT_KEEP + 160f) 1 else 0

    // ---- Gargoyle: tanky stone brute, a telegraphed dive-slam ----
    const val GARG_DIVE_CD = 7.5f
    const val GARG_DIVE_MIN = 150f
    const val GARG_DIVE_MAX = 460f
    const val GARG_DIVE_WINDUP = 0.9f
    const val GARG_SLAM_R = 115f
    const val GARG_SLAM_DMG = 9
    /** Stone skin: takes 80% damage. */
    fun gargoyleTaken(dmg: Int) = if (dmg <= 1) dmg else max(1, (dmg * 0.8f).roundToInt())

    // ---- Will-o'-Wisp: fast and fragile, blinks a short way ----
    const val WISP_BLINK_CD = 3.5f
    const val WISP_BLINK_D = 150f

    // ---- Bone Hound: fast skeletal dog in packs of 2-3 ----
    const val HOUND_PACK_MIN = 2
    const val HOUND_PACK_MAX = 3
    /** How many hounds join the first one (1 or 2: a pack of 2 or 3). */
    fun packExtra(roll: Float) = if (roll < 0.5f) 1 else 2

    /** Spawn weight by the hero's level (null: not one of these). */
    fun spawnWeight(name: String, heroLv: Int): Int? = when (name) {
        "WILL_O_WISP" -> if (heroLv <= 2) 2 else 1
        "CULTIST" -> if (heroLv < 2) 0 else 2
        "BONE_HOUND" -> if (heroLv < 3) 0 else 1      // each pick is a pack of 2-3
        "GARGOYLE" -> if (heroLv < 4) 0 else 2
        "IMP", "GREAT_WITCH", "NECROMANCER", "SPECTRAL_SERPENT",
        "GRIM_REAPER", "LICH_KING", "BAT_QUEEN", "BONE_DRAGON", "VOID_HORROR", "VOID_SPAWN" -> 0   // v7.80
        else -> null
    }

    /** Rooms as [x, y, w, h] in tiles (the same eight rooms as GameView). */
    val ROOMS = listOf(intArrayOf(2, 2, 16, 20), intArrayOf(22, 2, 16, 20), intArrayOf(42, 2, 16, 20), intArrayOf(62, 2, 16, 20),
        intArrayOf(2, 26, 16, 20), intArrayOf(22, 26, 16, 20), intArrayOf(42, 26, 16, 20), intArrayOf(62, 26, 16, 20))
    fun roomOf(x: Float, y: Float): Int {
        val tx = floor(x / TILE).toInt(); val ty = floor(y / TILE).toInt()
        for (i in ROOMS.indices) { val r = ROOMS[i]; if (tx >= r[0] && tx < r[0] + r[2] && ty >= r[1] && ty < r[1] + r[3]) return i }
        return -1
    }

    /** Where each type likes to appear: near its set piece. */
    fun homes(name: String): List<FloatArray> = when (name) {
        "CULTIST" -> listOf(floatArrayOf(2970f, 720f))                                // the necromancer's circle
        "GARGOYLE" -> listOf(floatArrayOf(4200f, 780f), floatArrayOf(1740f, 720f))      // bell tower, skull throne
        "WILL_O_WISP" -> listOf(floatArrayOf(1800f, 2200f), floatArrayOf(870f, 1100f))  // fountain, reaper's graveyard
        "BONE_HOUND" -> listOf(floatArrayOf(540f, 2220f))                               // the dragon skeleton
        else -> emptyList()
    }
    const val HOME_MIN = 190f
    const val HOME_MAX = 360f
    /** Tiles (tx, ty) around a home: in its ring and in its room. The game still checks walls and boulders. */
    fun homeTiles(home: FloatArray): List<Pair<Int, Int>> {
        val room = roomOf(home[0], home[1])
        val out = ArrayList<Pair<Int, Int>>()
        val r = (HOME_MAX / TILE).toInt() + 1
        val htx = floor(home[0] / TILE).toInt(); val hty = floor(home[1] / TILE).toInt()
        for (ty in hty - r..hty + r) for (tx in htx - r..htx + r) {
            val x = (tx + 0.5f) * TILE; val y = (ty + 0.5f) * TILE
            val d = sqrt((x - home[0]) * (x - home[0]) + (y - home[1]) * (y - home[1]))
            if (d < HOME_MIN || d > HOME_MAX) continue
            if (roomOf(x, y) != room) continue
            out.add(tx to ty)
        }
        return out
    }
}

/**
 * v7.79: three bosses at the set pieces (v7.80: eight). They do not come from kill rolls. Until v7.82 each woke when a
 * hero walked into its room; since v7.83 a random timer spawns them (see SpawnPlan in SetPiece783Rules.kt).
 * HP and damage use the v7.66 boss tiers, borrowing the tuning of a similar boss (TUNE).
 */
object SetBoss {
    const val NONE = 0
    const val WITCH = 1
    const val NECRO = 2
    const val SERPENT = 3
    // v7.80: five more (ids 4..8), rules in SetPiece780Rules.kt (SB8)
    const val REAPER = 4
    const val LICH_KING = 5
    const val BAT_QUEEN = 6
    const val BONE_DRAGON = 7
    const val VOID = 8
    const val COUNT = 8
    val NAMES = listOf("", "GREAT_WITCH", "NECROMANCER", "SPECTRAL_SERPENT", "GRIM_REAPER", "LICH_KING", "BAT_QUEEN", "BONE_DRAGON", "VOID_HORROR")
    val TITLES = listOf("", "THE GREAT WITCH", "THE DARK SUMMONER", "GIANT GLOWING SERPENT", "THE HOODED HARVESTER", "THE FROST KING", "THE BAT QUEEN", "THE IVORY DRAGON", "THE VOID BEAST")
    val TUNE = intArrayOf(0, BossSpawnRules.TWIN, BossSpawnRules.LICH, BossSpawnRules.WYRM, BossSpawnRules.TWIN, BossSpawnRules.LICH, BossSpawnRules.WYRM, BossSpawnRules.COLOSSUS, BossSpawnRules.COLOSSUS)
    val BASE_HP = intArrayOf(0, 1700, 1800, 2100, 2200, 2300, 2200, 2600, 3000)
    val XP = intArrayOf(0, 1500, 1600, 1700, 1800, 1900, 1900, 2100, 2400)
    val MIN_HERO = intArrayOf(0, 5, 7, 9, 11, 13, 15, 17, 20)
    /** Room index (0-based, as Mon779.ROOMS): witch's hut 6, necromancer's circle 2, fountain 5. */
    val ROOM = intArrayOf(-1, 6, 2, 5, 0, 1, 3, 4, 7)
    val SCROLLS = listOf(emptyList(), listOf("VENOM", "FROST", "CINDER"), listOf("VAMPIRIC", "DOOMBLADE", "HOLY"), listOf("FROST", "SHOCK", "REFLECT"),
        listOf("VAMPIRIC", "DOOMBLADE", "REFLECT"), listOf("FROST", "HOLY", "FORTIFIED"), listOf("SHOCK", "THUNDER", "VAMPIRIC"), listOf("BRUTAL", "CINDER", "FORTIFIED"), listOf("DOOMBLADE", "SHOCK", "REGENERATION"))
    const val ADD_NAME = "IMP"

    /** v7.83: no boss in the first 90 s of a run; none within 360 px of a hero (timers and picks: SpawnPlan). */
    const val FIRST_DELAY = 90f
    const val SAFE_D = 360f

    fun idOf(name: String) = NAMES.indexOf(name).let { if (it <= 0) NONE else it }
    fun isBoss(name: String) = idOf(name) != NONE
    fun tuneId(name: String) = TUNE[idOf(name)]
    fun level(highestHeroLv: Int) = BossTier.level(highestHeroLv)
    fun hp(id: Int, lv: Int, guests: Int) = BossCommon.hp(BossTier.hp(TUNE[id], BASE_HP[id], BossCommon.TYPE_LEVEL, lv), guests)
    fun dmg(id: Int, raw: Int, lv: Int) = BossTier.dmg(TUNE[id], raw, BossCommon.TYPE_LEVEL, lv)
    fun spawnPoint(id: Int): FloatArray = when (id) {
        WITCH -> floatArrayOf(53 * 60f + 30f, 36 * 60f + 30f)    // just south-east of the hut, not the garden
        NECRO -> floatArrayOf(CIRCLE_X, CIRCLE_Y + 30f)            // in the circle
        SERPENT -> spot(2)                                         // the fountain's south rim
        else -> SB8.spawnPoint(id)                                 // v7.80
    }
    fun inRoom(id: Int, x: Float, y: Float) = Mon779.roomOf(x, y) == ROOM[id]

    fun dist(ax: Float, ay: Float, bx: Float, by: Float) = sqrt((ax - bx) * (ax - bx) + (ay - by) * (ay - by))
    /** Pulls a point back inside a circle (a leash). */
    fun clampTo(cx: Float, cy: Float, r: Float, x: Float, y: Float): FloatArray {
        val d = dist(cx, cy, x, y)
        if (d <= r || d < 0.001f) return floatArrayOf(x, y)
        return floatArrayOf(cx + (x - cx) / d * r, cy + (y - cy) / d * r)
    }
    fun isCast(k: Int) = k in 81..99 || k in 101..140   // v7.80: 101..140
    /** v7.80: a run-start spot keeps clear of every set-piece boss's spawn point. */
    fun startSafe(x: Float, y: Float) = (1..COUNT).all { val p = spawnPoint(it); dist(x, y, p[0], p[1]) >= SAFE_D + 40f }
    /** v7.80: the leash (centre x, y, radius) of each boss; the serpent and the void horror are fixed in place. */
    fun leash(id: Int): FloatArray = when (id) {
        WITCH -> floatArrayOf(HUT_X, HUT_Y, WITCH_LEASH)
        NECRO -> floatArrayOf(CIRCLE_X, CIRCLE_Y, PULL_FAR)
        SERPENT -> floatArrayOf(FOUNT_X, FOUNT_Y, RING_R)
        else -> SB8.leash(id)
    }

    // ===================== the Great Witch (room 7, the hut) =====================
    const val HUT_X = 3120f
    const val HUT_Y = 2140f
    const val WITCH_LEASH = 340f
    const val WITCH_SPEED = 115f
    const val WITCH_KEEP = 240f
    const val K_POISON = 81
    const val K_FROST = 82
    const val K_HEX = 83
    const val K_IMPS = 84
    const val K_BROOM = 85
    const val FLASK_WINDUP = 0.9f
    const val FLASK_CD = 3.2f
    const val FLASK_RANGE = 560f
    const val POOL_R = 95f
    const val POOL_T = 6f
    const val POOL_TICK = 0.5f
    const val POOL_DMG = 3
    const val FROST_POOL_DMG = 1
    const val POOL_SLOW = 1.0f
    const val POOL_MAX = 8
    const val HEX_WINDUP = 1.1f
    const val HEX_CD = 11f
    const val HEX_R = 85f
    const val HEX_DMG = 4
    const val HEX_SLOW = 3f
    const val HEX_MAGIC = 30
    const val IMP_WINDUP = 1.2f
    const val IMP_CD = 18f
    const val IMP_N = 3
    const val IMP_MAX = 4
    const val BROOM_WINDUP = 0.7f
    const val BROOM_CD = 8f
    const val BROOM_LEN = 420f
    const val BROOM_W = 60f
    const val BROOM_DMG = 9
    /** How many imps a summon brings (2 below boss Lv 10, 3 from 10; never more than IMP_MAX alive). */
    fun impsToSummon(alive: Int, bossLv: Int) = min(IMP_MAX - alive, BossTier.adds(IMP_N, bossLv)).coerceAtLeast(0)
    /** The end of a broom dash from (x, y) toward (tx, ty), kept on the leash. */
    fun broomEnd(x: Float, y: Float, tx: Float, ty: Float): FloatArray {
        val d = dist(x, y, tx, ty).coerceAtLeast(0.001f)
        val len = min(BROOM_LEN, d + 80f)
        return clampTo(HUT_X, HUT_Y, WITCH_LEASH, x + (tx - x) / d * len, y + (ty - y) / d * len)
    }
    fun flaskKind(roll: Float) = if (roll < 0.6f) K_POISON else K_FROST

    // ===================== the Necromancer (room 3, the circle) =====================
    const val CIRCLE_X = 2970f
    const val CIRCLE_Y = 720f
    const val CIRCLE_R = 170f
    const val CIRCLE_CUT = 0.5f
    const val CIRCLE_CAST = 0.6f
    const val CIRCLE_CD_RATE = 1.5f
    const val PULL_FAR = 440f
    const val HOME_R = 90f
    const val RETURN_SPEED = 1.7f
    const val RETURN_HEAL = 0.12f
    const val NECRO_SPEED = 100f
    const val NECRO_KEEP = 280f
    const val K_RAISE = 87
    const val K_VOLLEY = 88
    const val K_DRAIN = 89
    const val RAISE_WINDUP = 1.5f
    const val RAISE_CD = 16f
    const val RAISE_N = 3
    const val RAISE_MAX = 5
    const val VOLLEY_WINDUP = 0.8f
    const val VOLLEY_CD = 4.5f
    const val VOLLEY_N = 5
    const val VOLLEY_SPREAD = 0.17f
    const val VOLLEY_SPEED = 420f
    const val VOLLEY_DMG = 6
    const val VOLLEY_RANGE = 650f
    const val DRAIN_WINDUP = 1.0f
    const val DRAIN_CD = 9f
    const val DRAIN_RANGE = 520f
    const val DRAIN_DMG = 8
    const val DRAIN_HEAL = 2
    const val DRAIN_SHOW = 0.8f
    const val HINT = "He draws power from the circle!"
    fun inCircle(x: Float, y: Float) = dist(x, y, CIRCLE_X, CIRCLE_Y) <= CIRCLE_R
    fun damageTaken(dmg: Int, inCircle: Boolean) = if (!inCircle || dmg <= 1) dmg else max(1, (dmg * CIRCLE_CUT).roundToInt())
    fun windup(base: Float, inCircle: Boolean) = if (inCircle) base * CIRCLE_CAST else base
    fun cdRate(inCircle: Boolean) = if (inCircle) CIRCLE_CD_RATE else 1f
    fun mustReturn(x: Float, y: Float) = dist(x, y, CIRCLE_X, CIRCLE_Y) > PULL_FAR
    fun home(x: Float, y: Float) = dist(x, y, CIRCLE_X, CIRCLE_Y) <= HOME_R
    /** Where raised skeletons climb out: on the circle's edge. */
    fun raiseSpots(n: Int, a0: Float): List<FloatArray> = (0 until n).map { k ->
        val a = a0 + k * 2f * PI.toFloat() / max(1, n)
        floatArrayOf(CIRCLE_X + cos(a) * (CIRCLE_R - 10f), CIRCLE_Y + sin(a) * (CIRCLE_R - 10f))
    }
    fun raiseCount(alive: Int, bossLv: Int) = min(RAISE_MAX - alive, BossTier.adds(RAISE_N, bossLv)).coerceAtLeast(0)
    /** The angles of a bolt volley around the aim. */
    fun volley(aim: Float): FloatArray = FloatArray(VOLLEY_N) { aim + (it - (VOLLEY_N - 1) / 2f) * VOLLEY_SPREAD }

    // ===================== the Giant Spectral Serpent (room 6, the fountain) =====================
    const val FOUNT_X = 1800f
    const val FOUNT_Y = 2110f
    const val RING_R = 200f
    const val SPOTS = 8
    const val K_JET = 92
    const val K_COIL = 93
    const val K_BITE = 94
    const val K_DIVE = 95
    const val JET_WINDUP = 1.0f
    const val JET_CD = 5f
    const val JET_LEN = 560f
    const val JET_W = 56f
    const val JET_DMG = 10
    const val JET_SLOW = 0.8f
    const val COIL_WINDUP = 1.3f
    const val COIL_CD = 11f
    const val COIL_IN = 110f
    const val COIL_OUT = 340f
    const val COIL_DMG = 12
    const val BITE_WINDUP = 0.6f
    const val BITE_CD = 3.5f
    const val BITE_REACH = 190f
    const val BITE_R = 85f
    const val BITE_DMG = 13
    const val DIVE_WINDUP = 0.5f
    const val DIVE_CD = 9f
    const val UNDER_T = 1.8f
    const val SURF_R = 110f
    const val SURF_DMG = 8
    const val SERPENT_REACH = 900f
    /** Its surfacing spots, around the fountain (the tether: it is always at one of them). */
    fun spot(k: Int): FloatArray {
        val a = Math.floorMod(k, SPOTS) * 2f * PI.toFloat() / SPOTS
        return floatArrayOf(FOUNT_X + cos(a) * RING_R, FOUNT_Y + sin(a) * RING_R * 0.85f)
    }
    fun nearestSpot(x: Float, y: Float): Int = (0 until SPOTS).minByOrNull { val s = spot(it); dist(x, y, s[0], s[1]) } ?: 0
    /** Where it resurfaces: at least two spots away, toward the hero when it can. */
    fun nextSpot(cur: Int, heroX: Float, heroY: Float, roll: Float): Int {
        val opts = (0 until SPOTS).filter { val dd = abs(Math.floorMod(it - cur, SPOTS)); min(dd, SPOTS - dd) >= 2 }
        val sorted = opts.sortedBy { val s = spot(it); dist(heroX, heroY, s[0], s[1]) }
        return sorted[min(sorted.size - 1, (roll * 2.99f).toInt())]
    }
    fun inCoil(x: Float, y: Float) = dist(x, y, FOUNT_X, FOUNT_Y).let { it in COIL_IN..COIL_OUT }
    fun biteSpot(sx: Float, sy: Float, tx: Float, ty: Float): FloatArray {
        val d = dist(sx, sy, tx, ty).coerceAtLeast(0.001f)
        val l = min(BITE_REACH, d)
        return floatArrayOf(sx + (tx - sx) / d * l, sy + (ty - sy) / d * l)
    }
    fun jetEnd(sx: Float, sy: Float, tx: Float, ty: Float): FloatArray {
        val d = dist(sx, sy, tx, ty).coerceAtLeast(0.001f)
        return floatArrayOf(sx + (tx - sx) / d * JET_LEN, sy + (ty - sy) / d * JET_LEN)
    }
    fun angleTo(sx: Float, sy: Float, tx: Float, ty: Float) = atan2(ty - sy, tx - sx)
}
