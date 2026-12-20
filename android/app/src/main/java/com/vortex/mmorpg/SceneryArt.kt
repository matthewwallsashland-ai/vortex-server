package com.vortex.mmorpg

import kotlin.math.cos
import kotlin.math.sin

/** The few drawing calls the scenery needs. GameView backs it with an Android Canvas; the tests and the
 *  preview back it with plain Java 2D, so both draw exactly the same picture. Colours are ARGB ints. */
interface ArtCanvas {
    fun line(x1: Float, y1: Float, x2: Float, y2: Float, w: Float, c: Int)   // round caps
    fun disc(x: Float, y: Float, r: Float, c: Int)
    fun oval(l: Float, t: Float, r: Float, b: Float, c: Int)
    fun box(l: Float, t: Float, r: Float, b: Float, c: Int)
    fun poly(pts: FloatArray, c: Int)       // filled polygon, x,y pairs
    fun ring(x: Float, y: Float, r: Float, w: Float, c: Int)
}

/**
 * v7.74 Scenery art. Every prop is drawn around its baseline point (0,0): x to the right, up is negative y.
 * Static kinds are baked into small bitmaps once; live kinds (glow, sway, drift) are drawn every frame.
 */
object SceneryArt {
    fun col(r: Int, g: Int, b: Int, a: Int = 255): Int = (a shl 24) or (r shl 16) or (g shl 8) or b

    private val SH = col(0, 0, 0, 70)
    private val WOOD_D = col(0x2E, 0x24, 0x1E)
    private val WOOD = col(0x3A, 0x2E, 0x26)
    private val WOOD_L = col(0x54, 0x42, 0x32)
    private val STONE = col(0x8A, 0x8A, 0x86)
    private val STONE_D = col(0x6A, 0x6A, 0x66)
    private val STONE_DD = col(0x4A, 0x46, 0x40)
    private val STONE_L = col(0xA4, 0xA2, 0x9A)
    private val BONE = col(0xE8, 0xE8, 0xDC)
    private val BONE_D = col(0xB8, 0xB4, 0xA0)
    private val MOSS = col(0x3A, 0x5E, 0x2A)

    /** Kinds drawn live every frame; the rest are baked. */
    fun isBaked(kind: Int): Boolean = when (kind) {
        SceneryRules.CRYSTAL, SceneryRules.RUNE, SceneryRules.MIST, SceneryRules.WISPS,
        SceneryRules.SCORCH, SceneryRules.CAMPFIRE, SceneryRules.BANNER -> false
        else -> true
    }

    /** halfWidth, up, down in pixels (size 1.0) - a box every static drawing stays inside. */
    fun extents(kind: Int): IntArray = when (kind) {
        SceneryRules.TREE -> intArrayOf(78, 124, 12)
        SceneryRules.GREAT_TREE -> intArrayOf(96, 170, 20)
        SceneryRules.STUMP -> intArrayOf(24, 28, 8)
        SceneryRules.LOG -> intArrayOf(44, 26, 10)
        SceneryRules.BUSH -> intArrayOf(32, 42, 6)
        SceneryRules.THORNS -> intArrayOf(48, 30, 10)
        SceneryRules.ROCKS -> intArrayOf(30, 20, 8)
        SceneryRules.BOULDER -> intArrayOf(44, 56, 12)
        SceneryRules.BONES -> intArrayOf(30, 14, 10)
        SceneryRules.SKULLS -> intArrayOf(30, 28, 10)
        SceneryRules.RIBS -> intArrayOf(60, 48, 12)
        SceneryRules.GRAVE -> intArrayOf(26, 54, 10)
        SceneryRules.PILLAR -> intArrayOf(42, 86, 12)
        SceneryRules.RUIN -> intArrayOf(56, 50, 12)
        SceneryRules.CART -> intArrayOf(64, 62, 14)
        SceneryRules.CRACKS -> intArrayOf(50, 16, 24)
        else -> intArrayOf(64, 96, 24)   // live kinds
    }

    fun drawStatic(c: ArtCanvas, kind: Int, v: Int) {
        when (kind) {
            SceneryRules.TREE -> tree(c, v)
            SceneryRules.GREAT_TREE -> greatTree(c, v)
            SceneryRules.STUMP -> stump(c, v)
            SceneryRules.LOG -> log(c, v)
            SceneryRules.BUSH -> bush(c, v)
            SceneryRules.THORNS -> thorns(c, v)
            SceneryRules.ROCKS -> rocks(c, v)
            SceneryRules.BOULDER -> boulder(c, v)
            SceneryRules.BONES -> bones(c, v)
            SceneryRules.SKULLS -> skulls(c, v)
            SceneryRules.RIBS -> ribs(c, v)
            SceneryRules.GRAVE -> grave(c, v)
            SceneryRules.PILLAR -> pillar(c, v)
            SceneryRules.RUIN -> ruin(c, v)
            SceneryRules.CART -> cart(c, v)
            SceneryRules.CRACKS -> cracks(c, v)
        }
    }

    /** t = clock seconds, ph = this prop's own phase, crow = a crow sits on this tree. */
    fun drawLive(c: ArtCanvas, kind: Int, v: Int, t: Float, ph: Float, crow: Boolean) {
        when (kind) {
            SceneryRules.TREE -> if (crow) crowOn(c, treeCrowX(v), treeCrowY(v), t, ph)
            SceneryRules.CRYSTAL -> crystal(c, v, t, ph)
            SceneryRules.RUNE -> runeStone(c, v, t, ph)
            SceneryRules.MIST -> mist(c, v, t, ph)
            SceneryRules.WISPS -> wisps(c, v, t, ph)
            SceneryRules.SCORCH -> scorch(c, v, t, ph)
            SceneryRules.CAMPFIRE -> campfire(c, v, t, ph)
            SceneryRules.BANNER -> banner(c, v, t, ph)
        }
    }

    // ---------------------------------------------------------------- trees

    private fun fractal(c: ArtCanvas, x: Float, y: Float, ang: Float, len: Float, w: Float, depth: Int,
                        spread: Float, ratio: Float, colr: Int) {
        val ex = x + sin(ang) * len
        val ey = y - cos(ang) * len
        c.line(x, y, ex, ey, w, colr)
        if (depth <= 0) return
        fractal(c, ex, ey, ang - spread, len * ratio, w * 0.66f, depth - 1, spread * 1.05f, ratio, colr)
        fractal(c, ex, ey, ang + spread * 0.85f, len * ratio * 0.95f, w * 0.66f, depth - 1, spread * 0.95f, ratio, colr)
        if (depth >= 2) fractal(c, ex, ey, ang + 0.08f, len * ratio * 0.7f, w * 0.6f, depth - 2, spread, ratio, colr)
    }

    private fun tree(c: ArtCanvas, v: Int) {
        c.oval(-24f, -6f, 24f, 6f, SH)
        // root flare
        c.line(-10f, 3f, -1f, -8f, 6f, WOOD_D)
        c.line(10f, 3f, 1f, -8f, 6f, WOOD_D)
        when (v) {
            0 -> {   // forked and tall
                c.line(0f, 0f, 0f, -38f, 10f, WOOD)
                c.line(-2f, -2f, -2f, -34f, 2.5f, WOOD_L)
                fractal(c, 0f, -38f, -0.45f, 28f, 6f, 3, 0.55f, 0.72f, WOOD)
                fractal(c, 0f, -38f, 0.42f, 26f, 6f, 3, 0.5f, 0.72f, WOOD)
                c.line(0f, -22f, -18f, -44f, 4f, WOOD)
            }
            1 -> {   // leaning, twisted
                c.line(0f, 0f, -7f, -22f, 10f, WOOD)
                c.line(-7f, -22f, 4f, -44f, 8f, WOOD)
                c.line(4f, -44f, -3f, -62f, 6f, WOOD)
                c.line(-6f, -4f, -9f, -20f, 2.5f, WOOD_L)
                fractal(c, -3f, -62f, -0.25f, 24f, 5f, 3, 0.6f, 0.74f, WOOD)
                fractal(c, 4f, -44f, 1.0f, 26f, 5f, 2, 0.55f, 0.74f, WOOD)
                fractal(c, -7f, -22f, -1.1f, 22f, 4f, 2, 0.5f, 0.74f, WOOD)
            }
            2 -> {   // broken snag
                c.line(0f, 0f, 2f, -50f, 12f, WOOD)
                c.line(-2f, -2f, 0f, -46f, 3f, WOOD_L)
                c.poly(floatArrayOf(-6f, -50f, -3f, -66f, 1f, -56f, 4f, -72f, 9f, -52f), WOOD)
                c.line(2f, -30f, 26f, -44f, 5f, WOOD)
                c.line(26f, -44f, 34f, -40f, 3f, WOOD)
                c.line(0f, -22f, -18f, -34f, 4f, WOOD)
            }
            else -> {   // wide Y with hanging twigs
                c.line(-3f, 0f, -4f, -20f, 11f, WOOD)
                fractal(c, -4f, -20f, -0.55f, 34f, 7f, 3, 0.5f, 0.72f, WOOD)
                fractal(c, -4f, -20f, 0.5f, 36f, 7f, 3, 0.5f, 0.72f, WOOD)
                c.line(-30f, -56f, -32f, -40f, 1.8f, WOOD_D)
                c.line(26f, -58f, 28f, -42f, 1.8f, WOOD_D)
            }
        }
    }

    private fun treeCrowX(v: Int) = when (v) { 0 -> -30f; 1 -> 26f; 2 -> 34f; else -> -36f }
    private fun treeCrowY(v: Int) = when (v) { 0 -> -72f; 1 -> -58f; 2 -> -44f; else -> -60f }

    private fun crowOn(c: ArtCanvas, x: Float, y: Float, t: Float, ph: Float) {
        val dark = col(0x14, 0x14, 0x1A)
        val bob = if (sin(t * 0.9f + ph) > 0.93f) -2f else 0f
        c.oval(x - 7f, y - 11f + bob, x + 7f, y - 1f + bob, dark)
        c.disc(x + 7f, y - 11f + bob, 3.6f, dark)
        c.poly(floatArrayOf(x + 10f, y - 12f + bob, x + 15f, y - 10.5f + bob, x + 10f, y - 9.5f + bob), col(0x8A, 0x84, 0x70))
        c.line(x - 6f, y - 4f, x - 14f, y - 1f, 2.5f, dark)
        c.disc(x + 8f, y - 12f + bob, 0.9f, col(0xE0, 0xD8, 0xC0))
        if (sin(t * 0.37f + ph * 2f) > 0.985f) {   // a rare wing-flick
            c.line(x - 2f, y - 8f, x - 11f, y - 17f, 3f, dark)
            c.line(x - 11f, y - 17f, x - 2f, y - 13f, 2f, dark)
        }
    }

    private fun greatTree(c: ArtCanvas, v: Int) {
        c.oval(-52f, -12f, 52f, 12f, SH)
        // roots
        c.line(-28f, 8f, -8f, -14f, 12f, WOOD_D)
        c.line(30f, 8f, 8f, -14f, 12f, WOOD_D)
        c.line(-8f, 10f, -2f, -10f, 9f, WOOD_D)
        c.line(16f, 12f, 6f, -10f, 8f, WOOD_D)
        // trunk
        c.poly(floatArrayOf(-18f, 0f, -14f, -46f, -8f, -64f, 8f, -64f, 15f, -46f, 19f, 0f), WOOD)
        c.line(-10f, -2f, -8f, -56f, 3f, WOOD_L)
        // a hollow
        c.oval(-6f, -34f, 7f, -12f, col(0x0C, 0x0A, 0x0A))
        c.oval(-4f, -30f, 5f, -14f, col(0x1A, 0x14, 0x12))
        val s = if (v and 1 == 0) 1f else -1f
        fractal(c, -6f, -62f, -0.55f * s, 38f, 11f, 3, 0.52f, 0.74f, WOOD)
        fractal(c, 6f, -62f, 0.5f * s, 40f, 11f, 3, 0.5f, 0.74f, WOOD)
        fractal(c, 0f, -64f, 0.05f * s, 34f, 9f, 3, 0.5f, 0.72f, WOOD)
        c.line(-14f, -40f, -44f, -66f, 6f, WOOD)
        c.line(-44f, -66f, -56f, -62f, 3f, WOOD)
        // dark vines
        if (v >= 2) {
            c.line(-30f, -76f, -32f, -54f, 2f, MOSS)
            c.line(26f, -80f, 28f, -58f, 2f, MOSS)
        }
    }

    private fun stump(c: ArtCanvas, v: Int) {
        c.oval(-18f, -4f, 18f, 7f, SH)
        c.box(-12f, -16f, 12f, 0f, WOOD)
        c.line(-9f, -14f, -9f, -2f, 2f, WOOD_L)
        c.oval(-13f, -22f, 13f, -10f, WOOD_L)
        c.oval(-9f, -19f, 9f, -13f, col(0x6A, 0x52, 0x38))
        c.ring(0f, -16f, 3.5f, 1.2f, WOOD)
        if (v and 1 == 1) { c.line(10f, -2f, 22f, 2f, 4f, WOOD_D); c.line(-10f, -2f, -20f, 3f, 4f, WOOD_D) }
        if (v >= 2) c.oval(-6f, -24f, 4f, -20f, MOSS)
    }

    private fun log(c: ArtCanvas, v: Int) {
        val d = if (v and 1 == 0) 1f else -1f
        c.oval(-38f, -4f, 38f, 8f, SH)
        c.line(-30f * d, 0f, 30f * d, -3f, 15f, WOOD)
        c.line(-30f * d, -5f, 28f * d, -8f, 3f, WOOD_L)
        c.disc(30f * d, -3f, 7.5f, WOOD_L)
        c.disc(30f * d, -3f, 4.5f, col(0x6A, 0x52, 0x38))
        c.ring(30f * d, -3f, 2f, 1f, WOOD)
        c.line(-8f * d, -8f, -2f * d, -20f, 3.5f, WOOD)
        c.line(10f * d, -9f, 18f * d, -18f, 3f, WOOD)
        if (v >= 2) c.oval(-18f, -13f, -4f, -8f, MOSS)
    }

    private fun bush(c: ArtCanvas, v: Int) {
        c.oval(-16f, -3f, 16f, 5f, SH)
        val col1 = if (v and 1 == 0) col(0x4A, 0x3A, 0x2A) else col(0x3A, 0x30, 0x28)
        val col2 = col(0x5E, 0x4C, 0x34)
        for (i in 0..6) {
            val a = -1.15f + i * 0.38f
            val len = 20f + (i * 7 % 5) * 3f
            val ex = sin(a) * len
            val ey = -cos(a) * len - 4f
            c.line(0f, 0f, ex, ey, 2.4f, col1)
            c.line(ex * 0.55f, ey * 0.55f, ex * 0.55f + 7f * (if (i % 2 == 0) 1 else -1), ey * 0.55f - 8f, 1.6f, col2)
            c.line(ex, ey, ex + 4f, ey - 6f, 1.4f, col2)
        }
        if (v >= 2) { c.disc(-9f, -14f, 2.2f, col(0x6A, 0x5A, 0x2A)); c.disc(12f, -19f, 2f, col(0x6A, 0x5A, 0x2A)) }
    }

    private fun thorns(c: ArtCanvas, v: Int) {
        val vine = col(0x2A, 0x2A, 0x1E)
        val vine2 = col(0x3A, 0x34, 0x22)
        val blood = col(0x8A, 0x1E, 0x2A)
        c.oval(-30f, -4f, 30f, 8f, SH)
        for (i in 0..3) {
            val s = if (i % 2 == 0) 1f else -1f
            var x = -28f + i * 4f
            var y = -2f - i * 3f
            for (k in 0..4) {
                val nx = x + 12f
                val ny = y + (if (k % 2 == 0) -9f else 8f) * s * 0.7f
                c.line(x, y, nx, ny, 2.6f, if (i < 2) vine else vine2)
                c.line(nx, ny, nx + 2f, ny - 6f * s, 1.4f, vine2)
                c.line(nx, ny, nx - 3f, ny + 6f * s, 1.4f, vine2)
                x = nx; y = ny
            }
        }
        if (v and 1 == 1) { c.disc(-8f, -12f, 3.2f, blood); c.disc(14f, -6f, 2.6f, blood); c.disc(2f, -4f, 2f, blood) }
    }

    private fun rocks(c: ArtCanvas, v: Int) {
        c.oval(-24f, -2f, 24f, 8f, SH)
        c.oval(-16f, -12f, 2f, 0f, STONE_D)
        c.oval(-14f, -13f, -1f, -5f, STONE)
        c.oval(3f, -9f, 20f, 1f, STONE_D)
        c.oval(5f, -10f, 17f, -3f, STONE_L)
        if (v >= 1) { c.oval(-26f, -5f, -17f, 1f, STONE_D); c.oval(-3f, -5f, 6f, 2f, STONE) }
        if (v >= 2) c.oval(-10f, -14f, -3f, -11f, MOSS)
    }

    private fun boulder(c: ArtCanvas, v: Int) {
        c.oval(-40f, -10f, 40f, 12f, SH)
        c.poly(floatArrayOf(-36f, 0f, -38f, -22f, -24f, -42f, -4f, -52f, 18f, -46f, 34f, -30f, 38f, -8f, 28f, 4f, -10f, 6f), STONE_D)
        c.poly(floatArrayOf(-34f, -8f, -32f, -26f, -20f, -40f, -4f, -48f, 14f, -42f, 4f, -30f, -10f, -22f, -24f, -12f), STONE)
        c.poly(floatArrayOf(-4f, -48f, 14f, -42f, 30f, -28f, 18f, -34f, 2f, -40f), STONE_L)
        c.line(4f, -30f, 12f, -12f, 2.2f, STONE_DD)
        c.line(12f, -12f, 8f, 0f, 2f, STONE_DD)
        if (v and 1 == 1) { c.oval(-30f, -30f, -10f, -22f, MOSS); c.oval(-24f, -34f, -14f, -30f, col(0x4A, 0x72, 0x34)) }
        if (v >= 2) c.line(-20f, -12f, -4f, -22f, 2f, STONE_DD)
    }

    private fun bone(c: ArtCanvas, x1: Float, y1: Float, x2: Float, y2: Float) {
        c.line(x1, y1, x2, y2, 3.2f, BONE)
        c.disc(x1, y1, 2.6f, BONE)
        c.disc(x2, y2, 2.6f, BONE)
        c.disc(x1 + (x2 - x1) * 0.02f, y1 + 2.4f, 2f, BONE)
    }

    private fun bones(c: ArtCanvas, v: Int) {
        c.oval(-22f, -2f, 22f, 8f, col(0, 0, 0, 40))
        when (v) {
            0 -> { bone(c, -14f, -4f, 12f, -8f); bone(c, -6f, -10f, 6f, 2f); bone(c, 8f, 0f, 22f, -2f) }
            1 -> { bone(c, -18f, -2f, 8f, -6f); bone(c, -4f, -8f, -2f, 4f) }
            2 -> { bone(c, -12f, -8f, 14f, -2f); bone(c, -12f, 0f, 14f, -10f); c.disc(-20f, -3f, 3f, BONE_D) }
            else -> { bone(c, -16f, -3f, 4f, -3f); bone(c, 6f, -8f, 20f, -1f); bone(c, 0f, 3f, 12f, 2f); c.disc(-6f, -10f, 3f, BONE) }
        }
    }

    private fun skull(c: ArtCanvas, x: Float, y: Float, r: Float) {
        c.disc(x, y - r, r, BONE)
        c.box(x - r * 0.55f, y - r * 0.6f, x + r * 0.55f, y + r * 0.1f, BONE_D)
        c.disc(x - r * 0.38f, y - r * 1.05f, r * 0.26f, col(0x1E, 0x1E, 0x1E))
        c.disc(x + r * 0.38f, y - r * 1.05f, r * 0.26f, col(0x1E, 0x1E, 0x1E))
        c.line(x - r * 0.3f, y - r * 0.3f, x + r * 0.3f, y - r * 0.3f, 1.2f, col(0x2A, 0x2A, 0x2A))
    }

    private fun skulls(c: ArtCanvas, v: Int) {
        c.oval(-24f, -4f, 24f, 8f, SH)
        bone(c, -22f, -2f, 18f, -5f)
        skull(c, -12f, 0f, 8f)
        skull(c, 8f, 2f, 7f)
        if (v >= 1) skull(c, -2f, -12f, 7.5f)
        if (v >= 2) bone(c, 12f, -10f, 24f, -2f)
        if (v == 3) skull(c, 20f, -1f, 5f)
    }

    private fun ribs(c: ArtCanvas, v: Int) {
        c.oval(-50f, -4f, 50f, 10f, SH)
        c.line(-44f, -2f, 40f, -2f, 5f, BONE_D)   // spine
        for (i in 0..5) {
            val x = -36f + i * 12.5f
            val h = 30f - Math.abs(i - 2.5f) * 4f
            c.line(x, -2f, x + 1f, -h * 0.55f, 4f, BONE)
            c.line(x + 1f, -h * 0.55f, x + 11f, -h - 2f, 3.6f, BONE)
            c.line(x + 11f, -h - 2f, x + 17f, -h * 0.6f, 3f, BONE_D)
        }
        if (v and 1 == 0) skull(c, -48f, -2f, 9f) else { bone(c, 38f, -2f, 52f, -6f); skull(c, 46f, 0f, 7f) }
        if (v >= 2) c.line(-30f, -8f, -34f, -18f, 3f, BONE)
    }

    private fun grave(c: ArtCanvas, v: Int) {
        c.oval(-22f, -2f, 22f, 10f, col(0x2E, 0x3A, 0x22))   // mound
        c.oval(-18f, -3f, 18f, 7f, col(0x3A, 0x4A, 0x2A))
        when (v) {
            0 -> {   // rounded slab with a cross
                c.box(-12f, -30f, 12f, 0f, STONE)
                c.oval(-12f, -42f, 12f, -18f, STONE)
                c.line(-14f, -28f, -14f, -2f, 2f, STONE_D)
                c.line(0f, -36f, 0f, -18f, 2.4f, STONE_D)
                c.line(-6f, -30f, 6f, -30f, 2.4f, STONE_D)
            }
            1 -> {   // a cross
                c.box(-4f, -46f, 4f, 0f, STONE)
                c.box(-14f, -36f, 14f, -29f, STONE)
                c.line(-3f, -44f, -3f, -2f, 1.4f, STONE_L)
            }
            2 -> {   // broken slab, leaning
                c.poly(floatArrayOf(-13f, 0f, -11f, -26f, -4f, -32f, 0f, -24f, 6f, -34f, 13f, -22f, 14f, 0f), STONE_D)
                c.poly(floatArrayOf(-11f, -2f, -9f, -24f, -3f, -29f, 1f, -22f, 4f, -2f), STONE)
                c.line(-2f, -20f, 3f, -8f, 1.8f, STONE_DD)
                c.oval(-12f, -16f, -2f, -10f, MOSS)
            }
            else -> {   // obelisk
                c.poly(floatArrayOf(-9f, 0f, -7f, -40f, 0f, -52f, 7f, -40f, 9f, 0f), STONE)
                c.poly(floatArrayOf(0f, -52f, 7f, -40f, 9f, 0f, 2f, 0f), STONE_D)
                c.line(-3f, -34f, 3f, -34f, 1.6f, STONE_DD)
                c.line(0f, -38f, 0f, -26f, 1.6f, STONE_DD)
            }
        }
        c.oval(-24f, -2f, -14f, 2f, col(0x2E, 0x4E, 0x22))
    }

    private fun pillar(c: ArtCanvas, v: Int) {
        val st = col(0x8A, 0x86, 0x7A)
        val stD = col(0x5A, 0x56, 0x4C)
        val stL = col(0xA0, 0x9C, 0x90)
        c.oval(-30f, -8f, 30f, 12f, SH)
        c.box(-17f, -12f, 17f, 2f, stD)
        c.box(-15f, -14f, 15f, -9f, st)
        val top = if (v == 1) -52f else if (v == 3) -42f else -70f
        c.box(-11f, top, 11f, -12f, st)
        c.box(-11f, top, -6f, -12f, stL)
        c.line(-1f, top + 2f, -1f, -14f, 1.4f, stD)
        c.line(5f, top + 4f, 5f, -14f, 1.4f, stD)
        // jagged broken top
        c.poly(floatArrayOf(-11f, top, -8f, top - 12f, -3f, top - 4f, 2f, top - 14f, 6f, top - 5f, 11f, top - 10f, 11f, top), st)
        c.line(-6f, top + 14f, 2f, top + 26f, 2f, stD)
        // fallen drum
        c.box(14f, -9f, 36f, 2f, st)
        c.oval(30f, -10f, 40f, 3f, stL)
        c.line(16f, -4f, 34f, -4f, 1.2f, stD)
        if (v == 2) { c.line(-12f, -10f, -8f, top + 6f, 2f, MOSS); c.line(10f, -8f, 8f, top + 14f, 2f, MOSS) }
        if (v == 3) c.oval(-20f, -3f, -4f, 3f, col(0x7A, 0x76, 0x6A))
    }

    private fun ruin(c: ArtCanvas, v: Int) {
        val st = col(0x7E, 0x7A, 0x6E)
        val stD = col(0x5A, 0x56, 0x4C)
        val stL = col(0x98, 0x94, 0x88)
        c.oval(-52f, -6f, 52f, 12f, SH)
        c.box(-46f, -22f, -20f, 0f, st)
        c.box(-46f, -22f, -20f, -17f, stL)
        c.box(-16f, -38f, 8f, 0f, st)
        c.box(-16f, -38f, 8f, -33f, stL)
        c.box(12f, -14f, 44f, 0f, st)
        c.box(12f, -14f, 44f, -10f, stL)
        // broken edges
        c.poly(floatArrayOf(-16f, -38f, -10f, -46f, -4f, -39f, 2f, -48f, 8f, -38f), st)
        // brick lines
        c.line(-46f, -11f, -20f, -11f, 1.2f, stD)
        c.line(-16f, -20f, 8f, -20f, 1.2f, stD)
        c.line(-5f, -33f, -5f, -20f, 1.2f, stD)
        c.line(-32f, -17f, -32f, -11f, 1.2f, stD)
        c.line(28f, -10f, 28f, -2f, 1.2f, stD)
        // rubble
        c.disc(-24f, 4f, 3.5f, STONE_D); c.disc(10f, 6f, 3f, STONE); c.disc(48f, 2f, 3f, STONE_D); c.disc(-2f, 6f, 2.4f, STONE_D)
        if (v and 1 == 1) { c.oval(-14f, -42f, 4f, -35f, MOSS) }
        if (v >= 2) { c.line(40f, -14f, 42f, -26f, 3f, stD); c.line(-44f, -22f, -42f, -34f, 3f, stD) }
    }

    private fun cracks(c: ArtCanvas, v: Int) {
        val dk = col(0x14, 0x10, 0x0C)
        val edge = col(0x3A, 0x30, 0x24, 160)
        val j = floatArrayOf(-44f, 2f, -30f, -4f, -20f, 3f, -6f, -3f, 4f, 4f, 18f, -2f, 30f, 3f, 46f, -3f)
        for (i in 0 until j.size / 2 - 1) c.line(j[i * 2], j[i * 2 + 1] + 2f, j[i * 2 + 2], j[i * 2 + 3] + 2f, 5f, edge)
        for (i in 0 until j.size / 2 - 1) c.line(j[i * 2], j[i * 2 + 1], j[i * 2 + 2], j[i * 2 + 3], 2.4f, dk)
        c.line(-6f, -3f, -12f, 10f, 2f, dk); c.line(-12f, 10f, -8f, 18f, 1.6f, dk)
        c.line(18f, -2f, 24f, 8f, 2f, dk)
        if (v and 1 == 1) c.line(-20f, 3f, -26f, -8f, 1.6f, dk)
        if (v == 3) {   // a vortex seam glows faintly through the crack
            for (i in 0 until j.size / 2 - 1) c.line(j[i * 2], j[i * 2 + 1], j[i * 2 + 2], j[i * 2 + 3], 1f, col(0x9A, 0x6B, 0xF0, 150))
        }
    }

    private fun cart(c: ArtCanvas, v: Int) {
        val pl = col(0x5A, 0x40, 0x28)
        val plD = col(0x3A, 0x2A, 0x1C)
        val plL = col(0x70, 0x52, 0x34)
        c.oval(-58f, -8f, 58f, 14f, SH)
        // tilted bed
        c.poly(floatArrayOf(-40f, -14f, 30f, -28f, 38f, -10f, -34f, 6f), pl)
        c.poly(floatArrayOf(-40f, -14f, 30f, -28f, 30f, -33f, -40f, -20f), plL)
        c.line(-32f, -2f, 32f, -16f, 1.6f, plD)
        c.line(-36f, -9f, 34f, -22f, 1.6f, plD)
        // missing planks
        c.line(2f, -17f, 8f, -26f, 3f, col(0x10, 0x0C, 0x08))
        // good wheel
        c.ring(-6f, -8f, 20f, 4f, plD)
        c.ring(-6f, -8f, 13f, 2f, plD)
        for (i in 0..3) {
            val a = i * 0.785f
            c.line(-6f + cos(a) * 20f, -8f + sin(a) * 20f, -6f - cos(a) * 20f, -8f - sin(a) * 20f, 2.4f, plD)
        }
        // shaft
        c.line(34f, -18f, 62f, -6f, 4f, plD)
        // broken wheel on the ground
        c.oval(14f, 2f, 52f, 12f, plD)
        c.line(18f, 7f, 48f, 7f, 2f, pl)
        if (v and 1 == 1) { c.disc(-34f, -22f, 7f, col(0x6A, 0x5A, 0x40)); c.disc(-24f, -26f, 5f, col(0x5A, 0x4A, 0x34)) }
        if (v >= 2) { c.line(44f, 6f, 58f, 10f, 2.4f, BONE_D); c.disc(58f, 10f, 2.2f, BONE_D) }
    }

    // ---------------------------------------------------------------- live kinds

    private val q = FloatArray(10)

    private fun crystal(c: ArtCanvas, v: Int, t: Float, ph: Float) {
        val pulse = 0.5f + 0.5f * sin(t * 1.6f + ph)
        val (br, bg, bb) = when (v) { 0 -> Triple(0x8A, 0x5A, 0xE8); 1 -> Triple(0x4A, 0xB8, 0xE8); 2 -> Triple(0xC8, 0x4A, 0xD8); else -> Triple(0x6A, 0x7A, 0xF0) }
        // ground glow
        c.oval(-34f, -10f, 34f, 12f, col(br, bg, bb, 26 + (30 * pulse).toInt()))
        c.oval(-20f, -6f, 20f, 8f, col(br, bg, bb, 34 + (40 * pulse).toInt()))
        c.oval(-22f, -4f, 22f, 8f, SH)
        shard(c, -16f, 0f, -4f, 34f, 9f, br, bg, bb, pulse)
        shard(c, 14f, 2f, 5f, 28f, 8f, br, bg, bb, pulse)
        shard(c, 0f, 3f, 0f, 62f, 13f, br, bg, bb, pulse)
        if (v >= 1) shard(c, 24f, 4f, 10f, 18f, 6f, br, bg, bb, pulse)
        // a mote drifting up
        val m = (t * 0.5f + ph) % 1f
        c.disc(sin(ph * 3f + t) * 6f, -20f - m * 56f, 2f, col(255, 255, 255, (150 * (1f - m)).toInt()))
    }

    private fun shard(c: ArtCanvas, x: Float, y: Float, lean: Float, h: Float, w: Float, r: Int, g: Int, b: Int, pulse: Float) {
        q[0] = x - w; q[1] = y; q[2] = x - w * 0.8f + lean * 0.4f; q[3] = y - h * 0.7f
        q[4] = x + lean; q[5] = y - h; q[6] = x + w * 0.8f + lean * 0.4f; q[7] = y - h * 0.7f
        q[8] = x + w; q[9] = y
        c.poly(q.copyOf(), col(r * 2 / 3, g * 2 / 3, b * 2 / 3))
        q[0] = x - w; q[1] = y; q[2] = x - w * 0.8f + lean * 0.4f; q[3] = y - h * 0.7f
        q[4] = x + lean; q[5] = y - h; q[6] = x + lean * 0.5f; q[7] = y - h * 0.3f; q[8] = x; q[9] = y
        c.poly(q.copyOf(), col(minOf(255, r + 40 + (30 * pulse).toInt()), minOf(255, g + 40 + (30 * pulse).toInt()), minOf(255, b + 30)))
        c.line(x + lean * 0.2f, y - h * 0.25f, x + lean * 0.85f, y - h * 0.85f, 1.6f, col(255, 255, 255, 90 + (90 * pulse).toInt()))
    }

    private fun runeStone(c: ArtCanvas, v: Int, t: Float, ph: Float) {
        val pulse = 0.5f + 0.5f * sin(t * 1.3f + ph)
        val glow = col(0x7A, 0xE8, 0xF0, 120 + (135 * pulse).toInt())
        c.oval(-26f, -8f, 26f, 10f, col(0x4A, 0xC8, 0xE8, 22 + (30 * pulse).toInt()))
        c.oval(-20f, -4f, 20f, 8f, SH)
        c.poly(floatArrayOf(-16f, 2f, -14f, -34f, -6f, -52f, 8f, -50f, 15f, -30f, 17f, 2f), col(0x5A, 0x5E, 0x70))
        c.poly(floatArrayOf(-16f, 2f, -14f, -34f, -6f, -52f, -2f, -30f, -4f, 2f), col(0x72, 0x76, 0x8A))
        // the runes
        when (v) {
            0 -> { c.line(0f, -42f, 0f, -14f, 2.6f, glow); c.line(-7f, -34f, 7f, -22f, 2.2f, glow); c.line(7f, -34f, -7f, -22f, 2.2f, glow) }
            1 -> { c.line(-6f, -42f, -6f, -14f, 2.6f, glow); c.line(-6f, -42f, 7f, -30f, 2.4f, glow); c.line(7f, -30f, -6f, -22f, 2.4f, glow) }
            2 -> { c.ring(1f, -32f, 7f, 2.4f, glow); c.line(1f, -25f, 1f, -12f, 2.4f, glow); c.line(-5f, -17f, 7f, -17f, 2.2f, glow) }
            else -> { c.line(-7f, -40f, 8f, -40f, 2.4f, glow); c.line(0f, -40f, 0f, -14f, 2.6f, glow); c.line(-7f, -22f, 8f, -26f, 2.2f, glow) }
        }
        c.line(-14f, -30f, -8f, -46f, 1.4f, col(255, 255, 255, 60))
    }

    private fun mist(c: ArtCanvas, v: Int, t: Float, ph: Float) {
        val dx = sin(t * 0.18f + ph) * 16f
        val dy = cos(t * 0.13f + ph * 1.7f) * 4f
        val tint = if (v and 1 == 0) intArrayOf(0xD8, 0xE0, 0xFF) else intArrayOf(0xC8, 0xE8, 0xE0)
        c.oval(-100f + dx, -26f + dy, 100f + dx, 26f + dy, col(tint[0], tint[1], tint[2], 14))
        c.oval(-64f - dx * 0.6f, -18f - dy, 64f - dx * 0.6f, 20f - dy, col(tint[0], tint[1], tint[2], 14))
        c.oval(-32f + dx * 0.4f, -10f, 36f + dx * 0.4f, 12f, col(tint[0], tint[1], tint[2], 12))
    }

    private fun wisps(c: ArtCanvas, v: Int, t: Float, ph: Float) {
        val (r, g, b) = if (v and 1 == 0) Triple(0x9A, 0xF0, 0xD8) else Triple(0xC0, 0xA0, 0xFF)
        for (i in 0..2) {
            val a = t * (0.5f + i * 0.17f) + ph + i * 2.1f
            val x = sin(a) * (16f + i * 5f)
            val y = -26f - i * 9f + cos(a * 1.3f) * 7f
            val tw = 0.5f + 0.5f * sin(t * 3f + ph + i)
            c.disc(x, y, 9f, col(r, g, b, 24 + (26 * tw).toInt()))
            c.disc(x, y, 3.4f, col(r, g, b, 120 + (110 * tw).toInt()))
            c.disc(x - sin(a) * 4f, y + 3f, 1.8f, col(r, g, b, 60))
        }
    }

    private fun scorch(c: ArtCanvas, v: Int, t: Float, ph: Float) {
        c.oval(-34f, -12f, 34f, 16f, col(0x1E, 0x14, 0x0E, 70))
        c.oval(-26f, -9f, 26f, 11f, col(0x10, 0x0C, 0x0A, 150))
        c.oval(-12f, -5f, 14f, 6f, col(0x08, 0x06, 0x06, 190))
        c.line(-30f, 2f, -42f, -2f, 2.4f, col(0x14, 0x0E, 0x0A, 130))
        c.line(28f, 0f, 40f, 5f, 2.4f, col(0x14, 0x0E, 0x0A, 130))
        for (i in 0..2) {
            val tw = 0.5f + 0.5f * sin(t * (1.6f + i * 0.5f) + ph + i * 2f)
            c.disc(-14f + i * 13f, -2f + (i % 2) * 5f, 1.8f, col(0xFF, 0x7A, 0x1E, 50 + (150 * tw).toInt()))
        }
        if (v >= 2) c.ring(0f, 2f, 22f, 2f, col(0x2A, 0x1A, 0x10, 110))
    }

    private fun campfire(c: ArtCanvas, v: Int, t: Float, ph: Float) {
        val tw = 0.5f + 0.5f * sin(t * 2.2f + ph)
        c.oval(-24f, -8f, 24f, 12f, SH)
        c.oval(-20f, -7f, 20f, 9f, col(0x3A, 0x36, 0x33))
        for (i in 0..6) {
            val a = i * 0.9f
            c.disc(cos(a) * 17f, 1f + sin(a) * 7f, 5f, if (i % 2 == 0) STONE_D else STONE)
        }
        c.line(-12f, 2f, 10f, -6f, 5f, col(0x1A, 0x15, 0x12))
        c.line(-10f, -6f, 12f, 3f, 5f, col(0x22, 0x1A, 0x14))
        c.oval(-8f, -5f, 8f, 4f, col(0xFF, 0x6A, 0x1E, 26 + (34 * tw).toInt()))
        c.disc(-2f, -1f, 2.2f, col(0xFF, 0x8A, 0x2A, 70 + (150 * tw).toInt()))
        c.disc(5f, 1f, 1.6f, col(0xFF, 0x6A, 0x1E, 50 + (120 * (1f - tw)).toInt()))
        if (v >= 1) {
            val s = (t * 0.4f + ph) % 1f
            c.disc(sin(t + ph) * 4f, -8f - s * 30f, 3f + s * 3f, col(0x80, 0x80, 0x88, (50 * (1f - s)).toInt()))
        }
    }

    private fun banner(c: ArtCanvas, v: Int, t: Float, ph: Float) {
        val cloth = when (v) { 0 -> col(0x7A, 0x1E, 0x26); 1 -> col(0x4A, 0x2A, 0x6A); 2 -> col(0x2A, 0x3A, 0x5A); else -> col(0x5A, 0x4A, 0x20) }
        val clothD = col((cloth shr 16 and 255) * 2 / 3, (cloth shr 8 and 255) * 2 / 3, (cloth and 255) * 2 / 3)
        val sway = sin(t * 1.4f + ph) * 5f
        val lean = if (v == 2) 6f else 0f
        c.oval(-14f, -3f, 14f, 6f, SH)
        c.line(0f, 0f, lean, -82f, 4.4f, WOOD)
        c.poly(floatArrayOf(lean - 4f, -80f, lean, -90f, lean + 4f, -80f), STONE_D)
        c.line(lean - 14f, -74f, lean + 14f, -74f, 3f, WOOD)
        val x0 = lean - 13f
        val x1 = lean + 13f
        c.poly(floatArrayOf(x0, -74f, x1, -74f, x1 + sway * 0.6f, -40f, x1 - 6f + sway, -30f, lean + sway * 1.2f, -42f,
            x0 + 5f + sway * 0.8f, -26f, x0 + sway * 0.5f, -40f), cloth)
        c.poly(floatArrayOf(lean, -74f, x1, -74f, x1 + sway * 0.6f, -40f, lean + sway * 0.5f, -50f), clothD)
        c.disc(lean + sway * 0.2f, -58f, 4f, col(0xC8, 0xB8, 0x80, 180))
        c.line(lean + sway * 0.2f, -54f, lean + sway * 0.2f, -48f, 1.6f, col(0xC8, 0xB8, 0x80, 180))
    }
}
