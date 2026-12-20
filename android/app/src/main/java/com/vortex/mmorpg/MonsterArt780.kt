package com.vortex.mmorpg

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * v7.80 art for the five set-piece bosses (and the void spawn), on an ArtCanvas around the boss's centre (0, 0),
 * like MonsterArt779: the game and the previews draw the same thing. face +1 right / -1 left, act 0..1 wind-up.
 * state: Lich King 1 = shielded on his throne; Void Horror 1 = pulling.
 */
object MonsterArt780 {
    const val REAPER = 9; const val LICH_KING = 10; const val BAT_QUEEN = 11; const val BONE_DRAGON = 12; const val VOID_HORROR = 13; const val VOID_SPAWN = 14

    private var fl = false
    private var F = 1f
    private fun rgb(r: Int, g: Int, b: Int, a: Int = 255) = (a.coerceIn(0, 255) shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
    private fun k(c: Int): Int {
        if (!fl) return c
        val a = c ushr 24; val r = (c shr 16) and 255; val g = (c shr 8) and 255; val b = c and 255
        return rgb(r + (255 - r) * 7 / 10, g + (255 - g) * 7 / 10, b + (255 - b) * 7 / 10, a)
    }
    private fun al(c: Int, a: Int) = (a.coerceIn(0, 255) shl 24) or (c and 0xFFFFFF)
    private fun glow(c: ArtCanvas, x: Float, y: Float, r: Float, col: Int, a: Int, n: Int = 4) {
        for (i in 0 until n) { val f = 1f - i.toFloat() / n; c.disc(x, y, r * f, al(col, a / n + i * a / (n * 3))) }
    }
    private fun L(c: ArtCanvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, col: Int) = c.line(F * x1, y1, F * x2, y2, w, k(col))
    private fun D(c: ArtCanvas, x: Float, y: Float, r: Float, col: Int) = c.disc(F * x, y, r, k(col))
    private fun O(c: ArtCanvas, l: Float, t: Float, r: Float, b: Float, col: Int) { val a = F * l; val bb = F * r; c.oval(min(a, bb), t, max(a, bb), b, k(col)) }
    private fun P(c: ArtCanvas, col: Int, vararg p: Float) { val q = p.copyOf(); var i = 0; while (i < q.size) { q[i] *= F; i += 2 }; c.poly(q, k(col)) }
    private fun G(c: ArtCanvas, x: Float, y: Float, r: Float, col: Int, a: Int, n: Int = 4) = glow(c, F * x, y, r, col, a, n)
    private fun ball(c: ArtCanvas, x: Float, y: Float, r: Float, dark: Int, mid: Int, lite: Int) {
        D(c, x, y, r, dark); D(c, x - r * 0.12f, y - r * 0.12f, r * 0.82f, mid); D(c, x - r * 0.32f, y - r * 0.36f, r * 0.38f, lite)
    }
    private fun skull(c: ArtCanvas, x: Float, y: Float, r: Float, bone: Int, eye: Int) {
        ball(c, x, y, r, rgb(0x8A, 0x84, 0x70), bone, rgb(0xFF, 0xFC, 0xF0))
        P(c, bone, x - r * 0.55f, y + r * 0.5f, x + r * 0.75f, y + r * 0.45f, x + r * 0.6f, y + r * 1.05f, x - r * 0.35f, y + r * 1.05f)
        G(c, x + r * 0.22f, y - r * 0.05f, r * 0.9f, eye, 150, 3)
        D(c, x - r * 0.12f, y, r * 0.24f, rgb(0x10, 0x08, 0x08)); D(c, x + r * 0.5f, y, r * 0.22f, rgb(0x10, 0x08, 0x08))
        D(c, x - r * 0.12f, y, r * 0.12f, eye); D(c, x + r * 0.5f, y, r * 0.11f, eye)
        for (i in 0..3) L(c, x - r * 0.3f + i * r * 0.28f, y + r * 0.62f, x - r * 0.3f + i * r * 0.28f, y + r * 0.95f, 1.2f, rgb(0x40, 0x38, 0x30))
    }

    fun draw(c: ArtCanvas, kind: Int, face: Float, t: Float, flash: Boolean, act: Float = 0f, state: Int = 0) {
        fl = flash; F = if (face < 0f) -1f else 1f
        when (kind) {
            REAPER -> reaper(c, t, act)
            LICH_KING -> lichKing(c, t, act, state)
            BAT_QUEEN -> batQueen(c, t, act)
            BONE_DRAGON -> boneDragon(c, t, act)
            VOID_HORROR -> voidHorror(c, t, act, state)
            else -> voidSpawn(c, t, act)
        }
        fl = false; F = 1f
    }

    // ---------------------------------------------------------------- the Grim Reaper
    private fun reaper(c: ArtCanvas, t: Float, act: Float) {
        val robe = rgb(0x14, 0x12, 0x18); val robeL = rgb(0x34, 0x30, 0x3C); val robeD = rgb(0x06, 0x05, 0x08)
        val grn = rgb(0x70, 0xFF, 0x90)
        val hov = sin(t * 1.5f) * 3f - 6f
        glow(c, 0f, -30f, 90f, rgb(0x40, 0xC0, 0x70), 45, 5)
        // the scythe behind: a long haft and a curved blade, raised with the wind-up
        val sw = act * 1.3f
        val a = -1.15f - sw
        val hx0 = -24f; val hy0 = 34f + hov
        val hx1 = hx0 + cos(a) * 150f; val hy1 = hy0 + sin(a) * 150f
        L(c, hx0, hy0, hx1, hy1, 5f, rgb(0x3A, 0x2A, 0x1E)); L(c, hx0, hy0, hx1, hy1, 1.6f, rgb(0x6A, 0x52, 0x3A))
        // a big curved blade: from the haft top, sweeping forward and down to a point
        val bl = ArrayList<Float>(); val bl2 = ArrayList<Float>()
        val n = 12
        fun pt(list: ArrayList<Float>, s: Float, rr: Float) { val ang = a + 0.25f + s * 1.9f; list.add(hx1 + cos(ang) * rr); list.add(hy1 + sin(ang) * rr * 0.8f) }
        for (i in 0..n) { val s = i.toFloat() / n; pt(bl, s, 12f + 78f * s) }
        for (i in n downTo 0) { val s = i.toFloat() / n; pt(bl, s, max(4f, 12f + 78f * s - 30f * (1f - s))) }
        for (i in 0..n) { val s = i.toFloat() / n; pt(bl2, s, 12f + 78f * s) }
        for (i in n downTo 0) { val s = i.toFloat() / n; pt(bl2, s, max(4f, 12f + 78f * s - 7f * (1f - s))) }
        P(c, rgb(0x6A, 0x70, 0x7A), *bl.toFloatArray())
        P(c, rgb(0xE0, 0xE8, 0xF0), *bl2.toFloatArray())
        G(c, hx1 + 30f, hy1 + 12f, 26f, grn, 70, 3)
        // robe: tattered, floating
        P(c, robeD, -20f, -60f + hov, 20f, -60f + hov, 34f, 36f + hov, 24f, 30f + hov, 18f, 46f + hov, 8f, 34f + hov, -2f, 48f + hov, -12f, 34f + hov, -22f, 44f + hov, -34f, 34f + hov)
        P(c, robe, -18f, -58f + hov, 18f, -58f + hov, 30f, 32f + hov, -30f, 32f + hov)
        P(c, robeL, -14f, -56f + hov, -5f, -56f + hov, -14f, 30f + hov, -26f, 30f + hov)
        for (i in 0 until 5) { val s = (t * 0.5f + i * 0.2f) % 1f; D(c, -24f + i * 12f, 40f + hov + s * 14f, 4f * (1f - s), rgb(0x30, 0x40, 0x34, (160 * (1f - s)).toInt())) }
        // hood and skull
        val hy = -72f + hov
        ball(c, 0f, hy, 18f, robeD, robe, robeL)
        P(c, robe, -16f, hy - 6f, -4f, hy - 30f, 12f, hy - 10f)
        O(c, -10f, hy - 8f, 14f, hy + 14f, rgb(0x02, 0x02, 0x04))
        skull(c, 3f, hy + 1f, 9f, rgb(0xE6, 0xDE, 0xC6), grn)
        // bony arm holding the haft, and the green lantern
        L(c, 10f, -40f + hov, -6f, 0f + hov, 8f, robe); D(c, -8f, 2f + hov, 3.5f, rgb(0xE6, 0xDE, 0xC6))
        val lx = 30f; val ly = -6f + hov + sin(t * 2f) * 3f
        L(c, 12f, -42f + hov, lx, ly - 22f, 8f, robe); L(c, lx, ly - 22f, lx, ly - 14f, 1.4f, rgb(0x50, 0x50, 0x50))
        G(c, lx, ly, 34f, grn, 150, 4)
        c.box(F * lx - 8f, ly - 14f, F * lx + 8f, ly + 10f, k(rgb(0x26, 0x2A, 0x26)))
        c.box(F * lx - 6f, ly - 11f, F * lx + 6f, ly + 7f, k(rgb(0x90, 0xFF, 0xA8, 220)))
        D(c, lx, ly - 2f, 3.4f, rgb(0xF0, 0xFF, 0xF0))
        L(c, lx - 8f, ly - 14f, lx + 8f, ly - 14f, 2f, rgb(0x40, 0x44, 0x40)); L(c, lx - 8f, ly + 10f, lx + 8f, ly + 10f, 2f, rgb(0x40, 0x44, 0x40))
    }

    // ---------------------------------------------------------------- the Lich King
    private fun lichKing(c: ArtCanvas, t: Float, act: Float, state: Int) {
        val robe = rgb(0x2A, 0x4A, 0x8A); val robeL = rgb(0x6A, 0x9A, 0xE0); val robeD = rgb(0x10, 0x1C, 0x3E)
        val ice = rgb(0xB0, 0xE8, 0xFF); val gold = rgb(0xE8, 0xC8, 0x50)
        val bob = sin(t * 1.4f) * 2f
        glow(c, 0f, -40f, 100f, rgb(0x90, 0xD0, 0xFF), 55, 5)
        // cape
        P(c, robeD, -30f, -60f + bob, 30f, -60f + bob, 44f, 40f, -44f, 40f)
        // robe with white fur trim
        P(c, robe, -20f, -58f + bob, 20f, -58f + bob, 32f, 36f, -32f, 36f)
        P(c, robeL, -16f, -56f + bob, -6f, -56f + bob, -14f, 34f, -26f, 34f)
        O(c, -34f, 30f, 34f, 42f, rgb(0xEE, 0xF4, 0xFF))
        for (i in 0..6) D(c, -30f + i * 10f, 36f, 3f, rgb(0xFF, 0xFF, 0xFF))
        P(c, rgb(0xEE, 0xF4, 0xFF), -28f, -60f + bob, 28f, -60f + bob, 20f, -48f + bob, -20f, -48f + bob)
        L(c, 0f, -46f + bob, 0f, 30f, 3f, gold)
        D(c, 0f, -30f + bob, 5f, gold); D(c, 0f, -30f + bob, 3f, rgb(0x40, 0xA0, 0xFF))
        // pauldrons with ice spikes
        for (s in listOf(-1f, 1f)) { ball(c, s * 26f, -54f + bob, 11f, robeD, robe, robeL); P(c, ice, s * 22f, -62f + bob, s * 34f, -84f + bob, s * 32f, -58f + bob) }
        // the staff with a floating ice shard
        val sx = 38f + act * 4f; val top = -110f - act * 10f + bob
        L(c, sx, 40f, sx, top, 4f, rgb(0xC8, 0xD8, 0xE8)); L(c, sx - 1f, 40f, sx - 1f, top, 1.4f, rgb(0xFF, 0xFF, 0xFF))
        G(c, sx, top - 14f, 30f + act * 14f, rgb(0x80, 0xD0, 0xFF), 170, 4)
        P(c, ice, sx, top - 34f, sx + 8f, top - 14f, sx, top + 2f, sx - 8f, top - 14f)
        P(c, rgb(0xFF, 0xFF, 0xFF, 220), sx, top - 30f, sx + 3f, top - 14f, sx, top - 4f)
        L(c, 12f, -50f + bob, sx - 2f, -36f + bob, 9f, robe); D(c, sx - 1f, -36f + bob, 4f, rgb(0xD8, 0xE0, 0xE8))
        L(c, -12f, -50f + bob, -30f, -26f + bob - act * 16f, 9f, robe)
        G(c, -32f, -22f + bob - act * 16f, 16f + act * 10f, rgb(0x90, 0xD8, 0xFF), 170, 3); D(c, -32f, -22f + bob - act * 16f, 3.5f, rgb(0xD8, 0xE0, 0xE8))
        // the head: a crowned skull with blue-white eyes
        val hy = -78f + bob
        skull(c, 2f, hy, 13f, rgb(0xEE, 0xF2, 0xFA), rgb(0x9A, 0xE0, 0xFF))
        // the crown: gold with ice spires and gems
        c.box(F * -12f - (if (F < 0) 4f else 0f), hy - 16f, F * 16f + (if (F < 0) 0f else 0f), hy - 9f, k(gold))
        for (i in 0..4) { val x = -12f + i * 7f; P(c, gold, x - 3f, hy - 15f, x, hy - 30f - (if (i == 2) 8f else 0f), x + 3f, hy - 15f); D(c, x, hy - 12f, 1.8f, if (i % 2 == 0) rgb(0x40, 0xA0, 0xFF) else rgb(0xC0, 0x40, 0x60)) }
        G(c, 2f, hy - 28f, 14f, rgb(0xFF, 0xF0, 0xA0), 90, 3)
        if (state == 1) {   // the throne's ice shield
            for (i in 0..2) c.ring(0f, -30f, 74f + i * 6f + sin(t * 4f + i) * 2f, 3f - i * 0.8f, k(rgb(0xB0, 0xE8, 0xFF, 200 - i * 50)))
            c.disc(0f, -30f, 72f, k(rgb(0xA0, 0xE0, 0xFF, 50)))
            for (i in 0..5) { val a = t * 0.8f + i * 1.047f; c.poly(floatArrayOf(cos(a) * 60f, -30f + sin(a) * 60f, cos(a + 0.12f) * 80f, -30f + sin(a + 0.12f) * 80f, cos(a + 0.24f) * 60f, -30f + sin(a + 0.24f) * 60f), k(rgb(0xE0, 0xF8, 0xFF, 200))) }
        }
    }

    // ---------------------------------------------------------------- the Bat Queen
    private fun batQueen(c: ArtCanvas, t: Float, act: Float) {
        val fur = rgb(0x3A, 0x22, 0x46); val furL = rgb(0x6A, 0x46, 0x7A); val furD = rgb(0x18, 0x0C, 0x1E)
        val mem = rgb(0x5A, 0x2E, 0x5E, 225); val memD = rgb(0x2A, 0x12, 0x30, 235)
        val fly = sin(t * 5f) * 8f - 40f
        val flap = sin(t * 5f) * 0.35f
        // shadow far below (she flies)
        c.oval(-50f, 30f, 50f, 46f, rgb(0, 0, 0, 70))
        glow(c, 0f, fly, 120f, rgb(0xB0, 0x40, 0xC0), 40, 5)
        for (s in listOf(-1f, 1f)) {
            val sx = s * 16f; val sy = fly - 8f
            val tipA = -0.5f + flap - act * 0.4f
            val ex = sx + s * cos(tipA) * 120f; val ey = sy + sin(tipA) * 90f - 30f
            // finger bones and membrane
            val f1x = sx + s * 70f; val f1y = sy + 40f + flap * 20f
            val f2x = sx + s * 110f; val f2y = sy + 30f + flap * 25f
            c.poly(floatArrayOf(sx, sy, ex, ey, f2x, f2y, sx + s * 92f, sy + 34f, f1x, f1y, sx + s * 46f, sy + 34f, sx + s * 26f, sy + 30f), k(memD))
            c.poly(floatArrayOf(sx, sy + 2f, ex - s * 6f, ey + 8f, f2x - s * 8f, f2y - 4f, f1x, f1y - 6f, sx + s * 22f, sy + 22f), k(mem))
            c.line(sx, sy, ex, ey, 3.4f, k(furD)); c.line(sx + s * 60f, sy - 16f, f1x, f1y, 2.2f, k(furD)); c.line(sx + s * 80f, sy - 22f, f2x, f2y, 2.2f, k(furD))
            c.disc(ex, ey, 3f, k(rgb(0xD8, 0xD0, 0xC0)))
        }
        // body
        ball(c, 0f, fly + 4f, 26f, furD, fur, furL)
        O(c, -14f, fly - 4f, 14f, fly + 26f, furL)
        // head with huge ears, red eyes, fangs and a small bone crown
        val hy = fly - 30f
        P(c, furD, -14f, hy - 4f, -26f, hy - 38f, -4f, hy - 10f); P(c, furD, 14f, hy - 4f, 26f, hy - 38f, 4f, hy - 10f)
        P(c, rgb(0xC0, 0x70, 0x90), -13f, hy - 8f, -22f, hy - 32f, -7f, hy - 11f); P(c, rgb(0xC0, 0x70, 0x90), 13f, hy - 8f, 22f, hy - 32f, 7f, hy - 11f)
        ball(c, 0f, hy, 16f, furD, fur, furL)
        G(c, 0f, hy - 2f, 18f, rgb(0xFF, 0x30, 0x40), 140, 3)
        D(c, -6f, hy - 2f, 3.2f, rgb(0xFF, 0x40, 0x40)); D(c, 6f, hy - 2f, 3.2f, rgb(0xFF, 0x40, 0x40))
        val mo = act * 8f
        O(c, -7f, hy + 5f, 7f, hy + 10f + mo, rgb(0x30, 0x06, 0x10))
        P(c, rgb(0xFF, 0xFF, 0xF0), -5f, hy + 5f, -3f, hy + 5f, -4f, hy + 11f); P(c, rgb(0xFF, 0xFF, 0xF0), 3f, hy + 5f, 5f, hy + 5f, 4f, hy + 11f)
        for (i in 0..2) P(c, rgb(0xE6, 0xDE, 0xC6), -8f + i * 8f - 3f, hy - 14f, -8f + i * 8f, hy - 24f - (if (i == 1) 4f else 0f), -8f + i * 8f + 3f, hy - 14f)
        if (act > 0f) for (i in 0..2) c.ring(F * 10f, hy + 6f, 18f + i * 14f + act * 20f, 2f, k(rgb(0xFF, 0x80, 0xC0, (180 * act).toInt() - i * 40)))
    }

    // ---------------------------------------------------------------- the Bone Dragon
    private fun boneDragon(c: ArtCanvas, t: Float, act: Float) {
        val bone = rgb(0xE2, 0xDA, 0xC0); val boneD = rgb(0x8A, 0x82, 0x68); val boneL = rgb(0xFF, 0xFA, 0xEA)
        val grn = rgb(0x70, 0xFF, 0x60)
        val br = sin(t * 1.2f) * 3f
        glow(c, 0f, -20f, 140f, rgb(0x50, 0xC0, 0x50), 40, 5)
        // tail behind
        var px = -40f; var py = 20f
        for (i in 1..9) { val x = -40f - i * 13f; val y = 20f + sin(t * 2f + i * 0.6f) * 6f + i * 2f; L(c, px, py, x, y, 7f - i * 0.5f, bone); D(c, x, y, 4f - i * 0.25f, boneL); px = x; py = y }
        P(c, boneD, px, py - 6f, px - 18f, py, px, py + 6f)
        // wings: bone frames with tattered green-tinted membrane
        for (s in listOf(-1f, 1f)) {
            val wx = s * 10f; val wy = -40f + br
            val up = 0.6f + sin(t * 1.4f) * 0.1f + act * 0.3f
            val ex = wx + s * 130f; val ey = wy - 90f * up
            c.poly(floatArrayOf(F * wx, wy, F * ex, ey, F * (wx + s * 150f), wy + 10f, F * (wx + s * 120f), wy + 30f, F * (wx + s * 90f), wy + 20f, F * (wx + s * 60f), wy + 40f, F * (wx + s * 30f), wy + 30f), k(rgb(0x3A, 0x5A, 0x34, 120)))
            c.line(F * wx, wy, F * ex, ey, 5f, k(bone))
            for (j in 0..3) { val fx = wx + s * (30f + j * 30f); c.line(F * (wx + (ex - wx) * (0.4f + j * 0.15f)), wy + (ey - wy) * (0.4f + j * 0.15f), F * fx, wy + 30f + (if (j % 2 == 0) 10f else 0f), 2.4f, k(boneD)) }
            c.disc(F * ex, ey, 4f, k(boneL))
        }
        // legs
        for (s in listOf(-1f, 1f)) { L(c, s * 22f, 0f, s * 30f, 22f, 6f, boneD); L(c, s * 30f, 22f, s * 26f, 36f, 5f, bone); for (j in -1..1) L(c, s * 26f, 36f, s * 26f + j * 5f, 42f, 2f, boneL) }
        // ribcage with a green heart-fire
        G(c, 0f, -14f + br, 34f, grn, 150, 4)
        D(c, 0f, -14f + br, 8f, rgb(0xC0, 0xFF, 0xA0, 220))
        L(c, -36f, -30f + br, 30f, -36f + br, 7f, bone)
        for (i in 0..5) { val x = -28f + i * 11f; L(c, x, -32f + br, x - 6f, -4f + br, 3.4f, bone); L(c, x - 6f, -4f + br, x + 2f, 6f + br, 3f, boneD) }
        // neck and skull
        var nx = 30f; var ny = -36f + br
        for (i in 1..6) { val x = 30f + i * 8f; val y = -36f - i * 10f + br + sin(t * 1.8f + i * 0.5f) * 2f; L(c, nx, ny, x, y, 7f, bone); D(c, x, y, 4.5f, boneL); nx = x; ny = y }
        val hx = nx + 10f; val hy = ny - 6f
        val jaw = act * 14f
        P(c, bone, hx - 16f, hy - 12f, hx + 6f, hy - 18f, hx + 44f, hy - 6f, hx + 46f, hy + 2f, hx + 4f, hy + 4f, hx - 14f, hy + 8f)
        P(c, boneD, hx - 10f, hy + 4f, hx + 40f, hy + 4f + jaw, hx + 36f, hy + 10f + jaw, hx - 8f, hy + 12f)
        for (i in 0..3) { P(c, boneL, hx + 12f + i * 8f, hy + 2f, hx + 15f + i * 8f, hy + 2f, hx + 13.5f + i * 8f, hy + 7f); P(c, boneL, hx + 12f + i * 8f, hy + 5f + jaw, hx + 15f + i * 8f, hy + 5f + jaw, hx + 13.5f + i * 8f, hy + jaw) }
        P(c, boneD, hx - 8f, hy - 12f, hx - 26f, hy - 34f, hx - 2f, hy - 16f); P(c, boneD, hx, hy - 14f, hx - 12f, hy - 40f, hx + 8f, hy - 17f)
        G(c, hx + 10f, hy - 6f, 14f, grn, 170, 3); D(c, hx + 10f, hy - 6f, 3.6f, rgb(0xC0, 0xFF, 0xA0))
        if (jaw > 3f) G(c, hx + 46f, hy + 4f + jaw / 2f, 16f + act * 14f, grn, 180, 3)
    }

    // ---------------------------------------------------------------- the Void Horror
    private fun voidHorror(c: ArtCanvas, t: Float, act: Float, state: Int) {
        val skin = rgb(0x2A, 0x14, 0x40); val skinL = rgb(0x6A, 0x3A, 0x9A); val skinD = rgb(0x0C, 0x04, 0x18)
        val glowC = rgb(0xB0, 0x60, 0xFF)
        glow(c, 0f, -20f, 170f, glowC, if (state == 1) 120 else 60, 6)
        // tentacles reaching out of the portal
        for (i in 0 until 6) {
            val base = i * 1.047f + 0.3f
            val reach = 120f + 30f * sin(t * 0.9f + i) + act * 40f
            var lx = 0f; var ly = 0f
            for (j in 1..12) {
                val s = j / 12f
                val a = base + sin(t * 1.6f + i * 1.3f + s * 4f) * 0.6f * s
                val x = cos(a) * reach * s; val y = sin(a) * reach * s * 0.7f - s * 30f
                val w = 18f * (1f - s * 0.8f)
                c.line(lx, ly, x, y, w + 4f, k(skinD)); c.line(lx, ly, x, y, w, k(skin))
                if (j % 3 == 0) c.disc(x, y - w * 0.2f, w * 0.25f, k(rgb(0xE0, 0x90, 0xFF, 220)))
                lx = x; ly = y
            }
        }
        // the body: a heaving mass with a great eye and a maw
        ball(c, 0f, -40f, 46f, skinD, skin, skinL)
        for (i in 0..5) { val a = i * 1.047f + t * 0.3f; D(c, cos(a) * 30f, -40f + sin(a) * 26f, 5f, rgb(0x9A, 0x50, 0xE0, 160)) }
        val look = sin(t * 0.7f) * 4f
        O(c, -24f, -66f, 24f, -34f, rgb(0xF0, 0xE0, 0xA0))
        G(c, look, -50f, 22f, rgb(0xFF, 0xD0, 0x40), 120, 3)
        D(c, look, -50f, 10f, rgb(0xC0, 0x20, 0x60)); O(c, look - 2.5f, -59f, look + 2.5f, -41f, rgb(0x10, 0x00, 0x10))
        val mo = 6f + act * 12f
        O(c, -20f, -24f, 20f, -24f + mo, rgb(0x10, 0x00, 0x14))
        for (i in 0..5) { val x = -16f + i * 6.4f; P(c, rgb(0xF0, 0xE8, 0xFF), x - 2f, -24f, x + 2f, -24f, x, -18f) }
        if (state == 1) for (i in 0..2) c.ring(0f, -40f, 56f + i * 10f + sin(t * 8f + i) * 3f, 2.5f, k(rgb(0xFF, 0x80, 0xE0, 180 - i * 50)))
    }

    private fun voidSpawn(c: ArtCanvas, t: Float, act: Float) {
        val sk = rgb(0x30, 0x16, 0x48)
        for (i in 0..4) { val a = i * 1.256f + sin(t * 4f + i) * 0.3f; L(c, 0f, 4f, cos(a) * 22f, 10f + sin(a) * 10f, 5f, rgb(0x14, 0x06, 0x22)) }
        ball(c, 0f, -2f, 16f, rgb(0x0C, 0x04, 0x18), sk, rgb(0x7A, 0x4A, 0xAA))
        G(c, 4f, -4f, 12f, rgb(0xFF, 0xD0, 0x40), 140, 3)
        D(c, 4f, -4f, 5f, rgb(0xF0, 0xE0, 0xA0)); D(c, 5f, -4f, 2.4f, rgb(0xC0, 0x20, 0x60))
        if (act > 0f) c.ring(0f, 0f, 20f + act * 10f, 2f, k(rgb(0xC0, 0x80, 0xFF, 160)))
    }

    // ================================================================ tells (world coordinates)
    private fun dashed(c: ArtCanvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, col: Int, dash: Float = 22f) {
        val dx = x2 - x1; val dy = y2 - y1; val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        var s = 0f
        while (s < d) { val e = min(d, s + dash * 0.6f); c.line(x1 + dx / d * s, y1 + dy / d * s, x1 + dx / d * e, y1 + dy / d * e, w, col); s += dash }
    }
    private fun band(c: ArtCanvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, col: Int, prog: Float) {
        val dx = x2 - x1; val dy = y2 - y1; val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        val nx = -dy / d * w / 2f; val ny = dx / d * w / 2f
        c.poly(floatArrayOf(x1 + nx, y1 + ny, x2 + nx, y2 + ny, x2 - nx, y2 - ny, x1 - nx, y1 - ny), al(col, 50))
        val px = x1 + dx * prog; val py = y1 + dy * prog
        c.poly(floatArrayOf(x1 + nx, y1 + ny, px + nx, py + ny, px - nx, py - ny, x1 - nx, y1 - ny), al(col, 90))
        c.line(x1 + nx, y1 + ny, x2 + nx, y2 + ny, 3f, al(col, 220)); c.line(x1 - nx, y1 - ny, x2 - nx, y2 - ny, 3f, al(col, 220))
    }
    private fun zone(c: ArtCanvas, x: Float, y: Float, r: Float, col: Int, prog: Float, t: Float) {
        c.disc(x, y, r, al(col, 50)); c.disc(x, y, r * prog, al(col, 80))
        c.ring(x, y, r, 4f, al(col, 220)); c.ring(x, y, r + 6f + sin(t * 12f) * 3f, 1.6f, al(col, 140))
    }
    private fun cone(c: ArtCanvas, x: Float, y: Float, aim: Float, r: Float, half: Float, col: Int, prog: Float) {
        val n = 14
        val pts = ArrayList<Float>(); pts.add(x); pts.add(y)
        for (i in 0..n) { val a = aim - half + 2 * half * i / n; pts.add(x + cos(a) * r); pts.add(y + sin(a) * r) }
        c.poly(pts.toFloatArray(), al(col, 50))
        val p2 = ArrayList<Float>(); p2.add(x); p2.add(y)
        for (i in 0..n) { val a = aim - half + 2 * half * i / n; p2.add(x + cos(a) * r * prog); p2.add(y + sin(a) * r * prog) }
        c.poly(p2.toFloatArray(), al(col, 80))
        c.line(x, y, x + cos(aim - half) * r, y + sin(aim - half) * r, 3f, al(col, 220)); c.line(x, y, x + cos(aim + half) * r, y + sin(aim + half) * r, 3f, al(col, 220))
        for (i in 0 until n) { val a1 = aim - half + 2 * half * i / n; val a2 = aim - half + 2 * half * (i + 1) / n; c.line(x + cos(a1) * r, y + sin(a1) * r, x + cos(a2) * r, y + sin(a2) * r, 3f, al(col, 220)) }
    }
    private fun chevrons(c: ArtCanvas, x: Float, y: Float, r: Float, inward: Boolean, col: Int, t: Float, n: Int = 10, sz: Float = 14f) {
        for (i in 0 until n) {
            val a = i * 6.2832f / n
            val s = ((t * 0.8f + i * 0.1f) % 1f)
            val rr = if (inward) r * (1f - s * 0.6f) else r * (0.4f + s * 0.6f)
            val cx = x + cos(a) * rr; val cy = y + sin(a) * rr
            val dir = if (inward) a + PI.toFloat() else a
            c.line(cx + cos(dir + 2.5f) * sz, cy + sin(dir + 2.5f) * sz, cx, cy, sz / 4.5f, al(col, 200)); c.line(cx + cos(dir - 2.5f) * sz, cy + sin(dir - 2.5f) * sz, cx, cy, sz / 4.5f, al(col, 200))
        }
    }

    fun drawCast(c: ArtCanvas, kind: Int, bx: Float, by: Float, ax: Float, ay: Float, prog: Float, t: Float) {
        val p = prog.coerceIn(0f, 1f)
        val aim = SB8.angleTo(bx, by, ax, ay)
        val seed = (Math.round(ax) + Math.round(ay)).let { if (it < 0) -it else it }
        when (kind) {
            SB8.K_R_SWEEP -> cone(c, bx, by, aim, SB8.SWEEP_R, SB8.SWEEP_HALF, rgb(0x90, 0xFF, 0xA0), p)
            SB8.K_R_HARVEST -> { c.ring(bx, by, SB8.HARVEST_R, 4f, rgb(0x70, 0xFF, 0x90, 200)); chevrons(c, bx, by, SB8.HARVEST_R, true, rgb(0x70, 0xFF, 0x90), t, 14, 20f); zone(c, bx, by, SB8.REAP_R, rgb(0x70, 0xFF, 0x90), p, t) }
            SB8.K_R_BLINK -> { zone(c, ax, ay, SB8.BLINK_R, rgb(0x70, 0xFF, 0x90), p, t); dashed(c, bx, by, ax, ay, 2f, rgb(0x70, 0xFF, 0x90, 150)) }
            SB8.K_R_WISPS -> for (a in SB8.fan(aim, SB8.WISP_N, SB8.WISP_SPREAD)) dashed(c, bx, by - 20f, bx + cos(a) * 320f * (0.4f + 0.6f * p), by - 20f + sin(a) * 320f * (0.4f + 0.6f * p), 3f, rgb(0x90, 0xFF, 0xA0, 190))
            SB8.K_LK_GUARDS -> for (s in SB8.guardSpots(SB8.GUARD_N)) { c.ring(s[0], s[1], 24f + 14f * p, 3f, rgb(0xA0, 0xE0, 0xFF, 220)); c.disc(s[0], s[1], 18f * p, rgb(0x20, 0x40, 0x80, 140)) }
            SB8.K_LK_SPIKES -> for (a in SB8.spikeAngles(aim)) {
                band(c, bx, by, bx + cos(a) * SB8.SPIKE_LEN, by + sin(a) * SB8.SPIKE_LEN, SB8.SPIKE_W, rgb(0xB0, 0xE8, 0xFF), p)
                for (j in 1..5) { val d = SB8.SPIKE_LEN * j / 6f; if (d / SB8.SPIKE_LEN < p) c.poly(floatArrayOf(bx + cos(a) * d - 6f, by + sin(a) * d, bx + cos(a) * d, by + sin(a) * d - 16f, bx + cos(a) * d + 6f, by + sin(a) * d), rgb(0xE0, 0xF8, 0xFF, 200)) }
            }
            SB8.K_LK_NOVA -> zone(c, bx, by, SB8.NOVA_R, rgb(0xB0, 0xE8, 0xFF), p, t)
            SB8.K_BQ_SWOOP -> band(c, bx, by, ax, ay, SB8.SWOOP_W, rgb(0xE0, 0x70, 0xFF), p)
            SB8.K_BQ_SWARM -> { for (i in 0..5) { val a = t * 3f + i * 1.047f; c.disc(bx + cos(a) * (60f + 30f * p), by - 40f + sin(a) * 30f, 5f, rgb(0x60, 0x40, 0x70, 220)) }; c.ring(bx, by - 40f, 70f + 30f * p, 3f, rgb(0xC0, 0x60, 0xE0, 180)) }
            SB8.K_BQ_SCREECH -> cone(c, bx, by, aim, SB8.SCREECH_R, SB8.SCREECH_HALF, rgb(0xFF, 0x80, 0xC0), p)
            SB8.K_BQ_TOLL -> {
                val x = SB8.TOLL_X; val y = SB8.TOLL_Y
                c.disc(x, y, SB8.TOLL_R, rgb(0xF0, 0xC0, 0x40, (30 + 50 * p).toInt()))
                for (i in 0..2) { val s = ((t * 1.5f + i / 3f) % 1f); c.ring(x, y, SB8.TOLL_R * s, 3f, rgb(0xFF, 0xE0, 0x80, (200 * (1f - s)).toInt())) }
                c.ring(x, y, SB8.TOLL_R, 6f, rgb(0xFF, 0xD0, 0x50, 230)); c.ring(x, y, SB8.TOLL_R + 10f + sin(t * 14f) * 4f, 2f, rgb(0xFF, 0xD0, 0x50, 160))
            }
            SB8.K_BD_BREATH -> cone(c, bx, by, aim, SB8.BREATH_R, SB8.BREATH_HALF, rgb(0x70, 0xFF, 0x60), p)
            SB8.K_BD_TAIL -> zone(c, bx, by, SB8.TAIL_R, rgb(0xE8, 0xE0, 0xC0), p, t)
            SB8.K_BD_GUST -> { zone(c, bx, by, SB8.GUST_R, rgb(0xC0, 0xE0, 0xC0), p, t); chevrons(c, bx, by, SB8.GUST_R, false, rgb(0xE0, 0xFF, 0xE0), t) }
            SB8.K_BD_RAIN -> for (s in SB8.rainSpots(ax, ay, seed)) { zone(c, s[0], s[1], SB8.RAIN_R, rgb(0xE8, 0xE0, 0xC0), p, t); c.disc(s[0], s[1] - 200f * (1f - p), 6f, rgb(0xF0, 0xEA, 0xD0, (220 * p).toInt())) }
            SB8.K_VH_SLAM -> for (s in SB8.slamSpots(ax, ay, seed)) zone(c, s[0], s[1], SB8.SLAM_R, rgb(0xC0, 0x60, 0xFF), p, t)
            SB8.K_VH_PULL -> { c.ring(bx, by, SB8.PULL_R, 5f, rgb(0xC0, 0x80, 0xFF, (120 + 100 * p).toInt())); chevrons(c, bx, by, SB8.PULL_R, true, rgb(0xC0, 0x80, 0xFF), t, 24, 30f); zone(c, bx, by, SB8.PULL_CORE, rgb(0xFF, 0x60, 0xC0), p, t) }
            SB8.K_VH_ORBS -> for (a in SB8.fan(aim, SB8.ORB_N, SB8.ORB_SPREAD)) dashed(c, bx, by - 40f, bx + cos(a) * 300f * (0.4f + 0.6f * p), by - 40f + sin(a) * 300f * (0.4f + 0.6f * p), 3f, rgb(0xC0, 0x80, 0xFF, 190))
            SB8.K_VH_SPAWN -> for (i in 0 until 2) { val a = i * 3.1416f + 0.5f; c.ring(bx + cos(a) * 120f, by + sin(a) * 90f, 20f + 14f * p, 3f, rgb(0xC0, 0x80, 0xFF, 220)) }
        }
    }

    /** The void pull while it lasts: streams of light into the portal. */
    fun drawPull(c: ArtCanvas, x: Float, y: Float, t: Float) {
        c.disc(x, y, SB8.PULL_R, rgb(0x60, 0x20, 0xA0, 28))
        for (i in 0 until 12) {   // streams spiralling in
            var px = x + cos(i * 0.5236f) * SB8.PULL_R; var py = y + sin(i * 0.5236f) * SB8.PULL_R
            for (j in 1..10) { val s = j / 10f; val a = i * 0.5236f + s * 1.2f - t * 1.5f; val r = SB8.PULL_R * (1f - s * 0.85f)
                val nx = x + cos(a) * r; val ny = y + sin(a) * r; c.line(px, py, nx, ny, 2f + s * 3f, rgb(0xC0, 0x80, 0xFF, (60 + 120 * s).toInt())); px = nx; py = ny }
        }
        chevrons(c, x, y, SB8.PULL_R, true, rgb(0xC0, 0x80, 0xFF), t, 24, 30f)
        chevrons(c, x, y, SB8.PULL_R * 0.6f, true, rgb(0xD0, 0xA0, 0xFF), t + 0.5f, 16, 24f)
        c.ring(x, y, SB8.PULL_R, 3f, rgb(0xC0, 0x80, 0xFF, 120))
        zone(c, x, y, SB8.PULL_CORE, rgb(0xFF, 0x60, 0xC0), 1f, t)
    }
}
