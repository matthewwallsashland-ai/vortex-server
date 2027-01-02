package com.vortex.mmorpg

/**
 * v8.54: stat requirements for weapons and armor on the 0-20 stat scale (stats start at 0).
 * Pure data + checks, no Android types. Keyed by enum name so it can be checked standalone.
 * Stat index: 0=STR, 1=DEX, 2=CON, 3=INT, 4=WIS, 5=CHA.
 * Starter / tier-1 gear has no requirements. Armor is never class-locked: any class can wear any armor
 * if it meets the stats.
 */
object GearReqRules {
    const val STR = 0
    const val DEX = 1
    const val CON = 2
    const val INT = 3
    const val WIS = 4
    const val CHA = 5
    val STAT_NAMES = arrayOf("STR", "DEX", "CON", "INT", "WIS", "CHA")

    private val NONE: List<Pair<Int, Int>> = emptyList()

    private val WEAPONS: Map<String, List<Pair<Int, Int>>> = mapOf(
        // starter / tier 1: none
        "DAGGER" to NONE, "MACE" to NONE, "SPEAR" to NONE, "BATTLEAXE" to NONE, "LONGSWORD" to NONE,
        "WHIP" to NONE, "SLING" to NONE, "CHAKRAM" to NONE, "BLOWGUN" to NONE, "FOCUS_STAFF" to NONE, "SHIELD" to NONE,
        // tier 2
        "SHORTBOW" to listOf(DEX to 3), "LIGHT_CROSSBOW" to listOf(DEX to 3), "TWIN_DAGGERS" to listOf(DEX to 3),
        "RAPIER" to listOf(DEX to 3), "FLAIL" to listOf(STR to 3),
        // tier 3
        "WARHAMMER" to listOf(STR to 5), "HALBERD" to listOf(STR to 5),
        "GREATSWORD" to listOf(STR to 6), "GREATAXE" to listOf(STR to 6),
        "KATANA" to listOf(DEX to 5), "SCYTHE" to listOf(DEX to 5),
        "ARCANE_STAFF" to listOf(INT to 5),
        // tier 4
        "LONGBOW" to listOf(DEX to 8), "HEAVY_CROSSBOW" to listOf(DEX to 6, STR to 4),
        "FROST_SCEPTER" to listOf(INT to 8), "FIRE_ROD" to listOf(INT to 9), "STORM_WAND" to listOf(INT to 9),
        // top tier hybrid
        "SPELLBLADE" to listOf(DEX to 8, INT to 10)
    )

    private val ARMORS: Map<String, List<Pair<Int, Int>>> = mapOf(
        // starter: none
        "NO_ARMOR" to NONE, "LEATHER" to NONE, "HIDE" to NONE, "NO_SHIELD" to NONE, "BUCKLER" to NONE,
        "LEATHER_CAP" to NONE, "LEATHER_GLOVES" to NONE, "LEATHER_LEGGINGS" to NONE, "LEATHER_BOOTS" to NONE,
        "TRAVELERS_CLOAK" to NONE,
        // light leather / scout -> DEX
        "STUDDED_LEATHER" to listOf(DEX to 3), "HARDENED_LEATHERS" to listOf(DEX to 5),
        // medium -> DEX
        "CHAIN_SHIRT" to listOf(DEX to 3), "SCALE_MAIL" to listOf(DEX to 5), "WARDED_CLOAK" to listOf(DEX to 3),
        // heavy chain / plate -> STR
        "CHAIN_MAIL" to listOf(STR to 3), "SPLINT" to listOf(STR to 6), "PLATE" to listOf(STR to 6),
        "CHAIN_COIF" to listOf(STR to 3), "CHAIN_GAUNTLETS" to listOf(STR to 3), "CHAIN_LEGGINGS" to listOf(STR to 3),
        "CHAIN_BOOTS" to listOf(STR to 3),
        "GREAT_HELM" to listOf(STR to 4), "PLATE_GAUNTLETS" to listOf(STR to 4), "PLATE_GREAVES" to listOf(STR to 6),
        "PLATE_SABATONS" to listOf(STR to 4), "HEAVY_MANTLE" to listOf(STR to 4),
        // shields
        "SHIELD_ARMOR" to listOf(STR to 3), "TOWER_SHIELD" to listOf(STR to 7),
        "SPIKED_SHIELD" to listOf(STR to 7), "MIRROR_SHIELD" to listOf(STR to 8),
        // caster focuses -> INT / WIS
        "WAND" to listOf(INT to 3), "ORB" to listOf(INT to 4), "TOME" to listOf(WIS to 3),
        "CRYSTAL_GRIMOIRE" to listOf(WIS to 8), "ASTRAL_ORB" to listOf(INT to 9),
        // arcane / caster cloth -> INT
        "ARCANE_ROBES" to listOf(INT to 4), "WIZARD_HAT" to listOf(INT to 4), "SPELLWEAVE_GLOVES" to listOf(INT to 3),
        "MYSTIC_LEGGINGS" to listOf(INT to 4), "RUNIC_BOOTS" to listOf(INT to 3), "STARLIGHT_CLOAK" to listOf(INT to 5),
        // shadow set (high light scout) -> DEX
        "SHADOW_TUNIC" to listOf(DEX to 8), "SHADOW_HOOD" to listOf(DEX to 7), "ASSASSIN_GRIPS" to listOf(DEX to 7),
        "STALKER_LEGGINGS" to listOf(DEX to 8), "SILENT_STRIDERS" to listOf(DEX to 7), "PHANTOM_CLOAK" to listOf(DEX to 8),
        // dragonscale set (high medium) -> DEX
        "DRAGONSCALE_MAIL" to listOf(DEX to 9), "DRAGONSCALE_HELM" to listOf(DEX to 7), "WYRMHIDE_GAUNTLETS" to listOf(DEX to 7),
        "DRAGONSCALE_LEGGINGS" to listOf(DEX to 8), "DRAGONSCALE_BOOTS" to listOf(DEX to 7), "EMBER_CLOAK" to listOf(DEX to 8),
        // vortex plate set (top heavy) -> STR (+ CON on the chest)
        "VORTEX_PLATE" to listOf(STR to 10, CON to 6), "CROWN_OF_VALOR" to listOf(STR to 8),
        "TITAN_GAUNTLETS" to listOf(STR to 8), "VORTEX_GREAVES" to listOf(STR to 9),
        "JUGGERNAUT_SABATONS" to listOf(STR to 8), "AEGIS_CLOAK" to listOf(STR to 8)
    )

    fun weaponReqs(name: String): List<Pair<Int, Int>> = WEAPONS[name] ?: NONE
    fun armorReqs(name: String): List<Pair<Int, Int>> = ARMORS[name] ?: NONE
    fun weaponNames(): Set<String> = WEAPONS.keys
    fun armorNames(): Set<String> = ARMORS.keys

    /** True when every requirement is met by [stats] (indexed 0..5 = STR..CHA). */
    fun meets(reqs: List<Pair<Int, Int>>, stats: IntArray): Boolean = reqs.all { (s, v) -> s in 0..5 && stats.getOrElse(s) { 0 } >= v }

    /** "STR 6, CON 4" */
    fun reqText(reqs: List<Pair<Int, Int>>): String = reqs.joinToString(", ") { (s, v) -> STAT_NAMES[s] + " " + v }

    /** Compact row tag: "req STR 6" / "req STR 10, CON 6" ("" when none). */
    fun compact(reqs: List<Pair<Int, Int>>): String = if (reqs.isEmpty()) "" else "req " + reqText(reqs)

    /** "Needs STR 6, CON 4" ("" when none). */
    fun needsText(reqs: List<Pair<Int, Int>>): String = if (reqs.isEmpty()) "" else "Needs " + reqText(reqs)

    /** Card line for one requirement: "Needs: STR 6. You have: STR 4 (too low)." */
    fun cardLine(req: Pair<Int, Int>, stats: IntArray): String {
        val have = stats.getOrElse(req.first) { 0 }
        val n = STAT_NAMES[req.first]
        return "Needs: " + n + " " + req.second + ". You have: " + n + " " + have + (if (have >= req.second) "." else " (too low).")
    }
}
