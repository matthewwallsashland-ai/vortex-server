package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * v7.63 THORNMAW, the plant boss. Pure rules (no Android), tested on a PC.
 *
 * A giant carnivorous plant that blooms in the wildflower garden (tiles 46-51 x 32-36)
 * every EVERY_KILLS kills, once a hero is Lv MIN_HERO_LEVEL+, while no boss is up.
 * It is rooted (never moves, can't be knocked back, charmed or polymorphed) and
 * every attack has a tell first:
 *  - Chomp (0.55 s, its maw opens, a red ring): bites everything near it.
 *  - Vine Lash (0.9 s, a green band on the ground): a vine slams down a line.
 *  - Thorn Volley (0.6 s, thorns bristle, fan lines): a fan of thorns, any range in
 *    sight; faster when nobody is close (no free kiting).
 *  - Spore Burst (1 s, pods swell, a circle where they land): spore clouds that
 *    hurt and slow for SPORE_T s.
 *  - Saplings: every SAPLING_CD s it grows small walking plants (cap SAPLING_CAP).
 *  - Phase 2 at half HP (Enraged Bloom): 3 saplings at once, a wider volley,
 *    every cooldown x PHASE2_CD_MULT, the maw glows red.
 * Damage numbers are "raw" like other monsters' (scaled by its level in the game).
 * Level: highest hero + OVER; HP +50% per guest (like the Lich).
 * Loot: a nature enchant scroll (Thorns, Venom or Regeneration, rank II, 25% rank III),
 * two gear drops rolled GEAR_BONUS levels higher (still capped at the Smith max) and a
 * big coin pile. XP: its type XP (1500) through the usual level rules.
 */
object PlantBossRules {
    const val NAME = "Thornmaw"
    const val EVERY_KILLS = 60
    const val MIN_HERO_LEVEL = 5
    const val OVER = 1
    const val HP_PER_GUEST = 0.5f
    const val MAX_GUESTS = 5
    /** MonsterType numbers (kept here so the tests see them). */
    const val TYPE_LEVEL = 3
    const val BASE_HP = 2000
    const val BASE_AC = 12
    const val BASE_ATK = 6
    const val BITE_DMG = 8
    const val XP = 1500
    const val SAPLING_HP = 10
    const val SAPLING_AC = 11
    const val SAPLING_ATK = 3
    const val SAPLING_DMG = 3
    const val SAPLING_XP = 40

    fun level(highestHeroLv: Int) = BossTier.level(highestHeroLv)
    fun hp(base: Int, guests: Int): Int = (base * (1f + HP_PER_GUEST * guests.coerceIn(0, MAX_GUESTS))).roundToInt().coerceAtLeast(1)
    fun due(killsSince: Int, plantAlive: Boolean, lichAlive: Boolean, highestHeroLv: Int) =
        !plantAlive && !lichAlive && killsSince >= EVERY_KILLS && highestHeroLv >= MIN_HERO_LEVEL

    // where: the wildflower garden (tiles), tried center-out
    val GARDEN_TILES: List<Pair<Int, Int>> = listOf(49 to 34, 48 to 34, 49 to 35, 48 to 35, 50 to 34, 47 to 34, 50 to 35, 49 to 33, 48 to 33, 47 to 35, 51 to 34, 46 to 34)

    // ---- attacks (cast kinds 21-24 so they never clash with the undead's 1-3) ----
    const val K_CHOMP = 21
    const val K_LASH = 22
    const val K_VOLLEY = 23
    const val K_SPORES = 24
    const val CHOMP_R = 190f
    const val CHOMP_DMG = 6
    const val CHOMP_CD = 6f
    const val CHOMP_WINDUP = 0.7f
    const val LASH_LEN = 620f
    const val LASH_W = 50f
    const val LASH_DMG = 5
    const val LASH_CD = 6f
    const val LASH_WINDUP = 0.9f
    const val VOLLEY_RANGE = 1100f
    const val VOLLEY_N = 5
    const val VOLLEY_N2 = 7
    const val VOLLEY_SPREAD = 0.2f
    const val VOLLEY_DMG = 2
    const val VOLLEY_SPEED = 520f
    const val VOLLEY_CD = 6f
    const val VOLLEY_WINDUP = 0.6f
    /** Nobody this close: the volley comes 30% faster. */
    const val KITE_D = 480f
    const val KITE_CD_MULT = 0.7f
    const val SPORE_CD = 12f
    const val SPORE_WINDUP = 1.0f
    const val SPORE_N = 3
    const val SPORE_R = 95f
    const val SPORE_T = 6f
    const val SPORE_TICK = 0.5f
    const val SPORE_DMG = 2
    const val SPORE_SLOW = 1.0f
    const val SPORE_SCATTER = 130f
    const val SPORE_MAX = 9
    const val SAPLING_CD = 14f
    const val SAPLING_N = 2
    const val SAPLING_CAP = 4
    const val PHASE2_SAPLINGS = 3
    const val PHASE2_CD_MULT = 0.7f

    fun windup(kind: Int) = when (kind) { K_CHOMP -> CHOMP_WINDUP; K_LASH -> LASH_WINDUP; K_VOLLEY -> VOLLEY_WINDUP; K_SPORES -> SPORE_WINDUP; else -> 0f }
    fun isPlantCast(kind: Int) = kind in K_CHOMP..K_SPORES
    /** Phase 2 from half HP down. */
    fun phase2(hp: Int, max: Int) = max > 0 && hp.toLong() * 2 <= max.toLong()
    fun cd(base: Float, phase2: Boolean, kiting: Boolean = false) =
        base * (if (phase2) PHASE2_CD_MULT else 1f) * (if (kiting) KITE_CD_MULT else 1f)
    fun volleyCount(phase2: Boolean) = if (phase2) VOLLEY_N2 else VOLLEY_N
    /** Angles of the volley's thorns around the aim. */
    fun volleyAngles(aim: Float, phase2: Boolean): List<Float> {
        val n = volleyCount(phase2)
        return List(n) { aim + (it - (n - 1) / 2f) * VOLLEY_SPREAD }
    }
    /** The lash's far end: from the plant through the aim point, LASH_LEN long. */
    fun lashEnd(bx: Float, by: Float, ax: Float, ay: Float): Pair<Float, Float> {
        val dx = ax - bx; val dy = ay - by
        val d = sqrt(dx * dx + dy * dy)
        if (d < 1f) return (bx + LASH_LEN) to by
        return (bx + dx / d * LASH_LEN) to (by + dy / d * LASH_LEN)
    }
    /** Is (px, py) under the vine (a band LASH_W from the line, plant to end)? */
    fun lashHits(bx: Float, by: Float, ex: Float, ey: Float, px: Float, py: Float): Boolean {
        val vx = ex - bx; val vy = ey - by
        val l2 = vx * vx + vy * vy
        if (l2 <= 0f) return false
        val t = (((px - bx) * vx + (py - by) * vy) / l2).coerceIn(0f, 1f)
        val cx = bx + vx * t - px; val cy = by + vy * t - py
        return cx * cx + cy * cy <= LASH_W * LASH_W
    }
    fun saplingsToGrow(alive: Int, phase2Burst: Boolean) =
        max(0, min(if (phase2Burst) PHASE2_SAPLINGS else SAPLING_N, SAPLING_CAP + (if (phase2Burst) 1 else 0) - alive))

    // ---- loot ----
    val SCROLLS = listOf("THORNS", "VENOM", "REGENERATION")
    const val SCROLL_RANK3_CHANCE = 0.25f
    const val GEAR_DROPS = 2
    const val GEAR_BONUS = 2
    const val COIN_DROP = 60          // through MonsterLevelRules.coins (grows with level)
    fun scroll(pick: Int, roll: Float): String = EnchantRules.encode(SCROLLS[Math.floorMod(pick, SCROLLS.size)], if (roll < 0.02f) 4 else if (roll < SCROLL_RANK3_CHANCE) 3 else 2)   // v10.21: 2% Mythic
    fun coins(lv: Int) = MonsterLevelRules.coins(COIN_DROP, lv)
}
