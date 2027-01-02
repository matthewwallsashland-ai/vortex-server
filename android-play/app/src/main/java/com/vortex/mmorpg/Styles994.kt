package com.vortex.mmorpg

/**
 * v9.94: fighting-style archetypes for regular monsters, on top of each
 * monster's own named ability and its 2 attack spells / 2 attack skills.
 * The style is derived from the monster type (name and stats), so every
 * phone agrees without syncing it. Bosses keep their bespoke kits.
 */
object Styles994 {
    const val BRUTE = 0
    const val SKIRMISHER = 1
    const val CASTER = 2
    const val SNIPER = 3
    const val ASSASSIN = 4
    const val GUARDIAN = 5
    const val SWARM = 6
    const val TRICKSTER = 7

    val NAMES = arrayOf("Brute", "Skirmisher", "Caster", "Sniper", "Assassin", "Guardian", "Swarm", "Trickster")

    fun of(typeName: String, maxHp: Int, speed: Float, attackBonus: Int): Int {
        val n = typeName
        return when {
            n.contains("MAGE") || n.contains("WITCH") || n.contains("HAG") || n.contains("SIREN") ||
                n.contains("CULTIST") || n.contains("WISP") || n.contains("SPRITE") || n.contains("TIDECALLER") ||
                n.contains("BANSHEE") || n.contains("WRAITH") -> CASTER
            n.contains("ARCHER") || n.contains("HORNET") || n.contains("CROW") -> SNIPER
            n.contains("PANTHER") || n.contains("GHOST") || n.contains("VAMPIRE") || n.contains("REAPER") -> ASSASSIN
            n.contains("TURTLE") || n.contains("ARMOR") || n.contains("WARDEN") || n.contains("KEEPER") -> GUARDIAN
            n.contains("HOUND") || n.contains("WOLF") || n.contains("DOG") || n.contains("SPIDERLING") ||
                n.contains("BAT") || n.contains("RAT") -> SWARM
            n.contains("DOLL") || n.contains("MIRROR") || n.contains("CLOCK") || n.contains("CUSTOMS") ||
                n.contains("BUTLER") || n.contains("BRIDE") -> TRICKSTER
            maxHp >= 90 || n.contains("GOLEM") || n.contains("TROLL") || n.contains("BEAR") ||
                n.contains("BRUTE") || n.contains("GIANT") || n.contains("YETI") -> BRUTE
            speed >= 165f -> SKIRMISHER
            attackBonus >= 6 -> ASSASSIN
            else -> Math.floorMod(n.hashCode(), 8)
        }
    }
}
