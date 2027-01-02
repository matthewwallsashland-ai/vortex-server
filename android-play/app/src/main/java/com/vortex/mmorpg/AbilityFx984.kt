package com.vortex.mmorpg

/**
 * v9.84: a distinct cast signature for every spell and skill.
 *
 * Most core abilities already had bespoke projectiles, zones or bursts, but
 * the 108 kit abilities shared generic per-kind effects, the 24 v9.43
 * abilities shared one burst/ring, and passives had no visible presence.
 * This catalog gives every ability a motif (by school or class) plus a
 * stable per-ability seed, so point count, rotation, inner polygon and
 * spark pattern differ from ability to ability while staying themed.
 * Pure data/math: GameView draws it through the existing capped Fx pool.
 */
object AbilityFx984 {
    // Motifs. Keep append-only: the motif rides in Fx.bend over the wire.
    const val EMBER = 0
    const val FROST = 1
    const val STORM = 2
    const val RADIANT = 3
    const val NECROTIC = 4
    const val VENOM = 5
    const val ARCANE = 6
    const val VOID = 7
    const val THORN = 8
    const val GLASS = 9
    const val EARTH = 10
    const val MARTIAL = 11
    const val SONG = 12
    const val ARROW = 13
    const val CHI = 14
    const val BLOOD = 15
    const val OATH = 16
    const val SHADOW = 17
    const val TIME = 18
    const val STAR = 19

    /** Stable positive seed from the ability name (same on every phone). */
    fun seed(name: String): Int {
        var h = 2166136261L
        for (c in name) {
            h = h xor c.code.toLong()
            h = (h * 16777619L) and 0xFFFFFFFFL
        }
        return (h % 997L).toInt()
    }

    /**
     * Motif for an ability. [group] is the spell school, or the kit class
     * for kit abilities; name keywords win for martial skills so e.g.
     * Venom Blade reads venom and Shadow Step reads shadow.
     */
    fun motif(name: String, group: String): Int {
        val n = name
        when {
            "VENOM" in n || "POISON" in n || "TOXIC" in n || "VIPER" in n || "NOXIOUS" in n || "PLAGUE" in n -> return VENOM
            "SHADOW" in n || "VANISH" in n || "AMBUSH" in n || "BACKSTAB" in n -> return SHADOW
            "BLOOD" in n || "CRIMSON" in n || "VAMPIR" in n || "REND" in n -> return BLOOD
            "TIME" in n || "HASTE" in n -> return TIME
            "GLASS" in n || "MIRROR" in n -> return GLASS
            "VOID" in n || "BLACK_HOLE" in n || "HOLLOW" in n -> return VOID
            "THORN" in n || "ROOT" in n || "INSECT" in n -> return THORN
            "FROST" in n || "ICE" in n || "GLACIER" in n || "BLIZZARD" in n || "RIME" in n -> return FROST
            "STORM" in n || "THUNDER" in n || "LIGHTNING" in n -> return STORM
            "EMBER" in n || "FIRE" in n || "PHOENIX" in n || "METEOR" in n || "NAPALM" in n -> return EMBER
            "SONG" in n || "DIRGE" in n || "CRESCENDO" in n || "DISSONANCE" in n || "LULLABY" in n ||
                "DISCORD" in n || "MOCKERY" in n || "RESONANCE" in n || "INSPIRE" in n -> return SONG
            "ARROW" in n || "SHOT" in n || "VOLLEY" in n || "MULTISHOT" in n || "HUNTER" in n -> return ARROW
        }
        return when (group) {
            "Ember" -> EMBER
            "Frost" -> FROST
            "Storm" -> STORM
            "Radiant" -> RADIANT
            "Necrotic" -> NECROTIC
            "Venom" -> VENOM
            "Arcane", "Force" -> ARCANE
            "Void" -> VOID
            "Thorn" -> THORN
            "Glass" -> GLASS
            "Earth" -> EARTH
            "PALADIN" -> OATH
            "DRUID" -> THORN
            "RANGER" -> ARROW
            "MONK" -> CHI
            "BARD" -> SONG
            "BERSERKER" -> BLOOD
            else -> if (group == "Martial") MARTIAL else STAR
        }
    }

    /** Secondary accent color per motif (the ability's own color is primary). */
    fun accent(motif: Int): Int = when (motif) {
        EMBER -> rgb(0xFF, 0xDD, 0x55)
        FROST -> rgb(0xFF, 0xFF, 0xFF)
        STORM -> rgb(0xFF, 0xF2, 0x66)
        RADIANT, OATH -> rgb(0xFF, 0xFF, 0xE8)
        NECROTIC -> rgb(0x88, 0xEE, 0xAA)
        VENOM -> rgb(0xDD, 0xFF, 0x66)
        ARCANE -> rgb(0xFF, 0xCC, 0xFF)
        VOID -> rgb(0x44, 0xDD, 0xFF)
        THORN -> rgb(0xBB, 0xFF, 0x88)
        GLASS -> rgb(0xFF, 0xFF, 0xFF)
        EARTH -> rgb(0xFF, 0xCC, 0x88)
        MARTIAL -> rgb(0xFF, 0xF2, 0xCC)
        SONG -> rgb(0xFF, 0xBB, 0xEE)
        ARROW -> rgb(0xEE, 0xFF, 0xBB)
        CHI -> rgb(0xFF, 0xEE, 0xCC)
        BLOOD -> rgb(0xFF, 0x88, 0x88)
        SHADOW -> rgb(0xBB, 0x99, 0xFF)
        TIME -> rgb(0xCC, 0xFF, 0xFF)
        else -> rgb(0xFF, 0xFF, 0xFF)
    }

    /** FxSpark kind: 0 glow, 1 ember, 2 shard streak, 3 twinkle, 4 smoke. */
    fun sparkKind(motif: Int): Int = when (motif) {
        EMBER, BLOOD -> 1
        FROST, GLASS, ARROW, MARTIAL, EARTH, THORN -> 2
        RADIANT, OATH, ARCANE, SONG, CHI, STAR, TIME -> 3
        NECROTIC, VENOM, SHADOW, VOID -> 4
        else -> 0
    }

    /** Motifs whose sparks rise (heals, flames, songs) instead of bursting out. */
    fun rises(motif: Int): Boolean =
        motif == EMBER || motif == RADIANT || motif == OATH || motif == SONG || motif == CHI

    /** Motifs whose sparks spiral inward (void, shadow, time). */
    fun implodes(motif: Int): Boolean = motif == VOID || motif == SHADOW || motif == TIME

    /** Points/spokes for the signature, 5..10 by seed: no two alike by eye. */
    fun points(seed: Int): Int = 5 + seed % 6

    /** Deterministic 0..1 jitter from seed + index (no allocation, no Random). */
    fun jitter(seed: Int, i: Int): Float {
        var h = (seed * 2654435761L + i * 40503L) and 0xFFFFL
        h = h xor (h shr 8)
        return (h % 1000L) / 1000f
    }

    private fun rgb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}
