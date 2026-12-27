package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/**
 * v7.67 balance model for the six new classes (same rules as CasterModel: damage a
 * second over a 60 s fight against enough same-level monsters, gear at the Smith max,
 * stats raised, 2 ability points a level so 2 core abilities reach 20 by Lv20, then
 * Mastery). Below Lv20 the extras ramp in like HeroKit (enchants, cloak perks).
 *
 *  Paladin:   Longsword, heavy set + shield; Crusader Strike + Smite.
 *  Druid:     Focus staff (its level is the spell focus), light set; Wrath + Insect Swarm.
 *  Ranger:    Shortbow, light set; Aimed Shot + the companion.
 *  Monk:      Spear, light set, no shield; Jab + Rising Dragon (finisher on 2 points).
 *  Bard:      Orb focus, light set; Dissonance + Song of Valor.
 *  Berserker: Battleaxe, medium set, no shield; Frenzied Slash + Blood Frenzy, Bloodlust
 *             at the average fight HP (BERSERK_AVG_HP).
 * kitDps is the part the class power (KitRules.POWER) multiplies.
 */
object KitModel {
    const val FIGHT = 60.0
    const val BERSERK_AVG_HP = 0.6

    fun g(L: Int) = CasterModel.g(L)
    fun e(L: Int) = HeroKit.e(L)
    fun sm(L: Int) = HeroLevelRules.modelStatMod(L)
    fun heroic(L: Int) = CasterModel.heroic(L)
    fun mastery(L: Int) = CasterModel.mastery(L)
    fun hitCh(L: Int) = CasterModel.weaponHitChance(L)
    /** Two core abilities share the points: each min(20, L-1). */
    fun abLv(L: Int) = min(20, max(1, L - 1))
    fun cd(a: KitRules.Ab, lv: Int): Double = max(1.0, Math.round(a.cd * max(0.8, 1.0 - 0.01 * max(0, lv - 1)) * 10.0) / 10.0)
    fun powerOver(L: Int): Double = (min(20, 10 + L) + 10 + min(20, 10 + L)) / 3 + FIGHT / 3.0
    fun weaponMult(L: Int) = (1.0 + 0.05 * g(L)) * heroic(L) * mastery(L)
    /** A weapon hit (no Rage-type bonus: the kit gives that). */
    fun hit(L: Int, die: Double) = (die + sm(L) + CasterModel.W_ENCH_FLAT * e(L)) * weaponMult(L)
    fun swingCd(L: Int, wcd: Double, gloveWeight: Int, atkPm: Double): Double =
        ArmorRules.attackCooldown(wcd.toFloat(), (CasterModel.W_SWIFT * e(L) + ArmorRules.glovesHaste(gloveWeight, g(L))).toFloat()).toDouble() / (1.0 + atkPm / 1000.0)
    fun spellMult(L: Int, school: String, cls: String) = CasterRules.spellBoost985(L) * CasterRules.focusMult(g(L)) * heroic(L) * mastery(L) *   // v7.92
        ClassPowerRules.mult(ClassPowerRules.spellPm(cls, school))
    fun magicOver(L: Int, extraPool: Int, regenWeight: Int) =
        CasterModel.magicOver((min(20, 10 + L) + 10 + 10) / 3 + extraPool + (e(L) * (ArmorRules.cloakMagic(1, g(L)) + EnchantRules.manaWell(3))).toInt(),
            (CasterRules.regenPm(List(6) { Triple(regenWeight, it == 5, g(L)) }, false) * e(L)).toInt())

    class Out(val weapon: Double, val kit: Double, val weaponRolled: Double) { val total get() = weapon + kit }

    /** Weapon-strike ability casts a minute and the damage of one cast (bonus part kept apart). */
    private fun strikeCasts(a: KitRules.Ab, L: Int, budget: Double): Double = min(FIGHT / cd(a, abLv(L)), budget / max(1, a.cost))

    /** The class power multiplies every hit the class lands (weapon, kit and companion). */
    fun dps(cls: String, L: Int, avgHp: Double = BERSERK_AVG_HP): Out {
        val p = KitRules.powerMult(cls)
        val o = raw(cls, L, avgHp)
        return Out(o.weapon * p, o.kit * p, o.weaponRolled * p)
    }
    fun raw(cls: String, L: Int, avgHp: Double = BERSERK_AVG_HP): Out {
        val power = 1.0
        val lv = abLv(L)
        val ch = hitCh(L)
        val wm = weaponMult(L)
        return when (cls) {
            KitRules.PALADIN -> {
                val w = hit(L, 4.0); val cdw = swingCd(L, 0.45, 3, 0.0)
                val weapon = ch * w / cdw
                val cs = KitRules.ab("CRUSADER_STRIKE"); val sm = KitRules.ab("SMITE")
                var budget = powerOver(L)
                val nS = strikeCasts(sm, L, budget); budget -= nS * sm.cost
                val nC = strikeCasts(cs, L, budget)
                val bonus = (nS * sm.dmg.at(lv) + nC * cs.dmg.at(lv)) * wm * power * ch / FIGHT
                val extraHits = (nS + nC) * ch * w / FIGHT
                Out(weapon + extraHits, bonus, weapon + extraHits + bonus)
            }
            KitRules.DRUID -> {
                val wr = KitRules.ab("WRATH"); val sw = KitRules.ab("INSECT_SWARM")
                var magic = magicOver(L, KitRules.DRUID_MAGIC, 1)
                val nSw = min(FIGHT / cd(sw, lv), magic / sw.cost * 0.5); magic -= nSw * sw.cost
                val nWr = min(FIGHT / cd(wr, lv), magic / wr.cost)
                val wrDmg = (wr.dmg.at(lv) + sm(L)) * spellMult(L, "Earth", cls)
                val swDmg = sw.dot.at(lv) * sw.dur.at(lv) * spellMult(L, "Venom", cls)
                Out(0.0, (nWr * wrDmg + nSw * swDmg) * power / FIGHT, 0.0)
            }
            KitRules.RANGER -> {
                val w = hit(L, 3.0) ; val cdw = swingCd(L, 0.45, 1, 0.0)
                val rch = CasterModel.chance(CasterModel.monAc(L) - CasterModel.toHit(L) - KitRules.RANGER_HIT)
                val weapon = rch * w / cdw
                val aim = KitRules.ab("AIMED_SHOT")
                val nA = strikeCasts(aim, L, powerOver(L) - 3.0)
                val extra = nA * rch * (w + aim.dmg.at(lv) * wm * power) / FIGHT
                val petCh = CasterModel.chance(CasterModel.monAc(L) - KitRules.petAtk(L, lv))
                val pet = petCh * KitRules.petDmg(L, lv) * heroic(L) * mastery(L) * ClassPowerRules.mult(ClassPowerRules.summonDmgPm(cls)) * power / KitRules.PET_CD
                Out(weapon + nA * rch * w / FIGHT, nA * rch * aim.dmg.at(lv) * wm * power / FIGHT + pet, weapon + extra)
            }
            KitRules.MONK -> {
                val w = hit(L, 3.0); val cdw = swingCd(L, 0.35, 1, KitRules.MONK_ATKSPD_PM.toDouble())
                val weapon = ch * w / cdw
                val jab = KitRules.ab("JAB"); val rd = KitRules.ab("RISING_DRAGON")
                // Jab, Jab, Rising Dragon on 2 points: 4 Power a cycle.
                val cycles = min(min(FIGHT / (2 * cd(jab, lv)), FIGHT / cd(rd, lv)), powerOver(L) / (2 * jab.cost + rd.cost))
                val bonus = cycles * (2 * jab.dmg.at(lv) + 2 * rd.dmg.at(lv)) * wm * power * ch / FIGHT
                val extraHits = cycles * 3 * ch * w / FIGHT
                Out(weapon + extraHits, bonus, weapon + extraHits + bonus)
            }
            KitRules.BARD -> {
                val ds = KitRules.ab("DISSONANCE"); val va = KitRules.ab("SONG_OF_VALOR")
                val valor = 1.0 + KitRules.partyStats(KitRules.P_VALOR, lv)[KitRules.B_DMG] / 1000.0
                var magic = magicOver(L, KitRules.BARD_MAGIC + (e(L) * CasterRules.ORB_MAGIC).toInt(), 1)
                magic -= FIGHT / va.dur.at(lv) * va.cost
                val nD = min(FIGHT / cd(ds, lv), magic / ds.cost)
                val dmg = (ds.dmg.at(lv) + sm(L)) * spellMult(L, "Arcane", cls) * valor
                Out(0.0, nD * dmg * power / FIGHT, 0.0)
            }
            KitRules.BERSERKER -> {
                val fr = KitRules.ab("BLOOD_FRENZY"); val sl = KitRules.ab("FRENZIED_SLASH")
                val up = min(1.0, fr.dur.at(lv) / cd(fr, lv))
                val atk = KitRules.BERSERKER_NOSHIELD_PM + up * fr.buff.getValue(KitRules.B_ATKSPD).at(lv)
                val lust = 1.0 + KitRules.bloodlustPm((avgHp * 1000).toInt(), 1000) / 1000.0
                val w = hit(L, 4.0) * lust; val cdw = swingCd(L, 0.45, 2, atk)
                val weapon = ch * w / cdw
                val nS = strikeCasts(sl, L, powerOver(L) - (FIGHT / cd(fr, lv)) * fr.cost)
                val hits = sl.hits.at(lv)
                val extra = nS * hits * ch * w * sl.scale / FIGHT
                val bonus = nS * hits * ch * sl.dmg.at(lv) * wm * lust * power / FIGHT
                Out(weapon + extra, bonus, weapon + extra + bonus)
            }
            else -> Out(0.0, 0.0, 0.0)
        }
    }
    fun total(cls: String, L: Int) = dps(cls, L).total
    fun ratio(cls: String, L: Int) = total(cls, L) / HeroKit.warriorDps(L)
    /** Healing a second the model can count on (Paladin strikes and hit-heals, Berserker leech). */
    fun healPerSec(cls: String, L: Int): Double {
        val lv = abLv(L)
        return when (cls) {
            KitRules.PALADIN -> {
                val cs = KitRules.ab("CRUSADER_STRIKE")
                val n = min(FIGHT / cd(cs, lv), powerOver(L) / 2 / cs.cost)
                (n * cs.heal.at(lv) / FIGHT + min(1.0 / KitRules.PALADIN_HEAL_ICD, 1.0 / swingCd(L, 0.45, 3, 0.0) * hitCh(L)) * KitRules.PALADIN_HIT_HEAL) * CasterModel.mastery(L)
            }
            KitRules.BERSERKER -> {
                val fr = KitRules.ab("BLOOD_FRENZY")
                val up = min(1.0, fr.dur.at(lv) / cd(fr, lv))
                dps(cls, L).weaponRolled * (KitRules.BERSERKER_LEECH_PM + up * 50.0) / 1000.0
            }
            else -> 0.0
        }
    }
    /** Armor the model wears: 3 heavy+shield, 1 light, 2 medium. */
    fun armor(cls: String) = when (cls) { KitRules.PALADIN -> 3; KitRules.BERSERKER -> 2; else -> 1 }
    fun heroAc(cls: String, L: Int): Int = when (armor(cls)) {
        3 -> CasterModel.heroAc(true, L)
        2 -> CasterModel.heroAc(false, L) + 1
        else -> CasterModel.heroAc(false, L) + (if (cls == KitRules.MONK) KitRules.MONK_AC else 0)
    }
    fun block(cls: String, L: Int): Double = when (armor(cls)) {
        3 -> CasterModel.heroBlock(true, L)
        2 -> ArmorRules.blockPm(List(6) { 2 to g(L) }, 0, 0) / 1000.0
        else -> CasterModel.heroBlock(false, L)
    }
    fun heroHp(cls: String, L: Int): Double = (KitRules.classHp(cls) + when (armor(cls)) {
        3 -> CasterModel.heroHp(true, L)
        2 -> HeroLevelRules.modelHp(L) - 1.0 - ArmorRules.overHp(g(L))
        else -> CasterModel.heroHp(false, L)
    }) * (1.0 + KitRules.classHpPm(cls) / 1000.0)
    fun dodge(cls: String) = if (cls == KitRules.MONK) KitRules.MONK_DODGE_PM / 1000.0 else 0.0
    fun vuln(cls: String, L: Int): Double = if (cls != KitRules.BERSERKER) 1.0 else {
        val fr = KitRules.ab("BLOOD_FRENZY"); val lv = abLv(L)
        1.0 + min(1.0, fr.dur.at(lv) / cd(fr, lv)) * 0.1
    }
    fun melee(cls: String) = cls == KitRules.PALADIN || cls == KitRules.MONK || cls == KitRules.BERSERKER
    /** vs one same-level Skeleton (CasterModel.secondsToDie), healing included; -1 = never. */
    fun secondsToDie(cls: String, L: Int, healing: Boolean = true): Double {
        val taken = CasterModel.chance(heroAc(cls, L) - MonsterLevelRules.atk(4, 1, L)) * MonsterLevelRules.dmg(5, 1, L) * (1.0 - block(cls, L)) * (1.0 - dodge(cls)) * vuln(cls, L)
        val net = taken - (if (healing) healPerSec(cls, L) else 0.0)
        return if (net <= 0) -1.0 else heroHp(cls, L) / net
    }
}
