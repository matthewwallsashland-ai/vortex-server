package com.vortex.mmorpg

/** v9.41: scaling-stat labels for spell/skill cards and lists.
 *  Audited against the cast/use code: spellStatBonus = higher of
 *  INT/CHA full + lower half; kit spells add best INT/WIS/CHA;
 *  weapon skills use the equipped weapon's stat. Anything not
 *  listed scales with ability level only. */
object Scaling941 {
    fun spell(s: SpellType): String = when (s) {
            SpellType.MAGIC_MISSILE, SpellType.LIFE_DRAIN, SpellType.FIREBALL, SpellType.CHAIN_LIGHTNING, SpellType.METEOR, SpellType.THUNDERSTRIKE, SpellType.HOLY_SMITE, SpellType.SHADOW_BOLT -> "Scales: INT + CHA (higher full, lower half)"
            SpellType.FROST_NOVA, SpellType.BLIZZARD, SpellType.POISON_CLOUD, SpellType.EARTHQUAKE, SpellType.ICE_LANCE, SpellType.BALL_LIGHTNING, SpellType.BONE_SPEAR, SpellType.CORPSE_EXPLOSION, SpellType.BONE_ARMOR, SpellType.BONE_PRISON, SpellType.DEATH_COIL, SpellType.PLAGUE, SpellType.VENOM_BOLT -> "Scales: INT"
            SpellType.CONSECRATE, SpellType.HOLY_NOVA, SpellType.SUNBEAM, SpellType.TURN_UNDEAD, SpellType.HAMMER_OF_JUSTICE, SpellType.HALO -> "Scales: CHA"
            SpellType.RADIANT_MEND, SpellType.RENEW, SpellType.MEND_ALLY -> "Scales: WIS + CHA (healing, higher full, lower half)"
            SpellType.JUDGMENT, SpellType.WRATH, SpellType.ENTANGLING_ROOTS, SpellType.DISSONANCE, SpellType.SHATTERING_NOTE, SpellType.VICIOUS_MOCKERY -> "Scales: best of INT / WIS / CHA"
            SpellType.VOID_RIFT, SpellType.STORM_CROWN -> "Scales: INT + CHA (higher full, lower half)"
            SpellType.SHARD_STORM, SpellType.TIME_FRACTURE, SpellType.GLACIER_PRISON, SpellType.GLASS_SHATTER, SpellType.BLOOD_NOVA -> "Scales: INT"
            SpellType.HOLLOW_GRASP, SpellType.STARFALL, SpellType.OATHBREAKER -> "Scales: CHA"
            SpellType.PHOENIX_REBIRTH -> "Scales: WIS + CHA (healing) + CHA (nova)"
            SpellType.THORN_MAZE -> "Scales: WIS"
            SpellType.SHARD_GOLEM_FORM -> "Scales: INT (HP and hits)"
            SpellType.HOLLOW_WRAITH_FORM -> "Scales: CHA (hits)"
            SpellType.DRAGON_FORM -> "Scales: CHA (HP, hits and aura)"
            SpellType.BLACK_HOLE -> "Scales: INT (tick) + INT/CHA (implode)"
            SpellType.SPIRIT_WOLVES -> "Scales: best of INT / WIS / CHA (wolves, half)"
            else -> "Scales: ability level only"
        }

    fun skill(s: SkillType): String = when (s) {
            SkillType.WHIRLWIND, SkillType.POWER_SHOT, SkillType.BLADE_FLURRY, SkillType.LEAP_STRIKE, SkillType.MULTISHOT, SkillType.EXECUTE, SkillType.COUNTERATTACK, SkillType.BACKSTAB, SkillType.CLEAVE, SkillType.SUNDER_ARMOR, SkillType.CRUSADER_STRIKE, SkillType.SMITE, SkillType.DIVINE_STORM, SkillType.HOLY_CHARGE, SkillType.AVENGERS_SHIELD, SkillType.REBUKE, SkillType.MAUL, SkillType.SWIPE, SkillType.RAKE, SkillType.POUNCE, SkillType.AIMED_SHOT, SkillType.MULTI_SHOT, SkillType.PIERCING_ARROW, SkillType.CONCUSSIVE_SHOT, SkillType.JAB, SkillType.TIGER_PALM, SkillType.FLYING_KICK, SkillType.SWEEP_KICK, SkillType.CHI_BURST, SkillType.RISING_DRAGON, SkillType.HUNDRED_FISTS, SkillType.PRESSURE_POINT, SkillType.FRENZIED_SLASH, SkillType.REND, SkillType.RAMPAGE, SkillType.BLOODTHIRST, SkillType.RECKLESS_LEAP, SkillType.WHIRLING_AXES, SkillType.SKULL_SPLITTER -> "Scales: weapon stat (STR, Grace finesse, CHA channel)"
            SkillType.SHIELD_BASH, SkillType.GROUND_SLAM -> "Scales: STR"
            SkillType.VENOM_STRIKE -> "Scales: DEX"
            SkillType.PROXY_GRENADE, SkillType.NAPALM_GRENADE, SkillType.PARRY_STANCE -> "Scales: Grace"
            SkillType.BATTLE_SHOUT -> "Scales: CON (healing)"
            SkillType.SOUL_CLEAVE, SkillType.CRIMSON_RUSH -> "Scales: weapon stat (STR, Grace finesse, CHA channel)"
            SkillType.TITAN_LEAP, SkillType.EARTHSHATTER, SkillType.AEGIS_CHARGE -> "Scales: STR"
            SkillType.ARROW_RAIN -> "Scales: best of DEX / Grace"
            SkillType.SHADOW_EXECUTION, SkillType.STORM_DANCE, SkillType.VOID_STEP_STRIKE -> "Scales: Grace"
            SkillType.VIPER_DANCE, SkillType.HUNTERS_VOLLEY -> "Scales: DEX"
            SkillType.PHALANX_WALL -> "Scales: CON (shield)"
            SkillType.DIRE_WOLF_FORM -> "Scales: Grace (hits)"
            SkillType.SCAR_BEAR_FORM -> "Scales: CON (HP and hits)"
            SkillType.VAMPIRE_FORM -> "Scales: CHA (hits and life drink)"
            SkillType.FAN_OF_KNIVES -> "Scales: best of DEX / Grace"
            else -> "Scales: ability level only"
        }
}
