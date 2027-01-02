package com.vortex.mmorpg

/**
 * v9.96: Shardfall Storm. Every 1-3 minutes (PvM/FFA arena) the sky
 * darkens for 3 seconds and 1-3 raw shards blast down onto the map.
 * Each fallen shard is guarded by 3 formidable Shard Guardians.
 * Host-authoritative online: the host rolls the sites and spawns the
 * guardians (mirrored to guests like every monster); every player
 * gets their own fallen shard on the ground, like other loot.
 */
object ShardfallStorm996 {
    const val MIN_EVERY = 60f        // seconds between storms, low end
    const val MAX_EVERY = 180f       // seconds between storms, high end
    const val DARK_SECONDS = 3f      // sky darkens this long
    const val MIN_SHARDS = 1
    const val MAX_SHARDS = 3
    const val GUARDIANS_PER_SHARD = 3
    const val SITE_MIN_DIST = 450f   // blast sites land this far from the host hero...
    const val SITE_MAX_DIST = 1150f  // ...to this far, so the event is findable
    const val SITE_SEPARATION = 650f // sites keep apart from each other
    const val CRATER_SECONDS = 45f   // blast crater glow lingers
    // Shard Guardians: formidable, well past a corrupted carrier.
    const val GUARD_LEVEL_BONUS = 3
    const val GUARD_HP_MULT = 2.5f   // v10.01: lowered from 4f (Matthew: guardian HP too high)
    const val GUARD_DMG_MULT = 1.6f
    const val GUARD_ATK_BONUS = 4
    const val GUARD_AC_BONUS = 4
    const val GUARD_WIS_BONUS = 3
    const val GUARD_SPEED_MULT = 1.1f
    const val GUARD_BITE_CD_MULT = 0.8f
    const val GUARD_TAKEN_MULT = 0.75f
    const val GUARD_XP_MULT = 3
    const val GUARD_COIN_MULT = 3
    /** Guardian bodies, rotated per site: tank, flyer, crystal crawler. */
    val GUARD_TYPES = arrayOf("OBSIDIAN_GOLEM", "GARGOYLE", "SHARD")
    fun nextEvery(rnd: kotlin.random.Random = kotlin.random.Random): Float =
        MIN_EVERY + rnd.nextFloat() * (MAX_EVERY - MIN_EVERY)
    fun shardCount(rnd: kotlin.random.Random = kotlin.random.Random): Int =
        MIN_SHARDS + rnd.nextInt(MAX_SHARDS - MIN_SHARDS + 1)
    /** When each shard lands inside the 3s darkness (staggered blasts). */
    fun landAt(index: Int): Float = 0.7f + index * 0.8f
}
