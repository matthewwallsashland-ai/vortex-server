package com.vortex.mmorpg

import kotlin.math.max
import kotlin.math.min

/**
 * v7.85: reading runes in the Backpack. The list rows stay compact (icon, name, one short line). Tapping a rune
 * opens a detail panel with the full name, rarity, slot and every effect line, word-wrapped, and scrollable when long.
 * This object holds the pure layout math (wrapping, panel size, scroll limits) so it can be unit tested off the phone.
 * All sizes are in screen pixels; [RuneViewRules.unit] turns a density into a scale.
 */
object RuneViewRules {
    const val REF_DENSITY = 2.5f     // a typical modern phone
    const val MIN_UNIT = 0.62f
    const val MAX_UNIT = 1.7f

    /** Screen-density scale: 1 at density 2.5, proportional otherwise, clamped so tiny and huge densities stay sane. */
    fun unit(density: Float): Float = (density / REF_DENSITY).coerceIn(MIN_UNIT, MAX_UNIT)

    // text sizes in px at unit 1
    const val TITLE_PX = 42f
    const val BODY_PX = 32f
    const val META_PX = 28f
    const val BTN_PX = 30f
    fun titlePx(u: Float) = TITLE_PX * u
    fun bodyPx(u: Float) = BODY_PX * u
    fun metaPx(u: Float) = META_PX * u
    fun btnPx(u: Float) = BTN_PX * u
    fun lineH(px: Float) = px * 1.32f

    /** A rectangle in px. */
    class Box(val l: Float, val t: Float, val r: Float, val b: Float) {
        val w get() = r - l
        val h get() = b - t
        val cx get() = (l + r) / 2f
        val cy get() = (t + b) / 2f
        fun contains(x: Float, y: Float) = x >= l && x <= r && y >= t && y <= b
    }

    /**
     * Word-wrap [text] so every line is at most [maxW] wide, as measured by [measure] (which must measure at the font
     * size being drawn). Breaks at spaces; a single word wider than the line is split between characters. Never returns
     * a line wider than maxW unless one character alone is wider.
     */
    fun wrap(text: String, maxW: Float, measure: (String) -> Float): List<String> {
        val out = ArrayList<String>()
        for (para in text.split('\n')) {
            val words = para.split(' ').filter { it.isNotEmpty() }
            if (words.isEmpty()) { out.add(""); continue }
            var line = ""
            for (word in words) {
                val cand = if (line.isEmpty()) word else "$line $word"
                if (measure(cand) <= maxW) { line = cand; continue }
                if (line.isNotEmpty()) { out.add(line); line = "" }
                if (measure(word) <= maxW) { line = word; continue }
                // a word longer than the line: cut it by characters
                var piece = ""
                for (ch in word) {
                    if (piece.isNotEmpty() && measure(piece + ch) > maxW) { out.add(piece); piece = "" }
                    piece += ch
                }
                line = piece
            }
            if (line.isNotEmpty()) out.add(line)
        }
        return out
    }

    /** The detail panel: centred, large, but never wider or taller than the screen minus a margin. */
    fun panel(sw: Float, sh: Float, u: Float): Box {
        val margin = max(12f, 18f * u)
        val w = min(sw - 2f * margin, max(sw * 0.92f, 0f).let { if (sw > sh) min(sw * 0.80f, 1180f * u) else sw * 0.94f })
        val h = sh - 2f * margin
        val l = (sw - w) / 2f
        return Box(l, margin, l + w, margin + h)
    }

    fun pad(u: Float) = 26f * u

    /** Width available for text inside the panel. */
    fun textWidth(p: Box, u: Float) = p.w - 2f * pad(u)

    /** Height of the button strip at the bottom of the panel (one row, or two on a narrow panel). */
    fun buttonsTwoRows(p: Box, u: Float) = p.w < 760f * u
    fun buttonStripH(p: Box, u: Float, nButtons: Int): Float {
        val bh = 78f * u
        val rows = if (buttonsTwoRows(p, u) && nButtons > 2) 2 else 1
        return rows * bh + (rows - 1) * 12f * u + 2f * pad(u) * 0.8f
    }

    /**
     * The buttons along the bottom: [labels] in order, the last is CLOSE. Returns one Box per label.
     * On a narrow panel the action buttons share the first row and CLOSE takes the second.
     */
    fun buttons(p: Box, u: Float, n: Int): List<Box> {
        // v9.72: 13 map-vote buttons (+CLOSE) need a denser grid to fit the panel
        val bh = if (n >= 11) 56f * u else if (n >= 6) 64f * u else 78f * u
        val gap = 10f * u
        val pd = pad(u)
        val out = ArrayList<Box>()
        val bottom = p.b - pd * 0.8f
        if (n >= 5) {
            // v8.23: multi-row grid for 4-6 action buttons + full-width CLOSE row below
            val m = n - 1
            val cols = if (n >= 11) { if (p.w >= 760f * u) 4 else 3 } else if (p.w >= 760f * u) 3 else 2   // v9.72
            val rows = (m + cols - 1) / cols
            val closeTop = bottom - bh
            for (i in 0 until m) {
                val r = i / cols
                val c = i % cols
                val rowCount = if (r == rows - 1 && m % cols != 0) m % cols else cols
                val bw = (p.w - 2f * pd - gap * (rowCount - 1)) / rowCount
                val rowTop = closeTop - (rows - r) * (bh + gap)
                val x = p.l + pd + c * (bw + gap)
                out.add(Box(x, rowTop, x + bw, rowTop + bh))
            }
            out.add(Box(p.l + pd, closeTop, p.r - pd, bottom))
            return out
        }
        if (buttonsTwoRows(p, u) && n > 2) {
            val m = n - 1
            val bw = (p.w - 2f * pd - gap * (m - 1)) / m
            val top1 = bottom - 2f * bh - gap
            for (i in 0 until m) { val l = p.l + pd + i * (bw + gap); out.add(Box(l, top1, l + bw, top1 + bh)) }
            out.add(Box(p.l + pd, bottom - bh, p.r - pd, bottom))
        } else {
            val bw = (p.w - 2f * pd - gap * (n - 1)) / n
            val top = bottom - bh
            for (i in 0 until n) { val l = p.l + pd + i * (bw + gap); out.add(Box(l, top, l + bw, top + bh)) }
        }
        return out
    }

    /** How far the text can scroll: 0 when it all fits. */
    fun maxScroll(contentH: Float, viewH: Float) = max(0f, contentH - viewH)
    fun clampScroll(s: Float, contentH: Float, viewH: Float) = s.coerceIn(0f, maxScroll(contentH, viewH))

    /** The scroll indicator: (top, height) of the thumb inside a track of [trackH], or null when nothing scrolls. */
    fun thumb(scroll: Float, contentH: Float, viewH: Float, trackH: Float): FloatArray? {
        val ms = maxScroll(contentH, viewH)
        if (ms <= 0f || contentH <= 0f) return null
        val h = max(28f, trackH * viewH / contentH)
        val top = (scroll / ms).coerceIn(0f, 1f) * (trackH - h)
        return floatArrayOf(top, h)
    }

    /** Short text for a list row: the tier, the kind and EQUIPPED, nothing that needs the full description. */
    fun shortLine(tier: String, kind: String, equipped: Boolean, slots: Int, mythic: Boolean): String {
        val sb = StringBuilder()
        sb.append(tier).append(' ').append(kind).append(" rune")
        if (slots > 1) sb.append(" · ").append(slots).append(" bonuses")
        if (mythic) sb.append(" · Mythic power")
        if (equipped) sb.append(" · EQUIPPED")
        return sb.toString()
    }
}
