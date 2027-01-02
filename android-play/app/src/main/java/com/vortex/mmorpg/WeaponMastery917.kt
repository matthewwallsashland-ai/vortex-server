package com.vortex.mmorpg

import android.graphics.Color
import kotlin.math.sqrt

/** v9.17 weapon overhaul rules: mastery, specials, combo, elements, dual wield, legendaries. */
object WeaponMastery917 {
    const val MAX_MASTERY = 30   // v10.22: mastery ranks to Grandmaster
    const val SPECIAL_EVERY = 5
    const val COMBO_WINDOW = 1.4f
    const val LEGENDARY_CHANCE = 0.004f // per weapon kill

    fun levelForXp(xp: Int): Int {
        var lv = 0; var need = 25; var rest = xp
        while (lv < MAX_MASTERY && rest >= need) { rest -= need; lv++; need = 25 + lv * 20 }
        return lv
    }
    fun dmgBonus(masteryLv: Int) = masteryLv / 2                 // +1 dmg per 2 mastery levels
    fun speedMult(masteryLv: Int) = 1f + minOf(masteryLv, 20) * 0.015f   // v10.22: speed caps at +30% (Lv20); damage keeps growing to 30
    fun comboMult(combo: Int) = if (combo % 3 == 0 && combo > 0) 1.5f else 1f
    fun specialMult(masteryLv: Int) = 1.6f + masteryLv * 0.03f

    fun specialName(kind: WeaponKind): String = when (kind) {
        WeaponKind.BLADE -> "SPIN CLEAVE"; WeaponKind.DAGGER -> "DASH-STAB"
        WeaponKind.AXE -> "EXECUTIONER CHOP"; WeaponKind.BLUNT -> "QUAKE SMASH"
        WeaponKind.POLEARM -> "IMPALING LUNGE"; WeaponKind.BOW -> "PIERCING VOLLEY"
        WeaponKind.CROSSBOW -> "SIEGE BOLT"; WeaponKind.STAFF -> "ARCANE NOVA"
        WeaponKind.SHIELD -> "SHIELD CHARGE"; WeaponKind.WHIP -> "WHIP VORTEX"
        WeaponKind.SLING -> "STONE RAIN"; WeaponKind.BLOWGUN -> "VENOM BURST"
        WeaponKind.RING -> "CHAKRAM STORM"
    }

    data class Element(val name: String, val color: Int, val desc: String)
    val ELEMENTS = listOf(
        Element("Ember", Color.rgb(0xFF,0x6B,0x30), "burns"),
        Element("Frost", Color.rgb(0x7F,0xDB,0xFF), "slows"),
        Element("Storm", Color.rgb(0xFF,0xE0,0x4A), "chains lightning"),
        Element("Venom", Color.rgb(0x7F,0xFF,0x5A), "poisons"),
        Element("Radiant", Color.rgb(0xFF,0xF2,0xB0), "smiles on the undead, heals you"),
        Element("Void", Color.rgb(0xB0,0x6B,0xFF), "weakens"),
        Element("Thunder", Color.rgb(0xFF,0xC0,0x40), "knocks back"),
        Element("Necrotic", Color.rgb(0x5A,0xE0,0x8A), "drains life"),
        Element("Blood", Color.rgb(0xE0,0x30,0x40), "bleeds"),
        Element("Glass", Color.rgb(0xC0,0xF0,0xFF), "bonus damage every hit, doubled on crits"),
        Element("Ash", Color.rgb(0xB0,0xA8,0x98), "blinds"),
        Element("Tide", Color.rgb(0x40,0xA0,0xFF), "pushes and slows"),
        Element("Thorn", Color.rgb(0x50,0xC0,0x50), "roots"),
        Element("Shadow", Color.rgb(0x80,0x70,0xB0), "stuns briefly"),
        Element("Time", Color.rgb(0xE0,0xD0,0xFF), "slows hard"),
        Element("Luck", Color.rgb(0xFF,0xD7,0x00), "sometimes strikes twice")
    )
    fun elementFor(w: Weapon): Element = when (w) {
        Weapon.FIRE_ROD -> ELEMENTS[0]; Weapon.FROST_SCEPTER -> ELEMENTS[1]
        Weapon.STORM_WAND -> ELEMENTS[2]; Weapon.BLOWGUN -> ELEMENTS[3]
        Weapon.SCYTHE -> ELEMENTS[7]; Weapon.SPELLBLADE -> ELEMENTS[5]
        else -> ELEMENTS[(w.ordinal * 7 + w.kind.ordinal * 3) % ELEMENTS.size]
    }

    data class Legendary(val name: String, val title: String, val critDesc: String)
    val LEGENDARIES = listOf(
        Legendary("Stormcaller", "Blade of the Tempest", "crits call lightning on nearby foes"),
        Legendary("Soulreaper", "Harvester of the Fallen", "crits drain a burst of life"),
        Legendary("Dawnbreaker", "First Light of Veyra", "crits explode in radiant light"),
        Legendary("Voidmaw", "It Hungers", "crits tear a void rift that pulls foes in"),
        Legendary("Kingsbane", "Regicide in Steel", "crits deal massive bonus damage to bosses"),
        Legendary("Winterheart", "The Cold That Waits", "crits freeze foes solid"),
        Legendary("Emberlord", "Crown of Cinders", "crits ignite the ground"),
        Legendary("Luckbringer", "Fortune's Own", "crits shower coins")
    )
    fun legendaryDmg(base: Int) = maxOf(2, (base * 0.75f).toInt())
    fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Float { val dx=x2-x1; val dy=y2-y1; return sqrt(dx*dx+dy*dy) }
}
