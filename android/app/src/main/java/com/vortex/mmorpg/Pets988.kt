package com.vortex.mmorpg

import android.graphics.Color
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * v9.88: PETS. Fifty-two companions, four themed to each PvM map (v9.89 added 26).
 * Common/rare pets can be bought in MENU > PETS; every pet can drop
 * from monsters on its home map (bosses much more often), and quest
 * completions can award one. The equipped pet follows, fights (or
 * heals), earns XP from kills and levels to 20. Other players see it
 * through the existing "ov" visual sync (key "pt").
 */
object Pets988 {
    enum class Ability(val label: String, val desc: String) {
        MELEE("Bite", "Dashes in and bites the nearest monster"),
        RANGED("Bolt", "Fires a themed bolt from range"),
        NOVA("Nova", "Pulses damage to every monster nearby"),
        HEAL("Mend", "Heals you when you are hurt"),
        SLOW("Chill", "Hits slow monsters down"),
        BURN("Ember", "Hits set monsters burning")
    }

    data class Def(
        val id: String,
        val name: String,
        val map: ArenaMap,
        val rarity: Int,          // 0 common, 1 rare, 2 epic, 3 legendary
        val price: Int,           // 0 = drop/quest only
        val ability: Ability,
        val color: Int,
        val power: Double,
        val speed: Float,
        val scale: Float,
        val desc: String
    ) {
        val rarityName: String get() = arrayOf("Common", "Rare", "Epic", "Legendary")[rarity]
        val rarityColor: Int get() = arrayOf(
            Color.rgb(0xC8, 0xD0, 0xDC), Color.rgb(0x4A, 0xC8, 0xFF),
            Color.rgb(0xB0, 0x6B, 0xFF), Color.rgb(0xFF, 0xB0, 0x2A))[rarity]
    }

    val PETS: List<Def> = listOf(
        Def("bone_pup", "Bone Pup", ArenaMap.GRAVEYARD, 0, 400, Ability.MELEE, Color.rgb(0xE8, 0xE4, 0xD0), 1.0, 300f, 0.92f, "A loyal undead puppy from the crypts."),
        Def("grave_bat", "Grave Bat", ArenaMap.GRAVEYARD, 1, 1200, Ability.RANGED, Color.rgb(0x9A, 0x6B, 0xFF), 1.05, 340f, 0.85f, "Carries a tiny lantern for the dead."),
        Def("thorn_fox", "Thorn Fox", ArenaMap.DARK_FOREST, 0, 400, Ability.MELEE, Color.rgb(0x6A, 0xC8, 0x4A), 1.0, 330f, 0.92f, "Its tail is all thorns and attitude."),
        Def("moss_owl", "Moss Owl", ArenaMap.DARK_FOREST, 1, 1200, Ability.HEAL, Color.rgb(0x8A, 0xEE, 0xAA), 1.0, 290f, 0.9f, "Old forest magic mends your wounds."),
        Def("ember_salamander", "Ember Salamander", ArenaMap.ASHEN_WASTES, 0, 450, Ability.BURN, Color.rgb(0xFF, 0x7A, 0x2A), 1.0, 290f, 0.9f, "Spits little coals that keep burning."),
        Def("ash_jackal", "Ash Jackal", ArenaMap.ASHEN_WASTES, 1, 1250, Ability.MELEE, Color.rgb(0xC8, 0xB8, 0xA8), 1.1, 350f, 0.95f, "Runs the ash fields hunting sparks."),
        Def("frost_wolf_pup", "Frost Wolf Pup", ArenaMap.FROZEN_HOLLOW, 0, 450, Ability.SLOW, Color.rgb(0x9A, 0xE6, 0xFF), 1.0, 330f, 0.92f, "Every bite leaves frost on the wound."),
        Def("rime_lynx", "Rime Lynx", ArenaMap.FROZEN_HOLLOW, 2, 0, Ability.RANGED, Color.rgb(0xB8, 0xEC, 0xFF), 1.2, 360f, 0.95f, "Ice crystals sing when it pounces."),
        Def("tide_crab", "Tide Crab", ArenaMap.SUNKEN_RUINS, 0, 400, Ability.NOVA, Color.rgb(0x2A, 0xC8, 0xB8), 1.0, 260f, 0.95f, "Snaps a ring of sea-spray around itself."),
        Def("coral_seahorse", "Coral Seahorse", ArenaMap.SUNKEN_RUINS, 1, 1200, Ability.HEAL, Color.rgb(0xFF, 0x9A, 0xB8), 1.0, 280f, 0.88f, "Drowned-ruin tides knit you back together."),
        Def("haunted_cat", "Haunted Cat", ArenaMap.HAUNTED_MANOR, 1, 1250, Ability.MELEE, Color.rgb(0x8A, 0xFF, 0xC8), 1.1, 350f, 0.9f, "Nine lives, all of them spooky."),
        Def("manor_raven", "Manor Raven", ArenaMap.HAUNTED_MANOR, 2, 0, Ability.RANGED, Color.rgb(0xB8, 0x8A, 0xFF), 1.2, 370f, 0.9f, "It stole the brass key. It keeps it."),
        Def("shard_wolf", "Shard Wolf", ArenaMap.THE_SCAR, 2, 0, Ability.MELEE, Color.rgb(0xB0, 0x6B, 0xFF), 1.3, 360f, 1.0f, "Crystal shards grow along its spine."),
        Def("void_kitten", "Void Kitten", ArenaMap.THE_SCAR, 3, 0, Ability.NOVA, Color.rgb(0x7A, 0x4A, 0xFF), 1.45, 340f, 0.88f, "A kitten-shaped hole in the world."),
        Def("hull_parrot", "Hull Parrot", ArenaMap.THE_HULL, 0, 400, Ability.RANGED, Color.rgb(0xFF, 0xC8, 0x6A), 1.0, 340f, 0.88f, "Ship's parrot. Knows every swear aboard."),
        Def("brass_beetle", "Brass Beetle", ArenaMap.THE_HULL, 1, 1200, Ability.NOVA, Color.rgb(0xF2, 0xCC, 0x33), 1.1, 270f, 0.92f, "Clockwork heart, star-iron shell."),
        Def("crystal_fox", "Crystal Fox", ArenaMap.CRYSTAL_CAVERNS, 2, 0, Ability.RANGED, Color.rgb(0xC8, 0x9A, 0xFF), 1.25, 360f, 0.95f, "Refracts cavern light into bolts."),
        Def("geode_turtle", "Geode Turtle", ArenaMap.CRYSTAL_CAVERNS, 1, 1250, Ability.HEAL, Color.rgb(0x9A, 0x7A, 0xFF), 1.05, 240f, 0.98f, "Amethyst shell, patient healing."),
        Def("mire_frog", "Mire Frog", ArenaMap.BLOOD_MIRE, 0, 400, Ability.SLOW, Color.rgb(0x9A, 0xE6, 0x6A), 1.0, 300f, 0.9f, "Its croak makes monsters sluggish."),
        Def("blood_bat", "Blood Bat", ArenaMap.BLOOD_MIRE, 2, 0, Ability.BURN, Color.rgb(0xFF, 0x4A, 0x5A), 1.25, 370f, 0.9f, "Crimson wings over red pools."),
        Def("sky_griffin", "Sky Griffin Chick", ArenaMap.SKY_RUINS, 2, 0, Ability.MELEE, Color.rgb(0xFF, 0xE0, 0x8A), 1.3, 360f, 0.95f, "Half eagle, half lion, all brave."),
        Def("cloud_serpent", "Cloud Serpent", ArenaMap.SKY_RUINS, 3, 0, Ability.RANGED, Color.rgb(0xFF, 0xF0, 0xB8), 1.45, 380f, 0.95f, "It swims through storm clouds."),
        Def("magma_pup", "Magma Pup", ArenaMap.EMBER_DEPTHS, 1, 1350, Ability.BURN, Color.rgb(0xFF, 0x5A, 0x1A), 1.15, 310f, 0.92f, "Rock puppy with lava in its veins."),
        Def("ember_phoenix", "Ember Phoenix Chick", ArenaMap.EMBER_DEPTHS, 3, 0, Ability.NOVA, Color.rgb(0xFF, 0x8A, 0x3A), 1.5, 350f, 0.95f, "Born again every time it sneezes."),
        Def("frost_dragon", "Frost Dragon Whelp", ArenaMap.FROST_KINGS_TOMB, 3, 0, Ability.SLOW, Color.rgb(0xA8, 0xE4, 0xFF), 1.5, 350f, 0.98f, "The Frost King's smallest subject."),
        Def("snow_owl", "Snow Owl", ArenaMap.FROST_KINGS_TOMB, 2, 0, Ability.HEAL, Color.rgb(0xD8, 0xF2, 0xFF), 1.2, 320f, 0.92f, "Wears a tiny crown of ice."),
        Def("crypt_spider", "Crypt Spider", ArenaMap.GRAVEYARD, 1, 1200, Ability.SLOW, Color.rgb(0xC8, 0xBE, 0xFF), 1.08, 320f, 0.9f, "Spins grave-silk snares."),
        Def("ghost_ferret", "Ghost Ferret", ArenaMap.GRAVEYARD, 2, 0, Ability.MELEE, Color.rgb(0x96, 0xFF, 0xE6), 1.25, 380f, 0.88f, "Steals shinies from the dead."),
        Def("briar_boar", "Briar Boar", ArenaMap.DARK_FOREST, 0, 450, Ability.MELEE, Color.rgb(0x78, 0xB4, 0x50), 1.05, 300f, 0.98f, "A walking thicket with tusks."),
        Def("moon_moth", "Moon Moth", ArenaMap.DARK_FOREST, 2, 0, Ability.HEAL, Color.rgb(0xC8, 0xDC, 0xFF), 1.2, 300f, 0.9f, "Moon-dust that mends wounds."),
        Def("cinder_scorpion", "Cinder Scorpion", ArenaMap.ASHEN_WASTES, 1, 1250, Ability.BURN, Color.rgb(0xFF, 0x78, 0x28), 1.12, 320f, 0.92f, "Its sting smoulders for hours."),
        Def("smoke_serpent", "Smoke Serpent", ArenaMap.ASHEN_WASTES, 3, 0, Ability.RANGED, Color.rgb(0xB4, 0xAA, 0xBE), 1.45, 360f, 0.95f, "A snake made of battlefield smoke."),
        Def("ice_penguin", "Ice Penguin", ArenaMap.FROZEN_HOLLOW, 0, 400, Ability.SLOW, Color.rgb(0xAA, 0xE6, 0xFF), 1.0, 290f, 0.88f, "Slides everywhere. Judges everyone."),
        Def("glacier_yak", "Glacier Yak Calf", ArenaMap.FROZEN_HOLLOW, 2, 0, Ability.MELEE, Color.rgb(0xDC, 0xF0, 0xFF), 1.28, 280f, 1.02f, "Small yak, mountain-sized stubbornness."),
        Def("pearl_octopus", "Pearl Octopus", ArenaMap.SUNKEN_RUINS, 1, 1200, Ability.NOVA, Color.rgb(0xFF, 0xB4, 0xD2), 1.1, 290f, 0.92f, "Eight arms, one perfect pearl."),
        Def("lantern_eel", "Lantern Eel", ArenaMap.SUNKEN_RUINS, 2, 0, Ability.RANGED, Color.rgb(0x5A, 0xFF, 0xDC), 1.25, 350f, 0.92f, "It lights the drowned dark."),
        Def("clockwork_mouse", "Clockwork Mouse", ArenaMap.HAUNTED_MANOR, 0, 450, Ability.MELEE, Color.rgb(0xF0, 0xC8, 0x78), 1.0, 370f, 0.82f, "It winds itself at midnight."),
        Def("gargoyle_pup", "Gargoyle Pup", ArenaMap.HAUNTED_MANOR, 3, 0, Ability.NOVA, Color.rgb(0xBE, 0xAA, 0xFF), 1.48, 320f, 0.95f, "Stone by day, menace by night."),
        Def("crater_lizard", "Crater Lizard", ArenaMap.THE_SCAR, 1, 1350, Ability.BURN, Color.rgb(0xBE, 0x82, 0xFF), 1.15, 330f, 0.92f, "Violet scales, crater heat."),
        Def("star_shardling", "Star Shardling", ArenaMap.THE_SCAR, 3, 0, Ability.RANGED, Color.rgb(0xDC, 0xB4, 0xFF), 1.5, 350f, 0.88f, "A living splinter of the Fallen Star."),
        Def("bilge_rat", "Bilge Rat", ArenaMap.THE_HULL, 0, 400, Ability.MELEE, Color.rgb(0xC8, 0xAA, 0x82), 1.0, 360f, 0.85f, "Knows every secret below deck."),
        Def("rope_monkey", "Rope Monkey", ArenaMap.THE_HULL, 1, 1250, Ability.RANGED, Color.rgb(0xFF, 0xBE, 0x6E), 1.12, 370f, 0.9f, "Swings the rigging like home."),
        Def("quartz_bunny", "Quartz Bunny", ArenaMap.CRYSTAL_CAVERNS, 0, 450, Ability.HEAL, Color.rgb(0xFF, 0xE6, 0xFF), 1.05, 350f, 0.85f, "Crystal ears hum healing notes."),
        Def("prism_moth", "Prism Moth", ArenaMap.CRYSTAL_CAVERNS, 3, 0, Ability.RANGED, Color.rgb(0xFF, 0xC8, 0xFF), 1.48, 340f, 0.92f, "Its wings split light into rainbows."),
        Def("thorn_turtle", "Thorn Turtle", ArenaMap.BLOOD_MIRE, 1, 1200, Ability.NOVA, Color.rgb(0x8C, 0xDC, 0x78), 1.12, 250f, 0.98f, "A swamp fortress on four legs."),
        Def("leech_whelp", "Leech Whelp", ArenaMap.BLOOD_MIRE, 2, 0, Ability.BURN, Color.rgb(0xFF, 0x5A, 0x6E), 1.28, 320f, 0.9f, "It only wants a little blood. Probably."),
        Def("zephyr_hawk", "Zephyr Hawk", ArenaMap.SKY_RUINS, 1, 1350, Ability.RANGED, Color.rgb(0xFF, 0xF0, 0xBE), 1.18, 390f, 0.9f, "Faster than the wind it rides."),
        Def("thunder_foal", "Thunder Foal", ArenaMap.SKY_RUINS, 3, 0, Ability.MELEE, Color.rgb(0xBE, 0xDC, 0xFF), 1.5, 380f, 0.98f, "Lightning for a mane, thunder for hooves."),
        Def("cinder_bat", "Cinder Bat", ArenaMap.EMBER_DEPTHS, 1, 1250, Ability.BURN, Color.rgb(0xFF, 0x8C, 0x46), 1.15, 380f, 0.88f, "Wings edged with living embers."),
        Def("forge_golem", "Forge Golem Mini", ArenaMap.EMBER_DEPTHS, 2, 0, Ability.MELEE, Color.rgb(0xFF, 0xAA, 0x5A), 1.32, 260f, 1.0f, "A pocket-sized forge with fists."),
        Def("tomb_yeti", "Tomb Yeti Cub", ArenaMap.FROST_KINGS_TOMB, 2, 0, Ability.MELEE, Color.rgb(0xE6, 0xF5, 0xFF), 1.3, 300f, 1.0f, "Fluffy guardian of the frozen tomb."),
        Def("aurora_fox", "Aurora Fox", ArenaMap.FROST_KINGS_TOMB, 3, 0, Ability.HEAL, Color.rgb(0x96, 0xFF, 0xE6), 1.5, 360f, 0.95f, "The northern lights, given a tail.")
    )

    fun byId(id: String): Def? = PETS.firstOrNull { it.id == id }
    fun indexOf(id: String): Int = PETS.indexOfFirst { it.id == id }
    fun forMap(map: ArenaMap): List<Def> = PETS.filter { it.map == map }

    const val MAX_LEVEL = 20
    fun xpNeed(level: Int): Int = 40 * max(1, level)

    /** One hit from a pet: grows with hero level and pet level, rarity power on top. */
    fun damage(def: Def, heroLevel: Int, petLevel: Int): Int =
        max(1, ((6.0 + heroLevel * 2.2) * (1.0 + (petLevel - 1) * 0.09) * def.power).roundToInt())

    fun heal(def: Def, heroLevel: Int, petLevel: Int, heroMaxHp: Int): Int =
        healAmount(def, petLevel, heroMaxHp, 0.08)

    fun cooldown(def: Def): Float = when (def.ability) {
        Ability.MELEE -> 1.1f
        Ability.RANGED -> 1.6f
        Ability.NOVA -> 3.2f
        Ability.HEAL -> 4.0f
        Ability.SLOW -> 1.5f
        Ability.BURN -> 1.8f
    }

    fun range(def: Def): Float = when (def.ability) {
        Ability.MELEE, Ability.BURN -> 120f
        Ability.NOVA -> 190f
        Ability.HEAL -> 0f
        else -> 380f
    }

    /** Drop roll on a kill: home-map pets, weighted toward the rarer one on bosses. */
    fun rollDrop(map: ArenaMap, boss: Boolean, worldBoss: Boolean, rnd: Random): Def? {
        val pool = forMap(map)
        if (pool.isEmpty()) return null
        val chance = when {
            worldBoss -> 0.30f
            boss -> 0.10f
            else -> 0.005f
        }
        if (rnd.nextFloat() >= chance) return null
        // Bosses/world bosses favour the rarer of the map's two pets.
        return if ((boss || worldBoss) && rnd.nextFloat() < 0.65f) pool.maxByOrNull { it.rarity } else pool[rnd.nextInt(pool.size)]
    }

    /** Quest reward roll: any pet, weighted by rarity (legendaries stay rare). */
    fun rollQuest(weekly: Boolean, rnd: Random): Def? {
        if (rnd.nextFloat() >= if (weekly) 0.40f else 0.15f) return null
        val weights = PETS.map { when (it.rarity) { 0 -> 40; 1 -> 24; 2 -> 10; else -> 4 } }
        var roll = rnd.nextInt(weights.sum())
        for (i in PETS.indices) {
            roll -= weights[i]
            if (roll < 0) return PETS[i]
        }
        return PETS[0]
    }



    // ---- stat profile by monster type: trade-offs around the 75% baseline ----
    enum class Profile(val label: String, val hp: Double, val dmg: Double, val def: Double,
                       val speed: Double, val cooldown: Double, val heal: Double) {
        TANK("Tank", 1.35, 0.75, 1.25, 0.85, 1.10, 1.0),
        BRUISER("Bruiser", 1.15, 1.05, 1.00, 0.95, 1.0, 1.0),
        FAST("Fast", 0.80, 0.90, 0.85, 1.30, 0.78, 1.0),
        CASTER("Caster", 0.75, 1.32, 0.80, 1.0, 0.95, 1.05),
        HEALER("Healer", 0.90, 0.70, 0.95, 1.0, 0.90, 1.35),
        SNIPER("Sniper", 0.70, 1.48, 0.75, 1.05, 1.28, 1.0),
        ASSASSIN("Assassin", 0.75, 1.36, 0.82, 1.18, 0.88, 1.0),
        GUARDIAN("Guardian", 1.25, 0.85, 1.38, 0.88, 1.05, 1.15)
    }

    private val PROFILES: Map<String, Profile> = mapOf(
        "bone_pup" to Profile.BRUISER, "grave_bat" to Profile.CASTER,
        "thorn_fox" to Profile.FAST, "moss_owl" to Profile.HEALER,
        "ember_salamander" to Profile.CASTER, "ash_jackal" to Profile.FAST,
        "frost_wolf_pup" to Profile.BRUISER, "rime_lynx" to Profile.ASSASSIN,
        "tide_crab" to Profile.TANK, "coral_seahorse" to Profile.HEALER,
        "haunted_cat" to Profile.ASSASSIN, "manor_raven" to Profile.SNIPER,
        "shard_wolf" to Profile.BRUISER, "void_kitten" to Profile.CASTER,
        "hull_parrot" to Profile.SNIPER, "brass_beetle" to Profile.TANK,
        "crystal_fox" to Profile.CASTER, "geode_turtle" to Profile.GUARDIAN,
        "mire_frog" to Profile.GUARDIAN, "blood_bat" to Profile.ASSASSIN,
        "sky_griffin" to Profile.BRUISER, "cloud_serpent" to Profile.SNIPER,
        "magma_pup" to Profile.TANK, "ember_phoenix" to Profile.CASTER,
        "frost_dragon" to Profile.CASTER, "snow_owl" to Profile.HEALER,
        "crypt_spider" to Profile.GUARDIAN,
        "ghost_ferret" to Profile.ASSASSIN,
        "briar_boar" to Profile.TANK,
        "moon_moth" to Profile.HEALER,
        "cinder_scorpion" to Profile.ASSASSIN,
        "smoke_serpent" to Profile.CASTER,
        "ice_penguin" to Profile.GUARDIAN,
        "glacier_yak" to Profile.TANK,
        "pearl_octopus" to Profile.CASTER,
        "lantern_eel" to Profile.SNIPER,
        "clockwork_mouse" to Profile.FAST,
        "gargoyle_pup" to Profile.GUARDIAN,
        "crater_lizard" to Profile.BRUISER,
        "star_shardling" to Profile.CASTER,
        "bilge_rat" to Profile.FAST,
        "rope_monkey" to Profile.SNIPER,
        "quartz_bunny" to Profile.HEALER,
        "prism_moth" to Profile.CASTER,
        "thorn_turtle" to Profile.TANK,
        "leech_whelp" to Profile.ASSASSIN,
        "zephyr_hawk" to Profile.SNIPER,
        "thunder_foal" to Profile.BRUISER,
        "cinder_bat" to Profile.FAST,
        "forge_golem" to Profile.TANK,
        "tomb_yeti" to Profile.BRUISER,
        "aurora_fox" to Profile.HEALER
    )

    fun profile(def: Def): Profile = PROFILES[def.id] ?: Profile.BRUISER

    // ---- stats: ~75% of the owner (Matthew), scaling with owner level/stats ----
    // v9.91: rarity / profile / pet level / def.power used to stack past the
    // owner (Legendary Sniper hit for 2.61x the owner estimate, Legendary
    // Tank had 149% of owner HP). They are now normalised trade-offs around
    // the 75% baseline with hard caps: a young common pet is well under it,
    // a Lv20 legendary of a specialised profile reaches the cap, never past.
    const val OWNER_SHARE = 0.75
    const val MAX_HP_SHARE = 0.95     // tank/guardian HP cap, fraction of owner HP
    const val MAX_HIT_SHARE = 0.90    // basic-hit cap, fraction of owner hit estimate
    const val MAX_DEF_SHARE = 0.95    // AC cap, fraction of owner AC

    /** Lv1 pet = 80% of its profile, Lv20 = the full profile. */
    private fun maturity(petLevel: Int): Double =
        0.80 + 0.20 * (petLevel.coerceIn(1, MAX_LEVEL) - 1) / (MAX_LEVEL - 1).toDouble()

    /** Common 0.92 .. Legendary 1.00 — rarity is a nudge, not a multiplier stack. */
    private fun rarityFactor(def: Def): Double = 0.92 + def.rarity * 0.027

    /** def.power (1.0..1.5) normalised so it cannot stack with rarity/profile. */
    private fun powerFactor(def: Def): Double = (def.power / 1.25).coerceIn(0.80, 1.10)

    fun maxHp(def: Def, ownerMaxHp: Int, petLevel: Int): Int {
        val share = (OWNER_SHARE * profile(def).hp * maturity(petLevel) * rarityFactor(def))
            .coerceAtMost(MAX_HP_SHARE)
        return max(5, (ownerMaxHp * share).roundToInt())
    }

    /** Pet AC: ~75% of the owner's AC by profile, capped below the owner. */
    fun defense(def: Def, ownerAc: Float, petLevel: Int): Float {
        val raw = ownerAc * OWNER_SHARE * profile(def).def * maturity(petLevel) * rarityFactor(def) +
            petLevel * 0.05 + def.rarity * 0.25
        val cap = if (ownerAc > 0f) ownerAc * MAX_DEF_SHARE else raw
        return minOf(raw, cap).toFloat().coerceAtLeast(0f)
    }

    /** Pet hit: ~75% of the owner's estimated hit by profile, hard-capped. */
    fun hitDamage(def: Def, ownerPower: Int, petLevel: Int): Int {
        val share = (OWNER_SHARE * profile(def).dmg * maturity(petLevel) * rarityFactor(def) * powerFactor(def))
            .coerceAtMost(MAX_HIT_SHARE)
        return max(1, (ownerPower * share).roundToInt())
    }

    /**
     * v9.91: pet heal/shield/ult amount. [baseFrac] is the spell's fraction
     * of owner max HP (basic ~0.08, shield 0.12, ult 0.28 before the fix);
     * profile/rarity/power are normalised and the result is capped, so a
     * Lv20 Aurora Fox ult mends ~18% instead of ~42%.
     */
    fun healAmount(def: Def, petLevel: Int, ownerMaxHp: Int, baseFrac: Double): Int {
        val frac = (baseFrac * OWNER_SHARE * profile(def).heal * maturity(petLevel) *
            rarityFactor(def) * powerFactor(def)).coerceAtMost(0.18)
        return max(2, (ownerMaxHp * frac).roundToInt())
    }

    // ---- skills & spells: 5 per pet, auto-cast AI rotation ----
    enum class SpellKind { BASIC, BOLT, CHAIN, NOVA, HEAL, SHIELD, SLOW, BURN, STUN, EXECUTE, ULT_NOVA, ULT_HEAL }

    data class Spell(
        val name: String,
        val kind: SpellKind,
        val unlockLevel: Int,
        val cooldown: Float,
        val power: Double
    )

    private val KIT_NAMES: Map<String, List<String>> = mapOf(
        "bone_pup" to listOf("Bone Bite", "Grave Lunge", "Rattle Nova", "Soul Fetch", "Crypt Howl"),
        "grave_bat" to listOf("Lantern Bolt", "Echo Screech", "Wing Gust", "Soul Drain", "Midnight Swarm"),
        "thorn_fox" to listOf("Thorn Bite", "Bramble Dash", "Petal Storm", "Root Snare", "Forest Wrath"),
        "moss_owl" to listOf("Moss Mend", "Spore Bolt", "Bark Ward", "Moonlit Renewal", "Elder Grove"),
        "ember_salamander" to listOf("Coal Spit", "Ember Trail", "Ash Burst", "Magma Tongue", "Cinder Eruption"),
        "ash_jackal" to listOf("Ash Bite", "Dust Pounce", "Ember Howl", "Charred Rend", "Ashen Hunt"),
        "frost_wolf_pup" to listOf("Frost Bite", "Snow Dash", "Rime Howl", "Deep Freeze", "Blizzard Pack"),
        "rime_lynx" to listOf("Ice Shard", "Crystal Pounce", "Frost Nova", "Glacier Fang", "Winter's Edge"),
        "tide_crab" to listOf("Spray Nova", "Pearl Shot", "Tide Slam", "Coral Guard", "Maelstrom Snap"),
        "coral_seahorse" to listOf("Tide Mend", "Bubble Bolt", "Reef Ward", "Pearl Renewal", "Ocean's Blessing"),
        "haunted_cat" to listOf("Ghost Claw", "Phase Pounce", "Wail Nova", "Nine Lives Rend", "Manor Haunting"),
        "manor_raven" to listOf("Shadow Peck", "Key Thief Strike", "Murder of Crows", "Omen Bolt", "Ravenstorm"),
        "shard_wolf" to listOf("Shard Bite", "Crystal Lunge", "Shard Nova", "Void Rend", "Scar Alpha"),
        "void_kitten" to listOf("Void Nova", "Star Pounce", "Gravity Well", "Event Horizon", "Kitten Singularity"),
        "hull_parrot" to listOf("Squawk Bolt", "Cracker Barrage", "Rigging Dive", "Captain's Orders", "Broadside Squawk"),
        "brass_beetle" to listOf("Steam Nova", "Rivet Shot", "Gear Grind", "Overpressure", "Engine Overdrive"),
        "crystal_fox" to listOf("Prism Bolt", "Refraction Dash", "Crystal Nova", "Shatter Fang", "Geode Storm"),
        "geode_turtle" to listOf("Amethyst Mend", "Crystal Bolt", "Geode Ward", "Slow Renewal", "Mountain's Patience"),
        "mire_frog" to listOf("Bog Croak", "Mud Spit", "Swamp Nova", "Tongue Lash", "Mire Chorus"),
        "blood_bat" to listOf("Blood Bite", "Crimson Dive", "Sanguine Nova", "Vein Rend", "Blood Moon"),
        "sky_griffin" to listOf("Talon Strike", "Sky Dive", "Wing Buffet", "Storm Screech", "Heaven's Talons"),
        "cloud_serpent" to listOf("Storm Bolt", "Cloud Coil", "Lightning Chain", "Tempest Bite", "Sky Leviathan"),
        "magma_pup" to listOf("Lava Bite", "Rock Toss", "Magma Nova", "Eruption Fetch", "Volcano Pup"),
        "ember_phoenix" to listOf("Flame Nova", "Ember Wing", "Rebirth Flare", "Solar Dive", "Phoenix Ascendant"),
        "frost_dragon" to listOf("Frost Breath", "Ice Tail", "Glacier Nova", "Absolute Zero", "Frost King's Wrath"),
        "snow_owl" to listOf("Snow Mend", "Frost Feather", "Ice Ward", "Aurora Renewal", "Crown of Winter"),
        "crypt_spider" to listOf("Grave Silk", "Web Shot", "Crypt Nova", "Soul Snare", "Tombweb Matriarch"),
        "ghost_ferret" to listOf("Ghost Nip", "Phase Dash", "Wail Flurry", "Soul Thief", "Haunt Unleashed"),
        "briar_boar" to listOf("Briar Gore", "Thorn Charge", "Bramble Nova", "Root Slam", "Ancient Thicket"),
        "moon_moth" to listOf("Moon Mend", "Silver Bolt", "Lunar Ward", "Dream Renewal", "Full Moon Blessing"),
        "cinder_scorpion" to listOf("Cinder Sting", "Ember Skitter", "Ash Nova", "Molten Venom", "Scorpion Pyre"),
        "smoke_serpent" to listOf("Smoke Bolt", "Ash Coil", "Cinder Chain", "Suffocating Veil", "Ashen Leviathan"),
        "ice_penguin" to listOf("Ice Peck", "Belly Slide", "Frost Nova", "Glacier Guard", "Penguin Blizzard"),
        "glacier_yak" to listOf("Glacier Butt", "Ice Charge", "Avalanche Nova", "Permafrost Slam", "Mountain That Walks"),
        "pearl_octopus" to listOf("Pearl Nova", "Ink Bolt", "Tide Grasp", "Coral Bloom", "Kraken's Cousin"),
        "lantern_eel" to listOf("Lantern Bolt", "Shock Chain", "Abyss Nova", "Deep Current", "Leviathan's Lantern"),
        "clockwork_mouse" to listOf("Gear Nip", "Spring Dash", "Chime Nova", "Escapement Rend", "Grandfather's Revenge"),
        "gargoyle_pup" to listOf("Stone Nova", "Wing Slam", "Grave Bolt", "Statue's Wrath", "Manor Awakens"),
        "crater_lizard" to listOf("Shard Bite", "Crater Spit", "Violet Nova", "Star-Iron Rend", "Crater King"),
        "star_shardling" to listOf("Star Bolt", "Shard Chain", "Void Nova", "Gravity Lash", "Fallen Star Reborn"),
        "bilge_rat" to listOf("Bilge Bite", "Rope Dash", "Rat Nova", "Plank Rend", "Mutiny"),
        "rope_monkey" to listOf("Coconut Shot", "Rigging Swing", "Banana Barrage", "Captain's Mockery", "Broadside Monkey"),
        "quartz_bunny" to listOf("Quartz Mend", "Prism Hop", "Crystal Ward", "Geode Renewal", "Cavern Lullaby"),
        "prism_moth" to listOf("Prism Bolt", "Rainbow Chain", "Refraction Nova", "Spectrum Lash", "Living Rainbow"),
        "thorn_turtle" to listOf("Thorn Nova", "Mire Slam", "Bog Bolt", "Shell Guard", "Swamp Fortress"),
        "leech_whelp" to listOf("Blood Drain", "Crimson Lunge", "Sanguine Nova", "Vein Feast", "Blood Mire Horror"),
        "zephyr_hawk" to listOf("Zephyr Bolt", "Sky Dive", "Wind Chain", "Storm Talons", "Heaven's Arrow"),
        "thunder_foal" to listOf("Thunder Kick", "Storm Gallop", "Lightning Nova", "Tempest Charge", "Sky Stampede"),
        "cinder_bat" to listOf("Ember Bite", "Cinder Dive", "Flame Nova", "Ash Rend", "Inferno Swarm"),
        "forge_golem" to listOf("Forge Fist", "Anvil Slam", "Magma Nova", "Tempered Guard", "Living Foundry"),
        "tomb_yeti" to listOf("Yeti Swipe", "Snowball Barrage", "Blizzard Nova", "Avalanche Hug", "Tomb Guardian"),
        "aurora_fox" to listOf("Aurora Mend", "Starlight Bolt", "Aurora Ward", "Polar Renewal", "Skyfire Blessing")
    )

    /** Five auto-cast skills/spells; unlocks at pet Lv1/5/10/15/20. */
    fun kit(def: Def): List<Spell> {
        val names = KIT_NAMES[def.id] ?: listOf("Bite", "Dash", "Nova", "Rend", "Ultimate")
        val kinds = when (def.ability) {
            Ability.MELEE -> listOf(SpellKind.BASIC, SpellKind.CHAIN, SpellKind.NOVA, SpellKind.EXECUTE, SpellKind.ULT_NOVA)
            Ability.RANGED -> listOf(SpellKind.BOLT, SpellKind.CHAIN, SpellKind.NOVA, SpellKind.EXECUTE, SpellKind.ULT_NOVA)
            Ability.NOVA -> listOf(SpellKind.NOVA, SpellKind.BOLT, SpellKind.CHAIN, SpellKind.STUN, SpellKind.ULT_NOVA)
            Ability.HEAL -> listOf(SpellKind.HEAL, SpellKind.BOLT, SpellKind.SHIELD, SpellKind.HEAL, SpellKind.ULT_HEAL)
            Ability.SLOW -> listOf(SpellKind.SLOW, SpellKind.BOLT, SpellKind.STUN, SpellKind.NOVA, SpellKind.ULT_NOVA)
            Ability.BURN -> listOf(SpellKind.BURN, SpellKind.BOLT, SpellKind.NOVA, SpellKind.EXECUTE, SpellKind.ULT_NOVA)
        }
        val unlocks = listOf(1, 5, 10, 15, 20)
        val cds = listOf(cooldown(def), 6f, 10f, 14f, 30f)
        val powers = listOf(1.0, 1.35, 1.6, 1.9, 3.0)
        return names.indices.map { i -> Spell(names[i], kinds[i], unlocks[i], cds[i], powers[i]) }
    }

    fun kitText(def: Def, petLevel: Int): String =
        kit(def).joinToString(" · ") { s ->
            if (petLevel >= s.unlockLevel) s.name else s.name + " (Lv" + s.unlockLevel + ")"
        }

    // ---- persistence: owned "id:level:xp;..." plus equipped id ----
    data class Owned(var level: Int = 1, var xp: Int = 0)

    fun encode(owned: Map<String, Owned>): String =
        owned.entries.joinToString(";") { it.key + ":" + it.value.level + ":" + it.value.xp }

    fun decode(s: String?): MutableMap<String, Owned> {
        val out = LinkedHashMap<String, Owned>()
        if (s.isNullOrEmpty()) return out
        for (e in s.split(";")) {
            val f = e.split(":")
            if (f.size < 3 || byId(f[0]) == null) continue
            out[f[0]] = Owned(
                (f[1].toIntOrNull() ?: 1).coerceIn(1, MAX_LEVEL),
                (f[2].toIntOrNull() ?: 0).coerceAtLeast(0))
        }
        return out
    }

    /**
     * v9.91: per-pet combat state (HP fraction, downed timer, the 5 skill
     * cooldowns, bite cooldown). Swapping pets preserves each pet's own
     * state — no more swap A->B->A ult spam, no fresh full-HP pet by
     * swapping, and a newly bought pet never inherits a downed timer.
     * Persisted so quitting/relaunching does not reset it either.
     */
    class State(
        var hpFrac: Float = 1f,
        var downT: Float = 0f,
        val cds: FloatArray = FloatArray(5),
        var biteCd: Float = 0f
    )

    fun encodeStates(states: Map<String, State>): String =
        states.entries.joinToString(";") { (id, st) ->
            id + ":" + (st.hpFrac * 1000f).roundToInt() + ":" + (st.downT * 10f).roundToInt() +
                ":" + st.cds.joinToString(",") { (it * 10f).roundToInt().toString() } +
                ":" + (st.biteCd * 10f).roundToInt()
        }

    fun decodeStates(s: String?): MutableMap<String, State> {
        val out = LinkedHashMap<String, State>()
        if (s.isNullOrEmpty()) return out
        for (e in s.split(";")) {
            val f = e.split(":")
            if (f.size < 5 || byId(f[0]) == null) continue
            val cds = FloatArray(5)
            f[3].split(",").forEachIndexed { i, v ->
                if (i < 5) cds[i] = ((v.toIntOrNull() ?: 0) / 10f).coerceIn(0f, 60f)
            }
            out[f[0]] = State(
                hpFrac = ((f[1].toIntOrNull() ?: 1000) / 1000f).coerceIn(0f, 1f),
                downT = ((f[2].toIntOrNull() ?: 0) / 10f).coerceIn(0f, 20f),
                cds = cds,
                biteCd = ((f[4].toIntOrNull() ?: 0) / 10f).coerceIn(0f, 10f))
        }
        return out
    }

    /** Add XP; returns levels gained. */
    fun addXp(o: Owned, amount: Int): Int {
        if (o.level >= MAX_LEVEL) { o.xp = 0; return 0 }
        o.xp += amount
        var gained = 0
        while (o.level < MAX_LEVEL && o.xp >= xpNeed(o.level)) {
            o.xp -= xpNeed(o.level)
            o.level++
            gained++
        }
        if (o.level >= MAX_LEVEL) o.xp = 0
        return gained
    }
}
