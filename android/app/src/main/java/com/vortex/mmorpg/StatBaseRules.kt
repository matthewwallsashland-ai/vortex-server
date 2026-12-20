package com.vortex.mmorpg

/**
 * v8.54: stats start at 0 (cap 20). Pure math for the one-time save migration and the
 * requirement rescale, no Android types.
 */
object StatBaseRules {
    const val OLD_BASE = 10
    const val BASE1 = 1                     // v8.53 base
    const val NEW_BASE = 0                  // v8.54 base
    const val SHIFT = OLD_BASE - NEW_BASE   // 10 (base-10 scale -> base 0)
    const val SHIFT_FROM_BASE1 = BASE1 - NEW_BASE   // 1 (v8.53 base-1 scale -> base 0)
    /** Base 0 + 20 points of investment. */
    const val NEW_CAP = 20

    val STAT_KEYS = listOf("stat_str", "stat_dex", "stat_con", "stat_int", "stat_wis", "stat_cha", "stat_luck", "stat_grace")

    /** Base-10 stat -> base 0. */
    fun migrateStat(old: Int) = (old - SHIFT).coerceAtLeast(NEW_BASE)
    /** v8.53 base-1 stat -> base 0. */
    fun migrateFromBase1(v: Int) = (v - SHIFT_FROM_BASE1).coerceAtLeast(NEW_BASE)
    /** Base-0 stat -> the old base-10 value it corresponds to (for comparisons / checks). */
    fun toOldScale(v: Int) = v + SHIFT

    /** Requirement written on the old 10-based scale -> base 0. Old req <= 10 meant no investment. */
    fun rescaleReq(oldReq: Int) = if (oldReq <= OLD_BASE) 0 else (oldReq - SHIFT).coerceAtLeast(NEW_BASE)

    fun spent(stats: List<Int>, base: Int) = stats.sumOf { (it - base).coerceAtLeast(0) }
}
