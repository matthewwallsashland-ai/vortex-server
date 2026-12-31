package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * v7.69 Rune Forge, Runewords, the new rune kinds (ARMOR, ELEMENT, CLASS), the
 * Mythic tier and the extra rune slots. Everything here is plain numbers so it can be
 * tested off the phone; GameView turns real runes into [Load]s and applies [Totals].
 *
 * Rune kinds by index (RuneKind order, append-only):
 *   0 SPELL 1 SKILL 2 COMBO 3 WEAPON 4 ARMOR 5 ELEMENT 6 CLASS
 * Tiers by index (RuneTier order): 0 Common .. 4 Legendary, 5 Mythic,
 * 6 Super Rare, 7 Mega Rare, 8 God (v10.31: the fusion chain above Mythic).
 */
object RuneForgeRules {
    private fun rgb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    // ---- slot categories ----
    const val CAT_NONE = -1   // v9.39: token-only slot (armor-piece runes): counts for runewords, never for totals
    const val CAT_SPELL = 0
    const val CAT_SKILL = 1
    const val CAT_WEAPON = 2
    const val CAT_ARMOR = 3
    const val CAT_ELEMENT = 4
    const val CAT_CLASS = 5

    const val K_SPELL = 0; const val K_SKILL = 1; const val K_COMBO = 2; const val K_WEAPON = 3
    const val K_ARMOR = 4; const val K_ELEMENT = 5; const val K_CLASS = 6
    const val N_KINDS = 7

    /** Drop weights in RuneKind order (percent): the four old kinds keep their shares
     *  relative to each other (30/30/20/20 became 24/24/16/14); new kinds are rarer. */
    val KIND_WEIGHTS = intArrayOf(24, 24, 16, 14, 9, 8, 5)

    // ARMOR slots: defense and HP.
    const val A_GUARD = 0; const val A_VITALITY = 1; const val A_WARDING = 2; const val A_EVASION = 3
    val ARMOR_STATS = arrayOf("Guard", "Vitality", "Warding", "Evasion")
    val ARMOR_DESC = arrayOf("+1 AC per 3 points", "+0.6% max HP a point", "-0.4% damage taken a point", "+0.5% dodge a point")
    // ELEMENT slots: extra damage of that element on weapon hits.
    const val E_FIRE = 0; const val E_FROST = 1; const val E_POISON = 2; const val E_LIGHTNING = 3; const val E_HOLY = 4; const val E_SHADOW = 5
    val ELEMENTS = arrayOf("Fire", "Frost", "Poison", "Lightning", "Holy", "Shadow")
    val ELEMENT_COLORS = intArrayOf(rgb(0xFF, 0x6A, 0x2A), rgb(0x8F, 0xD8, 0xFF), rgb(0x77, 0xEE, 0x33), rgb(0xFF, 0xF0, 0x66), rgb(0xFF, 0xF2, 0xB0), rgb(0x9A, 0x55, 0xDD))
    /** Weapon damage added per element point, per mille (0.5%). */
    const val ELEM_PM_PER_PT = 5
    /** Frost: chance per point to slow the monster for FROST_SLOW_T (per mille). */
    const val FROST_SLOW_PM_PER_PT = 20
    const val FROST_SLOW_T = 1.5f
    /** Holy: its share counts double against the undead. Shadow: heals this share of its damage (per mille). */
    const val SHADOW_HEAL_PM = 150
    // CLASS slots: boost your class bonus (v8.07: whatever class the rune names).
    const val C_MIGHT = 0; const val C_VIGOR = 1; const val C_FOCUS = 2
    val CLASS_STATS = arrayOf("Might", "Vigor", "Focus")
    val CLASS_DESC = arrayOf("+0.6% damage a point", "+0.8% max HP a point", "+1 Magic and +2.5% Magic regen a point")
    val CLASSES = arrayOf("WARRIOR", "ROGUE", "MAGE", "CLERIC", "NECROMANCER", "APPRENTICE", "PALADIN", "DRUID", "RANGER", "MONK", "BARD", "BERSERKER")

    fun poolSize(cat: Int): Int = when (cat) { CAT_ARMOR -> ARMOR_STATS.size; CAT_ELEMENT -> ELEMENTS.size; CAT_CLASS -> CLASS_STATS.size; else -> 0 }
    fun statName(cat: Int, ord: Int): String = when (cat) {
        CAT_ARMOR -> ARMOR_STATS.getOrElse(ord) { "?" }
        CAT_ELEMENT -> ELEMENTS.getOrElse(ord) { "?" }
        CAT_CLASS -> CLASS_STATS.getOrElse(ord) { "?" }
        else -> "?"
    }
    fun statDesc(cat: Int, ord: Int): String = when (cat) {
        CAT_ARMOR -> ARMOR_DESC.getOrElse(ord) { "" }
        CAT_ELEMENT -> "+0.5% weapon damage a point" + when (ord) { E_FROST -> ", may slow"; E_HOLY -> ", x2 vs undead"; E_SHADOW -> ", heals a little"; else -> "" }
        CAT_CLASS -> CLASS_DESC.getOrElse(ord) { "" }
        else -> ""
    }

    // ---- tiers ----
    const val T_COMMON = 0; const val T_LEGENDARY = 4; const val T_MYTHIC = 5
    const val T_SUPER = 6; const val T_MEGA = 7; const val T_GOD = 8   // v10.31
    val TIER_MIN = intArrayOf(1, 3, 5, 8, 11)
    const val MAX_SLOTS = 3
    /** v7.70: the highest bonus a dropped or fused slot can have (was 5). Mythic slots go 2 higher. */
    const val MAX_BONUS = 10
    const val MYTHIC_MAX_BONUS = 12
    /** v7.70: the forge's "+1" never takes a slot past this, on any rune. Better slots have to be found. */
    const val FORGE_MAX = 5
    /** v10.31: [rank] is the fused rank above Mythic (1 Super Rare, 2 Mega Rare,
     *  3 God); any 6-slot rune is a God rune, as it has been named since v10.02. */
    fun tierOf(total: Int, mythic: Boolean, rank: Int = 0, slots: Int = 0): Int = when {
        slots >= 6 || rank >= 3 -> T_GOD
        rank == 2 -> T_MEGA
        rank == 1 -> T_SUPER
        mythic -> T_MYTHIC
        else -> TIER_MIN.indices.last { total >= TIER_MIN[it] || it == 0 }
    }
    /** v7.70: +1 per 4 levels up to +5 at Lv16 (as before), then +1 per 8 levels: +6 Lv24, +7 Lv32, +8 Lv40, +9 Lv48, +10 Lv56.
     *  v10.02: this only gates forging UP TO +5; past +5 the forge has no limit (see raiseCost). */
    fun baseMaxBonus(level: Int): Int = if (level < 16) (1 + level / 4).coerceAtLeast(1) else min(MAX_BONUS, 5 + (level - 16) / 8)
    /** The highest bonus a slot can have by rolling (drops, fusion, Mythics): Mythic slots go 2 higher, to +12. */
    fun maxBonus(level: Int, mythic: Boolean) = if (mythic) min(MYTHIC_MAX_BONUS, baseMaxBonus(level) + 2) else baseMaxBonus(level)
    /** How far the forge's "+1" may raise a slot at this level on the way to +5.
     *  v10.02: a slot already at +5 or higher can always be forged further — no limit. */
    fun forgeMax(level: Int, mythic: Boolean) = min(FORGE_MAX, maxBonus(level, mythic))
    /** v10.02: can this slot be forged +1? Up to +5 needs the hero-level limit; past +5, always. */
    fun canForgeRaise(level: Int, mythic: Boolean, bonus: Int) = bonus >= FORGE_MAX || bonus < forgeMax(level, mythic)
    /** Bonus points above +5 on a rune (they raise its sell price and salvage dust). */
    fun overFive(bonuses: List<Int>) = bonuses.sumOf { max(0, it - FORGE_MAX) }
    const val SELL_PER_OVER = 40
    const val SELL_PER_OVER_MYTHIC = 60
    const val DUST_PER_OVER = 4
    val SELL_BASE = intArrayOf(10, 25, 60, 150, 400, 1200, 2000, 3000, 4500)   // v10.31: Super/Mega/God
    /** v10.07: slot-count value floor. Tier comes from total bonus, so a
     *  4/5-slot golden rune (or a 6-slot God rune) can total as low as
     *  Rare and used to sell/salvage/sort like one. Golden runes are
     *  worth at least Legendary, and a 6-slot rune is a God rune
     *  (v10.31) whatever its total. This floors value and sorting
     *  only — the rune's real tier still drives fusing and
     *  forge/reroll costs. */
    fun slotValueTier(slots: Int): Int = when {
        slots >= 6 -> T_GOD
        slots >= 4 -> T_LEGENDARY
        else -> T_COMMON
    }
    fun valueTier(tier: Int, slots: Int): Int = max(tier.coerceIn(0, T_GOD), slotValueTier(slots))
    /** v10.07: rarity sort rank (x10): tier, floored by slot count —
     *  4 slots sort with Legendaries, 5 slots between Legendary and
     *  Mythic, a 6-slot God rune above Mythic. */
    fun sortRank(tier: Int, slots: Int): Int = max(tier.coerceIn(0, T_GOD) * 10, when {
        slots >= 6 -> 80
        slots == 5 -> 45
        slots == 4 -> 40
        else -> 0
    })
    fun sellPrice(tier: Int, over: Int, slots: Int = 0): Int {
        val vt = valueTier(tier, slots)
        return SELL_BASE[vt] + over * (if (vt >= T_MYTHIC) SELL_PER_OVER_MYTHIC else SELL_PER_OVER)
    }
    /** v10.25: grinding a rune down pays for rarity AND points: the tier base,
     *  plus every bonus point on the rune at a per-point rate that climbs with
     *  rarity (Common 1, Uncommon 2, Rare 4, Epic 7, Legendary 12, Mythic 20),
     *  plus DUST_PER_OVER for each point past +5. The golden/God slot floor
     *  (valueTier) sets the rate, so a 4-slot golden grinds at Legendary rates
     *  and a 6-slot God rune at Mythic rates whatever its total. Examples:
     *  Common +1 = 3, Rare +5 = 32, Epic +8 = 86, Legendary +11 = 207,
     *  Mythic +30 (three +10s) = 860. Fusing low runes before salvaging
     *  pays a little more than salvaging them raw (3 Common +1s grind to
     *  9, fused into an Uncommon they grind to 11-13) — that is the grind
     *  working as intended and it still consumes the runes. The one
     *  hazard is a forged point that crosses a tier: the base jumps and
     *  every point reprices at the higher rate (Epic +10 = 100 dust,
     *  Legendary +11 = 207), which used to cost as little as 24 dust to
     *  forge — a dust printer. [raiseCostFor] closes it by charging at
     *  least the salvage increase + 1 for such a point. */
    fun salvageDust(tier: Int, total: Int, over: Int, slots: Int = 0): Int {
        val vt = valueTier(tier, slots)
        return salvage(vt) + total.coerceAtLeast(0) * DUST_PER_POINT[vt] + over.coerceAtLeast(0) * DUST_PER_OVER
    }
    /** Weapon runes: +hit counts in full, but damage counts in full only to +10 (the old top) and half above (a +20 stack is +15 damage). */
    const val WEAPON_DMG_FULL = 10
    fun weaponDmg(b: Int) = if (b <= WEAPON_DMG_FULL) b else WEAPON_DMG_FULL + (b - WEAPON_DMG_FULL) / 2

    // ---- v7.71 rune power: runes give less at high hero levels ----
    /** 100% up to Lv19; from Lv20 it drops POWER_STEP_PM every POWER_STEP_LEVELS hero levels (Lv20, 22, 24...) to POWER_FLOOR_PM. */
    const val POWER_FULL = 1000
    const val POWER_START = 20
    const val POWER_STEP_LEVELS = 2
    const val POWER_STEP_PM = 20
    const val POWER_FLOOR_PM = 600
    fun powerPmFor(level: Int, start: Int, stepLevels: Int, stepPm: Int, floorPm: Int): Int =
        if (level < start) POWER_FULL else max(floorPm, POWER_FULL - ((level - start) / stepLevels + 1) * stepPm)
    /** Rune power in per mille (1000 = 100%) for a hero level. */
    fun powerPm(level: Int): Int = powerPmFor(level, POWER_START, POWER_STEP_LEVELS, POWER_STEP_PM, POWER_FLOOR_PM)
    /** A rune value at this power: rounded, and never to zero (a +1 stays +1). Negative values keep their sign. */
    fun scaled(v: Int, powerPm: Int): Int {
        if (v == 0 || powerPm >= POWER_FULL) return v
        val a = max(1, ((kotlin.math.abs(v).toLong() * powerPm + 500L) / 1000L).toInt())
        return if (v < 0) -a else a
    }

    // ---- the forge ----
    /** Rune Dust from salvaging a rune: base by tier, plus DUST_PER_POINT
     *  for every bonus point on the rune (v10.25, see salvageDust). */
    val DUST_SALVAGE = intArrayOf(2, 5, 12, 30, 75, 200, 450, 750, 1200)   // v10.31: Super/Mega/God
    val DUST_PER_POINT = intArrayOf(1, 2, 4, 7, 12, 20, 28, 36, 45)
    /** Rerolling one slot's ability, by tier. */
    val REROLL_COST = intArrayOf(3, 6, 12, 24, 48, 90, 140, 210, 320)   // v10.29; v10.31 Super/Mega/God
    /** Raising one slot by 1, in Rune Dust.
     *  Up to +5: 2 x the new bonus x (tier + 1).
     *  Past +5 there is still NO limit (v10.02), but v10.29 cuts the
     *  price hard — it was 100 x (tier + 1) to reach +6, DOUBLING
     *  every step (Legendary +10 = 8,000, +15 = 256,000 dust, when a
     *  Legendary rune salvages for ~207 and a Mythic for ~860).
     *  Now: 40 x (tier + 1) to reach +6, x1.5 every step after:
     *  Legendary +6 = 200, +7 = 300, +8 = 450, +9 = 675,
     *  +10 = 1,012, +11 = 1,518, +12 = 2,277, +15 = 7,683.
     *  Mythic is 6/5 of that (+6 = 240, +10 = 1,215, +15 = 9,222);
     *  Common is 1/5 (+6 = 40, +10 = 202, +15 = 1,537). */
    fun raiseCost(tier: Int, newBonus: Int): Long {
        if (newBonus <= FORGE_MAX) return 2L * newBonus * (tier.coerceIn(0, T_GOD) + 1)
        var cost = 40L * (tier.coerceIn(0, T_GOD) + 1)
        repeat(min(newBonus - FORGE_MAX - 1, 60)) { cost = cost * 3L / 2L }
        return cost
    }
    /** v10.25: what forging +1 onto one slot of a real rune costs. The
     *  plain [raiseCost], unless that point raises the rune's salvage
     *  value by more than the plain cost — which happens when the point
     *  crosses a tier (total 2/4/7/10 -> 3/5/8/11: the salvage base
     *  jumps and every point reprices at the higher per-point rate, e.g.
     *  Epic +10 salvages for 100 and Legendary +11 for 207, a +107 gain
     *  for a 24-dust forge) and on a 6-slot God rune still at a Rare
     *  total (Mythic salvage rate, Rare forge price: +20 gain for 18).
     *  Those points cost the salvage increase + 1 instead, so every
     *  forged point costs strictly more dust than grinding the rune
     *  afterwards can ever return for it — forge-then-grind always
     *  loses dust, one point or many. Points that do not cross (the
     *  great majority) keep their old price. */
    fun raiseCostFor(tier: Int, total: Int, over: Int, slots: Int, mythic: Boolean, slotBonus: Int, rank: Int = 0): Long {
        val plain = raiseCost(tier, slotBonus + 1)
        val before = salvageDust(tier, total, over, slots)
        val after = salvageDust(tierOf(total + 1, mythic, rank, slots), total + 1, over + if (slotBonus >= FORGE_MAX) 1 else 0, slots)
        return max(plain, (after - before + 1).toLong())
    }
    fun salvage(tier: Int) = DUST_SALVAGE[tier.coerceIn(0, T_GOD)]
    fun rerollCost(tier: Int) = REROLL_COST[tier.coerceIn(0, T_GOD)]
    const val DUST_MAX = 99_999_999   // v10.02: raised so past-+5 forging is not capped by the dust wallet

    /** Fusing three runes of one tier gives one of the next; three Legendaries roll
     *  [LEGENDARY_FUSE_MYTHIC] for a Mythic, and a miss gives a top Legendary
     *  back (total 13+ when the level allows).
     *  v10.31: the chain runs on past Mythic — 3 Mythic fuse into a Super Rare
     *  (4 slots), 3 Super Rare into a Mega Rare (5 slots), 3 Mega Rare into a
     *  God rune (6 slots), keeping a Mythic power from the inputs. God is the
     *  top tier and can't be fused.
     *  v10.32: the top chain is no longer guaranteed — each tier is rarer
     *  than the one below it (see [fuseUpChance]). A failed fusion still
     *  consumes the 3 inputs but gives 1 fresh rune of the same tier back,
     *  like a Legendary fusion that misses its Mythic roll.
     *  v10.33: Legendary -> Mythic raised 5% -> 95% so the whole ladder
     *  scales (95/80/65/50); at 5% that one step was far rarer than
     *  every step above it (~41 Legendaries per Mythic, ~2,925 per God
     *  via fusion alone, vs ~222 at 95%). */
    const val LEGENDARY_FUSE_MYTHIC = 0.95f
    /** v10.32: chance a fusion at/above Mythic climbs to the next tier,
     *  by input tier — Mythic 80%, Super Rare 65%, Mega Rare 50%.
     *  Below Mythic fusion stays guaranteed (Legendary keeps its separate
     *  Mythic roll, 95% since v10.33), so this returns 1 there. */
    fun fuseUpChance(tier: Int): Float = when (tier) {
        T_MYTHIC -> 0.80f
        T_SUPER -> 0.65f
        T_MEGA -> 0.50f
        else -> 1f
    }
    const val FUSE_COUNT = 3
    fun canFuseTier(tier: Int) = tier in T_COMMON..T_MEGA
    fun fuseTarget(tier: Int) = if (tier == T_LEGENDARY) T_LEGENDARY else min(tier + 1, T_GOD)
    /** Lowest hero level whose bonus limit can reach this tier with 3 slots.
     *  Mythic and above need no gate: owning three of the tier below is the gate,
     *  and their slot bonuses scale with level like a Mythic's. */
    fun fuseLevelNeeded(target: Int): Int {
        if (target > T_LEGENDARY) return 1
        var lv = 1
        while (lv < 200 && baseMaxBonus(lv) * MAX_SLOTS < TIER_MIN[target.coerceIn(0, T_LEGENDARY)]) lv++
        return lv
    }
    /** v10.31: slots on a fused rune of [target] tier at Mythic and above:
     *  Mythic 3, Super Rare 4, Mega Rare 5, God 6. */
    fun highTierSlots(target: Int) = (target - 2).coerceIn(MAX_SLOTS, 6)
    /** v10.31: a fused Super Rare / Mega Rare / God rune's slots: each near
     *  the top of the Mythic limit, like a Mythic's, with more of them. */
    fun highTierBonuses(target: Int, level: Int, rnd: Random = Random): IntArray {
        val m = maxBonus(level, true)
        return IntArray(highTierSlots(target)) { max(1, m - rnd.nextInt(3)) }
    }
    /** Slot bonuses for a fused rune of [target] tier, or null if the level's limit can't reach it. */
    fun fuseBonuses(target: Int, maxB: Int, rnd: Random = Random, topLegendary: Boolean = false): IntArray? {
        val t = target.coerceIn(0, T_LEGENDARY)
        var lo = TIER_MIN[t]
        val limit = maxB
        val maxB = min(limit, FORGE_MAX)   // the base roll stays within +5; Legendary fusions may break through below
        val hiTier = if (t < T_LEGENDARY) TIER_MIN[t + 1] - 1 else MAX_SLOTS * FORGE_MAX
        if (topLegendary && t == T_LEGENDARY && MAX_SLOTS * maxB >= 13) lo = 13
        val counts = (1..MAX_SLOTS).filter { n -> n * maxB >= lo && n <= min(hiTier, MAX_SLOTS * FORGE_MAX) }
        if (counts.isEmpty()) return null
        val n = counts[rnd.nextInt(counts.size)]
        val hi = min(hiTier, n * maxB)
        if (hi < lo || n > hi) return null
        repeat(400) {
            val b = IntArray(n) { 1 + rnd.nextInt(maxB) }
            val s = b.sum()
            if (s in lo..hi) return breakThrough(b, limit, t, rnd)
        }
        // Fallback: fill evenly up to lo.
        val b = IntArray(n) { 1 }
        var need = lo - n
        var i = 0
        while (need > 0) { if (b[i] < maxB) { b[i]++; need-- }; i = (i + 1) % n }
        return breakThrough(b, limit, t, rnd)
    }
    /** v7.70: a Legendary fusion may push a slot that rolled +5 past it (15% each, one more +1 half the time, up to the level's limit). The tier only holds or rises. */
    const val BREAK_CHANCE = 0.15
    fun breakThrough(b: IntArray, limit: Int, target: Int, rnd: Random): IntArray {
        if (target != T_LEGENDARY || limit <= FORGE_MAX) return b
        for (i in b.indices) if (b[i] >= FORGE_MAX && rnd.nextDouble() < BREAK_CHANCE) {
            var v = FORGE_MAX + 1
            while (v < limit && rnd.nextBoolean()) v++
            b[i] = v
        }
        return b
    }
    /** A Mythic's three slots: each near the top of the Mythic limit. */
    fun mythicBonuses(level: Int, rnd: Random = Random): IntArray {
        val m = maxBonus(level, true)
        return IntArray(MAX_SLOTS) { max(1, m - rnd.nextInt(3)) }
    }

    // ---- Mythic ----
    /** Boss kills only, once per kill. */
    const val MYTHIC_BOSS_CHANCE = 0.06f
    const val MY_LIFESTEAL = 0; const val MY_ECHO = 1; const val MY_THORNS = 2; const val MY_SAVAGE = 3; const val MY_SWIFT = 4; const val MY_AEGIS = 5
    val MYTHIC_NAMES = arrayOf("Lifesteal", "Echo", "Thorns", "Savage", "Swiftness", "Aegis")
    val MYTHIC_DESC = arrayOf(
        "weapon hits heal 1% of their damage",
        "10% chance a spell is free and ready again (double-cast)",
        "melee attackers take 25% of the damage they deal",
        "critical hits deal +50% damage",
        "+10% attack speed and +4% move speed",
        "-5% damage taken")
    val MYTHIC_COLOR = rgb(0xFF, 0x2E, 0x7A)
    const val MYTHIC_SELL = 1200

    // ---- equip slots ----
    /** Slots by index: 0..6 one per kind; 7 a second Combo slot (Lv25); 8 a second Spell-or-Skill slot (Lv50). */
    const val SLOT_COMBO2 = 7
    const val SLOT_FLEX = 8
    const val N_SLOTS = 9
    const val COMBO2_LEVEL = 25
    const val FLEX_LEVEL = 50
    fun slotUnlock(slot: Int) = when (slot) { SLOT_COMBO2 -> COMBO2_LEVEL; SLOT_FLEX -> FLEX_LEVEL; else -> 1 }
    fun slotAccepts(slot: Int, kind: Int) = when (slot) {
        SLOT_COMBO2 -> kind == K_COMBO
        SLOT_FLEX -> kind == K_SPELL || kind == K_SKILL
        in 0 until N_KINDS -> slot == kind
        else -> false
    }
    /** All rune bonuses on one ability (or weapon) add up to at most this: two old slots could give
     *  +10; a Mythic can push it to +12, and the extra slots never stack past it. */
    const val ABILITY_CAP = 20
    const val BAG_MAX = 100   // v10.17: back to 100

    // ---- totals ----
    // Extra effect codes beyond the KitRules B_ stats.
    const val X_HPPM = 100
    const val X_CRIT = 101
    const val X_CHAIN = 102
    const val X_ECHO = 103
    const val X_REFLECT = 104
    const val X_ELEM = 105
    const val CHAIN_CAP = 350
    const val ECHO_CAP = 150
    const val CRIT_CAP = 800
    const val REFLECT_CAP = 400
    const val HP_CAP = 300
    const val CHAIN_SHARE = 0.5f
    const val CHAIN_RANGE = 280f

    class Slot(val cat: Int, val ord: Int, val bonus: Int, val token: String)
    /** One equipped rune: its kind, slots, Mythic effect (-1 none) and whether a CLASS rune names your class. */
    class Load(val kind: Int, val slots: List<Slot>, val mythic: Int = -1, val clsOk: Boolean = true)

    class Totals {
        val stats = IntArray(KitRules.N_B)
        var hpPm = 0
        var critPm = 0
        var chainPm = 0
        var echoPm = 0
        var reflectPm = 0
        val elemPm = IntArray(6)
        val words = ArrayList<Runeword>()
        val elemTotalPm get() = elemPm.sum()
    }

    class Runeword(val id: String, val name: String, val cls: String, val req: List<String>, val hint: String, val effect: String, val fx: List<Pair<Int, Int>>)

    /** Tokens: S:SPELL, K:SKILL, W:WEAPON (enum names), A:/E:/P: stat names upper-case, C:ANY a working class rune. */
    val WORDS: List<Runeword> = listOf(
        Runeword("TEMPEST", "Tempest", "Shardcaster", listOf("S:FIREBALL", "S:FROST_NOVA", "S:CHAIN_LIGHTNING"),
            "Fire, ice and storm, worn together.", "spells have a 25% chance to chain to a second monster for half damage", listOf(X_CHAIN to 250)),
        Runeword("WARLORD", "Warlord", "Hullguard", listOf("K:WHIRLWIND", "K:CLEAVE", "A:GUARD"),
            "Two great sweeps behind a guarded heart.", "+5% damage, -3% damage taken", listOf(KitRules.B_DMG to 50, KitRules.B_CUT to 30)),
        Runeword("NIGHTBLADE", "Nightblade", "Shardrunner", listOf("K:BACKSTAB", "K:SHADOW_STEP", "W:DAGGER"),
            "Step through shadow, strike the back, with the smallest blade.", "critical hits +40% damage, +3% dodge", listOf(X_CRIT to 400, KitRules.B_DODGE to 30)),
        Runeword("GRAVECALLER", "Gravecaller", "Hollowcaller", listOf("S:BONE_SPEAR", "S:DEATH_COIL", "E:SHADOW"),
            "Bone and coil, steeped in shadow.", "+8% spell damage, weapon hits heal 1.5%", listOf(KitRules.B_SPELL to 80, KitRules.B_LEECH to 15)),
        Runeword("SANCTUM", "Sanctum", "Lanternbearer", listOf("S:HOLY_SMITE", "S:RENEW", "E:HOLY"),
            "Smite and renew under holy light.", "+15% healing, +12% damage to undead", listOf(KitRules.B_HEAL to 150, KitRules.B_UNDEAD to 120)),
        Runeword("CRUSADE", "Crusade", "Oathkeeper", listOf("K:CRUSADER_STRIKE", "K:DIVINE_STORM", "E:HOLY"),
            "A holy strike and a holy storm, blessed.", "+6% damage, +10% healing", listOf(KitRules.B_DMG to 60, KitRules.B_HEAL to 100)),
        Runeword("WILDHEART", "Wildheart", "Thornwarden", listOf("K:BEAR_FORM", "K:WOLF_FORM", "S:REJUVENATION"),
            "Bear, wolf, and the green that mends them.", "+6% max HP, +10% healing", listOf(X_HPPM to 60, KitRules.B_HEAL to 100)),
        Runeword("HUNTERS_CREED", "Hunter's Creed", "Scarstrider", listOf("K:AIMED_SHOT", "K:MULTI_SHOT", "K:HUNTERS_MARK"),
            "Aim one, loose many, mark the prey.", "+12% ranged weapon damage", listOf(KitRules.B_RANGED to 120)),
        Runeword("IRON_FIST", "Iron Fist", "Glassfist", listOf("K:JAB", "K:TIGER_PALM", "K:FLYING_KICK"),
            "Jab, palm and the flying kick.", "+8% attack speed, +3% dodge", listOf(KitRules.B_ATKSPD to 80, KitRules.B_DODGE to 30)),
        Runeword("GRAND_CHORUS", "Grand Chorus", "Dirgesinger", listOf("S:SONG_OF_VALOR", "S:SONG_OF_SWIFTNESS", "S:DISSONANCE"),
            "Valor, swiftness and a jarring note.", "songs +15% stronger, +6% spell damage", listOf(KitRules.B_SONG to 150, KitRules.B_SPELL to 60)),
        Runeword("BLOODBATH", "Bloodbath", "Bloodbound", listOf("K:BLOODTHIRST", "K:RAMPAGE", "E:FIRE"),
            "Thirst, rampage and fire in the blood.", "+5% damage, weapon hits heal 1%", listOf(KitRules.B_DMG to 50, KitRules.B_LEECH to 10)),
        Runeword("ELEMENTAL_LORD", "Elemental Lord", "Any", listOf("E:FIRE", "E:FROST", "E:LIGHTNING"),
            "Three elements on your blade.", "element damage +50%", listOf(X_ELEM to 500)),
        Runeword("JUGGERNAUT", "Juggernaut", "Any", listOf("A:GUARD", "A:VITALITY", "A:WARDING"),
            "Guard, vitality and warding as one.", "+3% max HP, -2% damage taken", listOf(X_HPPM to 30, KitRules.B_CUT to 20)),
        Runeword("ARCANIST", "Arcanist", "Shardling", listOf("S:MAGIC_MISSILE", "S:ARCANE_FLOW", "C:ANY"),
            "The first spell, the flow, and a rune of your calling.", "6% chance a spell is free and ready again, +3 Magic", listOf(X_ECHO to 60, KitRules.B_MAGIC to 3)),
        // v9.44 — runewords for the v9.43 spells and skills (all 24 covered, three to a word).
        Runeword("RIFTCALLER", "Riftcaller", "Any", listOf("S:VOID_RIFT", "S:TIME_FRACTURE", "K:VOID_STEP_STRIKE"),
            "Rift, fracture and the step between.", "+8% spell damage, +3% dodge", listOf(KitRules.B_SPELL to 80, KitRules.B_DODGE to 30)),
        Runeword("SHARDFALL", "Shardfall", "Any", listOf("S:SHARD_STORM", "S:GLASS_SHATTER", "K:ARROW_RAIN"),
            "Shards, glass and arrows, all falling.", "+6% damage, +8% ranged weapon damage", listOf(KitRules.B_DMG to 60, KitRules.B_RANGED to 80)),
        Runeword("HOLLOW_CROWN", "Hollow Crown", "Any", listOf("S:HOLLOW_GRASP", "S:BLOOD_NOVA", "K:SOUL_CLEAVE"),
            "The King's grasp, your blood, their souls.", "weapon hits heal 1.5%, +5% damage", listOf(KitRules.B_LEECH to 15, KitRules.B_DMG to 50)),
        Runeword("STAR_OATH", "Star Oath", "Any", listOf("S:STARFALL", "S:OATHBREAKER", "K:AEGIS_CHARGE"),
            "Stars fall on oathbreakers behind the aegis.", "+12% damage to undead, -3% damage taken", listOf(KitRules.B_UNDEAD to 120, KitRules.B_CUT to 30)),
        Runeword("PHOENIX_THORN", "Phoenix Thorn", "Any", listOf("S:PHOENIX_REBIRTH", "S:THORN_MAZE", "K:CRIMSON_RUSH"),
            "Burn, root, and rush back crimson.", "+15% healing, +3% max HP", listOf(KitRules.B_HEAL to 150, X_HPPM to 30)),
        Runeword("FROST_CROWN", "Frost Crown", "Any", listOf("S:GLACIER_PRISON", "S:STORM_CROWN", "K:STORM_DANCE"),
            "A prison of ice under a crown of storm.", "spells have a 15% chance to chain to a second monster for half damage", listOf(X_CHAIN to 150)),
        Runeword("TITAN_WALL", "Titan Wall", "Any", listOf("K:TITAN_LEAP", "K:EARTHSHATTER", "K:PHALANX_WALL"),
            "Leap like a titan, shatter earth, become the wall.", "+6% max HP, -3% damage taken", listOf(X_HPPM to 60, KitRules.B_CUT to 30)),
        Runeword("VIPER_HUNT", "Viper Hunt", "Any", listOf("K:SHADOW_EXECUTION", "K:VIPER_DANCE", "K:HUNTERS_VOLLEY"),
            "Execute from shadow, dance with vipers, loose the volley.", "critical hits +30% damage, +6% attack speed", listOf(X_CRIT to 300, KitRules.B_ATKSPD to 60)),
        // v9.45 — twelve more runewords from tokens no word used yet.
        Runeword("ASHFALL", "Ashfall", "Any", listOf("S:METEOR", "S:EARTHQUAKE", "K:GROUND_SLAM"),
            "Fire from the sky, earth split, ground slammed.", "+8% spell damage, melee attackers take 3 damage", listOf(KitRules.B_SPELL to 80, KitRules.B_THORNS to 3)),
        Runeword("WINTERS_GRASP", "Winter's Grasp", "Any", listOf("S:BLIZZARD", "S:ICE_LANCE", "A:EVASION"),
            "Blizzard and lance, and feet that never slip.", "+6% spell damage, +3% dodge", listOf(KitRules.B_SPELL to 60, KitRules.B_DODGE to 30)),
        Runeword("PLAGUEBRINGER", "Plaguebringer", "Any", listOf("S:PLAGUE", "S:POISON_CLOUD", "E:POISON"),
            "Plague, cloud and venom on the blade.", "+8% spell damage, weapon hits heal 1%", listOf(KitRules.B_SPELL to 80, KitRules.B_LEECH to 10)),
        Runeword("GRAVE_TITHE", "Grave Tithe", "Hollowcaller", listOf("S:SOUL_HARVEST", "S:CORPSE_EXPLOSION", "S:SUMMON_SKELETONS"),
            "Harvest the soul, burst the corpse, raise the bones.", "companions +15% damage and HP, +5% spell damage", listOf(KitRules.B_PET to 150, KitRules.B_SPELL to 50)),
        Runeword("DAWNBREAKER", "Dawnbreaker", "Any", listOf("S:SUNBEAM", "S:HOLY_NOVA", "K:SMITE"),
            "Sunbeam, nova and the smiting blow.", "+10% damage to undead, +10% healing", listOf(KitRules.B_UNDEAD to 100, KitRules.B_HEAL to 100)),
        Runeword("THORNWARD", "Thornward", "Thornwarden", listOf("S:THORNS", "S:ENTANGLING_ROOTS", "A:WARDING"),
            "Thorns, roots and a warded hide.", "melee attackers take 15% of the damage they deal, +3% max HP", listOf(X_REFLECT to 150, X_HPPM to 30)),
        Runeword("STORMCHASER", "Stormchaser", "Any", listOf("K:DASH", "K:LEAP_STRIKE", "S:HASTE"),
            "Dash, leap, and outrun the storm.", "+8% move speed, +6% attack speed", listOf(KitRules.B_SPEED to 80, KitRules.B_ATKSPD to 60)),
        Runeword("TRAPMASTER", "Trapmaster", "Scarstrider", listOf("K:BEAR_TRAP", "K:FROST_TRAP", "K:EXPLOSIVE_TRAP"),
            "Bear, frost and fire, all set and waiting.", "+20% trap damage, +5% ranged weapon damage", listOf(KitRules.B_TRAP to 200, KitRules.B_RANGED to 50)),
        Runeword("EXECUTIONER", "Executioner", "Any", listOf("K:EXECUTE", "K:SKULL_SPLITTER", "W:GREATAXE"),
            "The sentence, the splitter, the great axe.", "critical hits +30% damage, +10% finisher damage", listOf(X_CRIT to 300, KitRules.B_FINISH to 100)),
        Runeword("MINDREAVER", "Mindreaver", "Any", listOf("S:CHARM", "S:TERROR", "S:HEX"),
            "Charm them, terrify them, hex what is left.", "+7% spell damage, 5% chance a spell is free and ready again", listOf(KitRules.B_SPELL to 70, X_ECHO to 50)),
        Runeword("BULWARK_OF_STARS", "Bulwark of Stars", "Any", listOf("K:SHIELD_WALL", "K:LAST_STAND", "A:VITALITY"),
            "A wall of shields at the last stand, full of life.", "+5% max HP, -3% damage taken, +1 AC", listOf(X_HPPM to 50, KitRules.B_CUT to 30, KitRules.B_AC to 1)),
        Runeword("SONG_OF_ENDING", "Song of Ending", "Dirgesinger", listOf("S:DIRGE", "S:CRESCENDO", "S:RESONANCE"),
            "A dirge that swells until the world resonates.", "songs +15% stronger, +10% Magic regen", listOf(KitRules.B_SONG to 150, KitRules.B_MREGEN to 100))
    )
    fun word(id: String) = WORDS.firstOrNull { it.id == id }
    fun activeWords(tokens: Set<String>): List<Runeword> = WORDS.filter { w -> w.req.all { it in tokens } }
    fun tokensOf(loads: List<Load>): Set<String> {
        val t = HashSet<String>()
        for (l in loads) {
            for (s in l.slots) t.add(s.token)
            if (l.kind == K_CLASS && l.clsOk) t.add("C:ANY")
        }
        return t
    }
    fun armorToken(ord: Int) = "A:" + ARMOR_STATS[ord].uppercase()
    fun elemToken(ord: Int) = "E:" + ELEMENTS[ord].uppercase()
    fun classToken(ord: Int) = "P:" + CLASS_STATS[ord].uppercase()

    private fun apply(t: Totals, code: Int, v: Int) {
        when (code) {
            X_HPPM -> t.hpPm += v
            X_CRIT -> t.critPm += v
            X_CHAIN -> t.chainPm += v
            X_ECHO -> t.echoPm += v
            X_REFLECT -> t.reflectPm += v
            X_ELEM -> {}
            else -> if (code in 0 until KitRules.N_B) t.stats[code] += v
        }
    }

    /** Everything the equipped runes give, except ability caps and weapon +hit/+dmg (GameView adds those, capped at ABILITY_CAP). */
    fun totals(loads: List<Load>, powerPm: Int = POWER_FULL): Totals {
        val t = Totals()
        val armorPts = IntArray(ARMOR_STATS.size)
        val elemPts = IntArray(ELEMENTS.size)
        val classPts = IntArray(CLASS_STATS.size)
        val mythics = HashSet<Int>()
        for (l in loads) {
            for (s in l.slots) when (s.cat) {
                CAT_ARMOR -> if (s.ord in armorPts.indices) armorPts[s.ord] += s.bonus
                CAT_ELEMENT -> if (s.ord in elemPts.indices) elemPts[s.ord] += s.bonus
                CAT_CLASS -> if (l.clsOk && s.ord in classPts.indices) classPts[s.ord] += s.bonus
            }
            if (l.mythic in MYTHIC_NAMES.indices) mythics.add(l.mythic)   // the same effect twice counts once
        }
        t.stats[KitRules.B_AC] += armorPts[A_GUARD] / 3
        t.hpPm += 6 * armorPts[A_VITALITY]
        t.stats[KitRules.B_CUT] += 4 * armorPts[A_WARDING]
        t.stats[KitRules.B_DODGE] += 5 * armorPts[A_EVASION]
        for (e in elemPts.indices) t.elemPm[e] = ELEM_PM_PER_PT * elemPts[e]
        t.stats[KitRules.B_DMG] += 6 * classPts[C_MIGHT]
        t.hpPm += 8 * classPts[C_VIGOR]
        t.stats[KitRules.B_MAGIC] += classPts[C_FOCUS]
        t.stats[KitRules.B_MREGEN] += 25 * classPts[C_FOCUS]
        for (m in mythics) when (m) {
            MY_LIFESTEAL -> t.stats[KitRules.B_LEECH] += 10
            MY_ECHO -> t.echoPm += 100
            MY_THORNS -> t.reflectPm += 250
            MY_SAVAGE -> t.critPm += 500
            MY_SWIFT -> { t.stats[KitRules.B_ATKSPD] += 100; t.stats[KitRules.B_SPEED] += 40 }
            MY_AEGIS -> t.stats[KitRules.B_CUT] += 50
        }
        var elemBoost = 0
        for (w in activeWords(tokensOf(loads))) {
            t.words.add(w)
            for ((code, v) in w.fx) { if (code == X_ELEM) elemBoost += v else apply(t, code, v) }
        }
        if (elemBoost > 0) for (e in t.elemPm.indices) t.elemPm[e] = t.elemPm[e] * (1000 + elemBoost) / 1000
        // v7.71: at high hero levels everything the runes give (stats, Mythic effects, runeword effects) is scaled down.
        if (powerPm < POWER_FULL) {
            for (i in t.stats.indices) t.stats[i] = scaled(t.stats[i], powerPm)
            t.hpPm = scaled(t.hpPm, powerPm); t.critPm = scaled(t.critPm, powerPm); t.chainPm = scaled(t.chainPm, powerPm)
            t.echoPm = scaled(t.echoPm, powerPm); t.reflectPm = scaled(t.reflectPm, powerPm)
            for (e in t.elemPm.indices) t.elemPm[e] = scaled(t.elemPm[e], powerPm)
        }
        t.chainPm = t.chainPm.coerceIn(0, CHAIN_CAP)
        t.echoPm = t.echoPm.coerceIn(0, ECHO_CAP)
        t.critPm = t.critPm.coerceIn(0, CRIT_CAP)
        t.reflectPm = t.reflectPm.coerceIn(0, REFLECT_CAP)
        t.hpPm = t.hpPm.coerceIn(0, HP_CAP)
        return t
    }

    /** Element damage on one weapon hit of [dmg] (never under 1 per 3 points, so it matters at low levels). */
    fun elemDmg(dmg: Int, elemPm: Int, points: Int): Int = if (elemPm <= 0) 0 else max(max(1, points / 3), dmg * elemPm / 1000)
}
