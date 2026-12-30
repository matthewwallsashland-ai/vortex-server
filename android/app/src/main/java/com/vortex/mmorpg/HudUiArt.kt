package com.vortex.mmorpg

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * v8.33 masterworked in-game HUD art, matching the v8.31 obsidian & antique-gold MenuUiArt look.
 * Draw-only: never changes touch hitboxes or layout logic. All Paint / RectF / Path objects are
 * pre-allocated and reused, so there are no per-frame allocations.
 */
object HudUiArt {
    const val GOLD = 0xFFC99A49.toInt()
    const val GOLD_BRIGHT = 0xFFF4D06F.toInt()
    const val GOLD_DEEP = 0xFF6E552A.toInt()
    const val OBSIDIAN = 0xFF000000.toInt()   // v10.27 black UI
    const val SILVER = 0xFFC0C8D4.toInt()
    const val SILVER_DIM = 0xFF7A828E.toInt()

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rf = RectF()
    private val rf2 = RectF()
    private val path = Path()

    private fun a(col: Int, alpha: Int) = (alpha.coerceIn(0, 255) shl 24) or (col and 0xFFFFFF)
    private fun mix(c1: Int, c2: Int, t: Float): Int {
        val k = t.coerceIn(0f, 1f)
        val r = (Color.red(c1) + (Color.red(c2) - Color.red(c1)) * k).toInt()
        val g = (Color.green(c1) + (Color.green(c2) - Color.green(c1)) * k).toInt()
        val b = (Color.blue(c1) + (Color.blue(c2) - Color.blue(c1)) * k).toInt()
        return Color.rgb(r, g, b)
    }
    private fun diamond(canvas: Canvas, cx: Float, cy: Float, r: Float, p: Paint) {
        path.reset()
        path.moveTo(cx, cy - r); path.lineTo(cx + r, cy); path.lineTo(cx, cy + r); path.lineTo(cx - r, cy); path.close()
        canvas.drawPath(path, p)
    }

    // ------------------------------------------------------------ frames
    /** Ornate obsidian plate with dark outer edge, antique-gold rim, inner hairline and small corner diamonds. */
    fun drawPlate(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, radius: Float, rim: Int = GOLD, bgAlpha: Int = 205) {
        rf.set(l, t + 3f, r, b + 5f)
        fill.color = Color.argb(90, 0, 0, 0)
        canvas.drawRoundRect(rf, radius, radius, fill)
        rf.set(l, t, r, b)
        fill.color = a(OBSIDIAN, bgAlpha)
        canvas.drawRoundRect(rf, radius, radius, fill)
        canvas.save()
        path.reset(); path.addRoundRect(rf, radius, radius, Path.Direction.CW)
        canvas.clipPath(path)
        fill.color = Color.argb(20, 0xF4, 0xD0, 0x6F)
        canvas.drawRect(l, t, r, t + (b - t) * 0.38f, fill)
        canvas.restore()
        stroke.strokeWidth = 4f; stroke.color = Color.argb(200, 0x05, 0x07, 0x0E)
        canvas.drawRoundRect(rf, radius, radius, stroke)
        stroke.strokeWidth = 2.4f; stroke.color = SILVER   // v10.27 silver outline
        canvas.drawRoundRect(rf, radius, radius, stroke)
        rf2.set(l + 3.5f, t + 3.5f, r - 3.5f, b - 3.5f)
        stroke.strokeWidth = 1.2f; stroke.color = a(SILVER, 90)
        canvas.drawRoundRect(rf2, max(2f, radius - 3f), max(2f, radius - 3f), stroke)
        if (r - l > 90f && b - t > 40f) {
            fill.color = GOLD_BRIGHT
            val i = 7f
            diamond(canvas, l + i, t + i, 3f, fill); diamond(canvas, r - i, t + i, 3f, fill)
            diamond(canvas, l + i, b - i, 3f, fill); diamond(canvas, r - i, b - i, 3f, fill)
        }
    }

    /** Ornate bezel drawn around the minimap (outside its bounds), with corner brackets and cardinal ticks. */
    fun drawMinimapFrame(canvas: Canvas, l: Float, t: Float, w: Float, h: Float) {
        val o = 6f
        rf.set(l - o, t - o, l + w + o, t + h + o)
        stroke.strokeWidth = 7f; stroke.color = Color.argb(215, 0x08, 0x0B, 0x14)
        canvas.drawRoundRect(rf, 11f, 11f, stroke)
        stroke.strokeWidth = 2.6f; stroke.color = SILVER
        canvas.drawRoundRect(rf, 11f, 11f, stroke)
        rf2.set(l - 1.5f, t - 1.5f, l + w + 1.5f, t + h + 1.5f)
        stroke.strokeWidth = 1.2f; stroke.color = a(GOLD_DEEP, 220)
        canvas.drawRoundRect(rf2, 6f, 6f, stroke)
        // corner brackets
        val len = 13f
        stroke.strokeWidth = 3f; stroke.color = GOLD_BRIGHT
        val L = l - o; val T = t - o; val R = l + w + o; val B = t + h + o
        canvas.drawLine(L, T + len, L, T + 4f, stroke); canvas.drawLine(L + 4f, T, L + len, T, stroke)
        canvas.drawLine(R - len, T, R - 4f, T, stroke); canvas.drawLine(R, T + 4f, R, T + len, stroke)
        canvas.drawLine(L, B - len, L, B - 4f, stroke); canvas.drawLine(L + 4f, B, L + len, B, stroke)
        canvas.drawLine(R - len, B, R - 4f, B, stroke); canvas.drawLine(R, B - len, R, B - 4f, stroke)
        fill.color = GOLD_BRIGHT
        diamond(canvas, L + 1f, T + 1f, 3.2f, fill); diamond(canvas, R - 1f, T + 1f, 3.2f, fill)
        diamond(canvas, L + 1f, B - 1f, 3.2f, fill); diamond(canvas, R - 1f, B - 1f, 3.2f, fill)
        // cardinal ticks (N top, S bottom, W left, E right)
        stroke.strokeWidth = 2.4f; stroke.color = GOLD_BRIGHT
        val cx = l + w / 2f; val cy = t + h / 2f
        canvas.drawLine(cx, T - 4f, cx, T + 1f, stroke)
        canvas.drawLine(cx, B - 1f, cx, B + 4f, stroke)
        canvas.drawLine(L - 4f, cy, L + 1f, cy, stroke)
        canvas.drawLine(R - 1f, cy, R + 4f, cy, stroke)
        fill.color = Color.rgb(0xFF, 0x5A, 0x4A)
        diamond(canvas, cx, T - 1.5f, 3.4f, fill)   // north marker
    }

    // ------------------------------------------------------------ vitals
    const val BAR_HP = 0
    const val BAR_MAGIC = 1
    const val BAR_POWER = 2
    const val BAR_XP = 3   // v8.50 EXP bar: radiant gold -> violet

    /** Glossy resource bar: recessed obsidian track, two-tone fill with top sheen, gold rim. */
    fun drawResourceBar(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, frac: Float, kind: Int, time: Float) {
        val h = b - t
        val rad = h / 2f
        rf.set(l, t, r, b)
        fill.color = Color.BLACK
        canvas.drawRoundRect(rf, rad, rad, fill)
        val f = frac.coerceIn(0f, 1f)
        if (f > 0f) {
            val end = l + max(h, (r - l) * f)
            val top: Int; val bot: Int
            when (kind) {
                BAR_MAGIC -> { top = Color.rgb(0x5C, 0xC8, 0xFF); bot = Color.rgb(0x1E, 0x4F, 0xC8) }
                BAR_POWER -> { top = Color.rgb(0xFF, 0xD2, 0x5A); bot = Color.rgb(0xD8, 0x6A, 0x12) }
                BAR_XP -> { top = Color.rgb(0xFF, 0xE0, 0x70); bot = Color.rgb(0x9A, 0x4C, 0xE0) }   // v8.50
                else -> {
                    if (f <= 0.33f) { top = Color.rgb(0xFF, 0x6A, 0x5A); bot = Color.rgb(0xA8, 0x14, 0x1C) }
                    else { top = Color.rgb(0xF0, 0x5A, 0x62); bot = Color.rgb(0x8E, 0x12, 0x2A) }
                }
            }
            canvas.save()
            path.reset(); path.addRoundRect(rf, rad, rad, Path.Direction.CW)
            canvas.clipPath(path)
            rf2.set(l, t, end, t + h * 0.52f)
            fill.color = top
            canvas.drawRect(rf2, fill)
            rf2.set(l, t + h * 0.52f, end, b)
            fill.color = bot
            canvas.drawRect(rf2, fill)
            rf2.set(l + 3f, t + 2f, end - 3f, t + h * 0.34f)
            fill.color = Color.argb(95, 255, 255, 255)
            canvas.drawRoundRect(rf2, rad, rad, fill)
            canvas.restore()
        }
        // low HP pulse glow
        if (kind == BAR_HP && f <= 0.33f) {
            val pulse = 0.5f + 0.5f * sin(time * 6f)
            stroke.strokeWidth = 3.5f
            stroke.color = Color.argb((90 + 130 * pulse).toInt(), 0xFF, 0x3A, 0x3A)
            canvas.drawRoundRect(rf, rad, rad, stroke)
        }
        stroke.strokeWidth = 2f; stroke.color = a(SILVER, 220)
        canvas.drawRoundRect(rf, rad, rad, stroke)
    }

    /** Small gold-rimmed obsidian pill (kills badge). */
    fun drawPill(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        val rad = (b - t) / 2f
        rf.set(l, t, r, b)
        fill.color = Color.argb(225, 0, 0, 0)
        canvas.drawRoundRect(rf, rad, rad, fill)
        stroke.strokeWidth = 2f; stroke.color = SILVER
        canvas.drawRoundRect(rf, rad, rad, stroke)
    }

    // ------------------------------------------------------------ controls
    /** Translucent obsidian joystick base with etched arcane ring, gold rim and directional ticks. */
    fun drawJoystickBase(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        fill.color = Color.argb(140, 0, 0, 0)
        canvas.drawCircle(cx, cy, r, fill)
        stroke.strokeWidth = 3f; stroke.color = a(SILVER, 210)
        canvas.drawCircle(cx, cy, r, stroke)
        stroke.strokeWidth = 1.4f; stroke.color = a(GOLD_BRIGHT, 80)
        canvas.drawCircle(cx, cy, r * 0.66f, stroke)
        stroke.strokeWidth = 2.4f; stroke.color = a(GOLD, 170)
        for (i in 0 until 8) {
            val ang = i * PI.toFloat() / 4f
            val inner = if (i % 2 == 0) r - 14f else r - 9f
            canvas.drawLine(cx + cos(ang) * inner, cy + sin(ang) * inner, cx + cos(ang) * (r - 3f), cy + sin(ang) * (r - 3f), stroke)
        }
    }

    /** Glossy thumb orb that lights up with drag strength (0..1). */
    fun drawJoystickThumb(canvas: Canvas, cx: Float, cy: Float, r: Float, strength: Float) {
        val s = strength.coerceIn(0f, 1f)
        fill.color = Color.argb((40 + 50 * s).toInt(), 0xF4, 0xD0, 0x6F)
        canvas.drawCircle(cx, cy, r + 8f + 6f * s, fill)
        fill.color = Color.argb(225, 0, 0, 0)
        canvas.drawCircle(cx, cy, r, fill)
        fill.color = mix(Color.rgb(0xC9, 0x9A, 0x49), Color.rgb(0xFF, 0xE6, 0x96), s).let { a(it, 200) }
        canvas.drawCircle(cx, cy, r * 0.72f, fill)
        fill.color = Color.argb(120, 255, 255, 255)
        canvas.drawCircle(cx - r * 0.26f, cy - r * 0.3f, r * 0.26f, fill)
        stroke.strokeWidth = 2.6f; stroke.color = SILVER
        canvas.drawCircle(cx, cy, r, stroke)
    }

    /** Gold outer rim + inner gloss for a round HUD button (drawn over the existing button, same radius). */
    fun drawRoundRim(canvas: Canvas, cx: Float, cy: Float, r: Float, rim: Int = GOLD, ready: Boolean = true) {
        canvas.save()
        path.reset(); path.addCircle(cx, cy, r - 1f, Path.Direction.CW)
        canvas.clipPath(path)
        fill.color = Color.argb(if (ready) 46 else 22, 255, 255, 255)
        rf2.set(cx - r * 0.78f, cy - r * 0.92f, cx + r * 0.78f, cy - r * 0.18f)
        canvas.drawOval(rf2, fill)
        fill.color = Color.argb(50, 0, 0, 0)
        canvas.drawRect(cx - r, cy + r * 0.55f, cx + r, cy + r, fill)
        canvas.restore()
        stroke.strokeWidth = 2.4f; stroke.color = if (ready) SILVER else a(SILVER_DIM, 160)
        canvas.drawCircle(cx, cy, r - 1.2f, stroke)
    }

    /** Beveled obsidian & gold pill for rectangular HUD buttons (MENU, CHAT, LOBBY). */
    fun drawPillButton(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, base: Int, rim: Int = GOLD) {
        val rad = (b - t) / 2f
        rf.set(l, t + 2.5f, r, b + 3.5f)
        fill.color = Color.argb(90, 0, 0, 0)
        canvas.drawRoundRect(rf, rad, rad, fill)
        rf.set(l, t, r, b)
        fill.color = Color.BLACK   // v10.27 black HUD button
        canvas.drawRoundRect(rf, rad, rad, fill)
        canvas.save()
        path.reset(); path.addRoundRect(rf, rad, rad, Path.Direction.CW)
        canvas.clipPath(path)
        fill.color = Color.argb(36, 0xF4, 0xD0, 0x6F)
        canvas.drawRect(l, t, r, t + (b - t) * 0.45f, fill)
        fill.color = Color.argb(60, 0, 0, 0)
        canvas.drawRect(l, b - (b - t) * 0.18f, r, b, fill)
        canvas.restore()
        stroke.strokeWidth = 2.6f; stroke.color = SILVER
        canvas.drawRoundRect(rf, rad, rad, stroke)
    }

    // ------------------------------------------------------------ banners
    /** Gilded frame for the boss HP bar (drawn around the existing bar). */
    fun drawBossFrame(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        rf.set(l - 8f, t - 8f, r + 8f, b + 8f)
        stroke.strokeWidth = 5f; stroke.color = Color.argb(210, 0x06, 0x05, 0x0C)
        canvas.drawRoundRect(rf, 14f, 14f, stroke)
        stroke.strokeWidth = 2.6f; stroke.color = SILVER
        canvas.drawRoundRect(rf, 14f, 14f, stroke)
        rf2.set(l - 2f, t - 2f, r + 2f, b + 2f)
        stroke.strokeWidth = 1.2f; stroke.color = a(GOLD_BRIGHT, 110)
        canvas.drawRoundRect(rf2, 9f, 9f, stroke)
        fill.color = GOLD_BRIGHT
        val my = (t + b) / 2f
        diamond(canvas, l - 8f, my, 7f, fill); diamond(canvas, r + 8f, my, 7f, fill)
        fill.color = Color.rgb(0xB0, 0x1E, 0x2A)
        diamond(canvas, l - 8f, my, 3.6f, fill); diamond(canvas, r + 8f, my, 3.6f, fill)
    }

    /** Thin gilded outline for top-center banner pills (mode / zone / vote / invasion base). */
    fun drawBannerRim(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        val rad = (b - t) / 2f
        rf.set(l, t, r, b)
        stroke.strokeWidth = 1.8f; stroke.color = a(SILVER, 220)
        canvas.drawRoundRect(rf, rad, rad, stroke)
        fill.color = GOLD_BRIGHT
        val my = (t + b) / 2f
        diamond(canvas, l, my, 3.6f, fill); diamond(canvas, r, my, 3.6f, fill)
    }

    /** Gold rim + gloss for left-side buff pills. */
    fun drawBuffRim(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        val rad = (b - t) / 2f
        rf.set(l, t, r, b)
        canvas.save()
        path.reset(); path.addRoundRect(rf, rad, rad, Path.Direction.CW)
        canvas.clipPath(path)
        fill.color = Color.argb(40, 255, 255, 255)
        canvas.drawRect(l, t, r, t + (b - t) * 0.45f, fill)
        canvas.restore()
        stroke.strokeWidth = 2f; stroke.color = a(SILVER, 230)
        canvas.drawRoundRect(rf, rad, rad, stroke)
    }
}
