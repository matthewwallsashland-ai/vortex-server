package com.vortex.mmorpg

import kotlin.math.cos
import kotlin.math.sin

/**
 * v7.97: the spell and skill buttons are CIRCLES again, wrapped tightly around the round
 * ATTACK button (radius 135, bottom-right corner) in two concentric arcs over 90-180 degrees.
 * Split 4 inner + 6 outer, every button radius 44 (the minimum is 44):
 *   inner arc, radius 189 (135 + 10 px gap + 44): 4 buttons at 180, 150, 120 and 90 degrees,
 *     9.8 px apart;
 *   outer arc, radius 312: 6 buttons at 180, 162, 144, 126, 108 and 90 degrees, about 9.6 px apart.
 * The outer buttons are staggered against the inner ones: 162 sits between 180 and 150, 144
 * between 150 and 120, 126 between 120 and 90. The two ends (180 and 90) line up radially,
 * because 6 outer buttons at this size need the whole 90 degree span.
 * Order: spells first, then skills, from bottom-left to top (by angle, inner before outer when
 * two share an angle). Empty slots are faint circles at their fixed positions.
 * Alpha 128, hitboxes = drawn circles. Pure math, so the layout can be tested without Android.
 */
object HudButtonRules {
    const val SIZE_MULT = 1.5f
    const val MIN_SIZE_MULT = 1.25f
    const val ALPHA = 128                 // 50% opacity (about 128 of 255)
    const val OLD_ATTACK_R = 90f
    const val OLD_POWER_R = 32f
    const val OLD_POWER_HIT_R = 32f
    const val OLD_ATTACK_HIT_R = 90f
    const val MAX_POWERS = 10             // v7.96: 5 spells + 5 skills (was 4 + 4 = 8)
    const val EDGE = 24f                  // gap to the right edge and the bottom edge
    const val GAP = 12f                   // minimum gap between neighbouring buttons

    // v7.97 circles
    const val BTN_R = 44f                 // spell / skill button radius
    const val ATTACK_GAP = 10f            // gap between ATTACK's edge and the inner buttons
    const val INNER_COUNT = 4
    const val OUTER_COUNT = 6
    const val INNER_ARC_R = 189f          // 135 + 10 + 44
    const val OUTER_ARC_R = 312f
    const val SLOTS = 10                  // v7.98: 10 generic slots (each a spell, a skill or empty)
    const val ARC_START_DEG = 180f
    const val ARC_END_DEG = 90f

    val buttonR: Float get() = BTN_R
    /** v7.98 border tints (ARGB ints): spells blue, skills orange. */
    val SPELL_BORDER: Int get() = 0xFF8CC8FF.toInt()
    val SKILL_BORDER: Int get() = 0xFFFFA83C.toInt()

    val attackR: Float get() = OLD_ATTACK_R * SIZE_MULT      // 135
    val powerR: Float get() = OLD_POWER_R * SIZE_MULT        // 48 (v7.95 size, kept for older-layout helpers)

    fun attackCenter(w: Float, h: Float): Pair<Float, Float> = (w - EDGE - attackR) to (h - EDGE - attackR)

    class Slot(val ring: Int, val deg: Float, val r: Float)

    /** The 10 fixed slot positions (v7.98): slots 0-3 are the inner arc, 4-9 the outer arc, each from bottom-left up to the top.
     *  ring 0 = inner, 1 = outer. */
    val slots: List<Slot> = listOf(
        Slot(0, 180f, INNER_ARC_R), Slot(0, 150f, INNER_ARC_R), Slot(0, 120f, INNER_ARC_R), Slot(0, 90f, INNER_ARC_R),
        Slot(1, 180f, OUTER_ARC_R), Slot(1, 162f, OUTER_ARC_R), Slot(1, 144f, OUTER_ARC_R), Slot(1, 126f, OUTER_ARC_R), Slot(1, 108f, OUTER_ARC_R), Slot(1, 90f, OUTER_ARC_R)
    )

    /** Centre of slot [index] (0-based; 0-3 inner arc, 4-9 outer arc). */
    fun slotCenter(index: Int, w: Float, h: Float): Pair<Float, Float> {
        val (ax, ay) = attackCenter(w, h)
        val s = slots[index.coerceIn(0, slots.size - 1)]
        val a = s.deg * Math.PI.toFloat() / 180f
        return (ax + s.r * cos(a)) to (ay - s.r * sin(a))
    }

    /** v7.97 order (kept for the before/after preview): spells took 0-4, skills 5-9, interleaving the arcs by angle. */
    val v797Slots: List<Slot> = listOf(
        Slot(0, 180f, INNER_ARC_R), Slot(1, 180f, OUTER_ARC_R), Slot(1, 162f, OUTER_ARC_R), Slot(0, 150f, INNER_ARC_R), Slot(1, 144f, OUTER_ARC_R),
        Slot(1, 126f, OUTER_ARC_R), Slot(0, 120f, INNER_ARC_R), Slot(1, 108f, OUTER_ARC_R), Slot(0, 90f, INNER_ARC_R), Slot(1, 90f, OUTER_ARC_R)
    )
    fun v797SlotCenter(index: Int, w: Float, h: Float): Pair<Float, Float> {
        val (ax, ay) = attackCenter(w, h)
        val s = v797Slots[index.coerceIn(0, v797Slots.size - 1)]
        val a = s.deg * Math.PI.toFloat() / 180f
        return (ax + s.r * cos(a)) to (ay - s.r * sin(a))
    }

    // ---- older layouts, kept for the before/after preview and the size comparison ----
    /** v7.95: vertical columns on the right edge, ATTACK at the bottom. */
    const val V795_TOP_SAFE = 136f
    const val V795_MAX_COLS = 2
    fun attackTop(h: Float): Float = h - EDGE - 2f * attackR
    fun perColumn(h: Float): Int {
        val avail = attackTop(h) - GAP - V795_TOP_SAFE
        val d = 2f * powerR
        if (avail < d) return 1
        return (1 + ((avail - d) / (d + GAP)).toInt()).coerceIn(1, MAX_POWERS)
    }
    fun columns(h: Float, n: Int): Int {
        val per = perColumn(h)
        return if (n <= 0) 0 else (n + per - 1) / per
    }
    fun v795PowerCenter(i: Int, w: Float, h: Float): Pair<Float, Float> {
        val per = perColumn(h)
        val col = i / per
        val row = i % per
        val (ax, _) = attackCenter(w, h)
        val cx = ax - col * (2f * powerR + GAP)
        val cy = attackTop(h) - GAP - powerR - row * (2f * powerR + GAP)
        return cx to cy
    }

    fun oldAttackCenter(w: Float, h: Float): Pair<Float, Float> = (w - 130f) to (h - 130f)
    fun oldPowerCenter(i: Int, w: Float, h: Float): Pair<Float, Float> {
        val d = 64f; val gap = 10f; val cols = 3
        val col = i % cols; val row = i / cols
        return (w - 30f - d / 2f - col * (d + gap)) to (h - 240f - d / 2f - row * (d + gap))
    }
}

/**
 * v7.96: how many spells and skills can sit on the button bar.
 * Was 4 + 4; now 5 + 5. Saves keep their own list (any length up to the limit);
 * a save from before the loadout existed still equips its first four learned
 * spells / skills, so the 5th slot of each starts empty. Nothing about the loadout
 * goes over the network (casts are sent one by one), so protocol 4 is unchanged.
 */
object LoadoutRules {
    // v7.98: ONE combined loadout of 10 slots. Each slot holds a spell, a skill, or nothing.
    // A slot is stored as an Int code: -1 empty, 0.. a spell ordinal, SKILL_BASE + n a skill ordinal.
    const val SLOTS = 10
    const val EMPTY = -1
    const val SKILL_BASE = 1000
    const val OLD_MAX = 5                 // v7.96/7.97 limit per kind (used only to read old saves)
    const val LEGACY_START = 4            // a pre-loadout save equips its first four learned (of each kind)
    const val INNER_SLOTS = 4             // slots 0-3 sit on the inner arc, 4-9 on the outer arc

    fun spell(i: Int): Int = i
    fun skill(i: Int): Int = SKILL_BASE + i
    fun isSkill(code: Int): Boolean = code >= SKILL_BASE
    fun isSpell(code: Int): Boolean = code in 0 until SKILL_BASE
    fun ordinal(code: Int): Int = if (code >= SKILL_BASE) code - SKILL_BASE else code
    fun arcName(slot: Int): String = if (slot < INNER_SLOTS) "inner arc" else "outer arc"

    fun empty(): IntArray = IntArray(SLOTS) { EMPTY }
    fun count(a: IntArray): Int = a.count { it != EMPTY }
    fun slotOf(a: IntArray, code: Int): Int = a.indexOf(code)
    fun firstEmpty(a: IntArray): Int = a.indexOf(EMPTY)
    fun spellCount(a: IntArray): Int = a.count { isSpell(it) }
    fun skillCount(a: IntArray): Int = a.count { isSkill(it) }

    /** Old saves (v7.96/7.97: up to 5 spells and 5 skills, or 4+4 before that): spells first, then skills, packed into slots 0.. (cut at 10). */
    fun migrate(spells: List<Int>, skills: List<Int>): IntArray {
        val a = empty()
        var n = 0
        for (s in spells.distinct().take(OLD_MAX)) { if (n < SLOTS) a[n++] = spell(s) }
        for (s in skills.distinct().take(OLD_MAX)) { if (n < SLOTS) a[n++] = skill(s) }
        return a
    }

    /** Read the v7.98 saved loadout ("-1,5,1003,..."). Null when there is none. Codes that are not [valid], and repeats, become empty. */
    fun parse(s: String?, valid: (Int) -> Boolean): IntArray? {
        if (s == null) return null
        val a = empty()
        val parts = s.split(",")
        for (i in 0 until minOf(SLOTS, parts.size)) {
            val c = parts[i].trim().toIntOrNull() ?: continue
            if (c != EMPTY && valid(c) && c !in a) a[i] = c
        }
        return a
    }

    fun serialize(a: IntArray): String = a.joinToString(",")

    /** Put [code] in the first free slot (no-op if it is already on the bar). False when the bar is full. */
    fun equip(a: IntArray, code: Int): Boolean {
        if (slotOf(a, code) >= 0) return true
        val f = firstEmpty(a)
        if (f < 0) return false
        a[f] = code
        return true
    }

    /**
     * v7.99 picker: tap [slot] for [code].
     *  - the slot already holds [code]: take it off the bar;
     *  - [code] is elsewhere on the bar: the two slots swap (an empty tapped slot just moves it);
     *  - [code] is not on the bar: it goes into [slot]; whatever was there comes off the bar.
     */
    fun chooseSlot(a: IntArray, code: Int, slot: Int) {
        if (slot !in 0 until SLOTS) return
        val old = slotOf(a, code)
        if (old == slot) { a[slot] = EMPTY; return }
        val other = a[slot]
        a[slot] = code
        if (old >= 0) a[old] = other
    }

    /** Put [code] in a chosen [slot], replacing what is there; if it was already elsewhere that slot is cleared (never twice on the bar). */
    fun place(a: IntArray, slot: Int, code: Int) {
        if (slot !in 0 until SLOTS) return
        val old = slotOf(a, code)
        if (old >= 0) a[old] = EMPTY
        a[slot] = code
    }

    fun clearSlot(a: IntArray, slot: Int) { if (slot in 0 until SLOTS) a[slot] = EMPTY }
    fun unequip(a: IntArray, code: Int): Boolean { val i = slotOf(a, code); if (i < 0) return false; a[i] = EMPTY; return true }

    /** Move [code] one slot along ([dir] +1 or -1, wrapping), swapping with whatever is there. */
    fun move(a: IntArray, code: Int, dir: Int): Boolean {
        val i = slotOf(a, code)
        if (i < 0) return false
        val j = ((i + dir) % SLOTS + SLOTS) % SLOTS
        val t = a[j]; a[j] = a[i]; a[i] = t
        return true
    }

    /** The v7.97 style lists, for the old pref keys: spells then skills in slot order, five of each at most. */
    fun oldSpells(a: IntArray): List<Int> = a.filter { isSpell(it) }.take(OLD_MAX)
    fun oldSkills(a: IntArray): List<Int> = a.filter { isSkill(it) }.map { ordinal(it) }.take(OLD_MAX)
}

/** v7.99: the slot picker overlay. The 10 slots are laid out like the HUD ring: 4 inner + 6 outer round buttons
 *  around a centre circle (the HUD's bottom-right corner, mirrored), scaled to fit the screen. */
object SlotPickerRules {
    const val BTN = 44f
    const val CENTER = 135f
    const val OUTER = 312f

    class Layout(val scale: Float, val cx: Float, val cy: Float, val btnR: Float, val centerR: Float, val left: Float, val top: Float, val right: Float, val bottom: Float)

    /** The area the ring takes, in HUD units, from the outer buttons' far edge to the centre circle's far edge. */
    const val EXTENT = OUTER + BTN + CENTER          // 491
    const val RING = OUTER + BTN                     // 356: from the centre to the far edge of the outer buttons

    /** Fit the ring into the box [l,t,r,b]. The centre circle sits at the bottom-right of the ring. */
    fun layout(l: Float, t: Float, r: Float, b: Float): Layout {
        val s = minOf((r - l) / EXTENT, (b - t) / EXTENT).coerceAtLeast(0.2f)
        val w = EXTENT * s
        val x0 = l + ((r - l) - w) / 2f
        val y0 = t + ((b - t) - w) / 2f
        val cx = x0 + RING * s
        val cy = y0 + RING * s
        return Layout(s, cx, cy, BTN * s, CENTER * s, x0, y0, x0 + w, y0 + w)
    }

    fun slotCenter(lay: Layout, slot: Int): Pair<Float, Float> {
        val sl = HudButtonRules.slots[slot.coerceIn(0, HudButtonRules.slots.size - 1)]
        val a = sl.deg * Math.PI.toFloat() / 180f
        return (lay.cx + sl.r * lay.scale * kotlin.math.cos(a)) to (lay.cy - sl.r * lay.scale * kotlin.math.sin(a))
    }

    /** Slot under (x, y), or -1. The touch target is a bit larger than the drawn circle. */
    fun hit(lay: Layout, x: Float, y: Float): Int {
        val rr = lay.btnR * 1.12f
        for (i in 0 until LoadoutRules.SLOTS) {
            val (bx, by) = slotCenter(lay, i)
            val dx = x - bx; val dy = y - by
            if (dx * dx + dy * dy <= rr * rr) return i
        }
        return -1
    }
}
