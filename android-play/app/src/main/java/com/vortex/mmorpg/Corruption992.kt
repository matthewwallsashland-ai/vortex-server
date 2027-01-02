package com.vortex.mmorpg

import android.graphics.Color
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * v9.92: Corruption (Veyra rulebook demonic layer).
 * v10.04: rescaled 0..20 -> 0..100 (old saves migrate x5, every gain
 * and cleanse amount x5, so the pace is unchanged) and inverted:
 * Corruption only WEAKENS the hero now — no damage, speed or lifesteal
 * buffs. Penalties scale smoothly with every point, and the named
 * thresholds at 25/50/75/100 (Whispers / Marked / Claimed / Lost) mark
 * how deep it has gone. Gathering raw shards raises it; cleansing is
 * slow and deliberate: Lanternbearer rites, destroying shards, quests,
 * world bosses and Lantern Draughts.
 * v10.09: weakness capped at 10% total (was up to -100% stats),
 * the Hollow hunt starts at Whispers, scaling 1/2/4/6 hunters
 * at 25/50/75/100 Corruption, and gains/cleanses are 1 point per
 * shard (was 5; every gain and cleanse amount divided by 5).
 */
object Corruption992 {
    const val MAX = 100

    /** One old-scale (0..20) point is worth this many new points. */
    const val STEP = 5

    /** Chance a gathered shard raises Corruption. Hoarding and boss
     *  shards are worse; a huge hoard makes every shard dangerous. */
    fun gatherChance(carriedTotal: Int, bossShard: Boolean, worldBossShard: Boolean = false): Float {
        var ch = 0.30f
        if (bossShard) ch += 0.25f
        if (worldBossShard) ch += 0.20f
        if (carriedTotal > 5) ch += 0.03f * (carriedTotal - 5)
        if (carriedTotal >= 15) ch += 0.15f
        return ch.coerceIn(0f, 0.95f)
    }
    const val GATHER_GAIN = 1         // v10.09: 1 Corruption per shard (was 5) per successful gather roll

    /** Hoarding tick: carrying this many raw shards whispers at you. */
    const val HOARD_MIN = 10
    fun hoardChance(carriedTotal: Int): Float =
        if (carriedTotal < HOARD_MIN) 0f else (0.10f + 0.02f * (carriedTotal - HOARD_MIN)).coerceAtMost(0.50f)
    const val HOARD_GAIN = 1          // per successful hoarding tick

    const val INFUSE_CHANCE = 0.40f      // infusing a shard nudges Corruption
    const val INFUSE_GAIN = 1
    const val FORGE_GAIN = 1          // forging an artifact always marks you (+50% for a second)
    const val FORGE_SECOND_GAIN = 1
    const val FORGE_SECOND_CHANCE = 0.50f

    /** 0 = clean, 1 = Whispers (25), 2 = Marked (50), 3 = Claimed (75), 4 = Lost (100). */
    fun stage(c: Int): Int = when {
        c >= 100 -> 4
        c >= 75 -> 3
        c >= 50 -> 2
        c >= 25 -> 1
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

    // ---- weakening: capped at 10% total (v10.09) ----
    // Every penalty scales smoothly from the first point at
    // -0.1% per point, so weakness reaches its 10% maximum only
    // at 100 Corruption: -10% all stats, -10% damage dealt,
    // -10% move speed, +10% damage taken, -10% healing received
    // and +10% prices. Nothing here helps you, but it no longer
    // zeroes your stats.
    /** Weakness fraction: 0.001 per point, 0.10 (10%) at 100. */
    fun weakness(c: Int): Double = 0.001 * c.coerceIn(0, MAX)
    /** "2.5%" / "10%" style weakness text for chips and cards. */
    fun weaknessText(c: Int): String {
        val tenths = c.coerceIn(0, MAX)   // weakness in tenths of a percent
        return if (tenths % 10 == 0) (tenths / 10).toString() + "%"
        else (tenths / 10).toString() + "." + (tenths % 10) + "%"
    }
    /** All-stats debuff: -0.1% to every stat per point, -10% max.
     *  Effective stat = raw x this. */
    fun statMult(c: Int): Float = (1.0 - weakness(c)).toFloat()
    fun effStat(raw: Int, c: Int): Float = raw * statMult(c)

    /** Damage dealt multiplier (your hits, spells and skills; not allies/pets). */
    fun dmgMult(c: Int): Double = 1.0 - weakness(c)
    /** Move speed multiplier — the mark drags at your heels. */
    fun speedMult(c: Int): Float = (1.0 - weakness(c)).toFloat()
    /** Damage taken multiplier — corrupted flesh gives way easier. */
    fun takenMult(c: Int): Double = 1.0 + weakness(c)
    /** Healing received multiplier — the light stops answering. */
    fun healMult(c: Int): Double = 1.0 - weakness(c)
    /** Shop/NPC price multiplier — nobody trusts the marked. */
    fun priceMult(c: Int): Double = 1.0 + weakness(c)
    fun price(c: Int, base: Int): Int =
        if (base <= 0) base else max(base, (base * priceMult(c)).roundToInt())

    // ---- v10.06: the temptation — Corruption draws runes ----
    // The one thing Corruption gives back: rune drops get more common
    // and rarer as it deepens, best at 100 (where weakness is capped
    // at 10%). Drop chance +2% per point (x1.5 at 25, x2 at 50,
    // x2.5 at 75, x3 at 100). Rarity bonus halved in v10.09: the
    // slot/bonus weight tilt keeps only half its excess over x1,
    // so at 100 a 2-slot rune's weight is x1.5, 3-slot x2.5,
    // 4-slot (golden) x4.5, 5-slot x8.5 and a 6-slot God rune
    // x16.5 (was x2/x4/x8/x16/x32); slot bonuses tilt half as
    // hard too. Drop rate itself is unchanged. Shop-bought runes
    // are not drops and get none of this.
    fun runeDropMult(c: Int): Float = 1f + 0.02f * c.coerceIn(0, MAX)
    fun runeSlotWeightMult(c: Int, slots: Int): Double =
        1.0 + 0.5 * (Math.pow(1.0 + c.coerceIn(0, MAX) / 100.0,
            (slots - 1).coerceAtLeast(0).toDouble()) - 1.0)
    fun runeBonusWeightMult(c: Int, bonus: Int): Double =
        1.0 + 0.5 * (Math.pow(1.0 + c.coerceIn(0, MAX) / 100.0,
            (bonus - 1).coerceAtLeast(0) / 2.0) - 1.0)

    /** "x0.93" style text for the stat chips (no long binary tails). */
    fun multText(m: Double): String = "x" + ((m * 100).roundToInt() / 100.0)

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

    /** Seconds between Hollow hunts (0 = the King does not hunt you yet).
     *  v10.09: the hunt starts at Whispers (25) and quickens as it deepens;
     *  Claimed/Lost keep their old 180s/90s cadence. */
    fun huntEvery(c: Int): Float = when (stage(c)) {
        1 -> 240f; 2 -> 210f; 3 -> 180f; 4 -> 90f; else -> 0f
    }

    /** Hunters per Hollow hunt: 1 / 2 / 4 / 6 at 25 / 50 / 75 / 100
     *  Corruption (v10.09; was 3 at Claimed, 4 at Lost, none before). */
    fun huntCount(c: Int): Int = when (stage(c)) {
        1 -> 1; 2 -> 2; 3 -> 4; 4 -> 6; else -> 0
    }

    /** Hunter level bonus over hero level (Claimed/Lost as before). */
    fun huntLevelBonus(c: Int): Int = when (stage(c)) {
        4 -> 3; 2, 3 -> 1; else -> 0
    }

    data class Trait(val at: Int, val name: String, val penalty: String, val detail: String)
    val TRAITS = listOf(
        Trait(25, "Whispers", "Weakness 2.5% · stats/damage/healing down",
            "Taken/prices +2.5%. 1 Hollow hunter every 240s."),
        Trait(50, "Marked", "Weakness 5% · stats/damage/healing down",
            "Taken/prices +5%. 2 hunters every 210s. Violet aura."),
        Trait(75, "Claimed", "Weakness 7.5% · stats/damage/healing down",
            "Taken/prices +7.5%. 4 hunters every 180s."),
        Trait(100, "Lost", "Weakness 10% max · stats/damage/healing down",
            "Taken/prices +10%. 6 hunters every 90s.")
    )

    // ---- cleansing (v10.09: amounts /5 with the 1-per-shard gains) ----
    /** Lanternbearer rite: remove up to [RITE_REMOVE] Corruption. Cost grows
     *  with how deep you are; Essence is the slow, sure ingredient. */
    const val RITE_REMOVE = 3
    fun riteCoins(c: Int, heroLv: Int): Int = 150 + 8 * c + 10 * max(1, heroLv)
    fun riteEssence(c: Int): Int = 1 + c / 25

    /** Lantern Draught: a cleansing item, -2 Corruption when drunk. */
    const val DRAUGHT_REMOVE = 2
    const val DRAUGHT_PRICE = 250   // v10.29 (was 300)

    const val QUEST_CLEANSE = 1        // finishing a quest steadies you
    const val WORLD_BOSS_CLEANSE = 2   // thwarting the King pushes it back
    const val DESTROY_REMOVE = 1       // destroying a raw shard (or stripping an infusion)

    val WHISPERS = listOf(
        "…gather more…",
        "…the King is patient…",
        "…you shine so brightly now…",
        "…one more shard, little vessel…",
        "…feel yourself weaken…"
    )
}
