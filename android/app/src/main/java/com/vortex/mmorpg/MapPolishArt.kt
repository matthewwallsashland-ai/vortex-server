package com.vortex.mmorpg

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * v8.27: visual polish pass for every arena map (Graveyard, Dark Forest, 6 Invasion maps).
 * Draw-only: reads the existing tile grids, never changes collision, tiles, spawns or flow fields.
 * All Paint / Path / RectF objects are pre-allocated and reused; tile detail comes from integer hashes.
 */
object MapPolishArt {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rf = RectF()
    private val path = Path()
    private const val T = 60f

    private fun argb(a: Int, r: Int, g: Int, b: Int) =
        (a.coerceIn(0, 255) shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
    private fun alpha(col: Int, a: Int) = ((a.coerceIn(0, 255)) shl 24) or (col and 0xFFFFFF)
    private fun h2(tx: Int, ty: Int, salt: Int): Int {
        var h = (tx * 73856093) xor (ty * 19349663) xor (salt * 83492791)
        h = h xor (h ushr 13); h *= 0x5bd1e995; h = h xor (h ushr 15)
        return h and 0x7FFFFFFF
    }
    private fun fill(c: Int) { p.shader = null; p.style = Paint.Style.FILL; p.color = c }
    private fun stroke(c: Int, w: Float) { p.shader = null; p.style = Paint.Style.STROKE; p.strokeWidth = w; p.color = c; p.strokeCap = Paint.Cap.ROUND }

    private fun glow(canvas: Canvas, x: Float, y: Float, r: Float, col: Int, a: Int) {
        fill(alpha(col, a / 3)); canvas.drawCircle(x, y, r, p)
        fill(alpha(col, a / 2)); canvas.drawCircle(x, y, r * 0.62f, p)
        fill(alpha(col, a)); canvas.drawCircle(x, y, r * 0.32f, p)
    }

    // ------------------------------------------------------------------ INVASION
    private fun invSolid(lay: InvasionMap.Layout, tx: Int, ty: Int): Boolean =
        tx < 0 || ty < 0 || tx >= InvasionMap.W || ty >= InvasionMap.H || lay.solid[ty][tx]

    fun invasionFloor(canvas: Canvas, camX: Float, camY: Float, vw: Float, vh: Float, time: Float) {
        val lay = InvasionMap.active
        val th = lay.theme
        val m = lay.map.ordinal   // 2 bastion, 3 crossroads, 4 frost, 5 sunken, 6 foundry, 7 moonlit
        val x0 = maxOf(0, floor((camX - vw / 2f) / T).toInt() - 1)
        val x1 = minOf(InvasionMap.W - 1, floor((camX + vw / 2f) / T).toInt() + 1)
        val y0 = maxOf(0, floor((camY - vh / 2f) / T).toInt() - 1)
        val y1 = minOf(InvasionMap.H - 1, floor((camY + vh / 2f) / T).toInt() + 1)
        val coreTx = floor(lay.coreX / T).toInt() - 1
        val coreTy = floor(lay.coreY / T).toInt() - 1
        for (ty in y0..y1) for (tx in x0..x1) {
            val l = tx * T; val t = ty * T
            val h = h2(tx, ty, 11)
            val isCore = tx in coreTx..(coreTx + 1) && ty in coreTy..(coreTy + 1)
            if (lay.solid[ty][tx] && !isCore) {
                if (th.isLava) drawLava(canvas, l, t, tx, ty, h, time, m)
                else if (th.isWater) drawWater(canvas, lay, l, t, tx, ty, h, time, m)
                else drawWall(canvas, lay, l, t, tx, ty, h, time, m)
            } else if (!lay.solid[ty][tx]) {
                drawGroundDetail(canvas, lay, l, t, tx, ty, h, time, m, lay.laneTile[ty][tx])
                drawEdgeOcclusion(canvas, lay, l, t, tx, ty, m, th.isLava || th.isWater)
            }
        }
        // banners / torches / icicles etc. on wall faces that border open ground to the south
        for (ty in y0..y1) for (tx in x0..x1) {
            if (!lay.solid[ty][tx] || th.isLava || th.isWater) continue
            if (invSolid(lay, tx, ty + 1)) continue
            val h = h2(tx, ty, 29)
            if (h % 5 != 0) continue
            drawWallFeature(canvas, tx * T, ty * T, h, time, m)
        }
        drawCoreTrim(canvas, lay, camX, camY, vw, vh, time, m)
    }

    private fun drawGroundDetail(canvas: Canvas, lay: InvasionMap.Layout, l: Float, t: Float, tx: Int, ty: Int, h: Int, time: Float, m: Int, kind: Int) {
        // soft organic patches (multi-tone)
        val patch = h % 4
        if (patch == 0) { fill(argb(16, 255, 255, 255)); canvas.drawCircle(l + 12f + (h shr 3) % 36, t + 12f + (h shr 9) % 36, 16f + (h shr 5) % 8, p) }
        else if (patch == 1) { fill(argb(18, 0, 0, 0)); canvas.drawCircle(l + 12f + (h shr 3) % 36, t + 12f + (h shr 9) % 36, 14f + (h shr 5) % 8, p) }
        val road = kind == 2 || kind == 3
        when (m) {
            4 -> { // Frostpeak: snow sparkle, drifts, frost cracks
                if (h % 3 == 0) { val tw = 0.5f + 0.5f * sin(time * 2.2f + (h % 60)); fill(argb((60 + 150 * tw).toInt(), 240, 250, 255)); canvas.drawCircle(l + 6f + (h shr 4) % 48, t + 6f + (h shr 10) % 48, 1.6f, p) }
                if (h % 7 == 0) { fill(argb(40, 170, 200, 230)); rf.set(l + 4f, t + 34f, l + 50f, t + 50f); canvas.drawOval(rf, p); fill(argb(70, 245, 250, 255)); rf.set(l + 6f, t + 30f, l + 48f, t + 44f); canvas.drawOval(rf, p) }
                if (road && h % 4 == 1) { stroke(argb(70, 200, 230, 255), 1.2f); canvas.drawLine(l + 10f, t + 20f, l + 26f, t + 30f, p); canvas.drawLine(l + 26f, t + 30f, l + 22f, t + 44f, p) }
            }
            5 -> { // Sunken: moss, wet sheen, vines on courtyard
                if (h % 3 != 2) { fill(argb(55, 70, 140, 80)); canvas.drawCircle(l + 8f + (h shr 4) % 44, t + 8f + (h shr 11) % 44, 5f + (h shr 6) % 5, p) }
                if (h % 5 == 0) { fill(argb(45, 160, 240, 230)); rf.set(l + 10f, t + 14f, l + 40f, t + 20f); canvas.drawOval(rf, p) }
                if (!road && h % 6 == 0) { fill(argb(200, 230, 120, 170)); canvas.drawCircle(l + 30f, t + 30f, 2.5f, p); fill(argb(200, 250, 220, 120)); canvas.drawCircle(l + 38f, t + 36f, 2f, p) }
            }
            6 -> { // Foundry: iron plate seams / grates on roads, ash, embers
                if (road) {
                    stroke(argb(90, 10, 8, 8), 1.5f)
                    canvas.drawLine(l, t + 30f, l + T, t + 30f, p)
                    for (k in 0..2) canvas.drawLine(l + 12f + k * 18f, t + 4f, l + 12f + k * 18f, t + 26f, p)
                    fill(argb(120, 200, 190, 180)); for (k in 0..3) { canvas.drawCircle(l + 5f, t + 5f + k * 17f, 1.5f, p); canvas.drawCircle(l + 55f, t + 5f + k * 17f, 1.5f, p) }
                } else if (h % 3 == 0) { fill(argb(40, 20, 16, 16)); canvas.drawCircle(l + 30f, t + 30f, 14f, p) }
                if (h % 9 == 0) { val tw = 0.5f + 0.5f * sin(time * 4f + (h % 40)); fill(argb((120 + 120 * tw).toInt(), 255, 150, 50)); canvas.drawCircle(l + 10f + (h shr 4) % 40, t + 10f + (h shr 10) % 40, 1.8f, p) }
            }
            7 -> { // Moonlit: silver flagstone sheen, runes, glowing flora
                if (h % 4 == 0) { stroke(argb(50, 210, 230, 255), 1.4f); canvas.drawLine(l + 6f, t + 8f, l + 30f, t + 8f, p) }
                if (road && h % 8 == 0) { stroke(argb(120, 150, 220, 255), 1.6f); canvas.drawCircle(l + 30f, t + 30f, 12f, p); canvas.drawLine(l + 30f, t + 20f, l + 30f, t + 40f, p); canvas.drawLine(l + 22f, t + 26f, l + 38f, t + 34f, p) }
                if (!road && h % 7 == 0) { val tw = 0.5f + 0.5f * sin(time * 1.8f + (h % 30)); glow(canvas, l + 30f, t + 32f, 12f, 0x88FFDD, (50 * tw).toInt() + 20); fill(argb(230, 190, 240, 255)); canvas.drawCircle(l + 30f, t + 32f, 3f, p); stroke(argb(200, 90, 150, 110), 1.5f); canvas.drawLine(l + 30f, t + 34f, l + 30f, t + 44f, p) }
            }
            3 -> { // Crossroads: citadel flagstones with mortar, worn centres, pebbles
                stroke(argb(60, 0, 0, 0), 1.2f)
                canvas.drawLine(l + 30f, t, l + 30f, t + 30f, p); canvas.drawLine(l, t + 30f, l + T, t + 30f, p)
                canvas.drawLine(l + 15f, t + 30f, l + 15f, t + T, p); canvas.drawLine(l + 45f, t + 30f, l + 45f, t + T, p)
                stroke(argb(30, 255, 255, 255), 1f); canvas.drawLine(l + 30f, t + 31f, l + 30f, t + T, p)
                if (h % 5 == 0) { fill(argb(90, 120, 130, 160)); canvas.drawCircle(l + 10f + (h shr 4) % 40, t + 10f + (h shr 9) % 40, 2.2f, p) }
            }
            else -> { // Bastion: cobbles, mortar, grass tufts in courtyard
                stroke(argb(55, 0, 0, 0), 1.2f)
                val off = if (ty % 2 == 0) 0f else 15f
                canvas.drawLine(l, t + 30f, l + T, t + 30f, p)
                canvas.drawLine(l + off + 15f, t, l + off + 15f, t + 30f, p)
                canvas.drawLine(l + 30f - off / 2f, t + 30f, l + 30f - off / 2f, t + T, p)
                stroke(argb(28, 255, 255, 255), 1f); canvas.drawLine(l + 2f, t + 31.5f, l + 28f, t + 31.5f, p)
                if (!road && h % 4 == 0) { stroke(argb(150, 90, 130, 60), 1.6f); val gx = l + 8f + (h shr 4) % 40; val gy = t + 20f + (h shr 9) % 30; canvas.drawLine(gx, gy, gx - 3f, gy - 8f, p); canvas.drawLine(gx, gy, gx + 3f, gy - 9f, p) }
                if (h % 6 == 0) { fill(argb(80, 150, 150, 150)); canvas.drawCircle(l + 12f + (h shr 5) % 36, t + 12f + (h shr 8) % 36, 2f, p) }
            }
        }
        // worn path edges: road tiles next to courtyard get a soft darker rim / curb
        if (road) {
            fill(argb(40, 0, 0, 0))
            if (lay.laneTile.let { ty - 1 >= 0 && it[ty - 1][tx] == 1 }) canvas.drawRect(l, t, l + T, t + 4f, p)
            if (ty + 1 < InvasionMap.H && lay.laneTile[ty + 1][tx] == 1) canvas.drawRect(l, t + T - 4f, l + T, t + T, p)
            if (tx - 1 >= 0 && lay.laneTile[ty][tx - 1] == 1) canvas.drawRect(l, t, l + 4f, t + T, p)
            if (tx + 1 < InvasionMap.W && lay.laneTile[ty][tx + 1] == 1) canvas.drawRect(l + T - 4f, t, l + T, t + T, p)
        }
    }

    /** Ambient occlusion on open ground next to walls / hazards, plus shore or lava rim. */
    private fun drawEdgeOcclusion(canvas: Canvas, lay: InvasionMap.Layout, l: Float, t: Float, tx: Int, ty: Int, m: Int, hazard: Boolean) {
        val n = invSolid(lay, tx, ty - 1); val s = invSolid(lay, tx, ty + 1)
        val w = invSolid(lay, tx - 1, ty); val e = invSolid(lay, tx + 1, ty)
        if (!(n || s || w || e)) return
        for (k in 0..2) {
            val a = 70 - k * 22
            fill(argb(a, 0, 0, 0))
            val d0 = k * 5f; val d1 = d0 + 5f
            if (n) canvas.drawRect(l, t + d0, l + T, t + d1, p)
            if (s) canvas.drawRect(l, t + T - d1, l + T, t + T - d0, p)
            if (w) canvas.drawRect(l + d0, t, l + d1, t + T, p)
            if (e) canvas.drawRect(l + T - d1, t, l + T - d0, t + T, p)
        }
        val rim = when (m) { 6 -> argb(120, 255, 140, 40); 5 -> argb(110, 120, 240, 230); 4 -> argb(120, 220, 240, 255); else -> argb(70, 230, 230, 240) }
        stroke(rim, 2f)
        if (n) canvas.drawLine(l, t + 1.5f, l + T, t + 1.5f, p)
        if (s) canvas.drawLine(l, t + T - 1.5f, l + T, t + T - 1.5f, p)
        if (w) canvas.drawLine(l + 1.5f, t, l + 1.5f, t + T, p)
        if (e) canvas.drawLine(l + T - 1.5f, t, l + T - 1.5f, t + T, p)
    }

    private fun drawWall(canvas: Canvas, lay: InvasionMap.Layout, l: Float, t: Float, tx: Int, ty: Int, h: Int, time: Float, m: Int) {
        val southOpen = !invSolid(lay, tx, ty + 1)
        // brick / block texture on the top face
        stroke(argb(60, 0, 0, 0), 1.3f)
        canvas.drawLine(l + 3f, t + 26f, l + T - 3f, t + 26f, p)
        val off = if ((ty + h) % 2 == 0) 18f else 36f
        canvas.drawLine(l + off, t + 9f, l + off, t + 26f, p)
        canvas.drawLine(l + (off + 24f) % 54f + 3f, t + 26f, l + (off + 24f) % 54f + 3f, t + T - 8f, p)
        stroke(argb(35, 255, 255, 255), 1f)
        canvas.drawLine(l + 4f, t + 27.5f, l + T - 4f, t + 27.5f, p)
        when (m) {
            4 -> { // snow caps + frost cracks
                fill(argb(200, 235, 245, 255)); rf.set(l + 2f, t + 1f, l + T - 2f, t + 12f + (h % 5)); canvas.drawRoundRect(rf, 6f, 6f, p)
                stroke(argb(90, 200, 230, 255), 1.2f); canvas.drawLine(l + 12f, t + 32f, l + 24f, t + 42f, p)
            }
            5 -> { if (h % 2 == 0) { fill(argb(110, 60, 130, 70)); canvas.drawCircle(l + 12f + (h shr 4) % 36, t + 14f + (h shr 8) % 30, 6f, p) } }
            7 -> { if (h % 6 == 0) { val tw = 0.5f + 0.5f * sin(time * 1.6f + tx); stroke(argb((80 + 100 * tw).toInt(), 160, 220, 255), 1.5f); canvas.drawCircle(l + 30f, t + 28f, 8f, p) } }
            3 -> { stroke(argb(50, 120, 170, 255), 1.2f); canvas.drawLine(l + 8f, t + 16f, l + 22f, t + 16f, p) }
            else -> { if (h % 5 == 0) { fill(argb(70, 80, 120, 60)); canvas.drawCircle(l + 40f, t + 40f, 5f, p) } }
        }
        if (southOpen) {
            // darker front extrusion with block seams, and a cast shadow on the ground below
            fill(argb(150, 0, 0, 0)); canvas.drawRect(l, t + T - 12f, l + T, t + T, p)
            stroke(argb(90, 0, 0, 0), 1.2f); canvas.drawLine(l + 20f, t + T - 12f, l + 20f, t + T, p); canvas.drawLine(l + 42f, t + T - 12f, l + 42f, t + T, p)
            stroke(argb(60, 255, 255, 255), 1.2f); canvas.drawLine(l, t + T - 12f, l + T, t + T - 12f, p)
            for (k in 0..2) { fill(argb(60 - k * 18, 0, 0, 0)); canvas.drawRect(l, t + T + k * 6f, l + T, t + T + k * 6f + 6f, p) }
            if (m == 4) { // icicles
                fill(argb(210, 215, 240, 255))
                for (k in 0..2) { val ix = l + 10f + k * 20f + (h shr k) % 5; val len = 8f + (h shr (k * 3)) % 10
                    path.reset(); path.moveTo(ix - 3f, t + T - 2f); path.lineTo(ix + 3f, t + T - 2f); path.lineTo(ix, t + T + len); path.close(); canvas.drawPath(path, p) }
            }
        }
        // side shading
        if (!invSolid(lay, tx - 1, ty)) { fill(argb(50, 255, 255, 255)); canvas.drawRect(l, t, l + 3f, t + T, p) }
        if (!invSolid(lay, tx + 1, ty)) { fill(argb(70, 0, 0, 0)); canvas.drawRect(l + T - 3f, t, l + T, t + T, p) }
    }

    private fun drawWallFeature(canvas: Canvas, l: Float, t: Float, h: Int, time: Float, m: Int) {
        val cx = l + 30f
        when (m) {
            2 -> { // Bastion banners, alternating red / blue
                val col = if ((h shr 3) % 2 == 0) argb(235, 170, 40, 40) else argb(235, 40, 70, 170)
                fill(argb(255, 90, 80, 60)); canvas.drawRect(cx - 14f, t + 8f, cx + 14f, t + 11f, p)
                fill(col); path.reset(); path.moveTo(cx - 11f, t + 11f); path.lineTo(cx + 11f, t + 11f); path.lineTo(cx + 11f, t + 50f); path.lineTo(cx, t + 42f); path.lineTo(cx - 11f, t + 50f); path.close(); canvas.drawPath(path, p)
                fill(argb(220, 230, 200, 90)); canvas.drawCircle(cx, t + 26f, 4f, p)
                fill(argb(40, 255, 255, 255)); canvas.drawRect(cx - 11f, t + 11f, cx - 6f, t + 46f, p)
            }
            3, 6 -> { // torches / braziers
                fill(argb(255, 50, 40, 36)); canvas.drawRect(cx - 2.5f, t + 24f, cx + 2.5f, t + 50f, p)
                val fl = 0.5f + 0.5f * sin(time * 9f + h % 20)
                glow(canvas, cx, t + 18f, 30f + 4f * fl, if (m == 6) 0xFF7722 else 0xFFAA44, 70)
                fill(argb(240, 255, 140, 40)); rf.set(cx - 5f, t + 8f - 3f * fl, cx + 5f, t + 25f); canvas.drawOval(rf, p)
                fill(argb(240, 255, 230, 120)); rf.set(cx - 2.5f, t + 14f - 2f * fl, cx + 2.5f, t + 24f); canvas.drawOval(rf, p)
            }
            5 -> { // mossy relief carvings
                stroke(argb(150, 110, 190, 150), 2f); rf.set(cx - 12f, t + 16f, cx + 12f, t + 40f); canvas.drawRoundRect(rf, 4f, 4f, p)
                canvas.drawCircle(cx, t + 28f, 5f, p)
                fill(argb(120, 60, 140, 70)); canvas.drawCircle(cx + 10f, t + 40f, 5f, p)
            }
            7 -> { // glowing arcane rune
                val tw = 0.5f + 0.5f * sin(time * 2f + h % 10)
                glow(canvas, cx, t + 28f, 24f, 0x99CCFF, (40 + 40 * tw).toInt())
                stroke(argb((150 + 90 * tw).toInt(), 190, 225, 255), 2f)
                canvas.drawLine(cx, t + 16f, cx, t + 40f, p); canvas.drawLine(cx - 8f, t + 22f, cx + 8f, t + 34f, p); canvas.drawLine(cx + 8f, t + 22f, cx - 8f, t + 34f, p)
            }
            4 -> { // frost crystal
                fill(argb(200, 200, 235, 255)); path.reset(); path.moveTo(cx, t + 14f); path.lineTo(cx + 7f, t + 30f); path.lineTo(cx, t + 46f); path.lineTo(cx - 7f, t + 30f); path.close(); canvas.drawPath(path, p)
                fill(argb(160, 255, 255, 255)); path.reset(); path.moveTo(cx, t + 14f); path.lineTo(cx, t + 46f); path.lineTo(cx - 7f, t + 30f); path.close(); canvas.drawPath(path, p)
            }
        }
    }

    private fun drawLava(canvas: Canvas, l: Float, t: Float, tx: Int, ty: Int, h: Int, time: Float, m: Int) {
        val flow = time * 1.4f
        // crust plates
        if (h % 3 == 0) { fill(argb(120, 40, 14, 8)); rf.set(l + 8f + (h shr 3) % 20, t + 8f + (h shr 7) % 20, l + 30f + (h shr 3) % 20, t + 26f + (h shr 7) % 20); canvas.drawOval(rf, p) }
        // flowing bright veins
        stroke(argb(150, 255, 210, 90), 2.2f)
        val yy = t + 30f + sin(flow + tx * 0.7f + ty * 0.4f) * 8f
        canvas.drawLine(l + 4f, yy, l + 28f, yy + sin(flow + tx) * 5f, p)
        canvas.drawLine(l + 28f, yy + sin(flow + tx) * 5f, l + 56f, yy - 3f, p)
        // bubbles / embers
        val b = 0.5f + 0.5f * sin(time * 3f + (h % 50))
        if (h % 2 == 0) { fill(argb((90 + 120 * b).toInt(), 255, 230, 140)); canvas.drawCircle(l + 10f + (h shr 4) % 40, t + 10f + (h shr 10) % 40, 2f + 2f * b, p) }
        if (m == 6 && (tx % 3 == 0)) { // forged iron grate bars over channels
            fill(argb(110, 20, 18, 18)); canvas.drawRect(l + 14f, t, l + 19f, t + T, p); canvas.drawRect(l + 41f, t, l + 46f, t + T, p)
            fill(argb(50, 220, 220, 220)); canvas.drawRect(l + 14f, t, l + 15.5f, t + T, p)
        }
    }

    private fun drawWater(canvas: Canvas, lay: InvasionMap.Layout, l: Float, t: Float, tx: Int, ty: Int, h: Int, time: Float, m: Int) {
        val wph = time * 1.8f + tx * 0.6f + ty * 0.45f
        stroke(argb(90, 170, 250, 240), 1.6f)
        for (k in 0..1) {
            val yy = t + 16f + k * 26f + sin(wph + k) * 3f
            rf.set(l + 8f + k * 6f, yy - 4f, l + 36f + k * 6f, yy + 4f); canvas.drawArc(rf, 200f, 140f, false, p)
        }
        if (h % 4 == 0) { val b = (time * 0.5f + (h % 10) / 10f) % 1f; stroke(argb((120 * (1f - b)).toInt(), 200, 255, 250), 1.2f); canvas.drawCircle(l + 12f + (h shr 5) % 36, t + 12f + (h shr 9) % 36, 2f + 6f * b, p) }
        if (m == 5 && h % 5 == 0) { fill(argb(170, 40, 110, 60)); rf.set(l + 20f, t + 22f, l + 38f, t + 32f); canvas.drawOval(rf, p); fill(argb(220, 240, 150, 190)); canvas.drawCircle(l + 29f, t + 25f, 2.5f, p) }
        // glowing rim where water meets land
        stroke(argb(120, 110, 240, 225), 2.5f)
        if (!invSolid(lay, tx, ty - 1)) canvas.drawLine(l, t + 2f, l + T, t + 2f, p)
        if (!invSolid(lay, tx, ty + 1)) canvas.drawLine(l, t + T - 2f, l + T, t + T - 2f, p)
        if (!invSolid(lay, tx - 1, ty)) canvas.drawLine(l + 2f, t, l + 2f, t + T, p)
        if (!invSolid(lay, tx + 1, ty)) canvas.drawLine(l + T - 2f, t, l + T - 2f, t + T, p)
    }

    private fun drawCoreTrim(canvas: Canvas, lay: InvasionMap.Layout, camX: Float, camY: Float, vw: Float, vh: Float, time: Float, m: Int) {
        val cx = lay.coreX; val cy = lay.coreY
        if (abs(cx - camX) > vw / 2f + 220f || abs(cy - camY) > vh / 2f + 220f) return
        // rune ring ticks around the base platform
        stroke(alpha(lay.theme.coreColor, 150), 2.5f)
        for (i in 0 until 12) {
            val a = i * 0.5236f + time * 0.3f
            canvas.drawLine(cx + cos(a) * 124f, cy + sin(a) * 124f, cx + cos(a) * 134f, cy + sin(a) * 134f, p)
        }
        stroke(argb(90, 255, 255, 255), 1.5f); canvas.drawCircle(cx, cy, 100f, p)
        for (g in lay.gates) {
            if (abs(g.x - camX) > vw / 2f + 220f || abs(g.y - camY) > vh / 2f + 220f) continue
            // portal swirl arcs
            stroke(alpha(lay.theme.gateGlow, 140), 2f)
            for (k in 0..2) { val a0 = time * 70f + k * 120f; rf.set(g.x - 44f, g.y - 44f, g.x + 44f, g.y + 44f); canvas.drawArc(rf, a0, 50f, false, p) }
        }
    }

    // ------------------------------------------------------------------ GRAVEYARD
    private fun gySolid(s: Array<BooleanArray>, tx: Int, ty: Int) = tx < 0 || ty < 0 || ty >= s.size || tx >= s[0].size || s[ty][tx]

    fun graveyardFloor(canvas: Canvas, camX: Float, camY: Float, vw: Float, vh: Float, time: Float, solid: Array<BooleanArray>, cobble: Array<BooleanArray>) {
        val H = solid.size; val W = solid[0].size
        val x0 = maxOf(0, floor((camX - vw / 2f) / T).toInt() - 1); val x1 = minOf(W - 1, floor((camX + vw / 2f) / T).toInt() + 1)
        val y0 = maxOf(0, floor((camY - vh / 2f) / T).toInt() - 1); val y1 = minOf(H - 1, floor((camY + vh / 2f) / T).toInt() + 1)
        for (ty in y0..y1) for (tx in x0..x1) {
            val l = tx * T; val t = ty * T
            val h = h2(tx, ty, 5)
            if (cobble[ty][tx]) {
                // stone brick courses + top highlight on cobble walls
                stroke(argb(70, 0, 0, 0), 1.3f)
                canvas.drawLine(l, t + 20f, l + T, t + 20f, p); canvas.drawLine(l, t + 40f, l + T, t + 40f, p)
                val o = if (ty % 2 == 0) 0f else 15f
                canvas.drawLine(l + 15f + o, t, l + 15f + o, t + 20f, p); canvas.drawLine(l + 30f - o, t + 20f, l + 30f - o, t + 40f, p); canvas.drawLine(l + 15f + o, t + 40f, l + 15f + o, t + T, p)
                if (!gySolid(solid, tx, ty + 1)) { fill(argb(120, 0, 0, 0)); canvas.drawRect(l, t + T - 8f, l + T, t + T, p); for (k in 0..2) { fill(argb(55 - k * 16, 0, 0, 0)); canvas.drawRect(l, t + T + k * 6f, l + T, t + T + 6f + k * 6f, p) } }
                if (h % 3 == 0) { fill(argb(80, 70, 110, 50)); canvas.drawCircle(l + 10f + (h shr 4) % 40, t + 44f, 5f, p) }
                continue
            }
            if (solid[ty][tx]) continue
            // soft mottled grass patches
            when (h % 5) {
                0 -> { fill(argb(18, 200, 230, 120)); canvas.drawCircle(l + 14f + (h shr 4) % 32, t + 14f + (h shr 9) % 32, 18f, p) }
                1 -> { fill(argb(20, 10, 30, 10)); canvas.drawCircle(l + 14f + (h shr 4) % 32, t + 14f + (h shr 9) % 32, 16f, p) }
            }
            if (h % 6 == 0) { // pebbles
                fill(argb(120, 150, 150, 140)); canvas.drawCircle(l + 10f + (h shr 3) % 40, t + 10f + (h shr 8) % 40, 2.4f, p)
                fill(argb(90, 200, 200, 190)); canvas.drawCircle(l + 14f + (h shr 3) % 40, t + 9f + (h shr 8) % 40, 1.2f, p)
            }
            if (h % 11 == 0) { // clover cluster
                fill(argb(150, 110, 170, 70)); val cx = l + 30f; val cy = t + 30f
                canvas.drawCircle(cx - 3f, cy, 3f, p); canvas.drawCircle(cx + 3f, cy, 3f, p); canvas.drawCircle(cx, cy - 3f, 3f, p)
            }
            // AO under walls / foliage / trees
            for (k in 0..2) {
                fill(argb(62 - k * 19, 0, 0, 0)); val d0 = k * 5f; val d1 = d0 + 5f
                if (gySolid(solid, tx, ty - 1)) canvas.drawRect(l, t + d0, l + T, t + d1, p)
                if (gySolid(solid, tx, ty + 1)) canvas.drawRect(l, t + T - d1, l + T, t + T - d0, p)
                if (gySolid(solid, tx - 1, ty)) canvas.drawRect(l + d0, t, l + d1, t + T, p)
                if (gySolid(solid, tx + 1, ty)) canvas.drawRect(l + T - d1, t, l + T - d0, t + T, p)
            }
        }
    }

    // ------------------------------------------------------------------ DARK FOREST
    fun darkForestFloor(canvas: Canvas, camX: Float, camY: Float, vw: Float, vh: Float, time: Float) {
        val s = DarkForestMap.solid
        val H = s.size; val W = s[0].size
        val x0 = maxOf(0, floor((camX - vw / 2f) / T).toInt() - 1); val x1 = minOf(W - 1, floor((camX + vw / 2f) / T).toInt() + 1)
        val y0 = maxOf(0, floor((camY - vh / 2f) / T).toInt() - 1); val y1 = minOf(H - 1, floor((camY + vh / 2f) / T).toInt() + 1)
        for (ty in y0..y1) for (tx in x0..x1) {
            if (s[ty][tx]) continue
            val l = tx * T; val t = ty * T
            val h = h2(tx, ty, 7)
            when (h % 5) {
                0 -> { fill(argb(22, 120, 170, 110)); canvas.drawCircle(l + 14f + (h shr 4) % 32, t + 14f + (h shr 9) % 32, 18f, p) }
                1 -> { fill(argb(26, 0, 10, 5)); canvas.drawCircle(l + 14f + (h shr 4) % 32, t + 14f + (h shr 9) % 32, 16f, p) }
            }
            if (h % 7 == 0) { // fern
                stroke(argb(140, 60, 120, 70), 1.5f); val fx = l + 12f + (h shr 3) % 36; val fy = t + 20f + (h shr 8) % 30
                canvas.drawLine(fx, fy, fx, fy - 12f, p); canvas.drawLine(fx, fy - 5f, fx - 6f, fy - 9f, p); canvas.drawLine(fx, fy - 5f, fx + 6f, fy - 9f, p); canvas.drawLine(fx, fy - 9f, fx - 5f, fy - 13f, p); canvas.drawLine(fx, fy - 9f, fx + 5f, fy - 13f, p)
            }
            if (h % 9 == 0) { // fallen leaves
                fill(argb(150, 150, 100, 40)); rf.set(l + 20f, t + 36f, l + 28f, t + 40f); canvas.drawOval(rf, p)
                fill(argb(150, 120, 70, 30)); rf.set(l + 30f, t + 40f, l + 37f, t + 44f); canvas.drawOval(rf, p)
            }
            if (h % 13 == 0) { // glowing mushroom
                val tw = 0.5f + 0.5f * sin(time * 1.5f + h % 20)
                glow(canvas, l + 30f, t + 30f, 14f, 0x66FFCC, (30 + 30 * tw).toInt())
                fill(argb(230, 120, 240, 210)); rf.set(l + 25f, t + 25f, l + 35f, t + 32f); canvas.drawOval(rf, p)
            }
            for (k in 0..2) {
                fill(argb(66 - k * 20, 0, 0, 0)); val d0 = k * 5f; val d1 = d0 + 5f
                if (gySolid(s, tx, ty - 1)) canvas.drawRect(l, t + d0, l + T, t + d1, p)
                if (gySolid(s, tx, ty + 1)) canvas.drawRect(l, t + T - d1, l + T, t + T - d0, p)
                if (gySolid(s, tx - 1, ty)) canvas.drawRect(l + d0, t, l + d1, t + T, p)
                if (gySolid(s, tx + 1, ty)) canvas.drawRect(l + T - d1, t, l + T - d0, t + T, p)
            }
        }
    }

    // ------------------------------------------------------------------ ATMOSPHERE (screen space, subtle)
    fun atmosphere(canvas: Canvas, w: Float, h: Float, time: Float, map: ArenaMap) {
        val m = map.ordinal
        val n = 34
        for (i in 0 until n) {
            val hsh = h2(i, 3, 41)
            val speed = 8f + (hsh % 14)
            val drift = sin(time * 0.6f + i) * 18f
            var x = ((hsh % 1000) / 1000f * w + drift + time * (if (m == 4) 14f else 4f)) % w
            if (x < 0f) x += w
            val y: Float
            val col: Int
            val r: Float
            when (m) {
                4 -> { y = ((hsh shr 10) % 1000 / 1000f * h + time * speed * 2.2f) % h; col = argb(120, 240, 248, 255); r = 1.6f + (i % 3) * 0.6f }   // snow
                6 -> { y = h - (((hsh shr 10) % 1000 / 1000f * h + time * speed * 2.5f) % h); col = argb(150, 255, 150 + (i % 3) * 30, 50); r = 1.5f + (i % 2) }   // embers
                5 -> { y = ((hsh shr 10) % 1000 / 1000f * h + sin(time * 0.4f + i) * 20f + h) % h; val tw = 0.5f + 0.5f * sin(time * 2f + i); col = argb((40 + 110 * tw).toInt(), 170, 255, 170); r = 1.8f }   // fireflies
                7 -> { y = ((hsh shr 10) % 1000 / 1000f * h - time * speed * 0.5f + h * 4f) % h; val tw = 0.5f + 0.5f * sin(time * 1.5f + i); col = argb((40 + 100 * tw).toInt(), 200, 220, 255); r = 1.6f }   // moonlight motes
                1 -> { y = ((hsh shr 10) % 1000 / 1000f * h + time * speed * 0.8f) % h; val tw = 0.5f + 0.5f * sin(time * 2.4f + i); col = argb((30 + 120 * tw).toInt(), 170, 255, 190); r = 1.7f }   // dark forest fireflies
                0 -> { y = ((hsh shr 10) % 1000 / 1000f * h + time * speed * 0.6f) % h; col = argb(70, 210, 220, 240); r = 1.3f }   // graveyard mist motes
                else -> { y = ((hsh shr 10) % 1000 / 1000f * h + time * speed * 0.5f) % h; col = argb(70, 255, 230, 170); r = 1.4f }   // dust motes
            }
            if (r > 2f) { fill(alpha(col, 40)); canvas.drawCircle(x, y, r * 2.2f, p) }
            fill(col); canvas.drawCircle(x, y, r, p)
        }
        // soft edge vignette
        val vc = when (m) { 6 -> argb(46, 40, 8, 0); 4 -> argb(40, 10, 20, 40); 7 -> argb(44, 8, 10, 36); 5 -> argb(44, 0, 20, 18); else -> argb(44, 0, 0, 10) }
        fill(vc)
        val b = 26f
        canvas.drawRect(0f, 0f, w, b, p); canvas.drawRect(0f, h - b, w, h, p)
        canvas.drawRect(0f, b, b, h - b, p); canvas.drawRect(w - b, b, w, h - b, p)
        fill(alpha(vc, ((vc ushr 24) / 2)))
        canvas.drawRect(0f, b, w, b + 22f, p); canvas.drawRect(0f, h - b - 22f, w, h - b, p)
    }
}
