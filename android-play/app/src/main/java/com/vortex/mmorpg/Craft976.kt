package com.vortex.mmorpg

import kotlin.random.Random

/** v9.76: salvage weapons/armor into Shard Dust + Essence, then craft a chosen
 *  weapon kind / armor slot at a forge grade. Rarity is rolled by grade.
 *  v10.20 forge remake: seven grades to GOD, items and prices remade — the top
 *  grades roll Mythic / Super Rare / Mega Rare / God at steep dust, essence and
 *  coin prices, so God weapons are craftable but rare and expensive. */
object Craft976 {
    class Yield(val dust: Int, val essence: Int)
    class Grade(val name: String, val dust: Int, val essence: Int, val coinMult: Float, val odds: IntArray, val oddsText: String)

    // Odds are percents over Common..God (9 rarities, GearLootRules).
    val GRADES = arrayOf(
        Grade("STANDARD", 8, 0, 0.5f, intArrayOf(60, 30, 9, 1, 0, 0, 0, 0, 0), "Common 60% · Uncommon 30% · Rare 9% · Epic 1%"),
        Grade("FINE", 20, 2, 1.0f, intArrayOf(0, 40, 40, 17, 3, 0, 0, 0, 0), "Uncommon 40% · Rare 40% · Epic 17% · Legendary 3%"),
        Grade("MASTERWORK", 45, 8, 2.0f, intArrayOf(0, 0, 30, 45, 25, 0, 0, 0, 0), "Rare 30% · Epic 45% · Legendary 25%"),
        Grade("MYTHIC", 90, 18, 4.0f, intArrayOf(0, 0, 0, 20, 55, 25, 0, 0, 0), "Epic 20% · Legendary 55% · Mythic 25%"),
        Grade("SUPER RARE", 160, 35, 8.0f, intArrayOf(0, 0, 0, 0, 35, 45, 20, 0, 0), "Legendary 35% · Mythic 45% · Super Rare 20%"),
        Grade("MEGA RARE", 280, 60, 16.0f, intArrayOf(0, 0, 0, 0, 0, 35, 45, 20, 0), "Mythic 35% · Super Rare 45% · Mega Rare 20%"),
        Grade("GOD", 500, 110, 32.0f, intArrayOf(0, 0, 0, 0, 0, 0, 30, 45, 25), "Super Rare 30% · Mega Rare 45% · God 25%")
    )

    /** Dust by rarity 2/4/7/12/20/35/55/85/140 (Common..God), +1 per 2 forge
     *  levels, +1 per affix, +2 per enchantment, +4 for a named-set piece.
     *  Essence only from Rare+ (rarity - 1) plus +1 per 5 forge levels. */
    fun salvageYield(rarity: Int, forgeLevel: Int, affixes: Int, enchants: Int, isSet: Boolean): Yield {
        val r = rarity.coerceIn(0, GearLootRules.MAX_RARITY)
        val dust = intArrayOf(2, 4, 7, 12, 20, 35, 55, 85, 140)[r] + forgeLevel.coerceAtLeast(0) / 2 +
            affixes.coerceAtLeast(0) + enchants.coerceAtLeast(0) * 2 + if (isSet) 4 else 0
        val essence = (if (r >= 2) r - 1 else 0) + forgeLevel.coerceAtLeast(0) / 5
        return Yield(dust, essence)
    }

    /** v10.29: flat grade fee + a small item-price share. Was pure
     *  price x coinMult (to x32), so a God craft cost 1,920c on a
     *  60c weapon but 30,400c on 950c plate for identical odds.
     *  Now God = 2,600 + 3x price (dagger 2,675c, plate 5,450c);
     *  Standard = 40 + 0.4x price. Dust/Essence unchanged. */
    val COIN_FEE = intArrayOf(40, 90, 180, 350, 650, 1100, 2600)
    val COIN_SHARE = floatArrayOf(0.4f, 0.6f, 0.75f, 1f, 1.5f, 2f, 3f)
    fun coinCost(grade: Int, price: Int): Int {
        val g = grade.coerceIn(0, GRADES.lastIndex)
        return COIN_FEE[g] + Math.round(price.coerceAtLeast(0) * COIN_SHARE[g])
    }

    fun rollRarity(grade: Int, rnd: Random): Int {
        var x = rnd.nextInt(100)
        val odds = GRADES[grade.coerceIn(0, GRADES.lastIndex)].odds
        for (i in odds.indices) { x -= odds[i]; if (x < 0) return i }
        return 0
    }
}
