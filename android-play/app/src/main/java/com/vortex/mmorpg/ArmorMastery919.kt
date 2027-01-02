package com.vortex.mmorpg

import android.graphics.Color

/** v9.19 armor overhaul rules: mastery, set powers, elements, reactive, overcharge, legendaries. No durability. */
object ArmorMastery919 {
    const val MAX_MASTERY = 20
    const val LEGENDARY_CHANCE = 0.004f        // per kill while wearing armor (boss kill: 10x)
    const val OVERCHARGE_MAX = 100f
    const val REACTIVE_CHANCE = 0.15f
    const val UNBREAKABLE_CD = 90f
    const val PHOENIX_CD = 180f

    fun levelForXp(xp: Int): Int {
        var lv = 0; var need = 25; var rest = xp
        while (lv < MAX_MASTERY && rest >= need) { rest -= need; lv++; need = 25 + lv * 20 }
        return lv
    }
    fun weightName(w: Int) = when (w) { 1 -> "Light"; 2 -> "Medium"; 3 -> "Heavy"; else -> "No" }
    // Mastery benefits (only the dominant worn weight applies; see GameView dominantArmorWeight919)
    fun lightDodge(lv: Int) = lv * 0.004f            // up to +8% dodge
    fun lightMove(lv: Int) = lv * 0.003f             // up to +6% move speed
    fun mediumBlockPm(lv: Int) = lv * 4              // up to +8% block (permille)
    fun heavyCutPct(lv: Int) = lv / 2                // up to 10% damage reduction
    fun heavyKnockResist(lv: Int) = (lv * 0.03f).coerceAtMost(0.6f)  // up to 60% less knockback taken

    // Set powers at 2/4/6 matching pieces (in addition to existing ArmorRules set bonuses)
    fun setPowerText(w: Int, count: Int): String = when (w) {
        1 -> when { count >= 6 -> "Shadow Step: hits may blink you aside, negating damage"; count >= 4 -> "Shadow Step proc chance up"; count >= 2 -> "Shadow Step: chance to dodge a hit entirely"; else -> "" }
        2 -> when { count >= 6 -> "Thorns Aura: nearby foes take damage every second"; count >= 4 -> "Thorns Aura stronger"; count >= 2 -> "Thorns Aura: nearby foes take damage"; else -> "" }
        3 -> when { count >= 6 -> "Unbreakable: absorb a killing blow (shorter cooldown)"; count >= 4 -> "Unbreakable cooldown shorter"; count >= 2 -> "Unbreakable: absorb a killing blow"; else -> "" }
        else -> ""
    }
    fun shadowStepChance(count: Int) = when { count >= 6 -> 0.20f; count >= 4 -> 0.14f; count >= 2 -> 0.08f; else -> 0f }
    fun thornsAuraDmg(count: Int, heroLv: Int) = if (count < 2) 0 else 1 + heroLv / 3 + (if (count >= 4) 2 else 0) + (if (count >= 6) 3 else 0)
    fun unbreakableCd(count: Int) = when { count >= 6 -> 45f; count >= 4 -> 65f; else -> UNBREAKABLE_CD }

    data class Element(val name: String, val color: Int, val desc: String, val resistElem: Int) // resistElem: 1 fire, 2 frost, 0 none
    val ELEMENTS = listOf(
        Element("Ember", Color.rgb(0xFF,0x6B,0x30), "resists fire, burns attackers", 1),
        Element("Frost", Color.rgb(0x7F,0xDB,0xFF), "resists frost, slows attackers", 2),
        Element("Storm", Color.rgb(0xFF,0xE0,0x4A), "zaps attackers with lightning", 0),
        Element("Venom", Color.rgb(0x7F,0xFF,0x5A), "poisons attackers", 0),
        Element("Radiant", Color.rgb(0xFF,0xF2,0xB0), "slowly heals you, smites undead attackers", 0),
        Element("Void", Color.rgb(0xB0,0x6B,0xFF), "weakens attackers", 0),
        Element("Thunder", Color.rgb(0xFF,0xC0,0x40), "knocks attackers back", 0),
        Element("Necrotic", Color.rgb(0x5A,0xE0,0x8A), "drains attackers to heal you", 0),
        Element("Blood", Color.rgb(0xE0,0x30,0x40), "bleeds attackers", 0),
        Element("Glass", Color.rgb(0xC0,0xF0,0xFF), "shards cut attackers", 0),
        Element("Ash", Color.rgb(0xB0,0xA8,0x98), "blinds attackers", 1),
        Element("Tide", Color.rgb(0x40,0xA0,0xFF), "pushes and slows attackers", 2),
        Element("Thorn", Color.rgb(0x50,0xC0,0x50), "roots attackers", 0),
        Element("Shadow", Color.rgb(0x80,0x70,0xB0), "stuns attackers briefly", 0),
        Element("Time", Color.rgb(0xE0,0xD0,0xFF), "slows attackers hard", 0),
        Element("Luck", Color.rgb(0xFF,0xD7,0x00), "sometimes negates a hit and showers coins", 0)
    )
    fun elementFor(a: Armor): Element = when (a) {
        Armor.EMBER_CLOAK, Armor.DRAGONSCALE_MAIL -> ELEMENTS[0]
        Armor.SHADOW_TUNIC, Armor.PHANTOM_CLOAK -> ELEMENTS[13]
        Armor.ARCANE_ROBES, Armor.STARLIGHT_CLOAK -> ELEMENTS[5]
        Armor.VORTEX_PLATE -> ELEMENTS[2]
        else -> ELEMENTS[(a.ordinal * 5 + a.weight * 3 + a.slot.ordinal) % ELEMENTS.size]
    }
    const val ELEM_RESIST_PCT = 25

    data class Legendary(val name: String, val title: String, val desc: String)
    val LEGENDARIES = listOf(
        Legendary("Aegis of the Hollow King", "It Remembers the Throne", "hits on you have a chance to be fully negated"),
        Legendary("Phoenix Mantle", "Ashes Are Just a Beginning", "revive once at half HP instead of dying"),
        Legendary("Winterheart Aegis", "The Cold That Waits", "attackers are frozen and slowed"),
        Legendary("Emberlord Plate", "Crown of Cinders", "attackers ignite; you resist fire"),
        Legendary("Stormcaller Mail", "The Tempest Wears You", "lightning strikes your attackers"),
        Legendary("Soulreaper Shroud", "Harvester of the Fallen", "kills heal you"),
        Legendary("Dawnbreaker Vestments", "First Light of Veyra", "undead near you burn; you slowly heal"),
        Legendary("Voidmaw Carapace", "It Hungers", "attackers are pulled in and weakened")
    )
}
