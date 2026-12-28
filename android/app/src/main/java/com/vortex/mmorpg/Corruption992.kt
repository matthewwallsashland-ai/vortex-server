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
    const val GATHER_GAIN = STEP         // per successful gather roll

    /** Hoarding tick: carrying this many raw shards whispers at you. */
    const val HOARD_MIN = 10
    fun hoardChance(carriedTotal: Int): Float =
        if (carriedTotal < HOARD_MIN) 0f else (0.10f + 0.02f * (carriedTotal - HOARD_MIN)).coerceAtMost(0.50f)
    const val HOARD_GAIN = STEP          // per successful hoarding tick

    const val INFUSE_CHANCE = 0.40f      // infusing a shard nudges Corruption
    const val INFUSE_GAIN = STEP
    const val FORGE_GAIN = STEP          // forging an artifact always marks you (+50% for a second)
    const val FORGE_SECOND_GAIN = STEP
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

    // ---- weakening: every point of Corruption makes you frailer ----
    // Penalties scale smoothly from the first point; at 100 they reach
    // -100% to all stats (-1% per point), -30% damage dealt, -15% move
    // speed, +20% damage taken, -50% healing received and +50% prices.
    // Nothing here helps you.
    /** All-stats debuff: -1% to every stat per Corruption point, so at
     *  100 every stat is worth nothing. Effective stat = raw x this. */
    fun statMult(c: Int): Float = (1f - 0.01f * c.coerceIn(0, MAX)).coerceIn(0f, 1f)
    fun effStat(raw: Int, c: Int): Float = raw * statMult(c)

    /** Damage dealt multiplier (your hits, spells and skills; not allies/pets). */
    fun dmgMult(c: Int): Double = (1.0 - 0.003 * c.coerceIn(0, MAX)).coerceIn(0.70, 1.0)
    /** Move speed multiplier — the mark drags at your heels. */
    fun speedMult(c: Int): Float = (1f - 0.0015f * c.coerceIn(0, MAX)).coerceIn(0.85f, 1f)
    /** Damage taken multiplier — corrupted flesh gives way easier. */
    fun takenMult(c: Int): Double = (1.0 + 0.002 * c.coerceIn(0, MAX)).coerceIn(1.0, 1.20)
    /** Healing received multiplier — the light stops answering. */
    fun healMult(c: Int): Double = (1.0 - 0.005 * c.coerceIn(0, MAX)).coerceIn(0.50, 1.0)
    /** Shop/NPC price multiplier — nobody trusts the marked. */
    fun priceMult(c: Int): Double = (1.0 + 0.005 * c.coerceIn(0, MAX)).coerceIn(1.0, 1.50)
    fun price(c: Int, base: Int): Int =
        if (base <= 0) base else max(base, (base * priceMult(c)).roundToInt())

    // ---- v10.06: the temptation — Corruption draws runes ----
    // The one thing Corruption gives back: rune drops get more common
    // and rarer as it deepens, best at 100 (where every stat is worth
    // nothing). Drop chance +2% per point (x1.5 at 25, x2 at 50,
    // x2.5 at 75, x3 at 100). Rarity: each extra slot's weight is
    // multiplied by (1 + c/100) per slot past the first, so at 100 a
    // 2-slot rune's weight doubles, 3-slot x4, 4-slot (golden) x8,
    // 5-slot x16 and a 6-slot God rune x32; each +1 of slot bonus
    // past +1 multiplies its weight by sqrt(1 + c/100), so big
    // bonuses roll far more often too. Shop-bought runes are not
    // drops and get none of this.
    fun runeDropMult(c: Int): Float = 1f + 0.02f * c.coerceIn(0, MAX)
    fun runeSlotWeightMult(c: Int, slots: Int): Double =
        Math.pow(1.0 + c.coerceIn(0, MAX) / 100.0, (slots - 1).coerceAtLeast(0).toDouble())
    fun runeBonusWeightMult(c: Int, bonus: Int): Double =
        Math.pow(1.0 + c.coerceIn(0, MAX) / 100.0, (bonus - 1).coerceAtLeast(0) / 2.0)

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

    /** Seconds between Hollow hunts (0 = the King does not hunt you yet). */
    fun huntEvery(c: Int): Float = when (stage(c)) {
        3 -> 180f; 4 -> 90f; else -> 0f
    }

    data class Trait(val at: Int, val name: String, val penalty: String, val detail: String)
    val TRAITS = listOf(
        Trait(25, "Whispers", "All stats -25% · damage -7.5% · taken +5%",
            "Speed -3.75%, healing -12.5%, prices +12.5%. The whispers start."),
        Trait(50, "Marked", "All stats -50% · damage -15% · taken +10%",
            "Speed -7.5%, healing -25%, prices +25%. Violet aura and eyes."),
        Trait(75, "Claimed", "All stats -75% · damage -22.5% · taken +15%",
            "Speed -11.25%, healing -37.5%, prices +37.5%. The King hunts you."),
        Trait(100, "Lost", "All stats -100% · damage -30% · taken +20%",
            "Speed -15%, healing -50%, prices +50%. Hunt twice as often.")
    )

    // ---- cleansing (amounts x5 with the scale; pace unchanged) ----
    /** Lanternbearer rite: remove up to [RITE_REMOVE] Corruption. Cost grows
     *  with how deep you are; Essence is the slow, sure ingredient. */
    const val RITE_REMOVE = 3 * STEP
    fun riteCoins(c: Int, heroLv: Int): Int = 150 + 8 * c + 10 * max(1, heroLv)
    fun riteEssence(c: Int): Int = 1 + c / 25

    /** Lantern Draught: a cleansing item, -10 Corruption when drunk. */
    const val DRAUGHT_REMOVE = 2 * STEP
    const val DRAUGHT_PRICE = 300

    const val QUEST_CLEANSE = STEP        // finishing a quest steadies you
    const val WORLD_BOSS_CLEANSE = 2 * STEP   // thwarting the King pushes it back
    const val DESTROY_REMOVE = STEP       // destroying a raw shard (or stripping an infusion)

    val WHISPERS = listOf(
        "…gather more…",
        "…the King is patient…",
        "…you shine so brightly now…",
        "…one more shard, little vessel…",
        "…feel yourself weaken…"
    )
}
