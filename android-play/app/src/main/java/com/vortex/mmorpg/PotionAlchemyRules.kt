package com.vortex.mmorpg

import kotlin.random.Random

/**
 * v8.47 potion overhaul: categories, 3-for-1 tier upgrades, 2-in-1 Mixed Elixirs, smart auto-drink
 * modes, the auto-buy toggle and monster potion drops. Pure data and math, no Android types.
 */
object PotionAlchemyRules {
    const val ALL = 0
    const val RECOVERY = 1
    const val COMBAT = 2
    const val DEFENSE = 3
    const val UTILITY = 4
    val CAT_LABELS = listOf("ALL", "HEAL", "COMBAT", "DEFENSE", "UTILITY")

    const val MIX_PREFIX = "mix:"
    const val MIX_EXTRA_CD = 6f
    const val UPGRADE_COST = 3

    const val AUTO_MANUAL = 0
    const val AUTO_HP_35 = 1
    const val AUTO_HP_55 = 2
    const val AUTO_MAGIC_25 = 3
    const val AUTO_POWER_25 = 4
    const val AUTO_MODES = 5
    val AUTO_NAMES = listOf("Manual", "HP < 35%", "HP < 55%", "MP < 25%", "PWR < 25%")
    val AUTO_PILLS = listOf("MAN", "HP35", "HP55", "MP25", "PW25")

    private fun baseKind(id: String): String {
        if (PotionBarRules.isOld(id)) return id
        return PotionBarRules.kindOf(id)?.id ?: ""
    }

    /** Category of a base potion (classic or tiered). */
    fun baseCategory(id: String): Int = when (baseKind(id)) {
        "heal", "health", "magic", "power", "regen", "cleanse" -> RECOVERY
        "might", "crit", "atkspd", "cdr", "leech", "giant" -> COMBAT
        "stone", "thorns", "fireres", "iceres", "poisonres", "shield", "haste" -> DEFENSE
        "swift", "invis", "luck", "xp" -> UTILITY
        else -> ALL
    }

    // ---- mixes ----
    fun isMix(id: String) = id.startsWith(MIX_PREFIX)
    fun mixId(a: String, b: String) = MIX_PREFIX + minOf(a, b) + "+" + maxOf(a, b)
    /** The two ingredient ids of a mix, or null if [id] is not a well-formed mix of two different base potions. */
    fun mixParts(id: String): Pair<String, String>? {
        if (!isMix(id)) return null
        val body = id.substring(MIX_PREFIX.length)
        val plus = body.indexOf('+')
        if (plus <= 0 || plus == body.length - 1) return null
        val a = body.substring(0, plus); val b = body.substring(plus + 1)
        if (!PotionBarRules.valid(a) || !PotionBarRules.valid(b) || a == b) return null
        if (mixId(a, b) != id) return null
        return a to b
    }
    fun validMix(id: String) = mixParts(id) != null
    /** Any potion id the belt or bag can hold: classic, tiered or a Mixed Elixir. */
    fun validAny(id: String) = PotionBarRules.valid(id) || validMix(id)
    fun canMix(a: String, b: String) = PotionBarRules.valid(a) && PotionBarRules.valid(b) && a != b

    /** Categories a potion shows in. */
    fun inCategory(id: String, cat: Int): Boolean {
        if (cat == ALL) return validAny(id)
        val m = mixParts(id)
        if (m != null) return baseCategory(m.first) == cat || baseCategory(m.second) == cat
        return validAny(id) && baseCategory(id) == cat
    }

    private fun nameCore(id: String): String {
        val o = PotionBarRules.OLD_IDS.indexOf(id)
        if (o >= 0) return listOf("Lantern Healing", "Hull Might", "Tide Swiftness", "Star-Iron Skin")[o]
        val k = PotionBarRules.kindOf(id) ?: return id
        return PotionBarRules.TIER_NAMES[PotionBarRules.tierOf(id)] + " " + k.name.removeSuffix(" Draught")
    }
    fun mixName(id: String): String {
        val m = mixParts(id) ?: return id
        return nameCore(m.first) + " + " + nameCore(m.second) + " Shard Elixir"
    }
    private fun shortCore(id: String): String {
        val o = PotionBarRules.OLD_IDS.indexOf(id)
        if (o >= 0) return listOf("HEAL", "MIGHT", "SWIFT", "STN")[o]
        val k = PotionBarRules.kindOf(id) ?: return "?"
        return k.name.removeSuffix(" Draught").uppercase().take(5) + (PotionBarRules.tierOf(id) + 1)
    }
    fun mixShort(id: String): String {
        val m = mixParts(id) ?: return "MIX"
        return shortCore(m.first) + "+" + shortCore(m.second)
    }
    fun label(id: String) = if (isMix(id)) mixName(id) else PotionBarRules.label(id)
    fun shortLabel(id: String) = if (isMix(id)) mixShort(id) else PotionBarRules.shortLabel(id)
    fun price(id: String): Int {
        val m = mixParts(id) ?: return PotionBarRules.price(id)
        return PotionBarRules.price(m.first) + PotionBarRules.price(m.second)
    }
    fun sellValue(id: String): Int = if (isMix(id)) price(id) / 2 else PotionBarRules.price(id) / 2
    fun colors(id: String): Pair<Int, Int?> {
        val m = mixParts(id) ?: return PotionBarRules.color(id) to null
        return PotionBarRules.color(m.first) to PotionBarRules.color(m.second)
    }
    fun cooldown(id: String): Float {
        val m = mixParts(id) ?: return PotionBarRules.cooldown(id)
        return maxOf(PotionBarRules.cooldown(m.first), PotionBarRules.cooldown(m.second)) + MIX_EXTRA_CD
    }
    /** Cooldown keys set by drinking [id]: a base potion its kind; a mix its own key plus both ingredient kinds. */
    fun cdKeys(id: String): List<String> {
        val m = mixParts(id) ?: return listOf(PotionBarRules.cdKey(id))
        return listOf(id, PotionBarRules.cdKey(m.first), PotionBarRules.cdKey(m.second)).distinct()
    }
    /** True if [id] (or, for a mix, either ingredient) is waiting on a cooldown. */
    fun onCooldown(id: String, cd: Map<String, Float>): Boolean {
        if (isMix(id)) return cdKeys(id).any { (cd[it] ?: 0f) > 0f }
        // a base potion also waits while a mix that holds its kind is cooling? No: only its own key and mix keys containing it.
        if ((cd[PotionBarRules.cdKey(id)] ?: 0f) > 0f) return true
        val k = PotionBarRules.cdKey(id)
        for ((key, v) in cd) if (v > 0f && isMix(key)) { val m = mixParts(key) ?: continue; if (PotionBarRules.cdKey(m.first) == k || PotionBarRules.cdKey(m.second) == k) return true }
        return false
    }
    fun cdLeft(id: String, cd: Map<String, Float>): Float {
        var best = 0f
        if (isMix(id)) { for (k in cdKeys(id)) best = maxOf(best, cd[k] ?: 0f); return best }
        best = cd[PotionBarRules.cdKey(id)] ?: 0f
        val k = PotionBarRules.cdKey(id)
        for ((key, v) in cd) if (v > best && isMix(key)) { val m = mixParts(key) ?: continue; if (PotionBarRules.cdKey(m.first) == k || PotionBarRules.cdKey(m.second) == k) best = v }
        return best
    }

    // ---- 3 -> 1 upgrade ----
    /** Next tier of a tiered potion with tier 0..2, else null. */
    fun nextTierId(id: String): String? {
        val t = PotionBarRules.tierOf(id)
        if (PotionBarRules.kindOf(id) == null || t !in 0..2) return null
        return id.dropLast(1) + (t + 1)
    }
    fun canUpgrade(id: String, count: Int) = nextTierId(id) != null && count >= UPGRADE_COST

    // ---- auto drink ----
    fun nextAutoMode(mode: Int) = (mode.coerceIn(0, AUTO_MODES - 1) + 1) % AUTO_MODES
    fun shouldAutoDrink(mode: Int, hp: Float, maxHp: Float, magic: Float, maxMagic: Float, power: Float, maxPower: Float): Boolean = when (mode) {
        AUTO_HP_35 -> maxHp > 0f && hp < maxHp * 0.35f
        AUTO_HP_55 -> maxHp > 0f && hp < maxHp * 0.55f
        AUTO_MAGIC_25 -> maxMagic > 0f && magic < maxMagic * 0.25f
        AUTO_POWER_25 -> maxPower > 0f && power < maxPower * 0.25f
        else -> false
    }
    fun decodeAuto(s: String?): IntArray {
        val out = IntArray(PotionBarRules.SLOTS)
        if (s.isNullOrEmpty()) return out
        val parts = s.split(",")
        for (i in out.indices) { val v = parts.getOrNull(i)?.trim()?.toIntOrNull() ?: 0; out[i] = if (v in 0 until AUTO_MODES) v else 0 }
        return out
    }
    fun encodeAuto(a: IntArray) = a.joinToString(",")

    // ---- mix save ----
    fun decodeMixes(s: String?): HashMap<String, Int> {
        val m = HashMap<String, Int>()
        if (s.isNullOrEmpty()) return m
        for (e in s.split(",")) {
            val i = e.indexOf('=')
            if (i <= 0) continue
            val id = e.substring(0, i); val n = e.substring(i + 1).toIntOrNull() ?: continue
            if (validMix(id) && n > 0) m[id] = n
        }
        return m
    }
    fun encodeMixes(m: Map<String, Int>) = m.entries.filter { it.value > 0 }.sortedBy { it.key }.joinToString(",") { it.key + "=" + it.value }

    /** Belt decode that also keeps Mixed Elixir ids. Old saves (no mixes) load exactly as before. */
    fun decodeBar(s: String?): Array<String> {
        val out = Array(PotionBarRules.SLOTS) { "" }
        if (s.isNullOrEmpty()) return out
        val parts = s.split(",")
        for (i in out.indices) { val v = parts.getOrNull(i) ?: ""; if (validAny(v)) out[i] = v }
        return out
    }

    // ---- monster drops ----
    fun dropChance(tier: Int) = when (tier) { 0 -> 0.05f; 1 -> 0.12f; else -> 0.40f }
    /** Highest potion tier a monster of [monsterLv] drops: 0 Minor, 1 Normal, 2 Greater, 3 Supreme. */
    fun dropTopTier(monsterLv: Int) = when { monsterLv < 8 -> 0; monsterLv < 18 -> 1; monsterLv < 30 -> 2; else -> 3 }
    fun dropPool(monsterLv: Int): List<String> {
        val t = dropTopTier(monsterLv)
        val pool = ArrayList<String>()
        if (t <= 1) pool.addAll(PotionBarRules.OLD_IDS)
        for (k in PotionBarRules.KINDS) pool.add(k.id + t)
        return pool
    }
    /** Potions dropped by a kill (empty if none). Bosses drop 1-2. */
    fun rollPotionDrops(monsterLv: Int, tier: Int, rnd: Random): List<String> {
        if (rnd.nextFloat() >= dropChance(tier)) return emptyList()
        val n = if (tier >= 2 && rnd.nextBoolean()) 2 else 1
        val pool = dropPool(monsterLv)
        return (0 until n).map { pool[rnd.nextInt(pool.size)] }
    }
    fun rollPotionDrop(monsterLv: Int, tier: Int, rnd: Random): String? = rollPotionDrops(monsterLv, tier, rnd).firstOrNull()
}
