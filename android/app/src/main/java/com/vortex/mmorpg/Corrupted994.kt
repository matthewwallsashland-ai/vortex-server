package com.vortex.mmorpg

/**
 * v9.94: corrupted shard-carriers. A regular monster's shard drop is rolled
 * when it spawns (same chance as the old on-death roll: spree, Luck and map
 * loot included). If it will drop a shard, the shard has already warped it:
 * much stronger, visibly corrupted, and the shard is guaranteed on death.
 * Bosses keep their old on-death roll and are never carriers.
 */
object Corrupted994 {
    const val HP_MULT = 2.5f        // max HP
    const val DMG_MULT = 1.75f      // bite and special damage
    const val ATK_BONUS = 3         // accuracy
    const val AC_BONUS = 3          // armor class
    const val WIS_BONUS = 2         // magic defense
    const val SPEED_MULT = 1.15f    // move speed
    const val BITE_CD_MULT = 0.75f  // attacks ~33% faster
    const val TAKEN_MULT = 0.8f     // takes 20% less damage
    const val XP_MULT = 2           // reward for the harder kill
    const val COIN_MULT = 2
}
