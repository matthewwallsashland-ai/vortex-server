package com.vortex.mmorpg

/**
 * v7.64: bosses spawn by chance. Every ordinary kill is a roll (the host rolls,
 * online too): about 1 in 50 for the Lich (2%) and 1 in 70 for Thornmaw (1/70).
 * Boss and sapling kills are not rolls. The two bosses are never up together:
 *  - while either boss is alive, every roll is skipped (not saved up);
 *  - a roll only for a boss that is already alive is skipped too;
 *  - if both bosses roll on the same kill, one is picked at random by weight
 *    (2 : 1/70), so each keeps its own rate.
 * Thornmaw still needs a hero of Lv 10+ (highest hero in the arena, like before);
 * below that its roll is skipped. When it blooms it always grows in the
 * wildflower garden (room 7), wherever the kill happened, and the chat line and
 * the arrow under its bar point players there.
 * The old kill counters (lichKills, plantKills) were never saved, so old saves
 * load as before.
 */
object BossSpawnRules {
    const val NONE = 0
    const val LICH = 1
    const val THORNMAW = 2
    /** v7.64 two-boss chances, kept only for the old roll() below (the game uses CHANCES since v7.65). */
    const val LICH_CHANCE = 1f / 50f
    const val THORNMAW_CHANCE = 1f / 70f

    // ---- v7.65: five bosses ----
    const val COLOSSUS = 3
    const val WYRM = 4
    const val TWIN = 5
    // v8.16 + v8.17: Dark Forest bosses (strictly append-only)
    const val BROODMOTHER = 6
    const val ELDER_TREANT = 7
    const val FENRIR = 8
    const val BRAMBLE_QUEEN = 9
    const val MIRE_HYDRA = 10
    const val HOLLOW_KNIGHT = 11
    const val DUSK_DRAGON = 12
    const val FUNGAL_COLOSSUS = 13
    // v8.76: bosses for the four new maps (append-only)
    const val PYRE_TYRANT = 14
    const val RIME_QUEEN = 15
    const val DROWNED_KING = 16
    const val LADY_HOLLOW = 17
    // v9.08: one new boss per map (append-only)
    const val GRAVE_TITAN = 18
    const val ANCIENT_TREANT = 19
    const val PHOENIX = 20
    const val GLACIER_DRAGON = 21
    const val LEVIATHAN = 22
    const val VAMPIRE_LORD = 23
    const val COUNT = 23
    /** MonsterType names, by boss id (1..13). */
    val NAMES = listOf(
        "", "LICH", "THORNMAW", "GRAVE_COLOSSUS", "STORM_WYRM", "SHADOW_TWIN",
        "BROODMOTHER", "ELDER_TREANT",
        "FENRIR", "BRAMBLE_QUEEN", "MIRE_HYDRA", "HOLLOW_KNIGHT", "DUSK_DRAGON", "FUNGAL_COLOSSUS",
        "PYRE_TYRANT", "RIME_QUEEN", "DROWNED_KING", "LADY_HOLLOW",
        "GRAVE_TITAN", "ANCIENT_TREANT", "PHOENIX", "GLACIER_DRAGON", "LEVIATHAN", "VAMPIRE_LORD"
    )
    /** Per-kill chance, by boss id (8 Dark Forest bosses at 1/150 + Thornmaw 1/100 + Wyrm 1/110 ~= 7.2%/kill total). */
    val CHANCES = floatArrayOf(
        0f, 1f / 80f, 1f / 100f, 1f / 90f, 1f / 110f, 1f / 120f,
        1f / 150f, 1f / 150f,
        1f / 150f, 1f / 150f, 1f / 150f, 1f / 150f, 1f / 150f, 1f / 150f,
        1f / 90f, 1f / 90f, 1f / 90f, 1f / 90f,
        1f / 110f, 1f / 130f, 1f / 100f, 1f / 100f, 1f / 100f, 1f / 100f
    )
    /** Highest hero level needed, by boss id. */
    val MIN_LV = intArrayOf(
        0, BossTier.MIN_HERO, PlantBossRules.MIN_HERO_LEVEL, ColossusRules.MIN_HERO_LEVEL, WyrmRules.MIN_HERO_LEVEL, TwinRules.MIN_HERO_LEVEL,
        BossTier.MIN_HERO, BossTier.MIN_HERO,
        BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO,
        BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO,
        BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO, BossTier.MIN_HERO
    )
    /** Monsters that only come with a boss (never rolls). */
    val ADD_NAMES = setOf("SAPLING", "SPIDERLING")
    val GRAVEYARD_BOSSES = intArrayOf(LICH, THORNMAW, COLOSSUS, WYRM, TWIN, GRAVE_TITAN)
    val ASHEN_BOSSES = intArrayOf(PYRE_TYRANT, WYRM, PHOENIX)
    val FROZEN_BOSSES = intArrayOf(RIME_QUEEN, FENRIR, GLACIER_DRAGON)
    val SUNKEN_BOSSES = intArrayOf(DROWNED_KING, MIRE_HYDRA, LEVIATHAN)
    val MANOR_BOSSES = intArrayOf(LADY_HOLLOW, LICH, TWIN, VAMPIRE_LORD)
    // v9.26: The Scar boss pool (existing spawnable bosses; Void Horror also arrives via set-boss timer)
    val SCAR_BOSSES = intArrayOf(GRAVE_TITAN, WYRM, COLOSSUS, TWIN)
    // v9.72: boss pools for the six new arenas (existing bosses, themed)
    val HULL_BOSSES = intArrayOf(TWIN, WYRM, COLOSSUS)
    val CRYSTAL_BOSSES = intArrayOf(COLOSSUS, TWIN, GRAVE_TITAN)
    val MIRE_BOSSES = intArrayOf(MIRE_HYDRA, FUNGAL_COLOSSUS, VAMPIRE_LORD)
    val SKY_BOSSES = intArrayOf(WYRM, DUSK_DRAGON, PHOENIX)
    val EMBER_BOSSES = intArrayOf(PYRE_TYRANT, PHOENIX, WYRM)
    val FROST_TOMB_BOSSES = intArrayOf(RIME_QUEEN, GLACIER_DRAGON, LICH)
    val DARK_FOREST_BOSSES = intArrayOf(
        BROODMOTHER, ELDER_TREANT, FENRIR, BRAMBLE_QUEEN, MIRE_HYDRA,
        HOLLOW_KNIGHT, DUSK_DRAGON, FUNGAL_COLOSSUS, THORNMAW, WYRM, ANCIENT_TREANT
    )

    fun rollFromPool(pool: IntArray, rolls: FloatArray, tie: Float, anyBossAlive: Boolean, highestHeroLv: Int): Int {
        if (anyBossAlive) return NONE
        val hits = pool.filter { allowed(it, highestHeroLv) && rolls.getOrElse(it) { 1f } < CHANCES[it] }
        if (hits.isEmpty()) return NONE
        if (hits.size == 1) return hits[0]
        val total = hits.sumOf { CHANCES[it].toDouble() }
        var acc = 0.0
        for (h in hits) { acc += CHANCES[h] / total; if (tie < acc) return h }
        return hits.last()
    }
    fun isBoss(typeName: String) = typeName in NAMES && typeName.isNotEmpty()
    fun idOf(typeName: String) = NAMES.indexOf(typeName).let { if (it <= 0) NONE else it }
    fun allowed(id: Int, highestHeroLv: Int) = id in 1..COUNT && highestHeroLv >= MIN_LV[id]
    /** Is this kill a roll? Not bosses, saplings, or anything a boss or monster raised (isAdd). */
    fun countsKill(typeName: String, isAdd: Boolean) = !isAdd && !isBoss(typeName) && typeName !in ADD_NAMES
    /** Total chance per kill at this level (no boss up). */
    fun totalChance(highestHeroLv: Int): Float = (1..COUNT).filter { allowed(it, highestHeroLv) }.sumOf { CHANCES[it].toDouble() }.toFloat()
    /**
     * v7.65: which boss a kill brings. rolls[1..5] are independent rolls in [0, 1), one per
     * boss; tie picks among several hits by weight (so each keeps its own rate).
     * Nothing while any boss is up (skipped, not saved up).
     */
    fun rollAll(rolls: FloatArray, tie: Float, anyBossAlive: Boolean, highestHeroLv: Int): Int {
        if (anyBossAlive) return NONE
        val hits = (1..COUNT).filter { allowed(it, highestHeroLv) && rolls.getOrElse(it) { 1f } < CHANCES[it] }
        if (hits.isEmpty()) return NONE
        if (hits.size == 1) return hits[0]
        val total = hits.sumOf { CHANCES[it].toDouble() }
        var acc = 0.0
        for (h in hits) { acc += CHANCES[h] / total; if (tie < acc) return h }
        return hits.last()
    }
    /** Seeded model: [kills] ordinary kills, one every MODEL_KILL_EVERY s, each boss alive MODEL_BOSS_LIFE s.
     *  Returns spawns by id (1..5) and, at [0], frames where two bosses were up. */
    fun simulate5(seed: Long, kills: Int, highestHeroLv: Int): IntArray {
        val rnd = java.util.Random(seed)
        val out = IntArray(COUNT + 1)
        val alive = FloatArray(COUNT + 1)
        val rolls = FloatArray(COUNT + 1)
        repeat(kills) {
            for (i in 1..COUNT) alive[i] = (alive[i] - MODEL_KILL_EVERY).coerceAtLeast(0f)
            for (i in 1..COUNT) rolls[i] = rnd.nextFloat()
            val r = rollAll(rolls, rnd.nextFloat(), (1..COUNT).any { alive[it] > 0f }, highestHeroLv)
            if (r != NONE) { alive[r] = MODEL_BOSS_LIFE; out[r]++ }
            if ((1..COUNT).count { alive[it] > 0f } > 1) out[0]++
        }
        return out
    }

    /** Is this kill a roll at all? (v7.64 form; v7.65 adds the new bosses) */
    fun counts(typeName: String) = !isBoss(typeName) && typeName !in ADD_NAMES

    fun thornmawAllowed(highestHeroLv: Int) = highestHeroLv >= PlantBossRules.MIN_HERO_LEVEL

    /**
     * Which boss a kill brings, if any. lichRoll, plantRoll and tieRoll are
     * independent rolls in [0, 1).
     */
    fun roll(lichRoll: Float, plantRoll: Float, tieRoll: Float, lichAlive: Boolean, plantAlive: Boolean, highestHeroLv: Int): Int {
        if (lichAlive || plantAlive) return NONE
        val l = lichRoll < LICH_CHANCE && highestHeroLv >= MIN_LV[LICH]   // v7.66: the Lich needs Lv5 too
        val p = plantRoll < THORNMAW_CHANCE && thornmawAllowed(highestHeroLv)
        return when {
            l && p -> if (tieRoll < LICH_CHANCE / (LICH_CHANCE + THORNMAW_CHANCE)) LICH else THORNMAW
            l -> LICH
            p -> THORNMAW
            else -> NONE
        }
    }

    /** Average kills between spawns of one boss at its chance (none skipped). */
    fun expectedGap(chance: Float) = if (chance > 0f) 1f / chance else Float.POSITIVE_INFINITY

    // ---- a small model of the fights, for the tests ----
    /** Seconds a boss stays alive in the model (a solo fight is about 60-100 s). */
    const val MODEL_BOSS_LIFE = 80f
    const val MODEL_KILL_EVERY = 3f

    /**
     * Simulates [kills] ordinary kills, one every MODEL_KILL_EVERY s. Returns
     * [lich spawns, thornmaw spawns, frames where both were alive].
     */
    fun simulate(seed: Long, kills: Int, highestHeroLv: Int, startBoth: Boolean = false): IntArray {
        val rnd = java.util.Random(seed)
        var lichT = if (startBoth) MODEL_BOSS_LIFE else 0f
        var plantT = if (startBoth) MODEL_BOSS_LIFE else 0f
        var nl = 0; var np = 0; var both = 0
        repeat(kills) {
            lichT -= MODEL_KILL_EVERY; plantT -= MODEL_KILL_EVERY
            if (lichT < 0f) lichT = 0f
            if (plantT < 0f) plantT = 0f
            val r = roll(rnd.nextFloat(), rnd.nextFloat(), rnd.nextFloat(), lichT > 0f, plantT > 0f, highestHeroLv)
            if (r == LICH) { lichT = MODEL_BOSS_LIFE; nl++ }
            if (r == THORNMAW) { plantT = MODEL_BOSS_LIFE; np++ }
            if (lichT > 0f && plantT > 0f) both++
        }
        return intArrayOf(nl, np, both)
    }
}
