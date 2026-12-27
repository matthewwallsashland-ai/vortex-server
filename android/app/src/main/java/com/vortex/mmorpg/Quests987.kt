package com.vortex.mmorpg

import android.graphics.Color
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * v9.87: QUESTS. A contract board in MENU > QUESTS: three daily contracts
 * and two weekly contracts, regenerated deterministically from the date so
 * every phone (and every relaunch) sees the same board for the same day.
 * Kill / collect / explore / boss / world-boss objectives; progress is
 * personal, so solo and online (host or guest) all count the same way.
 * Rewards auto-claim on completion: coins, XP, raw shards, Essence,
 * Shard Dust and forced gear drops, scaled with hero level.
 */
object Quests987 {
    const val MAX_ACTIVE = 5

    enum class Kind { KILL, COLLECT_SHARD, COLLECT_COIN, EXPLORE, BOSS, WORLD_BOSS }
    enum class Period { DAILY, WEEKLY }

    data class Def(
        val id: String,
        val period: Period,
        val kind: Kind,
        val title: String,
        val objective: String,
        val target: Int,
        val mapOrdinal: Int,          // -1 = any map; EXPLORE with target > 1 = distinct maps
        val coins: Int,
        val xp: Int,
        val shards: Int,
        val essence: Int,
        val dust: Int,
        val gear: Int,
        val gearTier: Int,
        val color: Int
    ) {
        val map: ArenaMap? get() = if (mapOrdinal < 0) null else GameModeRules.mapByOrdinal(mapOrdinal)
    }

    /** An accepted quest. [aux] holds visited map ordinals for distinct-map explore quests. */
    data class Active(val id: String, var progress: Int = 0, val aux: MutableSet<Int> = mutableSetOf())

    fun today(): Long = LocalDate.now().toEpochDay()
    fun thisWeek(): Long = (today() + 3) / 7   // weeks roll over on Monday

    private fun pvmMaps(): List<ArenaMap> = ArenaMap.values().filter { !it.isInvasionMap() }

    private fun theMap(map: ArenaMap): String = if (map.label.startsWith("The ")) map.label else "the " + map.label

    /** The whole board for a day/week: 3 daily + 2 weekly. */
    fun board(day: Long = today(), week: Long = thisWeek()): List<Def> =
        (0..2).map { daily(day, it) } + (0..1).map { weekly(week, it) }

    fun defById(id: String): Def? {
        val parts = id.split("_")
        if (parts.size != 2) return null
        val slot = parts[1].toIntOrNull() ?: return null
        return when {
            parts[0].startsWith("D") -> parts[0].drop(1).toLongOrNull()?.let { if (slot in 0..2) daily(it, slot) else null }
            parts[0].startsWith("W") -> parts[0].drop(1).toLongOrNull()?.let { if (slot in 0..1) weekly(it, slot) else null }
            else -> null
        }
    }

    fun isExpired(def: Def, day: Long = today(), week: Long = thisWeek()): Boolean {
        val key = def.id.substring(1, def.id.indexOf('_')).toLongOrNull() ?: return true
        return if (def.period == Period.DAILY) key != day else key != week
    }

    private fun daily(day: Long, slot: Int): Def {
        val rnd = Random(day * 7919L + slot * 104729L + 987L)
        val maps = pvmMaps()
        val map = maps[rnd.nextInt(maps.size)]
        val id = "D" + day + "_" + slot
        return when (slot) {
            0 -> {
                val n = 20 + rnd.nextInt(16)
                Def(id, Period.DAILY, Kind.KILL, "Cull " + theMap(map),
                    "Slay " + n + " monsters on " + map.label, n, map.ordinal,
                    120, 300, 0, 0, 6, 0, 0, Color.rgb(0xFF, 0x9A, 0x4A))
            }
            1 -> when (rnd.nextInt(3)) {
                0 -> Def(id, Period.DAILY, Kind.COLLECT_SHARD, "Shard Prospector",
                    "Pick up 2 raw shards", 2, -1,
                    100, 250, 1, 1, 4, 0, 0, Color.rgb(0xC0, 0xF0, 0xFF))
                1 -> Def(id, Period.DAILY, Kind.COLLECT_COIN, "Hull Tithe",
                    "Pick up 150 coins from the ground", 150, -1,
                    100, 250, 0, 1, 6, 0, 0, Color.rgb(0xF2, 0xCC, 0x33))
                else -> Def(id, Period.DAILY, Kind.EXPLORE, "Scout " + theMap(map),
                    "Travel to " + map.label + " (vote in MENU > COUNCIL)", 1, map.ordinal,
                    80, 200, 0, 0, 8, 0, 0, Color.rgb(0x8A, 0xEE, 0xAA))
            }
            else -> if (rnd.nextBoolean()) {
                Def(id, Period.DAILY, Kind.BOSS, "Boss Hunter",
                    "Slay 1 boss (any map)", 1, -1,
                    200, 500, 1, 2, 8, 1, 1, Color.rgb(0xFF, 0x6B, 0x6B))
            } else {
                val n = 35 + rnd.nextInt(16)
                Def(id, Period.DAILY, Kind.KILL, "The Daily Grind",
                    "Slay " + n + " monsters anywhere", n, -1,
                    140, 350, 0, 1, 8, 0, 0, Color.rgb(0xFF, 0x9A, 0x4A))
            }
        }
    }

    private fun weekly(week: Long, slot: Int): Def {
        val rnd = Random(week * 15485863L + slot * 32452843L + 987L)
        val maps = pvmMaps()
        val map = maps[rnd.nextInt(maps.size)]
        val id = "W" + week + "_" + slot
        return if (slot == 0) {
            if (rnd.nextBoolean()) {
                Def(id, Period.WEEKLY, Kind.KILL, "War of Attrition",
                    "Slay 200 monsters anywhere this week", 200, -1,
                    600, 2000, 2, 5, 25, 1, 2, Color.rgb(0xFF, 0x8A, 0x3A))
            } else {
                Def(id, Period.WEEKLY, Kind.KILL, "Purge " + theMap(map),
                    "Slay 120 monsters on " + map.label + " this week", 120, map.ordinal,
                    600, 2000, 2, 5, 25, 1, 2, Color.rgb(0xFF, 0x8A, 0x3A))
            }
        } else when ((week + rnd.nextInt(3)).mod(3)) {
            0 -> Def(id, Period.WEEKLY, Kind.WORLD_BOSS, "Kingslayer",
                "Help bring down 1 world boss (wakes ~every 15 min)", 1, -1,
                800, 3000, 3, 8, 30, 2, 3, Color.rgb(0xB0, 0x6B, 0xFF))
            1 -> Def(id, Period.WEEKLY, Kind.BOSS, "Trophy Wall",
                "Slay 5 bosses this week", 5, -1,
                700, 2500, 2, 6, 25, 1, 2, Color.rgb(0xFF, 0x6B, 0x6B))
            else -> Def(id, Period.WEEKLY, Kind.EXPLORE, "Chart the Shardfall",
                "Visit 4 different maps this week", 4, -1,
                500, 1800, 2, 4, 20, 1, 2, Color.rgb(0x8A, 0xEE, 0xAA))
        }
    }

    // ---- rewards scale with hero level so contracts stay worth doing ----
    fun levelMult(level: Int): Double = 1.0 + max(0, level - 1) * 0.12
    fun coinsFor(def: Def, level: Int): Int = (def.coins * levelMult(level)).roundToInt()
    fun xpFor(def: Def, level: Int): Int = (def.xp * levelMult(level)).roundToInt()

    fun rewardText(def: Def, level: Int): String {
        val parts = ArrayList<String>()
        parts.add(coinsFor(def, level).toString() + "c")
        parts.add(xpFor(def, level).toString() + " XP")
        if (def.shards > 0) parts.add(def.shards.toString() + " shard" + if (def.shards > 1) "s" else "")
        if (def.essence > 0) parts.add(def.essence.toString() + " Essence")
        if (def.dust > 0) parts.add(def.dust.toString() + " Dust")
        if (def.gear > 0) parts.add(def.gear.toString() + " gear drop" + if (def.gear > 1) "s" else "")
        return parts.joinToString(" · ")
    }

    // ---- persistence: "id:progress:auxOrdinalsCsv;..." ----
    fun encode(active: List<Active>): String =
        active.joinToString(";") { it.id + ":" + it.progress + ":" + it.aux.joinToString(",") }

    fun decode(s: String?): MutableList<Active> {
        val out = ArrayList<Active>()
        if (s.isNullOrEmpty()) return out
        for (e in s.split(";")) {
            val f = e.split(":")
            if (f.size < 2 || defById(f[0]) == null) continue
            val aux = if (f.size > 2 && f[2].isNotEmpty())
                f[2].split(",").mapNotNull { it.toIntOrNull() }.toMutableSet() else mutableSetOf()
            out.add(Active(f[0], (f[1].toIntOrNull() ?: 0).coerceAtLeast(0), aux))
        }
        return out
    }
}
