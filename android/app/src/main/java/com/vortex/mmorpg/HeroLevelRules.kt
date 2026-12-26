package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/**
 * v7.60 no level cap. The hero levels forever: every level costs
 * level x 3,000 XP, with that requirement doubling every 20 levels
 * (v9.69: levels 1-20 x1, 21-40 x2, 41-60 x4, and so on), and still
 * rolls max HP and gives 2 stat and 2 ability
 * points. Spells and skills still stop at their caps (class 20, off-class 5,
 * Apprentice 10, plus runes) and stats stop at 20, so from Lv21 on every level
 * also gives a small Heroic bonus: +1% damage and, every 10 levels, +1 to hit.
 *
 * The "model hero" below is what monsters are balanced against (MonsterLevelRules):
 * a Longsword (4), the main stat raised every level (mod +5 by Lv10), abilities
 * worth about 1 + level/4 extra damage (stops at 20), gear kept at the Smith's
 * max (half the hero level), a heavy set and a shield, Con raised early.
 */
object HeroLevelRules {
    /** Where abilities, stats and the old level cap stop. */
    const val SOFT_CAP = 20
    /** Math safety only (no real hero gets here). */
    const val HARD_MAX = 1_000_000
    const val XP_PER_LEVEL = 3000L   // v8.68: leveling is 3x slower (was 1000)
    const val HEROIC_DMG_PCT = 1
    const val HEROIC_HIT_EVERY = 10
    /** v7.61: the model hero spends about half its spare points (1 a level past 20) on Mastery (+1% each). */
    const val MODEL_MASTERY_PER_LEVEL = 1

    fun clampLevel(lv: Int) = lv.coerceIn(1, HARD_MAX)

    /**
     * XP to reach the next level (v9.69): level x 3,000, doubled for every
     * completed block of 20 levels — levels 1-20 x1, 21-40 x2, 41-60 x4,
     * 61-80 x8, etc. Long math with saturation, returned as Int for the
     * existing save/UI fields. Banked XP is untouched; only the target moves.
     */
    fun xpForNext(lv: Int): Int {
        val level = clampLevel(lv)
        val doublings = (level - 1) / 20
        var required = XP_PER_LEVEL * level
        repeat(doublings) {
            if (required >= Int.MAX_VALUE.toLong()) return Int.MAX_VALUE
            required *= 2L
        }
        return required.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

    fun pastCap(lv: Int) = max(0, lv - SOFT_CAP)
    /** +1% damage per level past 20. */
    fun heroicDmgPct(lv: Int) = pastCap(lv) * HEROIC_DMG_PCT
    /** A hit with the Heroic bonus (rounded down, never less than the hit). */
    fun heroicDmg(dmg: Int, lv: Int): Int {
        val p = heroicDmgPct(lv)
        if (dmg <= 0 || p <= 0) return dmg
        return max(dmg.toLong(), dmg.toLong() * (100 + p) / 100).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }
    /** +1 to hit per 10 levels past 20. */
    fun heroicHit(lv: Int) = pastCap(lv) / HEROIC_HIT_EVERY

    // ---- the model hero ----
    const val MODEL_WEAPON = 4.0
    const val MODEL_PIECES = 7       // 6 armor pieces + a shield
    fun modelGear(lv: Int) = clampLevel(lv) / 2
    fun modelStatMod(lv: Int) = min(5, clampLevel(lv) / 2)
    fun modelMasteryPct(lv: Int) = pastCap(lv) * MODEL_MASTERY_PER_LEVEL
    fun modelAbility(lv: Int) = 1.0 + min(clampLevel(lv), SOFT_CAP) / 4.0

    /** The model hero's average weapon hit. v9.40: gear factor is the real
     *  +5% per weapon level (GearRules since v8.40), not the old +10% — the
     *  old factor made monsters ~11% too tanky at Lv20, ~20% at Lv40. */
    fun modelHit(lv: Int): Double {
        val l = clampLevel(lv)
        val g = modelGear(l)
        return (MODEL_WEAPON + modelStatMod(l) + modelAbility(l)) * (1.0 + 0.05 * g) * (1.0 + heroicDmgPct(l) / 100.0) * (1.0 + modelMasteryPct(l) / 100.0)
    }

    /** The model hero's max HP: 10 + Con + average level-up rolls (5.5 + Con mod)
     *  + heavy legs + the extra HP of armor past +10. */
    fun modelHp(lv: Int): Double {
        val l = clampLevel(lv)
        val con = min(20, 10 + l)
        var mods = 0.0
        for (k in 2..min(l, 10)) mods += min(5, k / 2)
        if (l > 10) mods += 5.0 * (l - 10)
        val g = modelGear(l)
        val legs = 1 + 3 + min(g, GearRules.MAX_LEVEL) / 2
        return 10.0 + con + 5.5 * (l - 1) + mods + legs + MODEL_PIECES * ArmorRules.overHp(g)
    }

    /** The model hero's block (heavy set + shield, capped at 50%). */
    fun modelBlock(lv: Int): Double {
        val g = modelGear(lv)
        val pm = ArmorRules.blockPm(List(6) { 3 to g }, g, 0)
        return pm / 1000.0
    }

    /** HP after block: how much raw monster damage the model hero can take. */
    fun modelEhp(lv: Int) = modelHp(lv) / (1.0 - modelBlock(lv))
}
