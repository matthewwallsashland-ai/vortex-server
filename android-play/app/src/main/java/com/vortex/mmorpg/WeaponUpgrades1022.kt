package com.vortex.mmorpg

/**
 * v10.22 weapon upgrades, all of them in one place:
 *  - +levels: the Blacksmith forge (GearRules, +5% damage a level).
 *  - Infuse tiers: infusing the same affinity again raises the
 *    infusion I -> V; each tier strengthens the on-hit effect.
 *  - Sets: weapons can roll a named set like armor and count
 *    toward its 2/4/6-piece bonuses when equipped.
 *  - Mastery: per-kind mastery now runs to Lv30 with named ranks.
 *  - Sockets: rarity grants gem sockets (Common 0 .. God 5); a
 *    socketed raw shard adds flat damage on every weapon hit.
 *  - Awakened: a +10 weapon with mastery 10+ and infusion tier
 *    III+ can awaken for +25% weapon damage and a white-gold aura.
 * Pure rules (no Android), tested on a PC.
 */
object WeaponUpgrades1022 {
    const val MAX_INFUSE_TIER = 5
    /** Shards to reach a tier: I costs 1, II costs 2, ... V costs 5. */
    fun infuseCostShards(nextTier: Int) = nextTier.coerceIn(1, MAX_INFUSE_TIER)
    /** On-hit effect strength by infusion tier: I x1, III x2, V x3. */
    fun infuseMult(tier: Int): Float = 1f + 0.5f * (tier.coerceIn(1, MAX_INFUSE_TIER) - 1)
    fun tierName(tier: Int) = arrayOf("", "I", "II", "III", "IV", "V")[tier.coerceIn(0, MAX_INFUSE_TIER)]

    /** Gem sockets by rarity (Common .. God). */
    val SOCKETS = intArrayOf(0, 1, 1, 2, 2, 3, 3, 4, 5)
    fun sockets(rarity: Int) = SOCKETS[rarity.coerceIn(0, SOCKETS.lastIndex)]
    /** Flat damage each socketed shard adds per weapon hit (before speed scaling). */
    const val SOCKET_DMG = 2

    const val MASTERY_CAP = 30
    fun masteryRank(lv: Int): String = when {
        lv >= 30 -> "Grandmaster"; lv >= 25 -> "Master"; lv >= 20 -> "Expert"
        lv >= 15 -> "Veteran"; lv >= 10 -> "Adept"; lv >= 5 -> "Trained"; else -> "Novice"
    }

    const val AWAKEN_FORGE = 10
    const val AWAKEN_MASTERY = 10
    const val AWAKEN_INFUSE_TIER = 3
    const val AWAKEN_DUST = 200   // v10.29 (was 250)
    const val AWAKEN_ESSENCE = 35   // v10.29 (was 50)
    const val AWAKEN_DMG_PCT = 25
    fun canAwaken(forgeLv: Int, masteryLv: Int, infuseTier: Int) =
        forgeLv >= AWAKEN_FORGE && masteryLv >= AWAKEN_MASTERY && infuseTier >= AWAKEN_INFUSE_TIER
    fun awakenedDamage(dmg: Int, awakened: Boolean) =
        if (!awakened || dmg <= 0) dmg else dmg + (dmg * AWAKEN_DMG_PCT + 99) / 100
}
