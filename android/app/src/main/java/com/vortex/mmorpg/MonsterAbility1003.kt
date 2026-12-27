package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v10.03: monster skills and spells hit harder and land more
 * often, especially at higher levels (Matthew: "increase
 * monsters damage from skills and spells and their accuracy
 * as well — higher levels they don't do enough damage").
 *
 * Why they fell behind: ability raw values are small flat
 * numbers scaled by the same level curve as bites, but that
 * curve soft-caps past Lv30 (v9.34 square-root) while hero
 * block/resistance/shields keep stacking to their caps, so a
 * same-level monster's spells and skills took a shrinking
 * share of hero HP. Bites are NOT changed here — only
 * skill/spell/ability damage (HIT_SPELL, HIT_SHOT, monster
 * HIT_AREA, and melee skills inside monsterAttacks /
 * crawlerMoves / styleAbility994 / world-boss and undead
 * kits, flagged in GameView).
 *
 * Early game stays easy: no bonus at Lv1-5. Damage then
 * ramps +4% per level to Lv20 (x1.60), +2% per level after,
 * capped x2.20 at Lv50+. Spell accuracy (d20 + monAtk vs
 * Wisdom Defense) gains +1 per 5 levels past 5, capped +6
 * at Lv35+; monster projectiles also fly faster per level
 * (+1% per level past 5, capped +35% at Lv40+) so they are
 * harder to dodge. Melee skills already auto-hit in range,
 * so their accuracy is unchanged.
 */
object MonsterAbility1003 {
    /** Skill/spell damage multiplier by monster level. */
    fun dmgMult(lv: Int): Double {
        val past = max(0, lv - 5)
        return 1.0 + 0.04 * min(15, past) + 0.02 * min(30, max(0, lv - 20))
    }

    /** Buffed ability damage (never below the unbuffed value). */
    fun dmg(raw: Int, lv: Int): Int =
        if (raw <= 0) raw else max(raw, (raw * dmgMult(lv)).roundToInt())

    /** Extra spell accuracy: +1 per 5 levels past 5, capped +6. */
    fun accBonus(lv: Int): Int = min(6, max(0, lv - 5) / 5)

    /** Monster projectile speed multiplier (harder to dodge). */
    fun projSpeedMult(lv: Int): Float =
        1f + min(35, max(0, lv - 5)) / 100f
}
