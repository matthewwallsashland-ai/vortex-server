package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Monster levels (v7.58; v7.60 no level cap). Every monster gets its own level,
 * rolled around the level of the hero nearest to where it spawns. Its type's
 * printed stats (MonsterType) are its stats at the type's own level (1-3).
 *
 * v7.60 stat curves: up to Lv10 the same as v7.58 (+15% HP, +8% damage a level).
 * From Lv10 on they follow the model hero (HeroLevelRules): HP grows like the
 * hero's hit, so a same-level monster takes the same number of hits; damage grows
 * like the hero's HP after block, so a hit takes the same share of HP.
 * Attack and AC: as v7.58 up to Lv20; past 20, AC +1 per 10 levels (the hero's
 * Heroic +1 to hit per 10 levels matches it) and attack +1 per 2 levels up to +4
 * (matches the +4 AC from armor past +10), then no more (hero AC stops there too).
 */
object MonsterLevelRules {
    /** v7.60: no cap (math safety only). */
    const val LEVEL_CAP = HeroLevelRules.HARD_MAX
    /** The Lich is the highest hero's level + 2. */
    const val LICH_OVER = 2

    // ---- the roll (percent) ----
    const val P_NEAR = 60
    const val P_BELOW = 25
    const val P_ABOVE = 15
    const val TIER_SLACK = 1
    const val MINION_DROP = 1
    const val LICH_MINION_DROP = 2

    // ---- stats ----
    const val CURVE_KNEE = 10
    const val HP_PER_LV = 0.15f
    const val HP_FLOOR = 0.5f
    const val DMG_PER_LV = 0.08f
    const val DMG_FLOOR = 0.6f
    const val ATK_EVERY = 3
    const val AC_EVERY = 4
    const val ATK_MIN = 0
    const val AC_MIN = 8
    /** v7.90: every monster's AC is lowered by this, so basic attacks hit more often. */
    const val AC_EASE = 3   // v7.91: was 2 in v7.90
    /** Past Lv20. */
    const val AC_PAST_EVERY = 10
    const val ATK_PAST_EVERY = 2
    const val ATK_PAST_MAX = 4

    // ---- XP ----
    const val XP_GLOBAL = 0.5f
    const val XP_PER_LV = 0.25f
    const val XP_FLOOR = 0.5f
    const val XP_BELOW_STEP = 0.20f
    const val XP_BELOW_FLOOR = 0.10f
    const val XP_ABOVE_STEP = 0.25f
    const val XP_ABOVE_CAP = 3.0f

    // ---- coins (v7.60) ----
    const val COIN_KNEE = 18

    fun clampLevel(lv: Int, cap: Int = LEVEL_CAP) = lv.coerceIn(1, cap)

    fun rollOffset(r100: Int, pick: Int): Int {
        val p = Math.floorMod(pick, 6)
        return when {
            r100 < P_NEAR -> (p % 3) - 1
            r100 < P_NEAR + P_BELOW -> -(2 + p % 2)
            else -> 2 + p % 2
        }
    }

    fun tierFloor(lv: Int, typeLv: Int) = clampLevel(max(lv, typeLv - TIER_SLACK))

    fun levelFor(heroLv: Int, typeLv: Int, r100: Int, pick: Int) =
        tierFloor(clampLevel(heroLv + rollOffset(r100, pick)), typeLv)

    fun rollLevel(heroLv: Int, typeLv: Int, rnd: Random = Random) =
        levelFor(heroLv, typeLv, rnd.nextInt(100), rnd.nextInt(6))

    fun minionLevel(raiserLv: Int, typeLv: Int, drop: Int = MINION_DROP) = tierFloor(clampLevel(raiserLv - drop), typeLv)

    fun lichLevel(highestHeroLv: Int) = BossTier.level(highestHeroLv)   // v7.66 tiers

    /** HP multiplier from Lv1 (1.0). */
    fun hpCurve(lv: Int): Double {
        val l = clampLevel(lv)
        if (l <= CURVE_KNEE) return 1.0 + HP_PER_LV * (l - 1)
        return hpCurve(CURVE_KNEE) * HeroLevelRules.modelHit(l) / HeroLevelRules.modelHit(CURVE_KNEE)
    }

    /** Damage multiplier from Lv1 (1.0). v9.34: past Lv30 the curve soft-caps
     *  (square-root growth) so extreme spree/Scar levels stay dangerous without
     *  deleting a full-HP hero in one hit. */
    fun dmgCurve(lv: Int): Double {
        val l = clampLevel(lv)
        if (l <= CURVE_KNEE) return 1.0 + DMG_PER_LV * (l - 1)
        val raw = dmgCurve(CURVE_KNEE) * HeroLevelRules.modelEhp(l) / HeroLevelRules.modelEhp(CURVE_KNEE)
        if (l <= 30) return raw
        val at30 = dmgCurve(CURVE_KNEE) * HeroLevelRules.modelEhp(30) / HeroLevelRules.modelEhp(CURVE_KNEE)
        return at30 * kotlin.math.sqrt(raw / at30)
    }

    private fun toInt(v: Double) = v.roundToLong().coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()

    /** v9.14: early monsters weaker, higher levels stronger. v9.20: late game scaled up harder. */
    fun easeFactor(lv: Int): Double = when {
        lv <= 1 -> 0.55
        lv == 2 -> 0.65
        lv == 3 -> 0.75
        lv == 4 -> 0.85
        lv == 5 -> 0.92
        lv <= 9 -> 1.0
        // v9.40: late steps ramp over 5 levels instead of jumping 13-15%
        // at Lv10/15/20 (same values reached at Lv14/19/24).
        lv <= 14 -> 1.0 + 0.03 * (lv - 9)
        lv <= 19 -> 1.15 + 0.03 * (lv - 14)
        // v10.22 balance: ease caps at 1.30 (was 1.45) — stacked with power
        // and toughness it made high-level monsters take 13s+ to kill.
        else -> 1.30
    }
    // ---- v9.71: ALL stats grow per level past Lv5 (Lv1-5 unchanged, early
    // game stays easy). Before, attack capped at +4 past Lv20, AC's +1/10
    // was cancelled by heroic hit, and damage square-rooted past Lv30, so a
    // 1000-kill spree (+200 monster levels) plateaued and got boring.
    // Every bonus below is capped so extreme levels stay dangerous, not
    // impossible: hit chances saturate on a d20 anyway.
    /** Levels past the easy start that count toward v9.71 growth. */
    fun grown971(lv: Int) = max(0, clampLevel(lv) - 5)
    /** Extra HP and damage: +1% per level past 5, capped +100% (Lv105+). */
    fun powerMult971(lv: Int) = 1.0 + min(100, grown971(lv)) / 100.0
    /** Extra attack bonus (accuracy): +1 per 5 levels past 5, capped +10. */
    fun atkBonus971(lv: Int) = min(10, grown971(lv) / 5)
    /** Extra armor class: +1 per 6 levels past 5, capped +8. */
    fun acBonus971(lv: Int) = min(8, grown971(lv) / 6)
    /** Move speed: +0.6% per level past 5, capped +60%. */
    fun speedMult971(lv: Int) = 1.0 + min(60, grown971(lv) * 3 / 5) / 100.0
    /** Attack rate: bite cooldown shrinks up to ~33% (attacks ~50% faster). */
    fun biteCdMult971(lv: Int) = 1.0 / (1.0 + min(50, grown971(lv) / 2) / 100.0)
    /** Crit: bites crit on this die or higher (20 down to 16), x1.5 damage. */
    fun critAt971(lv: Int) = 20 - min(4, grown971(lv) / 15)
    const val CRIT_MULT971 = 1.5
    /** Toughness: damage taken cut 0.25% per level past 5, capped 25% (v10.22, was 0.4%/40%). */
    fun damageTaken971(lv: Int) = 1.0 - min(25, grown971(lv) / 4) / 100.0
    /** v10.22: HP growth caps lower than damage growth (+60% vs +100%),
     *  so high-level monsters stay dangerous without becoming sponges. */
    fun hpPowerMult971(lv: Int) = 1.0 + min(60, grown971(lv) * 3 / 5) / 100.0
    /** Regen: share of max HP per second, capped 1%/s. */
    fun regenFrac971(lv: Int) = min(100, grown971(lv)) / 10000.0

    fun hpMult(typeLv: Int, lv: Int) = max(HP_FLOOR.toDouble(), hpCurve(lv) / hpCurve(typeLv)) * easeFactor(lv) * hpPowerMult971(lv)   // v10.22
    /** v9.34: damage ease is gentler than HP ease late (the EHP curve already
     *  accounts for hero growth; stacking 1.45 on top made same-level brutes
     *  hit for a quarter of a hero's HP before armor). Early easing unchanged. */
    fun dmgEaseFactor(lv: Int): Double = when {
        lv <= 5 -> easeFactor(lv)
        lv <= 9 -> 1.0
        lv <= 14 -> 1.0 + 0.01 * (lv - 9)    // v9.40 ramped, was a step at Lv10
        lv <= 19 -> 1.05 + 0.01 * (lv - 14)  // v9.40 ramped, was a step at Lv15
        else -> 1.10
    }
    fun dmgMult(typeLv: Int, lv: Int) = max(DMG_FLOOR.toDouble(), dmgCurve(lv) / dmgCurve(typeLv)) * dmgEaseFactor(lv) * powerMult971(lv)

    fun hp(base: Int, typeLv: Int, lv: Int) = toInt(base * hpMult(typeLv, lv))

    fun dmg(base: Int, typeLv: Int, lv: Int): Int = if (base <= 0) base else toInt(base * dmgMult(typeLv, lv))

    /** Up to Lv20 as v7.58 (+1 per 3 levels from the type's level, toward zero below it). */
    fun atk(base: Int, typeLv: Int, lv: Int): Int {
        val l = clampLevel(lv)
        val past = max(0, l - HeroLevelRules.SOFT_CAP)
        val pastAtk = min(ATK_PAST_MAX, past / ATK_PAST_EVERY)
        return max(ATK_MIN, base + (min(l, HeroLevelRules.SOFT_CAP) - typeLv) / ATK_EVERY + pastAtk + atkBonus971(l))   // v9.71 accuracy keeps growing
    }

    fun ac(base: Int, typeLv: Int, lv: Int): Int {
        val l = clampLevel(lv)
        val past = max(0, l - HeroLevelRules.SOFT_CAP)
        // v7.90: -AC_EASE for every monster, boss and scaled level; never below AC_MIN.
        return max(AC_MIN, base + (min(l, HeroLevelRules.SOFT_CAP) - typeLv) / AC_EVERY + past / AC_PAST_EVERY - AC_EASE + acBonus971(l))   // v9.71 AC keeps growing
    }

    fun baseXp(xp: Int, typeLv: Int, lv: Int) =
        toInt(xp * max(XP_FLOOR.toDouble(), 1.0 + XP_PER_LV * (clampLevel(lv) - typeLv)))

    fun xpMult(monLv: Int, heroLv: Int): Float {
        val d = monLv.toLong() - heroLv
        return when {
            d < 0 -> max(XP_BELOW_FLOOR, 1f + XP_BELOW_STEP * max(d, -100L))
            d > 0 -> minOf(XP_ABOVE_CAP, 1f + XP_ABOVE_STEP * min(d, 100L))
            else -> 1f
        }
    }

    fun killXp(xp: Int, typeLv: Int, monLv: Int, heroLv: Int) =
        toInt(baseXp(xp, typeLv, monLv).toDouble() * xpMult(monLv, heroLv) * XP_GLOBAL)

    fun plainXp(xp: Int) = max(1, (xp * XP_GLOBAL).roundToInt())

    /** v7.60 coins: a monster's coin drop grows from Lv18: x (1 + p/2 + p^2/20), p = lv - 18,
     *  so the Smith's longer, pricier road past +10 stays within reach. */
    fun coinMult(lv: Int): Double {
        val p = max(0, clampLevel(lv) - COIN_KNEE).toDouble()
        return 1.0 + p / 2.0 + p * p / 20.0
    }
    fun coins(drop: Int, lv: Int): Int = if (drop <= 0) drop else toInt(drop * coinMult(lv))

    fun labelTier(monLv: Int, heroLv: Int): Int {
        val d = monLv.toLong() - heroLv
        return when {
            d <= -2 -> 0
            d <= 0 -> 1
            d <= 2 -> 2
            d == 3L -> 3
            else -> 4
        }
    }
}
