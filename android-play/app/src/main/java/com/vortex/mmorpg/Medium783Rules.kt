package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/**
 * v7.83: medium-sized monsters. A middle step between the regular monsters and the bosses: 1.5-1.8x the size of a
 * regular monster, tankier, with a small kit of their own, and a couple of them (alone or in pairs) in the rooms that
 * fit them. They are ordinary monsters for the rules that count the population (not bosses, not summons).
 *
 * To add another one: append its MonsterType (append-only), add a Spec to SPECS below (name, scale, spawn weight, rooms,
 * pack, loot), a kit in its own object like Rat783, and a draw function in MonsterArt783.
 */
object Med783 {
    const val SIZE_MIN = 1.5f
    const val SIZE_MAX = 1.8f
    /** What a medium monster is: everything the shared code needs to spawn, size, loot and draw it. */
    class Spec(
        val name: String,                 // the MonsterType name
        val label: String,
        val art: Int,                     // MonsterArt783 kind
        val scale: Float,                 // drawn this much bigger than a regular monster
        val minHeroLv: Int,               // hero level that unlocks it
        val weight: (Int) -> Int,         // spawn weight by hero level (0: not yet)
        val rooms: List<Pair<Int, Int>>,  // (room index as Mon779.ROOMS, weight): where it turns up
        val pairChance: Float,            // chance that a pick is a pair
        val coinsMin: Int, val coinsMax: Int,   // extra coins on top of the usual drop
        val gearChance: Float,            // extra chance of a gear drop
        val tripleChance: Float = 0f,     // v7.84: chance that a pick is a pack of three (hounds)
    )

    val SPECS: List<Spec> = listOf(Rat783.SPEC, Spider784.SPEC, Hound784.SPEC, Toad784.SPEC, Scarecrow784.SPEC, Beetle784.SPEC)
    fun spec(name: String): Spec? = SPECS.firstOrNull { it.name == name }
    fun isMedium(name: String) = spec(name) != null
    fun scale(name: String) = spec(name)?.scale ?: 1f
    fun art(name: String) = spec(name)?.art ?: -1
    /** Spawn weight by hero level (null: not a medium monster). */
    fun spawnWeight(name: String, heroLv: Int): Int? = spec(name)?.let { if (heroLv < it.minHeroLv) 0 else it.weight(heroLv) }
    /** The room a spawn goes to: weighted by the spec's rooms. */
    fun pickRoom(name: String, roll: Float): Int {
        val s = spec(name) ?: return -1
        val total = s.rooms.sumOf { it.second }
        var r = (roll.coerceIn(0f, 0.9999f) * total).toInt()
        for ((room, w) in s.rooms) { r -= w; if (r < 0) return room }
        return s.rooms.last().first
    }
    /** 1 (alone), 2 (a pair) or 3 (a pack of three: v7.84 hounds). */
    fun packSize(name: String, roll: Float): Int {
        val s = spec(name) ?: return 1
        return if (roll < s.tripleChance) 3 else if (roll < s.tripleChance + s.pairChance) 2 else 1
    }
    /** v7.84: at most this many medium monsters alive at once (packs may go a little over), so the regulars still fill the room. */
    fun mediumCap(target: Int) = max(3, (target * 3 + 5) / 10)
    fun mediumAllowed(alive: Int, target: Int) = alive < mediumCap(target)
    /** Extra coins for a kill (before the level scaling). */
    fun bonusCoins(name: String, roll: Float): Int { val s = spec(name) ?: return 0; return s.coinsMin + (roll.coerceIn(0f, 0.9999f) * (s.coinsMax - s.coinsMin + 1)).toInt() }
    fun gearChance(name: String) = spec(name)?.gearChance ?: 0f
    /** Movement multiplier at time t (scurrying, etc.); 1 for everything else. */
    fun speedMult(name: String, t: Float): Float = when (name) {
        Rat783.NAME -> Rat783.scurry(t)
        Spider784.NAME -> Spider784.skitter(t)      // v7.84
        Toad784.NAME -> Toad784.hop(t)
        else -> 1f
    }
}

/**
 * The Graveyard Rat: a hulking, mangy giant rat that haunts the graveyard and the crypt.
 *  - Lv 3 monster, 40 HP (tanky for a regular monster), fast, drawn 1.65x a regular monster.
 *  - Scurry: it runs in short bursts (fast, then a short sniff-and-pause), the same average speed as its base.
 *  - Bite: a normal bite.
 *  - Plague Bite: its bite can poison: a small damage over time on whoever it bit.
 *  - Tunnel Charge: it digs under the ground (a trail of dirt mounds shows where it is going), follows you, then
 *    commits to a spot (a ring shows where) and bursts up under it.
 */
object Rat783 {
    const val NAME = "GRAVEYARD_RAT"
    const val LABEL = "Garden Rat"
    const val LEVEL = 3
    const val HP = 40
    const val AC = 13
    const val ATK = 4
    const val BITE = 5
    const val XP = 320
    const val SPEED = 235f
    const val SCALE = 1.65f

    // ---- scurry: bursts of speed
    const val SCURRY_PERIOD = 1.6f
    const val SCURRY_BURST = 0.9f
    const val SCURRY_FAST = 1.5f
    const val SCURRY_SLOW = 0.35f
    fun scurry(t: Float): Float { val p = ((t % SCURRY_PERIOD) + SCURRY_PERIOD) % SCURRY_PERIOD; return if (p < SCURRY_BURST) SCURRY_FAST else SCURRY_SLOW }
    fun scurryAverage() = (SCURRY_FAST * SCURRY_BURST + SCURRY_SLOW * (SCURRY_PERIOD - SCURRY_BURST)) / SCURRY_PERIOD

    // ---- tunnel charge
    const val TUNNEL_CD = 8f
    const val TUNNEL_MIN_D = 260f
    const val TUNNEL_MAX_D = 800f
    const val TUNNEL_SPEED = 300f
    const val TUNNEL_MAX_T = 2.6f
    const val TUNNEL_FREEZE_D = 230f     // inside this it stops following you and commits to the spot
    const val TUNNEL_EMERGE_R = 100f
    const val TUNNEL_DMG = 7
    const val TUNNEL_ARRIVE_D = 30f
    /** The warning ring around the commit spot is shown for the last bit of the tunnel; this is its speed-based length. */
    fun commitTime() = TUNNEL_FREEZE_D / TUNNEL_SPEED
    fun canTunnel(cd: Float, d: Float, aggroed: Boolean, busy: Boolean) = aggroed && !busy && cd <= 0f && d > TUNNEL_MIN_D && d < TUNNEL_MAX_D
    /** Does the dug target still follow the hero (true) or is it fixed (false)? */
    fun follows(dToHero: Float) = dToHero >= TUNNEL_FREEZE_D

    // ---- plague bite
    const val PLAGUE_CD = 6f
    const val PLAGUE_CHANCE = 0.6f
    const val PLAGUE_TICKS = 4
    const val PLAGUE_INTERVAL = 1f
    const val PLAGUE_RAW = 1           // per tick, before the monster-level scaling
    fun plagueTotal() = PLAGUE_TICKS * PLAGUE_RAW

    // ---- loot: medium
    const val COINS_MIN = 5
    const val COINS_MAX = 9
    const val GEAR_CHANCE = 0.10f

    /** From hero Lv 2; the graveyard and the crypt first, now and then the dragon's tomb. */
    val SPEC = Med783.Spec(NAME, LABEL, MonsterArt783.RAT, SCALE, 2,
        { lv -> if (lv <= 8) 3 else 2 },
        listOf(0 to 5, 1 to 5, 4 to 1), 0.4f, COINS_MIN, COINS_MAX, GEAR_CHANCE)
}
