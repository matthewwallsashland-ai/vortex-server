package com.vortex.mmorpg

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.min

/**
 * v8.30: Per-armor upgrade stats (append-only enum) and clean point/cap rules,
 * mirroring WeaponUpgradeRules.kt.
 *
 * Rule:
 * - Every armor stat starts at Lv 0.
 * - Each spent Armor Upgrade Point raises that stat by +1, strictly up to STAT_CAP (15).
 * - Only equipped Armor & Combo runes naming that specific armor piece add levels on top
 *   once at least 1 point is spent (spent == 0 => effective Lv 0).
 * - Character earns 5 Armor Upgrade Points (v8.40, was 2) per hero level (total = heroLevel * 5),
 *   retroactively calculated for existing characters on load.
 * - Free per-piece Reset refunds 100% of that piece's spent points back to the pool.
 */
enum class ArmorStat(val label: String, val shortLabel: String, val desc: String) {
    DEFENSE("Defense", "DEF", "+1 AC per 6 lv & +1% damage reduction per level"),
    VITALITY("Vitality", "VIT", "+1.5 max HP per level"),
    THORNS("Thorns", "THN", "Reflects +1 melee damage per level back to attackers"),
    REGEN("Regen", "REG", "+0.15 HP/s & +0.1 Magic/s passive regeneration per level"),
    RESISTANCE("Resistance", "RES", "+1% elemental & magic damage reduction per level"),
    AGILITY("Agility", "AGI", "+0.3% move speed & +0.6% dodge chance per level"),
    MAGIC_DEFENSE("Magic Defense", "MDEF", "+1 Magic AC per 6 lv (capped at +12 across 7 pieces)")   // v8.41 append-only
}

object ArmorUpgradeRules {
    const val STAT_CAP = 15
    const val POINTS_PER_LEVEL = 5   // v8.40: was 2
    const val MAX_TOTAL_DEFENSE_PCT = 22   // v8.40: was 50
    const val MAX_TOTAL_RESIST_PCT = 22   // v8.40: was 60
    const val MAX_TOTAL_DODGE = 0.18f   // v8.40: was 0.45
    const val MAX_TOTAL_MOVE = 0.08f   // v8.44: was 0.15   // v8.40: was 0.35
    // v8.32 balance: stacked totals across up to 7 equipped pieces (7 x 15 = 105 levels) stay bounded.
    const val MAX_TOTAL_VITALITY_HP = 68   // v8.40: was 160
    const val MAX_TOTAL_THORNS = 16   // v8.40: was 40
    const val MAX_TOTAL_HP_REGEN = 1.5f   // v8.40: was 4.0
    const val MAX_TOTAL_MAGIC_REGEN = 1.2f   // v8.40: was 3.0
    /** Diminishing returns: levels past SOFT_START count half. */
    const val SOFT_START = 20

    val STATS: Array<ArmorStat> = ArmorStat.values()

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

    /** Effective stat level: 0 if unspent, otherwise min(spent, STAT_CAP) + equipped armor/combo rune bonus. */
    fun effStat(spent: Int, runeBonus: Int): Int {
        val sp = spent.coerceIn(0, STAT_CAP)
        return if (sp <= 0) 0 else sp + max(0, runeBonus)
    }

    /** Extra AC from total equipped DEFENSE levels (+1 per 3 levels). */
    const val MAX_TOTAL_DEFENSE_AC = 12   // v8.41
    fun defenseAc(totalLv: Int): Int = min(MAX_TOTAL_DEFENSE_AC, max(0, totalLv) / 6)
    const val MAX_TOTAL_MAGIC_DEF_AC = 12   // v8.41
    /** v8.41: bonus Magic AC from total equipped MAGIC_DEFENSE levels (+1 per 6, at most +12). */
    fun magicDefenseAc(totalLv: Int): Int = min(MAX_TOTAL_MAGIC_DEF_AC, max(0, totalLv) / 6)

    /** Total percent damage reduction from equipped DEFENSE levels (+2% per lv, capped at 50%). */
    fun defenseCutPct(totalLv: Int): Int = min(MAX_TOTAL_DEFENSE_PCT, max(0, totalLv))

    /** Levels past SOFT_START count half (rounded down). */
    fun softLv(totalLv: Int): Int { val t = max(0, totalLv); return if (t <= SOFT_START) t else SOFT_START + (t - SOFT_START) / 2 }

    /** Extra max HP from total equipped VITALITY levels (+4 per level, soft past 20, at most +160). */
    fun vitalityHp(totalLv: Int): Int = min(MAX_TOTAL_VITALITY_HP, softLv(totalLv) * 3 / 2)

    /** Melee reflect damage from total equipped THORNS levels (+2 per level, soft past 20, at most 40). */
    fun thornsDmg(totalLv: Int): Int = min(MAX_TOTAL_THORNS, softLv(totalLv))

    /** Passive HP regenerated per second from total equipped REGEN levels (+0.35/s per level). */
    fun hpRegenPerSec(totalLv: Int): Float = min(MAX_TOTAL_HP_REGEN, softLv(totalLv) * 0.15f)

    /** Passive Magic regenerated per second from total equipped REGEN levels (+0.25/s per level). */
    fun magicRegenPerSec(totalLv: Int): Float = min(MAX_TOTAL_MAGIC_REGEN, softLv(totalLv) * 0.10f)

    /** Total elemental & magic damage reduction percent from equipped RESISTANCE levels (+3% per lv, capped at 60%). */
    fun resistanceCutPct(totalLv: Int): Int = min(MAX_TOTAL_RESIST_PCT, max(0, totalLv))

    /** Bonus move speed fraction from total equipped AGILITY levels (+0.3% per lv, capped). */
    fun agilityMoveBonus(totalLv: Int): Float = min(MAX_TOTAL_MOVE, max(0, totalLv) * 0.003f)

    /** Bonus dodge chance from total equipped AGILITY levels (+0.6% per lv, capped). */
    fun agilityDodgeChance(totalLv: Int): Float = min(MAX_TOTAL_DODGE, max(0, totalLv) * 0.006f)

    fun statLvText(spent: Int, rune: Int): String {
        val sp = spent.coerceIn(0, STAT_CAP)
        val rn = max(0, rune)
        if (sp <= 0) {
            return if (rn > 0) "Lv 0 (0/$STAT_CAP pts · +$rn rune ready)" else "Lv 0 (0/$STAT_CAP pts)"
        }
        val eff = sp + rn
        return "Lv $eff ($sp/$STAT_CAP pts" + (if (rn > 0) " + $rn rune" else "") + ")"
    }

    fun effectReadout(stat: ArmorStat, lv: Int): String {
        if (lv <= 0) return "no bonus"
        return when (stat) {
            ArmorStat.DEFENSE -> "+${defenseAc(lv)} AC, -${defenseCutPct(lv)}% dmg taken"
            ArmorStat.VITALITY -> "+${vitalityHp(lv)} max HP"
            ArmorStat.THORNS -> "+${thornsDmg(lv)} melee thorns"
            ArmorStat.REGEN -> "+${"%.2f".format(hpRegenPerSec(lv))} HP/s, +${"%.2f".format(magicRegenPerSec(lv))} Magic/s"
            ArmorStat.RESISTANCE -> "-${resistanceCutPct(lv)}% magic/elem dmg"
            ArmorStat.MAGIC_DEFENSE -> "+${magicDefenseAc(lv)} Magic AC"
            ArmorStat.AGILITY -> "+${"%.1f".format(min(MAX_TOTAL_MOVE * 100f, lv * 0.3f))}% speed, +${"%.1f".format(min(MAX_TOTAL_DODGE * 100f, lv * 0.6f))}% dodge"   // v9.40: was 0.6% for both (speed overstated 2x), caps shown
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
