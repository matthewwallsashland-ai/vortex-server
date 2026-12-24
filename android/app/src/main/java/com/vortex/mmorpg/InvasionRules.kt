package com.vortex.mmorpg

/**
 * v8.22: Pure rules for Invasion Mode wave spawning, monster escalation,
 * boss waves, Base HP, and wave-clear bonus awards.
 */
object InvasionRules {
    const val PHASE_PREP = 0
    const val PHASE_ACTIVE = 1
    const val PHASE_INTERMISSION = 2
    const val PHASE_DEFEATED = 3

    const val PREP_SECONDS = 5f
    const val INTERMISSION_SECONDS = 8f
    const val DEFEAT_RESET_SECONDS = 8f
    const val HERO_RESPAWN_SECONDS = 5f
    const val BASE_ATTACK_RANGE = 148f
    const val HERO_AGGRO_RANGE = 265f
    const val BASE_WAVE_HEAL_FRAC = 0.12f

    fun baseMaxHp(heroLv: Int, guests: Int): Int =
        1000 + (heroLv - 1).coerceAtLeast(0) * 45 + guests.coerceAtLeast(0) * 250

    fun waveMonsterCount(wave: Int, guests: Int): Int {
        val w = wave.coerceAtLeast(1)
        val raw = (10f + (w - 1) * 3.5f) * (1f + guests.coerceAtLeast(0) * 0.25f)
        return raw.toInt().coerceIn(8, 64)
    }

    fun waveHpMult(wave: Int, guests: Int): Float {
        val w = wave.coerceAtLeast(1)
        return (1f + (w - 1) * 0.18f) * (1f + guests.coerceAtLeast(0) * 0.25f)
    }

    fun waveDmgMult(wave: Int): Float = 1f + (wave.coerceAtLeast(1) - 1) * 0.10f

    fun waveSpeedMult(wave: Int): Float = (1f + (wave.coerceAtLeast(1) - 1) * 0.025f).coerceAtMost(1.38f)

    fun bossCountForWave(wave: Int): Int = when {
        wave >= 12 && wave % 3 == 0 -> 2
        wave >= 10 -> 1
        wave >= 3 && wave % 3 == 0 -> 1
        else -> 0
    }

    fun isBossWave(wave: Int): Boolean = bossCountForWave(wave) > 0

    fun waveBonusXp(heroLv: Int, wave: Int): Int {
        val mult = if (isBossWave(wave)) 2f else 1f
        return ((140 + heroLv.coerceAtLeast(1) * 35) * (1f + (wave.coerceAtLeast(1) - 1) * 0.28f) * mult).toInt()
    }

    fun waveBonusCoins(heroLv: Int, wave: Int): Int {
        val mult = if (isBossWave(wave)) 2f else 1f
        return ((45 + heroLv.coerceAtLeast(1) * 14) * (1f + (wave.coerceAtLeast(1) - 1) * 0.24f) * mult).toInt()
    }

    fun baseSiegeDamage(wave: Int, isBoss: Boolean): Int {
        val base = if (isBoss) 38f else 9f
        return (base * waveDmgMult(wave)).toInt().coerceAtLeast(4)
    }

    // v9.39: every name is a real MonsterType (13 invented names used to fall back to ZOMBIE).
    val TIER1_MONSTERS = listOf(
        "ZOMBIE", "SKELETON", "FERALDOG", "BRIAR_SPRITE", "SPIDERLING", "MOON_WOLF", "BOG_TOAD"
    )
    val TIER2_MONSTERS = listOf(
        "GHOUL", "BONE_HOUND", "SKELETON_MAGE", "WRAITH", "SHADOW_PANTHER", "SPORE_SHROOM", "DEMON_SPIDER", "MOSSY_TREANT"
    )
    val TIER3_MONSTERS = listOf(
        "GRAVE_WARDEN", "VAMPIRE", "HAUNTED_ARMOR", "MOSS_GOLEM", "GHOUL_HOUND", "GARGOYLE", "FOREST_TROLL"
    )
    val BOSS_POOL = listOf(
        "BROODMOTHER", "ELDER_TREANT", "FENRIR", "BRAMBLE_QUEEN",
        "MIRE_HYDRA", "HOLLOW_KNIGHT", "DUSK_DRAGON", "FUNGAL_COLOSSUS",
        "THORNMAW", "STORM_WYRM", "LICH", "GRAVE_COLOSSUS"
    )

    fun pickMonsterName(wave: Int, roll: Float, idxRoll: Int): String {
        val pool = when {
            wave <= 2 -> if (roll < 0.80f) TIER1_MONSTERS else TIER2_MONSTERS
            wave <= 5 -> when {
                roll < 0.35f -> TIER1_MONSTERS
                roll < 0.85f -> TIER2_MONSTERS
                else -> TIER3_MONSTERS
            }
            else -> when {
                roll < 0.15f -> TIER1_MONSTERS
                roll < 0.55f -> TIER2_MONSTERS
                else -> TIER3_MONSTERS
            }
        }
        return pool[(idxRoll and 0x7FFFFFFF) % pool.size]
    }

    fun pickBossName(wave: Int, bossSlot: Int, roll: Int): String =
        BOSS_POOL[((wave * 3 + bossSlot * 5 + (roll and 0x7FFFFFFF)) % BOSS_POOL.size)]

    fun laneName(lane: Int): String = when (lane) {
        0 -> "North Gate"
        1 -> "Center Gate"
        else -> "South Gate"
    }
}
