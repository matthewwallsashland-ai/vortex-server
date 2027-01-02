package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/** v7.57 graveyard undead and the graves sprinkled over the map.
 *  Pure rules (no Android), tested on a PC. Monster stats live in the
 *  MonsterType enum (GameView.kt); timings, ranges, damage, spawn weights,
 *  the Lich and the graves live here. Monster names are passed as strings
 *  so this file does not depend on GameView. */
object UndeadRules {
    /** The v7.57 types, in enum order (appended after DEMON_SPIDER). */
    val NEW_TYPES = listOf("ZOMBIE", "CORPSE_CROW", "GHOUL", "GHOST", "PLAGUE_BEARER", "GRAVE_DIGGER",
        "BANSHEE", "WRAITH", "VAMPIRE", "BONE_COLOSSUS", "LICH")

    /** Random-spawn weight for a v7.57 type at a hero level; null = not a v7.57 type
     *  (the old rule applies). Skeletons stay the commonest single type. */
    fun spawnWeight(name: String, heroLv: Int): Int? = when (name) {
        "ZOMBIE" -> if (heroLv <= 2) 3 else 2
        "CORPSE_CROW" -> if (heroLv <= 2) 2 else 1
        "GHOUL", "GHOST", "PLAGUE_BEARER", "GRAVE_DIGGER" -> if (heroLv <= 2) 1 else 2
        "BANSHEE", "WRAITH", "VAMPIRE" -> if (heroLv < 3) 0 else if (heroLv < 6) 1 else 2
        "BONE_COLOSSUS" -> if (heroLv < 5) 0 else 1
        "LICH" -> 0
        else -> null
    }

    // ---- Zombie: slow, tanky; a bite can grab (hold) you ----
    const val ZOMBIE_GRAB_CD = 7f
    const val ZOMBIE_GRAB_HOLD = 1.0f
    const val ZOMBIE_GRAB_DC = 11
    // ---- Corpse Crow flock: fast pecks, scatters when hit ----
    const val CROW_PECK_CD = 0.6f
    const val CROW_SCATTER_T = 1.2f
    // ---- Ghoul: claw can paralyze briefly ----
    const val GHOUL_PARA_CHANCE = 0.25f
    const val GHOUL_PARA_T = 0.8f
    const val GHOUL_PARA_CD = 6f
    // ---- Ghost: seen (hittable) / faded (untargetable, through walls) ----
    const val GHOST_SEEN_T = 3.0f
    const val GHOST_FADE_T = 2.2f
    // ---- Plague Bearer: a poison cloud where it dies ----
    const val PLAGUE_CLOUD_R = 150f
    const val PLAGUE_CLOUD_T = 6f
    const val PLAGUE_TICK = 1f
    const val PLAGUE_DMG = 2
    const val PLAGUE_MAX = 6
    // ---- Grave Digger: burrows, comes up at a grave near you ----
    const val DIG_CD = 9f
    const val DIG_MAX_T = 4f
    const val DIG_SPEED = 260f
    const val DIG_GRAVE_R = 600f
    const val DIG_MIN_D = 220f
    const val DIG_EMERGE_R = 110f
    const val DIG_EMERGE_DMG = 5
    // ---- Banshee: telegraphed wail = slow + weaken ----
    const val WAIL_CD = 10f
    const val WAIL_WINDUP = 1.2f
    const val WAIL_R = 320f
    const val WAIL_DMG = 3
    const val WAIL_SLOW = 2.5f
    const val WAIL_WEAK_T = 4f
    /** Weakened heroes deal this much less damage. */
    const val WEAKEN_CUT = 0.25f
    fun weakened(dmg: Int): Int = if (dmg <= 0) dmg else max(1, (dmg * (1f - WEAKEN_CUT)).roundToInt())
    // ---- Wraith: life-drain beam that heals it ----
    const val DRAIN_CD = 6f
    const val DRAIN_R = 260f
    const val DRAIN_DMG = 6
    const val DRAIN_BEAM_T = 0.6f
    fun drainHeal(dealt: Int) = max(0, dealt)
    // ---- Vampire: healing bite; bat form when low ----
    const val VAMP_BITE_HEAL = 3
    const val VAMP_BAT_AT = 0.35f
    const val VAMP_BAT_T = 3.0f
    const val VAMP_BAT_CD = 15f
    const val VAMP_RETURN_HEAL = 6
    fun vampBats(hp: Int, maxHp: Int) = hp > 0 && hp <= maxHp * VAMP_BAT_AT
    // ---- Bone Colossus: telegraphed smash; skeletons at 2/3 and 1/3 HP ----
    const val SMASH_CD = 8f
    const val SMASH_WINDUP = 1.4f
    const val SMASH_R = 170f
    const val SMASH_DMG = 12
    const val SMASH_HOLD = 0.6f
    const val COLOSSUS_SUMMON_N = 2
    /** How many HP thresholds (2/3, 1/3) it has dropped through. */
    fun colossusThresholds(hp: Int, maxHp: Int): Int =
        (if (hp * 3 <= maxHp * 2) 1 else 0) + (if (hp * 3 <= maxHp) 1 else 0)
    /** Raised and summoned undead may overfill the arena by this much. */
    const val RAISE_OVER_TARGET = 4

    // ---- Lich (boss): every LICH_EVERY_KILLS kills while none is up ----
    const val LICH_EVERY_KILLS = 40
    const val LICH_HP_PER_GUEST = 0.5f
    const val LICH_MAX_GUESTS = 5
    fun lichHp(base: Int, guests: Int): Int = (base * (1f + LICH_HP_PER_GUEST * guests.coerceIn(0, LICH_MAX_GUESTS))).roundToInt()
    fun lichDue(killsSince: Int, lichAlive: Boolean) = !lichAlive && killsSince >= LICH_EVERY_KILLS
    const val LICH_BOLT_CD = 2.8f
    const val LICH_BOLT_DMG = 7
    const val LICH_NOVA_CD = 9f
    const val NOVA_WINDUP = 1.0f
    const val NOVA_R = 260f
    const val NOVA_DMG = 10
    const val NOVA_SLOW = 2f
    const val LICH_RAISE_CD = 12f
    const val LICH_RAISE_N = 2
    const val LICH_MINION_CAP = 6
    const val LICH_COINS = 40

    // ---- graves all over the map ----
    const val GRAVE_COUNT = 48
    const val GRAVE_GAP = 4
    const val GRAVE_SEED = 7570
    const val GRAVE_TRIGGER_R = 280f
    const val GRAVE_MIN_R = 60f
    const val GRAVE_CHECK = 0.5f
    const val GRAVE_CHANCE = 0.10f
    const val GRAVE_CRACK_T = 1.2f
    const val GRAVE_CD_MIN = 30f
    const val GRAVE_CD_MAX = 60f
    /** At most this many grave-born monsters alive (cracking ones count). */
    const val GRAVE_ALIVE_CAP = 3
    /** Graves may fill the arena this far past the normal monster target. */
    const val GRAVE_OVER_TARGET = 2
    fun graveCooldown(roll01: Float) = GRAVE_CD_MIN + (GRAVE_CD_MAX - GRAVE_CD_MIN) * roll01.coerceIn(0f, 1f)
    fun canGraveSpawn(alive: Int, graveAlive: Int, target: Int) = graveAlive < GRAVE_ALIVE_CAP && alive < target + GRAVE_OVER_TARGET
    fun graveWeights(heroLv: Int): List<Pair<String, Int>> = when {
        heroLv <= 2 -> listOf("ZOMBIE" to 5, "SKELETON" to 4, "GHOUL" to 1, "GRAVE_DIGGER" to 1)
        heroLv <= 5 -> listOf("ZOMBIE" to 4, "SKELETON" to 4, "GHOUL" to 2, "GRAVE_DIGGER" to 2)
        else -> listOf("ZOMBIE" to 3, "SKELETON" to 3, "GHOUL" to 3, "GRAVE_DIGGER" to 3)
    }
    fun graveTotal(heroLv: Int) = graveWeights(heroLv).sumOf { it.second }
    /** roll in 0 until graveTotal(heroLv). */
    fun graveType(heroLv: Int, roll: Int): String {
        var r = roll
        for ((n, w) in graveWeights(heroLv)) { r -= w; if (r < 0) return n }
        return "ZOMBIE"
    }

    /** Where the graves go: the same on every phone (fixed map, fixed seed).
     *  A grave needs its tile and all 8 neighbours open, skips [avoid], and
     *  keeps [gap] tiles (Chebyshev) from every other grave. */
    fun graveSites(w: Int, h: Int, open: (Int, Int) -> Boolean, avoid: (Int, Int) -> Boolean,
                   count: Int, gap: Int, seed: Int): List<Pair<Int, Int>> {
        val cand = ArrayList<Pair<Int, Int>>()
        for (y in 1 until h - 1) for (x in 1 until w - 1) {
            if (avoid(x, y)) continue
            var ok = true
            for (dy in -1..1) { for (dx in -1..1) if (!open(x + dx, y + dy)) { ok = false; break }; if (!ok) break }
            if (ok) cand.add(x to y)
        }
        val rnd = Random(seed)
        for (i in cand.size - 1 downTo 1) { val j = rnd.nextInt(i + 1); val t = cand[i]; cand[i] = cand[j]; cand[j] = t }
        val out = ArrayList<Pair<Int, Int>>()
        for (c in cand) {
            if (out.size >= count) break
            if (out.all { maxOf(kotlin.math.abs(it.first - c.first), kotlin.math.abs(it.second - c.second)) >= gap }) out.add(c)
        }
        return out
    }
}
