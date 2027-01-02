package com.vortex.mmorpg

/** v8.02 poison damage type tuning. */
object PoisonRules {
    // Which class owns each new poison ability (by enum name).
    fun spellFor(n: String, k: String): Boolean = when (n) { "VENOM_BOLT" -> k == "ROGUE" || k == "RANGER"; "NOXIOUS_CLOUD" -> k == "NECROMANCER" || k == "DRUID"; "MEND_ALLY" -> k == "PALADIN" || k == "DRUID"; else -> false }
    fun skillFor(n: String, k: String): Boolean = when (n) { "VENOM_STRIKE" -> k == "ROGUE" || k == "RANGER"; "TOXIC_BLADES" -> k == "NECROMANCER" || k == "DRUID"; else -> false }
    // Druid and Ranger get the poison abilities too (added in HeroClass via extra sets below).
    val DRUID_SPELL = "NOXIOUS_CLOUD"
    val DRUID_SKILL = "TOXIC_BLADES"
    val RANGER_SPELL = "VENOM_BOLT"
    val RANGER_SKILL = "VENOM_STRIKE"

    /** Poison lasts this long (seconds). */
    const val TIME = 6f
    /** Player poison damage per second on a monster. */
    fun tick(lv: Int) = 2 + lv / 2
    /** Venom Bolt / Venom Strike direct hit. */
    fun hit(lv: Int) = 4 + lv
    /** Noxious Cloud radius. */
    fun cloudRadius(lv: Int) = 180f + 4f * lv
    /** Toxic Blades duration. */
    fun bladesTime(lv: Int) = 12f + lv

    /** Monsters that poison the hero. */
    fun monsterPoisons(typeName: String) = typeName == "DEMON_SPIDER" || typeName == "CRYPT_SPIDER" || typeName == "BOG_TOAD" || typeName == "SPECTRAL_SERPENT"
    const val HERO_POISON_TIME = 6f
    /** Hero poison damage per second, before Poison Resist. */
    fun heroTick(monsterLevel: Int) = 1 + monsterLevel / 3
}
