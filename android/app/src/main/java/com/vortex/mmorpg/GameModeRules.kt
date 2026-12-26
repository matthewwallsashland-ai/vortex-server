package com.vortex.mmorpg

/** v8.13/v8.22: room game modes (append-only; session state, default PvM; never stored in saves). */
enum class GameMode(val label: String, val desc: String) {
    PVM("PvM", "Co-op vs Monsters"),
    PVP("PvP", "Red vs Blue · no monsters"),
    FFA("FFA", "Free-For-All · no monsters"),
    INVASION("Invasion", "Defend the base against escalating monster waves")
}

/** v8.14/v8.15/v8.22/v8.23: playable arena maps (strictly append-only). */
enum class ArenaMap(val label: String, val desc: String, val modes: Set<GameMode>) {
    GRAVEYARD("Graveyard", "Haunted graveyard & crypts", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    DARK_FOREST("Dark Forest", "Shadowed woods & ancient clearings", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    BASTION_SIEGE("Bastion Siege", "3-lane fortress defense", setOf(GameMode.INVASION)),
    CROSSROADS_CITADEL("Crossroads Citadel", "Center island keep, 4-way siege", setOf(GameMode.INVASION)),
    FROSTPEAK_PASS("Frostpeak Pass", "Snowy north keep, icy bridge choke", setOf(GameMode.INVASION)),
    SUNKEN_TEMPLE("Sunken Temple", "Flooded jungle ruins, winding lanes", setOf(GameMode.INVASION)),
    VOLCANIC_FOUNDRY("Volcanic Foundry", "Dwarven forge, 3 lava bridges", setOf(GameMode.INVASION)),
    MOONLIT_SANCTUM("Moonlit Sanctum", "SW elven shrine, 3 diagonal paths", setOf(GameMode.INVASION)),
    // v8.74: three more PvM/PvP/FFA arenas (append-only)
    ASHEN_WASTES("Ashen Wastes", "Volcanic crater & obsidian pillars", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    FROZEN_HOLLOW("Frozen Hollow", "Ice spires & frozen lanes", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    SUNKEN_RUINS("Sunken Ruins", "Drowned colonnades & teal shallows", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    HAUNTED_MANOR("Haunted Manor", "Creaking halls, ghost-lit rooms", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    // v9.26: endgame crater (append-only)
    THE_SCAR("The Scar", "The crater — shard-twisted horrors, monsters +5 to +10 levels", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    // v9.72: six more PvM/PvP/FFA arenas (append-only; old clients fall back to Graveyard via mapByOrdinal)
    THE_HULL("The Hull", "The survivors' ship-hull base on the Rimward Shelf", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    CRYSTAL_CAVERNS("Crystal Caverns", "Glowing shard caves beneath the Rim", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    BLOOD_MIRE("Blood Mire", "Poison swamp of red pools & plague", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    SKY_RUINS("Sky Ruins", "Floating islands & broken colonnades", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    EMBER_DEPTHS("Ember Depths", "Lava caves beneath the Scar", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA)),
    FROST_KINGS_TOMB("Frost King's Tomb", "Undead ice crypt of the Rime King", setOf(GameMode.PVM, GameMode.PVP, GameMode.FFA));

    fun isInvasionMap(): Boolean = GameMode.INVASION in modes
}

object GameModeRules {
    const val VOTE_SECONDS = 20f
    const val TEAM_RED = 0
    const val TEAM_BLUE = 1
    const val MATCH_KILL_LIMIT = 40
    const val TOP_PLAYER_MULT = 1.25f
    const val BOUNTY_MULT = 1.50f

    fun byOrdinal(i: Int): GameMode = GameMode.values().getOrNull(i) ?: GameMode.PVM

    fun mapByOrdinal(i: Int): ArenaMap = ArenaMap.values().getOrNull(i) ?: ArenaMap.THE_HULL   // v9.73: unknown maps fall back to The Hull

    fun mapsFor(mode: GameMode): List<ArenaMap> = ArenaMap.values().filter { mode in it.modes }

    /** Deterministic Red/Blue team assignment by sorted player IDs so every phone agrees. */
    fun teamOf(playerId: String, allIds: Collection<String>): Int {
        val sorted = allIds.filter { it.isNotEmpty() }.distinct().sorted()
        val idx = sorted.indexOf(playerId)
        return if (idx < 0 || idx % 2 == 0) TEAM_RED else TEAM_BLUE
    }

    fun teamLabel(team: Int): String = if (team == TEAM_BLUE) "BLUE" else "RED"

    fun teamColor(team: Int): Int = if (team == TEAM_BLUE) (0xFF shl 24) or 0x4499FF else (0xFF shl 24) or 0xEE4444

    fun resolveVote(ballots: Map<String, GameMode>, roomSize: Int, expired: Boolean): GameMode? {
        val counts = IntArray(GameMode.values().size)
        for (m in ballots.values) counts[m.ordinal]++
        if (!expired) {
            for (m in GameMode.values()) {
                if (counts[m.ordinal] * 2 > roomSize) return m
            }
            return null
        }
        val voters = ballots.size
        if (voters <= 0) return null
        var best = -1
        var bestCount = 0
        var tie = false
        for (i in counts.indices) {
            if (counts[i] > bestCount) {
                bestCount = counts[i]
                best = i
                tie = false
            } else if (counts[i] == bestCount && bestCount > 0) {
                tie = true
            }
        }
        if (tie || best < 0 || bestCount * 2 <= voters) return null
        return byOrdinal(best)
    }

    fun resolveMapVote(
        ballots: Map<String, ArenaMap>,
        pool: List<ArenaMap>,
        roomSize: Int,
        expired: Boolean,
        pickIndex: (Int) -> Int
    ): ArenaMap? {
        val maps = if (pool.isNotEmpty()) pool else listOf(ArenaMap.THE_HULL)   // v9.73
        val counts = HashMap<ArenaMap, Int>()
        for (m in maps) counts[m] = 0
        for (m in ballots.values) if (m in counts) counts[m] = (counts[m] ?: 0) + 1
        if (!expired) {
            for (m in maps) if ((counts[m] ?: 0) * 2 > roomSize) return m
            return null
        }
        val best = counts.values.maxOrNull() ?: 0
        val tied = maps.filter { (counts[it] ?: 0) == best }
        return tied[pickIndex(tied.size).coerceIn(0, tied.lastIndex)]
    }
}
