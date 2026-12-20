package com.vortex.mmorpg

import kotlin.math.cos
import kotlin.math.sin

/**
 * v8.01: the oldest monsters (the ones drawn as a shaded disc with spikes and stick-on details)
 * redrawn in the style of the newer monsters: dark outlines, two-tone shading lit from the
 * upper left, glossy eyes with a glint, and small idle / walk animation.
 * Everything is drawn around the monster's centre (x, y); (ex, ey) is the direction it faces.
 */
object MonsterArt801 {
    val KINDS = setOf("CUSTOMS", "SHARD", "HOUND", "RAT", "DIREWOLF", "FERALDOG", "THORNHOUND", "ASHHOUND",
        "SCRAPHOUND", "BAT", "SKELETON", "SKELETON_MAGE", "SKELETON_ARCHER", "DEMON_SPIDER")

    fun handles(name: String) = name in KINDS

    private fun col(r: Int, g: Int, b: Int, a: Int = 255) = (a shl 24) or (r shl 16) or (g shl 8) or b
    private fun mix(c: Int, to: Int, f: Float): Int {
        val a = (c ushr 24)
        fun ch(s: Int) = ((((c ushr s) and 255) * (1f - f)) + (((to ushr s) and 255) * f)).toInt().coerceIn(0, 255)
        return (a shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
    }
    private fun light(c: Int, f: Float) = mix(c, col(255, 255, 255), f)
    private fun dark(c: Int, f: Float) = mix(c, col(0, 0, 0), f)
    private val OUT = col(0x14, 0x10, 0x18)
    private val WHITE = col(255, 255, 255)

    /** Outlined, shaded ball: outline, dark base, body, highlight, rim glint. */
    private fun ball(a: ArtCanvas, x: Float, y: Float, r: Float, c: Int, flash: Boolean) {
        a.disc(x, y, r + 2.5f, OUT)
        if (flash) { a.disc(x, y, r, WHITE); return }
        a.disc(x, y, r, dark(c, 0.35f))
        a.disc(x - r * 0.08f, y - r * 0.1f, r * 0.86f, c)
        a.disc(x - r * 0.32f, y - r * 0.36f, r * 0.36f, light(c, 0.38f))
        a.disc(x - r * 0.4f, y - r * 0.44f, r * 0.14f, light(c, 0.75f))
    }
    private fun ovalB(a: ArtCanvas, l: Float, t: Float, r: Float, b: Float, c: Int, flash: Boolean) {
        a.oval(l - 2.5f, t - 2.5f, r + 2.5f, b + 2.5f, OUT)
        if (flash) { a.oval(l, t, r, b, WHITE); return }
        a.oval(l, t, r, b, dark(c, 0.3f))
        a.oval(l + (r - l) * 0.06f, t + (b - t) * 0.05f, r - (r - l) * 0.12f, b - (b - t) * 0.22f, c)
        a.oval(l + (r - l) * 0.18f, t + (b - t) * 0.12f, l + (r - l) * 0.5f, t + (b - t) * 0.36f, light(c, 0.35f))
    }
    private fun limb(a: ArtCanvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, c: Int) {
        a.line(x1, y1, x2, y2, w + 3.5f, OUT)
        a.line(x1, y1, x2, y2, w, c)
    }
    private fun polyO(a: ArtCanvas, pts: FloatArray, c: Int) {
        // outline by drawing the polygon slightly fatter around its centroid
        var cx = 0f; var cy = 0f; val n = pts.size / 2
        for (i in 0 until n) { cx += pts[i * 2]; cy += pts[i * 2 + 1] }
        cx /= n; cy /= n
        val big = FloatArray(pts.size)
        for (i in 0 until n) {
            val dx = pts[i * 2] - cx; val dy = pts[i * 2 + 1] - cy
            val d = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
            big[i * 2] = pts[i * 2] + dx / d * 2.5f; big[i * 2 + 1] = pts[i * 2 + 1] + dy / d * 2.5f
        }
        a.poly(big, OUT); a.poly(pts, c)
    }
    /** Glossy eye with pupil and glint. */
    private fun eye(a: ArtCanvas, x: Float, y: Float, r: Float, c: Int, lookX: Float = 0f, lookY: Float = 0f) {
        a.disc(x, y, r + 3.5f, col(Color_r(c), Color_g(c), Color_b(c), 70))
        a.disc(x, y, r + 1.5f, OUT)
        a.disc(x, y, r, c)
        a.disc(x + lookX, y + lookY, r * 0.45f, col(0x10, 0x08, 0x10))
        a.disc(x - r * 0.35f, y - r * 0.35f, r * 0.28f, WHITE)
    }
    private fun Color_r(c: Int) = (c shr 16) and 255
    private fun Color_g(c: Int) = (c shr 8) and 255
    private fun Color_b(c: Int) = c and 255

    fun draw(a: ArtCanvas, kind: String, x: Float, y: Float, ex: Float, ey: Float, t: Float, flash: Boolean, body: Int, darkC: Int) {
        val px = -ey; val py = ex
        when (kind) {
            "CUSTOMS", "SHARD" -> crawler(a, kind, x, y, ex, ey, px, py, t, flash, body, darkC)
            "HOUND", "DIREWOLF", "FERALDOG", "THORNHOUND", "ASHHOUND", "SCRAPHOUND" -> beast(a, kind, x, y, ex, ey, px, py, t, flash, body, darkC)
            "RAT" -> rat(a, x, y, ex, ey, px, py, t, flash, body, darkC)
            "BAT" -> bat(a, x, y, ex, ey, px, py, t, flash, body, darkC)
            "SKELETON", "SKELETON_MAGE", "SKELETON_ARCHER" -> skeleton(a, kind, x, y, ex, ey, px, py, t, flash, body, darkC)
            "DEMON_SPIDER" -> spider(a, x, y, ex, ey, px, py, t, flash, body, darkC)
        }
    }

    // A shelled crawler: segmented back, six legs that step, mandibles, antennae.
    private fun crawler(a: ArtCanvas, kind: String, x: Float, y: Float, ex: Float, ey: Float, px: Float, py: Float, t: Float, flash: Boolean, body: Int, dk: Int) {
        val step = sin(t * 9f)
        for (k in -1..1) for (s in listOf(1f, -1f)) {
            val ph = if ((k + (if (s > 0) 0 else 1)) % 2 == 0) step else -step
            val bx = x + ex * k * 14f + px * s * 16f; val by = y + ey * k * 14f + py * s * 16f
            limb(a, bx, by, bx + px * s * 22f - ex * 4f + ex * ph * 5f, by + py * s * 22f - ey * 4f + ey * ph * 5f + 6f, 4f, dk)
        }
        ovalB(a, x - 30f, y - 24f, x + 30f, y + 24f, body, flash)
        // shell segments
        if (!flash) for (k in -1..1) {
            val sx = x - ex * (k * 12f + 6f); val sy = y - ey * (k * 12f + 6f)
            a.line(sx + px * 20f, sy + py * 20f, sx - px * 20f, sy - py * 20f, 2.5f, dark(body, 0.45f))
        }
        if (kind == "SHARD" && !flash) {
            // crystal shards on the back
            for (k in -1..1) {
                val sx = x - ex * 8f + px * k * 11f; val sy = y - ey * 8f + py * k * 11f - 6f
                polyO(a, floatArrayOf(sx - 5f, sy + 6f, sx + 5f, sy + 6f, sx + 1f, sy - 14f - k * 2f), light(body, 0.45f))
            }
        }
        // head
        val hx = x + ex * 28f; val hy = y + ey * 28f
        ball(a, hx, hy, 12f, light(body, 0.1f), flash)
        // mandibles and antennae
        for (s in listOf(1f, -1f)) {
            limb(a, hx + px * s * 6f, hy + py * s * 6f, hx + ex * 14f + px * s * (9f + step * 2f), hy + ey * 14f + py * s * (9f + step * 2f), 3f, dk)
            a.line(hx + px * s * 4f, hy + py * s * 4f - 6f, hx + ex * 10f + px * s * 12f, hy + ey * 10f + py * s * 12f - 16f + sin(t * 4f + s) * 3f, 2f, dk)
        }
        val ec = if (kind == "SHARD") col(0xE8, 0xD8, 0xFF) else col(0xF2, 0xCC, 0x33)
        for (s in listOf(1f, -1f)) eye(a, hx + ex * 3f + px * s * 5f, hy + ey * 3f + py * s * 5f, 3.5f, ec, ex, ey)
    }

    // Four-legged beasts: hounds and wolves.
    private fun beast(a: ArtCanvas, kind: String, x: Float, y: Float, ex: Float, ey: Float, px: Float, py: Float, t: Float, flash: Boolean, body: Int, dk: Int) {
        val step = sin(t * 10f)
        val big = kind == "DIREWOLF"
        val sc = if (big) 1.15f else 1f
        // tail
        val wag = sin(t * 6f) * 6f
        limb(a, x - ex * 26f * sc, y - ey * 26f * sc, x - ex * 46f * sc + px * wag, y - ey * 46f * sc + py * wag - 6f, 5f, if (kind == "HOUND") light(body, 0.2f) else dk)
        // legs
        for (k in listOf(-1f, 1f)) for (s in listOf(1f, -1f)) {
            val ph = if (k * s > 0) step else -step
            val lx = x + ex * k * 16f * sc + px * s * 12f; val ly = y + ey * k * 16f * sc + py * s * 12f + 8f
            limb(a, lx, ly, lx + ex * ph * 6f - ex * 2f, ly + 16f * sc, 5f, dk)
        }
        // body
        val bl = 30f * sc
        ovalB(a, x - bl, y - 18f * sc, x + bl, y + 18f * sc, body, flash)
        if (!flash) when (kind) {
            "THORNHOUND" -> for (k in -2..2) {
                val sx = x + ex * k * 9f; val sy = y + ey * k * 9f - 14f
                polyO(a, floatArrayOf(sx - 4f, sy + 4f, sx + 4f, sy + 4f, sx - ex * 3f, sy - 12f), col(0x2A, 0x5A, 0x1E))
            }
            "SCRAPHOUND" -> for (k in -1..1) {
                val sx = x + ex * k * 12f; val sy = y + ey * k * 12f - 4f
                a.box(sx - 6f, sy - 8f, sx + 6f, sy + 2f, col(0x9A, 0x9A, 0xA0))
                a.disc(sx, sy - 3f, 1.5f, dk)
            }
            "ASHHOUND" -> for (k in 0..3) {
                val e = ((t * 0.6f + k * 0.25f) % 1f)
                a.disc(x - ex * 10f + px * (k - 1.5f) * 7f, y - 18f - e * 22f, 3f * (1f - e) + 1f, col(0xFF, 0x88, 0x33, ((1f - e) * 200).toInt()))
            }
            "DIREWOLF" -> { // shaggy mane
                for (k in -1..1) a.disc(x - ex * 14f + px * k * 8f, y - ey * 14f + py * k * 8f - 8f, 8f, dark(body, 0.2f))
            }
            "HOUND" -> { // crystal ridge
                for (k in -1..1) {
                    val sx = x - ex * k * 10f; val sy = y - ey * k * 10f - 14f
                    polyO(a, floatArrayOf(sx - 4f, sy + 3f, sx + 4f, sy + 3f, sx, sy - 11f), light(body, 0.5f))
                }
            }
        }
        // head with ears and snout
        val hx = x + ex * 30f * sc; val hy = y + ey * 30f * sc - 4f
        for (s in listOf(1f, -1f)) {
            val bx = hx - ex * 4f + px * s * 8f; val by = hy - 8f + py * s * 4f
            polyO(a, floatArrayOf(bx - px * s * 4f, by + 4f, bx + px * s * 5f, by + 2f, bx + px * s * 2f - ex * 2f, by - 14f), dk)
        }
        ball(a, hx, hy, 13f * sc, light(body, 0.08f), flash)
        val nx = hx + ex * 13f * sc; val ny = hy + ey * 13f * sc + 2f
        ovalB(a, nx - 8f, ny - 5f, nx + 8f, ny + 6f, light(body, 0.15f), flash)
        a.disc(nx + ex * 5f, ny + ey * 5f, 3f, OUT)
        if (!flash) { // teeth
            a.line(nx - px * 4f, ny + 4f, nx - px * 4f, ny + 8f, 2f, WHITE)
            a.line(nx + px * 4f, ny + 4f, nx + px * 4f, ny + 8f, 2f, WHITE)
        }
        val ec = when (kind) {
            "HOUND" -> col(0xFF, 0x3B, 0x30); "DIREWOLF" -> col(0xF2, 0xAA, 0x33); "FERALDOG" -> col(0xCC, 0x99, 0x33)
            "THORNHOUND" -> col(0x66, 0xCC, 0x44); "ASHHOUND" -> col(0xFF, 0x88, 0x33); else -> col(0xF2, 0xCC, 0x33)
        }
        for (s in listOf(1f, -1f)) eye(a, hx + ex * 3f + px * s * 6f, hy + ey * 3f + py * s * 6f - 2f, 3.6f, ec, ex, ey)
    }

    private fun rat(a: ArtCanvas, x: Float, y: Float, ex: Float, ey: Float, px: Float, py: Float, t: Float, flash: Boolean, body: Int, dk: Int) {
        val wig = sin(t * 7f) * 8f
        // tail
        limb(a, x - ex * 22f, y - ey * 22f, x - ex * 40f + px * wig, y - ey * 40f + py * wig, 3f, col(0xD8, 0xA0, 0xA0))
        val step = sin(t * 12f)
        for (k in listOf(-1f, 1f)) for (s in listOf(1f, -1f)) {
            val lx = x + ex * k * 10f + px * s * 10f; val ly = y + ey * k * 10f + py * s * 10f + 6f
            limb(a, lx, ly, lx + ex * (if (k * s > 0) step else -step) * 4f, ly + 8f, 3f, dk)
        }
        ovalB(a, x - 24f, y - 15f, x + 22f, y + 15f, body, flash)
        val hx = x + ex * 22f; val hy = y + ey * 22f
        for (s in listOf(1f, -1f)) ball(a, hx - ex * 4f + px * s * 9f, hy - 8f + py * s * 5f, 6f, col(0xD8, 0xA0, 0xA8), flash)
        ball(a, hx, hy, 10f, light(body, 0.08f), flash)
        a.disc(hx + ex * 11f, hy + ey * 11f, 3f, col(0xE8, 0x80, 0x90))
        for (s in listOf(1f, -1f)) a.line(hx + ex * 8f + px * s * 2f, hy + ey * 8f + py * s * 2f, hx + ex * 12f + px * s * 12f, hy + ey * 12f + py * s * 12f, 1.2f, col(220, 220, 220, 180))
        for (s in listOf(1f, -1f)) eye(a, hx + ex * 2f + px * s * 5f, hy + ey * 2f + py * s * 5f - 2f, 3f, col(0xE8, 0xD8, 0xFF), ex, ey)
        // shard glow
        if (!flash) a.disc(x - ex * 4f, y - 6f, 4f + sin(t * 5f) * 1.5f, col(0xC8, 0xA0, 0xFF, 170))
    }

    private fun bat(a: ArtCanvas, x: Float, y: Float, ex: Float, ey: Float, px: Float, py: Float, t: Float, flash: Boolean, body: Int, dk: Int) {
        for (k in 0 until 3) {
            val ox = px * (k - 1) * 26f - ex * (if (k == 1) 0f else 10f)
            val oy = py * (k - 1) * 26f - ey * (if (k == 1) 0f else 10f) + sin(t * 5f + k * 2f) * 4f
            val flap = sin(t * 16f + k * 1.3f)
            val bx = x + ox; val by = y + oy - 6f
            val wy = -6f - flap * 16f
            for (s in listOf(1f, -1f)) {
                polyO(a, floatArrayOf(bx + px * s * 5f, by, bx + px * s * 30f, by + py * s * 8f + wy, bx + px * s * 24f, by + py * s * 8f + 8f + wy * 0.4f, bx + px * s * 14f, by + 7f), dk)
            }
            ball(a, bx, by, 9f, body, flash)
            for (s in listOf(1f, -1f)) polyO(a, floatArrayOf(bx + px * s * 3f - 2f, by - 6f, bx + px * s * 7f, by - 6f, bx + px * s * 6f, by - 15f), dk)
            for (s in listOf(1f, -1f)) eye(a, bx + ex * 3f + px * s * 3.5f, by + ey * 3f + py * s * 3.5f - 1f, 2.4f, col(0xFF, 0x3B, 0x30), ex, ey)
        }
    }

    private fun skeleton(a: ArtCanvas, kind: String, x: Float, y: Float, ex: Float, ey: Float, px: Float, py: Float, t: Float, flash: Boolean, body: Int, dk: Int) {
        val bone = col(0xEE, 0xEA, 0xD8); val boneD = col(0xB0, 0xAC, 0x98)
        val sway = sin(t * 3f) * 2f
        val mage = kind == "SKELETON_MAGE"; val archer = kind == "SKELETON_ARCHER"
        // legs
        for (s in listOf(1f, -1f)) limb(a, x + px * s * 6f, y + 8f, x + px * s * 9f + sway * s, y + 28f, 4f, boneD)
        if (mage) {
            polyO(a, floatArrayOf(x - 20f, y + 22f, x + 20f, y + 22f, x + 13f, y - 12f, x - 13f, y - 12f), col(0x4A, 0x2A, 0x6A))
            if (!flash) a.line(x - 14f, y + 8f, x + 14f, y + 8f, 2f, col(0x8A, 0x5A, 0xC8))
        } else {
            ovalB(a, x - 13f, y - 12f, x + 13f, y + 12f, bone, flash)
            if (!flash) for (k in 0..2) a.line(x - 10f, y - 7f + k * 6f, x + 10f, y - 7f + k * 6f, 2f, boneD)
            if (archer && !flash) a.line(x - 9f, y - 10f, x + 9f, y + 10f, 3f, col(0x6A, 0x4A, 0x2A))
        }
        // arms / weapon
        val hx = x + ex * 6f + sway; val hy = y - 26f
        if (archer) {
            val bx = x + ex * 22f; val by = y - 2f
            limb(a, x + px * 12f, y - 6f, bx, by, 3.5f, bone)
            a.line(bx - px * 2f - ex * 4f, by - 24f, bx + ex * 8f, by, 2.5f, col(0x8A, 0x5A, 0x2A))
            a.line(bx + ex * 8f, by, bx - px * 2f - ex * 4f, by + 24f, 2.5f, col(0x8A, 0x5A, 0x2A))
            a.line(bx - px * 2f - ex * 4f, by - 24f, bx - px * 2f - ex * 4f, by + 24f, 1.2f, WHITE)
        } else if (mage) {
            val sx = x + ex * 20f + px * 14f
            limb(a, x + px * 12f, y - 4f, sx, y - 4f, 3.5f, bone)
            limb(a, sx, y + 26f, sx, y - 40f, 3.5f, col(0x6A, 0x4A, 0x2A))
            a.disc(sx, y - 44f, 9f, col(0xB0, 0x80, 0xFF, 90))
            ball(a, sx, y - 44f, 6f, col(0xC0, 0x90, 0xFF), flash)
        } else {
            val sx = x + ex * 18f + px * 16f
            limb(a, x + px * 12f, y - 4f, sx, y, 3.5f, bone)
            polyO(a, floatArrayOf(sx - 3f, y - 2f, sx + 3f, y - 2f, sx + ex * 4f + 2f, y - 34f, sx + ex * 4f - 2f, y - 34f), col(0xC8, 0xC8, 0xD0))
            limb(a, x - px * 12f, y - 4f, x - px * 22f + ex * 8f, y + 6f, 3.5f, bone)
        }
        // skull
        ball(a, hx, hy, 12f, bone, flash)
        if (mage) { // hood
            a.oval(hx - 16f, hy - 17f, hx + 16f, hy + 4f, if (flash) WHITE else col(0x3A, 0x20, 0x5A))
            a.oval(hx - 9f + ex * 3f, hy - 8f, hx + 9f + ex * 3f, hy + 9f, if (flash) WHITE else col(0x20, 0x14, 0x30))
        }
        for (s in listOf(1f, -1f)) eye(a, hx + ex * 4f + px * s * 4.5f, hy - 1f + ey * 4f + py * s * 4.5f, 3.2f, if (mage) col(0xC0, 0x80, 0xFF) else col(0xFF, 0x3B, 0x30), ex, ey)
        if (!flash) for (k in -1..1) a.line(hx + ex * 8f + px * k * 3f, hy + 7f, hx + ex * 8f + px * k * 3f, hy + 11f, 1.5f, boneD)
    }

    private fun spider(a: ArtCanvas, x: Float, y: Float, ex: Float, ey: Float, px: Float, py: Float, t: Float, flash: Boolean, body: Int, dk: Int) {
        for (s in listOf(1f, -1f)) for (k in 0 until 4) {
            val ph = sin(t * 11f + k * 1.6f + (if (s > 0) 0f else 1.5f))
            val spread = (k - 1.5f) * 0.45f
            val kx = x + px * s * 26f + ex * (spread * 22f + ph * 3f); val ky = y + py * s * 26f + ey * (spread * 22f + ph * 3f) - 8f
            val fx = x + px * s * 44f + ex * (spread * 40f + ph * 5f); val fy = y + py * s * 44f + ey * (spread * 40f + ph * 5f) + 12f
            limb(a, x + px * s * 8f, y + py * s * 8f, kx, ky, 3.5f, col(0x2A, 0x22, 0x2A))
            limb(a, kx, ky, fx, fy, 3f, col(0x2A, 0x22, 0x2A))
        }
        // abdomen with markings
        val ax = x - ex * 16f; val ay = y - ey * 16f
        ball(a, ax, ay, 22f, col(0x2A, 0x22, 0x2E), flash)
        if (!flash) {
            a.disc(ax, ay, 9f, col(0xB0, 0x30, 0x20))
            a.disc(ax - 2f, ay - 2f, 4f, col(0xFF, 0x7A, 0x30))
        }
        val hx = x + ex * 14f; val hy = y + ey * 14f
        ball(a, hx, hy, 13f, col(0x33, 0x2A, 0x36), flash)
        // fangs
        for (s in listOf(1f, -1f)) polyO(a, floatArrayOf(hx + ex * 9f + px * s * 5f, hy + ey * 9f + py * s * 5f, hx + ex * 9f + px * s * 1f, hy + ey * 9f + py * s * 1f, hx + ex * 18f + px * s * 3f, hy + ey * 18f + py * s * 3f + 2f), col(0xEE, 0xE0, 0xC0))
        for (s in listOf(1f, -1f)) {
            eye(a, hx + ex * 4f + px * s * 5f, hy + ey * 4f + py * s * 5f - 2f, 3.4f, col(0xFF, 0x40, 0x30), ex, ey)
            eye(a, hx + ex * 8f + px * s * 9f, hy + ey * 8f + py * s * 9f, 2.2f, col(0xFF, 0x80, 0x40), ex, ey)
        }
    }
}
