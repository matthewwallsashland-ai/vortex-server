package com.vortex.mmorpg

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * v7.65: three new bosses (pure rules, tested on a PC). All three: level from the
 * heroes (see each), HP +50% per guest (up to 5, like the Lich), immune to charm,
 * polymorph and fear, no plain bite (every hit is a telegraphed move), and a
 * themed scroll + 2 better gear drops + a coin pile for every player.
 */
object BossCommon {
    const val HP_PER_GUEST = 0.5f
    const val MAX_GUESTS = 5
    const val TYPE_LEVEL = 3
    const val BASE_AC = 12
    const val GEAR_DROPS = 2
    const val GEAR_BONUS = 2
    const val COIN_DROP = 60
    const val RANK3_CHANCE = 0.25f
    fun hp(base: Int, guests: Int): Int = (base * (1f + HP_PER_GUEST * guests.coerceIn(0, MAX_GUESTS))).roundToInt().coerceAtLeast(1)
    fun scroll(list: List<String>, pick: Int, roll: Float) = EnchantRules.encode(list[Math.floorMod(pick, list.size)], if (roll < 0.02f) 4 else if (roll < RANK3_CHANCE) 3 else 2)   // v10.21: 2% Mythic
    fun coins(lv: Int) = MonsterLevelRules.coins(COIN_DROP, lv)
    fun cdMult(phase2: Boolean, mult: Float) = if (phase2) mult else 1f
    /** Is (px, py) within w of the segment (ax, ay)-(bx, by)? */
    fun nearSegment(ax: Float, ay: Float, bx: Float, by: Float, px: Float, py: Float, w: Float): Boolean {
        val vx = bx - ax; val vy = by - ay
        val l2 = vx * vx + vy * vy
        if (l2 <= 0f) return (px - ax) * (px - ax) + (py - ay) * (py - ay) <= w * w
        val t = (((px - ax) * vx + (py - ay) * vy) / l2).coerceIn(0f, 1f)
        val cx = ax + vx * t - px; val cy = ay + vy * t - py
        return cx * cx + cy * cy <= w * w
    }
    /** From (ax, ay) toward (tx, ty), len long. */
    fun along(ax: Float, ay: Float, tx: Float, ty: Float, len: Float): Pair<Float, Float> {
        val dx = tx - ax; val dy = ty - ay
        val d = sqrt(dx * dx + dy * dy)
        if (d < 1f) return (ax + len) to ay
        return (ax + dx / d * len) to (ay + dy / d * len)
    }
}

/**
 * GRAVE COLOSSUS: a giant of grave bones that walks the graveyard (Room 1).
 * Stomp (foot raised, a ring fills): shockwave around it. Bone Throw (arm back, a
 * target circle): a boulder of bones lands on you, at range. Grave Call (arms up):
 * skeletons claw out of the nearest of the 48 graves. Every 25% of its HP lost its
 * legs break: it drops to its knees for STAGGER_T s - it can't act and takes
 * STAGGER_TAKEN x damage. Phase 2 at half HP: faster, 3 skeletons a call.
 */
object ColossusRules {
    const val NAME = "Stone Colossus"
    const val MIN_HERO_LEVEL = 5
    const val OVER = 0
    const val BASE_HP = 2000
    const val ATK = 6
    const val BITE = 10
    const val XP = 1600
    const val SPEED = 70f
    /** Room 1 (cols 2-17, rows 2-21), clear of the tombstones (rows 14-20). */
    val GRAVEYARD_TILES = listOf(9 to 7, 10 to 7, 8 to 8, 11 to 9, 6 to 7, 13 to 6, 9 to 10, 14 to 9, 4 to 9)
    const val LEASH = 560f
    const val K_STOMP = 51
    const val K_THROW = 52
    const val K_CALL = 53
    const val STOMP_R = 220f
    const val STOMP_DMG = 8
    const val STOMP_CD = 6f
    const val STOMP_WINDUP = 0.9f
    const val THROW_R = 85f
    const val THROW_DMG = 7
    const val THROW_CD = 4.5f
    const val THROW_WINDUP = 1.0f
    const val THROW_RANGE = 900f
    const val CALL_CD = 16f
    const val CALL_WINDUP = 0.8f
    const val CALL_N = 2
    const val CALL_N2 = 3
    const val CALL_CAP = 5
    const val CALL_GRAVE_R = 1200f
    const val STAGGER_T = 4f
    const val STAGGER_TAKEN = 1.5f
    const val PHASE2_CD = 0.75f
    val SCROLLS = listOf("HOLY", "BRUTAL", "FORTIFIED")
    fun level(highest: Int) = BossTier.level(highest)
    fun windup(k: Int) = when (k) { K_STOMP -> STOMP_WINDUP; K_THROW -> THROW_WINDUP; K_CALL -> CALL_WINDUP; else -> 0f }
    fun isCast(k: Int) = k in K_STOMP..K_CALL
    fun phase2(hp: Int, max: Int) = max > 0 && hp.toLong() * 2 <= max.toLong()
    /** Stagger thresholds passed so far (75%, 50%, 25%): 0..3. */
    fun staggers(hp: Int, max: Int): Int {
        if (max <= 0) return 0
        val lost = (max - hp.coerceAtLeast(0)).toLong() * 4
        return min(3L, lost / max).toInt()
    }
    fun callCount(alive: Int, phase2: Boolean) = max(0, min(if (phase2) CALL_N2 else CALL_N, CALL_CAP - alive))
    fun damageTaken(dmg: Int, staggered: Boolean) = if (staggered) (dmg * STAGGER_TAKEN).roundToInt() else dmg
    /** Keep it in its graveyard: a step that would leave LEASH is pulled back. */
    fun leash(hx: Float, hy: Float, x: Float, y: Float): Pair<Float, Float> {
        val dx = x - hx; val dy = y - hy
        val d = sqrt(dx * dx + dy * dy)
        if (d <= LEASH) return x to y
        return (hx + dx / d * LEASH) to (hy + dy / d * LEASH)
    }
}

/**
 * STORM WYRM: circles high over the place it was called (drifting after its prey).
 * In the air it takes AIR_MULT damage (only reach it under its shadow or at range);
 * it calls Lightning (circles on the ground) and Dive-bombs (a red target, then it
 * slams down and sits low for RECOVER_T s). Every AIR_T s it Lands (a landing
 * circle) for LAND_T s and breathes Fire in a cone (a cone tell) - then it takes
 * LAND_MULT damage: the window to hit it hardest. Phase 2 at 40%: faster, 3 bolts.
 */
object WyrmRules {
    const val NAME = "Storm Wyrm"
    const val MIN_HERO_LEVEL = 5
    const val OVER = 0
    const val BASE_HP = 1300
    const val ATK = 6
    const val BITE = 10
    const val XP = 1800
    const val ORBIT_R = 340f
    const val ORBIT_SPEED = 0.85f
    const val DRIFT = 70f
    const val AIR_ALT = 150f
    const val AIR = 0
    const val RECOVER = 1
    const val LANDED = 2
    const val AIR_T = 16f
    const val LAND_T = 8f
    const val RECOVER_T = 1.4f
    const val AIR_MULT = 0.35f
    const val LAND_MULT = 1.5f
    const val K_LIGHT = 41
    const val K_DIVE = 42
    const val K_BREATH = 43
    const val K_LAND = 44
    const val LIGHT_CD = 4f
    const val LIGHT_N = 2
    const val LIGHT_N2 = 3
    const val LIGHT_R = 90f
    const val LIGHT_DMG = 5
    const val LIGHT_WINDUP = 1.0f
    const val LIGHT_SCATTER = 150f
    const val DIVE_CD = 7f
    const val DIVE_R = 115f
    const val DIVE_DMG = 10
    const val DIVE_WINDUP = 1.0f
    const val BREATH_CD = 3f
    const val BREATH_LEN = 380f
    const val BREATH_HALF = 0.5f
    const val BREATH_DMG = 10
    const val BREATH_WINDUP = 0.9f
    const val LAND_WINDUP = 1.2f
    const val LAND_OFF = 200f
    const val PHASE2_CD = 0.75f
    val SCROLLS = listOf("THUNDER", "SHOCK", "CINDER")
    fun level(highest: Int) = BossTier.level(highest)
    fun windup(k: Int) = when (k) { K_LIGHT -> LIGHT_WINDUP; K_DIVE -> DIVE_WINDUP; K_BREATH -> BREATH_WINDUP; K_LAND -> LAND_WINDUP; else -> 0f }
    fun isCast(k: Int) = k in K_LIGHT..K_LAND
    fun phase2(hp: Int, max: Int) = max > 0 && hp.toLong() * 5 <= max.toLong() * 2
    fun damageMult(state: Int) = when (state) { AIR -> AIR_MULT; LANDED -> LAND_MULT; else -> 1f }
    fun damageTaken(dmg: Int, state: Int) = max(if (dmg > 0) 1 else 0, (dmg * damageMult(state)).roundToInt())
    fun altitude(state: Int) = if (state == AIR) AIR_ALT else 0f
    fun lightCount(phase2: Boolean) = if (phase2) LIGHT_N2 else LIGHT_N
    /** The breath's cone: from the wyrm toward the aim, BREATH_LEN long, BREATH_HALF wide each side. */
    fun breathHits(bx: Float, by: Float, ax: Float, ay: Float, px: Float, py: Float): Boolean {
        val dx = px - bx; val dy = py - by
        val d2 = dx * dx + dy * dy
        if (d2 > BREATH_LEN * BREATH_LEN) return false
        if (d2 < 30f * 30f) return true
        var da = atan2(dy, dx) - atan2(ay - by, ax - bx)
        while (da > Math.PI) da -= (2 * Math.PI).toFloat()
        while (da < -Math.PI) da += (2 * Math.PI).toFloat()
        return abs(da) <= BREATH_HALF
    }
    /** Where it is on its circle. */
    fun orbit(ax: Float, ay: Float, ang: Float): Pair<Float, Float> = (ax + kotlin.math.cos(ang) * ORBIT_R) to (ay + kotlin.math.sin(ang) * ORBIT_R * 0.7f)
    /** The circle's center drifts toward its prey. */
    fun drift(ax: Float, ay: Float, tx: Float, ty: Float, dt: Float): Pair<Float, Float> {
        val dx = tx - ax; val dy = ty - ay
        val d = sqrt(dx * dx + dy * dy)
        if (d < 1f) return ax to ay
        val st = min(d, DRIFT * dt)
        return (ax + dx / d * st) to (ay + dy / d * st)
    }
}

/**
 * SHADOW TWIN: a dark copy of the strongest hero in the arena (the highest level;
 * solo that's you). Same class, same level, a scaled-down copy: HP from its class,
 * and a kit of that class's moves, each with a tell. Enraged at 30%: faster.
 */
object TwinRules {
    const val NAME = "Mirror Twin"
    const val MIN_HERO_LEVEL = 5
    const val OVER = 0
    const val BASE_HP = 1800
    const val ATK = 6
    const val BITE = 7
    const val XP = 1500
    const val SPEED = 150f
    const val SPAWN_D = 360f
    const val KEEP_D = 320f
    val CLASSES = listOf("WARRIOR", "ROGUE", "MAGE", "CLERIC", "NECROMANCER", "APPRENTICE",
        "PALADIN", "DRUID", "RANGER", "MONK", "BARD", "BERSERKER")   // v7.67: appended (older phones show unknown ones as Apprentice)
    fun clsIndex(name: String) = CLASSES.indexOf(name).let { if (it < 0) 5 else it }
    fun clsName(i: Int) = CLASSES.getOrElse(i) { "APPRENTICE" }
    fun hpFactor(cls: Int) = when (clsName(cls)) { "WARRIOR" -> 1.25f; "ROGUE" -> 0.95f; "MAGE" -> 1.05f; "CLERIC" -> 0.95f; "NECROMANCER" -> 0.95f
        "PALADIN" -> 1.0f; "DRUID" -> 0.85f; "RANGER" -> 0.75f; "MONK" -> 1.0f; "BARD" -> 0.85f; "BERSERKER" -> 1.1f; else -> 1f }
    fun ranged(cls: Int) = clsName(cls) in setOf("ROGUE", "MAGE", "NECROMANCER", "DRUID", "RANGER", "BARD")
    fun label(cls: Int) = "MIRROR " + when (clsName(cls)) { "NECROMANCER" -> "SUMMONER"; else -> clsName(cls) }
    fun level(heroLv: Int) = BossTier.level(heroLv)
    const val K_CLEAVE = 31
    const val K_CHARGE = 32
    const val K_BOLTS = 33
    const val K_NOVA = 34
    const val K_SMITE = 35
    const val K_MEND = 36
    const val K_RAISE = 37
    const val K_STEP = 38
    const val K_NBOLT = 39
    const val CLEAVE_R = 150f; const val CLEAVE_DMG = 9; const val CLEAVE_CD = 5f; const val CLEAVE_WINDUP = 0.6f
    const val CHARGE_LEN = 420f; const val CHARGE_W = 55f; const val CHARGE_DMG = 9; const val CHARGE_CD = 8f; const val CHARGE_WINDUP = 0.8f
    const val BOLT_N = 3; const val BOLT_SPREAD = 0.18f; const val BOLT_DMG = 5; const val BOLT_SPEED = 460f; const val BOLT_CD = 4.5f; const val BOLT_WINDUP = 0.6f
    const val NOVA_R = 230f; const val NOVA_DMG = 8; const val NOVA_CD = 9f; const val NOVA_WINDUP = 1.0f; const val NOVA_SLOW = 1.5f
    const val SMITE_R = 95f; const val SMITE_DMG = 9; const val SMITE_CD = 6f; const val SMITE_WINDUP = 1.0f
    const val MEND_PCT = 0.06f; const val MEND_CD = 14f; const val MEND_WINDUP = 1.5f
    const val RAISE_N = 2; const val RAISE_CAP = 4; const val RAISE_CD = 15f; const val RAISE_WINDUP = 1.0f
    const val STEP_R = 110f; const val STEP_DMG = 10; const val STEP_CD = 9f; const val STEP_WINDUP = 0.8f; const val STEP_BEHIND = 70f
    const val NBOLT_DMG = 9; const val NBOLT_SPEED = 380f; const val NBOLT_CD = 3.5f; const val NBOLT_WINDUP = 0.5f
    const val RANGE = 800f
    const val ENRAGE_CD = 0.7f
    val SCROLLS = listOf("VAMPIRIC", "DOOMBLADE", "REFLECT")
    /** The twin's moves, an attack first (a low-level hero has few abilities, see kitSize). */
    fun kit(cls: Int): List<Int> = when (clsName(cls)) {
        "WARRIOR" -> listOf(K_CLEAVE, K_CHARGE)
        "ROGUE" -> listOf(K_BOLTS, K_STEP)
        "MAGE" -> listOf(K_BOLTS, K_NOVA)
        "CLERIC" -> listOf(K_CLEAVE, K_SMITE, K_MEND)
        "NECROMANCER" -> listOf(K_NBOLT, K_RAISE)
        "PALADIN" -> listOf(K_CLEAVE, K_SMITE, K_MEND)
        "DRUID" -> listOf(K_BOLTS, K_NOVA, K_MEND)
        "RANGER" -> listOf(K_BOLTS, K_STEP, K_MEND)
        "MONK" -> listOf(K_CHARGE, K_CLEAVE, K_STEP)
        "BARD" -> listOf(K_BOLTS, K_NOVA, K_MEND)
        "BERSERKER" -> listOf(K_CLEAVE, K_CHARGE, K_STEP)
        else -> listOf(K_CLEAVE, K_SMITE, K_BOLTS)
    }
    /** v7.66: tier 5 = 1 move, tier 10-15 = 2, tier 20+ = the whole kit. */
    fun kitSize(tier: Int) = if (tier < 10) 1 else if (tier < 20) 2 else 3
    fun kit(cls: Int, tier: Int): List<Int> = kit(cls).take(kitSize(tier))
    fun isCast(k: Int) = k in K_CLEAVE..K_NBOLT
    fun windup(k: Int) = when (k) {
        K_CLEAVE -> CLEAVE_WINDUP; K_CHARGE -> CHARGE_WINDUP; K_BOLTS -> BOLT_WINDUP; K_NOVA -> NOVA_WINDUP; K_SMITE -> SMITE_WINDUP
        K_MEND -> MEND_WINDUP; K_RAISE -> RAISE_WINDUP; K_STEP -> STEP_WINDUP; K_NBOLT -> NBOLT_WINDUP; else -> 0f
    }
    fun cd(k: Int) = when (k) {
        K_CLEAVE -> CLEAVE_CD; K_CHARGE -> CHARGE_CD; K_BOLTS -> BOLT_CD; K_NOVA -> NOVA_CD; K_SMITE -> SMITE_CD
        K_MEND -> MEND_CD; K_RAISE -> RAISE_CD; K_STEP -> STEP_CD; K_NBOLT -> NBOLT_CD; else -> 5f
    }
    /** How close the target must be for each move. */
    fun reach(k: Int) = when (k) { K_CLEAVE -> CLEAVE_R * 0.85f; K_CHARGE -> CHARGE_LEN * 0.9f; K_NOVA -> NOVA_R * 0.85f; K_MEND -> 99999f; K_RAISE -> RANGE; else -> RANGE }
    fun enraged(hp: Int, max: Int) = max > 0 && hp.toLong() * 10 <= max.toLong() * 3
    fun mendWanted(hp: Int, max: Int) = max > 0 && hp.toLong() * 10 < max.toLong() * 8
    fun mendHeal(max: Int) = max(1, (max * MEND_PCT).roundToInt())
    fun raiseCount(alive: Int) = max(0, min(RAISE_N, RAISE_CAP - alive))
    fun hpFor(cls: Int, lv: Int, guests: Int) = BossCommon.hp(BossTier.hp(5, (BASE_HP * hpFactor(cls)).roundToInt(), BossCommon.TYPE_LEVEL, lv), guests)
}
