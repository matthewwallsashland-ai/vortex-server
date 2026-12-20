package com.vortex.mmorpg

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * v7.83 art for the medium monsters, drawn on an ArtCanvas around the monster's centre (0, 0) (up is negative y),
 * the same way as MonsterArt779: the game and the desktop previews draw exactly the same thing.
 * face: +1 looking right, -1 looking left. act: 0..1 how far a bite or a pounce has wound up.
 */
object MonsterArt783 {
    const val RAT = 0
    const val SPIDER = 1
    const val HOUND = 2
    const val TOAD = 3
    const val SCARECROW = 4
    const val BEETLE = 5

    private var fl = false
    private var F = 1f
    private fun rgb(r: Int, g: Int, b: Int, a: Int = 255) = (a.coerceIn(0, 255) shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
    private fun al(c: Int, a: Int) = (a.coerceIn(0, 255) shl 24) or (c and 0xFFFFFF)
    private fun k(c: Int): Int {
        if (!fl) return c
        val a = c ushr 24; val r = (c shr 16) and 255; val g = (c shr 8) and 255; val b = c and 255
        return rgb(r + (255 - r) * 7 / 10, g + (255 - g) * 7 / 10, b + (255 - b) * 7 / 10, a)
    }
    private fun L(c: ArtCanvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, col: Int) = c.line(F * x1, y1, F * x2, y2, w, k(col))
    private fun D(c: ArtCanvas, x: Float, y: Float, r: Float, col: Int) = c.disc(F * x, y, r, k(col))
    private fun O(c: ArtCanvas, l: Float, t: Float, r: Float, b: Float, col: Int) { val a = F * l; val bb = F * r; c.oval(min(a, bb), t, max(a, bb), b, k(col)) }
    private fun P(c: ArtCanvas, col: Int, vararg p: Float) { val q = p.copyOf(); var i = 0; while (i < q.size) { q[i] *= F; i += 2 }; c.poly(q, k(col)) }
    private fun glow(c: ArtCanvas, x: Float, y: Float, r: Float, col: Int, a: Int, n: Int = 3) {
        for (i in 0 until n) { val f = 1f - i.toFloat() / n; c.disc(F * x, y, r * f, al(col, a / n + i * a / (n * 3))) }
    }
    private fun ball(c: ArtCanvas, x: Float, y: Float, r: Float, dark: Int, mid: Int, lite: Int) {
        D(c, x, y, r, dark); D(c, x - r * 0.12f, y - r * 0.12f, r * 0.82f, mid); D(c, x - r * 0.32f, y - r * 0.36f, r * 0.38f, lite)
    }

    /** st (v7.84): toad 1 tongue out / 2 squat; beetle 1 rolled into a ball / 2 flipped on its back. */
    fun draw(c: ArtCanvas, kind: Int, face: Float, t: Float, flash: Boolean, act: Float = 0f, moving: Float = 1f, st: Int = 0) {
        fl = flash; F = if (face < 0f) -1f else 1f
        when (kind) {
            SPIDER -> spider(c, t, act, moving)
            HOUND -> hound(c, t, act, moving)
            TOAD -> toad(c, t, act, moving, st)
            SCARECROW -> scarecrow(c, t, act, moving)
            BEETLE -> beetle(c, t, act, moving, st)
            else -> rat(c, t, act, moving)
        }
        fl = false; F = 1f
    }

    // ---------------------------------------------------------------- Graveyard Rat
    private fun rat(c: ArtCanvas, t: Float, act: Float, moving: Float) {
        val fur = rgb(0x6E, 0x62, 0x56); val furD = rgb(0x3E, 0x36, 0x30); val furL = rgb(0x92, 0x86, 0x76)
        val belly = rgb(0x8E, 0x82, 0x70)
        val skin = rgb(0xB8, 0x8A, 0x84); val skinD = rgb(0x7E, 0x5A, 0x58)
        val dirt = rgb(0x4A, 0x36, 0x24); val dirtL = rgb(0x6A, 0x50, 0x34)
        val tooth = rgb(0xE6, 0xCC, 0x4A); val toothD = rgb(0xA8, 0x8A, 0x2A)
        val run = sin(t * 15f) * moving
        val bob = -abs(sin(t * 7.5f)) * 3f * moving
        val crouch = act * 5f
        // the scarred, bald tail: a long curve with knotted scars
        val tw = sin(t * 4f) * 4f
        var px = -24f; var py = 2f + crouch
        val tail = arrayOf(floatArrayOf(-34f, 6f), floatArrayOf(-44f, 2f + tw * 0.5f), floatArrayOf(-52f, -6f + tw), floatArrayOf(-58f, -17f + tw * 1.4f), floatArrayOf(-55f, -28f + tw * 1.2f))
        for ((i, p) in tail.withIndex()) {
            L(c, px, py, p[0], p[1], 5f - i * 0.7f, skinD); L(c, px, py, p[0], p[1], 3f - i * 0.5f, skin)
            if (i in 1..3) L(c, (px + p[0]) / 2f - 1.5f, (py + p[1]) / 2f - 3f, (px + p[0]) / 2f + 2f, (py + p[1]) / 2f + 3f, 1.3f, rgb(0x5A, 0x2E, 0x30))   // scar
            px = p[0]; py = p[1]
        }
        D(c, -55f, -28f + tw * 1.2f, 2f, skinD)
        // hind and fore legs: bent, clawed, dirty
        val hindX = floatArrayOf(-18f, -9f); val foreX = floatArrayOf(11f, 19f)
        for ((i, x0) in (hindX + foreX).withIndex()) {
            val ph = if (i % 2 == 0) run else -run
            val back = i >= 2
            val kx = x0 + ph * 6f + (if (back) 3f else -2f); val ky = 14f
            val fx = kx + ph * 3f + 4f; val fy = 25f - abs(ph) * 2f
            val col = if (i == 1 || i == 3) furD else fur
            L(c, x0, 4f + crouch + bob, kx, ky, 6f, col)
            L(c, kx, ky, fx, fy, 4.4f, if (i == 1 || i == 3) skinD else skin)
            for (cl in -1..1) L(c, fx, fy, fx + 4f + cl * 1.2f, fy + 3f + abs(cl), 1.4f, rgb(0x2A, 0x24, 0x20))
        }
        // the hulking, hunched body
        O(c, -30f, -22f + bob + crouch * 0.4f, 24f, 16f + crouch, furD)
        O(c, -27f, -21f + bob + crouch * 0.4f, 21f, 12f + crouch, fur)
        O(c, -20f, -19f + bob, 8f, -6f + bob, furL)               // lit back
        O(c, -18f, 0f + bob, 14f, 13f + crouch, belly)            // belly
        // matted fur: ragged spikes along the back, dark clumps
        for (i in 0..8) {
            val x = -26f + i * 5.4f; val yb = -20f + bob + sin(i * 1.7f) * 1.5f + (if (i < 3) 3f else 0f)
            P(c, if (i % 2 == 0) furD else fur, x - 3f, yb + 3f, x + 0.5f, yb - 7f - (i % 3) * 2f, x + 3f, yb + 3f)
        }
        for (i in 0..3) L(c, -22f + i * 11f, -2f + bob, -19f + i * 11f, 8f + bob, 2.2f, furD)    // clumps
        // mange: bald pink-grey patches, and grave dirt caked on
        D(c, -12f, -8f + bob, 4.5f, skin); D(c, -12f, -8f + bob, 2.4f, skinD)
        D(c, 6f, -15f + bob, 3.6f, skin); D(c, 2f, 4f + bob, 3f, skin)
        D(c, -22f, 2f + bob, 5f, dirt); D(c, -18f, 4f + bob, 3.2f, dirtL); D(c, 8f, 8f + bob, 4f, dirt); D(c, 12f, 11f + bob, 2.4f, dirtL)
        D(c, -4f, -17f + bob, 2.6f, dirt)
        for (i in 0..4) D(c, -20f + i * 9f, 10f + bob + (i % 2) * 3f + crouch, 1.8f, dirtL)   // clods
        // the head: low and forward, a long snout
        val hx = 25f; val hy = -6f + bob + crouch * 0.5f
        ball(c, hx, hy, 11.5f, furD, fur, furL)
        P(c, fur, hx + 4f, hy - 7f, hx + 22f, hy + 1f, hx + 4f, hy + 8f)           // snout
        P(c, furD, hx + 4f, hy + 3f, hx + 22f, hy + 3f, hx + 4f, hy + 8f)
        D(c, hx + 23f, hy + 1.5f, 3f, rgb(0xD8, 0x88, 0x90)); D(c, hx + 22f, hy + 0.5f, 1.2f, rgb(0xFF, 0xC0, 0xC8))   // nose
        D(c, hx + 14f, hy + 4f, 2.4f, dirt)                                       // dirt on the snout
        // the ear, round and torn, and a scar over the brow
        ball(c, hx - 4f, hy - 10f, 6.5f, furD, rgb(0xB0, 0x78, 0x72), rgb(0xD4, 0xA0, 0x98))
        P(c, rgb(0x3E, 0x36, 0x30), hx - 9f, hy - 12f, hx - 6f, hy - 18f, hx - 5f, hy - 11f)
        L(c, hx + 2f, hy - 8f, hx + 8f, hy - 1f, 1.4f, rgb(0x6A, 0x30, 0x30))
        // the mouth: yellow gnawing teeth, wider when it bites
        val jaw = 2f + act * 9f
        P(c, rgb(0x5A, 0x24, 0x28), hx + 6f, hy + 5f, hx + 22f, hy + 4f, hx + 20f, hy + 6f + jaw, hx + 6f, hy + 9f + jaw)
        P(c, tooth, hx + 17f, hy + 3f, hx + 24f, hy + 4f, hx + 18f, hy + 11f + jaw * 0.2f)           // upper incisor
        P(c, toothD, hx + 19f, hy + 3.5f, hx + 24f, hy + 4f, hx + 20f, hy + 8f)
        P(c, tooth, hx + 16f, hy + 6f + jaw, hx + 23f, hy + 5.5f + jaw, hx + 17f, hy - 1f + jaw * 0.6f)   // lower incisor
        for (i in 0..2) L(c, hx + 9f + i * 3f, hy + 4.5f, hx + 9f + i * 3f, hy + 7.5f + jaw * 0.4f, 1.2f, tooth)
        // whiskers
        for (i in -1..1) L(c, hx + 17f, hy + 2f, hx + 31f, hy - 2f + i * 5f + sin(t * 9f + i) * 0.8f, 0.9f, rgb(0xD0, 0xC8, 0xB8))
        // glowing eyes
        glow(c, hx + 5f, hy - 3f, 10f, rgb(0xFF, 0x50, 0x28), 150)
        D(c, hx + 5f, hy - 3f, 3.2f, rgb(0xFF, 0xC8, 0x40)); D(c, hx + 5.6f, hy - 3f, 1.3f, rgb(0x40, 0x08, 0x04))
    }


    // ---------------------------------------------------------------- Crypt Spider
    private fun spider(c: ArtCanvas, t: Float, act: Float, moving: Float) {
        val car = rgb(0x3C, 0x30, 0x4C); val carD = rgb(0x1C, 0x14, 0x2A); val carL = rgb(0x6C, 0x5C, 0x8A)
        val hair = rgb(0x9A, 0x8A, 0xB0); val bone = rgb(0xE0, 0xDC, 0xC8); val boneD = rgb(0xA8, 0xA2, 0x8C)
        val bob = -abs(sin(t * 10f)) * 2.5f * moving
        val lift = act * 9f
        // eight legs: the far four are darker and sit a little higher
        for (side in 0..1) for (i in 0..3) {
            val ph = sin(t * 20f + i * 1.6f + side * 3.14f) * moving
            val bx = 4f + (if (side == 0) 3f else 0f) - i * 1.5f; val by = -4f + bob
            val dir = 1.5f - i
            val kx = bx + dir * 17f + (if (side == 0) 3f else 0f); val ky = -27f + side * 3f - abs(ph) * 3f + bob
            val fx = kx + dir * 11f + ph * 5f; val fy = (if (side == 0) 19f else 25f) - abs(ph) * 3f
            val col = if (side == 0) carD else car
            L(c, bx, by, kx, ky, 4.2f, col); L(c, kx, ky, fx, fy, 3f, col)
            if (side == 1) { L(c, bx + 1f, by - 1f, kx, ky - 1f, 1.4f, carL) }
            for (h in 1..3) L(c, kx + (fx - kx) * h / 4f, ky + (fy - ky) * h / 4f, kx + (fx - kx) * h / 4f + 3f, ky + (fy - ky) * h / 4f - 3f, 1f, hair)   // bristles
            D(c, kx, ky, 2.6f, col)
        }
        // the abdomen: a swollen, shiny sac with a bone-pale skull marking
        val ay = -8f + bob - lift * 0.45f
        ball(c, -20f, ay, 18f, carD, car, carL)
        O(c, -28f, ay - 13f, -12f, ay + 3f, bone); O(c, -26f, ay - 12f, -12f, ay + 1f, boneD)
        O(c, -27f, ay - 12f, -14f, ay - 1f, bone)
        D(c, -23.5f, ay - 7f, 2.6f, carD); D(c, -17f, ay - 7f, 2.6f, carD)
        P(c, carD, -20.5f, ay - 3f, -19f, ay - 0.5f, -22f, ay - 0.5f)
        for (i in 0..3) L(c, -25f + i * 3.2f, ay + 0.5f, -25f + i * 3.2f, ay + 3.5f, 1.1f, carD)
        for (i in 0..5) L(c, -30f + i * 5f, ay + 8f, -27f + i * 5f, ay + 15f, 0.9f, hair)
        // spinnerets and a silk thread
        D(c, -36f, ay + 4f, 3f, carD)
        L(c, -36f, ay + 6f, -38f + sin(t * 3f) * 3f, ay + 26f, 0.9f, rgb(0xE8, 0xEE, 0xF0, 160))
        // the head-thorax
        ball(c, 9f, -5f + bob, 12.5f, carD, car, carL)
        L(c, -3f, -4f + bob, -9f, -6f + bob - lift * 0.3f, 6f, car)
        // fangs and palps
        val fa = act * 4f
        L(c, 16f, 0f + bob, 21f + fa, 9f + bob + act * 3f, 3.4f, rgb(0xC8, 0xC0, 0xA8)); L(c, 21f + fa, 9f + bob + act * 3f, 21f + fa, 13f + bob + act * 3f, 1.8f, rgb(0xFF, 0xF0, 0xC0))
        L(c, 13f, 2f + bob, 17f, 10f + bob + sin(t * 12f), 2.6f, carL)
        if (act > 0.2f) D(c, 22f + fa, 14f + bob + act * 3f, 2.5f + act * 4f, rgb(0xEE, 0xF4, 0xF0, 230))   // the web ball
        // eight eyes
        glow(c, 15f, -8f + bob, 11f, rgb(0xFF, 0x30, 0x20), 130)
        val ex = floatArrayOf(17f, 19.5f, 14f, 11.5f, 16f, 20f, 12f, 8f); val ey = floatArrayOf(-8f, -4.5f, -12.5f, -9.5f, -14f, -9f, -5f, -11f)
        for (i in 0..7) { val r = if (i < 2) 2.6f else if (i < 4) 2.1f else 1.5f; D(c, ex[i], ey[i] + bob, r, rgb(0xFF, 0x40, 0x28)); D(c, ex[i] + 0.4f, ey[i] + bob - 0.4f, r * 0.4f, rgb(0xFF, 0xE0, 0xC0)) }
    }

    // ---------------------------------------------------------------- Ghoul Hound
    private fun hound(c: ArtCanvas, t: Float, act: Float, moving: Float) {
        val skin = rgb(0x66, 0x74, 0x58); val skinD = rgb(0x34, 0x40, 0x2C); val skinL = rgb(0x92, 0xA2, 0x7C)
        val flesh = rgb(0x8E, 0x42, 0x48); val fleshD = rgb(0x5A, 0x24, 0x2C)
        val bone = rgb(0xDA, 0xD4, 0xB8); val boneD = rgb(0x9C, 0x96, 0x7C)
        val run = sin(t * 14f) * moving
        val bob = -abs(sin(t * 7f)) * 3f * moving
        val crouch = act * 7f
        // tail: a ragged, nearly bare spine
        val tw = sin(t * 5f) * 4f
        L(c, -38f, -14f + bob + crouch, -50f, -22f + tw + bob, 5f, skinD); L(c, -50f, -22f + tw + bob, -58f, -14f + tw * 1.5f + bob, 3.4f, skinD)
        for (i in 0..3) D(c, -42f - i * 4f, -17f - i * 1.5f + tw * 0.3f * i + bob, 1.6f, bone)
        // legs: gaunt, long, with big bony paws (far pair first)
        val legs = arrayOf(floatArrayOf(-32f, 1f), floatArrayOf(10f, 1f), floatArrayOf(-26f, 0f), floatArrayOf(16f, 0f))
        for ((i, l) in legs.withIndex()) {
            val ph = if (i % 2 == 0) run else -run
            val col = if (i < 2) skinD else skin
            val hip = l[0]; val hy = -8f + bob + crouch
            val kx = hip + (if (i % 2 == 0) -5f else 4f) + ph * 7f; val ky = 8f
            val fx = kx + ph * 5f + 3f; val fy = 24f - abs(ph) * 3f
            L(c, hip, hy, kx, ky, if (i % 2 == 0) 8f else 6.5f, col); L(c, kx, ky, fx, fy, 4.4f, col)
            L(c, hip, hy, kx, ky, 2.4f, if (i < 2) skin else skinL)
            for (cl in -1..1) L(c, fx, fy, fx + 5f + cl, fy + 3f + abs(cl) * 0.5f, 1.8f, bone)
        }
        // the lean body, ribs showing through torn skin
        O(c, -42f, -26f + bob + crouch * 0.6f, 20f, 3f + crouch, skinD)
        O(c, -40f, -25f + bob + crouch * 0.6f, 18f, -2f + crouch, skin)
        O(c, -30f, -23f + bob, 6f, -14f + bob, skinL)
        for (i in 0..5) {
            val rx = -26f + i * 6.2f
            P(c, fleshD, rx - 1.5f, -17f + bob, rx + 3f, -17f + bob, rx + 3.5f, -4f + bob + crouch * 0.5f, rx - 0.5f, -4f + bob + crouch * 0.5f)
            L(c, rx, -17f + bob, rx + 2.5f, -5f + bob + crouch * 0.5f, 2f, bone)
        }
        O(c, -18f, -22f + bob, -4f, -12f + bob, flesh)   // a raw wound
        for (i in 0..2) L(c, -17f + i * 4.5f, -21f + bob, -17f + i * 4.5f, -13f + bob, 0.9f, fleshD)
        // the spiked spine
        for (i in 0..8) { val x = -38f + i * 6.4f; P(c, if (i % 2 == 0) bone else boneD, x - 2.5f, -22f + bob, x + 1f, -31f + bob - (i % 3) * 2f, x + 3f, -22f + bob) }
        // the head, low and long
        val hx = 22f; val hy = -16f + bob + crouch * 0.4f
        ball(c, hx, hy, 12.5f, skinD, skin, skinL)
        P(c, skin, hx + 5f, hy - 8f, hx + 30f, hy - 1f, hx + 30f, hy + 5f, hx + 5f, hy + 6f)
        P(c, skinD, hx + 5f, hy + 2f, hx + 30f, hy + 3f, hx + 30f, hy + 5f, hx + 5f, hy + 6f)
        D(c, hx + 30f, hy - 0.5f, 3f, rgb(0x2A, 0x22, 0x28)); D(c, hx + 29.5f, hy - 1.4f, 1f, rgb(0x80, 0x70, 0x78))
        // torn ear, a hanging strip
        P(c, skinD, hx - 5f, hy - 9f, hx - 9f, hy - 20f, hx - 2f, hy - 10f); L(c, hx - 4f, hy - 11f, hx - 7f, hy - 5f, 1.4f, flesh)
        // jaw: slack and wide, dripping
        val jaw = 5f + act * 12f
        P(c, rgb(0x5A, 0x20, 0x26), hx + 6f, hy + 6f, hx + 29f, hy + 5f, hx + 27f, hy + 7f + jaw, hx + 8f, hy + 12f + jaw * 0.7f)
        P(c, skinD, hx + 6f, hy + 10f + jaw * 0.7f, hx + 27f, hy + 7f + jaw, hx + 24f, hy + 11f + jaw, hx + 8f, hy + 15f + jaw * 0.7f)
        for (i in 0..4) { val x = hx + 10f + i * 4.2f; P(c, bone, x, hy + 5.5f, x + 3f, hy + 5.5f, x + 1.5f, hy + 11f + jaw * 0.2f) }
        for (i in 0..3) { val x = hx + 12f + i * 4.2f; P(c, boneD, x, hy + 7f + jaw, x + 3f, hy + 7f + jaw, x + 1.5f, hy + 1.5f + jaw * 0.5f) }
        val dr = (t * 1.5f) % 1f
        L(c, hx + 16f, hy + 10f + jaw * 0.6f, hx + 16f, hy + 17f + jaw * 0.6f + dr * 9f, 1.5f, rgb(0xA8, 0xE0, 0x70, 200))
        D(c, hx + 16f, hy + 19f + jaw * 0.6f + dr * 9f, 1.8f, rgb(0xC4, 0xF0, 0x90, 220))
        // eyes: a sick yellow-green
        glow(c, hx + 6f, hy - 3f, 10f, rgb(0xC8, 0xF0, 0x30), 150)
        D(c, hx + 6f, hy - 3f, 3f, rgb(0xE8, 0xFF, 0x60)); D(c, hx + 6.6f, hy - 3f, 1.1f, rgb(0x20, 0x30, 0x08))
        L(c, hx + 2f, hy - 8f, hx + 11f, hy - 5.5f, 1.6f, skinD)   // brow
    }

    // ---------------------------------------------------------------- Bog Toad
    private fun toad(c: ArtCanvas, t: Float, act: Float, moving: Float, st: Int) {
        val g = rgb(0x4C, 0x5E, 0x2C); val gD = rgb(0x28, 0x36, 0x18); val gL = rgb(0x7E, 0x94, 0x48)
        val belly = rgb(0xA6, 0xAE, 0x68); val bellyD = rgb(0x78, 0x82, 0x48)
        val moss = rgb(0x30, 0x6A, 0x30); val mud = rgb(0x4A, 0x3A, 0x22)
        val hp = ((t % Toad784.HOP_PERIOD) / Toad784.HOP_T)
        val bob = if (hp < 1f) -sin(hp * 3.1416f) * 12f * moving else 0f
        val squat = if (st == 2) act * 9f else (if (hp >= 1f) 2f else 0f)
        val breathe = sin(t * 3f) * 1.2f
        val sac = 5f + (if (st == 1) act * 2f else 0f) + breathe
        // far foreleg
        L(c, 20f, 4f + bob + squat, 27f, 16f + bob * 0.4f, 7f, gD); L(c, 27f, 16f + bob * 0.4f, 33f, 25f, 5f, gD)
        for (k in 0..2) L(c, 33f, 25f, 38f + k * 1.5f, 26f + k * 2f, 2.6f, gD)
        // the squat body
        O(c, -42f, -30f + bob + squat, 34f, 22f + squat * 0.2f, gD)
        O(c, -40f, -29f + bob + squat, 32f, 17f + squat * 0.2f, g)
        O(c, -30f, -28f + bob + squat, 12f, -10f + bob + squat, gL)
        // moss, mud and warts
        D(c, -22f, -20f + bob + squat, 6f, moss); D(c, -14f, -23f + bob + squat, 4f, moss); D(c, 4f, -17f + bob + squat, 3f, moss)
        D(c, -30f, 8f + bob, 5f, mud); D(c, -16f, 15f + bob, 3.4f, mud)
        for (i in 0..13) {
            val wx = -34f + (i * 37 % 58); val wy = -24f + ((i * 23) % 36) + bob + squat
            val r = 2f + (i % 3) * 0.9f
            D(c, wx, wy, r, gD); D(c, wx - 0.5f, wy - 0.7f, r * 0.7f, if (i % 4 == 0) rgb(0x9E, 0x7A, 0x40) else gL)
        }
        // hind leg: a folded, heavy thigh and a big webbed foot
        O(c, -40f, -6f + bob + squat, -6f, 24f, gD); O(c, -38f, -5f + bob + squat, -8f, 21f, g); O(c, -34f, -4f + bob + squat, -16f, 6f + squat, gL)
        L(c, -26f, 20f, 6f, 25f, 7f, gD); L(c, -26f, 20f, 6f, 25f, 4.5f, g)
        for (k in 0..3) { L(c, 6f, 25f, 15f + k * 1.5f, 24f + k * 1.8f, 3f, g); D(c, 15f + k * 1.5f, 24f + k * 1.8f, 1.8f, belly) }
        P(c, rgb(0x6E, 0x80, 0x3C, 200), 6f, 25f, 15f, 24f, 18f, 30f, 8f, 28f)
        // the throat sac, swelling
        val tx = 24f; val ty = 3f + bob + squat
        O(c, tx - 12f, ty - 4f, tx + 10f, ty + sac * 2f + 4f, bellyD); O(c, tx - 10f, ty - 3f, tx + 8f, ty + sac * 2f + 2f, belly)
        for (i in 0..2) L(c, tx - 7f + i * 6f, ty, tx - 6f + i * 6f, ty + sac * 1.6f, 1f, bellyD)
        // the head and its wide mouth
        ball(c, 22f, -12f + bob + squat, 14f, gD, g, gL)
        val open = if (st == 1) act * 9f else 0f
        L(c, 8f, -4f + bob + squat, 34f, -4f + bob + squat + open * 0.6f, 3f, rgb(0x16, 0x1C, 0x0C))
        if (open > 1f) P(c, rgb(0x7A, 0x24, 0x34), 12f, -4f + bob + squat, 33f, -4f + bob + squat + open * 0.6f, 31f, -4f + bob + squat + open, 14f, -2f + bob + squat + open * 0.5f)
        D(c, 31f, -10f + bob + squat, 1.4f, gD); D(c, 29f, -11f + bob + squat, 1.2f, gD)   // nostrils
        // the tongue lash
        if (st == 1 && act > 0.35f) {
            val len = 8f + act * 62f; val ty2 = -2f + bob + squat + open * 0.4f
            L(c, 28f, ty2, 28f + len, ty2 - act * 3f, 5.6f, rgb(0xB0, 0x48, 0x62)); L(c, 28f, ty2, 28f + len, ty2 - act * 3f, 3.2f, rgb(0xE0, 0x7A, 0x90))
            D(c, 28f + len, ty2 - act * 3f, 5.4f, rgb(0xC0, 0x58, 0x72)); D(c, 29f + len, ty2 - act * 3f - 1.2f, 2f, rgb(0xFF, 0xB0, 0xC0))
        }
        // big gold eyes on top, sitting on bumps
        for (e in 0..1) {
            val ex = 12f + e * 14f; val ey = -26f + bob + squat + e * 2f
            O(c, ex - 9f, ey - 4f, ex + 9f, ey + 10f, gD); D(c, ex, ey, 8f, g); D(c, ex - 1.6f, ey - 2f, 4f, gL)
            D(c, ex, ey + 1f, 6.4f, rgb(0xD8, 0xB0, 0x28)); D(c, ex - 1f, ey - 0.6f, 4f, rgb(0xF0, 0xD8, 0x58))
            O(c, ex - 5f, ey - 0.4f, ex + 5f, ey + 2.6f, rgb(0x10, 0x10, 0x08))
        }
        // mud drips
        for (i in 0..2) { val ph = (t * 0.9f + i * 0.33f) % 1f; D(c, -24f + i * 18f, 18f + ph * 8f + bob * 0.3f, 1.6f * (1f - ph * 0.5f), rgb(0x6A, 0x5A, 0x38, (220 * (1f - ph)).toInt())) }
    }

    // ---------------------------------------------------------------- Rotting Scarecrow
    private fun scarecrow(c: ArtCanvas, t: Float, act: Float, moving: Float) {
        val wood = rgb(0x5A, 0x42, 0x2A); val woodD = rgb(0x34, 0x26, 0x18); val woodL = rgb(0x7E, 0x62, 0x40)
        val sack = rgb(0xA4, 0x88, 0x56); val sackD = rgb(0x6E, 0x56, 0x30); val sackL = rgb(0xC8, 0xAE, 0x78)
        val straw = rgb(0xD8, 0xB8, 0x50); val strawD = rgb(0x98, 0x7C, 0x30)
        val coat = rgb(0x4C, 0x3E, 0x52); val coatD = rgb(0x2A, 0x20, 0x32); val coatL = rgb(0x6E, 0x5C, 0x76)
        val mold = rgb(0x4E, 0x7A, 0x38)
        val sway = sin(t * 2.2f) * 2.5f + sin(t * 9f) * 0.8f * moving
        val step = sin(t * 6f) * moving
        val bob = -abs(sin(t * 6f)) * 2f * moving
        // the post it hangs on, and its two stuffed legs
        L(c, 0f, -40f, 0f, 28f, 7f, woodD); L(c, -1f, -40f, -1f, 28f, 3.4f, wood)
        for (s in -1..1 step 2) {
            val ph = if (s < 0) step else -step
            L(c, s * 7f, 0f + bob, s * 9f + ph * 6f, 20f, 9f, sackD); L(c, s * 7f - 1f, 0f + bob, s * 9f + ph * 6f - 1f, 20f, 5.4f, sack)
            for (k in 0..3) L(c, s * 9f + ph * 6f + (k - 1.5f) * 3f, 20f, s * 9f + ph * 6f + (k - 1.5f) * 5f, 28f + (k % 2) * 2f, 1.8f, straw)
            L(c, s * 7f - 4f, 7f + bob, s * 7f + 4f, 9f + bob, 1.8f, woodD); L(c, s * 8f - 4f, 14f, s * 8f + 4f, 12f, 1.6f, woodD)   // rope bindings
        }
        // the tattered coat
        P(c, coatD, -19f, -34f + bob, 19f, -34f + bob, 24f + sway * 0.4f, 8f + bob, 15f, 13f + bob, 8f, 8f + bob, 0f, 14f + bob, -9f, 9f + bob, -16f, 14f + bob, -24f + sway * 0.4f, 6f + bob)
        P(c, coat, -17f, -33f + bob, 17f, -33f + bob, 21f + sway * 0.4f, 5f + bob, 13f, 9f + bob, 6f, 5f + bob, 0f, 10f + bob, -7f, 6f + bob, -13f, 10f + bob, -21f + sway * 0.4f, 3f + bob)
        P(c, coatL, -16f, -32f + bob, -4f, -32f + bob, -8f, 0f + bob, -18f, 0f + bob)
        L(c, 0f, -34f + bob, 0f, 8f + bob, 1.4f, coatD)
        for (i in 0..3) D(c, 6f, -26f + i * 9f + bob, 1.8f, rgb(0xC0, 0xB0, 0x70))   // buttons
        D(c, -9f, -12f + bob, 3.4f, mold); D(c, 11f, -4f + bob, 2.6f, mold); D(c, -14f, 2f + bob, 2.2f, mold)
        for (i in 0..6) { val x = -19f + i * 6.4f; P(c, if (i % 2 == 0) straw else strawD, x - 2f, 9f + bob, x + 1f, 20f + bob + (i % 3) * 3f + sway * 0.3f, x + 3f, 9f + bob) }   // straw spilling out of the hem
        // the cross-beam and the arms
        L(c, -36f, -33f + bob, 36f, -33f + bob, 6f, woodD); L(c, -36f, -34f + bob, 36f, -34f + bob, 3f, woodL)
        for (k in 0..4) { L(c, -33f - k * 0.7f, -33f + bob, -41f - k, -30f + bob + k * 3f - sway * 0.3f, 2f, straw); L(c, 34f, -33f + bob, 41f, -30f + bob + k * 3f, 2f, strawD) }
        // the scythe: raised and swung as it winds up
        val hxp = 30f; val hyp = -30f + bob
        val ang = -0.15f - act * 2.2f + sin(t * 3f) * 0.05f      // 0: pointing down; the windup raises it overhead
        val tipx = hxp + sin(ang) * 58f; val tipy = hyp + cos(ang) * 58f
        val topx = hxp - sin(ang) * 22f; val topy = hyp - cos(ang) * 22f
        L(c, topx, topy, tipx, tipy, 4.2f, woodD); L(c, topx, topy, tipx, tipy, 2.2f, wood)
        // blade: a long curved sliver at the far end
        val bx = tipx; val by = tipy
        val nx = cos(ang); val ny = -sin(ang)
        P(c, rgb(0x70, 0x74, 0x78), bx, by, bx + nx * 30f - sin(ang) * 6f, by + ny * 30f - cos(ang) * 6f, bx + nx * 26f + sin(ang) * 7f, by + ny * 26f + cos(ang) * 7f, bx + nx * 4f + sin(ang) * 3f, by + ny * 4f + cos(ang) * 3f)
        L(c, bx, by, bx + nx * 28f, by + ny * 28f, 1.6f, rgb(0xC8, 0xD0, 0xD4))
        L(c, bx + 2f, by + 2f, bx + 2f + nx * 16f, by + 2f + ny * 16f, 0.9f, rgb(0x8A, 0x4A, 0x2A))   // rust
        L(c, hxp - 5f, hyp + 4f, hxp + 5f, hyp + 2f, 5f, sack)   // the gripping fist
        // the head: a lumpy sack, stitched, with ember eyes and a drooping hat
        val hdx = sway * 0.5f
        ball(c, hdx, -49f + bob, 13.5f, sackD, sack, sackL)
        P(c, sackD, hdx - 4f, -38f + bob, hdx + 4f, -38f + bob, hdx + 1f, -33f + bob)
        L(c, hdx - 8f, -42f + bob, hdx + 8f, -42f + bob, 1.2f, woodD)   // the neck tie
        glow(c, hdx - 4.5f, -51f + bob, 7f, rgb(0xFF, 0x80, 0x20), 70); glow(c, hdx + 5.5f, -51f + bob, 7f, rgb(0xFF, 0x80, 0x20), 70)
        D(c, hdx - 4.5f, -51f + bob, 3.4f, rgb(0xFF, 0xB0, 0x30)); D(c, hdx + 5.5f, -51f + bob, 3.4f, rgb(0xFF, 0xB0, 0x30))
        D(c, hdx - 4.5f, -51f + bob, 1.3f, rgb(0x30, 0x10, 0x04)); D(c, hdx + 5.5f, -51f + bob, 1.3f, rgb(0x30, 0x10, 0x04))
        // the stitched mouth
        L(c, hdx - 7f, -43f + bob, hdx + 8f, -43f + bob, 1.6f, rgb(0x2A, 0x1A, 0x10))
        for (i in 0..4) L(c, hdx - 6f + i * 3.4f, -45.5f + bob, hdx - 5f + i * 3.4f, -40.5f + bob, 1.2f, rgb(0x2A, 0x1A, 0x10))
        D(c, hdx + 8f, -54f + bob, 2.6f, mold); D(c, hdx - 9f, -46f + bob, 2f, mold)
        for (i in 0..3) L(c, hdx - 8f + i * 5f, -37f + bob, hdx - 10f + i * 6f, -31f + bob, 1.4f, straw)
        // the hat
        O(c, hdx - 20f, -62f + bob, hdx + 20f, -53f + bob, woodD); O(c, hdx - 19f, -63f + bob, hdx + 19f, -55f + bob, rgb(0x6A, 0x56, 0x34))
        P(c, rgb(0x5A, 0x46, 0x28), hdx - 10f, -60f + bob, hdx - 8f, -76f + bob, hdx + 9f, -75f + bob, hdx + 11f, -60f + bob)
        L(c, hdx - 10f, -64f + bob, hdx + 11f, -64f + bob, 3f, rgb(0x7A, 0x28, 0x2A))
        for (i in 0..3) L(c, hdx - 18f + i * 12f, -55f + bob, hdx - 21f + i * 14f, -50f + bob + (i % 2) * 2f, 1.6f, straw)
        // a crow on the beam
        val cx = -26f; val cy = -40f + bob
        O(c, cx - 7f, cy - 6f, cx + 7f, cy + 5f, rgb(0x14, 0x12, 0x1A)); O(c, cx - 5f, cy - 5f, cx + 4f, cy + 1f, rgb(0x34, 0x30, 0x40))
        D(c, cx + 6f, cy - 6f, 3.6f, rgb(0x1A, 0x18, 0x22)); P(c, rgb(0xB8, 0xA0, 0x60), cx + 8.5f, cy - 7f, cx + 13f, cy - 5f, cx + 8.5f, cy - 4f)
        D(c, cx + 6f, cy - 6.6f, 0.9f, rgb(0xFF, 0xE0, 0x80))
        P(c, rgb(0x14, 0x12, 0x1A), cx - 7f, cy - 2f, cx - 15f, cy + 3f, cx - 6f, cy + 2f)
    }

    // ---------------------------------------------------------------- Tomb Beetle
    private fun beetle(c: ArtCanvas, t: Float, act: Float, moving: Float, st: Int) {
        val sh = rgb(0x5C, 0x46, 0x2A); val shD = rgb(0x2C, 0x22, 0x14); val shL = rgb(0x9C, 0x7A, 0x46)
        val teal = rgb(0x2E, 0x6E, 0x6A); val tealL = rgb(0x58, 0xA8, 0x9A); val tealD = rgb(0x18, 0x3E, 0x3C)
        val gold = rgb(0xE6, 0xBA, 0x40); val goldD = rgb(0x9C, 0x78, 0x20)
        val plate = rgb(0xA8, 0x94, 0x6A); val plateL = rgb(0xD6, 0xC6, 0x98); val plateD = rgb(0x6A, 0x5A, 0x3A)
        if (st == 1) {   // rolled into a ball: spinning plates, dust trailing behind
            val spin = t * 16f
            for (i in 0..4) D(c, -34f - i * 9f, 18f - i * 1.5f + sin(t * 20f + i) * 2f, 8f - i, rgb(0x8A, 0x7A, 0x5A, 150 - i * 25))
            for (i in 0..2) L(c, -36f - i * 7f, -22f + i * 11f, -58f - i * 7f, -22f + i * 11f, 2f, rgb(0xE0, 0xD0, 0xA0, 120))
            D(c, 0f, -4f, 32f, shD); D(c, -1.5f, -5.5f, 29.5f, sh); D(c, -8f, -14f, 15f, shL)
            for (k in 0..5) {
                val a = spin + k * 1.0472f
                val x1 = cos(a) * 29f; val y1 = sin(a) * 29f
                if (cos(a - 0.4f) > -0.2f) { L(c, 0f, -4f - 29f * 0.0f, x1 * 0.05f, -4f + y1 * 0.05f, 0.1f, shD) }
                L(c, x1 * 0.2f, -4f + y1 * 0.2f, x1, -4f + y1, 2.6f, if (k % 2 == 0) tealD else shD)
                L(c, x1 * 0.2f + 1f, -4f + y1 * 0.2f - 1f, x1 * 0.95f, -4f + y1 * 0.95f - 1f, 1f, if (k % 2 == 0) tealL else shL)
            }
            D(c, 0f, -4f, 8f, goldD); D(c, 0f, -4f, 6.2f, gold); D(c, -1.4f, -5.6f, 2.2f, rgb(0xFF, 0xF0, 0xB0))
            ring(c, 0f, -4f, 31f, 2f, rgb(0xD0, 0xB8, 0x80, 140))
            return
        }
        val bob = -abs(sin(t * 5f)) * 1.5f * moving
        if (st == 2) {   // flipped on its back: belly up, legs waving, dizzy
            val wig = sin(t * 9f)
            O(c, -38f, -4f, 38f, 22f, shD); O(c, -36f, 0f, 36f, 21f, sh)
            for (i in 0..5) {
                val x = -28f + (i % 3) * 22f + (if (i >= 3) 6f else 0f)
                val dir = if (i < 3) -1f else 1f
                val w = sin(t * 9f + i * 1.3f)
                val kx = x + dir * 6f + w * 4f; val ky = -22f - (i % 3) * 3f
                L(c, x, -6f, kx, ky, 5f, shD); L(c, kx, ky, kx + dir * 8f + w * 6f, ky - 14f, 3.6f, shD)
                L(c, x, -6f, kx, ky, 2f, shL)
            }
            O(c, -33f, -20f, 33f, 4f, plateD); O(c, -31f, -19f, 31f, 2f, plate); O(c, -24f, -18f, 10f, -8f, plateL)
            for (i in 0..5) L(c, -26f + i * 9.5f, -17f, -26f + i * 9.5f, 1f, 1.6f, plateD)
            O(c, 22f, -16f, 42f, -2f, shD); D(c, 36f, -9f, 5f, sh)
            L(c, 40f, -12f, 50f, -18f + wig * 3f, 2.6f, shD); L(c, 40f, -6f, 50f, -4f - wig * 3f, 2.6f, shD)
            for (i in 0..3) { val a = t * 4f + i * 1.57f; D(c, 30f + cos(a) * 16f, -40f + sin(a) * 4f, 2.6f, rgb(0xFF, 0xE0, 0x40)) }
            return
        }
        val crouch = act * 5f
        // legs: three thick, jointed ones, the far ones darker
        for (side in 0..1) for (i in 0..2) {
            val ph = sin(t * 8f + i * 2.1f + side * 3.14f) * moving
            val bx = -20f + i * 18f + side * 3f
            val kx = bx + (i - 1f) * 9f + (if (i == 2) 6f else -2f); val ky = 14f + crouch * 0.3f
            val fx = kx + (i - 1f) * 4f + ph * 5f; val fy = 28f - abs(ph) * 2f
            val col = if (side == 0) shD else sh
            L(c, bx, 6f + crouch, kx, ky, 7f, col); L(c, kx, ky, fx, fy, 4.6f, col)
            if (side == 1) L(c, bx, 5f + crouch, kx, ky - 1f, 2.2f, shL)
            for (k in 0..2) L(c, fx, fy, fx + 3f + k, fy + 2.5f, 1.6f, shD)
        }
        // the domed shell, in plates, with a gold scarab
        O(c, -40f, -36f + bob + crouch, 30f, 16f + crouch, shD)
        O(c, -38f, -35f + bob + crouch, 28f, 12f + crouch, teal)
        O(c, -30f, -34f + bob + crouch, 10f, -14f + bob + crouch, tealL)
        for (i in 0..5) {
            val x = -34f + i * 10f
            L(c, x, -33f + bob + crouch, x + 5f, 10f + crouch, 2.2f, tealD)
            L(c, x - 1f, -31f + bob + crouch, x + 4f, 4f + crouch, 0.9f, tealL)
        }
        L(c, -38f, -12f + bob + crouch, 28f, -14f + bob + crouch, 2.2f, tealD)
        L(c, -37f, -22f + bob + crouch, 27f, -24f + bob + crouch, 1.6f, tealD)
        L(c, -36f, 0f + crouch, 27f, 0f + crouch, 3f, shD)
        // gold scarab glyph
        val sx = -6f; val sy = -20f + bob + crouch
        D(c, sx, sy, 7f, goldD); D(c, sx, sy, 5.6f, gold); D(c, sx - 1.4f, sy - 1.6f, 2f, rgb(0xFF, 0xF0, 0xB0))
        L(c, sx - 11f, sy - 5f, sx - 5f, sy - 1f, 2.2f, gold); L(c, sx + 11f, sy - 5f, sx + 5f, sy - 1f, 2.2f, gold)
        L(c, sx - 11f, sy + 5f, sx - 5f, sy + 1f, 2.2f, gold); L(c, sx + 11f, sy + 5f, sx + 5f, sy + 1f, 2.2f, gold)
        L(c, sx, sy - 7f, sx, sy - 12f, 2f, gold)
        for (i in 0..3) D(c, -33f + i * 4f, -28f + bob + crouch + (i % 2) * 2f, 1.6f, goldD)
        // the armored front: a thick plate before the head, with rivets
        P(c, plateD, 20f, -34f + bob + crouch, 40f, -18f + bob + crouch, 40f, 0f + crouch, 22f, 10f + crouch, 16f, -10f + bob + crouch)
        P(c, plate, 21f, -32f + bob + crouch, 38f, -18f + bob + crouch, 38f, -2f + crouch, 23f, 7f + crouch, 18f, -10f + bob + crouch)
        P(c, plateL, 22f, -31f + bob + crouch, 33f, -22f + bob + crouch, 24f, -8f + bob + crouch, 20f, -12f + bob + crouch)
        for (i in 0..3) D(c, 25f + i * 3.4f, -24f + i * 7f + bob + crouch, 1.5f, plateD)
        L(c, 23f, -12f + bob + crouch, 37f, -10f + bob + crouch, 1.2f, plateD)
        // the head: mandibles that snap, antennae, hot eyes
        val hx = 38f; val hy = -6f + bob + crouch
        ball(c, hx, hy, 9.5f, shD, sh, shL)
        val m = 3f + act * 7f
        L(c, hx + 6f, hy + 2f, hx + 17f, hy - m * 0.4f, 4f, plate); L(c, hx + 17f, hy - m * 0.4f, hx + 21f, hy + 5f - m * 0.4f, 3f, plate)
        L(c, hx + 6f, hy + 6f, hx + 17f, hy + 6f + m * 0.6f, 4f, plateD); L(c, hx + 17f, hy + 6f + m * 0.6f, hx + 21f, hy + 1f + m * 0.6f, 3f, plateD)
        L(c, hx + 3f, hy - 8f, hx + 14f, hy - 22f + sin(t * 4f) * 2f, 1.6f, shD); L(c, hx + 14f, hy - 22f + sin(t * 4f) * 2f, hx + 20f, hy - 20f, 1.6f, shD)
        glow(c, hx + 4f, hy - 2f, 8f, rgb(0xFF, 0x70, 0x20), 130)
        D(c, hx + 4f, hy - 2f, 2.6f, rgb(0xFF, 0x90, 0x30)); D(c, hx + 4.4f, hy - 2.4f, 1f, rgb(0xFF, 0xF0, 0xC0))
    }

    private fun ring(c: ArtCanvas, x: Float, y: Float, r: Float, w: Float, col: Int) = c.ring(F * x, y, r, w, k(col))

    // ---------------------------------------------------------------- tells
    /**
     * The Tunnel Charge, drawn on the ground in world coordinates: a trail of dirt mounds behind the digging rat at
     * (x, y) travelling along (dx, dy), cracks in the ground, flying dirt. frozenAt: where it has committed to burst up
     * ((tx, ty), a ring that closes in), or null while it is still following.
     */
    fun drawTunnel(c: ArtCanvas, x: Float, y: Float, dx: Float, dy: Float, t: Float, tx: Float = 0f, ty: Float = 0f, commit: Float = -1f) {
        val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        val ux = dx / d; val uy = dy / d
        val dirt = rgb(0x4A, 0x36, 0x24); val dirtL = rgb(0x7A, 0x5C, 0x3A); val dirtD = rgb(0x2E, 0x20, 0x14)
        // the mounds, oldest (flattest) first
        for (i in 6 downTo 0) {
            val bx = x - ux * i * 26f; val by = y - uy * i * 26f + 6f
            val h = (26f - i * 2.6f) * (0.85f + 0.15f * sin(t * 18f + i))
            val w = 30f - i * 2.2f
            c.oval(bx - w, by - h * 0.6f + 6f, bx + w, by + 8f, al(dirtD, 90))
            c.oval(bx - w * 0.9f, by - h, bx + w * 0.9f, by + 6f, al(dirt, 230 - i * 14))
            c.oval(bx - w * 0.6f, by - h * 0.95f, bx + w * 0.3f, by - h * 0.2f, al(dirtL, 200 - i * 14))
            // a crack in the ground beside it
            if (i % 2 == 1) c.line(bx - uy * w, by + ux * w * 0.3f, bx - uy * (w + 12f), by + ux * 4f + 6f, 1.8f, al(dirtD, 170))
        }
        // the head mound: a ridge that bulges up and spits dirt
        c.oval(x - 38f, y - 30f, x + 38f, y + 16f, al(dirtD, 120))
        c.oval(x - 32f, y - 36f + sin(t * 16f) * 2f, x + 32f, y + 10f, dirt)
        c.oval(x - 22f, y - 32f, x + 8f, y - 12f, dirtL)
        c.oval(x + 4f, y - 22f, x + 20f, y - 8f, al(dirtD, 200))
        for (i in 0..5) {
            val ph = (t * 3f + i * 0.17f) % 1f
            val a = i * 1.7f + t * 2f
            c.disc(x + cos(a) * 20f - ux * ph * 14f, y - 18f - ph * 44f + sin(a) * 3f, 4.2f - ph * 2.2f, al(dirtL, (230 * (1f - ph)).toInt()))
        }
        // the spot it has committed to: a ring closing in, with a mound swelling in the middle
        if (commit >= 0f) {
            val p = commit.coerceIn(0f, 1f)
            c.ring(tx, ty, 100f, 4f, al(rgb(0xFF, 0x60, 0x30), 90 + (120 * p).toInt()))
            c.ring(tx, ty, 100f * (1f - p * 0.7f), 5f, al(rgb(0xFF, 0xB0, 0x40), 200))
            c.disc(tx, ty, 10f + 18f * p, al(dirt, 220))
            c.oval(tx - 8f - 12f * p, ty - 10f - 14f * p, tx + 8f + 12f * p, ty + 6f, al(dirtL, 220))
            for (i in 0..7) { val a = i * 0.785f; c.line(tx + cos(a) * 100f * (1f - p * 0.7f), ty + sin(a) * 100f * (1f - p * 0.7f), tx + cos(a) * (100f * (1f - p * 0.7f) - 14f), ty + sin(a) * (100f * (1f - p * 0.7f) - 14f), 3f, al(rgb(0xFF, 0xB0, 0x40), 200)) }
        }
    }

    // ---------------------------------------------------------------- v7.84 tells (world coordinates)
    private fun lane(c: ArtCanvas, x: Float, y: Float, ux: Float, uy: Float, len: Float, half: Float, p: Float, col: Int) {
        val nx = -uy * half; val ny = ux * half
        c.poly(floatArrayOf(x + nx, y + ny, x + ux * len + nx, y + uy * len + ny, x + ux * len - nx, y + uy * len - ny, x - nx, y - ny), al(col, 34 + (30 * p).toInt()))
        val fl2 = len * p
        c.poly(floatArrayOf(x + nx, y + ny, x + ux * fl2 + nx, y + uy * fl2 + ny, x + ux * fl2 - nx, y + uy * fl2 - ny, x - nx, y - ny), al(col, 70 + (100 * p).toInt()))
        c.line(x + nx, y + ny, x + ux * len + nx, y + uy * len + ny, 3f, al(col, 190)); c.line(x - nx, y - ny, x + ux * len - nx, y + uy * len - ny, 3f, al(col, 190))
        c.line(x + ux * len + nx, y + uy * len + ny, x + ux * len - nx, y + uy * len - ny, 3f, al(col, 190))
    }

    /**
     * What a medium monster is about to do (cast kinds 141..160), drawn on the ground under it. (x, y): the monster,
     * (ax, ay): where it is aimed, p: 0..1 through the wind-up.
     */
    fun drawTell(c: ArtCanvas, kind: Int, x: Float, y: Float, ax: Float, ay: Float, p: Float, t: Float) {
        val dx = ax - x; val dy = ay - y
        val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        val ux = dx / d; val uy = dy / d
        val red = rgb(0xFF, 0x50, 0x30); val orange = rgb(0xFF, 0xA0, 0x40)
        when (kind) {
            Med784K.WEB -> {
                val web = rgb(0xE8, 0xF0, 0xF0)
                for (i in 1..9) { val f = i / 9f * 430f; c.disc(x + ux * f, y - 8f + uy * f, 2.2f, al(web, (60 + 120 * p).toInt())) }
                c.disc(x + ux * 20f, y - 8f + uy * 20f, 4f + 10f * p, al(web, 230))
                c.ring(x + ux * 20f, y - 8f + uy * 20f, 6f + 12f * p, 2f, al(rgb(0x88, 0xFF, 0xA0), 160))
            }
            Med784K.DROP -> {
                val r = Spider784.DROP_R
                c.oval(ax - r * (0.25f + 0.75f * p), ay - r * (0.25f + 0.75f * p) * 0.55f, ax + r * (0.25f + 0.75f * p), ay + r * (0.25f + 0.75f * p) * 0.55f, al(rgb(0, 0, 0), 60 + (80 * p).toInt()))
                c.ring(ax, ay, r, 4f, al(red, 110 + (110 * p).toInt()))
                c.ring(ax, ay, r * (1f - p * 0.8f), 3f, al(orange, 200))
                // the spider comes down its thread
                val hgt = 240f * (1f - p)
                c.line(ax, ay - 260f, ax, ay - hgt - 8f, 1.6f, al(rgb(0xE8, 0xF0, 0xF0), 200))
                val sx = ax; val sy = ay - hgt
                c.disc(sx, sy, 9f, rgb(0x24, 0x1A, 0x34)); c.disc(sx, sy - 7f, 6f, rgb(0x3C, 0x30, 0x4C))
                for (i in 0..3) { val s = if (i % 2 == 0) -1f else 1f; val k = i / 2 + 1f; c.line(sx, sy - 3f, sx + s * 13f * k, sy - 10f + sin(t * 18f + i) * 3f, 2f, rgb(0x24, 0x1A, 0x34)); c.line(sx + s * 13f * k, sy - 10f + sin(t * 18f + i) * 3f, sx + s * 20f * k, sy + 5f, 1.6f, rgb(0x24, 0x1A, 0x34)) }
                c.disc(sx - 2.5f, sy - 8f, 1.5f, rgb(0xFF, 0x40, 0x28)); c.disc(sx + 2.5f, sy - 8f, 1.5f, rgb(0xFF, 0x40, 0x28))
            }
            Med784K.HLUNGE -> lane(c, x, y, ux, uy, Hound784.lungeLen(d), Hound784.LUNGE_W * 0.5f, p, red)
            Med784K.HOWL -> {
                val col = rgb(0xB8, 0xE8, 0x50)
                for (i in 0..2) { val q = ((p * 1.5f - i * 0.25f)).coerceIn(0f, 1f); if (q > 0f) c.ring(x, y - 10f, 40f + q * 110f, 3f, al(col, (200 * (1f - q)).toInt())) }
                c.ring(x, y, 55f, 2f, al(col, 100))
            }
            Med784K.TONGUE -> {
                val col = rgb(0xE0, 0x60, 0x80)
                lane(c, x, y - 6f, ux, uy, min(Toad784.TONGUE_MAX, d + 40f), Toad784.TONGUE_W * 0.5f, p, col)
            }
            Med784K.SLAM -> {
                val r = Toad784.SLAM_R
                val spot = Toad784.slamSpot(x, y, ax, ay)
                val sx = spot[0]; val sy = spot[1]
                c.disc(sx, sy, r * p, al(red, 40 + (50 * p).toInt()))
                c.ring(sx, sy, r, 4f, al(red, 140 + (90 * p).toInt()))
                c.ring(sx, sy, r * (1f - p * 0.85f), 3f, al(orange, 210))
                for (i in 0..3) { val a = i * 1.5708f + 0.785f; c.line(sx + cos(a) * r * 0.2f, sy + sin(a) * r * 0.2f, sx + cos(a) * r * 0.45f, sy + sin(a) * r * 0.45f, 2.4f, al(orange, 180)) }
                c.line(x, y, sx, sy, 1.6f, al(orange, 90))
            }
            Med784K.SCYTHE -> {
                val r = Scarecrow784.SCYTHE_R
                c.ring(x, y, r, 4f, al(red, 120 + (100 * p).toInt()))
                c.disc(x, y, r * p, al(red, 30 + (40 * p).toInt()))
                val a0 = t * 0f + atan2(uy, ux)
                for (i in 0..5) { val a = a0 + p * 6.2832f - i * 0.18f; c.line(x, y, x + cos(a) * r, y + sin(a) * r, 5f - i * 0.7f, al(orange, 210 - i * 32)) }
            }
            Med784K.CROWS -> {
                val col = rgb(0x30, 0x2A, 0x3C)
                c.ring(x, y - 40f, 30f + 24f * p, 3f, al(col, 180))
                for (i in 0..5) { val ph = (p * 2f + i * 0.17f) % 1f; val a = i * 1.047f + t * 2f; c.disc(x + cos(a) * (24f + ph * 40f), y - 50f - ph * 30f, 3.2f, al(rgb(0x18, 0x14, 0x20), (230 * (1f - ph)).toInt())) }
            }
            Med784K.CURL -> {
                lane(c, x, y, ux, uy, Beetle784.rollLength(), Beetle784.ROLL_HIT_R, p, red)
                c.ring(x, y, 40f + 14f * sin(p * 20f), 3f, al(orange, 180))
            }
            Med784K.ROLL -> {
                // faint streaks along the line it is travelling
                for (i in 0..3) c.line(x + ux * 40f - uy * (i - 1.5f) * 26f, y + uy * 40f + ux * (i - 1.5f) * 26f, x + ux * 190f - uy * (i - 1.5f) * 26f, y + uy * 190f + ux * (i - 1.5f) * 26f, 2.4f, al(rgb(0xE0, 0xD0, 0xA0), 90))
            }
        }
    }
}
