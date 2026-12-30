package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/** v7.55 slot enchantments. Each piece of gear has enchant slots
 *  (GearRules.slots: by rarity alone, Common 1 to God 9 — v10.22;
 *  forge level adds none). An enchantment
 *  sits in a slot at rank I to VII — IV Mythic, V Super Rare,
 *  VI Mega Rare, VII God (v10.21, like gear). Weapons, body armor and
 *  shields each have their own list, so one enchantment can never
 *  be on two kinds of gear. v10.21: an item may hold the same
 *  enchantment in several slots — copies stack, ranks adding
 *  together up to VII God.
 *  Only equipped gear's enchantments work.
 *  Saved per item in "gear_enchants" as "W:LONGSWORD=KEEN:2/FROST:1;...".
 *  Ids are strings, so the list can be reordered or grown freely.
 *  Pure rules (no Android), tested on a PC. */
enum class EnchantKind { WEAPON, ARMOR, SHIELD, FOCUS }   // v8.10: FOCUS appended (focus items: wand, tome, orb)

class EnchantDef(
    val id: String, val label: String, val kind: EnchantKind,
    /** ARGB color for the aura / tint. */
    val color: Int,
    /** Coins for rank I; higher ranks cost far more (see totalPrice). */
    val base: Int,
    /** What each rank does, for the shop rows. */
    val ranks: List<String>
)

object EnchantRules {
    const val MAX_RANK = 7   // v10.21: IV Mythic, V Super Rare, VI Mega Rare, VII God
    /** Chance per kill of an enchant scroll (2.5%); 15% of those are rank II. */
    const val SCROLL_DROP_CHANCE = 0.025f
    const val SCROLL_RANK2_CHANCE = 0.15f
    const val SCROLL_BAG_MAX = 100   // v10.17: back to 100
    const val GROUND_LIFE = 60f
    const val GROUND_MAX = 6

    private fun c(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    val ALL: List<EnchantDef> = listOf(
        // Weapon (15).
        EnchantDef("KEEN", "Glass Keen", EnchantKind.WEAPON, c(0xF0, 0xF0, 0xFF), 250, listOf("Crit on 19+", "Crit on 18+", "Crit on 17+", "Crit on 16+", "Crit on 15+", "Crit on 14+", "Crit on 13+")),
        EnchantDef("CINDER", "Ember Cinder", EnchantKind.WEAPON, c(0xFF, 0x70, 0x20), 300, listOf("+2 fire dmg", "+3 fire dmg", "+5 fire dmg", "+7 fire dmg", "+9 fire dmg", "+12 fire dmg", "+16 fire dmg")),
        EnchantDef("FROST", "Rime Frost", EnchantKind.WEAPON, c(0x99, 0xDD, 0xFF), 300, listOf("Slows 1.5s", "Slows 2.2s", "Slows 3s", "Slows 3.6s", "Slows 4.2s", "Slows 4.8s", "Slows 5.5s")),
        EnchantDef("SHOCK", "Storm Shock", EnchantKind.WEAPON, c(0x66, 0xCC, 0xFF), 400, listOf("20%: 3 dmg arc to 1", "30%: 4 dmg arc to 2", "40%: 6 dmg arc to 3", "48%: 8 dmg arc to 4", "55%: 11 dmg arc to 5", "62%: 14 dmg arc to 6", "70%: 18 dmg arc to 7")),
        EnchantDef("VENOM", "Mire Venom", EnchantKind.WEAPON, c(0x77, 0xEE, 0x33), 300, listOf("25% poison", "40% poison", "55% poison", "65% poison", "73% poison", "80% poison", "87% poison")),
        EnchantDef("LIFEDRINKER", "Blood Drinker", EnchantKind.WEAPON, c(0xCC, 0x22, 0x44), 400, listOf("Kill heals 5", "Kill heals 8", "Kill heals 12", "Kill heals 16", "Kill heals 21", "Kill heals 27", "Kill heals 35")),
        EnchantDef("VAMPIRIC", "Hollow Vampiric", EnchantKind.WEAPON, c(0x99, 0x11, 0x33), 450, listOf("Hit heals 1", "Hit heals 2", "Hit heals 3", "Hit heals 4", "Hit heals 5", "Hit heals 6", "Hit heals 7")),
        EnchantDef("DOOMBLADE", "Hollow Doomblade", EnchantKind.WEAPON, c(0x66, 0x22, 0x99), 400, listOf("+4 vs under half HP", "+7 vs under half HP", "+10 vs under half HP", "+14 vs under half HP", "+18 vs under half HP", "+24 vs under half HP", "+32 vs under half HP")),
        EnchantDef("HEADSMAN", "Grave Headsman", EnchantKind.WEAPON, c(0xDD, 0xDD, 0xDD), 350, listOf("+4 vs full HP", "+7 vs full HP", "+10 vs full HP", "+14 vs full HP", "+18 vs full HP", "+24 vs full HP", "+32 vs full HP")),
        EnchantDef("SWIFT", "Tide Swift", EnchantKind.WEAPON, c(0xFF, 0xFF, 0x88), 450, listOf("8% faster attacks", "14% faster attacks", "20% faster attacks", "25% faster attacks", "30% faster attacks", "35% faster attacks", "42% faster attacks")),
        EnchantDef("BRUTAL", "Scar Brutal", EnchantKind.WEAPON, c(0xB0, 0x30, 0x20), 350, listOf("+1 dmg per hit", "+2 dmg per hit", "+3 dmg per hit", "+4 dmg per hit", "+5 dmg per hit", "+6 dmg per hit", "+7 dmg per hit")),
        EnchantDef("ARCANE", "Shard Arcane", EnchantKind.WEAPON, c(0x88, 0x66, 0xFF), 300, listOf("30%: hit gives 1 Magic", "45%: hit gives 1 Magic", "60%: hit gives 1 Magic", "70%: hit gives 1 Magic", "78%: hit gives 1 Magic", "85%: hit gives 1 Magic", "92%: hit gives 1 Magic")),
        EnchantDef("FURY", "Blood Fury", EnchantKind.WEAPON, c(0xFF, 0x44, 0x22), 300, listOf("30%: hit gives 1 Power", "45%: hit gives 1 Power", "60%: hit gives 1 Power", "70%: hit gives 1 Power", "78%: hit gives 1 Power", "85%: hit gives 1 Power", "92%: hit gives 1 Power")),
        EnchantDef("HOLY", "Oath Holy", EnchantKind.WEAPON, c(0xFF, 0xE8, 0x80), 250, listOf("+3 vs undead", "+5 vs undead", "+8 vs undead", "+11 vs undead", "+15 vs undead", "+20 vs undead", "+27 vs undead")),
        EnchantDef("THUNDER", "Thunder Oath", EnchantKind.WEAPON, c(0xCC, 0xCC, 0x55), 250, listOf("1.3x knockback", "1.6x knockback", "2x knockback", "2.4x knockback", "2.8x knockback", "3.3x knockback", "4x knockback")),
        // Body armor (10).
        EnchantDef("FORTIFIED", "Hull Fortified", EnchantKind.ARMOR, c(0xB8, 0xB8, 0xC8), 400, listOf("+1 AC", "+2 AC", "+3 AC", "+4 AC", "+5 AC", "+6 AC", "+7 AC")),
        EnchantDef("WARDING", "Lantern Warding", EnchantKind.ARMOR, c(0x88, 0xBB, 0xFF), 450, listOf("+4% block (cap 54%)", "+7% block (cap 57%)", "+10% block (cap 60%)", "+13% block (cap 63%)", "+16% block (cap 66%)", "+20% block (cap 70%)", "+25% block (cap 75%)")),
        EnchantDef("THORNS", "Thornward", EnchantKind.ARMOR, c(0x55, 0xAA, 0x33), 300, listOf("Melee attackers take 2", "Melee attackers take 4", "Melee attackers take 6", "Melee attackers take 9", "Melee attackers take 12", "Melee attackers take 16", "Melee attackers take 22")),
        EnchantDef("REGENERATION", "Lantern Regeneration", EnchantKind.ARMOR, c(0x55, 0xFF, 0x88), 400, listOf("1 HP every 6s", "1 HP every 4.5s", "1 HP every 3s", "1 HP every 2.4s", "1 HP every 1.9s", "1 HP every 1.5s", "1 HP every 1.1s")),
        EnchantDef("VITALITY", "Shard Vitality", EnchantKind.ARMOR, c(0xFF, 0x66, 0x88), 350, listOf("+4 max HP", "+8 max HP", "+12 max HP", "+18 max HP", "+25 max HP", "+34 max HP", "+46 max HP")),
        EnchantDef("FLEET", "Tide Fleet", EnchantKind.ARMOR, c(0xCC, 0xFF, 0xEE), 300, listOf("+3% move speed", "+5% move speed", "+7% move speed", "+9% move speed", "+11% move speed", "+14% move speed", "+18% move speed")),
        EnchantDef("FIRE_WARD", "Ember Ward", EnchantKind.ARMOR, c(0xFF, 0x99, 0x44), 250, listOf("-20% fire damage", "-35% fire damage", "-50% fire damage", "-58% fire damage", "-65% fire damage", "-72% fire damage", "-80% fire damage")),
        EnchantDef("FROST_WARD", "Rime Ward", EnchantKind.ARMOR, c(0xAA, 0xEE, 0xFF), 250, listOf("-20% frost damage", "-35% frost damage", "-50% frost damage", "-58% frost damage", "-65% frost damage", "-72% frost damage", "-80% frost damage")),
        EnchantDef("MANA_WELL", "Shard Well", EnchantKind.ARMOR, c(0x44, 0x88, 0xFF), 300, listOf("+3 max Magic", "+5 max Magic", "+8 max Magic", "+11 max Magic", "+15 max Magic", "+20 max Magic", "+27 max Magic")),
        EnchantDef("SECOND_WIND_E", "Lantern Second Wind", EnchantKind.ARMOR, c(0xFF, 0xFF, 0xFF), 500, listOf("Survive at 1 HP, 120s", "Survive + 1s shield, 90s", "Survive + 2s shield, 60s", "Survive + 3s shield, 48s", "Survive + 4s shield, 38s", "Survive + 5s shield, 30s", "Survive + 7s shield, 22s")),
        // Shields (6).
        EnchantDef("REFLECT", "Glass Reflect", EnchantKind.SHIELD, c(0xDD, 0xCC, 0xFF), 400, listOf("15% bounce shots back", "25% bounce shots back", "35% bounce shots back", "43% bounce shots back", "50% bounce shots back", "58% bounce shots back", "67% bounce shots back")),
        EnchantDef("SPIKED", "Thorn Spiked", EnchantKind.SHIELD, c(0xAA, 0x88, 0x66), 250, listOf("Hull Shield Bash +3", "Hull Shield Bash +6", "Hull Shield Bash +9", "Hull Shield Bash +12", "Hull Shield Bash +15", "Hull Shield Bash +18", "Hull Shield Bash +21")),
        EnchantDef("ABSORB", "Void Absorb", EnchantKind.SHIELD, c(0x66, 0x99, 0xFF), 300, listOf("Hits taken give 1 Magic", "Hits taken give 2 Magic", "Hits taken give 3 Magic", "Hits taken give 4 Magic", "Hits taken give 5 Magic", "Hits taken give 6 Magic", "Hits taken give 7 Magic")),
        EnchantDef("STALWART", "Hull Stalwart", EnchantKind.SHIELD, c(0xC8, 0xA8, 0x60), 300, listOf("Held/slowed 35% shorter", "Held/slowed 65% shorter", "Can't be held or slowed", "Can't be held or slowed", "Can't be held or slowed", "Can't be held or slowed", "Can't be held or slowed")),
        EnchantDef("GUARDIAN", "Lantern Guardian", EnchantKind.SHIELD, c(0xFF, 0xDD, 0x55), 450, listOf("Friends near you -5% dmg", "Friends near you -8% dmg", "Friends near you -12% dmg", "Friends near you -15% dmg", "Friends near you -19% dmg", "Friends near you -24% dmg", "Friends near you -30% dmg")),
        EnchantDef("BULWARK_E", "Star-Iron Bulwark", EnchantKind.SHIELD, c(0xD8, 0xC8, 0x99), 350, listOf("Braced: +6% block", "Braced: +10% block", "Braced: +15% block", "Braced: +19% block", "Braced: +24% block", "Braced: +30% block", "Braced: +38% block")),
        // v8.10 Focus (7): wand, tome, orb. A focus also keeps its body-armor enchantments.
        EnchantDef("SPELLWEAVE", "Shardweave", EnchantKind.FOCUS, c(0xC0, 0x7A, 0xFF), 400, listOf("+6% spell damage", "+10% spell damage", "+15% spell damage", "+20% spell damage", "+26% spell damage", "+33% spell damage", "+42% spell damage")),
        EnchantDef("LEY_FONT", "Shard Font", EnchantKind.FOCUS, c(0x55, 0xC8, 0xFF), 300, listOf("Magic regen 10% faster", "Magic regen 18% faster", "Magic regen 25% faster", "Magic regen 33% faster", "Magic regen 42% faster", "Magic regen 52% faster", "Magic regen 65% faster")),
        EnchantDef("QUICKENED", "Time Quickened", EnchantKind.FOCUS, c(0xFF, 0xE0, 0x66), 400, listOf("Spell cooldowns 5% shorter", "Spell cooldowns 8% shorter", "Spell cooldowns 12% shorter", "Spell cooldowns 15% shorter", "Spell cooldowns 18% shorter", "Spell cooldowns 22% shorter", "Spell cooldowns 27% shorter")),
        EnchantDef("FOCUSED_MIND", "Glass Mind", EnchantKind.FOCUS, c(0xFF, 0x9A, 0xE0), 400, listOf("+4% spell crit chance", "+7% spell crit chance", "+10% spell crit chance", "+13% spell crit chance", "+16% spell crit chance", "+20% spell crit chance", "+25% spell crit chance")),
        EnchantDef("RECLAIM", "Unbound Reclaim", EnchantKind.FOCUS, c(0x66, 0xEE, 0xCC), 350, listOf("10%: spell refunds its Magic", "16%: spell refunds its Magic", "24%: spell refunds its Magic", "30%: spell refunds its Magic", "37%: spell refunds its Magic", "45%: spell refunds its Magic", "55%: spell refunds its Magic")),
        EnchantDef("CASTING_WARD", "Shard Casting Ward", EnchantKind.FOCUS, c(0xDD, 0xEE, 0xFF), 350, listOf("Cast: shield 4 for 2.5s", "Cast: shield 7 for 2.5s", "Cast: shield 11 for 2.5s", "Cast: shield 15 for 2.5s", "Cast: shield 20 for 2.5s", "Cast: shield 27 for 2.5s", "Cast: shield 36 for 2.5s")),
        EnchantDef("SUNDER_SIGIL", "Scar Sigil", EnchantKind.FOCUS, c(0xFF, 0x88, 0x55), 350, listOf("+12% spell dmg vs shielded/elemental", "+20% spell dmg vs shielded/elemental", "+30% spell dmg vs shielded/elemental", "+40% spell dmg vs shielded/elemental", "+52% spell dmg vs shielded/elemental", "+66% spell dmg vs shielded/elemental", "+85% spell dmg vs shielded/elemental"))
    )
    private val BY_ID = ALL.associateBy { it.id }
    fun byId(id: String): EnchantDef? = BY_ID[id]
    fun forKind(k: EnchantKind) = ALL.filter { it.kind == k }
    fun clampRank(r: Int) = r.coerceIn(1, MAX_RANK)
    fun roman(r: Int) = when (clampRank(r)) { 1 -> "I"; 2 -> "II"; 3 -> "III"; 4 -> "IV"; 5 -> "V"; 6 -> "VI"; else -> "VII" }
    /** v10.21: tier name above rank III, matching the gear tiers. */
    fun tierName(r: Int) = when (clampRank(r)) { 4 -> "Mythic"; 5 -> "Super Rare"; 6 -> "Mega Rare"; 7 -> "God"; else -> "" }
    fun rankName(r: Int) = roman(r) + if (tierName(r).isEmpty()) "" else " " + tierName(r)

    // ---- prices ----
    /** Coins paid in all to reach rank r: base x 1, 2, 3.5, then the
     *  Mythic x6, Super Rare x10, Mega Rare x16, God x25.
     *  v10.29: was x2.5/x5/x12/x30/x75/x200 — a God rank cost
     *  50,000-100,000c while a whole weapon cost 1-60c. Now a God
     *  rank totals 6,250-12,500c (base 250-500), a major sink that
     *  a dungeon/world-boss income can actually reach. */
    fun totalPrice(base: Int, r: Int): Int = when (clampRank(r)) {
        1 -> base
        2 -> base * 2
        3 -> ((base * 7 / 2 + 2) / 5) * 5
        4 -> base * 6
        5 -> base * 10
        6 -> base * 16
        else -> base * 25
    }
    /** Price to go from rank "from" (0 = empty slot) to rank "to". */
    fun upgradePrice(base: Int, from: Int, to: Int): Int =
        if (to <= from) 0 else totalPrice(base, to) - (if (from <= 0) 0 else totalPrice(base, from))
    /** Removing an enchantment is free but gives nothing back. */
    const val REMOVE_PRICE = 0
    /** Coins for a scroll that does not fit the bag. */
    fun scrollScrap(r: Int) = when (clampRank(r)) { 1 -> 80; 2 -> 150; 3 -> 280; 4 -> 480; 5 -> 800; 6 -> 1300; else -> 2200 }   // v10.29: ~1/3 of rank value (was 40..4,500 against x200 God prices)

    // ---- old v7.53 enchantments ----
    /** The old global weapon enchant and the rank that matches its strength. */
    fun migrate(old: String): Pair<String, Int>? = when (old) {
        "KEEN" -> "KEEN" to 1          // crit on 19 = rank I
        "CINDER" -> "CINDER" to 1      // +2 fire = rank I
        "LIFEDRINKER" -> "LIFEDRINKER" to 1  // heal 5 = rank I
        "DOOMBLADE" -> "DOOMBLADE" to 2  // +7 = rank II
        "HEADSMAN" -> "HEADSMAN" to 2    // +7 = rank II
        else -> null
    }

    // ---- slots ----
    /** "KEEN:2" -> ("KEEN", 2); junk -> null. */
    fun parse(s: String): Pair<String, Int>? {
        val i = s.indexOf(':')
        val id = if (i < 0) s else s.substring(0, i)
        if (byId(id) == null) return null
        val r = if (i < 0) 1 else s.substring(i + 1).toIntOrNull() ?: 1
        return id to clampRank(r)
    }
    fun encode(id: String, r: Int) = id + ":" + clampRank(r)
    /** Can this item (kind, slots, current list) take enchantment id? */
    fun canAdd(kind: EnchantKind, slots: Int, current: List<String>, id: String): Boolean {
        val d = byId(id) ?: return false
        if (d.kind != kind) return false
        return current.size < slots
    }

    // ---- effects (r = rank 0..7; 0 = none) ----
    fun keenCrit(r: Int) = if (r <= 0) 0 else clampRank(r)
    fun cinderDmg(r: Int) = when (r) { 1 -> 2; 2 -> 3; 3 -> 5; 4 -> 7; 5 -> 9; 6 -> 12; 7 -> 16; else -> 0 }
    fun frostSlow(r: Int) = when (r) { 1 -> 1.5f; 2 -> 2.2f; 3 -> 3f; 4 -> 3.6f; 5 -> 4.2f; 6 -> 4.8f; 7 -> 5.5f; else -> 0f }
    fun shockChance(r: Int) = when (r) { 1 -> 0.2f; 2 -> 0.3f; 3 -> 0.4f; 4 -> 0.48f; 5 -> 0.55f; 6 -> 0.62f; 7 -> 0.7f; else -> 0f }
    fun shockDmg(r: Int) = when (r) { 1 -> 3; 2 -> 4; 3 -> 6; 4 -> 8; 5 -> 11; 6 -> 14; 7 -> 18; else -> 0 }
    fun shockTargets(r: Int) = if (r <= 0) 0 else clampRank(r)
    const val SHOCK_RANGE = 240f
    fun venomChance(r: Int) = when (r) { 1 -> 0.25f; 2 -> 0.4f; 3 -> 0.55f; 4 -> 0.65f; 5 -> 0.73f; 6 -> 0.8f; 7 -> 0.87f; else -> 0f }
    fun lifedrinkHeal(r: Int) = when (r) { 1 -> 5; 2 -> 8; 3 -> 12; 4 -> 16; 5 -> 21; 6 -> 27; 7 -> 35; else -> 0 }
    fun vampHeal(r: Int) = if (r <= 0) 0 else clampRank(r)
    /** Vampiric heals at most this often. */
    const val VAMP_ICD = 0.5f
    fun doomDmg(r: Int) = when (r) { 1 -> 4; 2 -> 7; 3 -> 10; 4 -> 14; 5 -> 18; 6 -> 24; 7 -> 32; else -> 0 }
    fun swiftCut(r: Int) = when (r) { 1 -> 0.08f; 2 -> 0.14f; 3 -> 0.20f; 4 -> 0.25f; 5 -> 0.30f; 6 -> 0.35f; 7 -> 0.42f; else -> 0f }
    /** Attack cooldown with Swift. */
    fun swiftCooldown(cd: Float, r: Int) = cd * (1f - swiftCut(r))
    fun brutalDmg(r: Int) = if (r <= 0) 0 else clampRank(r)
    fun restoreChance(r: Int) = when (r) { 1 -> 0.3f; 2 -> 0.45f; 3 -> 0.6f; 4 -> 0.7f; 5 -> 0.78f; 6 -> 0.85f; 7 -> 0.92f; else -> 0f }
    fun holyDmg(r: Int) = when (r) { 1 -> 3; 2 -> 5; 3 -> 8; 4 -> 11; 5 -> 15; 6 -> 20; 7 -> 27; else -> 0 }
    fun thunderKnock(r: Int) = when (r) { 1 -> 1.3f; 2 -> 1.6f; 3 -> 2f; 4 -> 2.4f; 5 -> 2.8f; 6 -> 3.3f; 7 -> 4f; else -> 1f }

    fun fortifiedAc(r: Int) = if (r <= 0) 0 else clampRank(r)
    fun wardingPct(r: Int) = when (r) { 1 -> 4; 2 -> 7; 3 -> 10; 4 -> 13; 5 -> 16; 6 -> 20; 7 -> 25; else -> 0 }
    /** v7.56 (permille): Warding adds on top of the armor block and lifts the
     *  50% cap by the same amount, never past 60%. Same enchantment on several
     *  armor pieces adds its ranks together, never past rank VII God. */
    fun blockWithWardingPm(gearPm: Int, r: Int): Int {
        val w = wardingPct(r) * 10
        val cap = min(750, ArmorRules.BLOCK_CAP_PM + w)   // v10.21: God Warding lifts the cap to 75%
        return min(cap, gearPm + w)
    }
    /** Block (after Warding) + Bulwark + Guardian together: never over 65%. */
    fun totalCutPm(blockPm: Int, bulwarkPct: Int, guardianPct: Int): Int =
        min(ArmorRules.TOTAL_CUT_CAP_PM, max(0, blockPm) + 10 * (max(0, bulwarkPct) + max(0, guardianPct)))
    fun thornsDmg(r: Int) = when (r) { 1 -> 2; 2 -> 4; 3 -> 6; 4 -> 9; 5 -> 12; 6 -> 16; 7 -> 22; else -> 0 }
    fun regenEvery(r: Int) = when (r) { 1 -> 6f; 2 -> 4.5f; 3 -> 3f; 4 -> 2.4f; 5 -> 1.9f; 6 -> 1.5f; 7 -> 1.1f; else -> 0f }
    fun vitalityHp(r: Int) = when (r) { 1 -> 4; 2 -> 8; 3 -> 12; 4 -> 18; 5 -> 25; 6 -> 34; 7 -> 46; else -> 0 }
    fun fleetMult(r: Int) = when (r) { 1 -> 1.03f; 2 -> 1.05f; 3 -> 1.07f; 4 -> 1.09f; 5 -> 1.11f; 6 -> 1.14f; 7 -> 1.18f; else -> 1f }
    fun wardCut(r: Int) = when (r) { 1 -> 0.20f; 2 -> 0.35f; 3 -> 0.50f; 4 -> 0.58f; 5 -> 0.65f; 6 -> 0.72f; 7 -> 0.80f; else -> 0f }
    /** A fire/frost hit after the ward: never below 1. */
    fun wardDamage(dmg: Int, r: Int): Int = if (dmg <= 0 || r <= 0) dmg else max(1, Math.round(dmg * (1f - wardCut(r))))
    fun manaWell(r: Int) = when (r) { 1 -> 3; 2 -> 5; 3 -> 8; 4 -> 11; 5 -> 15; 6 -> 20; 7 -> 27; else -> 0 }
    fun windCooldown(r: Int) = when (r) { 1 -> 120f; 2 -> 90f; 3 -> 60f; 4 -> 48f; 5 -> 38f; 6 -> 30f; 7 -> 22f; else -> 0f }
    fun windShield(r: Int) = when (r) { 2 -> 1f; 3 -> 2f; 4 -> 3f; 5 -> 4f; 6 -> 5f; 7 -> 7f; else -> 0f }

    fun reflectChance(r: Int) = when (r) { 1 -> 0.15f; 2 -> 0.25f; 3 -> 0.35f; 4 -> 0.43f; 5 -> 0.5f; 6 -> 0.58f; 7 -> 0.67f; else -> 0f }
    fun spikedDmg(r: Int) = if (r <= 0) 0 else 3 * clampRank(r)
    fun absorbMagic(r: Int) = if (r <= 0) 0 else clampRank(r)
    const val ABSORB_ICD = 0.8f
    /** How much shorter held / slowed gets (1 = immune). */
    fun stalwartCut(r: Int) = when (r) { 1 -> 0.35f; 2 -> 0.65f; 3, 4, 5, 6, 7 -> 1f; else -> 0f }
    fun guardianPct(r: Int) = when (r) { 1 -> 5; 2 -> 8; 3 -> 12; 4 -> 15; 5 -> 19; 6 -> 24; 7 -> 30; else -> 0 }
    const val GUARDIAN_RANGE = 400f
    fun bulwarkPct(r: Int) = when (r) { 1 -> 6; 2 -> 10; 3 -> 15; 4 -> 19; 5 -> 24; 6 -> 30; 7 -> 38; else -> 0 }
    /** Standing still this long counts as braced (Bulwark). */
    const val BRACE_TIME = 0.4f

    // ---- v8.10 focus enchantments (r = rank 0..7; 0 = none) ----
    fun spellweavePct(r: Int) = when (r) { 1 -> 6; 2 -> 10; 3 -> 15; 4 -> 20; 5 -> 26; 6 -> 33; 7 -> 42; else -> 0 }
    /** Ley Font: Magic regen this much faster (permille of the speed). */
    fun leyFontPm(r: Int) = when (r) { 1 -> 100; 2 -> 180; 3 -> 250; 4 -> 330; 5 -> 420; 6 -> 520; 7 -> 650; else -> 0 }
    fun quickenedCut(r: Int) = when (r) { 1 -> 0.05f; 2 -> 0.08f; 3 -> 0.12f; 4 -> 0.15f; 5 -> 0.18f; 6 -> 0.22f; 7 -> 0.27f; else -> 0f }
    fun focusedMindChance(r: Int) = when (r) { 1 -> 0.04f; 2 -> 0.07f; 3 -> 0.10f; 4 -> 0.13f; 5 -> 0.16f; 6 -> 0.20f; 7 -> 0.25f; else -> 0f }
    fun reclaimChance(r: Int) = when (r) { 1 -> 0.10f; 2 -> 0.16f; 3 -> 0.24f; 4 -> 0.30f; 5 -> 0.37f; 6 -> 0.45f; 7 -> 0.55f; else -> 0f }
    fun castingWardHp(r: Int) = when (r) { 1 -> 4; 2 -> 7; 3 -> 11; 4 -> 15; 5 -> 20; 6 -> 27; 7 -> 36; else -> 0 }
    const val CASTING_WARD_TIME = 2.5f
    fun sunderPct(r: Int) = when (r) { 1 -> 12; 2 -> 20; 3 -> 30; 4 -> 40; 5 -> 52; 6 -> 66; 7 -> 85; else -> 0 }
    /** v8.10: the scroll's name by gear kind, for display only. */
    fun scrollWord(k: EnchantKind?) = when (k) {
        EnchantKind.WEAPON -> "Blade Sigil Scroll"
        EnchantKind.ARMOR -> "Armor Sigil Scroll"
        EnchantKind.SHIELD -> "Shield Sigil Scroll"
        EnchantKind.FOCUS -> "Focus Sigil Scroll"
        null -> "Scroll"
    }

    /** A hit after a percent cut (Guardian, Bulwark): never below 1. */
    fun cut(dmg: Int, pct: Int): Int = if (dmg <= 0 || pct <= 0) dmg else max(1, Math.round(dmg * (100 - min(pct, 90)) / 100f))
}
