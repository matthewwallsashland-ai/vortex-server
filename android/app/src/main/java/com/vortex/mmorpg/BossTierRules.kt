package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v7.66 BOSS TIERS. Every boss unlocks at highest hero level MIN_HERO and gets
 * stronger every STEP levels: tier = the highest hero level rounded down to a
 * multiple of 5 (5, 10, 15, ...), no cap. The boss's level (HP, damage, XP, coins,
 * its loot's gear level) is the tier plus a small BONUS, not the hero's own level.
 * Higher tiers also act a little faster (haste), and a low tier has fewer HP
 * (hpRamp) because a Lv5 hero has few abilities (see HeroKit).
 */
object BossTier {
    const val MIN_HERO = 5
    const val STEP = 5
    /** Levels added on top of the tier: the middle of its 5-level band (tier+2), so a hero at the bottom of the band
     *  faces a boss 2 levels above, one at the top 2 levels below. */
    const val BONUS = 2

    /** HP of a boss at its lowest levels, as a share of the usual curve (grows to 1.0 by RAMP_TO). */
    // v9.38: extended to boss ids 18..23 (Grave Titan, Ancient Treant, Phoenix, Glacier Dragon, Leviathan, Vampire Lord) — the arrays stopped at 17, so spawning those six crashed with ArrayIndexOutOfBounds. Values sit in the same band as ids 6..17, tilted by role (Titan/Leviathan tankier, Phoenix glassier).
    val LOW_HP = doubleArrayOf(1.0, 0.2872, 0.2106, 0.1978, 0.2643, 0.2957, 0.2400, 0.2200, 0.2500, 0.2600, 0.2300, 0.2350, 0.2250, 0.2150, 0.2300, 0.2200, 0.2350, 0.2150, 0.2200, 0.2350, 0.2150, 0.2300, 0.2250, 0.2200)   // by boss id 1..23 (v9.38)
    /** The same for boss damage (a Lv5 hero has little HP and block). */
    val LOW_DMG = doubleArrayOf(1.0, 0.3515, 0.5086, 0.3170, 0.6389, 0.5934, 0.4800, 0.4500, 0.5000, 0.4800, 0.4700, 0.4600, 0.4900, 0.4500, 0.4800, 0.4600, 0.4800, 0.4500, 0.4600, 0.4500, 0.4900, 0.4800, 0.4700, 0.4800)
    /** Balance multipliers per boss id (1..23). */
    val HP_TUNE = doubleArrayOf(1.0, 0.8689, 0.9610, 1.0072, 0.9609, 0.9358, 0.9500, 1.0000, 0.9400, 0.9200, 0.9800, 0.9600, 0.9900, 1.0000, 0.9700, 0.9500, 1.0000, 0.9400, 1.0000, 0.9900, 0.9400, 0.9800, 1.0000, 0.9600)
    val DMG_TUNE = doubleArrayOf(1.0, 0.5491, 0.8454, 1.3813, 0.8538, 1.1350, 0.9200, 0.9000, 0.9500, 0.9000, 0.9200, 0.9400, 0.9600, 0.9000, 0.9500, 0.9200, 0.9600, 0.9100, 0.9200, 0.9000, 0.9600, 0.9500, 0.9400, 0.9500)
    const val RAMP_FROM = 4
    const val RAMP_TO = 20
    const val HASTE_PER_TIER = 0.02
    const val HASTE_MAX = 0.20

    fun tier(highestHeroLv: Int): Int = max(MIN_HERO, highestHeroLv / STEP * STEP).let { if (highestHeroLv < MIN_HERO) 0 else it }
    fun unlocked(highestHeroLv: Int) = highestHeroLv >= MIN_HERO
    /** 1 for tier 5, 2 for tier 10, ... */
    fun tierNo(highestHeroLv: Int) = tier(highestHeroLv) / STEP
        /** The boss's level for the highest hero level. */
    fun level(highestHeroLv: Int): Int = MonsterLevelRules.clampLevel(max(MIN_HERO, tier(highestHeroLv)) + BONUS)
    /** Cooldown speed-up: 1.0 at tier 5, +2% a tier, at most +20%. */
    fun haste(highestHeroLv: Int): Double = 1.0 + min(HASTE_MAX, HASTE_PER_TIER * max(0, tierNo(highestHeroLv) - 1))
    /** The tier a boss of this level belongs to (its level minus the bonus). */
    fun tierOfLevel(bossLv: Int): Int = max(MIN_HERO, (bossLv - BONUS) / STEP * STEP)
    fun hasteOfLevel(bossLv: Int): Double = haste(tierOfLevel(bossLv))
    fun tierNoOfLevel(bossLv: Int) = tierOfLevel(bossLv) / STEP
    /** Boss level -> share of the usual HP (boss HP only). */
    fun hpRamp(boss: Int, bossLv: Int): Double {
        val e = ((bossLv - RAMP_FROM).toDouble() / (RAMP_TO - RAMP_FROM)).coerceIn(0.0, 1.0)
        val lo = LOW_HP.getOrElse(boss) { 0.23 }   // v9.38: never crash on an untuned boss id
        return lo + (1.0 - lo) * e
    }
    fun dmgRamp(boss: Int, bossLv: Int): Double {
        val e = ((bossLv - RAMP_FROM).toDouble() / (RAMP_TO - RAMP_FROM)).coerceIn(0.0, 1.0)
        val lo = LOW_DMG.getOrElse(boss) { 0.47 }   // v9.38
        return lo + (1.0 - lo) * e
    }
    /** A boss's damage at its level (the usual curve times the low-level ramp). */
    fun dmg(boss: Int, raw: Int, typeLv: Int, bossLv: Int): Int = if (raw <= 0) raw else max(1, (MonsterLevelRules.dmg(raw, typeLv, bossLv) * dmgRamp(boss, bossLv) * DMG_TUNE.getOrElse(boss) { 0.94 }).roundToInt())   // v9.38 safe index
    /** A boss's HP at its level (before the guest bonus). */
    fun hp(boss: Int, base: Int, typeLv: Int, bossLv: Int): Int = max(1, (MonsterLevelRules.hp(base, typeLv, bossLv) * hpRamp(boss, bossLv) * HP_TUNE.getOrElse(boss) { 0.97 }).roundToInt())   // v9.38 safe index
    /** Adds a boss calls: one fewer per call at the lowest tiers (boss level under 10), never fewer than 1. */
    fun adds(n: Int, bossLv: Int): Int = if (bossLv < LOW_ADDS_BELOW) max(1, n - 1) else n
    const val LOW_ADDS_BELOW = 10
    /** "Tier 3" for the boss bar (tier 5 is Tier 1). */
    fun label(bossLv: Int) = "Tier " + tierNoOfLevel(bossLv)
}

/** The Lich's numbers (v7.66: its HP is now balanced like the others; it was a 160-HP pushover). */
object LichBoss {
    const val BASE_HP = 1500
    const val BASE_AC = 15
}

/**
 * v7.66 low-level hero kits. CasterModel (v7.61/62) is the Lv20+ model hero. Below
 * Lv20 a hero has not bought everything: 2 ability points a level, 1 point a spell
 * level, so the class abilities are only partly bought, and enchants, Mana Well and
 * cloak perks are still on their way. EXTRAS (e) ramps those in from Lv5 (0) to Lv20 (1).
 * At Lv20 and up every number here is the same as CasterModel's (tested).
 */
object HeroKit {
    fun e(L: Int) = ((L - 4) / 16.0).coerceIn(0.0, 1.0)
    fun s(L: Int) = ((L - 1) / 19.0).coerceIn(0.0, 1.0)
    private fun g(L: Int) = CasterModel.g(L)
    private fun sm(L: Int) = HeroLevelRules.modelStatMod(L)

    // Warrior / Cleric melee
    fun warriorHit(L: Int) = (HeroLevelRules.MODEL_WEAPON + sm(L) + HeroLevelRules.modelAbility(L) + CasterModel.W_ENCH_FLAT * e(L)) *
        (1.0 + 0.05 * g(L)) * CasterModel.heroic(L) * CasterModel.mastery(L)
    fun warriorCd(L: Int) = ArmorRules.attackCooldown(CasterModel.W_CD.toFloat(), (CasterModel.W_SWIFT * e(L) + ArmorRules.glovesHaste(3, g(L))).toFloat()).toDouble()
    fun warriorDps(L: Int) = CasterModel.weaponHitChance(L) * warriorHit(L) / warriorCd(L)
    fun clericMeleeHit(L: Int) = (HeroLevelRules.MODEL_WEAPON + sm(L) + CasterModel.W_ENCH_FLAT * e(L)) *
        (1.0 + 0.05 * g(L)) * CasterModel.heroic(L) * CasterModel.mastery(L)
    fun clericMelee(L: Int) = CasterModel.weaponHitChance(L) * clericMeleeHit(L) / warriorCd(L)
    fun clericCons(L: Int) = CasterModel.clericCons(L) * (0.4 + 0.6 * s(L))   // v7.92: CasterModel.clericCons already has the spell boost

    // Mage
    fun mmLv(L: Int) = min(20, 2 * (L - 1))
    fun afLv(L: Int) = max(0, min(20, 2 * (L - 1) - 20))
    fun magePool(L: Int) = (20 + min(20, 10 + L)) / 3 + CasterRules.MAGE_MAGIC + e(L) * (ArmorRules.cloakMagic(1, g(L)) + EnchantRules.manaWell(3))
    fun mageRegenPm(L: Int) = (CasterModel.mageRegenPm(L) * e(L)).toInt()
    fun mageMagic(L: Int): Double {
        val interval = 3.0 + (CasterModel.AF20_INTERVAL - 3.0) * afLv(L) / 20.0
        return magePool(L) + CasterModel.FIGHT / CasterRules.regenInterval(interval.toFloat(), mageRegenPm(L))
    }
    fun mageCd(L: Int) = 2.0 - (2.0 - CasterModel.MM_CD) * e(L)
    fun mageCast(L: Int) = (3 + mmLv(L) / 4) * (2 + sm(L) + mmLv(L) / 4).toDouble()
    fun mageDps(L: Int): Double {
        val casts = min(CasterModel.FIGHT / mageCd(L), mageMagic(L) / CasterModel.MM_COST)
        return casts * mageCast(L) * CasterRules.focusMult(g(L)) * CasterModel.heroic(L) * CasterModel.mastery(L) / CasterModel.FIGHT * CasterRules.spellBoost985(L)   // v7.92
    }

    // Cleric heal
    fun clericPool(L: Int) = (20 + min(20, 10 + L)) / 3 + e(L) * (ArmorRules.cloakMagic(3, g(L)) + EnchantRules.manaWell(3))
    fun clericMagic(L: Int) = CasterModel.magicOver(clericPool(L).toInt(), (CasterModel.mageRegenPm(L) * 0.0).toInt() + (CasterRules.regenPm(List(6) { Triple(3, it == 5, g(L)) }, false) * e(L)).toInt())
    fun mendLv(L: Int) = min(20, L - 1)
    fun clericHealPerSec(L: Int): Double {
        val left = clericMagic(L) - (CasterModel.FIGHT / 16.2) * CasterModel.CONS_COST
        val casts = min(CasterModel.FIGHT / CasterModel.MEND_CD, max(0.0, left) / CasterModel.MEND_COST)
        val heal = 8.0 + 2.0 * mendLv(L) + sm(L)
        return casts * heal * CasterRules.focusMult(g(L)) * CasterModel.mastery(L) *
            ClassPowerRules.mult(ClassPowerRules.tomeHealPm(ClassPowerRules.CLERIC)) / CasterModel.FIGHT
    }

    // Necromancer
    fun nl(L: Int) = min(20, L - 1)
    fun necroSkel(L: Int): Double {
        val slots = 1.0 + (CasterModel.SKEL_SLOTS - 1.0) * nl(L) / 20.0
        return slots * CasterModel.skelAvgDps(L) * CasterRules.spellBoost985(L) * CasterRules.focusMult(g(L)) * CasterModel.heroic(L) * CasterModel.mastery(L) *   // v9.99
            ClassPowerRules.mult(ClassPowerRules.summonDmgPm(ClassPowerRules.NECRO))
    }
    fun necroPool(L: Int) = (20 + min(20, 10 + L)) / 3 + 2 + e(L) * (ArmorRules.cloakMagic(1, g(L)) + EnchantRules.manaWell(3))
    fun necroMagic(L: Int) = CasterModel.magicOver(necroPool(L).toInt(), mageRegenPm(L))
    fun necroSpell(L: Int): Double {
        val bolts = min(CasterModel.FIGHT / CasterModel.SB_CD, max(0.0, necroMagic(L) - CasterModel.RESUMMONS * CasterModel.SUMMON_COST) / CasterModel.SB_COST)
        val hit = 5.0 + nl(L) / 2 + sm(L)
        val rot = 24.0 * (1.0 + nl(L) / 6.0) / (1.0 + 20 / 6.0)
        return bolts * (hit + rot) * CasterRules.spellBoost985(L) * CasterRules.focusMult(g(L)) * CasterModel.heroic(L) * CasterModel.mastery(L) *   // v7.92
            ClassPowerRules.mult(ClassPowerRules.spellPm(ClassPowerRules.NECRO, "Necrotic")) / CasterModel.FIGHT
    }
}

/**
 * v7.66 balance model for all five bosses: a same-level solo model hero (HeroKit below
 * Lv20) against the boss of its tier. Half of the telegraphed hits are dodged,
 * 3 potions (half max HP each), Cleric heals. margin = seconds survived / kill time.
 */
object BossBalance {
    enum class Boss { LICH, THORNMAW, COLOSSUS, WYRM, TWIN }
    enum class Cls { WARRIOR, MAGE, CLERIC, NECRO, PALADIN, DRUID, RANGER, MONK, BARD, BERSERKER }
    /** v7.67 classes: the KitRules name, null for the old four. */
    fun kn(c: Cls): String? = if (c.ordinal >= Cls.PALADIN.ordinal) c.name else null
    const val DODGE = 0.5
    const val POTIONS = 3
    const val MELEE_AIR_REACH = 0.4
    const val SAP_BITES = 2.0
    /** Healing that really lands (burst hits, overheal, time spent casting instead of fighting). */
    const val HEAL_EFF = 0.5
    
    fun melee(c: Cls) = c == Cls.WARRIOR || c == Cls.CLERIC || kn(c)?.let { KitModel.melee(it) } == true
    fun twinCls(c: Cls) = when (c) { Cls.WARRIOR -> 0; Cls.MAGE -> 2; Cls.CLERIC -> 3; Cls.NECRO -> 4; else -> TwinRules.clsIndex(c.name) }
    fun bossLv(L: Int) = BossTier.level(L)
    fun baseHp(b: Boss, c: Cls) = when (b) {
        Boss.LICH -> LichBoss.BASE_HP
        Boss.THORNMAW -> PlantBossRules.BASE_HP
        Boss.COLOSSUS -> ColossusRules.BASE_HP
        Boss.WYRM -> WyrmRules.BASE_HP
        Boss.TWIN -> (TwinRules.BASE_HP * TwinRules.hpFactor(twinCls(c))).roundToInt()
    }
    fun bossAc(b: Boss, L: Int) = MonsterLevelRules.ac(if (b == Boss.LICH) LichBoss.BASE_AC else BossCommon.BASE_AC, 3, bossLv(L))
    fun hp(b: Boss, c: Cls, L: Int, guests: Int = 0): Int =
        BossCommon.hp(BossTier.hp(b.ordinal + 1, baseHp(b, c), 3, bossLv(L)), guests)
    fun raw(b: Boss, dmg: Int, L: Int) = MonsterLevelRules.dmg(dmg, 3, bossLv(L)) * BossTier.dmgRamp(b.ordinal + 1, bossLv(L)) * BossTier.DMG_TUNE[b.ordinal + 1]
    fun addLv(L: Int) = MonsterLevelRules.minionLevel(bossLv(L), 1, MonsterLevelRules.LICH_MINION_DROP)
    fun skelHp(L: Int) = MonsterLevelRules.hp(13, 1, addLv(L)).toDouble()
    fun skelBite(L: Int) = MonsterLevelRules.dmg(5, 1, addLv(L)).toDouble()
    fun sapHp(L: Int) = MonsterLevelRules.hp(PlantBossRules.SAPLING_HP, 1, addLv(L)).toDouble()
    fun sapBite(L: Int) = MonsterLevelRules.dmg(PlantBossRules.SAPLING_DMG, 1, addLv(L)).toDouble()
    fun hide(b: Boss, L: Int) = CasterModel.chance(bossAc(b, L) - CasterModel.toHit(L)) / CasterModel.weaponHitChance(L)
    fun wyrmLanded() = WyrmRules.LAND_T / (WyrmRules.AIR_T + WyrmRules.LAND_T).toDouble()

    fun base(b: Boss, c: Cls, L: Int): Double = when (c) {
        Cls.WARRIOR -> HeroKit.warriorDps(L) * hide(b, L)
        Cls.MAGE -> HeroKit.mageDps(L)
        Cls.CLERIC -> HeroKit.clericMelee(L) * hide(b, L) + HeroKit.clericCons(L)
        Cls.NECRO -> HeroKit.necroSkel(L) * (2.0 + hide(b, L)) / 3.0 * 0.85 + HeroKit.necroSpell(L)
        else -> KitModel.dps(c.name, L).let { o -> o.weaponRolled * hide(b, L) + (o.total - o.weaponRolled) }
    }
    fun dps(b: Boss, c: Cls, L: Int, t: Double): Double {
        val d = base(b, c, L)
        return when (b) {
            Boss.COLOSSUS -> d * (1.0 + (ColossusRules.STAGGER_TAKEN - 1.0) * min(1.0, 3 * ColossusRules.STAGGER_T / t))
            Boss.WYRM -> {
                val f = wyrmLanded()
                val rangedM = f * WyrmRules.LAND_MULT + (1 - f) * WyrmRules.AIR_MULT
                val meleeM = f * WyrmRules.LAND_MULT + (1 - f) * WyrmRules.AIR_MULT * MELEE_AIR_REACH
                when (c) {
                    Cls.MAGE, Cls.DRUID, Cls.BARD, Cls.RANGER -> d * rangedM
                    Cls.NECRO -> HeroKit.necroSkel(L) * meleeM + HeroKit.necroSpell(L) * rangedM
                    else -> d * meleeM
                }
            }
            else -> d
        }
    }
    /** Adds the hero has to kill in a fight of t seconds. */
    fun adds(b: Boss, c: Cls, t: Double, L: Int): Double = when (b) {
        Boss.LICH -> (BossTier.adds(UndeadRules.LICH_RAISE_N, bossLv(L)) * (1 + (t / UndeadRules.LICH_RAISE_CD).toInt())).toDouble()
        Boss.THORNMAW -> (BossTier.adds(PlantBossRules.PHASE2_SAPLINGS, bossLv(L)) + BossTier.adds(PlantBossRules.SAPLING_N, bossLv(L)) * (t / PlantBossRules.SAPLING_CD).toInt()).toDouble()
        Boss.COLOSSUS -> (1 + (t / ColossusRules.CALL_CD).toInt()) * (BossTier.adds(ColossusRules.CALL_N, bossLv(L)) + BossTier.adds(ColossusRules.CALL_N2, bossLv(L))) / 2.0
        Boss.TWIN -> if (TwinRules.kit(twinCls(c), BossTier.tier(L)).contains(TwinRules.K_RAISE)) ((t / TwinRules.RAISE_CD).toInt() + 1.0) * BossTier.adds(TwinRules.RAISE_N, bossLv(L)) else 0.0
        Boss.WYRM -> 0.0
    }
    fun addHp(b: Boss, L: Int) = if (b == Boss.THORNMAW) sapHp(L) else skelHp(L)
    fun extraHp(b: Boss, c: Cls, L: Int, t: Double, guests: Int): Double {
        var x = if (b == Boss.TWIN && TwinRules.kit(twinCls(c), BossTier.tier(L)).contains(TwinRules.K_MEND))
            TwinRules.mendHeal(hp(b, c, L, guests)) * (t / TwinRules.MEND_CD) * 0.7 else 0.0
        if (c != Cls.NECRO) x += adds(b, c, t, L) * addHp(b, L)
        return x
    }
    fun killTime(b: Boss, c: Cls, L: Int, players: Int = 1): Double {
        var t = 60.0
        repeat(8) { t = (hp(b, c, L, players - 1) + extraHp(b, c, L, t, players - 1)) / (dps(b, c, L, t) * players) }
        return t
    }
    private fun twinMove(k: Int, L: Int): Double {
        val R = TwinRules
        return when (k) {
            R.K_CLEAVE -> raw(Boss.TWIN, R.CLEAVE_DMG, L) / R.CLEAVE_CD
            R.K_CHARGE -> raw(Boss.TWIN, R.CHARGE_DMG, L) / R.CHARGE_CD
            R.K_BOLTS -> 2.0 * raw(Boss.TWIN, R.BOLT_DMG, L) / R.BOLT_CD
            R.K_NOVA -> 0.5 * raw(Boss.TWIN, R.NOVA_DMG, L) / R.NOVA_CD
            R.K_SMITE -> raw(Boss.TWIN, R.SMITE_DMG, L) / R.SMITE_CD
            R.K_NBOLT -> raw(Boss.TWIN, R.NBOLT_DMG, L) / R.NBOLT_CD
            R.K_STEP -> raw(Boss.TWIN, R.STEP_DMG, L) / R.STEP_CD
            else -> 0.0
        }
    }
    fun incoming(b: Boss, c: Cls, L: Int): Double {
        val take = 1.0 - DODGE
        val t = killTime(b, c, L)
        var s = 0.0
        when (b) {
            Boss.LICH -> {
                val R = UndeadRules
                s += 1.5 * raw(b, R.LICH_BOLT_DMG, L) / R.LICH_BOLT_CD * take
                s += raw(b, R.NOVA_DMG, L) / R.LICH_NOVA_CD * take * (if (melee(c)) 1.0 else 0.4)
            }
            Boss.THORNMAW -> {
                val R = PlantBossRules
                val p = 1.0 / (0.5 + 0.5 * R.PHASE2_CD_MULT)
                if (melee(c)) {
                    s += raw(b, R.CHOMP_DMG, L) / R.CHOMP_CD * take
                    s += raw(b, R.LASH_DMG, L) / R.LASH_CD * take
                    s += 3.0 * raw(b, R.VOLLEY_DMG, L) / R.VOLLEY_CD * take
                } else s += 2.0 * raw(b, R.VOLLEY_DMG, L) / (R.VOLLEY_CD * R.KITE_CD_MULT) * take
                s += 2.0 * raw(b, R.SPORE_DMG, L) / R.SPORE_CD
                s *= p
            }
            Boss.COLOSSUS -> {
                val R = ColossusRules
                s += if (melee(c)) raw(b, R.STOMP_DMG, L) / R.STOMP_CD * take + 0.25 * raw(b, R.THROW_DMG, L) / R.THROW_CD * take
                     else raw(b, R.THROW_DMG, L) / R.THROW_CD * take
                s *= 1.0 / (0.5 + 0.5 * R.PHASE2_CD)
                s *= 1.0 - min(0.5, 3 * R.STAGGER_T / t)
            }
            Boss.WYRM -> {
                val R = WyrmRules
                val f = wyrmLanded()
                s += (1 - f) * (R.LIGHT_N * raw(b, R.LIGHT_DMG, L) / R.LIGHT_CD + raw(b, R.DIVE_DMG, L) / R.DIVE_CD) * take
                s += f * raw(b, R.BREATH_DMG, L) / R.BREATH_CD * take * (if (melee(c)) 1.0 else 0.3)
                s *= 1.0 / (0.6 + 0.4 * R.PHASE2_CD)
            }
            Boss.TWIN -> {
                val kit = TwinRules.kit(twinCls(c), BossTier.tier(L))
                s += kit.sumOf { twinMove(it, L) } * take
                s *= 1.0 / (0.7 + 0.3 * TwinRules.ENRAGE_CD)
            }
        }
        s *= BossTier.haste(L)
        if (c != Cls.NECRO) {
            val mult = (if (melee(c)) SAP_BITES else 1.0) * 0.5
            s += adds(b, c, t, L) * mult * (if (b == Boss.THORNMAW) sapBite(L) else skelBite(L)) / t
        }
        return s
    }
    fun heroHp(c: Cls, L: Int) = kn(c)?.let { KitModel.heroHp(it, L) } ?: when (c) { Cls.WARRIOR -> CasterModel.heroHp(true, L); Cls.CLERIC -> CasterModel.clericHp(L); else -> CasterModel.heroHp(false, L) }
    fun block(c: Cls, L: Int) = kn(c)?.let { KitModel.block(it, L) } ?: when (c) { Cls.WARRIOR -> CasterModel.heroBlock(true, L); Cls.CLERIC -> CasterModel.clericBlock(L); else -> CasterModel.heroBlock(false, L) }
    fun heal(c: Cls, L: Int) = kn(c)?.let { KitModel.healPerSec(it, L) * HEAL_EFF } ?: (if (c == Cls.CLERIC) HeroKit.clericHealPerSec(L) * HEAL_EFF else 0.0)
    fun taken(b: Boss, c: Cls, L: Int) = incoming(b, c, L) * (1.0 - block(c, L)) * (kn(c)?.let { (1.0 - KitModel.dodge(it)) * KitModel.vuln(it, L) } ?: 1.0)
    /** Seconds to die; -1 = healing out-paces it. */
    fun survive(b: Boss, c: Cls, L: Int, potions: Int = POTIONS, healing: Boolean = true): Double {
        val net = taken(b, c, L) - (if (healing) heal(c, L) else 0.0)
        return if (net <= 0) -1.0 else heroHp(c, L) * (1.0 + 0.5 * potions) / net
    }
    fun margin(b: Boss, c: Cls, L: Int, potions: Int = POTIONS, healing: Boolean = true): Double { val s = survive(b, c, L, potions, healing); return if (s < 0) -1.0 else s / killTime(b, c, L) }
}
