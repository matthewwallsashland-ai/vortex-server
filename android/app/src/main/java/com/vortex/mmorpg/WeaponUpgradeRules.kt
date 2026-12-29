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
    DAMAGE("Damage", "DMG", "+1.5% weapon-hit damage per level"),
    SPEED("Attack Speed", "SPD", "+1.5% faster attack speed per level"),
    RANGE("Range", "RNG", "+3% weapon reach / projectile range per level"),
    ACCURACY("Accuracy", "ACC", "+1 to-hit per 4 levels & +0.5% crit chance per level"),
    BLEED("Bleed", "BLD", "+2.5% chance on hit to inflict stacking bleed (ticks every 0.75s for 3s)"),
    CRIT_POWER("Crit Power", "CRIT", "+4% extra critical hit damage per level"),
    // v10.23: eight more weapon stats (append-only; old saves pad with zeros).
    LIFESTEAL("Lifesteal", "LEECH", "heal 0.3% of weapon-hit damage per level"),
    ELEMENTAL("Elemental", "ELEM", "+1% elemental bonus damage on weapon hits per level"),
    ARMOR_PEN("Armor Pen", "PEN", "ignore 3% of monster toughness per level"),
    EXECUTE("Execute", "EXEC", "+3% weapon damage vs foes below 30% HP per level"),
    CHAIN("Chain Lightning", "CHAIN", "+1.5% chance on weapon hit to zap a nearby foe per level"),
    COOLDOWN("Cooldown", "CDR", "skills & spells recharge 1% faster per level"),
    FORTUNE("Fortune", "LUCK+", "+1% XP and loot drop chance per level"),
    THORNS("Thorns", "THORN", "melee attackers take 1 damage per 2 levels")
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
    const val CRIT_POWER_CAP_PCT = 160   // v10.24: was 200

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

    /** v10.24 rebalance: the old +1 flat per 2 levels was not speed-scaled, so a
     *  maxed Damage stat quintupled a dagger's base (2 -> 10) and added ~30 DPS
     *  on fast weapons vs ~15 on slow ones — by far the strongest stat. Damage
     *  is now +1.5% of the whole weapon hit per level (max +22.5% at 15, the
     *  same as maxed Speed), applied in rollAttack via damageStatMult. This
     *  base-only form remains for weapon-skill bonuses and card previews. */
    fun applyDamage(baseDmg: Int, lv: Int): Int {
        if (lv <= 0) return baseDmg
        return baseDmg + ((baseDmg * min(lv, 30) * 3 + 100) / 200)
    }
    /** Whole-hit Damage-stat multiplier: +1.5%/level, capped +45% (rune overflow). */
    fun damageStatMult(dmg: Int, lv: Int): Int =
        if (lv <= 0 || dmg <= 0) dmg else max(1, (dmg * (1000 + min(lv, 30) * 15) + 500) / 1000)

    /** Cooldown with weapon SPEED stat applied (+1.5% attack speed per level, v8.40; was +3%; floored at MIN_COOLDOWN). */
    fun applyCooldown(baseCd: Float, lv: Int): Float {
        if (lv <= 0) return baseCd
        return max(MIN_COOLDOWN, baseCd / (1f + 0.015f * lv))
    }

    /** Reach / projectile range with weapon RANGE stat applied (+4% per level). */
    fun applyRange(baseRange: Float, lv: Int): Float {
        if (lv <= 0) return baseRange
        return baseRange * (1f + 0.03f * lv)
    }

    /** Flat to-hit bonus from ACCURACY (+1 per 4 levels, v8.40; was +1 per 2). */
    fun hitBonus(lv: Int): Int = max(0, lv) / 4

    /** Extra crit chance from ACCURACY (+0.5% per level, capped at +15%; v10.24, was +0.75%/+30%). */
    fun critChanceAdd(lv: Int): Float = (0.005f * max(0, lv)).coerceAtMost(0.15f)

    /** Chance on hit to inflict/refresh Bleed (+2.5% per level, up to 60%; v10.24, was +4%/100%). */
    fun bleedChance(lv: Int): Float = (0.025f * max(0, lv)).coerceAtMost(0.60f)

    /** Damage per 0.75s bleed tick (scales with Bleed level and stacks 1..3). */
    fun bleedTickDmg(lv: Int, stacks: Int): Int {
        if (lv <= 0) return 0
        val st = stacks.coerceIn(1, BLEED_MAX_STACKS)
        val l = if (lv <= BLEED_FULL_LV) lv else BLEED_FULL_LV + (lv - BLEED_FULL_LV) / 2
        return max(1, ((2 + l) / 8).coerceAtLeast(1) * st)   // v10.24: was (1 + l/2) — maxed bleed ticked 24/0.75s = 32 flat DPS at any hero level; now 6/0.75s = 8 DPS at Lv15
    }

    /** Extra crit damage from CRIT_POWER (+4% of hit damage per level; v10.24, was +5%). */
    fun critPowerAdd(hitDmg: Int, lv: Int): Int {
        if (lv <= 0 || hitDmg <= 0) return 0
        val pct = min(CRIT_POWER_CAP_PCT, lv * 4)
        return (hitDmg * pct + 50) / 100
    }

    // ---- v10.23 new-stat effects (all capped so rune overflow can't run away) ----
    /** Lifesteal heal fraction of weapon-hit damage (0.4%/lv, cap 10%). */
    fun lifestealFrac(lv: Int): Float = (0.003f * max(0, lv)).coerceAtMost(0.075f)   // v10.24: was 0.4%/10%
    /** Elemental bonus percent of weapon-hit damage (2%/lv, cap 40%). */
    fun elementalPct(lv: Int): Int = min(20, max(0, lv))   // v10.24: was 2%/lv cap 40 (+30% at 15, second-best DPS stat)
    /** Share of a monster's toughness cut ignored (5%/lv, cap 75%). */
    fun penFrac(lv: Int): Float = (0.03f * max(0, lv)).coerceAtMost(0.60f)   // v10.24: was 5%/75%
    /** Execute bonus percent vs foes below EXECUTE_HP_FRAC (3%/lv, cap 60%). */
    const val EXECUTE_HP_FRAC = 0.30f
    fun executePct(lv: Int): Int = min(60, max(0, lv) * 3)
    /** Chain lightning proc chance (2%/lv, cap 40%) and zap share of the hit. */
    fun chainChance(lv: Int): Float = (0.015f * max(0, lv)).coerceAtMost(0.30f)   // v10.24: was 2%/40%
    fun chainPct(lv: Int): Int = min(50, 20 + max(0, lv))   // v10.24: was 25+2/lv
    const val CHAIN_RANGE = 280f
    /** Skill/spell cooldown tick multiplier (1.5%/lv faster, cap +30%). */
    fun cooldownMult(lv: Int): Float = 1f + (0.01f * max(0, lv)).coerceAtMost(0.20f)   // v10.24: was 1.5%/30%
    /** Fortune multiplier for XP and loot drop chance (1.5%/lv, cap +30%). */
    fun fortuneMult(lv: Int): Float = 1f + (0.01f * max(0, lv)).coerceAtMost(0.20f)   // v10.24: was 1.5%/30% on both XP and loot
    /** Weapon thorns: flat damage back at a melee attacker (1/lv, cap 25). */
    fun thornsDmg(lv: Int): Int = min(15, (max(0, lv) + 1) / 2)   // v10.24: was 1/lv flat (15 reflect at hero Lv8)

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
            WeaponStat.DAMAGE -> "+${"%.1f".format(min(lv, 30) * 1.5f)}% weapon dmg"
            WeaponStat.SPEED -> "+${"%.1f".format(lv * 1.5f)}% speed"
            WeaponStat.RANGE -> "+${lv * 3}% range"
            WeaponStat.ACCURACY -> "+${hitBonus(lv)} hit, +${"%.1f".format(lv * 0.5f)}% crit"
            WeaponStat.BLEED -> "${(bleedChance(lv) * 100f).toInt()}% bleed (${bleedTickDmg(lv, 1)}/tick)"
            WeaponStat.CRIT_POWER -> "+${min(CRIT_POWER_CAP_PCT, lv * 4)}% crit dmg"
            WeaponStat.LIFESTEAL -> "heal ${"%.1f".format(lifestealFrac(lv) * 100f)}% of hit dmg"
            WeaponStat.ELEMENTAL -> "+${elementalPct(lv)}% elemental dmg"
            WeaponStat.ARMOR_PEN -> "ignore ${(penFrac(lv) * 100f).toInt()}% toughness"
            WeaponStat.EXECUTE -> "+${executePct(lv)}% vs <30% HP"
            WeaponStat.CHAIN -> "${(chainChance(lv) * 100f).toInt()}% chain zap ${chainPct(lv)}%"
            WeaponStat.COOLDOWN -> "cooldowns ${"%.1f".format((cooldownMult(lv) - 1f) * 100f)}% faster"
            WeaponStat.FORTUNE -> "+${"%.1f".format((fortuneMult(lv) - 1f) * 100f)}% XP & loot"
            WeaponStat.THORNS -> "${thornsDmg(lv)} melee thorns"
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
