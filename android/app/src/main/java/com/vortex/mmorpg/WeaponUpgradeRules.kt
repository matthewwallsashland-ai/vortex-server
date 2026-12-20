package com.vortex.mmorpg

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.min

/**
 * v8.28: Per-weapon upgrade stats (append-only enum) and clean point/cap/bleed rules.
 *
 * Rule (matches Matthew's spell/skill rule):
 * - Every weapon stat starts at Lv 0.
 * - Each spent Weapon Upgrade Point raises that stat by +1, strictly up to STAT_CAP (15).
 * - Only equipped Weapon Runes (specific weapon) add levels on top
 *   once at least 1 point is spent (spent == 0 => effective Lv 0).
 * - Character earns 2 Weapon Upgrade Points per hero level (total = heroLevel * 2),
 *   retroactively calculated for existing characters on load.
 * - Free per-weapon Reset refunds 100% of that weapon's spent points back to the pool.
 */
enum class WeaponStat(val label: String, val shortLabel: String, val desc: String) {
    DAMAGE("Damage", "DMG", "+1 flat per 2 levels & +3% weapon damage per level"),
    SPEED("Attack Speed", "SPD", "+1.5% faster attack speed per level"),
    RANGE("Range", "RNG", "+4% weapon reach / projectile range per level"),
    ACCURACY("Accuracy", "ACC", "+0.5 to-hit per 2 levels & +0.75% crit chance per level"),
    BLEED("Bleed", "BLD", "+4% chance on hit to inflict stacking bleed (ticks every 0.75s for 3s)"),
    CRIT_POWER("Crit Power", "CRIT", "+5% extra critical hit damage per level")
}

object WeaponUpgradeRules {
    const val STAT_CAP = 15
    const val POINTS_PER_LEVEL = 2
    const val MIN_COOLDOWN = 0.12f
    const val BLEED_DURATION = 3.0f
    const val BLEED_TICK = 0.75f
    const val BLEED_MAX_STACKS = 3
    // v8.32 balance: Bleed levels past 15 (rune overflow) count half; Crit Power capped at +200%.
    const val BLEED_FULL_LV = 15
    const val CRIT_POWER_CAP_PCT = 200

    val STATS: Array<WeaponStat> = WeaponStat.values()

    fun totalPoints(heroLevel: Int): Int = max(1, heroLevel) * POINTS_PER_LEVEL

    fun totalSpent(upgrades: Map<String, IntArray>): Int {
        var sum = 0
        for (arr in upgrades.values) {
            for (v in arr) sum += v.coerceIn(0, STAT_CAP)
        }
        return sum
    }

    fun availablePoints(heroLevel: Int, upgrades: Map<String, IntArray>): Int =
        max(0, totalPoints(heroLevel) - totalSpent(upgrades))

    /** Effective stat level: 0 if unspent, otherwise min(spent, STAT_CAP) + equipped weapon rune bonus. */
    fun effStat(spent: Int, runeBonus: Int): Int {
        val sp = spent.coerceIn(0, STAT_CAP)
        return if (sp <= 0) 0 else sp + max(0, runeBonus)
    }

    /** v8.40: Damage with weapon DAMAGE stat applied (+1 flat per 2 levels and +3% per level; was +1 and +5%). */
    fun applyDamage(baseDmg: Int, lv: Int): Int {
        if (lv <= 0) return baseDmg
        return baseDmg + lv / 2 + ((baseDmg * lv * 3 + 50) / 100)
    }

    /** Cooldown with weapon SPEED stat applied (+1.5% attack speed per level, v8.40; was +3%; floored at MIN_COOLDOWN). */
    fun applyCooldown(baseCd: Float, lv: Int): Float {
        if (lv <= 0) return baseCd
        return max(MIN_COOLDOWN, baseCd / (1f + 0.015f * lv))
    }

    /** Reach / projectile range with weapon RANGE stat applied (+4% per level). */
    fun applyRange(baseRange: Float, lv: Int): Float {
        if (lv <= 0) return baseRange
        return baseRange * (1f + 0.04f * lv)
    }

    /** Flat to-hit bonus from ACCURACY (+1 per 4 levels, v8.40; was +1 per 2). */
    fun hitBonus(lv: Int): Int = max(0, lv) / 4

    /** Extra crit chance from ACCURACY (+0.75% per level, capped at +30%, v8.40; was +1.5%, +60%). */
    fun critChanceAdd(lv: Int): Float = (0.0075f * max(0, lv)).coerceAtMost(0.30f)

    /** Chance on hit to inflict/refresh Bleed (+6% per level, up to 100%). */
    fun bleedChance(lv: Int): Float = (0.04f * max(0, lv)).coerceAtMost(1.0f)

    /** Damage per 0.75s bleed tick (scales with Bleed level and stacks 1..3). */
    fun bleedTickDmg(lv: Int, stacks: Int): Int {
        if (lv <= 0) return 0
        val st = stacks.coerceIn(1, BLEED_MAX_STACKS)
        val l = if (lv <= BLEED_FULL_LV) lv else BLEED_FULL_LV + (lv - BLEED_FULL_LV) / 2
        return max(1, (1 + l / 2) * st)   // v8.40: was 1 + l*2/3
    }

    /** Extra crit damage from CRIT_POWER (+5% of hit damage per level, v8.40; was +8%). */
    fun critPowerAdd(hitDmg: Int, lv: Int): Int {
        if (lv <= 0 || hitDmg <= 0) return 0
        val pct = min(CRIT_POWER_CAP_PCT, lv * 5)
        return (hitDmg * pct + 50) / 100
    }

    fun statLvText(spent: Int, rune: Int): String {
        val sp = spent.coerceIn(0, STAT_CAP)
        val rn = max(0, rune)
        if (sp <= 0) {
            return if (rn > 0) "Lv 0 (0/$STAT_CAP pts · +$rn rune ready)" else "Lv 0 (0/$STAT_CAP pts)"
        }
        val eff = sp + rn
        return "Lv $eff ($sp/$STAT_CAP pts" + (if (rn > 0) " + $rn rune" else "") + ")"
    }

    fun effectReadout(stat: WeaponStat, lv: Int): String {
        if (lv <= 0) return "no bonus"
        return when (stat) {
            WeaponStat.DAMAGE -> "+${lv / 2} & +${lv * 3}% dmg"
            WeaponStat.SPEED -> "+${"%.1f".format(lv * 1.5f)}% speed"
            WeaponStat.RANGE -> "+${lv * 4}% range"
            WeaponStat.ACCURACY -> "+${hitBonus(lv)} hit, +${"%.1f".format(lv * 0.75f)}% crit"
            WeaponStat.BLEED -> "${min(100, lv * 4)}% bleed (${bleedTickDmg(lv, 1)}/tick)"
            WeaponStat.CRIT_POWER -> "+${lv * 5}% crit dmg"
        }
    }

    fun encode(upgrades: Map<String, IntArray>): String {
        val obj = JSONObject()
        for ((name, arr) in upgrades) {
            if (arr.all { it <= 0 }) continue
            val ja = JSONArray()
            for (i in STATS.indices) ja.put((arr.getOrNull(i) ?: 0).coerceIn(0, STAT_CAP))
            obj.put(name, ja)
        }
        return obj.toString()
    }

    fun decode(raw: String?): MutableMap<String, IntArray> {
        val out = mutableMapOf<String, IntArray>()
        if (raw.isNullOrBlank()) return out
        runCatching {
            val obj = JSONObject(raw)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val ja = obj.optJSONArray(k) ?: continue
                val arr = IntArray(STATS.size) { i -> ja.optInt(i, 0).coerceIn(0, STAT_CAP) }
                if (arr.any { it > 0 }) out[k] = arr
            }
        }
        return out
    }
}
