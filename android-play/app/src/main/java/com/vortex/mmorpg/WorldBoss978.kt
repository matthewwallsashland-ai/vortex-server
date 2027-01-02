package com.vortex.mmorpg

import android.graphics.Color
import kotlin.math.max

/**
 * v9.78: WORLD BOSSES. Every ~15 minutes one of thirteen super bosses (every PvM map; never Invasion) wakes on its
 * themed map. The room is alerted (banner + chat naming the map) and a map
 * vote to travel there starts. Huge HP scaling with the number of players,
 * enrage phases, and a unique kit per boss: its own movement, attacks,
 * spells/skills and defense.
 *
 * Rewards are by CONTRIBUTION: damage dealt and healing done during the
 * fight are tracked per player (host-authoritative online). More damage =
 * better rewards, and healers are rewarded for healing — healing an ally
 * counts x4, healing yourself x1.5, so a dedicated healer can top the table.
 * Loot: raw shards, Essence, Shard Dust, coins, XP and high-rarity gear.
 * No artifact recipes, discounts or titles (Matthew's call).
 */
object WorldBoss978 {
    const val SPAWN_EVERY = 900f          // ~15 minutes between world bosses
    const val STALE_AFTER = 300f          // v9.80: despawn after 5 min with no damage dealt
    const val HEAL_ALLY_WEIGHT = 4.0      // contribution points per ally HP healed
    const val HEAL_SELF_WEIGHT = 1.5      // contribution points per self HP healed

    data class Def(
        val id: Int, val name: String, val map: ArenaMap, val baseType: String,
        val sprite: String, val affinity: String, val color: Int,
        val movement: String, val attack: String, val spell: String,
        val skill: String, val defense: String
    )

    val DEFS = listOf(
        Def(1, "THE HOLLOW KING", ArenaMap.THE_SCAR, "VAMPIRE_LORD", "WORLD_HOLLOW_KING", "Void",
            Color.rgb(0xB0, 0x6B, 0xFF),
            "Voidstep: teleports beside the farthest hero",
            "Void bolts: volley of homing-dark shots",
            "Void Nova: pulling blast around him",
            "Crown of Dread: fear-slow on everyone near",
            "Hollow Veil: periodic shield, -70% damage taken"),
        Def(2, "PYRE GOD", ArenaMap.EMBER_DEPTHS, "PYRE_TYRANT", "WORLD_PYRE_GOD", "Ember",
            Color.rgb(0xFF, 0x6B, 0x30),
            "Ember Charge: dashes through heroes, burning trail",
            "Magma spit: spread of fireballs",
            "Meteor Fall: burning rocks on every hero",
            "Inferno Slam: huge fire shockwave",
            "Molten Armor: reflects damage, harder when enraged"),
        Def(3, "FROST KING", ArenaMap.FROST_KINGS_TOMB, "GLACIER_DRAGON", "WORLD_FROST_KING", "Frost",
            Color.rgb(0x7F, 0xDB, 0xFF),
            "Ice Blink: vanishes and reappears behind a hero",
            "Frost shards: piercing ice volley",
            "Blizzard: freezing storm on every hero",
            "Frozen Tomb: roots and slows heroes near him",
            "Ice Shield: a breakable shield that soaks damage"),
        Def(4, "MIRE MOTHER", ArenaMap.BLOOD_MIRE, "MIRE_HYDRA", "WORLD_MIRE_MOTHER", "Venom",
            Color.rgb(0x7F, 0xFF, 0x5A),
            "Burrow: sinks and erupts beside a hero",
            "Venom spit: poison glob volley",
            "Plague Bloom: poison burst around her",
            "Root Grasp: roots heroes in place",
            "Regeneration: heals over time, faster when enraged"),
        Def(5, "SKY TYRANT", ArenaMap.SKY_RUINS, "DUSK_DRAGON", "WORLD_SKY_TYRANT", "Storm",
            Color.rgb(0xFF, 0xE0, 0x4A),
            "Storm Orbit: circles heroes, then dives",
            "Lightning breath: crackling bolt volley",
            "Chain Storm: lightning strikes every hero",
            "Cyclone Dive: diving shockwave that shoves heroes",
            "Storm Veil: while orbiting, -60% damage taken"),
        Def(6, "CRYSTAL COLOSSUS", ArenaMap.CRYSTAL_CAVERNS, "GRAVE_COLOSSUS", "WORLD_CRYSTAL_COLOSSUS", "Glass",
            Color.rgb(0xC0, 0xF0, 0xFF),
            "Crystal Leap: leaps and slams down on a hero",
            "Shard fists: crystal shard volley",
            "Shard Barrage: crystals rain on every hero",
            "Seismic Slam: ground-shaking shockwave",
            "Crystal Plating: periodic plating, -75% damage, reflects"),
        Def(7, "GRAVE SOVEREIGN", ArenaMap.GRAVEYARD, "GRAVE_TITAN", "WORLD_GRAVE_SOVEREIGN", "Necrotic",
            Color.rgb(0x7F, 0xFF, 0x8A),
            "Grave Rise: erupts from the earth beside a hero",
            "Soul bolts: green soul-fire volley",
            "Soul Harvest: drains every hero",
            "Tomb Slam: shockwave that roots heroes",
            "Bone Aegis: periodic shield, -70% damage taken"),
        Def(8, "THORN EMPEROR", ArenaMap.DARK_FOREST, "ANCIENT_TREANT", "WORLD_THORN_EMPEROR", "Thorn",
            Color.rgb(0xA8, 0xE0, 0x4A),
            "Rootwalk: sinks into roots, rises beside a hero",
            "Thorn volley: piercing thorn spread",
            "Bramble Burst: thorns slow every hero",
            "Emperor's Roots: roots heroes in place",
            "Barkskin: -50% damage taken, always"),
        Def(9, "CINDER MAW", ArenaMap.ASHEN_WASTES, "PHOENIX", "WORLD_CINDER_MAW", "Ash",
            Color.rgb(0xFF, 0x9A, 0x3A),
            "Ash Dive: dives through heroes in a burning pass",
            "Cinder spit: ember volley",
            "Ashfall: burning ash on every hero",
            "Devouring Maw: huge fiery shockwave",
            "Ashen Shroud: periodic shroud, -70% damage taken"),
        Def(10, "RIME BEHEMOTH", ArenaMap.FROZEN_HOLLOW, "RIME_QUEEN", "WORLD_RIME_BEHEMOTH", "Frost",
            Color.rgb(0xB8, 0xEC, 0xFF),
            "Glacier Charge: charges and slows heroes it passes",
            "Rime shards: ice shard volley",
            "Whiteout: freezing storm slows every hero",
            "Avalanche Slam: icy shockwave",
            "Thick Ice: -40% damage taken, always"),
        Def(11, "DROWNED GOD", ArenaMap.SUNKEN_RUINS, "LEVIATHAN", "WORLD_DROWNED_GOD", "Tide",
            Color.rgb(0x3A, 0xE0, 0xD0),
            "Tidal Surge: surges across the ruins at a hero",
            "Brine bolts: drowning-water volley",
            "Drowning Deep: the deep pulls at every hero",
            "Maelstrom: whirlpool shockwave, slows heroes",
            "Abyssal Scales: periodic shield, -70% damage taken"),
        Def(12, "MANOR DEVOURER", ArenaMap.HAUNTED_MANOR, "LADY_HOLLOW", "WORLD_MANOR_DEVOURER", "Shadow",
            Color.rgb(0xC8, 0xB8, 0xFF),
            "Phase: drifts through walls behind a hero",
            "Spectral volley: ghost-light shots",
            "Haunting: terror slows every hero",
            "Devouring Dark: darkness roots heroes near her",
            "Intangible: periodic phase, -70% damage taken"),
        Def(13, "THE HULLBREAKER", ArenaMap.THE_HULL, "GRAVE_COLOSSUS", "WORLD_HULLBREAKER", "Force",
            Color.rgb(0xFF, 0xC8, 0x6A),
            "Hull Smash: leaps and slams the deck on a hero",
            "Shard bolts: star-shard volley",
            "Shardfall: shards rain on every hero",
            "Break the Hull: deck-shaking shockwave",
            "Star-Iron Hide: -45% damage taken, reflects hits")

    )

    fun def(id: Int): Def? = DEFS.firstOrNull { it.id == id }

    /** Huge HP: base by median hero level, +85% per extra player in the room.
     *  v9.85: world boss HP x1.5 (regular monsters x3, bosses x2). */
    fun maxHp(medianLv: Int, players: Int): Int {
        val base = (14000.0 + max(1, medianLv) * 2600.0) * 1.5
        val scaled = base * (1.0 + 0.85 * max(0, players - 1))
        return scaled.toInt().coerceIn(10000, 2_000_000_000)
    }

    /** Boss level: above the room median so all-stat scaling bites. */
    fun bossLevel(medianLv: Int) = max(10, medianLv + 5)

    data class Reward(val tier: String, val shards: Int, val essence: Int, val dust: Int,
                      val coins: Int, val xp: Int, val gear: Int, val gearTier: Int)

    /**
     * Contribution tier from share of total points and rank.
     * S: top contributor or >=25% · A >=15% · B >=8% · C >=3% · D any help.
     * Solo (share 100%) earns S.
     */
    fun reward(share: Double, rank: Int, medianLv: Int): Reward {
        val lv = max(1, medianLv)
        return when {
            rank == 0 || share >= 0.25 -> Reward("S", 4, 10, 60, 4000 + lv * 300, 6000 + lv * 500, 3, 3)
            share >= 0.15 -> Reward("A", 3, 7, 42, 2800 + lv * 220, 4200 + lv * 380, 2, 3)
            share >= 0.08 -> Reward("B", 2, 5, 30, 1900 + lv * 160, 3000 + lv * 280, 2, 2)
            share >= 0.03 -> Reward("C", 2, 3, 20, 1200 + lv * 110, 2000 + lv * 190, 1, 2)
            else -> Reward("D", 1, 2, 12, 700 + lv * 70, 1200 + lv * 120, 1, 1)
        }
    }
}
