package com.vortex.mmorpg

import kotlin.random.Random

/**
 * v8.49 Armory crates: Weapon Crates and Armor Crates replace direct buying.
 * v10.29: seven gear grades (Starfall and Hollow King added above Vortex)
 * plus seven specialty crate types appended to both crate lists — Rune,
 * Scroll, Shard, Materials, Potion, Pet and Treasure crates. Specialty
 * contents are granted by GameView; prices here are the base prices
 * (the Rune Crate scales with hero level in GameView).
 * Pure data and math, no Android types.
 */
object CrateRules {
    const val WOODEN = 0
    const val IRON = 1
    const val GILDED = 2
    const val OBSIDIAN = 3
    const val VORTEX = 4
    const val STARFALL = 5   // v10.29
    const val HOLLOW_KING = 6   // v10.29
    const val GRADES = 7   // gear grades
    // v10.29 specialty crate types, appended after the gear grades.
    const val SPEC_RUNE = 7
    const val SPEC_SCROLL = 8
    const val SPEC_SHARD = 9
    const val SPEC_MATERIALS = 10
    const val SPEC_POTION = 11
    const val SPEC_PET = 12
    const val SPEC_TREASURE = 13
    const val ROWS = 14   // gear grades + specialty types
    fun isSpecialty(row: Int) = row >= GRADES

    val NAMES = listOf("Wooden Crate", "Iron Crate", "Gilded Crate", "Obsidian Crate", "Vortex Crate",
        "Starfall Crate", "Hollow King Crate",
        "Rune Crate", "Scroll Crate", "Shard Crate", "Materials Crate", "Potion Crate", "Pet Crate", "Treasure Crate")
    // v10.29 prices: gear 75/125/225/400/750/1200/2000 (was 40/100/250/600/1400
    // for the first five — armor crates sold for more than they cost on
    // average, and the Vortex crate's expected sell was ~1/4 of its price).
    // Specialty base prices are set against contents: scroll scrap EV ~355c
    // under a 450c price, treasure EV ~1,100c under 1,200c, pet above the
    // dearest buyable pet (1,350c) since Epic/Legendary pets are in the pool.
    val PRICES = listOf(75, 125, 225, 400, 750, 1200, 2000, 300, 450, 450, 300, 250, 1800, 1200)
    /** Specialty contents line (gear grades use oddsSummary instead). */
    val SPEC_CONTENTS = listOf(
        "3 random runes at your level",
        "3 scrolls · Rank I 70% · II 20% · III 8% · IV 2%",
        "2 raw shards, random affinity",
        "30 Shard Dust · 5 Essence · 30 Rune Dust",
        "5 random draughts you have unlocked",
        "1 random unowned pet, Epic/Legendary included",
        "600-1,300 coins + 1 raw shard"
    )
    val SPEC_DESC = listOf(
        "Rune bag must have room for 3",
        "Scroll bag must have room for 3",
        "Raw shards still whisper — Corruption may rise",
        "Forge and rune-forge materials in one box",
        "Potion bag must have room for 5",
        "Every pet owned? The crate will not open",
        "The King's loose change, plus a shard"
    )
    /** Rarity weights: Common .. God. Top crates can roll Mythic and
     *  above, but never God — God gear is forged, not crated (v10.20). */
    val WEIGHTS = listOf(
        intArrayOf(55, 35, 10, 0, 0, 0, 0, 0, 0),
        intArrayOf(15, 45, 30, 10, 0, 0, 0, 0, 0),
        intArrayOf(0, 20, 45, 27, 7, 1, 0, 0, 0),
        intArrayOf(0, 0, 14, 52, 30, 4, 0, 0, 0),
        intArrayOf(0, 0, 0, 28, 53, 12, 5, 2, 0),
        intArrayOf(0, 0, 0, 0, 20, 45, 25, 10, 0),   // Starfall
        intArrayOf(0, 0, 0, 0, 0, 20, 40, 40, 0)     // Hollow King
    )
    val SET_CHANCE = listOf(0.05f, 0.12f, 0.22f, 0.35f, 0.50f, 0.60f, 0.75f)
    /** Pre-forge bonus by grade: Vortex 40/30/20/10 for +0..+3,
     *  Starfall +1..+4, Hollow King +2..+5 (v10.29). */
    val VORTEX_FORGE_PCT = intArrayOf(40, 30, 20, 10)

    private fun rgb(r: Int, g: Int, b: Int) = (255 shl 24) or (r shl 16) or (g shl 8) or b
    val COLORS = listOf(rgb(0xC8, 0x8A, 0x4A), rgb(0xB8, 0xC4, 0xD4), rgb(0xF2, 0xC8, 0x4B), rgb(0xA6, 0x7C, 0xFF), rgb(0x56, 0xE0, 0xF2),
        rgb(0xFF, 0xD7, 0x6A), rgb(0xFF, 0x30, 0x60),
        rgb(0x7A, 0xC8, 0xFF), rgb(0xC8, 0xA8, 0xFF), rgb(0xB0, 0x6B, 0xFF), rgb(0x8A, 0xE6, 0xC8),
        rgb(0xFF, 0x8A, 0xB8), rgb(0x8A, 0xFF, 0xC8), rgb(0xF2, 0xCC, 0x33))

    fun name(g: Int) = NAMES[g.coerceIn(0, ROWS - 1)]
    fun price(g: Int) = PRICES[g.coerceIn(0, ROWS - 1)]
    fun color(g: Int) = COLORS[g.coerceIn(0, ROWS - 1)]

    fun rollRarity(grade: Int, rnd: Random): Int {
        val w = WEIGHTS[grade.coerceIn(0, GRADES - 1)]
        var x = rnd.nextInt(w.sum())
        for (i in w.indices) { x -= w[i]; if (x < 0) return i }
        return w.lastIndex
    }

    /** Set id for a crate's armor piece if the set roll hits, else "". The caller only applies it to body armor. */
    fun rollArmorSet(grade: Int, rnd: Random): String {
        if (rnd.nextFloat() >= SET_CHANCE[grade.coerceIn(0, GRADES - 1)]) return ""
        val sets = ArmorSetRules.SETS
        return sets[rnd.nextInt(sets.size)].id
    }

    fun rollPreForgeLevel(grade: Int, rnd: Random): Int = when (grade) {
        VORTEX -> {
            var x = rnd.nextInt(100); var out = 0
            for (i in VORTEX_FORGE_PCT.indices) { x -= VORTEX_FORGE_PCT[i]; if (x < 0) { out = i; break } }
            out
        }
        STARFALL -> 1 + rnd.nextInt(4)      // +1..+4
        HOLLOW_KING -> 2 + rnd.nextInt(4)   // +2..+5
        else -> 0
    }

    private val SHORT = listOf("Com", "Unc", "Rare", "Epic", "Leg", "Myth", "Super", "Mega", "God")
    fun oddsSummary(grade: Int, isArmor: Boolean): String {
        val g = grade.coerceIn(0, GRADES - 1)
        val w = WEIGHTS[g]
        val total = w.sum()
        val parts = ArrayList<String>()
        for (i in w.indices) if (w[i] > 0) parts.add(SHORT[i] + " " + Math.round(100.0 * w[i] / total) + "%")
        if (isArmor) parts.add("Set " + Math.round(SET_CHANCE[g] * 100f) + "%")
        when (g) { VORTEX -> parts.add("Pre-forge +1..3 " + (100 - VORTEX_FORGE_PCT[0]) + "%"); STARFALL -> parts.add("Pre-forge +1..4"); HOLLOW_KING -> parts.add("Pre-forge +2..5") }
        return parts.joinToString(" · ")
    }
}
