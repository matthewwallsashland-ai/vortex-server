package com.vortex.mmorpg

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * v8.19: High-craft dark-fantasy Android Canvas art for all 6 Dark Forest Boss Landmarks
 * and the Ancient World Tree Shrine centerpiece.
 * Reuses Paint/Path/RectF objects (zero heavy per-frame allocations) and preserves exact
 * TILE = 60f collision & Y-sorted occlusion parity.
 */
object DarkForestLandmarkArt {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rf = RectF()

    private fun rgb(r: Int, g: Int, b: Int, a: Int = 255) =
        (a.coerceIn(0, 255) shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)

    private fun al(c: Int, a: Int) = (a.coerceIn(0, 255) shl 24) or (c and 0xFFFFFF)

    private fun shade(c: Int, f: Float): Int {
        val r = (((c shr 16) and 255) * f).toInt().coerceIn(0, 255)
        val g = (((c shr 8) and 255) * f).toInt().coerceIn(0, 255)
        val b = ((c and 255) * f).toInt().coerceIn(0, 255)
        return (c and (255 shl 24)) or (r shl 16) or (g shl 8) or b
    }

    private fun flick(t: Float, i: Int): Float =
        0.78f + 0.14f * sin(t * 8.7f + i * 2.1f) + 0.08f * sin(t * 21.3f + i * 4.7f)

    private fun hsh(a: Int, b: Int = 0): Int {
        var h = (a * 73856093) xor (b * 19349663)
        h = h * 1664525 + 1013904223
        return h xor (h ushr 15)
    }

    private fun rnd(a: Int, b: Int = 0): Float = ((hsh(a, b) ushr 6) and 0xFFFF) / 65535f

    private fun glow(canvas: Canvas, x: Float, y: Float, r: Float, col: Int, alpha: Int, steps: Int = 4) {
        p.style = Paint.Style.FILL
        for (i in 0 until steps) {
            p.color = al(col, alpha / steps)
            canvas.drawCircle(x, y, r * (steps - i) / steps, p)
        }
    }

    private fun poly(canvas: Canvas, pts: FloatArray, col: Int) {
        p.style = Paint.Style.FILL
        p.color = col
        path.reset()
        path.moveTo(pts[0], pts[1])
        var i = 2
        while (i < pts.size) {
            path.lineTo(pts[i], pts[i + 1])
            i += 2
        }
        path.close()
        canvas.drawPath(path, p)
    }

    private fun polyStroke(canvas: Canvas, pts: FloatArray, col: Int, w: Float) {
        p.style = Paint.Style.STROKE
        p.strokeWidth = w
        p.strokeJoin = Paint.Join.ROUND
        p.color = col
        path.reset()
        path.moveTo(pts[0], pts[1])
        var i = 2
        while (i < pts.size) {
            path.lineTo(pts[i], pts[i + 1])
            i += 2
        }
        path.close()
        canvas.drawPath(path, p)
        p.style = Paint.Style.FILL
    }

    /** 3D beveled stone slab (lit top face, darkened right face, crisp mortar edge). */
    private fun slab(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, d: Float, col: Int) {
        p.style = Paint.Style.FILL
        p.color = col
        canvas.drawRect(l, t, r, b, p)
        poly(canvas, floatArrayOf(l, t, l + d * 0.45f, t - d * 0.52f, r + d * 0.45f, t - d * 0.52f, r, t), shade(col, 1.24f))
        poly(canvas, floatArrayOf(r, t, r + d * 0.45f, t - d * 0.52f, r + d * 0.45f, b - d * 0.52f, r, b), shade(col, 0.66f))
        p.style = Paint.Style.STROKE; p.strokeWidth = 1.4f; p.color = shade(col, 0.52f)
        canvas.drawLine(l, t, r, t, p)
        canvas.drawLine(r, t, r, b, p)
        p.style = Paint.Style.FILL
    }

    /** Staggered stone masonry mortar joints. */
    private fun joints(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, rowH: Float, col: Int, seed: Int) {
        p.style = Paint.Style.STROKE; p.strokeWidth = 1.25f; p.color = shade(col, 0.56f)
        var y = t + rowH; var row = 0
        while (y < b - 2f) {
            canvas.drawLine(l + 1f, y, r - 1f, y, p)
            var x = l + 8f + rnd(seed, row) * 14f
            while (x < r - 5f) {
                canvas.drawLine(x, y - rowH, x, y, p)
                x += 16f + rnd(seed + 7, row * 13 + x.toInt()) * 14f
            }
            y += rowH; row++
        }
        p.style = Paint.Style.FILL
    }

    private fun mossDrape(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, seed: Int) {
        p.style = Paint.Style.FILL
        val n = max(3, (w / 10f).toInt())
        for (i in 0 until n) {
            val fx = x + (i + 0.5f) * (w / n)
            val fh = h * (0.55f + 0.45f * rnd(seed, i))
            p.color = if (i % 2 == 0) rgb(0x22, 0x4E, 0x2A) else rgb(0x2E, 0x62, 0x34)
            rf.set(fx - 7f, y - 3f, fx + 7f, y + fh)
            canvas.drawRoundRect(rf, 6f, 6f, p)
            p.color = rgb(0x40, 0x7A, 0x40)
            canvas.drawCircle(fx - 1.5f, y + 2f, 4f, p)
        }
    }

    private fun flame(canvas: Canvas, x: Float, y: Float, s: Float, outerCol: Int, innerCol: Int, t: Float, i: Int) {
        val f = flick(t, i)
        val sw = sin(t * 7.5f + i * 1.9f) * 2.2f * s
        glow(canvas, x, y - 4f * s, 26f * s * f, outerCol, 72, 4)
        poly(canvas, floatArrayOf(x - 7f * s, y + 2f, x + sw, y - 20f * s * f, x + 7f * s, y + 2f), outerCol)
        poly(canvas, floatArrayOf(x - 4f * s, y + 1f, x + sw * 0.6f, y - 13f * s * f, x + 4f * s, y + 1f), innerCol)
        p.color = Color.WHITE
        canvas.drawCircle(x, y - 3f * s, 2.5f * s, p)
    }

    private fun steppingStones(canvas: Canvas, x: Float, y: Float, count: Int, col: Int, seed: Int) {
        for (i in 0 until count) {
            val sx = x + (rnd(seed, i) - 0.5f) * 44f
            val sy = y + i * 24f
            val rw = 14f + rnd(seed + 3, i) * 10f
            val rh = 8f + rnd(seed + 9, i) * 5f
            p.color = rgb(0, 0, 0, 65)
            rf.set(sx - rw, sy - rh + 3f, sx + rw, sy + rh + 3f); canvas.drawOval(rf, p)
            p.color = col
            rf.set(sx - rw, sy - rh, sx + rw, sy + rh); canvas.drawOval(rf, p)
            p.color = shade(col, 1.2f)
            rf.set(sx - rw * 0.7f, sy - rh * 0.75f, sx + rw * 0.35f, sy - rh * 0.1f); canvas.drawOval(rf, p)
        }
    }

    private fun drawOctagon(canvas: Canvas, cx: Float, cy: Float, r: Float, col: Int) {
        p.style = Paint.Style.FILL
        p.color = col
        path.reset()
        for (i in 0 until 8) {
            val a = i * 0.785398f + 0.392699f
            val px = cx + cos(a) * r; val py = cy + sin(a) * r
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, p)
    }

    // ======================================================================================================
    // GROUND LAYER (walkable bases, cast shadows, ritual pools, stepping stones — drawn beneath entities)
    // ======================================================================================================
    fun drawGround(canvas: Canvas, lm: DarkForestMap.Landmark, time: Float) {
        val x = lm.cx; val y = lm.cy
        val pulse = 0.72f + 0.28f * sin(time * 2.4f + lm.id * 1.1f)
        p.shader = null

        when (lm.id) {
            DarkForestMap.LM_WORLD_TREE -> worldTreeGround(canvas, x, y, time, pulse)
            DarkForestMap.LM_CAVERN -> cavernGround(canvas, x, y, time, pulse)
            DarkForestMap.LM_CRAG -> cragGround(canvas, x, y, time, pulse)
            DarkForestMap.LM_BRAMBLE -> brambleGround(canvas, x, y, time, pulse)
            DarkForestMap.LM_MIRE -> mireGround(canvas, x, y, time, pulse)
            DarkForestMap.LM_KEEP -> keepGround(canvas, x, y, time, pulse)
            DarkForestMap.LM_MUSHROOM -> mushroomGround(canvas, x, y, time, pulse)
        }
    }

    // ======================================================================================================
    // UPPER LAYER (towering structures, Y-sorted with monsters & heroes)
    // ======================================================================================================
    fun drawUpper(canvas: Canvas, lm: DarkForestMap.Landmark, time: Float) {
        val x = lm.cx; val y = lm.cy
        val pulse = 0.74f + 0.26f * sin(time * 2.6f + lm.id * 1.3f)
        p.shader = null

        when (lm.id) {
            DarkForestMap.LM_WORLD_TREE -> worldTreeUpper(canvas, x, y, time, pulse)
            DarkForestMap.LM_CAVERN -> cavernUpper(canvas, x, y, time, pulse)
            DarkForestMap.LM_CRAG -> cragUpper(canvas, x, y, time, pulse)
            DarkForestMap.LM_BRAMBLE -> brambleUpper(canvas, x, y, time, pulse)
            DarkForestMap.LM_MIRE -> mireUpper(canvas, x, y, time, pulse)
            DarkForestMap.LM_KEEP -> keepUpper(canvas, x, y, time, pulse)
            DarkForestMap.LM_MUSHROOM -> mushroomUpper(canvas, x, y, time, pulse)
        }
    }

    // ---- 0. ANCIENT WORLD TREE SHRINE (Centerpiece) ------------------------------------------------------
    private fun worldTreeGround(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        // Soft ambient drop shadow & emerald sanctuary aura
        p.style = Paint.Style.FILL
        p.color = rgb(0, 0, 0, 105); canvas.drawCircle(x, y + 12f, 184f, p)
        glow(canvas, x, y, 198f, rgb(0x44, 0xEE, 0xBB), (42 * pulse).toInt(), 4)

        // 3-tier beveled octagonal stone dais (100% walkable!)
        drawOctagon(canvas, x, y + 6f, 174f, rgb(0x28, 0x32, 0x30))
        drawOctagon(canvas, x, y, 170f, rgb(0x46, 0x52, 0x4E))
        drawOctagon(canvas, x, y, 154f, rgb(0x56, 0x64, 0x5E))
        drawOctagon(canvas, x, y, 132f, rgb(0x36, 0x44, 0x40))
        drawOctagon(canvas, x, y, 104f, rgb(0x2A, 0x38, 0x34))

        // Crisp octagonal stone bevel lines & radial slab seams
        p.style = Paint.Style.STROKE; p.strokeWidth = 2f; p.color = rgb(0x78, 0x8A, 0x82, 160)
        path.reset()
        for (i in 0 until 8) {
            val a = i * 0.785398f + 0.392699f
            val px = x + cos(a) * 154f; val py = y + sin(a) * 154f
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close(); canvas.drawPath(path, p)

        // 4 cardinal 3-step stone staircases with side cheeks
        p.style = Paint.Style.FILL
        val stairBase = rgb(0x58, 0x64, 0x5E)
        for (step in 0..2) {
            val c = shade(stairBase, 1.08f - step * 0.1f)
            val off = 148f + step * 11f
            p.color = c
            canvas.drawRect(x - 34f, y - off - 10f, x + 34f, y - off, p)   // North
            canvas.drawRect(x - 34f, y + off, x + 34f, y + off + 10f, p)   // South
            canvas.drawRect(x - off - 10f, y - 34f, x - off, y + 34f, p)   // West
            canvas.drawRect(x + off, y - 34f, x + off + 10f, y + 34f, p)   // East
        }

        // Inlaid glowing golden-emerald rune circles & radial sap channels
        p.style = Paint.Style.STROKE; p.strokeWidth = 4f
        p.color = al(rgb(0x55, 0xFF, 0xCC), (175 * pulse).toInt())
        canvas.drawCircle(x, y, 138f, p)
        p.strokeWidth = 2.8f
        p.color = al(rgb(0xFF, 0xDD, 0x66), (195 * pulse).toInt())
        canvas.drawCircle(x, y, 108f, p)
        p.strokeWidth = 2f
        for (k in 0 until 8) {
            val a = k * 0.785398f
            p.color = al(rgb(0x66, 0xFF, 0xDD), (145 * pulse).toInt())
            canvas.drawLine(x + cos(a) * 56f, y + sin(a) * 56f, x + cos(a) * 138f, y + sin(a) * 138f, p)
            p.style = Paint.Style.FILL
            p.color = al(rgb(0xFF, 0xEE, 0x88), (200 * pulse).toInt())
            canvas.drawCircle(x + cos(a) * 123f, y + sin(a) * 123f, 4f, p)
            p.style = Paint.Style.STROKE
        }

        // 4 corner carved stone lanterns/braziers casting warm cyan-gold light pools
        p.style = Paint.Style.FILL
        for (k in 0 until 4) {
            val a = k * 1.5708f + 0.7854f
            val bx = x + cos(a) * 138f; val by = y + sin(a) * 138f
            p.color = rgb(0, 0, 0, 80); canvas.drawCircle(bx, by + 5f, 16f, p)
            p.color = rgb(0x36, 0x42, 0x3E); canvas.drawCircle(bx, by, 14f, p)
            p.color = rgb(0x52, 0x62, 0x5C); canvas.drawCircle(bx - 2f, by - 2f, 9f, p)
            flame(canvas, bx, by - 4f, 0.95f, rgb(0x55, 0xFF, 0xCC), rgb(0xFF, 0xEE, 0x77), t, k)
        }
    }

    private fun worldTreeUpper(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        // 8 massive gnarled surface roots gripping the octagonal stone dais
        p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND
        for (k in 0 until 8) {
            val a = k * 0.7854f + 0.18f
            val rx1 = x + cos(a) * 28f; val ry1 = y + sin(a) * 20f
            val rx2 = x + cos(a) * 96f; val ry2 = y + sin(a) * 78f
            p.strokeWidth = 17f; p.color = rgb(0x2B, 0x1C, 0x10); canvas.drawLine(rx1, ry1 + 3f, rx2, ry2 + 3f, p)
            p.strokeWidth = 12f; p.color = rgb(0x4E, 0x36, 0x22); canvas.drawLine(rx1, ry1, rx2, ry2, p)
            p.strokeWidth = 3.5f; p.color = rgb(0x6E, 0x4E, 0x32); canvas.drawLine(rx1 - 2f, ry1 - 2f, rx2 * 0.75f + rx1 * 0.25f, ry2 * 0.75f + ry1 * 0.25f - 2f, p)
        }

        // Sculpted tapered ancient heartwood trunk (left rim highlight, dark right shadow, carved bark grooves)
        p.style = Paint.Style.FILL
        poly(canvas, floatArrayOf(x - 58f, y + 26f, x - 44f, y - 55f, x - 52f, y - 134f, x + 52f, y - 134f, x + 44f, y - 55f, x + 58f, y + 26f), rgb(0x4A, 0x33, 0x20))
        poly(canvas, floatArrayOf(x + 10f, y + 26f, x + 16f, y - 55f, x + 18f, y - 134f, x + 52f, y - 134f, x + 44f, y - 55f, x + 58f, y + 26f), rgb(0x32, 0x21, 0x14))
        poly(canvas, floatArrayOf(x - 58f, y + 26f, x - 44f, y - 55f, x - 52f, y - 134f, x - 34f, y - 134f, x - 30f, y - 55f, x - 38f, y + 26f), rgb(0x64, 0x48, 0x2E))

        // Bark grooves & glowing cyan-gold sap veins weaving up into the heart alcove
        p.style = Paint.Style.STROKE; p.strokeWidth = 2.4f; p.color = rgb(0x26, 0x18, 0x0E)
        for (ox in listOf(-28f, -14f, 14f, 28f)) canvas.drawLine(x + ox * 1.1f, y + 22f, x + ox * 0.85f, y - 120f, p)
        p.strokeWidth = 3.8f; p.color = al(rgb(0x55, 0xFF, 0xDD), (200 * pulse).toInt())
        canvas.drawLine(x - 18f, y + 22f, x - 8f, y - 56f, p)
        canvas.drawLine(x + 18f, y + 22f, x + 8f, y - 56f, p)
        p.color = al(rgb(0xFF, 0xDD, 0x66), (210 * pulse).toInt())
        canvas.drawLine(x, y + 24f, x, y - 58f, p)

        // Recessed dark heartwood alcove framing the crystal heart-orb
        p.style = Paint.Style.FILL; p.color = rgb(0x16, 0x1E, 0x1C)
        rf.set(x - 26f, y - 98f, x + 26f, y - 34f); canvas.drawOval(rf, p)

        // 5-tiered 3D-shaded emerald-and-teal starlit canopy boughs
        val sw = sin(t * 1.0f) * 3.2f
        p.color = rgb(0x0E, 0x2C, 0x20)
        canvas.drawCircle(x - 84f + sw, y - 128f, 66f, p); canvas.drawCircle(x + 84f + sw, y - 128f, 66f, p)
        canvas.drawCircle(x + sw, y - 172f, 88f, p)
        p.color = rgb(0x18, 0x4C, 0x36)
        canvas.drawCircle(x - 74f + sw, y - 142f, 58f, p); canvas.drawCircle(x + 74f + sw, y - 142f, 58f, p)
        canvas.drawCircle(x + sw, y - 186f, 78f, p)
        p.color = rgb(0x26, 0x6E, 0x4E)
        canvas.drawCircle(x - 44f + sw, y - 166f, 48f, p); canvas.drawCircle(x + 44f + sw, y - 166f, 48f, p)
        canvas.drawCircle(x - 8f + sw, y - 204f, 58f, p)
        p.color = rgb(0x3A, 0x94, 0x68)
        canvas.drawCircle(x - 16f + sw, y - 216f, 34f, p)
        mossDrape(canvas, x - 92f + sw, y - 106f, 44f, 26f, 11)
        mossDrape(canvas, x + 48f + sw, y - 106f, 44f, 26f, 17)

        // Starlit canopy sparkles & drifting golden petals
        for (k in 0 until 14) {
            val a = k * 0.4488f + t * 0.28f
            val sx = x + cos(a) * (36f + (k % 3) * 34f)
            val sy = y - 174f + sin(a * 1.4f) * 44f
            p.color = al(if (k % 2 == 0) rgb(0xAA, 0xFF, 0xEE) else rgb(0xFF, 0xEE, 0x88), (195 * pulse).toInt())
            canvas.drawCircle(sx, sy, if (k % 3 == 0) 4f else 2.8f, p)
        }

        // Radiant faceted crystal heart-orb with 2 counter-rotating rune rings
        val oy = y - 66f + sin(t * 2.5f) * 5.5f
        glow(canvas, x, oy, 42f, rgb(0x55, 0xFF, 0xEE), (110 * pulse).toInt(), 4)
        canvas.save(); canvas.translate(x, oy); canvas.rotate(t * 36f)
        p.style = Paint.Style.STROKE; p.strokeWidth = 2.6f; p.color = al(rgb(0xFF, 0xEE, 0x77), 210)
        rf.set(-30f, -11f, 30f, 11f); canvas.drawOval(rf, p)
        canvas.restore()
        canvas.save(); canvas.translate(x, oy); canvas.rotate(-t * 28f + 60f)
        p.style = Paint.Style.STROKE; p.strokeWidth = 2.2f; p.color = al(rgb(0x66, 0xFF, 0xEE), 195)
        rf.set(-24f, -9f, 24f, 9f); canvas.drawOval(rf, p)
        canvas.restore()
        // Faceted diamond crystal
        poly(canvas, floatArrayOf(x, oy - 19f, x + 13f, oy, x, oy + 19f, x - 13f, oy), rgb(0x55, 0xEE, 0xDD))
        poly(canvas, floatArrayOf(x, oy - 19f, x + 13f, oy, x, oy + 3f), rgb(0xAA, 0xFF, 0xF5))
        poly(canvas, floatArrayOf(x, oy - 19f, x - 13f, oy, x, oy + 3f), rgb(0x36, 0xB8, 0xB0))
        p.color = Color.WHITE; canvas.drawCircle(x - 3f, oy - 6f, 4f, p)
    }

    // ---- 1. WEBBED SPIDER CAVERN (Spider Hollow -> Broodmother) ------------------------------------------
    private fun cavernGround(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        p.style = Paint.Style.FILL
        p.color = rgb(0, 0, 0, 95); rf.set(x - 135f, y - 30f, x + 135f, y + 88f); canvas.drawOval(rf, p)
        // Worn dirt entrance & scattered bone fragments
        p.color = rgb(0x28, 0x22, 0x26); rf.set(x - 86f, y + 8f, x + 86f, y + 98f); canvas.drawOval(rf, p)
        steppingStones(canvas, x, y + 66f, 3, rgb(0x46, 0x42, 0x4C), 31)
        p.style = Paint.Style.STROKE; p.strokeWidth = 3f; p.strokeCap = Paint.Cap.ROUND; p.color = rgb(0xD8, 0xD2, 0xBE)
        canvas.drawLine(x - 58f, y + 58f, x - 42f, y + 66f, p)
        canvas.drawLine(x + 48f, y + 54f, x + 64f, y + 60f, p)
        canvas.drawLine(x - 18f, y + 76f, x - 4f, y + 80f, p)
        // Layered moonlight-glinting radial & concentric cobweb carpet
        p.strokeWidth = 1.6f; p.color = rgb(0xCC, 0xDD, 0xE6, 115)
        for (rad in listOf(52f, 88f, 124f, 156f)) {
            rf.set(x - rad, y + 28f - rad * 0.58f, x + rad, y + 28f + rad * 0.58f)
            canvas.drawOval(rf, p)
        }
        for (k in 0 until 10) {
            val a = k * 0.6283f
            canvas.drawLine(x, y + 28f, x + cos(a) * 160f, y + 28f + sin(a) * 92f, p)
        }
        glow(canvas, x - 14f, y + 36f, 44f, rgb(0x44, 0xFF, 0x88), (50 * pulse).toInt(), 3)
        p.style = Paint.Style.FILL
    }

    private fun cavernUpper(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        val slate = rgb(0x36, 0x30, 0x42)
        // Sculpted jagged multi-strata dark-slate cliffside
        poly(canvas, floatArrayOf(x - 122f, y + 36f, x - 108f, y - 54f, x - 62f, y - 108f, x + 4f, y - 128f, x + 68f, y - 104f, x + 112f, y - 48f, x + 124f, y + 36f), shade(slate, 0.72f))
        poly(canvas, floatArrayOf(x - 110f, y + 34f, x - 96f, y - 46f, x - 48f, y - 98f, x + 10f, y - 114f, x + 64f, y - 88f, x + 98f, y - 36f, x + 108f, y + 34f), slate)
        // Moonlit top-left cliff facets
        poly(canvas, floatArrayOf(x - 96f, y - 46f, x - 48f, y - 98f, x + 10f, y - 114f, x - 8f, y - 78f, x - 54f, y - 66f), shade(slate, 1.32f))
        poly(canvas, floatArrayOf(x - 108f, y - 54f, x - 62f, y - 108f, x - 50f, y - 86f, x - 88f, y - 36f), shade(slate, 1.2f))
        // Strata cracks & mossy overhangs
        p.style = Paint.Style.STROKE; p.strokeWidth = 2f; p.color = rgb(0x18, 0x14, 0x20)
        canvas.drawLine(x - 74f, y - 70f, x - 44f, y - 42f, p)
        canvas.drawLine(x + 34f, y - 92f, x + 66f, y - 52f, p)
        mossDrape(canvas, x - 78f, y - 94f, 48f, 22f, 21)
        mossDrape(canvas, x + 28f, y - 88f, 46f, 20f, 29)

        // Deep recessed pitch-black cave tunnel with 3 interior depth rings
        p.style = Paint.Style.FILL
        p.color = rgb(0x1A, 0x14, 0x24); rf.set(x - 62f, y - 64f, x + 62f, y + 40f); canvas.drawRoundRect(rf, 44f, 44f, p)
        p.color = rgb(0x0E, 0x0A, 0x16); rf.set(x - 52f, y - 54f, x + 52f, y + 38f); canvas.drawRoundRect(rf, 38f, 38f, p)
        p.color = rgb(0x05, 0x03, 0x09); rf.set(x - 40f, y - 42f, x + 40f, y + 36f); canvas.drawRoundRect(rf, 30f, 30f, p)

        // 3 pairs of eerie glowing emerald spider eyes peering & blinking asynchronously inside the cave
        val eyePairs = listOf(Triple(-16f, -18f, 0f), Triple(18f, -10f, 2.3f), Triple(2f, -30f, 4.7f))
        for ((ex, ey, ph) in eyePairs) {
            val blink = sin(t * 1.4f + ph)
            if (blink > -0.78f) {
                glow(canvas, x + ex, y + ey, 11f, rgb(0x44, 0xFF, 0x88), 75, 2)
                p.color = rgb(0x66, 0xFF, 0x99)
                canvas.drawCircle(x + ex - 4f, y + ey, 2.6f, p)
                canvas.drawCircle(x + ex + 4f, y + ey, 2.6f, p)
            }
        }

        // Catenary silk cobwebs stretched across the cave arch + swaying hanging cocoons
        p.style = Paint.Style.STROKE; p.strokeWidth = 1.6f; p.color = rgb(0xDC, 0xEE, 0xF0, 160)
        canvas.drawLine(x - 56f, y - 42f, x + 56f, y - 34f, p)
        canvas.drawLine(x - 48f, y - 54f, x + 36f, y - 10f, p)
        canvas.drawLine(x + 48f, y - 50f, x - 34f, y - 12f, p)
        p.style = Paint.Style.FILL
        val sw = sin(t * 1.8f) * 3f
        for ((cx, cy, rh) in listOf(Triple(-32f, -34f, 16f), Triple(34f, -30f, 14f))) {
            p.color = rgb(0xCE, 0xDC, 0xDA)
            rf.set(x + cx - 7f + sw, y + cy, x + cx + 7f + sw, y + cy + rh * 1.8f); canvas.drawOval(rf, p)
            p.color = rgb(0x9A, 0xAA, 0xAA)
            canvas.drawLine(x + cx - 5f + sw, y + cy + 8f, x + cx + 5f + sw, y + cy + 12f, p)
        }

        // Pulsing translucent green bioluminescent spider egg sacs at the entrance
        for ((ox, oy, rad) in listOf(Triple(-34f, 24f, 11f), Triple(-16f, 30f, 9f), Triple(26f, 26f, 10.5f))) {
            glow(canvas, x + ox, y + oy, rad * 2.1f, rgb(0x44, 0xFF, 0x88), (85 * pulse).toInt(), 3)
            p.color = rgb(0x36, 0xAA, 0x64); canvas.drawCircle(x + ox, y + oy, rad, p)
            p.color = al(rgb(0x88, 0xFF, 0xBB), (210 * pulse).toInt()); canvas.drawCircle(x + ox - 2f, y + oy - 2f, rad * 0.55f, p)
        }
    }

    // ---- 2. MOONLIT WOLF CRAG (Shadow Thicket -> Fenrir) -------------------------------------------------
    private fun cragGround(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        p.style = Paint.Style.FILL
        p.color = rgb(0, 0, 0, 95); canvas.drawCircle(x, y + 36f, 138f, p)
        // Stepped circular slate ritual platform
        p.color = rgb(0x32, 0x3A, 0x46); canvas.drawCircle(x, y + 34f, 130f, p)
        p.color = rgb(0x44, 0x4E, 0x5C); canvas.drawCircle(x, y + 30f, 112f, p)
        // Cool silver-blue moonbeam halo cast onto the platform
        glow(canvas, x, y + 30f, 118f, rgb(0x88, 0xCC, 0xFF), (64 * pulse).toInt(), 4)
        // Carved silver-blue lunar compass & wolf-claw rune ring
        p.style = Paint.Style.STROKE; p.strokeWidth = 3f
        p.color = al(rgb(0x99, 0xDD, 0xFF), (185 * pulse).toInt())
        canvas.drawCircle(x, y + 30f, 96f, p)
        p.strokeWidth = 2f; canvas.drawCircle(x, y + 30f, 64f, p)
        for (k in 0 until 8) {
            val a = k * 0.7854f
            canvas.drawLine(x + cos(a) * 64f, y + 30f + sin(a) * 64f, x + cos(a) * 96f, y + 30f + sin(a) * 96f, p)
        }
        steppingStones(canvas, x, y + 118f, 3, rgb(0x4C, 0x56, 0x64), 43)
        p.style = Paint.Style.FILL
    }

    private fun cragUpper(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        val granite = rgb(0x42, 0x4A, 0x58)
        // Dramatic craggy granite cliff arch
        poly(canvas, floatArrayOf(x - 116f, y + 32f, x - 94f, y - 92f, x - 44f, y - 134f, x, y - 148f, x + 46f, y - 132f, x + 96f, y - 90f, x + 116f, y + 32f), shade(granite, 0.74f))
        poly(canvas, floatArrayOf(x - 98f, y + 30f, x - 78f, y - 82f, x - 34f, y - 122f, x, y - 134f, x + 36f, y - 120f, x + 80f, y - 80f, x + 98f, y + 30f), granite)
        // Moonlit left ridge facets
        poly(canvas, floatArrayOf(x - 94f, y - 92f, x - 44f, y - 134f, x, y - 148f, x - 14f, y - 104f, x - 64f, y - 66f), shade(granite, 1.32f))
        // Arched shadow opening
        p.color = rgb(0x16, 0x1B, 0x24)
        rf.set(x - 42f, y - 66f, x + 42f, y + 34f); canvas.drawRoundRect(rf, 36f, 36f, p)
        mossDrape(canvas, x - 62f, y - 104f, 36f, 22f, 51)
        mossDrape(canvas, x + 26f, y - 100f, 36f, 20f, 59)

        // Twin carved wolf-head stone monoliths flanking the arch
        for (s in listOf(-1f, 1f)) {
            val mx = x + s * 78f; val my = y + 8f
            slab(canvas, mx - 20f, my - 88f, mx + 20f, my + 24f, 10f, rgb(0x4E, 0x56, 0x66))
            joints(canvas, mx - 20f, my - 88f, mx + 20f, my + 24f, 18f, rgb(0x4E, 0x56, 0x66), if (s < 0) 61 else 67)
            // Carved wolf head (angular snout + pointed ears)
            poly(canvas, floatArrayOf(mx - 18f, my - 88f, mx - 14f, my - 116f, mx - 4f, my - 98f, mx + 4f, my - 98f, mx + 14f, my - 116f, mx + 18f, my - 88f, mx + s * 12f, my - 64f, mx - s * 10f, my - 64f), rgb(0x5E, 0x68, 0x7A))
            // Glowing silver-cyan wolf eyes
            glow(canvas, mx, my - 82f, 14f, rgb(0x88, 0xEE, 0xFF), (80 * pulse).toInt(), 2)
            p.color = rgb(0xAA, 0xFF, 0xFF)
            canvas.drawCircle(mx - 6f, my - 84f, 2.8f, p)
            canvas.drawCircle(mx + 6f, my - 84f, 2.8f, p)
        }

        // Hovering silver crescent moon crest at the arch peak + drifting moon-motes
        val cy = y - 102f + sin(t * 2.0f) * 4f
        glow(canvas, x, cy, 42f, rgb(0x88, 0xDD, 0xFF), (105 * pulse).toInt(), 4)
        p.color = rgb(0xCC, 0xF0, 0xFF); canvas.drawCircle(x, cy, 20f, p)
        p.color = granite; canvas.drawCircle(x + 8f, cy - 4f, 16.5f, p)
        for (k in 0 until 8) {
            val my = y + 10f - ((t * 22f + k * 24f) % 130f)
            val mx = x + sin(t * 1.4f + k * 1.3f) * 68f
            p.color = al(rgb(0xBB, 0xEE, 0xFF), 155)
            canvas.drawCircle(mx, my, 2.6f, p)
        }
    }

    // ---- 3. BRAMBLE THRONE RUINS (Thornwood -> Bramble Queen / Thornmaw) ---------------------------------
    private fun brambleGround(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        p.style = Paint.Style.FILL
        p.color = rgb(0, 0, 0, 95); canvas.drawCircle(x, y + 26f, 144f, p)
        // Cracked mossy gothic flagstones
        p.color = rgb(0x36, 0x40, 0x3A); canvas.drawCircle(x, y + 22f, 134f, p)
        p.color = rgb(0x46, 0x52, 0x4A); canvas.drawCircle(x, y + 20f, 114f, p)
        // Mystic crimson-emerald mist & pulsing thorn sigil ring
        glow(canvas, x, y + 22f, 108f, rgb(0xCC, 0x33, 0x66), (52 * pulse).toInt(), 4)
        p.style = Paint.Style.STROKE; p.strokeWidth = 3f
        p.color = al(rgb(0xEE, 0x44, 0x77), (185 * pulse).toInt())
        canvas.drawCircle(x, y + 22f, 98f, p)
        p.color = al(rgb(0x55, 0xDD, 0x88), (150 * pulse).toInt())
        canvas.drawCircle(x, y + 22f, 70f, p)
        steppingStones(canvas, x, y + 112f, 3, rgb(0x4A, 0x54, 0x4E), 71)
        p.style = Paint.Style.FILL
    }

    private fun brambleUpper(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        val stone = rgb(0x52, 0x58, 0x54)
        // Crumbling gothic archway & fluted stone columns with mortared masonry blocks
        slab(canvas, x - 94f, y - 108f, x - 52f, y + 30f, 12f, stone)
        joints(canvas, x - 94f, y - 108f, x - 52f, y + 30f, 16f, stone, 73)
        slab(canvas, x + 52f, y - 108f, x + 94f, y + 30f, 12f, stone)
        joints(canvas, x + 52f, y - 108f, x + 94f, y + 30f, 16f, stone, 79)
        // Carved gothic arch lintel (cracked center)
        slab(canvas, x - 100f, y - 134f, x - 8f, y - 102f, 12f, shade(stone, 1.08f))
        slab(canvas, x + 8f, y - 130f, x + 100f, y - 102f, 12f, shade(stone, 1.02f))
        mossDrape(canvas, x - 92f, y - 104f, 44f, 24f, 83)
        mossDrape(canvas, x + 48f, y - 104f, 44f, 24f, 89)

        // Carved thorny stone throne recessed inside the alcove
        slab(canvas, x - 34f, y - 78f, x + 34f, y + 18f, 10f, rgb(0x40, 0x44, 0x44))
        slab(canvas, x - 26f, y - 24f, x + 26f, y + 18f, 8f, rgb(0x56, 0x5C, 0x5A))
        poly(canvas, floatArrayOf(x - 28f, y - 78f, x - 18f, y - 98f, x, y - 84f, x + 18f, y - 98f, x + 28f, y - 78f), rgb(0x48, 0x4E, 0x4C))

        // Thick twisting woody bramble vines with thorns coiling around pillars & arch
        p.style = Paint.Style.STROKE; p.strokeWidth = 7f; p.strokeCap = Paint.Cap.ROUND; p.color = rgb(0x20, 0x4A, 0x22)
        canvas.drawLine(x - 84f, y + 26f, x - 56f, y - 104f, p)
        canvas.drawLine(x + 84f, y + 26f, x + 56f, y - 104f, p)
        canvas.drawLine(x - 74f, y - 112f, x + 74f, y - 116f, p)
        p.strokeWidth = 3f; p.color = rgb(0x36, 0x74, 0x36)
        canvas.drawLine(x - 82f, y + 24f, x - 58f, y - 102f, p)
        canvas.drawLine(x + 82f, y + 24f, x + 58f, y - 102f, p)

        // Layered crimson-and-magenta dark roses blooming along the vines
        p.style = Paint.Style.FILL
        val roses = listOf(-72f to -76f, -64f to -28f, 70f to -72f, 64f to -24f, -32f to -118f, 34f to -116f, 0f to -126f)
        for ((rx, ry) in roses) {
            glow(canvas, x + rx, y + ry, 16f, rgb(0xEE, 0x33, 0x66), (70 * pulse).toInt(), 2)
            p.color = rgb(0x88, 0x16, 0x38); canvas.drawCircle(x + rx, y + ry, 10.5f, p)
            p.color = rgb(0xDC, 0x2E, 0x62); canvas.drawCircle(x + rx - 1.5f, y + ry - 1.5f, 7f, p)
            p.color = rgb(0xFF, 0x88, 0xAA); canvas.drawCircle(x + rx - 2.5f, y + ry - 2.5f, 3f, p)
        }
    }

    // ---- 4. SUNKEN HYDRA MIRE (Blighted Bog -> Mire Hydra) -----------------------------------------------
    private fun mireGround(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        p.style = Paint.Style.FILL
        // Cracked mossy stone basin rim & sunken swirling emerald-violet toxic bog water
        p.color = rgb(0, 0, 0, 95); rf.set(x - 160f, y - 92f, x + 160f, y + 116f); canvas.drawOval(rf, p)
        p.color = rgb(0x36, 0x42, 0x3B); rf.set(x - 152f, y - 86f, x + 152f, y + 110f); canvas.drawOval(rf, p)
        p.color = rgb(0x26, 0x32, 0x2C); rf.set(x - 138f, y - 74f, x + 138f, y + 96f); canvas.drawOval(rf, p)
        // Layered swirling toxic bog water
        p.color = rgb(0x10, 0x44, 0x30); rf.set(x - 128f, y - 66f, x + 128f, y + 88f); canvas.drawOval(rf, p)
        p.color = rgb(0x1A, 0x64, 0x44); rf.set(x - 98f, y - 48f, x + 98f, y + 66f); canvas.drawOval(rf, p)
        p.color = al(rgb(0x66, 0x2E, 0x88), (110 * pulse).toInt()); rf.set(x - 62f, y - 28f, x + 62f, y + 40f); canvas.drawOval(rf, p)

        // Animated rising & popping toxic bubbles + swamp mist
        for (k in 0 until 9) {
            val phase = (t * 0.65f + k * 0.37f) % 1f
            val bx = x + cos(k * 1.4f + 0.5f) * 86f
            val by = y + 10f + sin(k * 2.1f) * 48f
            val br = 4f + phase * 11f
            val ba = ((1f - phase) * 195).toInt()
            p.style = Paint.Style.STROKE; p.strokeWidth = 2f
            p.color = al(if (k % 2 == 0) rgb(0x77, 0xFF, 0x99) else rgb(0xCC, 0x77, 0xFF), ba)
            canvas.drawCircle(bx, by, br, p)
        }
        p.style = Paint.Style.FILL
        steppingStones(canvas, x, y + 114f, 3, rgb(0x3E, 0x4A, 0x40), 97)
    }

    private fun mireUpper(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        val stone = rgb(0x3E, 0x50, 0x46)
        // Three weathered carved stone hydra/serpent heads leaning inward around the rim
        val heads = listOf(Triple(-82f, -26f, -1f), Triple(0f, -66f, 0f), Triple(82f, -26f, 1f))
        for ((hx, hy, dir) in heads) {
            val cx = x + hx; val cy = y + hy
            // Sculpted stone neck & serpent head
            slab(canvas, cx - 22f, cy - 42f, cx + 22f, cy + 28f, 9f, stone)
            poly(canvas, floatArrayOf(cx - 26f, cy - 42f, cx - 18f, cy - 68f, cx, cy - 76f, cx + 18f, cy - 68f, cx + 26f, cy - 42f, cx + 14f, cy - 22f, cx - 14f, cy - 22f), shade(stone, 1.18f))
            // Glowing toxic-green serpent eyes
            glow(canvas, cx, cy - 52f, 14f, rgb(0x66, 0xFF, 0x88), (85 * pulse).toInt(), 2)
            p.color = rgb(0x88, 0xFF, 0x99)
            canvas.drawCircle(cx - 8f, cy - 54f, 3.2f, p)
            canvas.drawCircle(cx + 8f, cy - 54f, 3.2f, p)
            // Shimmering animated venom stream dribbling down into the mire
            p.style = Paint.Style.STROKE; p.strokeWidth = 4f; p.strokeCap = Paint.Cap.ROUND
            p.color = al(rgb(0x66, 0xFF, 0x88), (185 * pulse).toInt())
            val vx = cx - dir * 16f
            canvas.drawLine(cx, cy - 26f, vx, cy + 32f, p)
            p.style = Paint.Style.FILL
            val dropY = cy - 22f + ((t * 58f + abs(hx)) % 52f)
            p.color = rgb(0xAA, 0xFF, 0xBB); canvas.drawCircle(vx * 0.5f + cx * 0.5f, dropY, 3.8f, p)
        }
        // Rotting bone pilings framing the mire
        for (ox in listOf(-124f, 124f)) {
            p.color = rgb(0xC8, 0xC0, 0xA8)
            canvas.drawRect(x + ox - 5f, y - 34f, x + ox + 5f, y + 26f, p)
            canvas.drawCircle(x + ox, y - 36f, 8f, p)
        }
    }

    // ---- 5. FALLEN KNIGHT'S KEEP (Mossy Ruins -> Hollow Knight / Dusk Dragon / Storm Wyrm) ---------------
    private fun keepGround(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        p.style = Paint.Style.FILL
        p.color = rgb(0, 0, 0, 95); rf.set(x - 148f, y - 82f, x + 148f, y + 124f); canvas.drawRoundRect(rf, 20f, 20f, p)
        // Cracked stone courtyard with paving slab grid
        p.color = rgb(0x3C, 0x44, 0x48); rf.set(x - 140f, y - 76f, x + 140f, y + 116f); canvas.drawRoundRect(rf, 16f, 16f, p)
        joints(canvas, x - 134f, y - 70f, x + 134f, y + 110f, 26f, rgb(0x3C, 0x44, 0x48), 101)
        // Spectral rune altar ring
        glow(canvas, x, y + 24f, 88f, rgb(0x66, 0xFF, 0xDD), (58 * pulse).toInt(), 4)
        p.style = Paint.Style.STROKE; p.strokeWidth = 3f
        p.color = al(rgb(0x66, 0xFF, 0xDD), (185 * pulse).toInt())
        canvas.drawCircle(x, y + 24f, 78f, p)
        // Two flickering spectral-blue iron braziers
        p.style = Paint.Style.FILL
        for (bx in listOf(x - 98f, x + 98f)) {
            p.color = rgb(0x28, 0x2E, 0x34); canvas.drawCircle(bx, y + 54f, 14f, p)
            flame(canvas, bx, y + 50f, 1.0f, rgb(0x44, 0xCC, 0xFF), rgb(0xCC, 0xFF, 0xFF), t, if (bx < x) 1 else 2)
        }
        steppingStones(canvas, x, y + 120f, 3, rgb(0x4E, 0x56, 0x5C), 109)
    }

    private fun keepUpper(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        val masonry = rgb(0x4C, 0x54, 0x5C)
        // Imposing ruined stone bastion facade with crenulated battlements & broken right tower
        slab(canvas, x - 104f, y - 106f, x - 44f, y + 24f, 12f, masonry)
        joints(canvas, x - 104f, y - 106f, x - 44f, y + 24f, 16f, masonry, 113)
        slab(canvas, x + 44f, y - 88f, x + 104f, y + 24f, 12f, masonry)
        joints(canvas, x + 44f, y - 88f, x + 104f, y + 24f, 16f, masonry, 127)
        slab(canvas, x - 48f, y - 64f, x + 48f, y + 24f, 10f, shade(masonry, 0.92f))
        joints(canvas, x - 48f, y - 64f, x + 48f, y + 24f, 16f, shade(masonry, 0.92f), 131)
        // Crenulated battlements on left tower
        for (mx in listOf(-104f, -80f, -56f)) slab(canvas, x + mx, y - 122f, x + mx + 14f, y - 106f, 8f, shade(masonry, 1.12f))
        // Arrow slits & iron-banded shattered arched doorway
        p.color = rgb(0x10, 0x14, 0x1A)
        canvas.drawRect(x - 78f, y - 72f, x - 70f, y - 42f, p)
        canvas.drawRect(x + 70f, y - 58f, x + 78f, y - 32f, p)
        rf.set(x - 24f, y - 42f, x + 24f, y + 24f); canvas.drawRoundRect(rf, 20f, 20f, p)
        mossDrape(canvas, x - 102f, y - 104f, 52f, 28f, 137)
        mossDrape(canvas, x + 46f, y - 86f, 52f, 24f, 139)

        // Swaying tattered dark-teal banners
        val sw = sin(t * 2.2f) * 4f
        for (bx in listOf(-74f, 74f)) {
            poly(canvas, floatArrayOf(x + bx - 10f, y - 36f, x + bx + 10f, y - 36f, x + bx + 8f + sw, y + 12f, x + bx + sw, y + 2f, x + bx - 8f + sw, y + 12f), rgb(0x1E, 0x56, 0x58))
        }

        // Centerpiece cracked rune altar with gleaming spectral greatsword driven deep into the stone
        slab(canvas, x - 30f, y - 12f, x + 30f, y + 28f, 8f, rgb(0x56, 0x60, 0x66))
        glow(canvas, x, y - 52f, 44f, rgb(0x66, 0xFF, 0xEE), (95 * pulse).toInt(), 4)
        // Greatsword blade, beveled fuller, crossguard, pommel
        poly(canvas, floatArrayOf(x - 6f, y - 14f, x - 8f, y - 102f, x, y - 118f, x + 8f, y - 102f, x + 6f, y - 14f), rgb(0x88, 0xFF, 0xEE))
        poly(canvas, floatArrayOf(x, y - 14f, x, y - 118f, x + 8f, y - 102f, x + 6f, y - 14f), rgb(0x44, 0xCC, 0xCC))
        p.color = Color.WHITE; canvas.drawRect(x - 1.5f, y - 104f, x + 1.5f, y - 18f, p)
        p.color = rgb(0xC8, 0xE8, 0xEE)
        canvas.drawRect(x - 26f, y - 92f, x + 26f, y - 84f, p)
        canvas.drawRect(x - 4f, y - 114f, x + 4f, y - 92f, p)
        canvas.drawCircle(x, y - 118f, 6.5f, p)
    }

    // ---- 6. GIANT GLOWING MUSHROOM RING (Elder Grove -> Fungal Colossus / Elder Treant) ------------------
    private fun mushroomGround(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        p.style = Paint.Style.FILL
        p.color = rgb(0, 0, 0, 90); canvas.drawCircle(x, y + 24f, 150f, p)
        // Sculpted mossy root mound
        p.color = rgb(0x22, 0x3E, 0x26); canvas.drawCircle(x, y + 18f, 140f, p)
        glow(canvas, x, y + 18f, 144f, rgb(0x44, 0xEE, 0xEE), (55 * pulse).toInt(), 4)
        // Inlaid glowing teal-violet mycelial fairy ring
        p.style = Paint.Style.STROKE; p.strokeWidth = 3.5f
        p.color = al(rgb(0xBB, 0x66, 0xFF), (185 * pulse).toInt())
        canvas.drawCircle(x, y + 18f, 122f, p)
        p.strokeWidth = 2.2f
        p.color = al(rgb(0x55, 0xFF, 0xEE), (170 * pulse).toInt())
        canvas.drawCircle(x, y + 18f, 94f, p)
        // Accent miniature glowing toadstools around the fairy ring
        p.style = Paint.Style.FILL
        for (k in 0 until 8) {
            val a = k * 0.7854f + 0.3f
            val tx = x + cos(a) * 116f; val ty = y + 18f + sin(a) * 96f
            p.color = rgb(0xD8, 0xD2, 0xC4); canvas.drawRect(tx - 2f, ty - 4f, tx + 2f, ty + 6f, p)
            p.color = if (k % 2 == 0) rgb(0x55, 0xEE, 0xEE) else rgb(0xBB, 0x77, 0xFF)
            canvas.drawCircle(tx, ty - 5f, 6f, p)
        }
        steppingStones(canvas, x, y + 114f, 3, rgb(0x3B, 0x4E, 0x44), 149)
    }

    private fun mushroomUpper(canvas: Canvas, x: Float, y: Float, t: Float, pulse: Float) {
        // Cluster of 6 towering varied-height bioluminescent mega-mushrooms (back to front)
        val shrooms = listOf(
            floatArrayOf(-76f, -44f, 38f, 0f),
            floatArrayOf(74f, -48f, 36f, 1f),
            floatArrayOf(-38f, -74f, 48f, 1f),
            floatArrayOf(42f, -70f, 46f, 0f),
            floatArrayOf(0f, -112f, 68f, 0f),
            floatArrayOf(-16f, -32f, 30f, 1f)
        )
        for (m in shrooms) {
            val ox = x + m[0]; val oy = y + m[1]; val rad = m[2]; val isTeal = m[3] > 0.5f
            val baseY = y + 26f
            // Curved striated fibrous stalk
            p.style = Paint.Style.FILL
            p.color = rgb(0xBE, 0xB8, 0xAA)
            rf.set(ox - rad * 0.28f, oy + 6f, ox + rad * 0.28f, baseY); canvas.drawRoundRect(rf, 10f, 10f, p)
            p.color = rgb(0xDF, 0xD9, 0xCC)
            rf.set(ox - rad * 0.22f, oy + 8f, ox + rad * 0.04f, baseY - 2f); canvas.drawRoundRect(rf, 6f, 6f, p)
            // Visible glowing pleated gills under the cap
            p.color = al(if (isTeal) rgb(0x55, 0xFF, 0xEE) else rgb(0xCC, 0x88, 0xFF), (195 * pulse).toInt())
            rf.set(ox - rad * 0.92f, oy + rad * 0.04f, ox + rad * 0.92f, oy + rad * 0.44f); canvas.drawOval(rf, p)
            // Painterly scalloped domed cap (dark underside -> rich violet/teal midtone -> moonlit crown)
            val capCol = if (isTeal) rgb(0x28, 0x6E, 0x7A) else rgb(0x52, 0x2C, 0x7E)
            p.color = shade(capCol, 0.72f)
            rf.set(ox - rad, oy - rad * 0.54f, ox + rad, oy + rad * 0.36f); canvas.drawOval(rf, p)
            p.color = capCol
            rf.set(ox - rad * 0.94f, oy - rad * 0.58f, ox + rad * 0.9f, oy + rad * 0.24f); canvas.drawOval(rf, p)
            p.color = shade(capCol, 1.32f)
            rf.set(ox - rad * 0.66f, oy - rad * 0.52f, ox + rad * 0.32f, oy - rad * 0.04f); canvas.drawOval(rf, p)
            // Luminous bioluminescent cap spots
            val spotCol = if (isTeal) rgb(0xAA, 0xFF, 0xEE) else rgb(0x66, 0xEE, 0xFF)
            p.color = al(spotCol, (225 * pulse).toInt())
            canvas.drawCircle(ox - rad * 0.38f, oy - rad * 0.14f, rad * 0.14f, p)
            canvas.drawCircle(ox + rad * 0.34f, oy - rad * 0.18f, rad * 0.16f, p)
            canvas.drawCircle(ox + rad * 0.02f, oy - rad * 0.32f, rad * 0.11f, p)
        }
        // Gently rising animated luminous spores drifting upward
        for (k in 0 until 12) {
            val sy = y + 18f - ((t * 26f + k * 19f) % 150f)
            val sx = x + sin(t * 1.5f + k * 1.7f) * 86f
            p.color = al(if (k % 2 == 0) rgb(0x66, 0xFF, 0xEE) else rgb(0xCC, 0x88, 0xFF), 185)
            canvas.drawCircle(sx, sy, 3.0f, p)
        }
    }
}
