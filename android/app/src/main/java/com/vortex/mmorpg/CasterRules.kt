package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/**
 * v7.61 caster power. Pure rules (no Android), tested on a PC.
 *
 * SPELL FOCUS: a Wand, Orb or Tome in the off hand (it takes the shield's
 * place: no AC, no block). Bought, dropped, upgraded and enchanted like other
 * gear (enchant list: body armor). Its Smith level gives spell power:
 * +2% a level up to +10, then +6% a level. A Focus staff's own Smith level
 * counts the same way; the higher of the two is used (never both).
 * (The pitch was +10% a level; that doubled spells at +10 and put a Mage at
 * about 1.7x a Warrior at Lv20, see CasterModel. +6% past +10 grows exactly
 * like a weapon's +10% of base does once it is already at +10.)
 * Spell power multiplies spell damage, healing, Barrier and Spirit Ward,
 * and your summons' HP and damage.
 *
 * MASTERY: once every ability you know is at its cap, spare ability points
 * (banked ones too) buy Mastery: +1% power per point in one school.
 * The 10 spell schools, Summoning (summons' HP and damage) and Martial
 * (weapon hits and skills). No cap. Saved as "mastery_pts".
 *
 * CASTER GEAR: every cloak and every light armor piece gives +0.2% Magic
 * regen a level (counted to +10, like the other piece perks): a full +10
 * leather set with a cloak is +12%. A Wand adds +5%. Small on purpose, so
 * Magic costs still matter.
 */
object CasterRules {
    /** v7.92: damaging spells deal this much more, so casters keep up with weapon attacks after the AC drops of v7.90-7.91. */
    /** v7.92: a spell's card number, boosted like the damage it deals. */
    fun spellCardDmg(d: Int): Int = spellCardDmg985(20, d)
    fun spellCardDmg(d: Double): Int = spellCardDmg(Math.round(d).toInt())
    /** v9.85: card number at the hero's actual level, matching dealt damage. */
    fun spellCardDmg985(heroLv: Int, d: Int): Int = if (d <= 0) d else max(1, Math.round(d * spellBoost985(heroLv)).toInt())
    /**
     * v9.85 magic damage up: weapons gained mastery/combos/elemental/dual-wield/
     * infusion/artifact systems while SPELL_DMG_BOOST sat at 1.0 (cut from 1.3 in
     * v8.41), so spells fell way behind. Level-ramped boost instead of flat:
     * Lv1 x1.32, Lv5 x1.40, Lv10 x1.50, Lv20 x1.70, Lv40 x1.90, cap x2.20 at Lv70+.
     * Early game stays sane; late casters close the weapon gap.
     */
    fun spellBoost985(heroLv: Int): Double {
        val l = max(1, heroLv)
        return min(2.20, 1.30 + 0.02 * min(l, 20) + 0.01 * max(0, l - 20))
    }
    const val SPELL_DMG_BOOST = 1.70   // v9.85: Lv20 reference value; live damage uses spellBoost985(level)
    /** v7.93: skeletons and summons deal this much more, so the Necromancer is back near its v7.89 damage. */
    const val SUMMON_DMG_BOOST = 1.30   // v9.85: summons are magic too
    /** v7.93: spell shields and barriers soak 30% more, like spell damage. */
    const val SHIELD_BOOST = 1.3
    /** v7.93: healing spells heal 30% more. */
    const val HEAL_BOOST = 1.3
    // ---- v7.94 balance audit: every number below only goes up ----
    /** v7.94: the Mage's class bonus, max Magic (was 3). The models use the same number. */
    const val MAGE_MAGIC = 6
    /** v7.94: Holy Smite (3.8 damage per Magic at Lv20, the lowest of the bolts) hits 40% harder. */
    const val SMITE_BOOST = 1.56   // v9.86: x1.3 (was 1.2)
    /** v7.94: Earthquake (2.8 damage per Magic at Lv20, the lowest of any damage spell) hits 50% harder. */
    const val QUAKE_BOOST = 2.25   // v9.86: x1.8 (was 1.25)
    /** v7.94: Life Drain (5.3 per Magic against Death Coil's 7.0 for the same cooldown) hits 30% harder. It still heals half of what it deals. */
    const val LIFE_DRAIN_BOOST = 1.15   // v8.41: was 1.3
    /** v7.94: Potion of Might was a flat +2, 1.5% of a Lv50 hit. It is now +2 plus 1 for every this many levels. */
    const val MIGHT_LEVELS = 4
    fun mightBonus(lv: Int): Int = 2 + max(0, lv) / MIGHT_LEVELS
    /** v7.94: Regeneration heals 1 HP a tick, +1 for every this many hero levels (it was 0.06% of max HP a second at Lv100). */
    const val REGEN_LEVELS = 25
    /** v7.94: a melee basic attack hits every monster in reach inside this frontal arc (degrees, 110 to each side of the facing; book arcs were 20-150, Longsword 120, Shield 150). */
    const val MELEE_ARC_DEG = 220f
    fun meleeArcDeg(bookArc: Float): Float = max(bookArc, MELEE_ARC_DEG)
    /** v7.94: is a monster at (dx, dy) from the hero inside a melee sweep facing [facing] (radians) with this reach and arc? */
    fun inMeleeSweep(dx: Float, dy: Float, facing: Float, reach: Float, arcDeg: Float): Boolean {
        if (Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat() > reach) return false
        var d = Math.atan2(dy.toDouble(), dx.toDouble()).toFloat() - facing
        while (d > Math.PI) d -= 2 * Math.PI.toFloat()
        while (d < -Math.PI) d += 2 * Math.PI.toFloat()
        return Math.abs(d) <= Math.toRadians((arcDeg / 2f).toDouble()).toFloat()
    }
    fun boostInt(n: Int, f: Double): Int = if (n <= 0) n else max(1, Math.round(n * f).toInt())
    fun shieldBoost(n: Int): Int = if (n <= 0) n else max(1, Math.round(n * SHIELD_BOOST).toInt())
    fun healBoost(n: Int): Int = if (n <= 0) n else max(1, Math.round(n * HEAL_BOOST).toInt())
    // ---- focus ----
    const val FOCUS_PM_LOW = 20        // +2% a level, levels 1-10
    const val FOCUS_PM_HIGH = 60       // +6% a level past +10
    const val FOCUS_KNEE = 10

    fun focusPm(lv: Int): Long {
        val l = lv.coerceIn(0, GearRules.HARD_MAX)
        return FOCUS_PM_LOW.toLong() * min(l, FOCUS_KNEE) + FOCUS_PM_HIGH.toLong() * max(0, l - FOCUS_KNEE)
    }
    fun focusMult(lv: Int): Double = 1.0 + focusPm(lv) / 1000.0
    /** The higher of the Focus staff's level (0 if not held) and the off-hand focus. */
    fun focusLevel(staffLv: Int, offhandLv: Int) = max(max(0, staffLv), max(0, offhandLv))
    /** "+20%" */
    fun pctText(mult: Double): String = "+" + Math.round((mult - 1.0) * 100.0) + "%"

    // focus item perks
    const val WAND_REGEN_PM = 50       // +5% Magic regen
    const val ORB_MAGIC = 3            // +3 max Magic
    const val TOME_HEAL_PM = 100       // +10% healing

    // ---- mastery ----
    const val MARTIAL = "Martial"
    const val SUMMONING = "Summoning"
    val SPELL_SCHOOLS = listOf("Force", "Radiant", "Necrotic", "Ember", "Frost", "Storm", "Arcane", "Venom", "Earth", "Void")
    val SCHOOLS = SPELL_SCHOOLS + listOf(SUMMONING, MARTIAL)
    const val MASTERY_PCT = 1
    const val MASTERY_MAX = 100_000_000    // math safety only
    fun masteryMult(points: Int): Double = 1.0 + max(0, min(points, MASTERY_MAX)).toDouble() * MASTERY_PCT / 100.0
    /** Open when you know at least one ability and every one is at its cap. (level, cap) pairs. */
    fun masteryOpen(known: List<Pair<Int, Int>>): Boolean = known.isNotEmpty() && known.all { it.first >= it.second }
    fun masteryText(school: String): String = when (school) {
        MARTIAL -> "weapon hits and skills"
        SUMMONING -> "your summons' HP and damage"
        "Radiant" -> "Radiant spells and all healing"
        "Force" -> "Force spells and Barrier"
        "Arcane" -> "Arcane spells and Spirit Ward"
        else -> school + " spells"
    }
    fun encodeMastery(m: Map<String, Int>): String =
        SCHOOLS.filter { (m[it] ?: 0) > 0 }.joinToString(",") { it + ":" + m[it] }
    fun decodeMastery(s: String?): MutableMap<String, Int> {
        val out = HashMap<String, Int>()
        if (s.isNullOrEmpty()) return out
        for (part in s.split(',')) {
            val i = part.indexOf(':')
            if (i <= 0) continue
            val k = part.substring(0, i)
            val v = part.substring(i + 1).toIntOrNull() ?: continue
            if (k in SCHOOLS && v > 0) out[k] = min(v, MASTERY_MAX)
        }
        return out
    }

    // ---- scaling ----
    /** A hit or heal times a multiplier (rounded, never below 1, never past Int). */
    fun scale(v: Int, mult: Double): Int {
        if (v <= 0 || mult == 1.0) return v
        val d = Math.round(v.toDouble() * mult)
        return d.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
    }

    // ---- caster gear: Magic regen ----
    const val REGEN_PM_PER_LEVEL = 2   // +0.2% a level per cloak or light piece
    fun pieceRegenPm(weight: Int, isCloak: Boolean, lv: Int): Int =
        if (weight == 1 || (isCloak && weight > 0)) REGEN_PM_PER_LEVEL * lv.coerceIn(0, GearRules.MAX_LEVEL) else 0
    /** (weight, isCloak, level) of each body piece worn, plus the Wand. */
    fun regenPm(pieces: List<Triple<Int, Boolean, Int>>, wand: Boolean): Int =
        pieces.sumOf { pieceRegenPm(it.first, it.second, it.third) } + (if (wand) WAND_REGEN_PM else 0)
    fun regenInterval(baseInterval: Float, bonusPm: Int): Float = baseInterval / (1f + max(0, bonusPm) / 1000f)
}

/**
 * v7.61 balance model: damage per second over a 60 s fight against same-level
 * monsters (enough of them that nothing is wasted), at the Smith's max gear.
 *  Warrior: Longsword, STR raised, Rage-type abilities (HeroLevelRules model),
 *    heavy set + shield, 4 weapon enchants (Swift III, Brutal III, Cinder III, Keen).
 *  Mage: Magic Missile 20 + Arcane Flow 20 (all 40 points at Lv20), INT 20,
 *    a focus at the Smith max with Mana Well III, light set + cloak.
 *    Magic over the fight = pool + regen; casts are capped by the cooldown too.
 *  Cleric and Necromancer: v7.62, see below (their own kits and ClassPowerRules).
 * Both sides get Heroic and the same Mastery (model: 1 point a level past 20).
 */
object CasterModel {
    const val FIGHT = 60.0
    const val MM_CAST = 96.0                 // 8 darts x (2 + INT 5 + CHA 0 + 20/4)
    const val MM_COST = 2.0
    const val MM_CD = 1.62                   // 2 s x 0.81 at Lv20
    const val AF20_INTERVAL = 3.0 / 2.1      // Arcane Flow 20: 1 Magic every 1.43 s
    const val W_ENCH_FLAT = 8.0              // Brutal III (+3) + Cinder III (+5)
    const val W_SWIFT = 0.20
    const val W_CD = 0.45                    // Longsword

    fun g(L: Int) = HeroLevelRules.modelGear(L)
    fun heroic(L: Int) = 1.0 + HeroLevelRules.heroicDmgPct(L) / 100.0
    fun mastery(L: Int) = 1.0 + HeroLevelRules.modelMasteryPct(L) / 100.0
    fun chance(need: Int) = (21 - need).coerceIn(1, 19) * 0.05
    fun toHit(L: Int) = HeroLevelRules.modelStatMod(L) + (if (L >= 10) 1 else 0) + HeroLevelRules.heroicHit(L)
    fun monAc(L: Int) = MonsterLevelRules.ac(13, 1, L)
    fun weaponHitChance(L: Int) = chance(monAc(L) - toHit(L))

    fun warriorHit(L: Int) = (HeroLevelRules.MODEL_WEAPON + HeroLevelRules.modelStatMod(L) + HeroLevelRules.modelAbility(L) + W_ENCH_FLAT) *
        (1.0 + 0.05 * g(L)) * heroic(L) * mastery(L)
    fun warriorCd(L: Int) = ArmorRules.attackCooldown(W_CD.toFloat(), (W_SWIFT + ArmorRules.glovesHaste(3, g(L))).toFloat()).toDouble()
    fun warriorDps(L: Int) = weaponHitChance(L) * warriorHit(L) / warriorCd(L)

    fun magePool(L: Int) = (20 + 10 + 10) / 3 + CasterRules.MAGE_MAGIC + ArmorRules.cloakMagic(1, g(L)) + EnchantRules.manaWell(3)
    fun mageRegenPm(L: Int) = CasterRules.regenPm(List(6) { Triple(1, it == 5, g(L)) }, false)
    fun mageMagic(L: Int) = magePool(L) + FIGHT / CasterRules.regenInterval(AF20_INTERVAL.toFloat(), mageRegenPm(L))
    fun mageCasts(L: Int) = min(FIGHT / MM_CD, mageMagic(L) / MM_COST)
    fun mageDps(L: Int) = mageCasts(L) * MM_CAST * CasterRules.focusMult(g(L)) * heroic(L) * mastery(L) / FIGHT * CasterRules.spellBoost985(L)   // v7.92

    // ---- v7.62 Cleric and Necromancer (their own kits, ClassPowerRules) ----
    /** Magic over the fight: pool + regen (no Arcane Flow off-class). */
    fun magicOver(pool: Int, regenPm: Int) = pool + FIGHT / CasterRules.regenInterval(3f, regenPm)

    // Cleric ("battle priest"): Longsword with the Warrior's 4 enchants, STR raised, no Rage
    // (points go to Consecrate 20 + Radiant Mend 20), plate set + a Tome (no shield).
    const val CONS_TICK_DMG = 8.0            // consDmg(20) 6 + CHA 5 / 2
    const val CONS_UPTIME = 14.0 / 16.2      // 14 s zone, 16.2 s cooldown
    const val CONS_COST = 5.0
    const val MEND_HEAL = 53.0               // 8 + 2 x 20 + CHA 5
    const val MEND_COST = 3.0
    const val MEND_CD = 4.86
    fun clericMeleeHit(L: Int) = (HeroLevelRules.MODEL_WEAPON + HeroLevelRules.modelStatMod(L) + W_ENCH_FLAT) *
        (1.0 + 0.05 * g(L)) * heroic(L) * mastery(L)
    fun clericMelee(L: Int) = weaponHitChance(L) * clericMeleeHit(L) / warriorCd(L)
    fun clericCons(L: Int) = 2.0 * CONS_TICK_DMG * CONS_UPTIME * CasterRules.spellBoost985(L) * CasterRules.focusMult(g(L)) *   // v7.92
        ClassPowerRules.mult(ClassPowerRules.spellPm(ClassPowerRules.CLERIC, "Radiant")) * heroic(L) * mastery(L)
    fun clericDps(L: Int) = clericMelee(L) + clericCons(L)
    fun clericPool(L: Int) = (10 + 10 + 20) / 3 + ArmorRules.cloakMagic(3, g(L)) + EnchantRules.manaWell(3)
    fun clericMagic(L: Int) = magicOver(clericPool(L), CasterRules.regenPm(List(6) { Triple(3, it == 5, g(L)) }, false))
    /** Healing a second from Radiant Mend with the Magic Consecrate leaves. */
    fun clericHealPerSec(L: Int): Double {
        val left = clericMagic(L) - (FIGHT / 16.2) * CONS_COST
        val casts = min(FIGHT / MEND_CD, max(0.0, left) / MEND_COST)
        return casts * MEND_HEAL * CasterRules.focusMult(g(L)) * mastery(L) *
            ClassPowerRules.mult(ClassPowerRules.tomeHealPm(ClassPowerRules.CLERIC)) / FIGHT
    }

    // Necromancer: Summon Skeletons 20 + Shadow Bolt 20, INT 20, focus + Mana Well III,
    // light set + cloak, 5 skeletons up (3 re-summons a minute), Shadow Bolt with the rest.
    const val SKEL_SLOTS = 5
    const val RESUMMONS = 3.0
    const val SUMMON_COST = 5.0
    const val SB_HIT = 20.0                  // 5 + 20/2 + INT 5
    const val SB_ROT = 24.0                  // (1 + 20/6) a second for 6 s
    const val SB_COST = 4.0
    const val SB_CD = 2.03
    fun skelAvgDps(L: Int): Double {
        val ac = monAc(L) - HeroLevelRules.heroicHit(L)
        val war = chance(ac - 8) * 8 / 1.2
        val arc = chance(ac - 9) * 7 / 1.5
        val mag = 6 / 1.8
        return (war + arc + mag) / 3.0
    }
    fun necroSkel(L: Int) = SKEL_SLOTS * skelAvgDps(L) * CasterRules.focusMult(g(L)) * heroic(L) * mastery(L) *
        ClassPowerRules.mult(ClassPowerRules.summonDmgPm(ClassPowerRules.NECRO)) * CasterRules.SUMMON_DMG_BOOST   // v7.93
    fun necroPool(L: Int) = (20 + 10 + 10) / 3 + 2 + ArmorRules.cloakMagic(1, g(L)) + EnchantRules.manaWell(3)
    fun necroMagic(L: Int) = magicOver(necroPool(L), mageRegenPm(L))
    fun necroBolts(L: Int) = min(FIGHT / SB_CD, max(0.0, necroMagic(L) - RESUMMONS * SUMMON_COST) / SB_COST)
    fun necroSpell(L: Int) = necroBolts(L) * (SB_HIT + SB_ROT) * CasterRules.spellBoost985(L) * CasterRules.focusMult(g(L)) * heroic(L) * mastery(L) *   // v7.92
        ClassPowerRules.mult(ClassPowerRules.spellPm(ClassPowerRules.NECRO, "Necrotic")) / FIGHT
    fun necroDps(L: Int) = necroSkel(L) + necroSpell(L)

    // ---- survivability vs one same-level Skeleton (1 attack a second) ----
    fun heroAc(heavy: Boolean, L: Int): Int {
        val over = ArmorRules.totalOverAc(List(if (heavy) 7 else 6) { g(L) })
        return (if (heavy) 16 + 1 + 1 + 1 + 3 else 11 + 1 + 1 + 1) + over
    }
    fun heroBlock(heavy: Boolean, L: Int): Double =
        if (heavy) HeroLevelRules.modelBlock(L) else ArmorRules.blockPm(List(6) { 1 to g(L) }, 0, 0) / 1000.0
    fun heroHp(heavy: Boolean, L: Int): Double =
        HeroLevelRules.modelHp(L) - (if (heavy) 0 else 2 + ArmorRules.overHp(g(L)))   // light legs, no shield over-HP
    fun takenPerSec(heavy: Boolean, L: Int): Double =
        chance(heroAc(heavy, L) - MonsterLevelRules.atk(4, 1, L)) * MonsterLevelRules.dmg(5, 1, L) * (1.0 - heroBlock(heavy, L))
    fun secondsToDie(heavy: Boolean, L: Int) = heroHp(heavy, L) / takenPerSec(heavy, L)
    // v7.62: Cleric = plate set, no shield, Radiant Mend; Necro = light set (as the Mage).
    fun clericAc(L: Int) = heroAc(true, L) - 3 - (ArmorRules.totalOverAc(List(7) { g(L) }) - ArmorRules.totalOverAc(List(6) { g(L) }))
    fun clericBlock(L: Int) = ArmorRules.blockPm(List(6) { 3 to g(L) }, 0, ArmorRules.setBlockPm(3, 6)) / 1000.0
    fun clericHp(L: Int) = HeroLevelRules.modelHp(L) - ArmorRules.overHp(g(L))
    fun clericTaken(L: Int) = chance(clericAc(L) - MonsterLevelRules.atk(4, 1, L)) * MonsterLevelRules.dmg(5, 1, L) * (1.0 - clericBlock(L))
    /** Without healing, and -1 = healing outpaces one Skeleton. */
    fun clericSecondsToDie(L: Int) = clericHp(L) / clericTaken(L)
    fun clericSecondsToDieHealed(L: Int): Double { val net = clericTaken(L) - clericHealPerSec(L); return if (net <= 0) -1.0 else clericHp(L) / net }
    fun necroSecondsToDie(L: Int) = secondsToDie(false, L)
}
