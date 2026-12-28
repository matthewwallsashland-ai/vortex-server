package com.vortex.mmorpg

import kotlin.random.Random

/**
 * v10.08: level-scaled dungeons. Pure logic — seeded floor generation
 * (identical on every phone from seed+floor, so online guests build the
 * same rooms the host rolled) plus the depth scaling tables.
 *
 * A floor is the usual 80x48 tile arena: solid rock everywhere, carved
 * rooms joined by corridors. Entrance room first, boss room farthest,
 * chest + down-stairs in the boss room, exit stairs by the entrance.
 */
object Dungeons1008 {
    const val W = 80
    const val H = 48

    class Room(val x: Int, val y: Int, val w: Int, val h: Int) {
        val cx: Int get() = x + w / 2
        val cy: Int get() = y + h / 2
    }

    class Floor(
        val solid: Array<BooleanArray>,
        val rooms: List<Room>,
        val entrance: Room,
        val bossRoom: Room
    ) {
        /** Open tiles away from the entrance room — monster spawn spots. */
        fun spawnTiles(): List<Pair<Int, Int>> {
            val out = ArrayList<Pair<Int, Int>>()
            for (r in rooms) {
                if (r === entrance) continue
                for (ty in r.y + 1 until r.y + r.h - 1)
                    for (tx in r.x + 1 until r.x + r.w - 1)
                        if (!solid[ty][tx]) out.add(tx to ty)
            }
            return out
        }
    }

    fun generate(seed: Long, floor: Int): Floor {
        val rnd = Random(seed * 1000003L + floor * 7919L)
        val solid = Array(H) { BooleanArray(W) { true } }
        val rooms = ArrayList<Room>()
        val want = 7 + rnd.nextInt(3)   // 7-9 rooms
        var guard = 0
        while (rooms.size < want && guard++ < 400) {
            val w = 9 + rnd.nextInt(6)        // 9-14 wide
            val h = 7 + rnd.nextInt(4)        // 7-10 tall
            val x = 2 + rnd.nextInt(W - w - 4)
            val y = 2 + rnd.nextInt(H - h - 4)
            // keep a 2-tile rock gap between rooms
            if (rooms.any { x - 2 < it.x + it.w && x + w + 2 > it.x && y - 2 < it.y + it.h && y + h + 2 > it.y }) continue
            rooms.add(Room(x, y, w, h))
        }
        // Entrance: leftmost room. Boss room: farthest from it.
        val entrance = rooms.minByOrNull { it.cx } ?: rooms[0]
        val bossRoom = rooms.maxByOrNull {
            val dx = it.cx - entrance.cx; val dy = it.cy - entrance.cy
            dx * dx + dy * dy
        } ?: rooms.last()
        for (r in rooms)
            for (ty in r.y until r.y + r.h)
                for (tx in r.x until r.x + r.w)
                    solid[ty][tx] = false
        // Corridors: chain rooms in placement order, then entrance->boss,
        // so every room is reachable. 2 tiles wide.
        fun corridor(a: Room, b: Room) {
            var x = a.cx; var y = a.cy
            while (x != b.cx) {
                solid[y][x] = false; if (y + 1 < H) solid[y + 1][x] = false
                x += if (b.cx > x) 1 else -1
            }
            while (y != b.cy) {
                solid[y][x] = false; if (x + 1 < W) solid[y][x + 1] = false
                y += if (b.cy > y) 1 else -1
            }
            solid[y][x] = false
        }
        for (i in 1 until rooms.size) corridor(rooms[i - 1], rooms[i])
        corridor(entrance, bossRoom)
        // Border always rock.
        for (tx in 0 until W) { solid[0][tx] = true; solid[H - 1][tx] = true }
        for (ty in 0 until H) { solid[ty][0] = true; solid[ty][W - 1] = true }
        return Floor(solid, rooms, entrance, bossRoom)
    }

    // ---- depth scaling: based off the party's level at entry ----
    /** Monster level on a floor: entry level, +2 per floor deeper. */
    fun floorLevel(baseLv: Int, floor: Int): Int = (baseLv + (floor - 1) * 2).coerceAtLeast(1)
    /** Boss level: floor level +3. */
    fun bossLevel(baseLv: Int, floor: Int): Int = floorLevel(baseLv, floor) + 3
    /** Regular monsters per floor, more as you descend (party size adds). */
    fun monsterCount(floor: Int, players: Int): Int =
        (10 + floor * 2 + (players - 1).coerceAtLeast(0) * 3).coerceAtMost(34)
    /** Boss HP multiplier, +25% per floor. */
    fun bossHpMult(floor: Int): Float = 1f + (floor - 1) * 0.25f
    /** v10.10 chest overhaul: grade climbs with depth and tier
     *  (1 Iron .. 4 Vortex, matching CrateRules grades). */
    fun chestGrade(floor: Int, tier: Int): Int =
        (1 + (floor - 1) / 2 + tier / 2).coerceIn(1, 4)
    /** Chest coins: scales with floor level, depth and grade. */
    fun chestCoins(baseLv: Int, floor: Int): Int = 180 + floorLevel(baseLv, floor) * 35 + floor * 90
    /** Chest XP. */
    fun chestXp(baseLv: Int, floor: Int): Int = 220 + floorLevel(baseLv, floor) * 55 + floor * 120
    /** Forced gear drops from the chest, better tier deeper. */
    fun chestGear(floor: Int): Int = if (floor >= 5) 3 else 2
    fun chestTier(floor: Int): Int = when {
        floor >= 8 -> 3
        floor >= 4 -> 2
        floor >= 2 -> 1
        else -> 0
    }
    /** Raw shards in the chest. */
    fun chestShards(floor: Int): Int = 1 + floor / 3
    fun chestEssence(floor: Int): Int = 2 + floor / 2
    fun chestDust(floor: Int): Int = 18 + floor * 12
    /** v10.10: guaranteed rune drops from the chest, more deeper. */
    fun chestRunes(floor: Int): Int = 1 + floor / 4
    /** v10.10: enchantment scrolls, rank climbs with depth. */
    fun chestScrolls(floor: Int): Int = 1 + floor / 3
    fun chestScrollRank(floor: Int): Int = (1 + floor / 3).coerceAtMost(3)
    /** v10.10: potion rolls from the chest. */
    fun chestPotions(floor: Int): Int = 2 + floor / 2
    /** v10.10: a Lantern Draught from floor 3, two from floor 7. */
    fun chestDraughts(floor: Int): Int = when {
        floor >= 7 -> 2
        floor >= 3 -> 1
        else -> 0
    }

    /** Dungeon tiers: each starts at a different level. Floor 1 monsters
     *  are the tier's starting level, +2 per floor deeper. */
    val TIER_START = intArrayOf(10, 25, 45, 60, 80, 100, 125, 150)
    val TIER_NAMES = arrayOf("I · Shallow", "II · Deep", "III · Dread", "IV · Abyssal", "V · Hollow", "VI · Kingfall", "VII · Starfall", "VIII · The End")
    fun tierStart(tier: Int): Int = TIER_START[tier.coerceIn(0, TIER_START.lastIndex)]
    /** Tier suggested for a hero level: highest tier they have reached. */
    fun suggestedTier(heroLv: Int): Int {
        var t = 0
        for (i in TIER_START.indices) if (heroLv >= TIER_START[i]) t = i
        return t
    }

    val NAMES = arrayOf(
        "The Sunken Vault", "The Hollow Deep", "The Shard Catacombs",
        "The Ember Warren", "The Drowned Crypt", "The Thorn Labyrinth",
        "The Star-Iron Mine", "The Whispering Dark"
    )
    fun name(seed: Long): String = NAMES[((seed % NAMES.size) + NAMES.size).toInt() % NAMES.size]
}
