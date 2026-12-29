package com.vortex.mmorpg

import kotlin.random.Random

/**
 * v8.49 Armory crates: 5 grades of Weapon Crates and Armor Crates replace direct buying.
 * Pure data and math, no Android types.
 */
object CrateRules {
    const val WOODEN = 0
    const val IRON = 1
    const val GILDED = 2
    const val OBSIDIAN = 3
    const val VORTEX = 4
    const val GRADES = 5

    val NAMES = listOf("Wooden Crate", "Iron Crate", "Gilded Crate", "Obsidian Crate", "Vortex Crate")
    val PRICES = listOf(40, 100, 250, 600, 1400)
    /** Rarity weights: Common .. God. v10.20: top crates can roll Mythic and
     *  above, but never God — God gear is forged, not crated. */
    val WEIGHTS = listOf(
        intArrayOf(55, 35, 10, 0, 0, 0, 0, 0, 0),
        intArrayOf(15, 45, 30, 10, 0, 0, 0, 0, 0),
        intArrayOf(0, 20, 45, 27, 7, 1, 0, 0, 0),
        intArrayOf(0, 0, 14, 52, 30, 4, 0, 0, 0),
        intArrayOf(0, 0, 0, 28, 53, 12, 5, 2, 0)
    )
    val SET_CHANCE = listOf(0.05f, 0.12f, 0.22f, 0.35f, 0.50f)
    /** Vortex pre-forge bonus: 40% +0, 30% +1, 20% +2, 10% +3. */
    val VORTEX_FORGE_PCT = intArrayOf(40, 30, 20, 10)

    private fun rgb(r: Int, g: Int, b: Int) = (255 shl 24) or (r shl 16) or (g shl 8) or b
    val COLORS = listOf(rgb(0xC8, 0x8A, 0x4A), rgb(0xB8, 0xC4, 0xD4), rgb(0xF2, 0xC8, 0x4B), rgb(0xA6, 0x7C, 0xFF), rgb(0x56, 0xE0, 0xF2))

    fun name(g: Int) = NAMES[g.coerceIn(0, GRADES - 1)]
    fun price(g: Int) = PRICES[g.coerceIn(0, GRADES - 1)]
    fun color(g: Int) = COLORS[g.coerceIn(0, GRADES - 1)]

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

    fun rollPreForgeLevel(grade: Int, rnd: Random): Int {
        if (grade != VORTEX) return 0
        var x = rnd.nextInt(100)
        for (i in VORTEX_FORGE_PCT.indices) { x -= VORTEX_FORGE_PCT[i]; if (x < 0) return i }
        return 0
    }

    private val SHORT = listOf("Com", "Unc", "Rare", "Epic", "Leg", "Myth", "Super", "Mega", "God")
    fun oddsSummary(grade: Int, isArmor: Boolean): String {
        val g = grade.coerceIn(0, GRADES - 1)
        val w = WEIGHTS[g]
        val total = w.sum()
        val parts = ArrayList<String>()
        for (i in w.indices) if (w[i] > 0) parts.add(SHORT[i] + " " + Math.round(100.0 * w[i] / total) + "%")
        if (isArmor) parts.add("Set " + Math.round(SET_CHANCE[g] * 100f) + "%")
        if (g == VORTEX) parts.add("Pre-forge +1..3 " + (100 - VORTEX_FORGE_PCT[0]) + "%")
        return parts.joinToString(" · ")
    }
}
