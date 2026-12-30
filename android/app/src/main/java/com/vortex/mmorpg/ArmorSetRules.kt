package com.vortex.mmorpg

/** v8.45: named armor sets that can roll on any dropped body armor piece (6 body slots). */
object ArmorSetRules {
    class SetDef(val id: String, val prefix: String, val suffix: String, val title: String, val b2: String, val b4: String, val b6: String)

    // Append-only IDs (saved as strings on gear instances).
    val SETS: List<SetDef> = listOf(
        SetDef("GIANTS_VITALITY", "Giant's", "of Vitality", "Giant's Set of Vitality",
            "+10 Max HP", "+1 AC, +0.5 HP/s Regen", "+15 Max HP, +2% Block"),
        SetDef("ARCANE_MAGI", "Arcane", "of the Magi", "Arcane Set of the Magi",
            "+4 Max Magic", "+1 Magic AC, +0.4 Magic/s Regen", "+5% Spell Damage, +4 Max Magic"),
        SetDef("PHANTOM_STALKER", "Phantom", "of the Stalker", "Phantom Set of the Stalker",
            "+2% Crit Chance", "+3% Dodge, +3% Attack Speed", "+3% Crit Chance, +1 Accuracy"),
        SetDef("VANGUARD_FURY", "Vanguard", "of Fury", "Vanguard Set of Fury",
            "+1 Weapon Damage", "+3% Attack Speed, +2 Max Power", "+4% Melee Damage, +1 AC"),
        SetDef("WARDENS_THORNS", "Warden's", "of Thorns", "Warden's Set of Thorns",
            "+2 Thorns", "+4% Elemental Resistance, +1 Magic AC", "+3 Thorns, +2% Block"),
        SetDef("SEEKERS_FORTUNE", "Seeker's", "of Fortune", "Seeker's Set of Fortune",
            "+8% Gold Found", "+5% XP Gain", "+10% Loot Rarity")
    )
    const val SET_COLOR = 0xFF33E07A.toInt()
    const val SELL_BONUS = 50   // v10.29 (was 8)

    fun def(id: String): SetDef? = SETS.firstOrNull { it.id == id }
    fun isSet(id: String) = def(id) != null

    /** Drop chance for a dropped body armor piece: normal 6%, medium/elite/invasion 14%, boss 30%. */
    fun dropChance(tier: Int): Float = when { tier >= 2 -> 0.30f; tier == 1 -> 0.14f; else -> 0.06f }

    fun rollSet(tier: Int, rnd: kotlin.random.Random): String =
        if (rnd.nextFloat() < dropChance(tier)) SETS[rnd.nextInt(SETS.size)].id else ""

    /** "Plate helm" -> "Giant's Plate Helm of Vitality". */
    fun displayName(setId: String, baseLabel: String): String {
        val d = def(setId) ?: return baseLabel
        val t = baseLabel.split(" ").joinToString(" ") { w -> if (w.isEmpty()) w else w.substring(0, 1).uppercase() + w.substring(1) }
        return d.prefix + " " + t + " " + d.suffix
    }

    class SetTotals {
        val counts = LinkedHashMap<String, Int>()
        var maxHp = 0
        var maxMagic = 0
        var maxPower = 0
        var ac = 0
        var magicAc = 0
        var hpRegen = 0f
        var magicRegen = 0f
        var blockPm = 0
        var critPct = 0f
        var dodgePct = 0f
        var attackSpeedPct = 0f
        var accuracy = 0
        var weaponDamage = 0
        var meleeDmgPct = 0f
        var spellDmgPct = 0f
        var thorns = 0
        var resistPct = 0
        var goldPct = 0f
        var xpPct = 0f
        var rarityBoost = 0.0
        fun count(id: String) = counts[id] ?: 0
    }

    fun computeTotals(equippedSetIds: Collection<String>): SetTotals {
        val t = SetTotals()
        for (id in equippedSetIds) if (isSet(id)) t.counts[id] = t.count(id) + 1
        for ((id, n) in t.counts) {
            val p2 = n >= 2; val p4 = n >= 4; val p6 = n >= 6
            when (id) {
                "GIANTS_VITALITY" -> { if (p2) t.maxHp += 10; if (p4) { t.ac += 1; t.hpRegen += 0.5f }; if (p6) { t.maxHp += 15; t.blockPm += 20 } }
                "ARCANE_MAGI" -> { if (p2) t.maxMagic += 4; if (p4) { t.magicAc += 1; t.magicRegen += 0.4f }; if (p6) { t.spellDmgPct += 5f; t.maxMagic += 4 } }
                "PHANTOM_STALKER" -> { if (p2) t.critPct += 2f; if (p4) { t.dodgePct += 3f; t.attackSpeedPct += 3f }; if (p6) { t.critPct += 3f; t.accuracy += 1 } }
                "VANGUARD_FURY" -> { if (p2) t.weaponDamage += 1; if (p4) { t.attackSpeedPct += 3f; t.maxPower += 2 }; if (p6) { t.meleeDmgPct += 4f; t.ac += 1 } }
                "WARDENS_THORNS" -> { if (p2) t.thorns += 2; if (p4) { t.resistPct += 4; t.magicAc += 1 }; if (p6) { t.thorns += 3; t.blockPm += 20 } }
                "SEEKERS_FORTUNE" -> { if (p2) t.goldPct += 8f; if (p4) t.xpPct += 5f; if (p6) t.rarityBoost += 0.10 }
            }
        }
        return t
    }

    /** Bonus lines with the piece threshold they unlock. */
    fun bonusLines(id: String): List<Pair<Int, String>> {
        val d = def(id) ?: return emptyList()
        return listOf(2 to d.b2, 4 to d.b4, 6 to d.b6)
    }
}
