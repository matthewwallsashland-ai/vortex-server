package com.vortex.mmorpg

import kotlin.random.Random

/**
 * v8.38: instanced gear loot. Every owned weapon / armor piece is its own copy (GearInstance),
 * like runes: duplicates of the same kind can be found, each with its own rarity, rolled
 * affixes, Blacksmith +level and enchantments.
 */
class GearInstance(
    val id: Int,
    val isWeapon: Boolean,
    val itemName: String,
    var rarity: Int,
    val affixes: MutableList<Pair<Int, Int>>,
    var level: Int,
    val enchants: MutableList<String>,
    var setId: String = "",   // v8.45 named armor set ("" = none)
    var shopCost: Int = -1   // v9.77: >=0 = bought from the shop for this many coins
)

object GearLootRules {
    const val BAG_WEAPONS = 100   // v10.17: back to 100
    const val BAG_ARMOR = 100   // v10.17: back to 100
    val RARITY_NAMES = arrayOf("Common", "Uncommon", "Rare", "Epic", "Legendary")
    // Same palette as the rune tiers.
    val RARITY_COLORS = intArrayOf(
        (0xFF shl 24) or 0xD0D0D0, (0xFF shl 24) or 0x55DD66, (0xFF shl 24) or 0x4AA8FF,
        (0xFF shl 24) or 0xC066FF, (0xFF shl 24) or 0xFF9922
    )
    fun rarityName(r: Int) = RARITY_NAMES[r.coerceIn(0, 4)]
    fun rarityColor(r: Int) = RARITY_COLORS[r.coerceIn(0, 4)]

    // Weapon affixes.
    const val W_DAMAGE = 0
    const val W_SPEED = 1
    const val W_RANGE = 2
    const val W_CRIT = 3
    const val W_BLEED = 4
    const val W_ACCURACY = 5
    // Armor affixes.
    const val A_AC = 0
    const val A_HP = 1
    const val A_BLOCK = 2
    const val A_THORNS = 3
    const val A_REGEN = 4
    const val A_RESIST = 5
    const val AFFIX_KINDS = 6

    /** How many affixes a rarity rolls: Common 0-1, Uncommon 1, Rare 2, Epic 3, Legendary 4. */
    fun affixCount(rarity: Int, rnd: Random): Int = when (rarity.coerceIn(0, 4)) {
        0 -> if (rnd.nextBoolean()) 1 else 0
        else -> rarity.coerceIn(0, 4)
    }

    /** Affix strength grows with rarity: Common/Uncommon x1, Rare x1.5, Epic x2, Legendary x3 (rounded). */
    private fun scaled(base: Int, rarity: Int): Int {
        val m = when (rarity.coerceIn(0, 4)) { 2 -> 1.5f; 3 -> 2f; 4 -> 3f; else -> 1f }
        return maxOf(1, Math.round(base * m))
    }

    fun affixValue(isWeapon: Boolean, kind: Int, rarity: Int): Int = if (isWeapon) when (kind) {
        W_DAMAGE -> scaled(1, rarity)
        W_SPEED -> scaled(3, rarity)
        W_RANGE -> scaled(4, rarity)
        W_CRIT -> scaled(2, rarity)
        W_BLEED -> scaled(1, rarity)      // bleed upgrade levels
        else -> scaled(1, rarity)         // accuracy upgrade levels
    } else when (kind) {
        A_AC -> scaled(1, rarity)
        A_HP -> scaled(3, rarity)
        A_BLOCK -> scaled(2, rarity)
        A_THORNS -> scaled(1, rarity)
        A_REGEN -> scaled(1, rarity)
        else -> scaled(3, rarity)
    }

    fun affixText(isWeapon: Boolean, kind: Int, v: Int): String = if (isWeapon) when (kind) {
        W_DAMAGE -> "+$v Damage"
        W_SPEED -> "+$v% Attack Speed"
        W_RANGE -> "+$v% Range"
        W_CRIT -> "+$v% Crit"
        W_BLEED -> "+$v Bleed"
        else -> "+$v Accuracy"
    } else when (kind) {
        A_AC -> "+$v AC"
        A_HP -> "+$v Max HP"
        A_BLOCK -> "+$v% Block"
        A_THORNS -> "+$v Thorns"
        A_REGEN -> "+$v Regen"
        else -> "+$v% Resistance"
    }

    fun rollAffixes(isWeapon: Boolean, rarity: Int, rnd: Random): MutableList<Pair<Int, Int>> {
        val n = affixCount(rarity, rnd)
        val pool = (0 until AFFIX_KINDS).shuffled(rnd).take(n)
        return pool.map { it to affixValue(isWeapon, it, rarity) }.toMutableList()
    }

    /**
     * Rarity weights (Common, Uncommon, Rare, Epic, Legendary) by monster level and tier.
     * tier: 0 normal, 1 medium, 2 boss. Higher level / tier shifts weight upward.
     */
    /** v8.45: rarity roll with a loot-rarity boost (Seeker's set): non-common weights x(1+boost). */
    fun rollRarity(monsterLv: Int, tier: Int, rnd: Random, boost: Double = 0.0): Int {
        val lv = monsterLv.coerceIn(1, 60)
        val w = doubleArrayOf(
            100.0,
            (25.0 + 1.5 * lv + 10.0 * tier) * (1.0 + boost),
            (6.0 + 0.8 * lv + 6.0 * tier) * (1.0 + boost),
            (1.0 + 0.3 * lv + 3.0 * tier) * (1.0 + boost),
            (0.2 + 0.08 * lv + 1.2 * tier) * (1.0 + boost)
        )
        var x = rnd.nextDouble() * w.sum()
        for (i in 0..4) { x -= w[i]; if (x < 0) return i }
        return 0
    }

    /** Sell price: (base price / 3 + 4 per rarity + 3 per Blacksmith level + 2 per affix), at least 2. */
    fun sellValue(price: Int, rarity: Int, level: Int, affixes: Int): Int =
        maxOf(2, price / 3 + 4 * rarity.coerceIn(0, 4) + 3 * level.coerceAtLeast(0) + 2 * affixes)

    /** Old gear at +7 or more migrates as Uncommon, the rest as Common. */
    fun migratedRarity(level: Int) = if (level >= 7) 1 else 0

    // ---- save format ----
    // instances separated by ';', fields by '|':
    // id|W or A|NAME|rarity|level|kind:val/kind:val|ench/ench|setId|shopCost
    // (setId/shopCost absent in older saves; shopCost -1 = dropped/crafted/etc.)
    fun encode(list: List<GearInstance>): String = list.joinToString(";") { g ->
        listOf(
            g.id.toString(), if (g.isWeapon) "W" else "A", g.itemName, g.rarity.toString(), g.level.toString(),
            g.affixes.joinToString("/") { it.first.toString() + ":" + it.second },
            g.enchants.joinToString("/"), g.setId, g.shopCost.toString()
        ).joinToString("|")
    }

    fun decode(s: String?, validWeapon: (String) -> Boolean, validArmor: (String) -> Boolean): MutableList<GearInstance> {
        val out = ArrayList<GearInstance>()
        if (s.isNullOrEmpty()) return out
        val seen = HashSet<Int>()
        for (e in s.split(";")) {
            val f = e.split("|")
            if (f.size < 7) continue
            val id = f[0].toIntOrNull() ?: continue
            if (id <= 0 || !seen.add(id)) continue
            val isW = f[1] == "W"
            if (f[1] != "W" && f[1] != "A") continue
            if (isW && !validWeapon(f[2])) continue
            if (!isW && !validArmor(f[2])) continue
            val rar = (f[3].toIntOrNull() ?: 0).coerceIn(0, 4)
            val lv = (f[4].toIntOrNull() ?: 0).coerceAtLeast(0)
            val aff = f[5].split("/").mapNotNull { a ->
                val i = a.indexOf(':'); if (i <= 0) null
                else { val k = a.substring(0, i).toIntOrNull(); val v = a.substring(i + 1).toIntOrNull(); if (k != null && v != null && k in 0 until AFFIX_KINDS) k to v else null }
            }.toMutableList()
            val ench = f[6].split("/").filter { it.isNotEmpty() }.toMutableList()
            val gi = GearInstance(id, isW, f[2], rar, aff, lv, ench)
            if (!isW && f.size >= 8 && f[7].isNotEmpty()) gi.setId = f[7]
            if (f.size >= 9) gi.shopCost = (f[8].toIntOrNull() ?: -1).coerceIn(-1, 999_999_999)
            out.add(gi)
        }
        return out
    }
}
