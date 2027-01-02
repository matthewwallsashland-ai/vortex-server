package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/**
 * v7.86: detail cards for every menu list (weapons, armor, items, shop, spells, skills, smith, enchant), built on the
 * v7.85 rune panel. Pure rules (no Android), tested on a PC (work786).
 *
 * WHAT THE GAME REALLY KNOWS ABOUT WEAPONS (read from the code, nothing invented): no class is locked out of any
 * weapon and no spell or skill refuses to work without one. What exists is a handful of soft rules:
 *  - Power Shot and Multishot fire a ranged weapon's own ammo (Power Shot 2x its damage); anything else fires an energy arrow.
 *  - Blade Flurry: a light weapon (Dagger or any finesse weapon) stabs for full damage and +1 stab; others stab at half damage.
 *  - Hull Shield Bash, Hull Wall and Star-Iron Bulwark are stronger with a shield (the Shield weapon or a shield in the off hand).
 *  - Parry Stance lasts 1.5x longer with a parrying weapon (the Dagger).
 *  - Cleave: a melee weapon adds its reach; a ranged weapon adds none.
 *  - Class bonuses: Rogue +1 to hit with every weapon; Ranger +1 to hit with bows and crossbows; Marksman (Ranger) adds damage to
 *    ranged weapon hits; Dual Wield (Berserker) and the Monk / Berserker class bonuses need an empty off hand (no shield).
 *  - Spell focus: a Focus staff in hand, or a Wand, Orb or Tome in the off hand, raises spell power.
 *  - Every other weapon skill (Whirlwind, Leap Strike, Execute, Backstab, Sunder Armor and the class strikes, arcs, leaps and
 *    shots) uses whatever weapon you hold: a melee weapon strikes at its own reach, a ranged weapon from 300+ away.
 */
object MenuViewRules {
    // ---------- semantic line kinds (GameView picks size and colour) ----------
    const val K_TITLE = 0
    const val K_META = 1
    const val K_GOLD = 2
    const val K_BODY = 3
    const val K_HEAD = 4
    const val K_GOOD = 5
    const val K_BAD = 6
    const val K_WARN = 7
    const val K_GREY = 8
    const val K_SUB = 9
    /** One line of a card. [gap] is the space before it, in units (scaled by the screen density). */
    class CLine(val text: String, val kind: Int, val gap: Float = 0f)

    // ---------- weapon traits ----------
    class Traits(val name: String, val kind: String, val ranged: Boolean, val finesse: Boolean, val channel: Boolean, val parrying: Boolean, val isShield: Boolean) {
        /** Blade Flurry's "light": a Dagger, or any finesse weapon (as the game: flurryLight). */
        val light get() = kind == "DAGGER" || finesse
        val bowOrCrossbow get() = kind == "BOW" || kind == "CROSSBOW"
    }
    /** What the hero holds right now. [heaviest] is the heaviest armor piece worn (0 none, 1 light, 2 medium, 3 heavy). */
    class Held(val weapon: Traits?, val offShield: Boolean, val offFocus: String?, val heaviest: Int) {
        val hasShield get() = weapon?.isShield == true || offShield
        val hasFocus get() = weapon?.kind == "STAFF" || offFocus != null
    }
    fun haveText(h: Held): String {
        val sb = StringBuilder(h.weapon?.name ?: "no weapon")
        if (h.weapon != null) sb.append(" (equipped)")
        if (h.offShield) sb.append(" + shield")
        if (h.offFocus != null) sb.append(" + ").append(h.offFocus)
        return sb.toString()
    }

    // ---------- how an ability relates to the weapon you hold ----------
    const val F_GOOD = 0    // the weapon gets the ability's bonus (green)
    const val F_PLAIN = 1   // works, without the bonus (amber)
    const val F_BAD = 2     // the requirement is not met: no effect or a handicap (red)
    const val F_ANY = 3     // no weapon rule at all (green)
    class Fit(val level: Int, val need: String, val line: String, val effect: String, val hint: String, val category: Int)

    // categories
    const val C_NONE = 0
    const val C_WEAPON_ROLL = 1
    const val C_AMMO = 2
    const val C_LIGHT = 3
    const val C_SHIELD = 4
    const val C_PARRY = 5
    const val C_MELEE = 6
    const val C_NO_SHIELD = 7
    const val C_RANGED_BONUS = 8
    const val C_HEAVY_ARMOR = 9

    val SK_WEAPON_ROLL = setOf("WHIRLWIND", "LEAP_STRIKE", "EXECUTE", "BACKSTAB", "SUNDER_ARMOR")
    val SK_AMMO = setOf("POWER_SHOT", "MULTISHOT")
    val SK_LIGHT = setOf("BLADE_FLURRY")
    val SK_SHIELD = setOf("SHIELD_BASH", "SHIELD_WALL", "BULWARK")
    val SK_PARRY = setOf("PARRY_STANCE")
    val SK_MELEE = setOf("CLEAVE")
    val KIT_WEAPON_KINDS = setOf(KitRules.STRIKE, KitRules.ARC, KitRules.LEAP, KitRules.SHOT, KitRules.FINISH)

    /** The weapon category of an ability (by enum name). */
    fun category(name: String, spell: Boolean): Int {
        val kit = KitRules.find(name)
        if (kit != null) {
            if (kit.passive && kit.cond == KitRules.C_NO_SHIELD) return C_NO_SHIELD
            if (kit.passive && kit.cond == KitRules.C_HEAVY) return C_HEAVY_ARMOR
            if (kit.passive && kit.buff.containsKey(KitRules.B_RANGED)) return C_RANGED_BONUS
            if (!kit.spell && kit.kind in KIT_WEAPON_KINDS) return C_WEAPON_ROLL
            return C_NONE
        }
        if (spell) return C_NONE
        return when (name) {
            in SK_WEAPON_ROLL -> C_WEAPON_ROLL
            in SK_AMMO -> C_AMMO
            in SK_LIGHT -> C_LIGHT
            in SK_SHIELD -> C_SHIELD
            in SK_PARRY -> C_PARRY
            in SK_MELEE -> C_MELEE
            else -> C_NONE
        }
    }

    /** The status of one ability for what the hero holds: the "Needs: ... You have: ..." line and what it means. */
    fun fit(name: String, spell: Boolean, h: Held): Fit {
        val cat = category(name, spell)
        val have = haveText(h)
        val w = h.weapon
        fun f(level: Int, need: String, why: String, hint: String = "") = Fit(level, need, "Needs: " + need + ". You have: " + have, why, hint, cat)
        return when (cat) {
            C_WEAPON_ROLL -> f(F_ANY, "any weapon",
                "Strikes with your weapon: its attack roll and damage count. A melee weapon hits at its own reach; a ranged weapon hits from 300+ away.")
            C_AMMO -> {
                val oneShot = name == "POWER_SHOT"
                val energy = if (oneShot) "4" else "3"
                if (w != null && w.ranged) f(F_GOOD, "a ranged weapon (best)",
                    "Fires your " + w.name + "'s own ammo" + (if (oneShot) " for 2x its damage." else " at its damage."))
                else f(F_PLAIN, "a ranged weapon (best)",
                    "No ranged weapon: it fires an energy arrow instead (" + energy + " base damage). A ranged weapon fires its own ammo" + (if (oneShot) " for 2x its damage." else " at its damage."),
                    "best: ranged weapon")
            }
            C_LIGHT -> if (w != null && w.light) f(F_GOOD, "a light weapon: Dagger or any finesse weapon (best)",
                "Light weapon: every stab at full damage, and 1 extra stab.")
                else f(F_PLAIN, "a light weapon: Dagger or any finesse weapon (best)",
                    "Not a light weapon: every stab hits at half damage (the Dagger, Whip and Chakram stab at full damage with 1 extra stab).", "best: dagger / finesse")
            C_SHIELD -> {
                val why = when (name) {
                    "SHIELD_BASH" -> if (h.hasShield) "With a shield: the full stun and +2 damage." else "Without a shield: half the stun and no +2 damage."
                    "SHIELD_WALL" -> if (h.hasShield) "With a shield: the wall covers 10% more of your front." else "Without a shield: the wall is 10% narrower."
                    else -> if (h.hasShield) "With a shield: +10% block chance (up to 40%)." else "Without a shield: block chance tops out at 30%."
                }
                if (h.hasShield) f(F_GOOD, "a shield (best): the Shield weapon or a shield in the off hand", why)
                else f(F_PLAIN, "a shield (best): the Shield weapon or a shield in the off hand", why, "best: shield")
            }
            C_PARRY -> if (w != null && w.parrying) f(F_GOOD, "a parrying weapon: the Dagger (best)", "Parrying weapon: the stance lasts 1.5x longer.")
                else f(F_PLAIN, "a parrying weapon: the Dagger (best)", "Any weapon can parry; the Dagger makes the stance last 1.5x longer.", "best: dagger")
            C_MELEE -> if (w != null && !w.ranged) f(F_GOOD, "a melee weapon", "The arc reaches your weapon's reach plus 70.")
                else f(F_BAD, "a melee weapon", "A ranged weapon adds no reach: the arc is only 70 long.", "needs melee weapon")
            C_NO_SHIELD -> if (!h.hasShield) f(F_GOOD, "an empty off hand (no shield)", "Nothing in the off hand: the attack-speed bonus is on. A Wand, Orb or Tome does not count as a shield.")
                else f(F_BAD, "an empty off hand (no shield)", "You hold a shield: this gives nothing until you put it down.", "needs empty off hand")
            C_RANGED_BONUS -> if (w != null && w.ranged) f(F_GOOD, "a ranged weapon", "Your ranged weapon hits deal more damage.")
                else f(F_BAD, "a ranged weapon", "No ranged weapon: this gives nothing. It counts every ranged weapon (Sling, Chakram, Blowgun, Focus staff, Shortbow, Light crossbow).", "needs ranged weapon")
            C_HEAVY_ARMOR -> if (h.heaviest >= 3) f(F_GOOD, "heavy armor (any heavy piece)", "You wear a heavy piece: the AC bonus is on.")
                else f(F_BAD, "heavy armor (any heavy piece)", "No heavy piece worn: this gives nothing.", "needs heavy armor")
            else -> Fit(F_ANY, "no weapon", "Needs: no weapon. You have: " + have,
                if (spell) "Spells never need a weapon." else "Works with any weapon, or none.", "", C_NONE)
        }
    }

    /** Spells: the spell focus line (a Focus staff, Wand, Orb or Tome raises spell power). */
    fun focusLine(h: Held): CLine =
        if (h.hasFocus) CLine("Spell focus: " + (if (h.weapon?.kind == "STAFF") h.weapon.name + " in hand" else h.offFocus + " in the off hand") + " (adds spell power).", K_GOOD, 4f)
        else CLine("Spell focus: none. A Focus staff in hand, or a Wand, Orb or Tome in the off hand, raises spell power.", K_WARN, 4f)

    /** Which of the owned weapons give the ability its bonus. Returns the names, or null when it does not depend on a weapon. */
    fun fitting(name: String, spell: Boolean, owned: List<Traits>, offShield: Boolean, heaviest: Int): List<String>? {
        val cat = category(name, spell)
        if (cat == C_NONE || cat == C_WEAPON_ROLL || cat == C_HEAVY_ARMOR) return null
        return owned.filter { fit(name, spell, Held(it, false, null, heaviest)).level == F_GOOD }.map { it.name }
    }

    // ---------- classes and weapons ----------
    const val ROGUE_HIT = 1
    class Note(val cls: String, val text: String)
    /** What each class gets (or loses) with this weapon, from the game's class rules. */
    fun weaponClassNotes(t: Traits): List<Note> {
        val out = ArrayList<Note>()
        out.add(Note("ROGUE", "+" + ROGUE_HIT + " to hit with every weapon."))
        if (t.bowOrCrossbow) out.add(Note("RANGER", "+" + KitRules.RANGER_HIT + " to hit with bows and crossbows."))
        if (t.ranged) out.add(Note("RANGER", "Marksman (passive) adds damage to ranged weapon hits."))
        if (t.isShield) {
            out.add(Note("MONK", "A shield cancels the no-shield bonus (+" + KitRules.MONK_AC + " AC, +" + KitRules.MONK_ATKSPD_PM / 10 + "% attack speed)."))
            out.add(Note("BERSERKER", "A shield cancels the +" + KitRules.BERSERKER_NOSHIELD_PM / 10 + "% attack speed of an empty off hand (and Dual Wield)."))
            out.add(Note("WARRIOR", "Hull Shield Bash, Hull Wall and Star-Iron Bulwark are at full strength with a shield."))
        } else {
            out.add(Note("MONK", "Keeps the no-shield bonus (+" + KitRules.MONK_AC + " AC, +" + KitRules.MONK_ATKSPD_PM / 10 + "% attack speed) with light or no armor."))
            out.add(Note("BERSERKER", "Keeps the +" + KitRules.BERSERKER_NOSHIELD_PM / 10 + "% attack speed of an empty off hand (and Dual Wield)."))
        }
        if (t.kind == "STAFF") out.add(Note("SPELLCASTER", "Counts as a spell focus: its Smith level raises spell power."))
        return out
    }
    fun classWord(c: String) = when (c) { "WARRIOR" -> "Hullguard"; "ROGUE" -> "Shardrunner"; "MAGE" -> "Shardcaster"; "CLERIC" -> "Lanternbearer"; "NECROMANCER" -> "Hollowcaller"; "APPRENTICE" -> "Shardling"; "PALADIN" -> "Oathkeeper"; "DRUID" -> "Thornwarden"; "RANGER" -> "Scarstrider"; "MONK" -> "Glassfist"; "BARD" -> "Dirgesinger"; "BERSERKER" -> "Bloodbound"; else -> c.lowercase().replaceFirstChar { it.uppercase() } }

    /** The stat a weapon attacks with (as the game: finesse = Grace, channel = Charisma, both = the better, else Strength). */
    fun attackStat(t: Traits): String = when {
        t.finesse && t.channel -> "Grace or Charisma (the better)"
        t.finesse -> "Grace"
        t.channel -> "Charisma"
        else -> "Strength"
    }

    class AbRef(val name: String, val display: String, val spell: Boolean, val cls: String, val mine: Boolean)

    /** True when a class bonus or one of the class's abilities is better with this weapon (for the star on a row). */
    fun suitsClass(cls: String?, t: Traits, abilities: List<AbRef>, isCaster: Boolean): Boolean {
        if (cls == null) return false
        if (cls == "RANGER" && t.bowOrCrossbow) return true
        if (isCaster && t.kind == "STAFF") return true
        val held = Held(t, false, null, 0)
        return abilities.any { it.mine && category(it.name, it.spell).let { c -> c != C_NONE && c != C_WEAPON_ROLL && c != C_HEAVY_ARMOR } && fit(it.name, it.spell, held).level == F_GOOD }
    }

    // ---------- card builders ----------
    class WInfo(val t: Traits, val title: String, val kindLabel: String, val book: String, val dmg: Int, val range: Float, val arcDeg: Float,
                val cooldown: Float, val price: Int, val owned: Boolean, val equipped: Boolean, val lockReason: String, val style: String,
                val enchant: String, val runeBonus: Int, val statNow: String,
                val reqs: List<Pair<Int, Int>> = emptyList(), val stats: IntArray = IntArray(6))

    private fun f1(v: Float) = if (v == Math.floor(v.toDouble()).toFloat()) v.toInt().toString() else (Math.round(v * 100f) / 100f).toString()

    fun weaponLines(w: WInfo, myCls: String?, myClsLabel: String?, abilities: List<AbRef>, isCasterClass: Boolean): List<CLine> {
        val t = w.t
        val out = ArrayList<CLine>()
        out.add(CLine(w.title, K_TITLE))
        val traits = ArrayList<String>()
        traits.add(w.kindLabel)
        traits.add(if (t.ranged) "ranged" else "melee")
        if (t.finesse) traits.add("finesse")
        if (t.channel) traits.add("channel")
        if (t.parrying) traits.add("parrying")
        out.add(CLine(traits.joinToString(" \u00b7 ") + " \u00b7 " + (if (w.equipped) "EQUIPPED" else if (w.owned) "OWNED" else w.price.toString() + " coins"), K_META, 4f))
        out.add(CLine("Damage ~" + w.dmg + " per hit (with your stat + mastery) \u00b7 " + w.style, K_GOLD, 2f))   // v9.40 honest estimate
        out.add(CLine((if (t.ranged) "Range " else "Reach ") + w.range.toInt() + (if (!t.ranged && w.arcDeg > 0f) " \u00b7 arc " + w.arcDeg.toInt() + "\u00b0" + (if (w.arcDeg <= 220f) " (every melee swing sweeps at least 220\u00b0)" else "") else "") + " \u00b7 attack every " + f1(w.cooldown) + "s", K_BODY, 2f))   // v9.40: 220 floor stated
        out.add(CLine("Traits: " + w.book, K_GREY, 2f))
        if (w.enchant.isNotEmpty()) out.add(CLine("Enchant: " + w.enchant, K_BODY, 2f))
        if (w.runeBonus > 0) out.add(CLine("Weapon runes: +" + w.runeBonus + " to hit and damage while wielded.", K_GOOD, 2f))
        for (q in w.reqs) out.add(CLine(GearReqRules.cardLine(q, w.stats), if (w.stats.getOrElse(q.first) { 0 } >= q.second) K_GOOD else K_BAD, 4f))   // v8.54
        if (w.lockReason.isNotEmpty() && !GearReqRules.meets(w.reqs, w.stats)) { /* requirement lines above already say why */ }
        else if (w.lockReason.isNotEmpty()) out.add(CLine("Locked: " + w.lockReason, K_BAD, 4f))
        out.add(CLine("Attacks with", K_HEAD, 14f))
        out.add(CLine(attackStat(t) + ". " + w.statNow, K_BODY, 2f))
        out.add(CLine("Which class should use it", K_HEAD, 14f))
        out.add(CLine("Any class can use any weapon: nothing is locked by class. These are the real bonuses:", K_BODY, 2f))
        val notes = weaponClassNotes(t)
        val mine = notes.filter { it.cls == myCls || (it.cls == "SPELLCASTER" && isCasterClass) }
        for (n in mine) out.add(CLine("\u2605 Your class (" + (myClsLabel ?: classWord(n.cls)) + "): " + n.text, K_GOOD, 6f))
        for (n in notes) if (n !in mine) out.add(CLine((if (n.cls == "SPELLCASTER") "Spellcasters" else classWord(n.cls)) + ": " + n.text, K_BODY, 6f))
        val held = Held(t, false, null, 0)
        val good = ArrayList<Pair<AbRef, Fit>>()
        val weak = ArrayList<Pair<AbRef, Fit>>()
        for (a in abilities) {
            val c = category(a.name, a.spell)
            if (c == C_NONE || c == C_WEAPON_ROLL || c == C_HEAVY_ARMOR) continue
            val ft = fit(a.name, a.spell, held)
            if (ft.level == F_GOOD) good.add(a to ft) else weak.add(a to ft)
        }
        out.add(CLine("Skills this weapon boosts", K_HEAD, 14f))
        if (good.isEmpty()) out.add(CLine("None. No skill or spell gets a bonus from this weapon.", K_GREY, 2f))
        for ((a, ft) in good.sortedByDescending { it.first.mine }) out.add(CLine((if (a.mine) "\u2605 " else "") + a.display + " (" + a.cls + "): " + ft.effect, if (a.mine) K_GOOD else K_BODY, 6f))
        out.add(CLine("Weaker with this weapon", K_HEAD, 14f))
        if (weak.isEmpty()) out.add(CLine("None.", K_GREY, 2f))
        for ((a, ft) in weak.sortedByDescending { it.first.mine }) out.add(CLine((if (a.mine) "\u2605 " else "") + a.display + " (" + a.cls + "): " + ft.effect, if (ft.level == F_BAD) K_BAD else K_WARN, 6f))
        out.add(CLine("Whirlwind, Leap Strike, Execute, Backstab, Sunder Armor and every class strike, arc, leap and shot use whatever weapon you hold: its attack roll and damage count.", K_GREY, 10f))
        return out
    }

    class AInfo(val title: String, val spell: Boolean, val school: String, val clsLine: String, val passive: Boolean, val learned: Boolean, val levelLine: String,
                val equippedLine: String, val costLine: String, val desc: String, val scaleLine: String = "", val nowText: String, val nextText: String, val extra: List<String>, val needsTarget: Boolean)

    fun abilityLines(a: AInfo, name: String, h: Held, ownedWeapons: List<Traits>, ownedShields: List<String>): List<CLine> {
        val out = ArrayList<CLine>()
        out.add(CLine(a.title, K_TITLE))
        out.add(CLine((if (a.spell) "Spell" else "Skill") + (if (a.school.isNotEmpty()) " \u00b7 " + a.school else "") + (if (a.passive) " \u00b7 passive" else " \u00b7 active"), K_META, 4f))
        out.add(CLine(a.clsLine, K_SUB, 2f))
        out.add(CLine(a.levelLine, K_GOLD, 2f))
        if (a.equippedLine.isNotEmpty()) out.add(CLine(a.equippedLine, K_BODY, 2f))
        if (a.costLine.isNotEmpty()) out.add(CLine(a.costLine, K_BODY, 2f))
        if (a.scaleLine.isNotEmpty()) out.add(CLine(a.scaleLine, K_GOLD, 2f))   // v9.41
        out.add(CLine("What it needs", K_HEAD, 14f))
        val ft = fit(name, a.spell, h)
        out.add(CLine(ft.line, if (ft.level == F_BAD) K_BAD else if (ft.level == F_PLAIN) K_WARN else K_GOOD, 2f))
        out.add(CLine(ft.effect, K_BODY, 2f))
        if (a.spell && !a.passive) out.add(focusLine(h))
        val fitting = fitting(name, a.spell, ownedWeapons, h.offShield, h.heaviest)
        if (fitting != null) {
            val shieldCat = ft.category == C_SHIELD
            val ws = if (fitting.size == ownedWeapons.size && ownedWeapons.isNotEmpty()) "all of your weapons" else if (fitting.isEmpty()) "none of your weapons" else fitting.joinToString(", ")
            out.add(CLine("Your weapons that fit: " + ws + (if (shieldCat && ownedShields.isNotEmpty()) ". Or wear a shield you own: " + ownedShields.joinToString(", ") else "") + ".", if (fitting.isEmpty() && !(shieldCat && ownedShields.isNotEmpty())) K_WARN else K_GOOD, 4f))
        }
        if (a.needsTarget) out.add(CLine("Needs a monster in range to cast.", K_GREY, 4f))
        out.add(CLine("What it does", K_HEAD, 14f))
        out.add(CLine(a.desc, K_BODY, 2f))
        if (a.nowText.isNotEmpty()) out.add(CLine("Now: " + a.nowText, K_GOLD, 6f))
        if (a.nextText.isNotEmpty()) out.add(CLine("Next level: " + a.nextText, K_SUB, 4f))
        for (e in a.extra) out.add(CLine(e, K_GREY, 6f))
        return out
    }

    class RInfo(val title: String, val slotLabel: String, val weightWord: String, val price: Int, val owned: Boolean, val equipped: Boolean, val stat: String, val book: String,
                val strReq: Int, val strNow: Int, val lockReason: String, val isShield: Boolean, val focus: Boolean, val weight: Int, val compare: List<String>, val enchant: String,
                val reqs: List<Pair<Int, Int>> = emptyList(), val stats: IntArray = IntArray(6))

    fun armorNotes(weight: Int, isShield: Boolean, focus: Boolean): List<Note> {
        val out = ArrayList<Note>()
        if (focus) { out.add(Note("SPELLCASTER", "Spell focus: raises spell power. It takes the shield's place, so no AC and no block.")); return out }
        if (isShield) {
            out.add(Note("WARRIOR", "Hull Shield Bash, Hull Wall and Star-Iron Bulwark are at full strength with a shield."))
            out.add(Note("MONK", "A shield cancels the no-shield bonus (+" + KitRules.MONK_AC + " AC, +" + KitRules.MONK_ATKSPD_PM / 10 + "% attack speed)."))
            out.add(Note("BERSERKER", "A shield cancels the +" + KitRules.BERSERKER_NOSHIELD_PM / 10 + "% attack speed of an empty off hand (and Dual Wield)."))
            return out
        }
        if (weight == 3) out.add(Note("PALADIN", "Faith in Plate (passive) gives more AC while any piece you wear is heavy."))
        if (weight >= 2) out.add(Note("MONK", "Medium or heavy armor cancels the no-armor bonus (+" + KitRules.MONK_AC + " AC, +" + KitRules.MONK_ATKSPD_PM / 10 + "% attack speed)."))
        else if (weight == 1) out.add(Note("MONK", "Light armor keeps the no-armor bonus (+" + KitRules.MONK_AC + " AC, +" + KitRules.MONK_ATKSPD_PM / 10 + "% attack speed) if you hold no shield."))
        return out
    }

    fun armorLines(r: RInfo, myCls: String?, myClsLabel: String?): List<CLine> {
        val out = ArrayList<CLine>()
        out.add(CLine(r.title, K_TITLE))
        out.add(CLine(r.slotLabel + (if (r.weightWord.isNotEmpty()) " \u00b7 " + r.weightWord else "") + " \u00b7 " + (if (r.equipped) "WORN" else if (r.owned) "OWNED" else r.price.toString() + " coins"), K_META, 4f))
        if (r.stat.isNotEmpty()) out.add(CLine(r.stat, K_GOLD, 2f))
        out.add(CLine(r.book, K_BODY, 2f))
        for (q in r.reqs) out.add(CLine(GearReqRules.cardLine(q, r.stats), if (r.stats.getOrElse(q.first) { 0 } >= q.second) K_GOOD else K_BAD, 6f))   // v8.54
        if (r.lockReason.isNotEmpty() && GearReqRules.meets(r.reqs, r.stats)) out.add(CLine("Locked: " + r.lockReason, K_BAD, 4f))
        if (r.enchant.isNotEmpty()) out.add(CLine("Enchant: " + r.enchant, K_BODY, 4f))
        out.add(CLine("Which class should wear it", K_HEAD, 14f))
        out.add(CLine("Any class can wear any armor. These are the real class effects:", K_BODY, 2f))
        val notes = armorNotes(r.weight, r.isShield, r.focus)
        if (notes.isEmpty()) out.add(CLine("None: no class has a rule about this piece.", K_GREY, 4f))
        for (n in notes) out.add(CLine((if (n.cls == myCls) "\u2605 Your class (" + (myClsLabel ?: classWord(n.cls)) + "): " else if (n.cls == "SPELLCASTER") "Spellcasters: " else classWord(n.cls) + ": ") + n.text, if (n.cls == myCls) K_GOOD else K_BODY, 6f))
        if (r.compare.isNotEmpty()) {
            out.add(CLine("Compared with what you wear", K_HEAD, 14f))
            for (c in r.compare) out.add(CLine(c, K_BODY, 4f))
        }
        return out
    }

    /** A plain card: title, a meta line and body lines (potions, smith, enchant, mastery, scroll bag). */
    fun plainLines(title: String, meta: String, gold: String, body: List<String>, notes: List<Pair<String, Int>> = emptyList()): List<CLine> {
        val out = ArrayList<CLine>()
        out.add(CLine(title, K_TITLE))
        if (meta.isNotEmpty()) out.add(CLine(meta, K_META, 4f))
        if (gold.isNotEmpty()) out.add(CLine(gold, K_GOLD, 2f))
        for (b in body) out.add(CLine(b, K_BODY, 8f))
        for ((t, k) in notes) out.add(CLine(t, k, 8f))
        return out
    }

    // ---------- list rows: one short line plus an arrow ----------
    const val CHEV = " \u203a"
    fun weaponRow(kindLabel: String, ranged: Boolean, style: String, enchPrefix: String, runeBonus: Int): String =
        enchPrefix + kindLabel + " \u00b7 " + (if (ranged) "ranged" else "melee") + " \u00b7 " + style + (if (runeBonus > 0) " \u00b7 RUNE +" + runeBonus else "")
    fun armorRow(slotLabel: String, weightWord: String, reqCompact: String, enchPrefix: String): String =
        enchPrefix + slotLabel + (if (weightWord.isNotEmpty()) " \u00b7 " + weightWord else "") + (if (reqCompact.isNotEmpty()) " \u00b7 " + reqCompact else "")
    fun abilityRow(tag: String, costText: String, shortDesc: String): String =
        listOf(tag, costText, shortDesc).filter { it.isNotEmpty() }.joinToString(" \u00b7 ")
    /** The first sentence of a description, for a one-line row. */
    fun firstSentence(s: String): String {
        val i = s.indexOf(". ")
        return if (i in 8..90) s.substring(0, i + 1) else s
    }


    /** One line for the class picker: what to hold, from the class's own abilities and bonuses. */
    fun classAdvice(clsName: String, clsLabel: String, hasSpells: Boolean, abilities: List<AbRef>): String {
        val mine = abilities.filter { it.cls == clsLabel }
        fun names(cat: Int) = mine.filter { category(it.name, it.spell) == cat }.map { it.display }
        val parts = ArrayList<String>()
        when (clsName) {
            "ROGUE" -> parts.add("any weapon (+" + ROGUE_HIT + " to hit)")
            "RANGER" -> parts.add("a bow or crossbow (+" + KitRules.RANGER_HIT + " to hit)")
        }
        val ranged = names(C_AMMO) + names(C_RANGED_BONUS)
        if (ranged.isNotEmpty()) parts.add("a ranged weapon (" + ranged.joinToString(", ") + ")")
        val light = names(C_LIGHT)
        if (light.isNotEmpty()) parts.add("a Dagger or finesse weapon (" + light.joinToString(", ") + ")")
        val par = names(C_PARRY)
        if (par.isNotEmpty()) parts.add("a Dagger (" + par.joinToString(", ") + ")")
        val sh = names(C_SHIELD)
        if (sh.isNotEmpty()) parts.add("a shield (" + sh.joinToString(", ") + ")")
        val melee = names(C_MELEE)
        if (melee.isNotEmpty()) parts.add("a melee weapon (" + melee.joinToString(", ") + ")")
        val ns = names(C_NO_SHIELD)
        if (ns.isNotEmpty() || clsName == "MONK" || clsName == "BERSERKER") parts.add("an empty off hand" + (if (clsName == "MONK") " and light or no armor" else "") + (if (ns.isNotEmpty()) " (" + ns.joinToString(", ") + ")" else ""))
        val hv = names(C_HEAVY_ARMOR)
        if (hv.isNotEmpty()) parts.add("heavy armor (" + hv.joinToString(", ") + ")")
        if (hasSpells) parts.add("a spell focus (Focus staff, Wand, Orb or Tome)")
        return if (parts.isEmpty()) clsLabel + ": no weapon rules. Any weapon works." else clsLabel + " likes: " + parts.joinToString("; ") + ". Any class can use any weapon."
    }

    /** Short lines the rows use. */
    fun weightWord(weight: Int) = when (weight) { 1 -> "light"; 2 -> "medium"; 3 -> "heavy"; else -> "" }
}
