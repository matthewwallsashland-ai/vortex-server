package com.vortex.mmorpg

import android.graphics.Color
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * v9.87: QUESTS. v9.90: THREE endless random quest slots (Matthew:
 * "3 slots for quests that keep showing up"). v10.00: the daily and
 * weekly quests return as NEW slots alongside them — 3 random +
 * 3 daily + 2 weekly = 8 slots, always filled and always tracked,
 * no accepting. Completing a random quest claims its reward and a
 * brand-new random quest immediately takes that slot; abandoning a
 * random quest rerolls its slot the same way. Daily/weekly quests
 * stay DONE in their slot until the day/week rolls over, then the
 * new period's quest takes the slot; they cannot be rerolled.
 *
 * A random quest is generated deterministically from its seed, which is
 * stored in its id ("R<seed>"), so a saved slot reconstructs exactly.
 * Kill / collect / explore / boss / world-boss objectives; progress is
 * personal, so solo and online (host or guest) all count the same way.
 * Rewards auto-claim on completion: coins, XP, raw shards, Essence,
 * Shard Dust and forced gear drops, scaled with hero level.
 *
 * Daily/weekly ids are "D<day>_<slot>" / "W<week>_<slot>", generated
 * deterministically from the date, so every phone sees the same
 * daily/weekly board. Slot order is fixed: random x3, daily x3,
 * weekly x2 — saves from the 3-slot era keep their random quests
 * and progress exactly, with the daily/weekly slots appended.
 */
object Quests987 {
    /** v10.00: 3 endless random slots + 3 daily + 2 weekly, always filled. */
    const val RANDOM_SLOTS = 3
    const val DAILY_SLOTS = 3
    const val WEEKLY_SLOTS = 2
    const val SLOTS = RANDOM_SLOTS + DAILY_SLOTS + WEEKLY_SLOTS

    /** v9.91: a map only counts for explore quests after real time + kills
     *  there, so vote-hopping through maps in seconds earns nothing. */
    const val EXPLORE_DWELL_SECONDS = 45f
    const val EXPLORE_KILLS = 5

    enum class Kind { KILL, COLLECT_SHARD, COLLECT_COIN, EXPLORE, BOSS, WORLD_BOSS }
    enum class Period { DAILY, WEEKLY, RANDOM }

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
        val color: Int,
        /** Big contract (world boss / long grind): better pet-reward odds. */
        val big: Boolean = false
    ) {
        val map: ArenaMap? get() = if (mapOrdinal < 0) null else GameModeRules.mapByOrdinal(mapOrdinal)

        /** Identity used to keep slots from duplicating each other. */
        val signature: String get() = kind.name + "@" + mapOrdinal
    }

    /** A quest sitting in a slot. [aux] holds visited map ordinals for distinct-map explore quests. */
    data class Active(val id: String, var progress: Int = 0, val aux: MutableSet<Int> = mutableSetOf())

    fun today(): Long = LocalDate.now().toEpochDay()
    fun thisWeek(): Long = (today() + 3) / 7   // weeks roll over on Monday

    private fun pvmMaps(): List<ArenaMap> = ArenaMap.values().filter { !it.isInvasionMap() }

    private fun theMap(map: ArenaMap): String = if (map.label.startsWith("The ")) map.label else "the " + map.label

    fun defById(id: String): Def? {
        if (id.startsWith("R")) return id.drop(1).toLongOrNull()?.let { randomDef(it) }
        val parts = id.split("_")
        if (parts.size != 2) return null
        val slot = parts[1].toIntOrNull() ?: return null
        return when {
            parts[0].startsWith("D") -> parts[0].drop(1).toLongOrNull()?.let { if (slot in 0 until DAILY_SLOTS) daily(it, slot) else null }
            parts[0].startsWith("W") -> parts[0].drop(1).toLongOrNull()?.let { if (slot in 0 until WEEKLY_SLOTS) weekly(it, slot) else null }
            else -> null
        }
    }

    /** Random slot quests never expire; daily/weekly ones expire at rollover. */
    fun isExpired(def: Def, day: Long = today(), week: Long = thisWeek()): Boolean {
        if (def.period == Period.RANDOM) return false
        val key = def.id.substring(1, def.id.indexOf('_')).toLongOrNull() ?: return true
        return if (def.period == Period.DAILY) key != day else key != week
    }

    // ================= v9.90 random slot quests =================

    private val KILL_MAP_TITLES = listOf("Cull %s", "Purge %s", "Monster Hunt: %s", "Thin the Horde", "Clear %s")
    private val KILL_ANY_TITLES = listOf("The Grind", "Monster Cull", "Shardfall Cleanup", "Blood for the Hull", "No Rest for Hunters")
    private val SHARD_TITLES = listOf("Shard Prospector", "Shard Fever", "Glittering Ground", "Prospecting Run")
    private val COIN_TITLES = listOf("Hull Tithe", "Coin Collector", "Spoils of War", "Loose Change")
    private val EXPLORE_TITLES = listOf("Scout %s", "Recon: %s", "Chart %s", "Eyes on %s")
    private val BOSS_TITLES = listOf("Boss Hunter", "Trophy Hunt", "Giant Slayer", "Headhunter")

    /**
     * The random quest for [seed]. GameView retries seeds whose scout
     * target is the map you are standing on (so a slot never completes
     * itself); reconstruction from a saved id always uses the plain
     * seed, so a slot's identity never changes.
     */
    fun randomDef(seed: Long): Def {
        val rnd = Random(seed * 2654435761L + 990L)
        val maps = pvmMaps()
        val map = maps[rnd.nextInt(maps.size)]
        val id = "R" + seed
        val orange = Color.rgb(0xFF, 0x9A, 0x4A)
        return when (rnd.nextInt(100)) {
            in 0..29 -> {   // kill on a named map
                val n = 15 + rnd.nextInt(26)
                Def(id, Period.RANDOM, Kind.KILL,
                    String.format(KILL_MAP_TITLES[rnd.nextInt(KILL_MAP_TITLES.size)], theMap(map)),
                    "Slay " + n + " monsters on " + map.label, n, map.ordinal,
                    80 + 3 * n, 180 + 7 * n, 0, if (n >= 32) 1 else 0, 4 + n / 8, 0, 0, orange)
            }
            in 30..44 -> {   // kill anywhere
                val n = 25 + rnd.nextInt(36)
                Def(id, Period.RANDOM, Kind.KILL,
                    KILL_ANY_TITLES[rnd.nextInt(KILL_ANY_TITLES.size)],
                    "Slay " + n + " monsters anywhere", n, -1,
                    70 + 2 * n, 160 + 5 * n, 0, if (n >= 50) 1 else 0, 5 + n / 10, 0, 0, orange)
            }
            in 45..54 -> {   // collect raw shards
                val n = 1 + rnd.nextInt(3)
                Def(id, Period.RANDOM, Kind.COLLECT_SHARD,
                    SHARD_TITLES[rnd.nextInt(SHARD_TITLES.size)],
                    "Pick up " + n + " raw shard" + if (n > 1) "s" else "", n, -1,
                    90 + 40 * n, 220 + 80 * n, 1, 1, 4, 0, 0, Color.rgb(0xC0, 0xF0, 0xFF))
            }
            in 55..62 -> {   // collect ground coins
                val n = 100 + 50 * rnd.nextInt(5)
                Def(id, Period.RANDOM, Kind.COLLECT_COIN,
                    COIN_TITLES[rnd.nextInt(COIN_TITLES.size)],
                    "Pick up " + n + " coins from the ground", n, -1,
                    80 + n / 2, 200 + n, 0, 1, 6, 0, 0, Color.rgb(0xF2, 0xCC, 0x33))
            }
            in 63..72 ->   // scout a named map (v9.91: dwell + kills, no vote-hop)
                Def(id, Period.RANDOM, Kind.EXPLORE,
                    String.format(EXPLORE_TITLES[rnd.nextInt(EXPLORE_TITLES.size)], theMap(map)),
                    "Scout " + map.label + ": stay 45s and slay 5 monsters there", 1, map.ordinal,
                    60, 150, 0, 0, 4, 0, 0, Color.rgb(0x8A, 0xEE, 0xAA))
            in 73..78 -> {   // visit distinct maps (v9.91: dwell + kills per map, trimmed reward)
                val n = 3 + rnd.nextInt(2)
                Def(id, Period.RANDOM, Kind.EXPLORE, "Chart the Shardfall",
                    "Chart " + n + " maps (stay 45s and slay 5 monsters on each)", n, -1,
                    120 + 40 * n, 350 + 100 * n, 0, 1, 8, 1, 1,
                    Color.rgb(0x8A, 0xEE, 0xAA))
            }
            in 79..90 -> {   // slay bosses
                val n = 1 + rnd.nextInt(3)
                Def(id, Period.RANDOM, Kind.BOSS,
                    BOSS_TITLES[rnd.nextInt(BOSS_TITLES.size)],
                    "Slay " + n + " boss" + if (n > 1) "es" else "" + " (any map)", n, -1,
                    160 + 90 * n, 400 + 250 * n, 1, 1 + n, 6 + 3 * n, 1, if (n >= 3) 2 else 1,
                    Color.rgb(0xFF, 0x6B, 0x6B), big = n >= 3)
            }
            in 91..96 -> {   // long kill grind
                val n = 80 + 10 * rnd.nextInt(8)
                val onMap = rnd.nextBoolean()
                Def(id, Period.RANDOM, Kind.KILL, "War of Attrition",
                    "Slay " + n + " monsters " + if (onMap) "on " + map.label else "anywhere",
                    n, if (onMap) map.ordinal else -1,
                    450 + 3 * n, 1400 + 8 * n, 2, 5, 22, 1, 2,
                    Color.rgb(0xFF, 0x8A, 0x3A), big = true)
            }
            else ->   // 97..99: world boss
                Def(id, Period.RANDOM, Kind.WORLD_BOSS, "Kingslayer",
                    "Help bring down 1 world boss (wakes ~every 15 min)", 1, -1,
                    800, 3000, 3, 8, 30, 2, 3, Color.rgb(0xB0, 0x6B, 0xFF), big = true)
        }
    }

    // ================= v10.00 daily/weekly slots =================

    fun daily(day: Long, slot: Int): Def {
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
                    "Scout " + map.label + ": stay 45s and slay 5 monsters there", 1, map.ordinal,
                    60, 150, 0, 0, 4, 0, 0, Color.rgb(0x8A, 0xEE, 0xAA))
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

    fun weekly(week: Long, slot: Int): Def {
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
                800, 3000, 3, 8, 30, 2, 3, Color.rgb(0xB0, 0x6B, 0xFF), big = true)
            1 -> Def(id, Period.WEEKLY, Kind.BOSS, "Trophy Wall",
                "Slay 5 bosses this week", 5, -1,
                700, 2500, 2, 6, 25, 1, 2, Color.rgb(0xFF, 0x6B, 0x6B), big = true)
            else -> Def(id, Period.WEEKLY, Kind.EXPLORE, "Chart the Shardfall",
                "Chart 4 maps (stay 45s and slay 5 monsters on each)", 4, -1,
                500, 1800, 2, 4, 20, 1, 2, Color.rgb(0x8A, 0xEE, 0xAA), big = true)
        }
    }

    // ---- rewards scale with hero level so quests stay worth doing ----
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

    // ---- persistence: "id:progress:auxOrdinalsCsv;..." (one entry per slot) ----
    fun encode(active: List<Active>): String =
        active.joinToString(";") { it.id + ":" + it.progress + ":" + it.aux.joinToString(",") }

    fun decode(s: String?): MutableList<Active> {
        val out = ArrayList<Active>()
        if (s.isNullOrEmpty()) return out
        val seen = HashSet<String>()
        for (e in s.split(";")) {
            val f = e.split(":")
            if (f.size < 2 || defById(f[0]) == null || !seen.add(f[0])) continue
            val aux = if (f.size > 2 && f[2].isNotEmpty())
                f[2].split(",").mapNotNull { it.toIntOrNull() }.toMutableSet() else mutableSetOf()
            out.add(Active(f[0], (f[1].toIntOrNull() ?: 0).coerceAtLeast(0), aux))
        }
        return out
    }
}
