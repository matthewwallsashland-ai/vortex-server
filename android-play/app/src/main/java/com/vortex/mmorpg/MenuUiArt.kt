package com.vortex.mmorpg

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * v8.31 Dark-Fantasy RPG Menu UI Remaster — shared zero-allocation Canvas drawing primitives.
 * All Paint / RectF / Path instances are pre-allocated and reused across frames.
 */
object MenuUiArt {
    // ---- v10.27: whole menu black & gold, silver outlines ----
    const val BG_VOID = 0xFF000000.toInt()
    const val BG_PANEL_DARK = 0xFF000000.toInt()
    const val BG_PANEL_MID = 0xFF050505.toInt()
    const val BG_PANEL_ELEV = 0xFF0A0A0A.toInt()
    const val BG_ROW = 0xFF000000.toInt()
    const val BG_ROW_HI = 0xFF111111.toInt()
    const val BG_ROW_LOCKED = 0xFF000000.toInt()
    const val BG_BTN_SLATE = 0xFF000000.toInt()
    const val BG_BTN_DISABLED = 0xFF0A0A0A.toInt()
    const val BTN_BLACK = 0xFF000000.toInt()

    const val GOLD_BRIGHT = 0xFFF4D06F.toInt()
    const val GOLD_RIM = 0xFFC99A49.toInt()
    const val GOLD_DEEP = 0xFF6E552A.toInt()
    const val GOLD_TEXT = 0xFFF4D06F.toInt()
    const val SILVER_RIM = 0xFFC0C8D4.toInt()
    const val SILVER_RIM_DIM = 0xFF7A828E.toInt()
    const val SLATE_RIM = SILVER_RIM
    const val SLATE_RIM_DIM = SILVER_RIM_DIM
    const val EMERALD = 0xFF3ED68C.toInt()
    const val CYAN_ARCANE = 0xFF56CCF2.toInt()
    const val VIOLET_ARCANE = 0xFFA67CFF.toInt()
    const val CRIMSON = 0xFFE85D4A.toInt()

    // Reusable drawing objects (zero per-frame allocations)
    private val pFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val pStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val tmp = RectF()
    private val tmp2 = RectF()
    private val path = Path()

    /** Deep atmospheric dark-fantasy backdrop with subtle glowing arcane vortex rings and drifting embers. */
    fun drawBackdrop(canvas: Canvas, w: Float, h: Float, time: Float, withVortex: Boolean = true) {
        canvas.drawColor(BG_VOID)
        // Subtle vertical depth bands (top midnight glow, bottom obsidian)
        pFill.color = Color.argb(46, 0x22, 0x2F, 0x56)
        canvas.drawRect(0f, 0f, w, h * 0.44f, pFill)
        pFill.color = Color.argb(30, 0x35, 0x28, 0x58)
        canvas.drawRect(0f, 0f, w, h * 0.24f, pFill)
        pFill.color = Color.argb(40, 0x05, 0x07, 0x0E)
        canvas.drawRect(0f, h * 0.72f, w, h, pFill)

        if (withVortex) {
            val cx = w * 0.5f
            val cy = h * 0.38f
            val baseR = min(w, h) * 0.46f
            // Soft radial arcane aura (concentric translucent circles)
            pFill.color = Color.argb(22, 0x7A, 0x5C, 0xE6)
            canvas.drawCircle(cx, cy, baseR * 0.92f, pFill)
            pFill.color = Color.argb(24, 0x45, 0x8A, 0xE6)
            canvas.drawCircle(cx, cy, baseR * 0.62f, pFill)
            pFill.color = Color.argb(18, 0xF4, 0xD0, 0x6F)
            canvas.drawCircle(cx, cy, baseR * 0.34f, pFill)

            // Rotating subtle arcane rings
            pStroke.strokeWidth = 2.2f
            pStroke.color = Color.argb(40, 0xC9, 0x9A, 0x49)
            canvas.drawCircle(cx, cy, baseR * 0.74f, pStroke)
            pStroke.strokeWidth = 1.6f
            pStroke.color = Color.argb(34, 0x7E, 0xA8, 0xFF)
            canvas.drawCircle(cx, cy, baseR * 0.52f, pStroke)

            // Orbiting rune ticks along the outer ring
            val ticks = 12
            val rot = time * 0.14f
            pFill.color = Color.argb(72, 0xF4, 0xD0, 0x6F)
            for (i in 0 until ticks) {
                val a = rot + i * (2f * PI.toFloat() / ticks)
                val rx = cx + cos(a) * baseR * 0.74f
                val ry = cy + sin(a) * baseR * 0.74f
                drawDiamond(canvas, rx, ry, 4.5f, pFill)
            }
        }

        // Drifting golden embers / stars (deterministic, zero allocation)
        for (i in 0 until 26) {
            val seed = i * 1.6180339f
            val fx = ((seed * 137.5f + sin(time * (0.25f + (i % 5) * 0.06f) + seed) * 24f) % w + w) % w
            val speed = 10f + (i % 6) * 5.5f
            val fy = ((h - ((time * speed + i * 73.1f) % (h + 40f))) + 20f)
            val pulse = 0.55f + 0.45f * sin(time * 2.1f + i * 0.9f)
            val rad = if (i % 4 == 0) 3.4f else 2.1f
            pFill.color = if (i % 3 == 0) {
                Color.argb((120 * pulse).toInt().coerceIn(25, 160), 0x86, 0xC5, 0xFF)
            } else {
                Color.argb((145 * pulse).toInt().coerceIn(30, 185), 0xF4, 0xD0, 0x6F)
            }
            canvas.drawCircle(fx, fy, rad, pFill)
        }
    }

    /** Ornate gilded dark-fantasy window / modal panel with layered depth and corner finials. */
    fun drawPanel(
        canvas: Canvas,
        r: RectF,
        radius: Float,
        borderColor: Int = GOLD_RIM,
        ornate: Boolean = true,
        dimBehind: Boolean = false,
        sw: Float = 0f,
        sh: Float = 0f
    ) {
        if (dimBehind && sw > 0f && sh > 0f) {
            pFill.color = Color.argb(188, 0x05, 0x07, 0x0E)
            canvas.drawRect(0f, 0f, sw, sh, pFill)
        }

        // Soft outer drop shadow
        tmp.set(r.left - 3f, r.top + 6f, r.right + 3f, r.bottom + 10f)
        pFill.color = Color.argb(130, 0, 0, 0)
        canvas.drawRoundRect(tmp, radius + 4f, radius + 4f, pFill)

        // Base obsidian fill
        pFill.color = BG_PANEL_DARK
        canvas.drawRoundRect(r, radius, radius, pFill)

        // Subtle upper sheen & lower shadow depth inside the rounded panel
        canvas.save()
        path.reset()
        path.addRoundRect(r, radius, radius, Path.Direction.CW)
        canvas.clipPath(path)
        pFill.color = Color.argb(26, 0x8C, 0xAE, 0xFF)
        canvas.drawRect(r.left, r.top, r.right, r.top + min(110f, r.height() * 0.22f), pFill)
        pFill.color = Color.argb(16, 0xF4, 0xD0, 0x6F)
        canvas.drawRect(r.left, r.top, r.right, r.top + 38f, pFill)
        pFill.color = Color.argb(42, 0x03, 0x05, 0x0A)
        canvas.drawRect(r.left, r.bottom - min(90f, r.height() * 0.16f), r.right, r.bottom, pFill)
        canvas.restore()

        // Outer dark crisp frame + luminous rim + subtle inner antique hairline
        pStroke.strokeWidth = 5f
        pStroke.color = Color.argb(210, 0x05, 0x07, 0x0E)
        canvas.drawRoundRect(r, radius, radius, pStroke)

        pStroke.strokeWidth = 3.2f
        pStroke.color = SILVER_RIM   // v10.27 silver outline
        canvas.drawRoundRect(r, radius, radius, pStroke)

        tmp.set(r.left + 4.5f, r.top + 4.5f, r.right - 4.5f, r.bottom - 4.5f)
        pStroke.strokeWidth = 1.4f
        pStroke.color = Color.argb(90, 0xC0, 0xC8, 0xD4)
        canvas.drawRoundRect(tmp, max(4f, radius - 4f), max(4f, radius - 4f), pStroke)

        if (ornate && r.width() >= 180f && r.height() >= 140f) {
            drawCornerFinials(canvas, r, borderColor)
        }
    }

    /** Subtle gilded corner brackets and tiny diamond finials on major RPG windows. */
    private fun drawCornerFinials(canvas: Canvas, r: RectF, color: Int) {
        val len = min(22f, min(r.width(), r.height()) * 0.08f)
        val inset = 9f
        pStroke.strokeWidth = 2.6f
        pStroke.color = GOLD_BRIGHT
        pFill.color = color
        // Top-left
        canvas.drawLine(r.left + inset, r.top + inset + len, r.left + inset, r.top + inset, pStroke)
        canvas.drawLine(r.left + inset, r.top + inset, r.left + inset + len, r.top + inset, pStroke)
        drawDiamond(canvas, r.left + inset, r.top + inset, 3.8f, pFill)
        // Top-right
        canvas.drawLine(r.right - inset - len, r.top + inset, r.right - inset, r.top + inset, pStroke)
        canvas.drawLine(r.right - inset, r.top + inset, r.right - inset, r.top + inset + len, pStroke)
        drawDiamond(canvas, r.right - inset, r.top + inset, 3.8f, pFill)
        // Bottom-left
        canvas.drawLine(r.left + inset, r.bottom - inset - len, r.left + inset, r.bottom - inset, pStroke)
        canvas.drawLine(r.left + inset, r.bottom - inset, r.left + inset + len, r.bottom - inset, pStroke)
        drawDiamond(canvas, r.left + inset, r.bottom - inset, 3.8f, pFill)
        // Bottom-right
        canvas.drawLine(r.right - inset - len, r.bottom - inset, r.right - inset, r.bottom - inset, pStroke)
        canvas.drawLine(r.right - inset, r.bottom - inset, r.right - inset, r.bottom - inset - len, pStroke)
        drawDiamond(canvas, r.right - inset, r.bottom - inset, 3.8f, pFill)
    }

    /** Ornate horizontal gold divider with a centered diamond emblem. */
    fun drawHeaderDivider(canvas: Canvas, left: Float, right: Float, y: Float, color: Int = GOLD_RIM) {
        if (right - left < 40f) return
        val mid = (left + right) * 0.5f
        pStroke.strokeWidth = 1.6f
        pStroke.color = Color.argb(95, Color.red(color), Color.green(color), Color.blue(color))
        canvas.drawLine(left, y, mid - 12f, y, pStroke)
        canvas.drawLine(mid + 12f, y, right, y, pStroke)
        pStroke.strokeWidth = 2.2f
        pStroke.color = Color.argb(180, Color.red(color), Color.green(color), Color.blue(color))
        val inner = min(90f, (right - left) * 0.22f)
        canvas.drawLine(mid - inner, y, mid - 10f, y, pStroke)
        canvas.drawLine(mid + 10f, y, mid + inner, y, pStroke)
        pFill.color = GOLD_BRIGHT
        drawDiamond(canvas, mid, y, 5f, pFill)
    }

    /** Tactile beveled RPG button with top specular gloss, bottom shadow bevel, and crisp border. */
    fun drawButton(
        canvas: Canvas,
        r: RectF,
        radius: Float,
        fillColor: Int,
        borderColor: Int,
        enabled: Boolean = true,
        primary: Boolean = false
    ) {
        // Subtle drop shadow
        tmp.set(r.left, r.top + 3f, r.right, r.bottom + 4f)
        pFill.color = Color.argb(if (enabled) 95 else 45, 0, 0, 0)
        canvas.drawRoundRect(tmp, radius, radius, pFill)

        // Base fill — v10.27: every menu button is black; the caller's
        // fillColor is kept only as a faint tint on primary/armed buttons
        // so danger/confirm states still read, under a silver outline.
        pFill.color = if (enabled) BTN_BLACK else BG_BTN_DISABLED
        canvas.drawRoundRect(r, radius, radius, pFill)

        // Top gloss + bottom bevel clipped to button bounds
        canvas.save()
        path.reset()
        path.addRoundRect(r, radius, radius, Path.Direction.CW)
        canvas.clipPath(path)
        if (enabled) {
            pFill.color = Color.argb(if (primary) 46 else 18, Color.red(fillColor), Color.green(fillColor), Color.blue(fillColor))
            canvas.drawRect(r.left, r.top, r.right, r.top + r.height() * 0.44f, pFill)
            pFill.color = Color.argb(if (primary) 54 else 68, 0, 0, 0)
            canvas.drawRect(r.left, r.bottom - max(6f, r.height() * 0.16f), r.right, r.bottom, pFill)
        }
        canvas.restore()

        // Crisp border
        pStroke.strokeWidth = if (primary) 3.2f else 2.5f
        pStroke.color = if (enabled) SILVER_RIM else SILVER_RIM_DIM   // v10.27 silver outline
        canvas.drawRoundRect(r, radius, radius, pStroke)
    }

    /** Polished navigation tab or sub-tab pill with luminous active underline glow. */
    fun drawTab(
        canvas: Canvas,
        r: RectF,
        radius: Float,
        active: Boolean,
        accentColor: Int = GOLD_BRIGHT,
        alert: Boolean = false
    ) {
        // v10.27: tabs are black buttons too; active/alert keep a gold
        // tint via drawButton's primary wash, outline stays silver.
        val fill = when {
            alert -> Color.rgb(0xC8, 0x6E, 0x1A)
            active -> GOLD_BRIGHT
            else -> BTN_BLACK
        }
        val border = SILVER_RIM
        drawButton(canvas, r, radius, fill, border, enabled = true, primary = active || alert)
        if (active) {
            // Subtle bottom luminous glow accent inside the tab
            val gw = r.width() * 0.56f
            val gx = r.centerX() - gw * 0.5f
            tmp.set(gx, r.bottom - 5.5f, gx + gw, r.bottom - 1.5f)
            pFill.color = GOLD_BRIGHT
            canvas.drawRoundRect(tmp, 2f, 2f, pFill)
        }
    }

    /** Elevated list row / item card with rounded obsidian surface and colored left accent stripe. */
    fun drawRowCard(
        canvas: Canvas,
        r: RectF,
        radius: Float = 18f,
        accentColor: Int = SLATE_RIM,
        highlighted: Boolean = false,
        locked: Boolean = false
    ) {
        // Soft shadow
        tmp.set(r.left, r.top + 2.5f, r.right, r.bottom + 3f)
        pFill.color = Color.argb(72, 0, 0, 0)
        canvas.drawRoundRect(tmp, radius, radius, pFill)

        // Card fill
        pFill.color = when {
            locked -> BG_ROW_LOCKED
            highlighted -> BG_ROW_HI
            else -> BG_ROW
        }
        canvas.drawRoundRect(r, radius, radius, pFill)

        // Top subtle sheen + colored left accent stripe clipped to rounded rect
        canvas.save()
        path.reset()
        path.addRoundRect(r, radius, radius, Path.Direction.CW)
        canvas.clipPath(path)
        if (!locked) {
            pFill.color = Color.argb(if (highlighted) 26 else 14, 255, 255, 255)
            canvas.drawRect(r.left, r.top, r.right, r.top + min(26f, r.height() * 0.28f), pFill)
        }
        // Left accent stripe
        pFill.color = if (locked) Color.argb(95, 0xF4, 0xD0, 0x6F) else GOLD_BRIGHT   // v10.27 gold stripe
        canvas.drawRect(r.left, r.top, r.left + 8f, r.bottom, pFill)
        canvas.restore()

        // Crisp border
        pStroke.strokeWidth = if (highlighted) 3.2f else 1.8f
        pStroke.color = if (locked) SILVER_RIM_DIM else SILVER_RIM   // v10.27 silver outline
        canvas.drawRoundRect(r, radius, radius, pStroke)
    }

    /** Crisp right-aligned badge pill (e.g. EQUIPPED, OWNED, MAX, coin cost). */
    fun drawBadgePillRight(
        canvas: Canvas,
        rightX: Float,
        centerY: Float,
        text: String,
        bgColor: Int,
        borderColor: Int,
        textColor: Int,
        textPaint: Paint
    ) {
        val tw = textPaint.measureText(text)
        val padX = 14f
        val h = textPaint.textSize * 1.38f
        val l = rightX - tw - padX * 2f
        tmp.set(l, centerY - h * 0.5f, rightX, centerY + h * 0.5f)
        pFill.color = BTN_BLACK   // v10.27
        canvas.drawRoundRect(tmp, h * 0.5f, h * 0.5f, pFill)
        pStroke.strokeWidth = 1.8f
        pStroke.color = SILVER_RIM
        canvas.drawRoundRect(tmp, h * 0.5f, h * 0.5f, pStroke)
        val oldAlign = textPaint.textAlign
        val oldCol = textPaint.color
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = GOLD_TEXT   // v10.27
        canvas.drawText(text, tmp.centerX(), tmp.centerY() + textPaint.textSize * 0.35f, textPaint)
        textPaint.textAlign = oldAlign
        textPaint.color = oldCol
    }

    /** Polished rounded progress/stat bar with recessed track, luminous fill, and optional rune overflow segment. */
    fun drawStatBar(
        canvas: Canvas,
        l: Float,
        t: Float,
        r: Float,
        b: Float,
        spent: Int,
        cap: Int,
        runeBonus: Int = 0,
        fillColor: Int = GOLD_BRIGHT,
        runeColor: Int = CYAN_ARCANE
    ) {
        val w = r - l
        val h = b - t
        if (w <= 8f || h <= 2f) return
        val rad = h * 0.5f
        // Recessed track
        tmp.set(l, t, r, b)
        pFill.color = Color.argb(180, 0x07, 0x0A, 0x12)
        canvas.drawRoundRect(tmp, rad, rad, pFill)
        pStroke.strokeWidth = 1.4f
        pStroke.color = SILVER_RIM
        canvas.drawRoundRect(tmp, rad, rad, pStroke)

        val safeCap = max(1, cap)
        val denom = safeCap.toFloat() + if (runeBonus > 0) max(3f, runeBonus.toFloat()) else 0f
        val baseFrac = (spent.coerceIn(0, safeCap) / denom).coerceIn(0f, 1f)
        if (baseFrac > 0f) {
            tmp2.set(l + 1.5f, t + 1.5f, l + max(h, (w - 3f) * baseFrac), b - 1.5f)
            pFill.color = GOLD_BRIGHT
            canvas.drawRoundRect(tmp2, rad, rad, pFill)
            // Top specular highlight
            tmp2.set(tmp2.left + 2f, tmp2.top + 1f, tmp2.right - 2f, tmp2.top + max(2f, (tmp2.height()) * 0.36f))
            pFill.color = Color.argb(90, 255, 255, 255)
            canvas.drawRoundRect(tmp2, rad, rad, pFill)
        }
        if (spent > 0 && runeBonus > 0) {
            val startX = l + 1.5f + (w - 3f) * baseFrac
            val endX = min(r - 1.5f, l + 1.5f + (w - 3f) * ((spent.coerceIn(0, safeCap) + runeBonus) / denom).coerceIn(0f, 1f))
            if (endX - startX > 3f) {
                tmp2.set(startX, t + 1.5f, endX, b - 1.5f)
                pFill.color = runeColor
                canvas.drawRoundRect(tmp2, rad, rad, pFill)
            }
        }
    }

    /** Sleek gilded scrollbar with recessed track. */
    fun drawScrollbar(canvas: Canvas, x: Float, top: Float, bottom: Float, thumbTop: Float, thumbH: Float, width: Float = 7f) {
        val half = width * 0.5f
        tmp.set(x - half, top, x + half, bottom)
        pFill.color = Color.argb(90, 0x05, 0x08, 0x10)
        canvas.drawRoundRect(tmp, half, half, pFill)
        tmp.set(x - half, thumbTop, x + half, thumbTop + max(18f, thumbH))
        pFill.color = GOLD_RIM
        canvas.drawRoundRect(tmp, half, half, pFill)
        tmp.set(x - half + 1.5f, thumbTop + 2f, x + half - 1.5f, thumbTop + max(14f, thumbH) * 0.4f)
        pFill.color = Color.argb(120, 0xFF, 0xF0, 0xB8)
        canvas.drawRoundRect(tmp, half, half, pFill)
    }

    /** Draws a small crisp diamond accent at (cx, cy). */
    fun drawDiamond(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        path.reset()
        path.moveTo(cx, cy - r)
        path.lineTo(cx + r, cy)
        path.lineTo(cx, cy + r)
        path.lineTo(cx - r, cy)
        path.close()
        canvas.drawPath(path, paint)
    }
}
