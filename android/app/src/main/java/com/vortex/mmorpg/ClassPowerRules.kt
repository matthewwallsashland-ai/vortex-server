package com.vortex.mmorpg

import kotlin.math.max

/**
 * v7.62 class power: what makes a Cleric and a Necromancer hit as hard as a
 * Mage or a Warrior (CasterModel, Lv20-100). Pure rules (no Android), tested on a PC.
 * Only your own class counts (class name as in HeroClass); permille bonuses.
 *
 *  Necromancer - Bone Lord: your summons (skeletons, wolves, images,
 *    charmed monsters) deal +NECRO_SUMMON_DMG_PM damage and have +NECRO_SUMMON_HP_PM
 *    HP; your Necrotic spells deal +NECRO_NECROTIC_PM.
 *  Cleric - Holy Wrath: your Radiant spells deal +CLERIC_RADIANT_PM. (A Tome's healing
 *    stays +10%: Radiant Mend already out-heals a same-level Skeleton.)
 * These stack (multiply) with spell power, Mastery and Heroic.
 */
object ClassPowerRules {
    const val NECRO = "NECROMANCER"
    const val CLERIC = "CLERIC"
    const val NECRO_SUMMON_DMG_PM = 1600
    const val NECRO_SUMMON_HP_PM = 500
    const val NECRO_NECROTIC_PM = 500
    const val CLERIC_RADIANT_PM = 100
    const val CLERIC_TOME_HEAL_PM = 100

    fun mult(pm: Int): Double = 1.0 + max(0, pm) / 1000.0
    /** Damage bonus for a spell of this school cast by this class. */
    fun spellPm(cls: String?, school: String?): Int = when {
        school == null -> 0
        cls == NECRO && school == "Necrotic" -> NECRO_NECROTIC_PM
        cls == CLERIC && school == "Radiant" -> CLERIC_RADIANT_PM
        else -> KitRules.spellPm(cls, school)   // v7.67 Druid: Earth / Venom
    }
    fun summonDmgPm(cls: String?): Int = if (cls == NECRO) NECRO_SUMMON_DMG_PM else if (cls == KitRules.RANGER) KitRules.RANGER_PET_PM else 0
    fun summonHpPm(cls: String?): Int = if (cls == NECRO) NECRO_SUMMON_HP_PM else if (cls == KitRules.RANGER) KitRules.RANGER_PET_PM else 0
    /** Tome healing bonus (permille). */
    fun tomeHealPm(cls: String?): Int = if (cls == CLERIC) CLERIC_TOME_HEAL_PM else CasterRules.TOME_HEAL_PM
    /** "+160%" */
    fun pctText(pm: Int): String = "+" + (pm / 10) + "%"
}
