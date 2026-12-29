package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/** v7.54 gear levels. Every weapon, armor piece and shield you own
 *  has an upgrade level from +0 to +10 (saved per item in
 *  "gear_levels"; an old save starts everything at +0).
 *  - Weapons: +5% damage per level (v8.40, was +10%) on every weapon hit
 *    (rounded up, so even a 1-2 damage hit gains), +10 doubles it.
 *  - Armor block per level moved to ArmorRules in v7.56 (it is now
 *    split across the six armor slots and the shield).
 *  - Enchant slots: 1 at +0, one more at +3, +6 and +9, plus a
 *    rarity bonus (v10.21: Rare/Epic +1, Legendary/Mythic +2,
 *    Super Rare/Mega Rare +3, God +4; max 8).
 *  - The Blacksmith's price for the next level grows with the
 *    level and the item's shop price.
 *  - Monsters sometimes drop a leveled piece of gear.
 *  Pure rules (no Android), so they can be tested on a PC. */
object GearRules {
    /** The Smith's max up to hero Lv20 (v7.60: then +1 per 2 hero levels). */
    const val MAX_LEVEL = 10
    /** Math safety only. */
    const val HARD_MAX = 5000
    const val WEAPON_PCT_PER_LEVEL = 5   // v8.40: was 10
    const val MAX_SLOTS = 8   // v10.21: 4 from +level, up to 4 more from rarity
    /** Chance per kill that a monster drops a piece of gear (3%). */
    const val DROP_CHANCE = 0.03f
    const val GROUND_LIFE = 60f
    const val GROUND_MAX = 6
    const val PICKUP_RADIUS = 60f

    fun clampLevel(lv: Int) = lv.coerceIn(0, HARD_MAX)

    /** v7.60: the Smith's max for a hero level: +10 to Lv20, then 10 + (level - 20) / 2. */
    fun maxLevel(heroLevel: Int): Int = (MAX_LEVEL + max(0, heroLevel - 20) / 2).coerceIn(MAX_LEVEL, HARD_MAX)

    /** Extra damage a +lv weapon adds to a hit of dmg (rounded up). */
    fun weaponBonus(dmg: Int, lv: Int): Int {
        val l = clampLevel(lv)
        if (l <= 0 || dmg <= 0) return 0
        return ((dmg.toLong() * l * WEAPON_PCT_PER_LEVEL + 99) / 100).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

    /** A hit of dmg with a +lv weapon. */
    fun weaponDamage(dmg: Int, lv: Int): Int = dmg + weaponBonus(dmg, lv)

    /** v10.21: bonus enchant slots by rarity (Common .. God). */
    val RARITY_SLOT_BONUS = intArrayOf(0, 0, 1, 1, 2, 2, 3, 3, 4)
    fun raritySlotBonus(rarity: Int) = RARITY_SLOT_BONUS[rarity.coerceIn(0, RARITY_SLOT_BONUS.lastIndex)]

    /** Enchant slots: 1, then +1 at +3, +6 and +9, plus the rarity bonus. */
    fun slots(lv: Int, rarity: Int = 0): Int =
        min(MAX_SLOTS, 1 + clampLevel(lv) / 3 + raritySlotBonus(rarity))

    /** Blacksmith price to raise an item from (toLevel - 1) to toLevel.
     *  base = 15 + price / 25, rounded to 5; cost = base x n(n+1)/2.
     *  A Dagger: 15, 45, 90 ... 825 for +10 (3,300 in all).
     *  Plate (750c): 45, 135 ... 2,475 for +10 (9,900 in all). */
    /** v10.20: Blacksmith prices scale with rarity too — raising a God piece
     *  costs 20x raising a Common one (Mythic 5x, Super Rare 8x, Mega 12x). */
    val RARITY_PRICE_MULT = floatArrayOf(1f, 1f, 1.5f, 2f, 3f, 5f, 8f, 12f, 20f)

    fun upgradeCost(price: Int, toLevel: Int, rarity: Int = 0): Int {
        val n = toLevel.coerceIn(1, HARD_MAX).toLong()
        val base = ((15 + max(0, price) / 25 + 2) / 5) * 5
        val mult = RARITY_PRICE_MULT[rarity.coerceIn(0, RARITY_PRICE_MULT.lastIndex)]
        return Math.round(base * n * (n + 1) / 2 * mult).coerceAtMost(Int.MAX_VALUE)
    }

    /** Total coins from +0 to +lv. */
    fun totalCost(price: Int, lv: Int): Int = (1..clampLevel(lv)).sumOf { upgradeCost(price, it).toLong() }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    /** The level a dropped item rolls: about half the hero's level
     *  (Lv1 -> +0, Lv10 -> +5, Lv20 -> +10), give or take one. roll is -1, 0 or 1. */
    fun dropLevel(heroLevel: Int, roll: Int): Int = (heroLevel / 2 + roll).coerceIn(0, maxLevel(heroLevel))

    /** Coins for a dropped item you don't need (you already own it at that level or higher). */
    fun salvageValue(price: Int, lv: Int): Int = max(2, price / 4 + 5 * clampLevel(lv))
}
