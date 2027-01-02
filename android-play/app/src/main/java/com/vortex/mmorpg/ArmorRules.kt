package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** v7.56 armor slots. The old body armor is the CHEST slot; HELM, GLOVES,
 *  LEGS, BOOTS and CLOAK are new (appended to the Armor enum, so old
 *  ordinals and saved names never change). SHIELD is the off hand. */
enum class ArmorSlot(val label: String) {
    CHEST("CHEST"), HELM("HELM"), GLOVES("GLOVES"), LEGS("LEGS"), BOOTS("BOOTS"), CLOAK("CLOAK"), SHIELD("SHIELD")
}

/** Pure armor rules (no Android), tested on a PC. Weight: 0 none,
 *  1 light (Leather set), 2 medium (Chain set), 3 heavy (Plate set).
 *
 *  AC: a chest gives its old book AC minus CHEST_AC_CUT (2); a helm and
 *  leggings give +1 each; gloves, boots and cloak give 0 (they have perks).
 *  So a full 6-piece set equals the old chest-only AC, and 5 matching pieces
 *  add +1 more (set bonus). The heaviest body piece sets the Dex share
 *  (light 100%, medium 70%, heavy 40% of the Dex modifier — dexAcBonus in
 *  GameView; dexCap() below is legacy). No chest: 8 + Dex share + Con, plus pieces.
 *
 *  Block (in tenths of a percent, permille): each body piece blocks 1/2/3%
 *  by weight plus 0.4% per gear level; a shield blocks 0.8% per level. A full
 *  +10 heavy set (6 x 7%) and a +10 shield (8%) is exactly 50%, the cap
 *  (60% with Warding). */
object ArmorRules {
    const val CHEST_AC_CUT = 2
    const val PIECE_LV_PM = 4
    const val SHIELD_LV_PM = 8
    const val BLOCK_CAP_PM = 500
    /** Block + Bulwark + Guardian together never cut more than this. */
    const val TOTAL_CUT_CAP_PM = 650
    /** All attack-speed bonuses together (Swift, gloves, Leather set). */
    const val MAX_ATTACK_CUT = 0.35f
    /** All move-speed bonuses together (Fleet, boots, Leather set). */
    const val MAX_MOVE_BONUS = 0.30f
    val BODY_SLOTS = listOf(ArmorSlot.CHEST, ArmorSlot.HELM, ArmorSlot.GLOVES, ArmorSlot.LEGS, ArmorSlot.BOOTS, ArmorSlot.CLOAK)

    fun dexCap(heaviest: Int) = when (heaviest) { 3 -> 0; 2 -> 2; else -> 99 }
    fun chestBase(oldBase: Int) = oldBase - CHEST_AC_CUT
    fun pieceAc(slot: ArmorSlot, weight: Int) = if (weight > 0 && (slot == ArmorSlot.HELM || slot == ArmorSlot.LEGS)) 1 else 0
    fun setName(weight: Int) = when (weight) { 1 -> "Leather"; 2 -> "Chain"; 3 -> "Plate"; else -> "" }

    /** Total AC. chestOldBase null = no chest. */
    fun ac(chestOldBase: Int?, dexMod: Int, conMod: Int, heaviest: Int, piecesAc: Int, setAc: Int, extra: Int): Int {
        val dex = if (heaviest == 0) dexMod else min(dexMod, dexCap(heaviest))
        val base = if (chestOldBase != null) chestBase(chestOldBase) else 8 + conMod
        return base + dex + piecesAc + setAc + extra
    }

    /** v8.36: AC with fractional DEX / CON / extra (the DEX share is already scaled by armor weight by the caller). */
    fun acF(chestOldBase: Int?, dex: Float, con: Float, heaviest: Int, piecesAc: Int, setAc: Int, extra: Float): Float {
        val base = if (chestOldBase != null) chestBase(chestOldBase).toFloat() else 8f + con
        return base + dex + piecesAc + setAc + extra
    }

    // ---- block ----
    // ---- v7.60: levels past +10 (no more block) ----
    /** Each level past +10: +1 max HP per piece. */
    fun overHp(lv: Int) = max(0, min(lv, GearRules.HARD_MAX) - GearRules.MAX_LEVEL)
    /** +1 AC per 4 levels past +10 per piece... */
    const val OVER_AC_EVERY = 4
    /** ...but all pieces together give at most +4. */
    const val OVER_AC_CAP = 4
    fun overAc(lv: Int) = overHp(lv) / OVER_AC_EVERY
    fun totalOverAc(levels: List<Int>) = min(OVER_AC_CAP, levels.sumOf { overAc(it) })
    fun totalOverHp(levels: List<Int>) = levels.sumOf { overHp(it).toLong() }.coerceAtMost(1_000_000L).toInt()

    fun pieceBasePm(weight: Int) = 10 * weight.coerceIn(0, 3)
    fun clampLv(lv: Int) = lv.coerceIn(0, GearRules.MAX_LEVEL)
    /** One piece's block in permille. */
    // v10.22 balance: block grows faster on heavier pieces, so at +10 a
    // light set blocks ~32%, medium ~44%, heavy hits the 50% cap
    // (before, light and heavy were within a few points of each other).
    fun itemBlockPm(weight: Int, lv: Int, shield: Boolean): Int =
        if (shield) SHIELD_LV_PM * clampLv(lv) else if (weight <= 0) 0
        else pieceBasePm(weight) + (2 + weight.coerceIn(1, 3)) * clampLv(lv)
    /** Body pieces (weight, level), shield level, set bonus: capped at 50%. */
    fun blockPm(pieces: List<Pair<Int, Int>>, shieldLv: Int, setPm: Int): Int =
        min(BLOCK_CAP_PM, pieces.sumOf { itemBlockPm(it.first, it.second, false) } + SHIELD_LV_PM * clampLv(shieldLv) + setPm)
    /** A hit after a permille cut; never below 1 (0 stays 0). */
    fun reducePm(dmg: Int, pm: Int): Int {
        if (dmg <= 0 || pm <= 0) return dmg
        return max(1, (dmg * (1000 - min(pm, 900)) / 1000f).roundToInt())
    }
    /** "15%" or "15.4%". */
    fun fmtPm(pm: Int): String = if (pm % 10 == 0) (pm / 10).toString() + "%" else (pm / 10).toString() + "." + (pm % 10) + "%"

    // ---- set bonuses (count = matching body pieces worn, chest included) ----
    fun setAc(weight: Int, count: Int) = when (weight) {
        1 -> if (count >= 5) 1 else 0
        2 -> if (count >= 3) 1 else 0
        3 -> if (count >= 5) 1 else 0
        else -> 0
    }
    fun setBlockPm(weight: Int, count: Int) = when (weight) {
        2 -> if (count >= 5) 20 else 0
        3 -> if (count >= 5) 50 else if (count >= 3) 20 else 0
        else -> 0
    }
    fun setMove(weight: Int, count: Int) = if (weight == 1 && count >= 3) 0.03f else 0f
    fun setAttack(weight: Int, count: Int) = if (weight == 1 && count >= 5) 0.05f else 0f
    fun setHp(weight: Int, count: Int) = if (weight == 2 && count >= 5) 5 else 0
    fun setText(weight: Int, n: Int): String = when (weight) {
        1 -> if (n == 3) "+3% move speed" else "+1 AC, +5% attack speed"
        2 -> if (n == 3) "+1 AC" else "+5 max HP, +2% block"
        3 -> if (n == 3) "+2% block" else "+1 AC, +3% more block"
        else -> ""
    }

    // ---- slot perks (weight 1..3, gear level 0..10) ----
    /** Helm: chance (permille) that a melee hit glances off for half damage. */
    fun helmGlancePm(weight: Int, lv: Int) = if (weight <= 0) 0 else 20 + 20 * weight + 5 * clampLv(lv)
    /** Gloves: attack-speed bonus (fraction). Lighter gloves are quicker. */
    fun glovesHaste(weight: Int, lv: Int) = if (weight <= 0) 0f else (0.05f - 0.01f * weight) + 0.004f * clampLv(lv)
    /** Legs: extra max HP. */
    fun legsHp(weight: Int, lv: Int) = if (weight <= 0) 0 else 1 + weight + clampLv(lv) / 2
    /** Boots: move-speed bonus (fraction). Lighter boots are faster. */
    fun bootsSpeed(weight: Int, lv: Int) = when (weight) { 1 -> 0.03f; 2 -> 0.015f; 3 -> 0.01f; else -> 0f } + (if (weight > 0) 0.0015f * clampLv(lv) else 0f)   // v8.44: ~halved
    /** Cloak: extra max Magic. */
    fun cloakMagic(weight: Int, lv: Int) = if (weight <= 0) 0 else 1 + weight + clampLv(lv) / 2

    /** Weapon cooldown with every attack-speed bonus (capped at 35% faster). */
    fun attackCooldown(cd: Float, cut: Float) = cd * (1f - min(MAX_ATTACK_CUT, max(0f, cut)))
    /** Move-speed multiplier with every bonus (capped at +30%). */
    fun moveMult(bonus: Float) = 1f + min(MAX_MOVE_BONUS, max(0f, bonus))
}
