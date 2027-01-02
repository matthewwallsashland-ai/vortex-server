package com.vortex.mmorpg

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * v7.79 art for the set-piece monsters and bosses, drawn on an ArtCanvas around the monster's centre (0, 0)
 * (up is negative y), so the game and the desktop previews draw exactly the same thing.
 * face: +1 looking right, -1 looking left. act: 0..1, how far an attack or cast has wound up.
 */
object MonsterArt779 {
    const val GHOUL = 0; const val CULTIST = 1; const val GARGOYLE = 2; const val WISP = 3; const val HOUND = 4
    const val IMP = 5; const val WITCH = 6; const val NECRO = 7; const val SERPENT = 8

    private var fl = false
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
    // shorthand drawing with the flash tint and the facing mirror
    private var F = 1f
    private fun L(c: ArtCanvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, col: Int) = c.line(F * x1, y1, F * x2, y2, w, k(col))
    private fun D(c: ArtCanvas, x: Float, y: Float, r: Float, col: Int) = c.disc(F * x, y, r, k(col))
    private fun O(c: ArtCanvas, l: Float, t: Float, r: Float, b: Float, col: Int) { val a = F * l; val bb = F * r; c.oval(min(a, bb), t, max(a, bb), b, k(col)) }
    private fun P(c: ArtCanvas, col: Int, vararg p: Float) { val q = p.copyOf(); var i = 0; while (i < q.size) { q[i] *= F; i += 2 }; c.poly(q, k(col)) }
    private fun R(c: ArtCanvas, x: Float, y: Float, r: Float, w: Float, col: Int) = c.ring(F * x, y, r, w, k(col))
    /** A ball shaded like a lit sphere (light from the upper left). */
    private fun ball(c: ArtCanvas, x: Float, y: Float, r: Float, dark: Int, mid: Int, lite: Int) {
        D(c, x, y, r, dark); D(c, x - r * 0.12f, y - r * 0.12f, r * 0.82f, mid); D(c, x - r * 0.32f, y - r * 0.36f, r * 0.38f, lite)
    }

    /** One creature. state: necromancer 1 = buffed by the circle; serpent: (ax, ay) is the fountain's centre. */
    fun draw(c: ArtCanvas, kind: Int, face: Float, t: Float, flash: Boolean, act: Float = 0f, state: Int = 0, ax: Float = 0f, ay: Float = 0f) {
        fl = flash; F = if (face < 0f) -1f else 1f
        when (kind) {
            GHOUL -> ghoul(c, t, act)
            CULTIST -> cultist(c, t, act)
            GARGOYLE -> gargoyle(c, t, act)
            WISP -> wisp(c, t, act)
            HOUND -> hound(c, t, act)
            IMP -> imp(c, t, act)
            WITCH -> witch(c, t, act)
            NECRO -> necro(c, t, act, state)
            else -> serpent(c, t, act, ax, ay)
        }
        fl = false; F = 1f
    }

    // ---------------------------------------------------------------- Gravedigger Ghoul
    private fun ghoul(c: ArtCanvas, t: Float, act: Float) {
        val skin = rgb(0x8C, 0x9E, 0x84); val skinD = rgb(0x4E, 0x5E, 0x4A); val skinL = rgb(0xB4, 0xC4, 0xA6)
        val rag = rgb(0x3A, 0x34, 0x2C)
        val sway = sin(t * 3f) * 2f
        // legs, bent
        L(c, -8f, 12f, -14f, 26f, 7f, skinD); L(c, -14f, 26f, -10f, 30f, 6f, skinD)
        L(c, 8f, 12f, 12f, 26f, 7f, skinD); L(c, 12f, 26f, 18f, 30f, 6f, skinD)
        // the shovel behind the far arm: a rusty blade on a cracked haft
        val sw = act * 1.6f
        val a0 = -2.2f + sw
        val hx0 = -18f; val hy0 = 16f
        val hx1 = hx0 + cos(a0) * -1f * 60f; val hy1 = hy0 + sin(a0) * 60f
        L(c, hx0, hy0, hx1, hy1, 5f, rgb(0x6A, 0x4A, 0x2A)); L(c, hx0, hy0, hx1, hy1, 1.6f, rgb(0x9A, 0x74, 0x48))
        val bx = hx0 - (hx1 - hx0) * 0.05f; val by = hy0 - (hy1 - hy0) * 0.05f
        val nx = (hx1 - hx0) / 60f; val ny = (hy1 - hy0) / 60f
        P(c, rgb(0x7A, 0x4A, 0x26), bx - ny * 9f, by + nx * 9f, bx + ny * 9f, by - nx * 9f, bx + ny * 7f - nx * 20f, by - nx * 7f - ny * 20f, bx - nx * 26f, by - ny * 26f, bx - ny * 7f - nx * 20f, by + nx * 7f - ny * 20f)
        P(c, rgb(0xB0, 0x6A, 0x30), bx - ny * 5f, by + nx * 5f, bx + ny * 3f, by - nx * 3f, bx - nx * 16f, by - ny * 16f)
        D(c, bx - nx * 12f + ny * 3f, by - ny * 12f - nx * 3f, 2f, rgb(0x5A, 0x30, 0x18))
        // hunched torso with a ragged tunic
        O(c, -20f, -16f + sway, 20f, 18f, skinD)
        O(c, -18f, -15f + sway, 17f, 15f, skin)
        O(c, -12f, -14f + sway, 4f, -2f + sway, skinL)
        P(c, rag, -19f, 0f, 19f, -2f, 18f, 16f, 10f, 12f, 4f, 18f, -4f, 12f, -12f, 18f, -19f, 14f)
        // spine knobs on the hunched back
        for (i in 0..3) D(c, -14f + i * 3f, -12f + i * 4f + sway, 2.6f, skinL)
        // the head, low and forward
        val hy = -14f + sway
        ball(c, 14f, hy, 13f, skinD, skin, skinL)
        P(c, skinD, 6f, hy + 6f, 26f, hy + 4f, 22f, hy + 12f, 10f, hy + 12f)  // heavy jaw
        for (i in 0..3) L(c, 11f + i * 3.5f, hy + 6f, 11f + i * 3.5f, hy + 9f, 1.6f, rgb(0xE8, 0xE0, 0xC0))
        // glowing eyes
        glow(c, F * 17f, hy - 3f, 12f, rgb(0xC8, 0xFF, 0x60), 120, 3)
        D(c, 13f, hy - 3f, 3f, rgb(0xE8, 0xFF, 0x80)); D(c, 21f, hy - 2f, 2.6f, rgb(0xE8, 0xFF, 0x80))
        D(c, 13f, hy - 3f, 1.2f, rgb(0xFF, 0xFF, 0xFF)); D(c, 21f, hy - 2f, 1.1f, rgb(0xFF, 0xFF, 0xFF))
        // wisps of hair
        L(c, 8f, hy - 11f, 2f, hy - 18f, 1.6f, rgb(0x2A, 0x2A, 0x24)); L(c, 12f, hy - 13f, 10f, hy - 21f, 1.6f, rgb(0x2A, 0x2A, 0x24))
        // the near arm, long, gripping the haft, clawed
        val ex = -4f + sw * 8f; val ey = 10f - sw * 6f
        L(c, 10f, -4f + sway, ex, ey, 6f, skin); L(c, ex, ey, ex + 6f, ey + 6f, 5f, skin)
        for (i in -1..1) L(c, ex + 6f, ey + 6f, ex + 11f + i * 2f, ey + 10f + i * 2f, 1.6f, rgb(0xE0, 0xD8, 0xB8))
    }

    // ---------------------------------------------------------------- Cultist
    private fun cultist(c: ArtCanvas, t: Float, act: Float) {
        val robe = rgb(0x3A, 0x1E, 0x52); val robeD = rgb(0x1E, 0x0E, 0x2E); val robeL = rgb(0x5E, 0x34, 0x82)
        val trim = rgb(0xC8, 0x9A, 0x3A)
        val bob = sin(t * 2.2f) * 1.5f
        // robe: a flared cone
        P(c, robeD, -12f, -16f + bob, 12f, -16f + bob, 22f, 30f, -22f, 30f)
        P(c, robe, -10f, -16f + bob, 10f, -16f + bob, 18f, 29f, -16f, 29f)
        P(c, robeL, -8f, -14f + bob, -2f, -14f + bob, -6f, 28f, -14f, 28f)
        L(c, -21f, 29f, 21f, 29f, 2.4f, trim)
        L(c, 0f, -10f + bob, 0f, 28f, 1.6f, trim)
        // sleeves meeting in front, cradling the orb
        val oy = 2f + bob - act * 6f
        O(c, -4f, -4f + bob, 18f, 8f + bob, robe)
        // the hood
        ball(c, 0f, -24f + bob, 13f, robeD, robe, robeL)
        P(c, robe, -9f, -36f + bob, 3f, -44f + bob, 6f, -34f + bob)
        O(c, -2f, -30f + bob, 12f, -16f + bob, rgb(0x08, 0x04, 0x0E))
        glow(c, F * 6f, -24f + bob, 10f, rgb(0xC0, 0x60, 0xFF), 120, 3)
        D(c, 3f, -24f + bob, 1.8f, rgb(0xE8, 0xB0, 0xFF)); D(c, 9f, -24f + bob, 1.6f, rgb(0xE8, 0xB0, 0xFF))
        // the orb of purple fire
        val pr = 6f + act * 6f + sin(t * 8f) * 1f
        glow(c, F * 16f, oy, pr * 2.6f, rgb(0xA0, 0x40, 0xFF), 150, 4)
        D(c, 16f, oy, pr, rgb(0xB0, 0x60, 0xFF)); D(c, 15f, oy - 1f, pr * 0.55f, rgb(0xF0, 0xD8, 0xFF))
        if (act > 0f) for (i in 0..5) { val a = t * 3f + i * 1.047f; D(c, 16f + cos(a) * (pr + 8f), oy + sin(a) * (pr + 8f) * 0.6f, 1.6f, rgb(0xE0, 0xB0, 0xFF, (200 * act).toInt())) }
        // a pale hand under the orb
        D(c, 14f, oy + pr * 0.7f + 2f, 3f, rgb(0xC8, 0xB8, 0xC0))
    }

    // ---------------------------------------------------------------- Gargoyle
    private fun gargoyle(c: ArtCanvas, t: Float, act: Float) {
        val st = rgb(0x7E, 0x80, 0x86); val stD = rgb(0x3E, 0x40, 0x48); val stL = rgb(0xAE, 0xB0, 0xB6)
        val lift = act * 14f
        // wings: folded when calm, spread when it dives
        val wa = 0.35f + act * 0.9f + sin(t * 2f) * 0.05f
        for (s in listOf(-1f, 1f)) {
            val bx = s * 8f; val by = -14f - lift
            val tx = bx + s * cos(wa) * 44f; val ty = by - sin(wa) * 44f
            P(c, stD, bx, by, tx, ty, tx + s * 8f, ty + 20f, bx + s * 30f, by + 16f, bx + s * 22f, by + 26f, bx + s * 6f, by + 16f)
            P(c, st, bx, by + 2f, tx - s * 2f, ty + 4f, bx + s * 26f, by + 14f, bx + s * 6f, by + 12f)
            L(c, bx, by, tx, ty, 2.4f, stL)
        }
        // crouched legs
        O(c, -20f, 6f - lift, -4f, 26f - lift * 0.5f, stD); O(c, 4f, 6f - lift, 20f, 26f - lift * 0.5f, stD)
        for (s in listOf(-12f, 12f)) for (i in -1..1) L(c, s + i * 4f, 25f - lift * 0.5f, s + i * 5f, 30f - lift * 0.5f, 2f, rgb(0x2A, 0x2A, 0x30))
        // chest
        ball(c, 0f, -4f - lift, 18f, stD, st, stL)
        // cracks
        L(c, -6f, -14f - lift, -2f, -6f - lift, 1.2f, stD); L(c, -2f, -6f - lift, -7f, 2f - lift, 1.2f, stD); L(c, 8f, 0f - lift, 12f, 8f - lift, 1.2f, stD)
        // head with horns and a snarl
        val hy = -24f - lift
        ball(c, 6f, hy, 11f, stD, st, stL)
        P(c, stD, 2f, hy - 8f, -4f, hy - 22f, 6f, hy - 10f); P(c, stD, 10f, hy - 8f, 16f, hy - 21f, 13f, hy - 7f)
        P(c, stD, 8f, hy + 3f, 20f, hy + 2f, 16f, hy + 9f)
        L(c, 10f, hy + 4f, 10f, hy + 7f, 1.4f, rgb(0xE8, 0xE8, 0xE0)); L(c, 15f, hy + 4f, 15f, hy + 7f, 1.4f, rgb(0xE8, 0xE8, 0xE0))
        glow(c, F * 9f, hy - 2f, 10f, rgb(0xFF, 0x8A, 0x20), 130, 3)
        D(c, 6f, hy - 2f, 2.4f, rgb(0xFF, 0xB0, 0x40)); D(c, 13f, hy - 2f, 2.2f, rgb(0xFF, 0xB0, 0x40))
        // arms with claws
        L(c, 12f, -8f - lift, 20f, 8f - lift, 6f, st); for (i in -1..1) L(c, 20f, 8f - lift, 23f + i * 3f, 14f - lift, 1.8f, rgb(0x2A, 0x2A, 0x30))
        L(c, -12f, -8f - lift, -18f, 8f - lift, 6f, stD)
        // moss specks
        D(c, -10f, 4f - lift, 2.2f, rgb(0x5A, 0x7A, 0x3A, 200)); D(c, 4f, 10f - lift, 1.6f, rgb(0x5A, 0x7A, 0x3A, 200))
    }

    // ---------------------------------------------------------------- Will-o'-Wisp
    private fun wisp(c: ArtCanvas, t: Float, act: Float) {
        val fy = sin(t * 3f) * 5f - 8f
        glow(c, 0f, fy, 46f, rgb(0x40, 0x90, 0xFF), 130, 5)
        for (i in 0 until 6) {
            val s = (t * 0.9f + i / 6f) % 1f
            c.disc(sin(t * 2f + i) * 8f, fy + 12f + s * 26f, 2.4f * (1f - s), k(rgb(0x90, 0xD0, 0xFF, (220 * (1f - s)).toInt())))
        }
        val fk = sin(t * 11f) * 2.5f
        fun flame(sc: Float, col: Int) {
            val w = 14f * sc; val h = 34f * sc
            c.poly(floatArrayOf(-w, fy + 6f * sc, -w * 0.8f, fy - h * 0.35f, -w * 0.25f + fk * sc, fy - h * 0.8f, fk * sc * 1.4f, fy - h - 4f * sc, w * 0.4f + fk * sc, fy - h * 0.6f, w * 0.85f, fy - h * 0.25f, w, fy + 6f * sc, 0f, fy + 14f * sc), k(col))
        }
        flame(1.25f, rgb(0x20, 0x50, 0xD0, 170)); flame(1f, rgb(0x40, 0x90, 0xFF, 220)); flame(0.68f, rgb(0x90, 0xE0, 0xFF)); flame(0.38f, rgb(0xF0, 0xFF, 0xFF))
        c.disc(-4f * F + F * 0f, fy - 2f, 2.2f, k(rgb(0x10, 0x20, 0x60))); c.disc(5f * F, fy - 2f, 2.2f, k(rgb(0x10, 0x20, 0x60)))
        if (act > 0f) c.ring(0f, fy, 26f + act * 20f, 2f, k(rgb(0xB0, 0xE8, 0xFF, (200 * (1f - act)).toInt())))
    }

    // ---------------------------------------------------------------- Bone Hound
    private fun hound(c: ArtCanvas, t: Float, act: Float) {
        val bone = rgb(0xE6, 0xDE, 0xC6); val boneD = rgb(0x9A, 0x90, 0x78); val boneL = rgb(0xFF, 0xFA, 0xEA)
        val run = sin(t * 12f)
        val crouch = act * 4f
        // legs (running)
        val legs = floatArrayOf(-16f, -10f, 10f, 16f)
        for (i in legs.indices) {
            val ph = if (i % 2 == 0) run else -run
            val x0 = legs[i]; val y0 = 4f + crouch
            val kx = x0 + ph * 5f; val ky = 16f
            L(c, x0, y0, kx, ky, 3.4f, if (i == 1 || i == 3) boneD else bone)
            L(c, kx, ky, kx + ph * 3f + 3f, 26f, 3f, if (i == 1 || i == 3) boneD else bone)
            D(c, kx, ky, 2.4f, boneL)
        }
        // tail
        L(c, -22f, -2f + crouch, -32f, -12f + sin(t * 9f) * 3f, 2.4f, boneD); D(c, -32f, -12f + sin(t * 9f) * 3f, 2f, bone)
        // spine and ribs
        L(c, -22f, -2f + crouch, 14f, -6f + crouch, 3.6f, bone)
        for (i in 0..4) { val x = -12f + i * 5.5f; L(c, x, -4f + crouch, x - 2f, 6f + crouch, 2.2f, bone); L(c, x - 2f, 6f + crouch, x + 2f, 9f + crouch, 2f, boneD) }
        for (i in 0..7) D(c, -22f + i * 5f, -3f - i * 0.5f + crouch, 1.8f, boneL)
        // the hips and shoulders
        ball(c, -16f, 2f + crouch, 6f, boneD, bone, boneL); ball(c, 12f, 0f + crouch, 6f, boneD, bone, boneL)
        // skull with snapping jaw
        val jaw = if (act > 0f) act * 7f else (0.5f + 0.5f * sin(t * 6f)) * 2f
        val hx = 22f; val hy = -12f + crouch
        ball(c, hx, hy, 8f, boneD, bone, boneL)
        P(c, bone, hx + 4f, hy - 4f, hx + 18f, hy - 1f, hx + 18f, hy + 3f, hx + 4f, hy + 4f)
        P(c, boneD, hx + 2f, hy + 4f, hx + 16f, hy + 4f + jaw, hx + 14f, hy + 7f + jaw, hx + 2f, hy + 8f)
        for (i in 0..2) { L(c, hx + 8f + i * 3.5f, hy + 3f, hx + 8f + i * 3.5f, hy + 6f, 1.2f, boneL); L(c, hx + 8f + i * 3.5f, hy + 4f + jaw, hx + 8f + i * 3.5f, hy + 1.5f + jaw, 1.2f, boneL) }
        P(c, boneD, hx - 4f, hy - 6f, hx - 2f, hy - 15f, hx + 2f, hy - 7f)
        glow(c, F * (hx + 3f), hy - 2f, 8f, rgb(0xFF, 0x40, 0x30), 140, 3)
        D(c, hx + 3f, hy - 2f, 2.2f, rgb(0xFF, 0x60, 0x40))
    }

    // ---------------------------------------------------------------- Imp
    private fun imp(c: ArtCanvas, t: Float, act: Float) {
        val red = rgb(0xC8, 0x36, 0x2A); val redD = rgb(0x6A, 0x16, 0x12); val redL = rgb(0xF0, 0x70, 0x50)
        val hop = -kotlin.math.abs(sin(t * 7f)) * 5f
        val fl2 = sin(t * 20f) * 0.4f
        for (s in listOf(-1f, 1f)) P(c, redD, s * 4f, -6f + hop, s * (22f + fl2 * 4f), -22f + hop, s * 20f, -8f + hop, s * 16f, -2f + hop)
        L(c, -6f, 8f + hop, -12f, 18f + hop, 2f, redD); P(c, redD, -12f, 18f + hop, -16f, 16f + hop, -14f, 22f + hop)
        L(c, -4f, 10f + hop, -6f, 18f, 3f, redD); L(c, 4f, 10f + hop, 6f, 18f, 3f, redD)
        ball(c, 0f, 2f + hop, 10f, redD, red, redL)
        ball(c, 3f, -10f + hop, 8f, redD, red, redL)
        P(c, rgb(0x2A, 0x10, 0x0A), -2f, -15f + hop, -6f, -24f + hop, 1f, -16f + hop); P(c, rgb(0x2A, 0x10, 0x0A), 6f, -15f + hop, 10f, -24f + hop, 9f, -14f + hop)
        D(c, 1f, -11f + hop, 1.8f, rgb(0xFF, 0xE0, 0x40)); D(c, 7f, -11f + hop, 1.8f, rgb(0xFF, 0xE0, 0x40))
        L(c, 0f, -6f + hop, 8f, -7f + hop, 1.4f, rgb(0x2A, 0x08, 0x06))
        if (act > 0f) glow(c, F * 10f, 0f + hop, 12f, rgb(0xFF, 0x90, 0x30), (160 * act).toInt(), 3)
    }

    // ---------------------------------------------------------------- the Great Witch
    private fun witch(c: ArtCanvas, t: Float, act: Float) {
        val robe = rgb(0x22, 0x30, 0x22); val robeD = rgb(0x0E, 0x16, 0x0E); val robeL = rgb(0x3A, 0x52, 0x34)
        val skin = rgb(0x8A, 0xB0, 0x6A); val skinD = rgb(0x4A, 0x6E, 0x3A)
        val hat = rgb(0x1A, 0x14, 0x22); val hatL = rgb(0x3A, 0x2E, 0x48)
        val bob = sin(t * 1.8f) * 2f
        glow(c, 0f, -20f, 90f, rgb(0x70, 0xFF, 0x60), 50, 5)
        // the broom behind her
        L(c, -46f, 40f, 40f, -50f + bob, 4.5f, rgb(0x6A, 0x46, 0x22)); L(c, -46f, 40f, 40f, -50f + bob, 1.6f, rgb(0x9A, 0x70, 0x40))
        P(c, rgb(0xB8, 0x92, 0x48), -40f, 34f, -60f, 46f, -70f, 64f, -54f, 60f, -46f, 66f, -42f, 52f)
        for (i in 0..4) L(c, -44f, 38f, -60f - i * 3f, 52f + i * 3f, 1.4f, rgb(0x8A, 0x6A, 0x30))
        L(c, -44f, 36f, -38f, 30f, 3f, rgb(0x5A, 0x2A, 0x1A))
        // the robe: a wide tattered bell
        P(c, robeD, -16f, -34f + bob, 16f, -34f + bob, 38f, 44f, 30f, 40f, 24f, 48f, 12f, 42f, 2f, 50f, -8f, 42f, -20f, 48f, -30f, 40f, -38f, 46f)
        P(c, robe, -14f, -32f + bob, 14f, -32f + bob, 32f, 40f, -34f, 40f)
        P(c, robeL, -12f, -30f + bob, -2f, -30f + bob, -10f, 38f, -26f, 38f)
        L(c, -30f, 18f, 30f, 18f, 3f, rgb(0x5A, 0x2E, 0x6A))   // a sash
        D(c, 6f, 18f, 4f, rgb(0x9A, 0xFF, 0x7A))
        // a hanging pouch and bones charm
        L(c, -16f, 18f, -20f, 30f, 1.4f, rgb(0x40, 0x30, 0x20)); D(c, -20f, 32f, 4f, rgb(0x6A, 0x4A, 0x2A))
        // the arm raised with a flask
        val ar = act
        val hx = 24f + ar * 6f; val hy = -12f - ar * 30f + bob
        L(c, 10f, -26f + bob, hx, hy, 8f, robe); D(c, hx, hy, 4.5f, skin)
        val fx = hx + 2f; val fy = hy - 10f
        val fcol = if ((t * 0.5f).toInt() % 2 == 0) rgb(0x60, 0xFF, 0x50) else rgb(0x50, 0xA0, 0xFF)
        glow(c, F * fx, fy, 18f, fcol, 140, 3)
        D(c, fx, fy + 2f, 7f, al(fcol, 230)); D(c, fx - 2f, fy, 2.4f, rgb(0xFF, 0xFF, 0xFF, 200)); c.box(F * fx - 2.5f, fy - 12f, F * fx + 2.5f, fy - 5f, k(rgb(0xC8, 0xD8, 0xC8, 220)))
        // the other hand clutching the broom
        D(c, -10f, -6f + bob, 4.5f, skin)
        // the head: green, long nose, warty chin
        val hdY = -44f + bob
        ball(c, 4f, hdY, 13f, skinD, skin, rgb(0xB0, 0xD8, 0x90))
        P(c, skin, 12f, hdY - 2f, 28f, hdY + 6f, 13f, hdY + 5f)
        D(c, 10f, hdY + 11f, 3f, skin); D(c, 12f, hdY + 12f, 1.4f, skinD)
        L(c, 6f, hdY + 7f, 13f, hdY + 7f, 1.4f, rgb(0x2A, 0x10, 0x10))
        glow(c, F * 8f, hdY - 3f, 9f, rgb(0xFF, 0xF0, 0x40), 140, 3)
        D(c, 6f, hdY - 3f, 2.2f, rgb(0xFF, 0xF8, 0x80)); D(c, 13f, hdY - 3f, 2f, rgb(0xFF, 0xF8, 0x80))
        // wild grey hair
        for (i in 0..6) { val a = 2.2f + i * 0.28f; L(c, 0f, hdY - 4f, cos(a) * 24f - 2f, hdY - 2f + sin(a) * 12f + 12f, 2.4f, rgb(0x9A, 0x9A, 0xA4)) }
        // the tall crooked hat
        O(c, -30f, hdY - 16f, 34f, hdY - 4f, hat); O(c, -28f, hdY - 15f, 30f, hdY - 8f, hatL)
        P(c, hat, -16f, hdY - 12f, 18f, hdY - 12f, 10f, hdY - 44f, 20f, hdY - 62f + bob, 2f, hdY - 46f)
        P(c, hatL, -12f, hdY - 13f, -4f, hdY - 13f, 4f, hdY - 44f)
        c.box(min(F * -16f, F * 18f), hdY - 18f, max(F * -16f, F * 18f), hdY - 13f, k(rgb(0x6A, 0x2E, 0x7A)))
        c.box(F * 0f - 4f, hdY - 19f, F * 0f + 4f, hdY - 12f, k(rgb(0xE0, 0xC0, 0x40)))
        D(c, 20f, hdY - 62f + bob, 2.4f, rgb(0x9A, 0xFF, 0x7A))
    }

    // ---------------------------------------------------------------- the Necromancer
    private fun necro(c: ArtCanvas, t: Float, act: Float, state: Int) {
        val robe = rgb(0x24, 0x14, 0x30); val robeD = rgb(0x0C, 0x06, 0x12); val robeL = rgb(0x46, 0x2A, 0x5C)
        val pur = rgb(0xB0, 0x60, 0xFF)
        val buff = state == 1
        val hov = sin(t * 1.6f) * 3f - 4f
        glow(c, 0f, -30f, if (buff) 120f else 80f, pur, if (buff) 110 else 55, 5)
        if (buff) for (i in 0..5) { val a = t * 1.5f + i * 1.047f; c.disc(cos(a) * 54f, -20f + sin(a) * 20f, 3f, k(rgb(0xE0, 0xB0, 0xFF, 220))) }
        // tattered floating robe
        P(c, robeD, -18f, -50f + hov, 18f, -50f + hov, 30f, 34f + hov, 22f, 28f + hov, 16f, 40f + hov, 6f, 30f + hov, -2f, 42f + hov, -10f, 30f + hov, -18f, 40f + hov, -30f, 32f + hov)
        P(c, robe, -16f, -48f + hov, 16f, -48f + hov, 26f, 28f + hov, -26f, 28f + hov)
        P(c, robeL, -12f, -46f + hov, -4f, -46f + hov, -12f, 26f + hov, -22f, 26f + hov)
        // bone trims
        for (i in 0..4) D(c, -20f + i * 10f, 26f + hov, 2.4f, rgb(0xD8, 0xD0, 0xB8))
        L(c, 0f, -40f + hov, 0f, 24f + hov, 2f, rgb(0x7A, 0x40, 0xB0))
        // high collar
        P(c, robeD, -20f, -50f + hov, -26f, -74f + hov, -8f, -56f + hov); P(c, robeD, 20f, -50f + hov, 26f, -74f + hov, 8f, -56f + hov)
        // the staff
        val sx = 26f + act * 4f; val sTop = -96f - act * 10f + hov
        L(c, sx, 44f, sx, sTop, 4f, rgb(0x3A, 0x2A, 0x22)); L(c, sx - 1f, 44f, sx - 1f, sTop, 1.4f, rgb(0x6A, 0x50, 0x3A))
        // skull atop the staff with purple fire
        val fr = 1f + act * 0.6f + (if (buff) 0.3f else 0f)
        glow(c, F * sx, sTop - 14f, 30f * fr, pur, 170, 4)
        for (i in 0..2) { val ph = sin(t * 9f + i * 2f) * 3f; P(c, rgb(0xC0, 0x80, 0xFF, 200), sx - 7f + i * 4f, sTop - 12f, sx - 4f + i * 4f + ph, sTop - 30f * fr - i * 4f, sx - 1f + i * 4f, sTop - 12f) }
        ball(c, sx, sTop - 4f, 8f, rgb(0x9A, 0x90, 0x78), rgb(0xE6, 0xDE, 0xC6), rgb(0xFF, 0xFA, 0xEA))
        D(c, sx - 3f, sTop - 5f, 2f, rgb(0x20, 0x08, 0x30)); D(c, sx + 3f, sTop - 5f, 2f, rgb(0x20, 0x08, 0x30))
        L(c, sx - 3f, sTop + 2f, sx + 3f, sTop + 2f, 1.2f, rgb(0x60, 0x50, 0x40))
        // sleeve and bony hand on the staff
        L(c, 8f, -40f + hov, sx - 2f, -30f + hov, 9f, robe); D(c, sx - 1f, -30f + hov, 4f, rgb(0xD8, 0xD0, 0xB8))
        // the other hand, clawing with dark magic
        L(c, -8f, -40f + hov, -24f, -20f + hov - act * 14f, 8f, robe)
        glow(c, F * -26f, -16f + hov - act * 14f, 14f + act * 10f, pur, 160, 3); D(c, -26f, -16f + hov - act * 14f, 3.5f, rgb(0xD8, 0xD0, 0xB8))
        // hood with a skull face
        val hy = -64f + hov
        ball(c, 0f, hy, 15f, robeD, robe, robeL)
        P(c, robe, -12f, hy - 6f, -2f, hy - 26f, 10f, hy - 8f)
        O(c, -9f, hy - 7f, 11f, hy + 12f, rgb(0x06, 0x02, 0x0A))
        O(c, -6f, hy - 4f, 9f, hy + 10f, rgb(0xC8, 0xC0, 0xA8)); O(c, -4f, hy - 3f, 3f, hy + 4f, rgb(0xE8, 0xE0, 0xC8))
        D(c, -1f, hy + 1f, 2.6f, rgb(0x10, 0x04, 0x18)); D(c, 6f, hy + 1f, 2.6f, rgb(0x10, 0x04, 0x18))
        glow(c, F * 2.5f, hy + 1f, 10f, pur, 160, 3)
        D(c, -1f, hy + 1f, 1.3f, rgb(0xF0, 0xD0, 0xFF)); D(c, 6f, hy + 1f, 1.3f, rgb(0xF0, 0xD0, 0xFF))
        for (i in 0..3) L(c, -2f + i * 2.6f, hy + 7f, -2f + i * 2.6f, hy + 9f, 1f, rgb(0x40, 0x34, 0x30))
    }

    // ---------------------------------------------------------------- the Giant Spectral Serpent
    private fun serpent(c: ArtCanvas, t: Float, act: Float, ax: Float, ay: Float) {
        val body = rgb(0x50, 0x9C, 0xFF, 175); val bodyD = rgb(0x1E, 0x4A, 0xB0, 190); val bodyL = rgb(0xB0, 0xE4, 0xFF, 200)
        val belly = rgb(0xD8, 0xF4, 0xFF, 170)
        val rise = 120f + act * 20f
        // the coil: from the fountain's water up to the head over its spot
        val n = 22
        val pts = ArrayList<FloatArray>()
        // a column out of the water that arcs over to the head, high above its spot
        val c1x = ax * 0.6f; val c1y = ay - 300f
        for (i in 0..n) {
            val s = i / n.toFloat()
            val wob = sin(t * 2.4f + s * 7f) * 10f * (1f - s * 0.6f)
            val bx = (1 - s) * (1 - s) * ax + 2 * (1 - s) * s * c1x + s * s * 0f + wob
            val by = (1 - s) * (1 - s) * ay + 2 * (1 - s) * s * c1y + s * s * (-rise - 40f) + wob * 0.3f
            pts.add(floatArrayOf(bx, by, 30f - s * 10f + sin(s * 3f) * 3f))
        }
        // water ripples where it rises and over its spot
        for (r in 0..2) { val ph = (t * 0.8f + r / 3f) % 1f; c.ring(ax, ay, 30f + ph * 60f, 2.4f, k(rgb(0xB0, 0xE0, 0xFF, (150 * (1f - ph)).toInt()))) }
        glow(c, 0f, -rise * 0.5f, 150f, rgb(0x60, 0xB0, 0xFF), 60, 5)
        for (i in 0..n) { val p = pts[i]; c.disc(p[0] + 4f, p[1] + 5f, p[2], k(bodyD)) }
        for (i in 0..n) { val p = pts[i]; c.disc(p[0], p[1], p[2] * 0.92f, k(body)) }
        for (i in 0..n) { val p = pts[i]; c.disc(p[0] - p[2] * 0.3f, p[1] - p[2] * 0.35f, p[2] * 0.36f, k(bodyL)) }
        // belly scales and dorsal fins
        for (i in 1 until n step 2) { val p = pts[i]; c.oval(p[0] - p[2] * 0.5f, p[1] + p[2] * 0.2f, p[0] + p[2] * 0.5f, p[1] + p[2] * 0.62f, k(belly)) }
        for (i in 2 until n step 3) { val p = pts[i]; c.poly(floatArrayOf(p[0] - 8f, p[1] - p[2] * 0.8f, p[0] + 2f, p[1] - p[2] - 18f, p[0] + 10f, p[1] - p[2] * 0.8f), k(rgb(0x80, 0xD0, 0xFF, 170))) }
        // the head
        val hp = pts[n]
        val hx = hp[0]; val hy = hp[1]
        val jaw = act * 16f
        glow(c, hx, hy, 70f, rgb(0x70, 0xC0, 0xFF), 90, 4)
        val f = F
        c.poly(floatArrayOf(hx - f * 28f, hy - 14f, hx + f * 10f, hy - 24f, hx + f * 48f, hy - 10f, hx + f * 52f, hy + 2f, hx + f * 10f, hy + 6f, hx - f * 26f, hy + 10f), k(rgb(0x3E, 0x86, 0xF0, 215)))
        c.poly(floatArrayOf(hx - f * 20f, hy - 12f, hx + f * 10f, hy - 20f, hx + f * 36f, hy - 12f, hx + f * 10f, hy - 8f), k(rgb(0xA8, 0xE0, 0xFF, 200)))
        c.poly(floatArrayOf(hx - f * 20f, hy + 8f, hx + f * 8f, hy + 6f + jaw * 0.4f, hx + f * 46f, hy + 6f + jaw, hx + f * 40f, hy + 14f + jaw, hx + f * 4f, hy + 16f), k(rgb(0x2E, 0x6A, 0xD0, 215)))
        if (jaw > 2f) {
            c.poly(floatArrayOf(hx + f * 10f, hy + 4f, hx + f * 48f, hy + 2f, hx + f * 44f, hy + 6f + jaw), k(rgb(0x10, 0x18, 0x40, 220)))
            for (i in 0..2) { c.poly(floatArrayOf(hx + f * (22f + i * 9f), hy + 3f, hx + f * (25f + i * 9f), hy + 3f, hx + f * (23.5f + i * 9f), hy + 9f), k(rgb(0xF0, 0xFA, 0xFF))) }
        }
        // horns / frills
        c.poly(floatArrayOf(hx - f * 14f, hy - 16f, hx - f * 40f, hy - 40f, hx - f * 4f, hy - 20f), k(rgb(0x90, 0xD8, 0xFF, 190)))
        c.poly(floatArrayOf(hx - f * 20f, hy - 8f, hx - f * 50f, hy - 22f, hx - f * 16f, hy - 2f), k(rgb(0x70, 0xC0, 0xFF, 170)))
        glow(c, hx + f * 18f, hy - 12f, 16f, rgb(0xFF, 0xFF, 0xFF), 170, 3)
        c.disc(hx + f * 18f, hy - 12f, 4.5f, k(rgb(0xFF, 0xFF, 0xFF))); c.disc(hx + f * 19f, hy - 12f, 2f, k(rgb(0x30, 0x80, 0xFF)))
        // mist motes drifting off it
        for (i in 0 until 8) { val s = (t * 0.4f + i * 0.125f) % 1f; val p = pts[(i * 3) % (n + 1)]; c.disc(p[0] + sin(i * 2.1f + t) * 10f, p[1] - s * 50f, 2.4f, k(rgb(0xD0, 0xF0, 0xFF, (200 * (1f - s)).toInt()))) }
    }

    /** The serpent under the water: ripples at its spot. */
    fun serpentUnder(c: ArtCanvas, x: Float, y: Float, t: Float) {
        for (r in 0..3) { val ph = (t * 1.2f + r / 4f) % 1f; c.ring(x, y, 20f + ph * 80f, 3f, rgb(0x90, 0xD0, 0xFF, (190 * (1f - ph)).toInt())) }
        c.oval(x - 40f, y - 10f, x + 40f, y + 10f, rgb(0x30, 0x60, 0xC0, 90))
    }

    // ================================================================ attack tells (world coordinates)
    private fun dashedLine(c: ArtCanvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, col: Int, dash: Float = 22f) {
        val dx = x2 - x1; val dy = y2 - y1; val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        var s = 0f
        while (s < d) { val e = min(d, s + dash * 0.6f); c.line(x1 + dx / d * s, y1 + dy / d * s, x1 + dx / d * e, y1 + dy / d * e, w, col); s += dash }
    }
    private fun band(c: ArtCanvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, fill: Int, edge: Int, prog: Float) {
        val dx = x2 - x1; val dy = y2 - y1; val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        val nx = -dy / d * w / 2f; val ny = dx / d * w / 2f
        c.poly(floatArrayOf(x1 + nx, y1 + ny, x2 + nx, y2 + ny, x2 - nx, y2 - ny, x1 - nx, y1 - ny), fill)
        val px = x1 + dx * prog; val py = y1 + dy * prog
        c.poly(floatArrayOf(x1 + nx, y1 + ny, px + nx, py + ny, px - nx, py - ny, x1 - nx, y1 - ny), al(edge, 90))
        c.line(x1 + nx, y1 + ny, x2 + nx, y2 + ny, 3f, edge); c.line(x1 - nx, y1 - ny, x2 - nx, y2 - ny, 3f, edge)
    }
    private fun zone(c: ArtCanvas, x: Float, y: Float, r: Float, col: Int, prog: Float, t: Float) {
        c.disc(x, y, r, al(col, 50)); c.disc(x, y, r * prog, al(col, 80))
        c.ring(x, y, r, 4f, al(col, 220)); c.ring(x, y, r + 6f + sin(t * 12f) * 3f, 1.6f, al(col, 140))
    }

    /** One cast's tell. (bx, by) the caster, (ax, ay) its aim; prog 0..1 how far it has wound up. */
    fun drawCast(c: ArtCanvas, kind: Int, bx: Float, by: Float, ax: Float, ay: Float, prog: Float, t: Float) {
        val p = prog.coerceIn(0f, 1f)
        when (kind) {
            SetBoss.K_POISON, SetBoss.K_FROST -> {
                val col = if (kind == SetBoss.K_POISON) rgb(0x70, 0xFF, 0x50) else rgb(0x60, 0xB0, 0xFF)
                zone(c, ax, ay, SetBoss.POOL_R, col, p, t)
                // the flask's arc
                val mx = (bx + ax) / 2f; val my = min(by, ay) - 140f
                var lx = bx; var ly = by - 60f
                for (i in 1..12) { val s = i / 12f; val x = (1 - s) * (1 - s) * bx + 2 * (1 - s) * s * mx + s * s * ax; val y = (1 - s) * (1 - s) * (by - 60f) + 2 * (1 - s) * s * my + s * s * ay; if (i % 2 == 0) c.line(lx, ly, x, y, 2f, al(col, 160)); lx = x; ly = y }
            }
            SetBoss.K_HEX -> {
                val col = rgb(0xC0, 0x50, 0xFF)
                zone(c, ax, ay, SetBoss.HEX_R, col, p, t)
                val r = SetBoss.HEX_R * 0.8f
                for (i in 0..4) { val a1 = t * 1.5f - PI.toFloat() / 2f + i * 2f * PI.toFloat() / 5f; val a2 = a1 + 4f * PI.toFloat() / 5f; c.line(ax + cos(a1) * r, ay + sin(a1) * r * 0.8f, ax + cos(a2) * r, ay + sin(a2) * r * 0.8f, 2.4f, al(col, 220)) }
                dashedLine(c, bx, by - 80f, ax, ay, 2f, al(col, 150))
            }
            SetBoss.K_IMPS -> {
                for (i in 0..5) { val a = t * 3f + i * 1.047f; val r = 60f + 30f * p; c.disc(bx + cos(a) * r, by + 20f + sin(a) * r * 0.5f, 5f, rgb(0xFF, 0x70, 0x30, 220)) }
                c.ring(bx, by + 20f, 70f + 30f * p, 3f, rgb(0xFF, 0x60, 0x30, 180))
            }
            SetBoss.K_BROOM -> band(c, bx, by, ax, ay, SetBoss.BROOM_W, rgb(0x60, 0xFF, 0x50, 50), rgb(0x90, 0xFF, 0x70), p)
            SetBoss.K_RAISE -> {
                for (s in SetBoss.raiseSpots(SetBoss.RAISE_N, t * 0.2f)) { c.ring(s[0], s[1], 26f + 14f * p, 3f, rgb(0xC0, 0x80, 0xFF, 220)); c.disc(s[0], s[1], 18f * p, rgb(0x40, 0x10, 0x60, 150)) }
                c.ring(SetBoss.CIRCLE_X, SetBoss.CIRCLE_Y, SetBoss.CIRCLE_R, 5f, rgb(0xD0, 0x90, 0xFF, (120 + 120 * p).toInt()))
            }
            SetBoss.K_VOLLEY -> {
                val a0 = SetBoss.angleTo(bx, by, ax, ay)
                for (a in SetBoss.volley(a0)) dashedLine(c, bx, by - 40f, bx + cos(a) * 300f * (0.4f + 0.6f * p), by - 40f + sin(a) * 300f * (0.4f + 0.6f * p), 3f, rgb(0xC0, 0x70, 0xFF, 190))
            }
            SetBoss.K_DRAIN -> {
                dashedLine(c, bx, by - 50f, ax, ay, 2f + 3f * p, rgb(0xE0, 0x40, 0x90, 200), 18f)
                zone(c, ax, ay, 40f, rgb(0xE0, 0x40, 0x90), p, t)
            }
            SetBoss.K_JET -> band(c, bx, by - 40f, ax, ay, SetBoss.JET_W, rgb(0x60, 0xC0, 0xFF, 50), rgb(0xA0, 0xE0, 0xFF), p)
            SetBoss.K_COIL -> {
                val mid = (SetBoss.COIL_IN + SetBoss.COIL_OUT) / 2f; val w = SetBoss.COIL_OUT - SetBoss.COIL_IN
                c.ring(SetBoss.FOUNT_X, SetBoss.FOUNT_Y, mid, w, rgb(0x60, 0xB0, 0xFF, (40 + 50 * p).toInt()))
                c.ring(SetBoss.FOUNT_X, SetBoss.FOUNT_Y, SetBoss.COIL_OUT, 4f, rgb(0xA0, 0xE0, 0xFF, 220)); c.ring(SetBoss.FOUNT_X, SetBoss.FOUNT_Y, SetBoss.COIL_IN, 3f, rgb(0xA0, 0xE0, 0xFF, 180))
                val sweep = p * 2f * PI.toFloat()
                for (i in 0..16) { val a = i / 16f * sweep; c.disc(SetBoss.FOUNT_X + cos(a) * mid, SetBoss.FOUNT_Y + sin(a) * mid * 0.85f, 7f, rgb(0xD0, 0xF0, 0xFF, 200)) }
            }
            SetBoss.K_BITE -> zone(c, ax, ay, SetBoss.BITE_R, rgb(0xFF, 0x70, 0x60), p, t)
            SetBoss.K_DIVE -> { zone(c, ax, ay, SetBoss.SURF_R, rgb(0x80, 0xD0, 0xFF), p, t); serpentUnder(c, ax, ay, t) }
            Mon779K.GDIVE -> { zone(c, ax, ay, Mon779.GARG_SLAM_R, rgb(0xFF, 0x9A, 0x40), p, t); c.oval(ax - 30f * p, ay - 9f * p, ax + 30f * p, ay + 9f * p, rgb(0, 0, 0, 120)) }
            Mon779K.CBOLT -> dashedLine(c, bx, by, ax, ay, 2f, rgb(0xC0, 0x70, 0xFF, (100 + 120 * p).toInt()))
            Mon779K.LUNGE -> {
                val col = rgb(0xD8, 0xFF, 0x70)
                band(c, bx, by, ax, ay, 46f, al(col, 40), al(col, 210), p)
            }
        }
    }

    /** A witch's pool on the ground: kind K_POISON (green, hurts) or K_FROST (blue, slows). life 0..1 left. */
    fun drawPool(c: ArtCanvas, x: Float, y: Float, kind: Int, life: Float, t: Float) {
        val poison = kind == SetBoss.K_POISON
        val col = if (poison) rgb(0x60, 0xE0, 0x40) else rgb(0x50, 0xA0, 0xFF)
        val a = (min(1f, life * 4f) * 255).toInt()
        val r = SetBoss.POOL_R
        c.oval(x - r, y - r * 0.62f, x + r, y + r * 0.62f, al(col, a * 70 / 255))
        c.oval(x - r * 0.8f, y - r * 0.5f, x + r * 0.8f, y + r * 0.5f, al(col, a * 110 / 255))
        c.oval(x - r * 0.4f, y - r * 0.3f, x + r * 0.2f, y - r * 0.05f, al(rgb(0xFF, 0xFF, 0xFF), a * 60 / 255))
        for (i in 0 until 5) {
            val s = (t * 0.9f + i * 0.2f) % 1f
            val bx = x + cos(i * 2.4f) * r * 0.5f; val by = y + sin(i * 2.4f) * r * 0.3f
            c.ring(bx, by - s * 6f, 3f + s * 6f, 1.4f, al(if (poison) rgb(0xC0, 0xFF, 0x90) else rgb(0xD0, 0xF0, 0xFF), (a * (1f - s)).toInt()))
        }
    }
}

/** v7.79 cast kinds of the regular monsters (81..99 belong to the set pieces; the bosses use 81..95). */
object Mon779K {
    const val GDIVE = 97
    const val CBOLT = 98
    /** Not a cast: the ghoul's lunge tell (drawn from its own timer). */
    const val LUNGE = 99
}
