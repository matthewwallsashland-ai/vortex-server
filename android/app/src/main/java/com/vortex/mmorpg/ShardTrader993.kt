package com.vortex.mmorpg

import android.graphics.Color

/**
 * v9.93: THE SHARD TRADER.
 *
 * Vesskar, the Hollow King's smiling broker, trades raw shards for gear,
 * Essence, Shard Dust, pets, Lantern Draughts and coins — always at a
 * better rate than selling, and every single trade boosts Corruption.
 * The bigger the bargain, the deeper the mark. He spends your most
 * plentiful affinity first and saves Unbound shards for last.
 */
object ShardTrader993 {
    const val NAME = "Vesskar, the Shard Trader"

    enum class Kind { DUST, ESSENCE, COINS, DRAUGHT, GEAR, GEAR_GREAT, PET, HOARD }

    data class Offer(
        val kind: Kind,
        val title: String,
        val desc: String,
        val shardCost: Int,
        val corruption: Int,       // guaranteed boost on every trade
        val color: Int
    )

    val OFFERS: List<Offer> = listOf(
        Offer(Kind.DUST, "25 Shard Dust",
            "Ground shard-glass for crafting. He keeps the screams.",
            1, 5, Color.rgb(0xC8, 0xA8, 0xFF)),
        Offer(Kind.COINS, "350 Coins",
            "Better than any shop pays for a shard. Ask why.",
            2, 5, Color.rgb(0xF2, 0xCC, 0x33)),
        Offer(Kind.ESSENCE, "3 Essence",
            "Distilled from shards someone else gathered. Probably.",
            2, 5, Color.rgb(0x6A, 0xE6, 0xFF)),
        Offer(Kind.DRAUGHT, "Lantern Draught",
            "Cleanses -10 Corruption when drunk. He sells the cure too.",
            1, 5, Color.rgb(0xFF, 0xE8, 0x9A)),
        Offer(Kind.GEAR, "Random Gear",
            "A boss-tier gear drop at your feet, rolled for your level.",
            3, 10, Color.rgb(0x4A, 0xC8, 0xFF)),
        Offer(Kind.PET, "Random Pet",
            "An unowned pet if any remain — Epic and Legendary included.",
            4, 10, Color.rgb(0x8A, 0xFF, 0xC8)),
        Offer(Kind.GEAR_GREAT, "Great Gear x2",
            "Two high-tier gear drops. The King approves of your taste.",
            5, 10, Color.rgb(0xB0, 0x6B, 0xFF)),
        Offer(Kind.HOARD, "The King's Hoard",
            "3 great gear drops, a random pet, 5 Essence, 50 Dust.",
            10, 15, Color.rgb(0xFF, 0x30, 0x60))
    )

    val LINES = listOf(
        "“Shards for wonders, little vessel. The price is only you.”",
        "“Every trade brings you closer to the King. Splendid, yes?”",
        "“I never cheat. The corruption is itemised.”",
        "“Gather more. Spend more. Shine brighter.”"
    )

    /** Affinities in spending order: most plentiful first, Unbound last. */
    fun spendOrder(counts: Map<String, Int>): List<String> =
        counts.entries.filter { it.value > 0 }
            .sortedWith(compareBy({ if (it.key == "Unbound") 1 else 0 }, { -it.value }, { it.key }))
            .map { it.key }
}
