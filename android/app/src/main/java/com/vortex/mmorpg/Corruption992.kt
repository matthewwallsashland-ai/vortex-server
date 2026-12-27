package com.vortex.mmorpg

import android.graphics.Color
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * v9.92: Corruption (Veyra rulebook demonic layer).
 *
 * Gathering raw shards raises Corruption 0..20. Thresholds at 5/10/15/20
 * (Whispers / Marked / Claimed / Lost) each grant a warping trait — real
 * power with a real cost. Cleansing is slow and deliberate: Lanternbearer
 * rites, destroying shards, quests, world bosses and Lantern Draughts.
 */
object Corruption992 {
    const val MAX = 20

    /** Chance a gathered shard raises Corruption by 1. Hoarding and boss
     *  shards are worse; a huge hoard makes every shard dangerous. */
    fun gatherChance(carriedTotal: Int, bossShard: Boolean, worldBossShard: Boolean = false): Float {
        var ch = 0.30f
        if (bossShard) ch += 0.25f
        if (worldBossShard) ch += 0.20f
        if (carriedTotal > 5) ch += 0.03f * (carriedTotal - 5)
        if (carriedTotal >= 15) ch += 0.15f
        return ch.coerceIn(0f, 0.95f)
    }

    /** Hoarding tick: carrying this many raw shards whispers at you. */
    const val HOARD_MIN = 10
    fun hoardChance(carriedTotal: Int): Float =
        if (carriedTotal < HOARD_MIN) 0f else (0.10f + 0.02f * (carriedTotal - HOARD_MIN)).coerceAtMost(0.50f)

    const val INFUSE_CHANCE = 0.40f      // infusing a shard nudges Corruption
    const val FORGE_GAIN = 1             // forging an artifact always marks you (+50% for a second)
    const val FORGE_SECOND_CHANCE = 0.50f

    /** 0 = clean, 1 = Whispers (5), 2 = Marked (10), 3 = Claimed (15), 4 = Lost (20). */
    fun stage(c: Int): Int = when {
        c >= 20 -> 4
        c >= 15 -> 3
        c >= 10 -> 2
        c >= 5 -> 1
        else -> 0
    }

    fun stageName(c: Int): String = when (stage(c)) {
        1 -> "Whispers"
        2 -> "Marked"
        3 -> "Claimed"
        4 -> "Lost"
        else -> "Clean"
    }

    fun color(c: Int): Int = when (stage(c)) {
        1 -> Color.rgb(0xB0, 0x8A, 0xFF)
        2 -> Color.rgb(0x9A, 0x5A, 0xFF)
        3 -> Color.rgb(0xE0, 0x40, 0xC8)
        4 -> Color.rgb(0xFF, 0x30, 0x60)
        else -> Color.rgb(0xAA, 0xDD, 0xFF)
    }

    // ---- warping traits: benefit + cost at every threshold ----
    /** Damage dealt multiplier (your hits, spells and skills; not allies/pets). */
    fun dmgMult(c: Int): Double = when (stage(c)) {
        1 -> 1.10; 2 -> 1.20; 3 -> 1.35; 4 -> 1.50; else -> 1.0
    }
    /** Move speed multiplier (Marked and worse move like something else). */
    fun speedMult(c: Int): Float = when (stage(c)) {
        2 -> 1.05f; 3 -> 1.08f; 4 -> 1.12f; else -> 1f
    }
    /** Lifesteal fraction of damage dealt, from Claimed on. */
    fun leechFrac(c: Int): Double = when (stage(c)) {
        3 -> 0.02; 4 -> 0.04; else -> 0.0
    }
    /** Healing received multiplier — the light stops answering. */
    fun healMult(c: Int): Double = when (stage(c)) {
        1 -> 0.90; 2 -> 0.80; 3 -> 0.65; 4 -> 0.50; else -> 1.0
    }
    /** Shop/NPC price multiplier — nobody trusts the marked. */
    fun priceMult(c: Int): Double = when (stage(c)) {
        1 -> 1.05; 2 -> 1.15; 3 -> 1.30; 4 -> 1.50; else -> 1.0
    }
    fun price(c: Int, base: Int): Int =
        if (base <= 0) base else max(base, (base * priceMult(c)).roundToInt())

    // v10.01: Hollow hunters (Wraith / Void Spawn) are much stronger than
    // plain monsters of their level — the King's servants, not strays.
    const val HUNT_HP_MULT = 3f
    const val HUNT_DMG_MULT = 1.75f
    const val HUNT_ATK_BONUS = 4
    const val HUNT_AC_BONUS = 4
    const val HUNT_WIS_BONUS = 3
    const val HUNT_SPEED_MULT = 1.15f
    const val HUNT_BITE_CD_MULT = 0.8f
    const val HUNT_TAKEN_MULT = 0.8f
    const val HUNT_XP_MULT = 2
    const val HUNT_COIN_MULT = 2

    /** Seconds between Hollow hunts (0 = the King does not hunt you yet). */
    fun huntEvery(c: Int): Float = when (stage(c)) {
        3 -> 180f; 4 -> 90f; else -> 0f
    }

    data class Trait(val at: Int, val name: String, val benefit: String, val cost: String)
    val TRAITS = listOf(
        Trait(5, "Whispers", "+10% damage dealt", "Healing received -10%, prices +5%. The whispers start."),
        Trait(10, "Marked", "+20% damage, +5% move speed, violet aura and eyes",
            "Healing received -20%, prices +15%."),
        Trait(15, "Claimed", "+35% damage, +8% move speed, 2% lifesteal",
            "Healing received -35%, prices +30%. The Hollow King hunts you."),
        Trait(20, "Lost", "+50% damage, +12% move speed, 4% lifesteal — a vessel of the King",
            "Healing received -50%, prices +50%. The hunt comes twice as often.")
    )

    // ---- cleansing ----
    /** Lanternbearer rite: remove up to [RITE_REMOVE] Corruption. Cost grows
     *  with how deep you are; Essence is the slow, sure ingredient. */
    const val RITE_REMOVE = 3
    fun riteCoins(c: Int, heroLv: Int): Int = 150 + 40 * c + 10 * max(1, heroLv)
    fun riteEssence(c: Int): Int = 1 + c / 5

    /** Lantern Draught: a cleansing item, -2 Corruption when drunk. */
    const val DRAUGHT_REMOVE = 2
    const val DRAUGHT_PRICE = 300

    const val QUEST_CLEANSE = 1        // finishing a quest steadies you
    const val WORLD_BOSS_CLEANSE = 2   // thwarting the King pushes it back
    // Destroying a raw shard: -1 (in the shard card).

    val WHISPERS = listOf(
        "…gather more…",
        "…the King is patient…",
        "…you shine so brightly now…",
        "…one more shard, little vessel…",
        "…we can make you strong…"
    )
}
