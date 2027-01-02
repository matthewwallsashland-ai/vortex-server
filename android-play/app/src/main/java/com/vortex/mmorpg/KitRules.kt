package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/**
 * v7.67 SIX NEW CLASSES: Paladin, Druid, Ranger, Monk, Bard, Berserker.
 * Pure rules (no Android), tested on a PC (work767).
 *
 * Every new ability is one Ab entry below. The game runs them with one small
 * engine (GameView kitCast): a KIND says what the ability does (a weapon strike,
 * an arrow, a bolt, a nova, a zone, a trap, a buff, a party aura or song, a form,
 * a companion...) and the numbers come from here by ability level. The SpellType /
 * SkillType entries read their name, cost, color and text from here too, so the
 * game, the menus and the balance model (KitModel) all use the same numbers.
 * Enum order: the new entries are appended (saves store ordinals).
 */
class Lin(val a: Double, val b: Double = 0.0, val cap: Double = 1e9) {
    fun at(lv: Int): Double = if (lv <= 0) 0.0 else min(cap, a + b * lv)
    fun i(lv: Int): Int = at(lv).toInt()
    fun f(lv: Int): Float = at(lv).toFloat()
    val zero get() = a == 0.0 && b == 0.0
}

object KitRules {
    /** v7.93: same as CasterRules.HEAL_BOOST. */
    const val HEAL_CARD_BOOST = 1.3
    val Z = Lin(0.0)
    // ---- kinds ----
    const val PASSIVE = 0
    const val STRIKE = 1     // a weapon hit on the nearest monster in reach, + bonus damage
    const val ARC = 2        // weapon hits on every monster around you
    const val LEAP = 3       // jump to a monster, then a weapon hit on it (and around it)
    const val SHOT = 4       // arrows / thrown: weapon-rolled projectiles
    const val BOLT = 5       // a spell projectile at the nearest monster
    const val NOVA = 6       // a burst around you
    const val BLAST = 7      // a burst at the nearest monster
    const val ZONE = 8       // ground that ticks (damage, and healing for you)
    const val HEAL = 9       // heal yourself now (and a heal over time if hot > 0)
    const val HOT = 10       // heal yourself over time
    const val BUFF = 11      // a timed buff on yourself
    const val AURA = 12      // a party aura (you and friends near you)
    const val SONG = 13      // a Bard song: party buff and/or enemy debuff, one at a time
    const val SHIELD = 14    // Divine Bubble: no damage, on the most hurt friend near you (or you)
    const val TRAP = 15      // a trap at your feet
    const val SUMMON = 16    // a companion
    const val FORM = 17      // Druid forms (cast again: back to human)
    const val DEBUFF = 18    // hurts and curses the nearest monster
    const val FINISH = 19    // Monk finisher: spends combo points
    const val DASH = 20      // a quick move (back for Disengage)
    const val PETHEAL = 21   // heal your companion (and a little yourself)
    const val SACRIFICE = 22 // pay HP for Power

    // ---- buff stats (index into an IntArray) ----
    const val B_DMG = 0      // permille, all your damage
    const val B_AC = 1
    const val B_SPEED = 2    // permille move speed
    const val B_ATKSPD = 3   // permille attack speed
    const val B_REGEN = 4    // tenths of HP a second
    const val B_DODGE = 5    // permille
    const val B_CUT = 6      // permille damage taken cut (negative = take more)
    const val B_LEECH = 7    // permille of weapon damage healed
    const val B_THORNS = 8   // flat damage back to melee attackers
    const val B_HEAL = 9     // permille healing done
    const val B_PET = 10     // permille companion damage and HP
    const val B_TRAP = 11    // permille trap damage
    const val B_COMBO = 12   // permille chance of an extra combo point
    const val B_REFUND = 13  // permille chance a spell refunds its Magic
    const val B_ADREN = 14   // permille chance a hit taken gives 1 Power
    const val B_FINISH = 15  // permille finisher damage
    const val B_SONG = 16    // permille song strength
    const val B_BLOODCAP = 17 // permille more Bloodlust cap
    const val B_MAGIC = 18   // flat max Magic
    const val B_MREGEN = 19  // permille Magic regen
    const val B_UNDEAD = 20  // permille damage vs undead
    const val B_SPELL = 21   // permille spell damage
    const val B_RANGED = 22  // permille ranged weapon damage
    const val B_HP = 23      // flat max HP
    const val B_UNDYING = 24 // 1 = can't drop below 1 HP
    const val B_UNSTOP = 25  // 1 = can't be held, slowed or stunned
    const val N_B = 26

    // ---- passive conditions ----
    const val C_ALWAYS = 0
    const val C_HEAVY = 1
    const val C_BEAR = 2
    const val C_WOLF = 3
    const val C_ANIMAL = 4
    const val C_HALF_HP = 5
    const val C_NO_SHIELD = 6
    const val C_SONG = 7
    const val C_STILL = 8

    // ---- forms ----
    const val F_HUMAN = 0
    const val F_BEAR = 1
    const val F_WOLF = 2

    // ---- party codes (sent online as "62": [code, lv, ...]) ----
    const val P_DEVOTION = 1
    const val P_RENEWAL = 2
    const val P_SWIFT = 3
    const val P_VALOR = 4
    const val P_REST = 5
    const val P_COUNTER = 6
    const val P_DIRGE = 7
    const val P_CRESCENDO = 8   // v9.79: Starfall Crescendo reaches allies too
    const val PARTY_RANGE = 450f
    const val BARD_RANGE_MULT = 1.5f   // Bard class bonus: songs reach farther
    const val PARTY_MAX = 4

    class Ab(
        val name: String, val cls: String, val label: String, val short: String, val color: Int, val desc: String,
        val spell: Boolean, val kind: Int, val cost: Int = 0, val cd: Float = 0f, val school: String = "Martial",
        val dmg: Lin = Lin(0.0), val hits: Lin = Lin(1.0), val radius: Lin = Lin(0.0), val range: Float = 0f, val dur: Lin = Lin(0.0),
        val heal: Lin = Lin(0.0), val hot: Lin = Lin(0.0), val stun: Lin = Lin(0.0), val root: Lin = Lin(0.0), val slow: Lin = Lin(0.0),
        val fear: Lin = Lin(0.0), val weakPm: Lin = Lin(0.0), val vulnPm: Lin = Lin(0.0), val dot: Lin = Lin(0.0), val leechPm: Lin = Lin(0.0),
        val buff: Map<Int, Lin> = emptyMap(), val cond: Int = C_ALWAYS, val party: Int = 0, val combo: Int = 0,
        val undeadX2: Boolean = false, val form: Int = -1, val formBoost: Int = -1, val scale: Double = 1.0,
        val knock: Float = 1f, val healPct: Lin = Lin(0.0), val needsTarget: Boolean = false, val execute: Boolean = false
    ) {
        val passive get() = kind == PASSIVE
    }

    private fun rgb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    private fun L(a: Double, b: Double = 0.0, cap: Double = 1e9) = Lin(a, b, cap)

    const val PALADIN = "PALADIN"
    const val DRUID = "DRUID"
    const val RANGER = "RANGER"
    const val MONK = "MONK"
    const val BARD = "BARD"
    const val BERSERKER = "BERSERKER"
    val CLASSES = listOf(PALADIN, DRUID, RANGER, MONK, BARD, BERSERKER)

    private val HOLYC = rgb(0xF6, 0xE7, 0x9A)
    private val NATC = rgb(0x6E, 0xD0, 0x6A)
    private val HUNTC = rgb(0xA8, 0xC8, 0x5A)
    private val MONKC = rgb(0xF2, 0xA3, 0x41)
    private val SONGC = rgb(0xE0, 0x70, 0xC8)
    private val BLOODC = rgb(0xD8, 0x30, 0x3C)

    /** Every new ability, in enum order per class (spells and skills mixed). */
    // v9.86 balance audit: kit outliers retuned (Bard zone/bolt/mockery/note down,
    // traps/chi/skull/axes up, vuln/heal/pet stacking trimmed). See README v9.86.
    val ALL: List<Ab> = listOf(
        // ================= PALADIN: holy tank in heavy armor =================
        Ab("CRUSADER_STRIKE", PALADIN, "Oath Strike", "CRUS", rgb(0xF6, 0xD8, 0x6A), "A holy weapon strike that heals you.", false, STRIKE, 2, 5f,
            dmg = L(2.0, 0.5), heal = L(1.0, 0.2)),
        Ab("SMITE", PALADIN, "Oath Blow", "SMIT", rgb(0xFF, 0xF0, 0x9A), "A radiant blow. Double bonus damage on undead.", false, STRIKE, 2, 6f,
            dmg = L(3.0, 0.6), undeadX2 = true),
        Ab("DIVINE_STORM", PALADIN, "Dawn Storm", "STRM", rgb(0xFF, 0xE8, 0x88), "Spin with holy light: hit everything around you, heal per monster hit.", false, ARC, 3, 8f,
            dmg = L(1.0, 0.34), radius = L(150.0, 3.0, 210.0), heal = L(1.0, 0.05)),
        Ab("HOLY_CHARGE", PALADIN, "Oath Charge", "CHRG", rgb(0xFF, 0xD2, 0x55), "Charge a far monster and stun it.", false, LEAP, 2, 10f,
            dmg = L(2.0, 0.34), range = 420f, stun = L(0.8, 0.04, 1.6), needsTarget = true),
        Ab("AVENGERS_SHIELD", PALADIN, "Oath Shield", "AVSH", rgb(0xE8, 0xD8, 0xA8), "Hurl a glowing shield that cuts through monsters and dazes them.", false, SHOT, 3, 9f,
            dmg = L(3.4, 0.68), hits = L(2.0, 1.0 / 7.0, 5.0), stun = L(0.4, 0.03, 1.0), range = 700f, needsTarget = true),
        Ab("REBUKE", PALADIN, "Lantern Rebuke", "RBUK", rgb(0xFF, 0xFF, 0xCC), "A shield-arm blow that stuns.", false, STRIKE, 1, 12f,
            dmg = L(1.0), stun = L(1.0, 0.05, 2.0), knock = 2f),
        Ab("RIGHTEOUS_FURY", PALADIN, "Oath Fury", "FURY", rgb(0xFF, 0xB8, 0x44), "For a time your weapon hits harder and your hits heal you.", false, BUFF, 3, 25f,
            dur = L(8.0, 0.4, 16.0), buff = mapOf(B_DMG to L(150.0, 10.0, 350.0), B_LEECH to L(50.0))),
        Ab("JUDGMENT", PALADIN, "Oath Judgment", "JDGM", rgb(0xFF, 0xEE, 0x77), "Holy light marks a monster: it takes more damage from everything.", true, DEBUFF, 3, 8f, "Radiant",
            dmg = L(4.0, 1.0), dur = L(6.0, 0.3, 12.0), vulnPm = L(60.0, 4.5, 150.0), needsTarget = true, undeadX2 = true),
        Ab("DEVOTION_AURA", PALADIN, "Oath Aura", "DEVO", rgb(0xF0, 0xD0, 0x60), "An aura for you and friends near you: more AC, less damage. One Paladin aura at a time.", true, AURA, 4, 20f, "Radiant",
            dur = L(60.0), party = P_DEVOTION),
        Ab("RENEWAL_AURA", PALADIN, "Lantern Aura of Renewal", "RNEW", rgb(0xC8, 0xF0, 0x88), "An aura for you and friends near you: regain HP over time. One Paladin aura at a time.", true, AURA, 4, 20f, "Radiant",
            dur = L(60.0), party = P_RENEWAL),
        Ab("DIVINE_BUBBLE", PALADIN, "Star Bubble", "BUBL", rgb(0xFF, 0xF6, 0xD0), "A bubble of light: no damage for a moment, on the most hurt friend near you (or you).", true, SHIELD, 5, 45f, "Radiant",
            dur = L(1.5, 0.1, 3.5)),
        Ab("LAY_ON_HANDS", PALADIN, "Lantern Hands", "LAY", rgb(0xFF, 0xFA, 0xE0), "A great heal: a share of your max HP.", true, HEAL, 6, 60f, "Radiant",
            healPct = L(300.0, 5.0, 400.0), heal = L(2.0, 2.0)),
        Ab("HOLY_GROUND", PALADIN, "Hallowed Scar", "GRND", rgb(0xFF, 0xE4, 0x80), "Hallow the ground under you: it burns monsters (double on undead) and heals you.", true, ZONE, 5, 20f, "Radiant",
            dmg = L(1.0, 0.25), radius = L(140.0, 3.0, 200.0), dur = L(8.0, 0.3, 14.0), heal = L(1.0, 0.1), undeadX2 = true),
        Ab("HOLY_MIGHT", PALADIN, "Oath Might", "MGHT", rgb(0xFF, 0xE0, 0x70), "Your hits deal more damage to undead.", false, PASSIVE,
            buff = mapOf(B_UNDEAD to L(0.0, 30.0, 600.0))),
        Ab("ZEAL", PALADIN, "Oath Zeal", "ZEAL", rgb(0xFF, 0xC0, 0x50), "You attack faster.", false, PASSIVE,
            buff = mapOf(B_ATKSPD to L(0.0, 10.0, 200.0))),
        Ab("PLATE_FAITH", PALADIN, "Oath Plate", "PLAT", rgb(0xC8, 0xCC, 0xD8), "More AC in heavy armor.", false, PASSIVE,
            buff = mapOf(B_AC to L(1.0, 0.1, 3.0)), cond = C_HEAVY),
        Ab("RETRIBUTION", PALADIN, "Oath Retribution", "RETR", rgb(0xFF, 0xD8, 0x90), "Monsters that hit you in melee are burned.", false, PASSIVE,
            buff = mapOf(B_THORNS to L(2.0, 0.5))),   // v9.99 weak-gap buff
        Ab("BEACON", PALADIN, "Lantern Beacon", "BCON", rgb(0xFF, 0xFF, 0xB0), "Your healing is stronger.", true, PASSIVE, school = "Radiant",
            buff = mapOf(B_HEAL to L(0.0, 15.0, 300.0))),

        // ================= DRUID: shapeshifter (Bear, Wolf, human) =================
        Ab("BEAR_FORM", DRUID, "Thorn Bear Form", "BEAR", rgb(0x9A, 0x6A, 0x3C), "Become a bear: more AC, less damage taken, a little slower. Cast again to turn back.", false, FORM, 0, 3f,
            form = F_BEAR, buff = mapOf(B_AC to L(2.0, 0.2, 6.0), B_CUT to L(100.0, 10.0, 300.0), B_SPEED to L(-100.0), B_HP to L(8.0, 1.0))),   // v9.99
        Ab("WOLF_FORM", DRUID, "Shard-Wolf Form", "WOLF", rgb(0xB8, 0xB8, 0xC8), "Become a wolf: much faster, quicker attacks. Cast again to turn back.", false, FORM, 0, 3f,
            form = F_WOLF, buff = mapOf(B_SPEED to L(120.0, 6.0, 240.0), B_ATKSPD to L(100.0, 10.0, 300.0), B_DMG to L(50.0, 5.0, 150.0))),
        Ab("MAUL", DRUID, "Thorn Maul", "MAUL", rgb(0xB0, 0x70, 0x40), "A heavy claw strike. Half again as strong as a bear.", false, STRIKE, 2, 5f,
            dmg = L(3.0, 0.5), formBoost = F_BEAR),
        Ab("SWIPE", DRUID, "Thorn Swipe", "SWIP", rgb(0xC8, 0x90, 0x58), "Claw everything around you and slow it. Half again as strong as a bear.", false, ARC, 3, 8f,
            dmg = L(1.3, 0.44), radius = L(130.0, 3.0, 190.0), slow = L(2.0, 0.05, 3.0), formBoost = F_BEAR),
        Ab("RAKE", DRUID, "Wolf Rake", "RAKE", rgb(0xDD, 0x55, 0x55), "Rip a monster so it bleeds. Half again as strong as a wolf.", false, STRIKE, 2, 6f,
            dmg = L(1.0, 0.34), dot = L(1.6, 0.2), dur = L(6.0), formBoost = F_WOLF),
        Ab("POUNCE", DRUID, "Wolf Pounce", "PNCE", rgb(0xC8, 0xC8, 0xD8), "Leap onto a far monster and pin it. Half again as strong as a wolf.", false, LEAP, 2, 9f,
            dmg = L(2.0, 0.34), range = 420f, root = L(1.0, 0.05, 2.0), formBoost = F_WOLF, needsTarget = true),
        Ab("WRATH", DRUID, "Thorn Wrath", "WRTH", rgb(0x88, 0xE0, 0x66), "A bolt of nature's fury.", true, BOLT, 1, 2f, "Earth",
            dmg = L(15.0, 2.0), range = 800f, needsTarget = true),
        Ab("ENTANGLING_ROOTS", DRUID, "Gallowglass Roots", "ROOT", rgb(0x55, 0xAA, 0x44), "Roots burst up around a monster and hold everything there.", true, BLAST, 3, 10f, "Earth",
            dmg = L(6.8, 1.15), radius = L(120.0, 3.0, 180.0), root = L(2.0, 0.1, 4.0), needsTarget = true),
        Ab("INSECT_SWARM", DRUID, "Mire Swarm", "SWRM", rgb(0x99, 0xBB, 0x33), "A biting swarm: damage over time, and the monster hits weaker.", true, DEBUFF, 3, 6f, "Venom",
            dot = L(3.4, 0.58), dur = L(8.0, 0.3, 14.0), weakPm = L(100.0, 5.0, 200.0), needsTarget = true),
        Ab("HURRICANE", DRUID, "Tide Storm", "HURR", rgb(0xAA, 0xDD, 0xEE), "A storm at a monster: it batters and slows everything inside.", true, ZONE, 5, 20f, "Storm",
            dmg = L(5.0, 0.63), radius = L(160.0, 3.0, 220.0), dur = L(6.0, 0.2, 10.0), slow = L(1.0), needsTarget = true),
        Ab("THORNS", DRUID, "Thornward Skin", "THRN", rgb(0x77, 0x99, 0x44), "Bark and thorns: melee attackers are hurt and you are tougher.", true, BUFF, 3, 25f, "Earth",
            dur = L(30.0), buff = mapOf(B_THORNS to L(2.0, 0.5), B_AC to L(1.0))),
        Ab("REJUVENATION", DRUID, "Thorn Renewal", "REJU", rgb(0x99, 0xEE, 0x88), "Heal over time. A quarter stronger in human form.", true, HOT, 3, 8f, "Earth",
            hot = L(6.6, 1.65), dur = L(10.0)),
        Ab("REGROWTH", DRUID, "Gallowglass Regrowth", "RGRW", rgb(0x66, 0xEE, 0x99), "A quick heal, then more over time. A quarter stronger in human form.", true, HEAL, 4, 10f, "Earth",
            heal = L(4.4, 1.1), hot = L(3.3, 0.55), dur = L(8.0)),
        Ab("FERAL_INSTINCT", DRUID, "Scar Instinct", "FERL", rgb(0xCC, 0x99, 0x55), "More damage in an animal form.", false, PASSIVE,
            buff = mapOf(B_DMG to L(0.0, 20.0, 400.0)), cond = C_ANIMAL),
        Ab("THICK_FUR", DRUID, "Thorn Fur", "FUR", rgb(0x88, 0x60, 0x40), "Bear form cuts even more damage.", false, PASSIVE,
            buff = mapOf(B_CUT to L(0.0, 10.0, 200.0)), cond = C_BEAR),
        Ab("SWIFTPAW", DRUID, "Shardpaw", "PAW", rgb(0xDD, 0xDD, 0xEE), "A chance to dodge in wolf form.", false, PASSIVE,
            buff = mapOf(B_DODGE to L(0.0, 10.0, 200.0)), cond = C_WOLF),
        Ab("LIVING_SEED", DRUID, "Shard Seed", "SEED", rgb(0x88, 0xFF, 0x99), "Your healing is stronger.", true, PASSIVE, school = "Earth",
            buff = mapOf(B_HEAL to L(0.0, 15.0, 300.0))),
        Ab("CLEARCASTING", DRUID, "Unbound Casting", "CLR", rgb(0xAA, 0xEE, 0xFF), "A chance that a spell costs no Magic.", true, PASSIVE, school = "Arcane",
            buff = mapOf(B_REFUND to L(0.0, 15.0, 300.0))),

        // ================= RANGER: bow and a companion =================
        Ab("CALL_COMPANION", RANGER, "Call Shard-Wolf", "PET", rgb(0xC8, 0x9A, 0x5A), "Call your wolf companion. It stays until it falls and grows with you.", false, SUMMON, 3, 30f),
        Ab("AIMED_SHOT", RANGER, "Scar Shot", "AIM", rgb(0xE8, 0xD8, 0x88), "A careful arrow that hits hard.", false, SHOT, 2, 5f,
            dmg = L(3.0, 0.5), range = 900f, needsTarget = true),
        Ab("MULTI_SHOT", RANGER, "Shard Volley", "MSHT", rgb(0xF0, 0xE0, 0x99), "One arrow at each of several monsters near your target (not a fan).", false, SHOT, 3, 8f,
            dmg = L(1.0, 0.25), hits = L(3.0, 0.15, 6.0), range = 800f, scale = 0.8, needsTarget = true),
        Ab("PIERCING_ARROW", RANGER, "Glass Arrow", "PIRC", rgb(0xCC, 0xEE, 0xFF), "An arrow through every monster in a line; they take more damage after.", false, SHOT, 3, 7f,
            dmg = L(4.0, 0.5), hits = L(99.0), range = 950f, vulnPm = L(80.0, 3.0, 150.0), dur = L(5.0), needsTarget = true),
        Ab("CONCUSSIVE_SHOT", RANGER, "Thunder Shot", "CONC", rgb(0xAA, 0xAA, 0xCC), "An arrow that dazes and slows.", false, SHOT, 1, 8f,
            dmg = L(1.0), range = 900f, stun = L(0.5), slow = L(3.0, 0.1, 5.0), needsTarget = true),
        Ab("HUNTERS_MARK", RANGER, "Scar Mark", "MARK", rgb(0xFF, 0x77, 0x55), "Mark a monster: it takes more damage from you and your companion.", false, DEBUFF, 1, 10f,
            dur = L(10.0, 0.5, 20.0), vulnPm = L(60.0, 6.0, 180.0), needsTarget = true),
        Ab("FROST_TRAP", RANGER, "Rime Trap", "FTRP", rgb(0xAA, 0xDD, 0xFF), "A trap that bursts into a slowing frost field.", false, TRAP, 2, 12f,
            dmg = L(6.0, 1.02), radius = L(140.0, 3.0, 200.0), slow = L(4.0, 0.1, 6.0)),
        Ab("SNARE_TRAP", RANGER, "Thorn Snare", "SNRE", rgb(0x99, 0x88, 0x66), "A trap that roots everything near it.", false, TRAP, 2, 14f,
            dmg = L(9.0, 1.5), radius = L(110.0, 2.0, 150.0), root = L(2.0, 0.1, 4.0)),
        Ab("EXPLOSIVE_TRAP", RANGER, "Ember Trap", "BOOM", rgb(0xFF, 0x88, 0x33), "A trap that explodes.", false, TRAP, 3, 16f,
            dmg = L(15.0, 2.5), radius = L(150.0, 3.0, 210.0), knock = 2.5f),
        Ab("DISENGAGE", RANGER, "Tide Retreat", "DISG", rgb(0x99, 0xEE, 0xBB), "Leap back out of danger; monsters near you are slowed.", false, DASH, 1, 8f,
            range = 280f, slow = L(2.0), radius = L(160.0)),
        Ab("BESTIAL_WRATH", RANGER, "Shard-Wolf Wrath", "WRAT", rgb(0xFF, 0x66, 0x44), "Your companion goes wild and you shoot faster.", false, BUFF, 3, 30f,
            dur = L(10.0, 0.3, 16.0), buff = mapOf(B_PET to L(300.0, 12.0, 540.0), B_ATKSPD to L(100.0))),
        Ab("RAPID_FIRE", RANGER, "Storm Arrows", "RAPD", rgb(0xFF, 0xDD, 0x66), "You attack much faster for a time.", false, BUFF, 3, 25f,
            dur = L(8.0, 0.3, 14.0), buff = mapOf(B_ATKSPD to L(250.0, 10.0, 450.0))),
        Ab("MEND_PET", RANGER, "Mend Shard-Wolf", "MEND", rgb(0x88, 0xEE, 0x88), "Heal your companion a lot and yourself a little.", false, PETHEAL, 2, 15f,
            healPct = L(300.0, 10.0, 500.0), heal = L(4.0, 1.0)),   // v9.99 companion tougher now
        Ab("MARKSMAN", RANGER, "Scar Marksman", "MKSM", rgb(0xEE, 0xEE, 0xAA), "Your bow and crossbow hits deal more damage.", false, PASSIVE,
            buff = mapOf(B_RANGED to L(0.0, 20.0, 400.0))),
        Ab("PACK_BOND", RANGER, "Shard Pack Bond", "BOND", rgb(0xC8, 0xA0, 0x70), "Your companion hits harder and has more HP.", false, PASSIVE,
            buff = mapOf(B_PET to L(0.0, 15.0, 300.0))),
        Ab("SURVIVALIST", RANGER, "Scar Survivor", "SURV", rgb(0x99, 0xCC, 0x88), "You move faster.", false, PASSIVE,
            buff = mapOf(B_SPEED to L(0.0, 5.0, 100.0))),
        Ab("TRAP_MASTERY", RANGER, "Thorn Trap Mastery", "TMST", rgb(0xCC, 0x99, 0x55), "Your traps deal more damage, and you can set more.", false, PASSIVE,
            buff = mapOf(B_TRAP to L(0.0, 30.0, 600.0))),
        Ab("STEADY_AIM", RANGER, "Oath Aim", "STDY", rgb(0xEE, 0xCC, 0x88), "Standing still for a second, you deal more damage.", false, PASSIVE,
            buff = mapOf(B_DMG to L(0.0, 10.0, 250.0)), cond = C_STILL),

        // ================= MONK: combo points and finishers =================
        Ab("JAB", MONK, "Glass Jab", "JAB", rgb(0xF2, 0xC0, 0x80), "A quick strike. +1 combo point.", false, STRIKE, 1, 2.5f,
            dmg = L(1.0, 0.25), combo = 1),
        Ab("TIGER_PALM", MONK, "Thorn Palm", "PALM", rgb(0xFF, 0xA0, 0x44), "A strong palm strike. +2 combo points.", false, STRIKE, 2, 5f,
            dmg = L(2.7, 0.68), combo = 2, knock = 1.5f),
        Ab("FLYING_KICK", MONK, "Storm Kick", "KICK", rgb(0xFF, 0xC8, 0x55), "Fly at a far monster with a kick. +1 combo point.", false, LEAP, 2, 9f,
            dmg = L(3.0, 0.5), range = 450f, combo = 1, knock = 2f, needsTarget = true),
        Ab("SWEEP_KICK", MONK, "Tide Sweep", "SWEP", rgb(0xEE, 0xB0, 0x66), "Kick everything around you off its feet. +1 combo point.", false, ARC, 2, 8f,
            dmg = L(1.0, 0.25), radius = L(130.0, 2.0, 170.0), stun = L(0.6, 0.03, 1.2), combo = 1),
        Ab("CHI_BURST", MONK, "Shard Burst", "CHI", rgb(0xFF, 0xE8, 0xA0), "A burst of chi knocks back everything around you. +1 combo point.", false, NOVA, 3, 10f,
            dmg = L(7.6, 0.95), radius = L(160.0, 3.0, 220.0), knock = 2.5f, combo = 1),
        Ab("RISING_DRAGON", MONK, "Wyrm Rise", "DRGN", rgb(0xFF, 0x66, 0x22), "Finisher: an uppercut that grows with each combo point.", false, FINISH, 2, 4f,
            dmg = L(2.0, 0.34)),
        Ab("HUNDRED_FISTS", MONK, "Shard Fists", "FIST", rgb(0xFF, 0x99, 0x33), "Finisher: a flurry of quick hits, one per combo point.", false, FINISH, 3, 8f,
            dmg = L(1.0, 0.2), scale = 0.6),
        Ab("PRESSURE_POINT", MONK, "Void Point", "PRSS", rgb(0xDD, 0xAA, 0xFF), "Finisher: a stun that grows with each combo point; the monster takes more damage.", false, FINISH, 1, 10f,
            dmg = L(1.0), stun = L(0.5), vulnPm = L(100.0, 5.0, 200.0), dur = L(6.0)),
        Ab("MEDITATE", MONK, "Scar Meditation", "MEDI", rgb(0xCC, 0xEE, 0xFF), "Breathe deep: heal over a few seconds.", false, HOT, 0, 20f,
            hot = L(15.0, 3.0), dur = L(4.0)),
        Ab("INNER_FOCUS", MONK, "Shard Focus", "FOCS", rgb(0xFF, 0xEE, 0xCC), "For a time you hit harder and dodge more.", false, BUFF, 3, 30f,
            dur = L(10.0, 0.3, 16.0), buff = mapOf(B_DMG to L(100.0, 10.0, 300.0), B_DODGE to L(100.0))),
        Ab("STONE_STANCE", MONK, "Broken Teeth Stance", "STON", rgb(0xAA, 0xA0, 0x90), "Root yourself like stone: much less damage taken, a little slower.", false, BUFF, 2, 20f,
            dur = L(8.0, 0.2, 12.0), buff = mapOf(B_CUT to L(200.0, 10.0, 400.0), B_SPEED to L(-200.0))),
        Ab("WIND_WALK", MONK, "Tide Walk", "WALK", rgb(0xDD, 0xFF, 0xEE), "Dart ahead; nothing can touch you mid-step.", false, DASH, 1, 6f,
            range = 320f),
        Ab("DEFLECT", MONK, "Glass Deflect", "DFLC", rgb(0xEE, 0xEE, 0xFF), "For a moment you dodge most attacks.", false, BUFF, 2, 15f,
            dur = L(3.0, 0.05, 4.0), buff = mapOf(B_DODGE to L(300.0, 10.0, 500.0))),
        Ab("FLOWING_WATER", MONK, "Tide Flow", "FLOW", rgb(0x99, 0xDD, 0xFF), "A chance to dodge any attack.", false, PASSIVE,
            buff = mapOf(B_DODGE to L(0.0, 10.0, 200.0))),
        Ab("KI_MASTERY", MONK, "Shard Mastery of Fists", "KI", rgb(0xFF, 0xCC, 0x66), "Your finishers deal more damage.", false, PASSIVE,
            buff = mapOf(B_FINISH to L(0.0, 30.0, 600.0))),
        Ab("SWIFT_STRIKES", MONK, "Storm Strikes", "SWFT", rgb(0xFF, 0xDD, 0x99), "You attack faster.", false, PASSIVE,
            buff = mapOf(B_ATKSPD to L(0.0, 10.0, 200.0))),
        Ab("INNER_PEACE", MONK, "Lantern Peace", "PEAC", rgb(0xCC, 0xFF, 0xCC), "You slowly regain HP.", false, PASSIVE,
            buff = mapOf(B_REGEN to L(0.0, 0.75, 15.0))),   // v9.99
        Ab("COMBO_FLOW", MONK, "Shard Combo Flow", "CFLW", rgb(0xFF, 0xBB, 0x77), "A chance that a combo move gives an extra point.", false, PASSIVE,
            buff = mapOf(B_COMBO to L(0.0, 20.0, 400.0))),

        // ================= BARD: songs for the party =================
        Ab("SONG_OF_SWIFTNESS", BARD, "Song of the Tide", "SWIF", rgb(0x88, 0xDD, 0xFF), "A song for you and friends near you: faster moves and attacks. One song at a time.", true, SONG, 3, 10f, "Arcane",
            dur = L(30.0, 1.0, 50.0), party = P_SWIFT),
        Ab("SONG_OF_VALOR", BARD, "Song of Redhold", "VALR", rgb(0xFF, 0x88, 0x66), "A song for you and friends near you: more damage. One song at a time.", true, SONG, 3, 10f, "Arcane",
            dur = L(30.0, 1.0, 50.0), party = P_VALOR),
        Ab("SONG_OF_REST", BARD, "Song of the Hull", "REST", rgb(0x99, 0xEE, 0xAA), "A song for you and friends near you: regain HP and Magic. One song at a time.", true, SONG, 3, 10f, "Arcane",
            dur = L(30.0, 1.0, 50.0), party = P_REST),
        Ab("DIRGE", BARD, "Dirge of the Fallen", "DIRG", rgb(0x99, 0x77, 0xCC), "A dark song: monsters near you are slowed and hit weaker. One song at a time.", true, SONG, 3, 10f, "Arcane",
            dur = L(30.0, 1.0, 50.0), party = P_DIRGE, radius = L(300.0, 5.0, 400.0), weakPm = L(100.0, 5.0, 200.0), slow = L(1.0)),
        Ab("DISSONANCE", BARD, "Shard Dissonance", "DISN", rgb(0xEE, 0x88, 0xEE), "A jarring note that hits the nearest monster.", true, BOLT, 1, 2f, "Arcane",
            dmg = L(12.6, 1.89), range = 800f, needsTarget = true),
        Ab("SHATTERING_NOTE", BARD, "Glass Note", "SHTR", rgb(0xFF, 0xCC, 0xFF), "A burst of sound around you: monsters are knocked back and take more damage.", true, NOVA, 4, 8f, "Arcane",
            dmg = L(8.8, 1.75), radius = L(180.0, 3.0, 240.0), vulnPm = L(100.0), dur = L(5.0), knock = 2f),
        Ab("VICIOUS_MOCKERY", BARD, "Covenant Mockery", "MOCK", rgb(0xFF, 0x99, 0xCC), "An insult so cruel it hurts, and the monster hits much weaker.", true, DEBUFF, 2, 5f, "Arcane",
            dmg = L(5.8, 0.96), weakPm = L(200.0, 5.0, 300.0), dur = L(4.0, 0.2, 8.0), needsTarget = true),
        Ab("LULLABY", BARD, "Hollow Lullaby", "LULL", rgb(0xBB, 0xBB, 0xFF), "Monsters around your target fall asleep (stunned).", true, BLAST, 4, 16f, "Arcane",
            radius = L(150.0, 3.0, 210.0), stun = L(2.0, 0.1, 4.0), needsTarget = true),
        Ab("DISCORD", BARD, "Scar Discord", "DSCD", rgb(0xCC, 0x66, 0xAA), "Terrify a monster and those near it.", true, BLAST, 3, 10f, "Arcane",
            radius = L(120.0, 2.0, 160.0), fear = L(2.0, 0.1, 4.0), weakPm = L(100.0), dur = L(4.0), needsTarget = true),
        Ab("INSPIRE", BARD, "Lantern Inspiration", "INSP", rgb(0xFF, 0xEE, 0x99), "A rousing verse: heal yourself and friends near you.", true, HEAL, 4, 10f, "Arcane",
            heal = L(8.0, 2.0)),
        Ab("CRESCENDO", BARD, "Starfall Crescendo", "CRSC", rgb(0xFF, 0x77, 0xEE), "For a time you and friends near you: spells hit much harder.", true, BUFF, 3, 25f, "Arcane",
            dur = L(10.0, 0.2, 14.0), party = P_CRESCENDO),
        Ab("COUNTERSONG", BARD, "Oath Countersong", "CSNG", rgb(0xAA, 0xEE, 0xFF), "A protective chord: you and friends near you take less damage for a moment.", true, AURA, 5, 30f, "Arcane",
            dur = L(6.0, 0.2, 10.0), party = P_COUNTER),
        Ab("DANCE_OF_BLADES", BARD, "Glassblade Dance", "DNCE", rgb(0xEE, 0xEE, 0xFF), "Whirling blades of sound around you cut monsters.", true, ZONE, 4, 15f, "Arcane",
            dmg = L(2.5, 0.31), radius = L(150.0, 2.0, 190.0), dur = L(6.0, 0.2, 10.0)),
        Ab("VIRTUOSO", BARD, "Dirge Virtuoso", "VIRT", rgb(0xFF, 0xAA, 0xEE), "Your songs are stronger.", true, PASSIVE, school = "Arcane",
            buff = mapOf(B_SONG to L(0.0, 20.0, 400.0))),
        Ab("RESONANCE", BARD, "Shard Resonance", "RSNC", rgb(0xEE, 0x99, 0xFF), "Your spells deal more damage.", true, PASSIVE, school = "Arcane",
            buff = mapOf(B_SPELL to L(0.0, 20.0, 400.0))),
        Ab("PERFORMER", BARD, "Scar Performer", "PERF", rgb(0xFF, 0xCC, 0xEE), "While you sing, you dodge more.", true, PASSIVE, school = "Arcane",
            buff = mapOf(B_DODGE to L(0.0, 10.0, 200.0)), cond = C_SONG),
        Ab("MELODIC_RECOVERY", BARD, "Lantern Melody", "MREC", rgb(0x99, 0xCC, 0xFF), "Your Magic refills faster.", true, PASSIVE, school = "Arcane",
            buff = mapOf(B_MREGEN to L(0.0, 25.0, 500.0))),
        Ab("BARDIC_KNOWLEDGE", BARD, "Hull Lore", "KNOW", rgb(0xDD, 0xBB, 0xFF), "More max Magic.", true, PASSIVE, school = "Arcane",
            buff = mapOf(B_MAGIC to L(0.0, 0.25, 5.0))),

        // ================= BERSERKER: stronger the lower your HP =================
        Ab("FRENZIED_SLASH", BERSERKER, "Blood Slash", "SLSH", rgb(0xEE, 0x55, 0x55), "Two fast weapon hits, one from each hand.", false, STRIKE, 1, 3f,
            dmg = L(1.0, 0.25), hits = L(2.0), scale = 0.65),
        Ab("BLOOD_FRENZY", BERSERKER, "Covenant Blood Frenzy", "FRNZ", rgb(0xCC, 0x11, 0x22), "Attack much faster and heal from your hits, but take more damage.", false, BUFF, 3, 25f,
            dur = L(8.0, 0.4, 16.0), buff = mapOf(B_ATKSPD to L(200.0, 10.0, 400.0), B_LEECH to L(50.0), B_CUT to L(-100.0))),
        Ab("REND", BERSERKER, "Scar Rend", "REND", rgb(0xAA, 0x22, 0x22), "A wound that bleeds for a while.", false, STRIKE, 2, 6f,
            dmg = L(1.0), dot = L(2.0, 0.34), dur = L(8.0)),
        Ab("RAMPAGE", BERSERKER, "Scar Rampage", "RMPG", rgb(0xFF, 0x66, 0x44), "Spin twice, hitting everything around you.", false, ARC, 3, 8f,
            dmg = L(1.0, 0.34), radius = L(150.0, 3.0, 210.0), hits = L(2.0), scale = 0.7),
        Ab("BLOODTHIRST", BERSERKER, "Hollow Thirst", "THST", rgb(0xFF, 0x33, 0x44), "A savage strike that heals you for a share of the damage.", false, STRIKE, 2, 6f,
            dmg = L(3.8, 0.63), leechPm = L(300.0, 5.0, 400.0)),
        Ab("RECKLESS_LEAP", BERSERKER, "Scar Reckless Leap", "RLEP", rgb(0xFF, 0x88, 0x55), "Crash down on a far monster, hitting everything where you land.", false, LEAP, 2, 10f,
            dmg = L(2.8, 0.48), range = 420f, radius = L(110.0), knock = 2f, needsTarget = true),
        Ab("WHIRLING_AXES", BERSERKER, "Ash Axes", "AXES", rgb(0xCC, 0xCC, 0xDD), "Throw your weapons at two monsters.", false, SHOT, 2, 7f,
            dmg = L(3.0, 0.51), hits = L(2.0), range = 650f, scale = 0.8, needsTarget = true),
        Ab("SKULL_SPLITTER", BERSERKER, "Grave Splitter", "SKUL", rgb(0xDD, 0x22, 0x22), "A crushing blow, half again as strong on a monster under 35% HP.", false, STRIKE, 3, 10f,
            dmg = L(6.8, 0.85), execute = true),
        Ab("SAVAGE_ROAR", BERSERKER, "Scar Roar", "ROAR", rgb(0xFF, 0x77, 0x33), "Roar: monsters around you hit weaker and flinch back.", false, NOVA, 2, 18f,
            radius = L(220.0, 4.0, 300.0), weakPm = L(150.0, 10.0, 350.0), dur = L(6.0, 0.2, 10.0), fear = L(1.0)),
        Ab("DEATH_WISH", BERSERKER, "Hollow Death Wish", "DWSH", rgb(0x88, 0x00, 0x11), "Much more damage, but you take more too.", false, BUFF, 3, 45f,
            dur = L(10.0), buff = mapOf(B_DMG to L(300.0, 10.0, 500.0), B_CUT to L(-200.0))),
        Ab("UNSTOPPABLE", BERSERKER, "Hull Unstoppable", "UNST", rgb(0xFF, 0xAA, 0x66), "Nothing can hold, slow or stun you, and you take less damage.", false, BUFF, 2, 30f,
            dur = L(6.0, 0.2, 10.0), buff = mapOf(B_UNSTOP to L(1.0), B_CUT to L(150.0))),
        Ab("BLOOD_PRICE", BERSERKER, "Covenant Blood Price", "PRCE", rgb(0xBB, 0x33, 0x44), "Pay 10% of your max HP for Power.", false, SACRIFICE, 0, 15f,
            dmg = L(2.0, 0.2, 6.0)),
        Ab("UNDYING_RAGE", BERSERKER, "Hollow Rage", "UNDY", rgb(0xFF, 0x22, 0x22), "For a few seconds nothing can drop you below 1 HP.", false, BUFF, 3, 60f,
            dur = L(3.0, 0.1, 5.0), buff = mapOf(B_UNDYING to L(1.0))),
        Ab("BLOODLUST_MASTERY", BERSERKER, "Blood Mastery", "LUST", rgb(0xEE, 0x22, 0x44), "Bloodlust can grow further.", false, PASSIVE,
            buff = mapOf(B_BLOODCAP to L(0.0, 10.0, 200.0))),
        Ab("THIRST", BERSERKER, "Blood Thirst", "THRS", rgb(0xCC, 0x22, 0x33), "Your weapon hits heal you more.", false, PASSIVE,
            buff = mapOf(B_LEECH to L(0.0, 5.0, 100.0))),
        Ab("DUAL_WIELD", BERSERKER, "Twin Shardblades", "DUAL", rgb(0xDD, 0xDD, 0xEE), "You attack faster with nothing in your off hand.", false, PASSIVE,
            buff = mapOf(B_ATKSPD to L(0.0, 10.0, 200.0)), cond = C_NO_SHIELD),
        Ab("SCAR_TISSUE", BERSERKER, "Scarred Hide", "SCAR", rgb(0xAA, 0x77, 0x66), "Under half HP you take less damage.", false, PASSIVE,
            buff = mapOf(B_CUT to L(0.0, 10.0, 200.0)), cond = C_HALF_HP),
        Ab("ADRENALINE", BERSERKER, "Shard Adrenaline", "ADRN", rgb(0xFF, 0xCC, 0x44), "A chance that a hit you take gives 1 Power.", false, PASSIVE,
            buff = mapOf(B_ADREN to L(0.0, 20.0, 400.0)))
    )

    private val BY = ALL.associateBy { it.name }
    fun ab(name: String): Ab = BY[name] ?: error("no kit ability " + name)
    fun find(name: String?): Ab? = if (name == null) null else BY[name]
    fun of(cls: String): List<Ab> = ALL.filter { it.cls == cls }
    val SPELL_NAMES: List<String> = ALL.filter { it.spell }.map { it.name }
    val SKILL_NAMES: List<String> = ALL.filter { !it.spell }.map { it.name }

    /** Cooldown at a level, as SpellCooldownRules: -1% a level past 1 (80% at most), never under 1 s. */
    fun cdAt(a: Ab, lv: Int): Float = if (a.cd <= 0f) 0f else max(1f, Math.round(a.cd * max(0.8f, 1f - 0.01f * max(0, lv - 1)) * 10f) / 10f)
    /** The two abilities a new hero of the class starts with at level 1 (given once). */
    fun starters(cls: String): List<String> = when (cls) {
        PALADIN -> listOf("CRUSADER_STRIKE", "DEVOTION_AURA")
        DRUID -> listOf("WRATH", "BEAR_FORM")
        RANGER -> listOf("AIMED_SHOT", "CALL_COMPANION")
        MONK -> listOf("JAB", "FLYING_KICK")
        BARD -> listOf("DISSONANCE", "SONG_OF_VALOR")
        BERSERKER -> listOf("FRENZIED_SLASH", "BLOOD_FRENZY")
        else -> emptyList()
    }

    // ---- class bonuses ----
    const val PALADIN_HP = 5
    const val PALADIN_HIT_HEAL = 1
    const val PALADIN_HEAL_ICD = 3f
    const val DRUID_MAGIC = 5            // v7.94: was 4
    const val DRUID_HP = 4
    const val DRUID_NATURE_PM = 200        // Earth and Venom spells
    const val DRUID_HUMAN_HEAL_PM = 250    // healing in human form
    const val RANGER_HIT = 1               // to hit with bows and crossbows
    const val RANGER_PET_PM = 800          // companion damage and HP (v7.94: was 500, the Ranger sat at 0.92-0.95 of the Warrior)
    const val MONK_DODGE_PM = 250
    const val MONK_HP = 10
    const val MONK_AC = 2                  // light or no armor, no shield
    const val MONK_ATKSPD_PM = 100         // light or no armor, no shield
    const val MONK_COMBO_MAX = 5
    const val BARD_MAGIC = 4             // v7.94: tried 5, no gain at Lv20+ (Bard 0.97-1.01) and it pushed Lv5 kill times under the floor, so left at 4
    const val BARD_HP = 4
    const val BERSERKER_HP = 11
    const val BLOODLUST_PER_PCT = 0.5      // +0.5% damage per 1% HP missing
    const val BLOODLUST_CAP_PM = 400       // up to +40% (Bloodlust Mastery raises it)
    const val BERSERKER_LEECH_PM = 20      // weapon hits heal 2% of the damage
    const val BERSERKER_NOSHIELD_PM = 200  // +20% attack speed with an empty off hand (v7.94: was 15%)

    /** v7.67: Druid, Monk and Bard also get a share of max HP (so it still counts at Lv50+). */
    const val CLASS_HP_PM = 60
    fun classHpPm(cls: String?): Int = when (cls) { DRUID, MONK, BARD -> CLASS_HP_PM; else -> 0 }
    fun classHp(cls: String?): Int = when (cls) { PALADIN -> PALADIN_HP; DRUID -> DRUID_HP; MONK -> MONK_HP; BARD -> BARD_HP; BERSERKER -> BERSERKER_HP; else -> 0 }
    fun bonusText(cls: String): String = when (cls) {
        PALADIN -> "+$PALADIN_HP max HP · weapon hits heal $PALADIN_HIT_HEAL HP (every 3s)"
        DRUID -> "+$DRUID_HP & +${CLASS_HP_PM / 10}% HP, +$DRUID_MAGIC Magic · Earth & Venom spells +${DRUID_NATURE_PM / 10}%"
        RANGER -> "+$RANGER_HIT to hit with bows · companion +${RANGER_PET_PM / 10}%"
        MONK -> "+$MONK_HP & +${CLASS_HP_PM / 10}% HP, +${MONK_DODGE_PM / 10}% dodge · light/no armor, no shield: +$MONK_AC AC, +${MONK_ATKSPD_PM / 10}% attack speed"
        BARD -> "+$BARD_HP & +${CLASS_HP_PM / 10}% HP, +$BARD_MAGIC Magic · songs reach ${(BARD_RANGE_MULT * 100).toInt() - 100}% farther"
        BERSERKER -> "+$BERSERKER_HP HP · Bloodlust: +1% damage per 2% HP lost (to +${BLOODLUST_CAP_PM / 10}%) · hits heal ${BERSERKER_LEECH_PM / 10.0}%"
        else -> ""
    }
    fun descText(cls: String): String = when (cls) {
        PALADIN -> "Oath tank: auras, Oath Blow, Star Bubble."
        DRUID -> "Shapeshifter: Thorn Bear, Shard-Wolf, thorn spells."
        RANGER -> "Scar archer with a shard-wolf companion and thorn traps."
        MONK -> "Glass fists: combo points, finishers, dodge."
        BARD -> "Dirges that lift friends and weaken foes."
        BERSERKER -> "Bloodbound: stronger as HP falls, lifesteal."
        else -> ""
    }
    fun colorOf(cls: String): Int = when (cls) {
        PALADIN -> HOLYC; DRUID -> NATC; RANGER -> HUNTC; MONK -> MONKC; BARD -> SONGC; BERSERKER -> BLOODC; else -> -1
    }

    /** Class power (permille) on every hit the class lands (weapon, kit, companion), found with KitModel (work767). */
    val POWER = intArrayOf(145, -341, -231, -151, 32, -357)
    fun powerPm(cls: String?): Int = CLASSES.indexOf(cls).let { if (it < 0) 0 else POWER[it] }
    fun powerMult(cls: String?) = 1.0 + powerPm(cls) / 1000.0

    /** Druid: Earth / Venom spell bonus (ClassPowerRules adds it). */
    fun spellPm(cls: String?, school: String?): Int = if (cls == DRUID && (school == "Earth" || school == "Venom")) DRUID_NATURE_PM else 0

    /** Bloodlust: permille damage for the HP you are missing (cap raised by Bloodlust Mastery). */
    fun bloodlustPm(hp: Int, maxHp: Int, extraCapPm: Int = 0): Int {
        if (maxHp <= 0) return 0
        val missingPct = 100.0 * (1.0 - hp.coerceIn(0, maxHp).toDouble() / maxHp)
        return min(BLOODLUST_CAP_PM + max(0, extraCapPm), (missingPct * BLOODLUST_PER_PCT * 10).toInt())
    }

    // ---- party effects: (code, level, song strength) -> buff stats ----
    fun partyStats(code: Int, lv: Int, songPm: Int = 0): IntArray {
        val s = IntArray(N_B)
        val m = 1.0 + max(0, songPm) / 1000.0
        val l = max(1, lv)
        when (code) {
            P_DEVOTION -> { s[B_AC] = min(3, 1 + l / 7); s[B_CUT] = min(80, 30 + l * 5 / 2) }
            P_RENEWAL -> s[B_REGEN] = min(18, Math.round(min(14, 4 + l / 2) * HEAL_CARD_BOOST).toInt())   // v7.93: healing spells +30%
            P_SWIFT -> { s[B_SPEED] = (min(125, 50 + l * 15 / 4) * m).toInt(); s[B_ATKSPD] = (min(100, 50 + l * 5 / 2) * m).toInt() }
            P_VALOR -> s[B_DMG] = (min(200, 80 + l * 6) * m).toInt()
            P_REST -> { s[B_REGEN] = Math.round(min(12, 3 + l * 2 / 5) * m * HEAL_CARD_BOOST).toInt(); s[B_MREGEN] = (min(400, 150 + l * 25 / 2) * m).toInt() }
            P_COUNTER -> s[B_CUT] = min(350, 150 + l * 10)
            P_DIRGE -> {}
            P_CRESCENDO -> s[B_SPELL] = min(200, 100 + l * 5)   // v9.79: same numbers as the old self-only buff
        }
        return s
    }
    fun partyText(code: Int, lv: Int): String {
        val s = partyStats(code, lv)
        return when (code) {
            P_DEVOTION -> "+${s[B_AC]} AC, -${s[B_CUT] / 10.0}% damage taken"
            P_RENEWAL -> "${s[B_REGEN] / 10.0} HP a second"
            P_SWIFT -> "+${s[B_SPEED] / 10}% speed, +${s[B_ATKSPD] / 10}% attack speed"
            P_VALOR -> "+${s[B_DMG] / 10}% damage"
            P_REST -> "${s[B_REGEN] / 10.0} HP a second, +${s[B_MREGEN] / 10}% Magic regen"
            P_COUNTER -> "-${s[B_CUT] / 10}% damage taken"
            P_CRESCENDO -> "+${s[B_SPELL] / 10}% spell damage"
            else -> ""
        }
    }
    /** Party effects of the same code don't stack: the best of each code counts. */
    fun bestParty(list: List<Pair<Int, IntArray>>): IntArray {
        val out = IntArray(N_B)
        val byCode = HashMap<Int, IntArray>()
        for ((code, s) in list) {
            val cur = byCode[code]
            if (cur == null || s.sum() > cur.sum()) byCode[code] = s
        }
        for (s in byCode.values) for (i in 0 until N_B) out[i] += s[i]
        return out
    }

    // ---- caps (applied after summing everything) ----
    const val DODGE_CAP_PM = 500
    const val CUT_CAP_PM = 600
    const val CUT_FLOOR_PM = -400
    const val ATKSPD_CAP_PM = 1000
    const val SPEED_CAP_PM = 800
    const val LEECH_CAP_PM = 400
    fun clampStats(s: IntArray): IntArray {
        s[B_DODGE] = s[B_DODGE].coerceIn(0, DODGE_CAP_PM)
        s[B_CUT] = s[B_CUT].coerceIn(CUT_FLOOR_PM, CUT_CAP_PM)
        s[B_ATKSPD] = s[B_ATKSPD].coerceIn(-500, ATKSPD_CAP_PM)
        s[B_SPEED] = s[B_SPEED].coerceIn(-500, SPEED_CAP_PM)
        s[B_LEECH] = s[B_LEECH].coerceIn(0, LEECH_CAP_PM)
        return s
    }

    // ---- traps, zones, shots, companion ----
    const val TRAP_ARM = 0.6f
    const val TRAP_LIFE = 30f
    const val TRAP_TRIGGER = 55f
    fun trapMax(trapMasteryLv: Int) = 2 + min(2, trapMasteryLv / 10)
    const val ZONE_TICK = 0.5f
    const val ZONE_MAX = 3
    const val SHOT_SPEED = 950f
    const val SHOT_MAX = 24
    const val LEAP_STOP = 70f
    const val MELEE_REACH = 150f
    const val PET_MAX_LIFE = 99999f
    /** Companion stats grow with the hero level and the Call Companion level. */
    fun petHp(heroLv: Int, lv: Int): Int = (20L + 5 * min(heroLv, 20) + 9L * max(0, heroLv - 20) + lv * 3L).coerceAtMost(1_000_000L).toInt()   // v9.99 companion buff
    fun petAc(heroLv: Int, lv: Int): Int = 15 + min(heroLv, 20) / 4 + lv / 7 + HeroLevelRules.heroicHit(heroLv)
    fun petAtk(heroLv: Int, lv: Int): Int = 6 + min(5, heroLv / 2) + lv / 4 + HeroLevelRules.heroicHit(heroLv) + (if (heroLv >= 10) 1 else 0)
    /** The companion's bite before its multipliers (grows like a weapon with the hero's gear level). */
    fun petDmg(heroLv: Int, lv: Int): Double = (3.0 + min(heroLv, 20) / 4.0 + lv / 4.0) * (1.0 + 0.05 * HeroLevelRules.modelGear(heroLv))   // v9.99
    const val PET_CD = 0.8f

    // ---- level text for the menus ----
    private fun f1(v: Double) = if (v == Math.floor(v)) v.toLong().toString() else "%.1f".format(v)
    /** v7.92: same as CasterRules.SPELL_DMG_BOOST / spellCardDmg (kept here so KitRules stays free of other files). */
    // v9.85: kit cards show the Lv20 reference boost (live damage ramps by hero
    // level in CasterRules.spellBoost985: x1.32 at Lv1 to x2.20 at Lv70+).
    const val SPELL_CARD_BOOST = 1.70
    fun spellCardDmg(d: Int): Int = if (d <= 0) d else max(1, Math.round(d * SPELL_CARD_BOOST).toInt())
    /** v7.93: a healing spell's card number. */
    fun healCard(d: Int): Int = if (d <= 0) d else max(1, Math.round(d * HEAL_CARD_BOOST).toInt())

    fun levelText(name: String, lv: Int): String {
        val a = find(name) ?: return ""
        val parts = ArrayList<String>()
        val weapon = a.kind in listOf(STRIKE, ARC, LEAP, SHOT, FINISH)
        val boost = a.spell && a.kind != SUMMON   // v7.92: damaging spells show their boosted damage
        if (!a.dmg.zero && a.kind != SACRIFICE) parts.add((if (weapon) "weapon +" else "") + (if (boost) spellCardDmg(a.dmg.i(lv)) else a.dmg.i(lv)) + (if (a.kind == ZONE) " a tick" else "") + (if (a.kind == FINISH) " per combo point" else "") + " dmg")
        if (weapon && a.scale != 1.0) parts.add("hits at ${(a.scale * 100).toInt()}%")
        if (a.hits.at(lv) > 1 && a.hits.at(lv) < 50) parts.add("${a.hits.i(lv)} " + (if (a.kind == SHOT) "targets" else "hits"))
        if (a.hits.at(lv) >= 50) parts.add("pierces all")
        if (!a.radius.zero) parts.add("radius ${a.radius.i(lv)}")
        if (!a.heal.zero) parts.add("heal ${if (a.spell) healCard(a.heal.i(lv)) else a.heal.i(lv)}" + (if (a.kind == ARC) " per hit" else if (a.kind == ZONE) "/s" else ""))
        if (!a.healPct.zero) parts.add("heal ${f1((if (a.spell) a.healPct.at(lv) * HEAL_CARD_BOOST else a.healPct.at(lv)) / 10)}% max HP")
        if (!a.hot.zero) parts.add("${if (a.spell) healCard(a.hot.i(lv)) else a.hot.i(lv)} over ${f1(a.dur.at(lv))}s")
        if (!a.stun.zero) parts.add("stun ${f1(a.stun.at(lv))}s" + (if (a.kind == FINISH) " per point" else ""))
        if (!a.root.zero) parts.add("root ${f1(a.root.at(lv))}s")
        if (!a.slow.zero) parts.add("slow ${f1(a.slow.at(lv))}s")
        if (!a.fear.zero) parts.add("fear ${f1(a.fear.at(lv))}s")
        if (!a.dot.zero) parts.add("${if (a.spell) spellCardDmg(a.dot.i(lv)) else a.dot.i(lv)}/s for ${f1(a.dur.at(lv))}s")
        if (!a.weakPm.zero) parts.add("-${a.weakPm.i(lv) / 10}% its damage")
        if (!a.vulnPm.zero) parts.add("+${a.vulnPm.i(lv) / 10}% damage taken")
        if (!a.leechPm.zero) parts.add("heals ${a.leechPm.i(lv) / 10}% of it")
        if (a.undeadX2) parts.add("x2 on undead")
        if (a.execute) parts.add("x1.5 under 35%")
        if (a.party != 0) parts.add(partyText(a.party, lv))
        if (a.kind == SHIELD) parts.add("${f1(a.dur.at(lv))}s")
        if (a.kind == SUMMON) parts.add("wolf HP ${petHp(1, lv)}+ (grows with you)")
        if (a.kind == SACRIFICE) parts.add("+${a.dmg.i(lv)} Power")
        if (a.kind == DASH) parts.add("${a.range.toInt()} far")
        for ((k, v) in a.buff) {
            val x = v.at(lv)
            val t = when (k) {
                B_DMG -> "+${f1(x / 10)}% damage"; B_AC -> "+${x.toInt()} AC"; B_SPEED -> (if (x >= 0) "+" else "") + "${f1(x / 10)}% speed"
                B_ATKSPD -> "+${f1(x / 10)}% attack speed"; B_REGEN -> "${f1(x / 10)} HP/s"; B_DODGE -> "${f1(x / 10)}% dodge"
                B_CUT -> if (x >= 0) "-${f1(x / 10)}% damage taken" else "+${f1(-x / 10)}% damage taken"
                B_LEECH -> "heal ${f1(x / 10)}% of weapon damage"; B_THORNS -> "${x.toInt()} back to attackers"; B_HEAL -> "+${f1(x / 10)}% healing"
                B_PET -> "companion +${f1(x / 10)}%"; B_TRAP -> "traps +${f1(x / 10)}%"; B_COMBO -> "${f1(x / 10)}% extra point"
                B_REFUND -> "${f1(x / 10)}% free spells"; B_ADREN -> "${f1(x / 10)}% chance"; B_FINISH -> "finishers +${f1(x / 10)}%"
                B_SONG -> "songs +${f1(x / 10)}%"; B_BLOODCAP -> "Bloodlust cap +${f1(x / 10)}%"; B_MAGIC -> "+${x.toInt()} max Magic"
                B_MREGEN -> "+${f1(x / 10)}% Magic regen"; B_UNDEAD -> "+${f1(x / 10)}% vs undead"; B_SPELL -> "+${f1(x / 10)}% spell damage"
                B_RANGED -> "+${f1(x / 10)}% ranged damage"; B_HP -> "+${x.toInt()} max HP"; B_UNDYING -> "can't drop below 1 HP"; B_UNSTOP -> "unstoppable"
                else -> ""
            }
            if (t.isNotEmpty()) parts.add(t)
        }
        if (!a.dur.zero && a.kind in listOf(BUFF, AURA, SONG, ZONE)) parts.add("${f1(a.dur.at(lv))}s")
        return "Lv$lv: " + parts.joinToString(", ") + "."
    }

    /** Effects of one ability at a level, as a buff array (passives, forms, buffs). */
    fun stats(a: Ab, lv: Int): IntArray {
        val s = IntArray(N_B)
        for ((k, v) in a.buff) s[k] += v.i(lv)
        return s
    }
}
