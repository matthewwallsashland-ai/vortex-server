package com.vortex.mmorpg

import android.graphics.Color

/**
 * v9.25: raw shards + shard infusion (Veyra rulebook).
 * Raw shards drop rarely from monsters, often from bosses, each with one of
 * the 20 shard affinities. A shard can be infused into a weapon or chest
 * armor for a permanent affinity effect (one infusion per item; re-infusing
 * replaces it and the old shard is lost). Stripping an infusion costs
 * [STRIP_COST] coins and destroys the shard.
 */
object Shards925 {
    const val DROP_CHANCE = 0.01f        // ~1% per ordinary monster kill
    const val BOSS_DROP_CHANCE = 0.35f   // ~35% per boss kill
    const val STRIP_COST = 250           // coins, rulebook strip rule
    const val GROUND_LIFE = 90f          // seconds a dropped shard waits
    const val GROUND_MAX = 24
    const val PICKUP_RADIUS = 52f

    data class Affinity(val name: String, val color: Int, val weaponDesc: String, val armorDesc: String)

    /** The 20 affinities, rulebook d20 order. */
    val AFFINITIES = listOf(
        Affinity("Ember", Color.rgb(0xFF, 0x6B, 0x30),
            "hits ignite the foe (burning bleed) plus bonus damage",
            "attackers catch fire (burning bleed)"),
        Affinity("Frost", Color.rgb(0x7F, 0xDB, 0xFF),
            "hits chill and slow the foe plus bonus damage",
            "attackers are chilled and slowed"),
        Affinity("Storm", Color.rgb(0xFF, 0xE0, 0x4A),
            "hits chain lightning to a nearby foe plus bonus damage",
            "attackers are struck by reflected lightning"),
        Affinity("Venom", Color.rgb(0x7F, 0xFF, 0x5A),
            "hits poison the foe plus bonus damage",
            "attackers are poisoned"),
        Affinity("Radiant", Color.rgb(0xFF, 0xF2, 0xB0),
            "double bonus vs undead and heals you a little",
            "heals you when hit; undead attackers take radiant damage"),
        Affinity("Force", Color.rgb(0xC0, 0xC8, 0xFF),
            "hits blast the foe back with heavy bonus damage",
            "attackers are blasted back by a force wave"),
        Affinity("Void", Color.rgb(0xB0, 0x6B, 0xFF),
            "hits weaken the foe (its next attacks falter) plus bonus damage",
            "attackers are weakened (their next attacks falter)"),
        Affinity("Thunder", Color.rgb(0xFF, 0xC0, 0x40),
            "hits knock the foe back and briefly stun it plus bonus damage",
            "attackers are knocked back and briefly stunned"),
        Affinity("Necrotic", Color.rgb(0x5A, 0xE0, 0x8A),
            "hits drain life back to you plus bonus damage",
            "attackers take necrotic damage and you drain life"),
        Affinity("Psychic", Color.rgb(0xFF, 0x8A, 0xD8),
            "hits shatter the foe's mind (stun/disadvantage) plus bonus damage",
            "attackers' minds reel (stun/disadvantage)"),
        Affinity("Shadow", Color.rgb(0x80, 0x70, 0xB0),
            "hits stun the foe briefly plus bonus damage",
            "attackers are stunned briefly"),
        Affinity("Time", Color.rgb(0xE0, 0xD0, 0xFF),
            "hits slow the foe hard plus bonus damage",
            "attackers are slowed hard"),
        Affinity("Blood", Color.rgb(0xE0, 0x30, 0x40),
            "hits make the foe bleed and drain life to you plus bonus damage",
            "attackers bleed and you drain life"),
        Affinity("Glass", Color.rgb(0xC0, 0xF0, 0xFF),
            "bonus damage on every hit, doubled on crits",
            "attackers take shattering reflected damage"),
        Affinity("Ash", Color.rgb(0xB0, 0xA8, 0x98),
            "hits blind the foe with ash plus bonus damage",
            "attackers are blinded by ash"),
        Affinity("Tide", Color.rgb(0x40, 0xA0, 0xFF),
            "hits push and slow the foe plus bonus damage",
            "attackers are pushed back and slowed"),
        Affinity("Thorn", Color.rgb(0x50, 0xC0, 0x50),
            "hits root the foe in place plus bonus damage",
            "attackers are rooted in place"),
        Affinity("Oath", Color.rgb(0xFF, 0xD7, 0x8A),
            "bonus damage, doubled vs bosses and undead; small heal",
            "heals you when hit; boss/undead attackers take oath damage"),
        Affinity("Luck", Color.rgb(0xFF, 0xD7, 0x00),
            "chance to strike twice for extra damage",
            "chance attackers shower you with coins"),
        Affinity("Unbound", Color.rgb(0xFF, 0xFF, 0xFF),
            "every hit rolls a random other affinity's effect",
            "every hit taken rolls a random other affinity's effect")
    )

    fun byName(name: String): Affinity? = AFFINITIES.firstOrNull { it.name == name }
    fun roll(rnd: kotlin.random.Random = kotlin.random.Random): Affinity =
        AFFINITIES[rnd.nextInt(AFFINITIES.size)]
}
