package com.vortex.mmorpg

/**
 * v8.01 potion bar: 4 slots at the bottom middle of the HUD, plus 16 new potion kinds, each in
 * 4 tiers (Minor, Normal, Greater, Supreme) unlocked by hero level.
 * Ids: the four old potions keep their ids ("heal", "might", "swift", "stone"); a new potion is
 * "<kind><tier>" with tier 0..3, e.g. "magic2". Pure data and math, no Android types.
 */
object PotionBarRules {
    const val SLOTS = 4
    val TIER_NAMES = listOf("Lesser", "Shard", "Greater", "Hollow")
    val TIER_LEVEL = listOf(1, 8, 18, 30)
    /** Cooldown (seconds) of the kind after drinking: higher tiers wait longer. */
    val TIER_CD = listOf(10f, 15f, 20f, 30f)
    val OLD_IDS = listOf("heal", "might", "swift", "stone")
    val OLD_NAMES = listOf("Lantern Healing Draught", "Draught of Hull Might", "Draught of Tide Swiftness", "Draught of Star-Iron Skin")
    val OLD_PRICES = listOf(35, 45, 30, 45)   // v10.29, synced with GameView Potion enum
    /** The old potions count as the Normal tier for their cooldown. */
    const val OLD_CD = 15f
    const val OLD_PRICE_MULT_NOTE = ""

    class Kind(val id: String, val name: String, val desc: String, val basePrice: Int, val color: Int)
    private fun rgb(r: Int, g: Int, b: Int) = (255 shl 24) or (r shl 16) or (g shl 8) or b
    val KINDS = listOf(
        Kind("health", "Hull Vitality Draught", "Raises max HP and heals that much for 30 seconds.", 30, rgb(0xE0, 0x30, 0x40)),
        Kind("magic", "Shard Magic Draught", "Restores Magic at once.", 25, rgb(0x40, 0x80, 0xFF)),
        Kind("power", "Scar Power Draught", "Restores Power at once.", 25, rgb(0xF0, 0xA0, 0x20)),
        Kind("regen", "Lantern Regeneration Draught", "Slowly heals you over 15 seconds.", 30, rgb(0x40, 0xD0, 0x70)),
        Kind("crit", "Glass Crit Draught", "More chance to crit for 20 seconds.", 35, rgb(0xFF, 0xE0, 0x40)),
        Kind("atkspd", "Storm Draught", "Attack faster for 20 seconds.", 35, rgb(0xFF, 0x90, 0x30)),
        Kind("cdr", "Time Draught", "Spells and skills come back sooner for 20 seconds.", 40, rgb(0x70, 0xC0, 0xFF)),
        Kind("leech", "Blood Draught", "Heal a share of the damage you deal for 20 seconds.", 40, rgb(0xC0, 0x20, 0x60)),
        Kind("thorns", "Thorn Draught", "Monsters that bite you take damage back for 20 seconds.", 35, rgb(0x80, 0xA0, 0x40)),
        Kind("fireres", "Ember Ward Draught", "Fire hurts less for 30 seconds.", 30, rgb(0xFF, 0x60, 0x20)),
        Kind("iceres", "Rime Ward Draught", "Ice hurts less for 30 seconds.", 30, rgb(0x90, 0xE0, 0xFF)),
        Kind("invis", "Shadow Draught", "Monsters lose sight of you for a few seconds.", 50, rgb(0xB0, 0xB0, 0xD0)),
        Kind("luck", "Luck Shard Draught", "Coin piles are worth more for 60 seconds.", 40, rgb(0x30, 0xC0, 0x50)),
        Kind("xp", "Shard Memory Draught", "Kills give more XP for 60 seconds.", 45, rgb(0xC0, 0x70, 0xFF)),
        Kind("shield", "Oath Shield Draught", "A shield soaks up damage.", 40, rgb(0x60, 0xD0, 0xF0)),
        Kind("haste", "Shadow Evasion Draught", "Chance to dodge monster attacks for 15 seconds.", 40, rgb(0xFF, 0xF0, 0x90)),
        Kind("giant", "Hull Cleave Draught", "Your hits also splash nearby monsters for 20 seconds.", 45, rgb(0xC0, 0x80, 0x50)),
        Kind("poisonres", "Mire Ward Draught", "Poison hurts less for 30 seconds.", 30, rgb(0x70, 0xC0, 0x30)),
        Kind("cleanse", "Lantern Cleanse Draught", "Removes poison, Weakened, slows, holds and other bad effects.", 35, rgb(0xF0, 0xF0, 0xFF))
    )
    // 17 kinds listed? see count below

    fun kindOf(id: String): Kind? {
        for (k in KINDS) if (id.length == k.id.length + 1 && id.startsWith(k.id) && id.last().isDigit()) return k
        return null
    }
    fun tierOf(id: String): Int = if (kindOf(id) == null) -1 else id.last() - '0'
    fun isOld(id: String) = id in OLD_IDS
    fun valid(id: String) = isOld(id) || (kindOf(id) != null && tierOf(id) in 0..3)

    fun label(id: String): String {
        val o = OLD_IDS.indexOf(id)
        if (o >= 0) return OLD_NAMES[o]
        val k = kindOf(id) ?: return id
        return TIER_NAMES[tierOf(id)] + " " + k.name
    }
    fun shortLabel(id: String): String {
        val o = OLD_IDS.indexOf(id)
        if (o >= 0) return listOf("HEAL", "MIGHT", "SWIFT", "STONE")[o]
        val k = kindOf(id) ?: return "?"
        return k.name.removeSuffix(" Draught").uppercase().take(7)
    }
    fun price(id: String): Int {
        val o = OLD_IDS.indexOf(id)
        if (o >= 0) return OLD_PRICES[o]
        val k = kindOf(id) ?: return 0
        // v10.29: tier mult 1 / 1.8 / 3 / 4.5 (was 1/2/3/4 — a Supreme
        // draught at Lv30 cost barely more than a Lesser at Lv1).
        val mult = listOf(1f, 1.8f, 3f, 4.5f)[tierOf(id).coerceIn(0, 3)]
        return ((k.basePrice * mult + 2) / 5).toInt() * 5
    }
    fun color(id: String): Int {
        val o = OLD_IDS.indexOf(id)
        if (o >= 0) return listOf(rgb(0xE0, 0x30, 0x40), rgb(0xD0, 0x40, 0x30), rgb(0x40, 0xC0, 0xE0), rgb(0x90, 0x90, 0xA0))[o]
        return kindOf(id)?.color ?: rgb(200, 200, 200)
    }
    /** Cooldown key: the potion kind (tiers of one kind share a cooldown). */
    fun cdKey(id: String): String = kindOf(id)?.id ?: id
    fun cooldown(id: String): Float {
        val t = tierOf(id)
        return if (t < 0) OLD_CD else TIER_CD[t]
    }
    fun unlocked(id: String, level: Int): Boolean {
        val t = tierOf(id)
        return t < 0 || level >= TIER_LEVEL[t]
    }
    /** All new potion ids in shop order. */
    fun allNew(): List<String> = KINDS.flatMap { k -> (0..3).map { k.id + it } }

    // Effect sizes by tier.
    fun healFrac(t: Int) = listOf(0.3f, 0.5f, 0.7f, 1f)[t]
    fun restoreFrac(t: Int) = listOf(0.3f, 0.5f, 0.7f, 1f)[t]
    fun regenFrac(t: Int) = listOf(0.2f, 0.35f, 0.5f, 0.7f)[t]
    fun critAdd(t: Int) = listOf(0.05f, 0.10f, 0.15f, 0.20f)[t]
    fun atkSpdMult(t: Int) = listOf(1.15f, 1.25f, 1.35f, 1.5f)[t]
    fun cdMult(t: Int) = listOf(0.9f, 0.8f, 0.7f, 0.6f)[t]
    fun leechFrac(t: Int) = listOf(0.05f, 0.10f, 0.15f, 0.20f)[t]
    fun thornsFrac(t: Int) = listOf(0.2f, 0.35f, 0.5f, 0.75f)[t]
    fun resistCut(t: Int) = listOf(0.25f, 0.4f, 0.55f, 0.7f)[t]
    fun invisTime(t: Int) = listOf(3f, 5f, 7f, 10f)[t]
    fun luckMult(t: Int) = listOf(1.25f, 1.5f, 1.75f, 2f)[t]
    fun xpMult(t: Int) = listOf(1.25f, 1.5f, 1.75f, 2f)[t]
    fun shieldFrac(t: Int) = listOf(0.15f, 0.25f, 0.35f, 0.5f)[t]
    fun giantDmg(t: Int) = listOf(1.15f, 1.25f, 1.35f, 1.5f)[t]
    // v8.04 reworked potions.
    /** Vitality: extra max HP share, for 30 s. */
    fun vitalFrac(t: Int) = listOf(0.15f, 0.25f, 0.35f, 0.5f)[t]
    const val VITAL_TIME = 30f
    /** Evasion: dodge chance, for 15 s. */
    fun evadeChance(t: Int) = listOf(0.10f, 0.15f, 0.20f, 0.30f)[t]
    const val EVADE_TIME = 15f
    /** Cleave: share of the hit splashed to other monsters within CLEAVE_R, for 20 s. */
    fun cleaveFrac(t: Int) = listOf(0.3f, 0.4f, 0.5f, 0.6f)[t]
    const val CLEAVE_R = 130f
    /** Combine scrolls: the 3 chosen scrolls must all be the same rank. */
    fun sameRank(ranks: List<Int>) = ranks.size == 3 && ranks.all { it == ranks[0] }

    /** Saved counts "id=n,id=n". Bad entries are skipped. */
    fun decodeCounts(s: String?): HashMap<String, Int> {
        val m = HashMap<String, Int>()
        if (s.isNullOrEmpty()) return m
        for (e in s.split(",")) {
            val i = e.indexOf('=')
            if (i <= 0) continue
            val id = e.substring(0, i); val n = e.substring(i + 1).toIntOrNull() ?: continue
            if (kindOf(id) != null && tierOf(id) in 0..3 && n > 0) m[id] = n
        }
        return m
    }
    fun encodeCounts(m: Map<String, Int>) = m.entries.filter { it.value > 0 }.sortedBy { it.key }.joinToString(",") { it.key + "=" + it.value }
    fun decodeBar(s: String?): Array<String> {
        val out = Array(SLOTS) { "" }
        if (s.isNullOrEmpty()) return out
        val parts = s.split(",")
        for (i in 0 until SLOTS) { val v = parts.getOrNull(i) ?: ""; if (valid(v)) out[i] = v }
        return out
    }
    fun encodeBar(a: Array<String>) = a.joinToString(",")

    // ---- reset points price and death penalty ----
    /** Reset price in coins: 25 x level + level^2 / 2 (v10.29; was a
     *  flat 25/level, so Lv100 reset for 2,500c). Lv10 300, Lv50 2,500. */
    fun resetPrice(level: Int): Int { val l = level.coerceAtLeast(1); return 25 * l + l * l / 2 }
    /** Coins dropped on death: 10% of carried coins. */
    fun deathDrop(coins: Int) = coins.coerceAtLeast(0) / 10
    /** Respawn wait: 5 s, +0.1 s per level after 1, at most 8 s. */
    fun respawnWait(level: Int) = (5f + 0.1f * (level - 1).coerceAtLeast(0)).coerceAtMost(8f)
    const val WEAK_TIME = 30f
    const val WEAK_MULT = 0.75f
}
