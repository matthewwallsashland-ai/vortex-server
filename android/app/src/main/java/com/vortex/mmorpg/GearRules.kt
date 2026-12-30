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
 *  - Enchant slots come from rarity alone (v10.22): Common 1,
 *    Uncommon 2, Rare 3, Epic 4, Legendary 5, Mythic 6,
 *    Super Rare 7, Mega Rare 8, God 9. Forge level adds none.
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
    const val MAX_SLOTS = 9   // v10.22: God rarity, the most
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

    /** v10.22: enchant slots by rarity alone (Common .. God); forge level adds none. */
    val RARITY_SLOTS = intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9)
    fun slots(rarity: Int): Int = RARITY_SLOTS[rarity.coerceIn(0, RARITY_SLOTS.lastIndex)]

    /** Blacksmith price to raise an item from (toLevel - 1) to toLevel.
     *  v10.29 rebalance: base = 12 + price / 40, rounded to 5;
     *  cost = base x n x rarity mult. Was base x n(n+1)/2 with a
     *  rarity mult to x20, so +10 on a God plate totalled ~242,000c
     *  while +10 on a Common dagger totalled 3,300c. Now +0..+10
     *  totals base x 55 x mult: Common spellblade (330c) 1,100c,
     *  God spellblade 6,600c, Common plate (750c) 1,650c,
     *  God plate 9,900c. */
    val RARITY_PRICE_MULT = floatArrayOf(1f, 1f, 1.25f, 1.5f, 2f, 2.75f, 3.5f, 4.5f, 6f)

    fun upgradeCost(price: Int, toLevel: Int, rarity: Int = 0): Int {
        val n = toLevel.coerceIn(1, HARD_MAX).toLong()
        val base = ((12 + max(0, price) / 40 + 2) / 5) * 5
        val mult = RARITY_PRICE_MULT[rarity.coerceIn(0, RARITY_PRICE_MULT.lastIndex)]
        return Math.round(base * n * mult).coerceAtMost(Int.MAX_VALUE)
    }

    /** Total coins from +0 to +lv. */
    fun totalCost(price: Int, lv: Int): Int = (1..clampLevel(lv)).sumOf { upgradeCost(price, it).toLong() }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    /** The level a dropped item rolls: about half the hero's level
     *  (Lv1 -> +0, Lv10 -> +5, Lv20 -> +10), give or take one. roll is -1, 0 or 1. */
    fun dropLevel(heroLevel: Int, roll: Int): Int = (heroLevel / 2 + roll).coerceIn(0, maxLevel(heroLevel))

    /** Coins for a dropped item you don't need (you already own it at that level or higher). */
    fun salvageValue(price: Int, lv: Int): Int = max(2, price / 4 + 5 * clampLevel(lv))
}
