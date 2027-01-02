package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LightingColorFilter
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** v8.82: overhauled hand-drawn art for the four new-map bosses. */
object NewBossArt {
    fun handles(name: String) = name == "PYRE_TYRANT" || name == "RIME_QUEEN" ||
        name == "DROWNED_KING" || name == "LADY_HOLLOW"

    private val spriteCache = HashMap<String, Bitmap?>()
    /** v8.83: generated painted sprites; falls back to the drawn art if missing. */
    fun drawSprite(cv: Canvas, name: String, x: Float, y: Float, t: Float, flash: Boolean, res: Resources): Boolean {
        val id = when (name) {
            "PYRE_TYRANT" -> R.drawable.boss_pyre_tyrant
            "RIME_QUEEN" -> R.drawable.boss_rime_queen
            "DROWNED_KING" -> R.drawable.boss_drowned_king
            "LADY_HOLLOW" -> R.drawable.boss_lady_hollow
            else -> return false
        }
        val bmp = spriteCache.getOrPut(name) {
            try { BitmapFactory.decodeResource(res, id) } catch (e: Exception) { null }
        } ?: return false
        val h = 210f
        val w = h * bmp.width / bmp.height
        val bob = kotlin.math.sin(t * 2.2f) * 4f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        if (flash) paint.colorFilter = LightingColorFilter(0xFFFFFFFF.toInt(), 0xFF888888.toInt())
        // ember/glow aura behind
        val aura = Paint(Paint.ANTI_ALIAS_FLAG)
        aura.color = when (name) {
            "PYRE_TYRANT" -> Color.argb(52, 0xFF, 0x5A, 0x1A)
            "RIME_QUEEN" -> Color.argb(46, 0x88, 0xD8, 0xFF)
            "DROWNED_KING" -> Color.argb(48, 0x2A, 0xB8, 0xA8)
            else -> Color.argb(46, 0x9A, 0x7A, 0xD8)
        }
        cv.drawCircle(x, y + bob, 78f, aura)
        cv.drawBitmap(bmp, null, RectF(x - w / 2f, y - h * 0.72f + bob, x + w / 2f, y + h * 0.28f + bob), paint)
        return true
    }

    fun draw(cv: Canvas, name: String, x: Float, y: Float, t: Float, flash: Boolean) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        fun col(c: Int) { p.shader = null; p.color = if (flash) Color.WHITE else c }
        fun grad(c1: Int, c2: Int, top: Float, bot: Float) {
            p.shader = if (flash) null else LinearGradient(0f, top, 0f, bot, c1, c2, Shader.TileMode.CLAMP)
            p.color = if (flash) Color.WHITE else c1
        }
        fun tri(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
            val path = Path(); path.moveTo(x1, y1); path.lineTo(x2, y2); path.lineTo(x3, y3); path.close()
            p.style = Paint.Style.FILL; cv.drawPath(path, p)
        }
        fun circ(cx: Float, cy: Float, r: Float) { p.style = Paint.Style.FILL; cv.drawCircle(cx, cy, r, p) }
        fun oval(l: Float, tp: Float, r: Float, b: Float) { p.style = Paint.Style.FILL; cv.drawOval(RectF(l, tp, r, b), p) }
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, w: Float) {
            p.style = Paint.Style.STROKE; p.strokeWidth = w; p.strokeCap = Paint.Cap.ROUND; cv.drawLine(x1, y1, x2, y2, p)
        }
        fun pathFill(pts: List<Pair<Float, Float>>) {
            val path = Path(); path.moveTo(pts[0].first, pts[0].second)
            for (i in 1 until pts.size) path.lineTo(pts[i].first, pts[i].second)
            path.close(); p.style = Paint.Style.FILL; cv.drawPath(path, p)
        }
        val bob = sin(t * 2.2f) * 3f
        cv.save()
        cv.translate(x, y); cv.scale(1.7f, 1.7f); cv.translate(-x, -y)
        when (name) {
            "PYRE_TYRANT" -> {
                // ember aura + rising sparks
                col(Color.argb(46, 0xFF, 0x5A, 0x1A)); circ(x, y + bob, 62f)
                for (i in 0..9) {
                    val sx = x + sin(i * 2.7f + t * 0.7f) * 46f
                    val sy = y + 34f - ((t * 30f + i * 17f) % 84f)
                    col(Color.argb(200, 0xFF, 0x9A, 0x33)); circ(sx, sy, 2f)
                }
                // huge curved horns with ridges
                for (s in intArrayOf(-1, 1)) {
                    grad(Color.rgb(0x5A, 0x44, 0x33), Color.rgb(0x1E, 0x12, 0x0A), y - 66f, y - 20f)
                    val horn = Path()
                    horn.moveTo(x + s * 14f, y - 42f + bob)
                    horn.quadTo(x + s * 52f, y - 58f + bob, x + s * 58f, y - 88f + bob)
                    horn.quadTo(x + s * 40f, y - 52f + bob, x + s * 22f, y - 26f + bob)
                    horn.close(); p.style = Paint.Style.FILL; cv.drawPath(horn, p)
                    col(Color.argb(120, 0, 0, 0))
                    line(x + s * 30f, y - 50f + bob, x + s * 38f, y - 42f + bob, 3f)
                    line(x + s * 42f, y - 62f + bob, x + s * 48f, y - 54f + bob, 3f)
                }
                // extra eyes opening in the torso + chained skulls at his waist
                for (i in 0..2) {
                    val ex2 = x - 24f + i * 24f; val ey2 = y + 30f
                    col(Color.rgb(0x0A, 0x04, 0x03)); oval(ex2 - 6f, ey2 - 3.5f, ex2 + 6f, ey2 + 3.5f)
                    col(Color.rgb(0xFF, 0x33, 0x11)); circ(ex2, ey2, 2.2f)
                }
                for (s in intArrayOf(-1, 1)) {
                    col(Color.rgb(0x3A, 0x3A, 0x3A)); line(x + s * 26f, y + 34f, x + s * 34f, y + 46f, 2.5f)
                    col(Color.rgb(0xD8, 0xCC, 0xB0)); circ(x + s * 35f, y + 52f, 7f)
                    col(Color.rgb(0x14, 0x0E, 0x08)); circ(x + s * 32.5f, y + 51f, 1.8f); circ(x + s * 37.5f, y + 51f, 1.8f)
                    tri(x + s * 35f - 2f, y + 57f, x + s * 35f + 2f, y + 57f, x + s * 35f, y + 53f)
                }
                // tattered bat wings
                for (s in intArrayOf(-1, 1)) {
                    grad(Color.rgb(0x2E, 0x14, 0x10), Color.rgb(0x08, 0x04, 0x04), y - 40f, y + 30f)
                    val wing = Path()
                    wing.moveTo(x + s * 30f, y - 18f + bob)
                    wing.lineTo(x + s * 86f, y - 52f + bob)
                    wing.lineTo(x + s * 72f, y - 14f + bob)
                    wing.lineTo(x + s * 88f, y + 2f + bob)
                    wing.lineTo(x + s * 64f, y + 14f + bob)
                    wing.lineTo(x + s * 74f, y + 34f)
                    wing.lineTo(x + s * 34f, y + 26f)
                    wing.close(); p.style = Paint.Style.FILL; cv.drawPath(wing, p)
                    col(Color.argb(140, 0xFF, 0x5A, 0x1A))
                    line(x + s * 32f, y - 16f + bob, x + s * 84f, y - 50f + bob, 3f)
                    line(x + s * 32f, y - 16f + bob, x + s * 70f, y - 12f + bob, 2.5f)
                    line(x + s * 32f, y - 16f + bob, x + s * 62f, y + 14f + bob, 2.5f)
                }
                // flame mane behind head
                for (i in -3..3) {
                    val fx = x + i * 11f; val fh = 40f - abs(i) * 5f + sin(t * 9f + i * 1.7f) * 7f
                    col(Color.rgb(0xE8, 0x4A, 0x0E)); tri(fx - 9f, y - 40f + bob, fx + 9f, y - 40f + bob, fx + sin(t * 7f + i) * 4f, y - 40f - fh + bob)
                    col(Color.rgb(0xFF, 0x9A, 0x2A)); tri(fx - 5f, y - 40f + bob, fx + 5f, y - 40f + bob, fx, y - 40f - fh * 0.62f + bob)
                    col(Color.rgb(0xFF, 0xE0, 0x77)); tri(fx - 2.5f, y - 40f + bob, fx + 2.5f, y - 40f + bob, fx, y - 40f - fh * 0.34f + bob)
                }
                // massive shoulders + torso, obsidian gradient
                grad(Color.rgb(0x26, 0x12, 0x0E), Color.rgb(0x05, 0x03, 0x03), y - 24f, y + 44f)
                val torso = Path()
                torso.moveTo(x - 46f, y - 20f + bob)
                torso.quadTo(x, y - 34f + bob, x + 46f, y - 20f + bob)
                torso.lineTo(x + 30f, y + 42f); torso.lineTo(x - 30f, y + 42f); torso.close()
                p.style = Paint.Style.FILL; cv.drawPath(torso, p)
                // shoulder plates with spikes
                for (s in intArrayOf(-1, 1)) {
                    grad(Color.rgb(0x3A, 0x22, 0x16), Color.rgb(0x12, 0x0A, 0x06), y - 30f, y + 4f)
                    oval(x + s * 44f - 20f, y - 30f + bob, x + s * 44f + 20f, y + 2f + bob)
                    col(Color.rgb(0x6A, 0x4A, 0x33))
                    tri(x + s * 44f - 6f, y - 28f + bob, x + s * 44f + 6f, y - 28f + bob, x + s * 44f, y - 48f + bob)
                    tri(x + s * 58f - 5f, y - 20f + bob, x + s * 58f + 5f, y - 20f + bob, x + s * 62f, y - 38f + bob)
                    // arms + claws
                    grad(Color.rgb(0x3E, 0x24, 0x18), Color.rgb(0x14, 0x0C, 0x08), y, y + 34f)
                    line(x + s * 44f, y - 6f + bob, x + s * 58f, y + 24f, 16f)
                    col(Color.rgb(0xE8, 0xD8, 0xB8))
                    for (i in 0..2) tri(x + s * 58f + (i - 1) * 8f - 3f, y + 26f, x + s * 58f + (i - 1) * 8f + 3f, y + 26f, x + s * 58f + (i - 1) * 8f, y + 42f)
                }
                // glowing lava cracks (bright core over dark glow)
                val cracks = listOf(
                    listOf(-30f to -2f, -14f to 8f, -20f to 24f, -8f to 38f),
                    listOf(28f to -6f, 14f to 6f, 22f to 22f, 10f to 38f),
                    listOf(-14f to 8f, 0f to 16f), listOf(14f to 6f, 0f to 16f)
                )
                for (c in cracks) {
                    col(Color.argb(120, 0xFF, 0x4A, 0x0A))
                    for (i in 0 until c.size - 1) line(x + c[i].first, y + c[i].second + bob, x + c[i + 1].first, y + c[i + 1].second + bob, 7f)
                    col(Color.rgb(0xFF, 0xB8, 0x44))
                    for (i in 0 until c.size - 1) line(x + c[i].first, y + c[i].second + bob, x + c[i + 1].first, y + c[i + 1].second + bob, 3f)
                }
                // molten core
                val pulse = 0.8f + 0.2f * sin(t * 5f)
                p.shader = if (flash) null else RadialGradient(x, y + 14f + bob, 20f * pulse, Color.rgb(0xFF, 0xF2, 0xAA), Color.rgb(0xE8, 0x4A, 0x0A), Shader.TileMode.CLAMP)
                p.color = if (flash) Color.WHITE else Color.rgb(0xFF, 0x9A, 0x2A)
                circ(x, y + 14f + bob, 17f * pulse)
                // head: heavy brow, glowing eyes, fanged jaw, beard of embers
                grad(Color.rgb(0x30, 0x18, 0x12), Color.rgb(0x0A, 0x05, 0x04), y - 56f, y - 14f)
                oval(x - 23f, y - 58f + bob, x + 23f, y - 14f + bob)
                col(Color.rgb(0x18, 0x0E, 0x08)); oval(x - 23f, y - 46f + bob, x + 23f, y - 34f + bob)   // brow shadow
                col(Color.argb(150, 0xFF, 0x7A, 0x1A)); circ(x - 9f, y - 39f + bob, 6f); circ(x + 9f, y - 39f + bob, 6f)
                col(Color.rgb(0xFF, 0x22, 0x11)); circ(x - 9f, y - 39f + bob, 3.2f); circ(x + 9f, y - 39f + bob, 3.2f)
                col(Color.rgb(0x14, 0x0A, 0x06)); oval(x - 13f, y - 27f + bob, x + 13f, y - 15f + bob)   // mouth
                col(Color.rgb(0xFF, 0xF2, 0xD8))
                for (i in -2..2) if (i != 0) tri(x + i * 6f - 2.5f, y - 26f + bob, x + i * 6f + 2.5f, y - 26f + bob, x + i * 6f, y - 17f + bob)
                tri(x - 8f, y - 16f + bob, x - 3f, y - 16f + bob, x - 5.5f, y - 23f + bob)
                tri(x + 3f, y - 16f + bob, x + 8f, y - 16f + bob, x + 5.5f, y - 23f + bob)
            }
            "RIME_QUEEN" -> {
                col(Color.argb(40, 0x88, 0xD8, 0xFF)); circ(x, y + bob, 60f)
                // swirling snow
                for (i in 0..11) {
                    val a = t * 0.9f + i * 0.52f
                    col(Color.argb(200, 255, 255, 255)); circ(x + cos(a) * (34f + i * 2f), y + sin(a) * 40f + bob, 1.8f)
                }
                // layered gown with icy gradient + jagged hem shards
                grad(Color.rgb(0x0E, 0x2A, 0x4A), Color.rgb(0x3A, 0x7A, 0xB8), y - 24f, y + 46f)
                val gown = Path()
                gown.moveTo(x, y - 28f + bob)
                gown.quadTo(x + 34f, y + 10f, x + 44f, y + 42f)
                for (i in 4 downTo -4) gown.lineTo(x + i * 10f, y + 42f + (if (i % 2 == 0) 9f else 0f))
                gown.quadTo(x - 34f, y + 10f, x, y - 28f + bob)
                gown.close(); p.style = Paint.Style.FILL; cv.drawPath(gown, p)
                grad(Color.rgb(0x2A, 0x5A, 0x8A), Color.rgb(0x9A, 0xDC, 0xF8), y - 24f, y + 44f)
                pathFill(listOf(x to y - 24f + bob, x + 22f to y + 44f, x - 22f to y + 44f))
                // gown fold lines + sparkles
                col(Color.argb(110, 0x3A, 0x7A, 0xA8))
                line(x, y - 10f + bob, x - 26f, y + 40f, 2.5f); line(x, y - 10f + bob, x + 26f, y + 40f, 2.5f); line(x, y - 6f + bob, x, y + 42f, 2.5f)
                col(Color.WHITE)
                for (i in 0..7) if (sin(t * 3f + i * 1.3f) > 0.2f) circ(x + sin(i * 2.4f) * 26f, y + i * 6f, 2.2f)
                // bodice + fur collar
                grad(Color.rgb(0x08, 0x1E, 0x36), Color.rgb(0x1E, 0x4A, 0x74), y - 30f, y - 8f)
                pathFill(listOf(x - 15f to y - 28f + bob, x + 15f to y - 28f + bob, x + 9f to y - 6f + bob, x - 9f to y - 6f + bob))
                col(Color.WHITE); oval(x - 20f, y - 36f + bob, x + 20f, y - 22f + bob)
                col(Color.rgb(0x55, 0xC8, 0xFF)); circ(x, y - 18f + bob, 4.5f)   // jewel
                // arms raised, frost orbs
                col(Color.rgb(0xD8, 0xF2, 0xFF))
                line(x - 12f, y - 24f + bob, x - 44f, y - 34f + bob, 8f)
                line(x + 12f, y - 24f + bob, x + 44f, y - 34f + bob, 8f)
                for (s in intArrayOf(-1, 1)) {
                    p.shader = if (flash) null else RadialGradient(x + s * 48f, y - 38f + bob, 13f, Color.WHITE, Color.rgb(0x55, 0xB8, 0xE8), Shader.TileMode.CLAMP)
                    p.color = if (flash) Color.WHITE else Color.rgb(0xB8, 0xEC, 0xFF)
                    circ(x + s * 48f, y - 38f + bob, 10f + sin(t * 4f) * 1.5f)
                }
                // long white hair flowing
                grad(Color.rgb(0xD8, 0xEC, 0xF8), Color.rgb(0x5A, 0x8A, 0xB8), y - 62f, y - 2f)
                val hair = Path()
                hair.moveTo(x - 18f, y - 60f + bob); hair.lineTo(x + 18f, y - 60f + bob)
                hair.quadTo(x + 30f, y - 24f + bob, x + 24f, y + 2f + bob)
                hair.lineTo(x + 12f, y - 12f + bob); hair.lineTo(x - 12f, y - 12f + bob); hair.lineTo(x - 24f, y + 2f + bob)
                hair.quadTo(x - 30f, y - 24f + bob, x - 18f, y - 60f + bob)
                hair.close(); p.style = Paint.Style.FILL; cv.drawPath(hair, p)
                // face: sharp, cold
                grad(Color.rgb(0xF6, 0xFB, 0xFF), Color.rgb(0xD8, 0xEC, 0xF8), y - 60f, y - 28f)
                oval(x - 14f, y - 60f + bob, x + 14f, y - 28f + bob)
                col(Color.rgb(0x1E, 0x5A, 0x8A))
                line(x - 9f, y - 48f + bob, x - 2f, y - 45f + bob, 2.5f)   // angled brows
                line(x + 9f, y - 48f + bob, x + 2f, y - 45f + bob, 2.5f)
                col(Color.argb(140, 0x55, 0xC8, 0xFF)); circ(x - 5.5f, y - 42f + bob, 4.5f); circ(x + 5.5f, y - 42f + bob, 4.5f)
                col(Color.BLACK); circ(x - 5.5f, y - 42f + bob, 2.4f); circ(x + 5.5f, y - 42f + bob, 2.4f)
                col(Color.rgb(0x4A, 0x8A, 0xC8)); line(x - 3.5f, y - 33f + bob, x + 3.5f, y - 33f + bob, 2.5f)
                // a second mouth splitting her cheek + frostbitten black fingers
                col(Color.rgb(0x08, 0x12, 0x22)); oval(x + 6f, y - 36f + bob, x + 14f, y - 29f + bob)
                col(Color.WHITE)
                tri(x + 8f, y - 35f + bob, x + 10f, y - 35f + bob, x + 9f, y - 31f + bob)
                tri(x + 11f, y - 35f + bob, x + 13f, y - 35f + bob, x + 12f, y - 31f + bob)
                for (s in intArrayOf(-1, 1)) for (i in 0..3)
                    line(x + s * 48f, y - 38f + bob, x + s * (58f + i * 2f), y - 30f + i * 5f + bob, 3f)
                // cracked porcelain face, black tear streaks
                col(Color.rgb(0x1A, 0x2E, 0x44))
                line(x - 10f, y - 56f + bob, x - 6f, y - 48f + bob, 1.8f)
                line(x - 6f, y - 48f + bob, x - 11f, y - 40f + bob, 1.8f)
                line(x + 9f, y - 54f + bob, x + 5f, y - 46f + bob, 1.8f)
                line(x + 5f, y - 46f + bob, x + 10f, y - 38f + bob, 1.8f)
                col(Color.argb(200, 0x0A, 0x14, 0x24))
                line(x - 5.5f, y - 40f + bob, x - 6.5f, y - 29f + bob, 3.5f)
                line(x + 5.5f, y - 40f + bob, x + 6.5f, y - 29f + bob, 3.5f)
                // halo of floating ice shards
                for (i in 0..7) {
                    val a = t * 0.8f + i * 0.785f
                    val sx = x + cos(a) * 58f; val sy = y - 34f + sin(a) * 26f + bob
                    grad(Color.rgb(0xD8, 0xF2, 0xFF), Color.rgb(0x3A, 0x8A, 0xC8), sy - 12f, sy + 12f)
                    tri(sx - 4f, sy + 8f, sx + 4f, sy + 8f, sx, sy - 13f)
                }
                // towering ice crown
                for (i in -3..3) {
                    val cx = x + i * 7f; val ch = 38f - abs(i) * 6f
                    grad(Color.rgb(0xD8, 0xF2, 0xFF), Color.rgb(0x55, 0xB8, 0xE8), y - 58f - ch, y - 58f)
                    tri(cx - 4.5f, y - 58f + bob, cx + 4.5f, y - 58f + bob, cx, y - 58f - ch + bob)
                    col(Color.WHITE); tri(cx - 1.8f, y - 58f + bob, cx + 1.8f, y - 58f + bob, cx, y - 58f - ch * 0.62f + bob)
                }
                col(Color.rgb(0x2A, 0x9A, 0xD8)); oval(x - 17f, y - 62f + bob, x + 17f, y - 54f + bob)
                col(Color.rgb(0x88, 0xE8, 0xFF)); circ(x, y - 58f + bob, 4f)
            }
            "DROWNED_KING" -> {
                col(Color.argb(42, 0x2A, 0xB8, 0xA8)); circ(x, y + bob, 60f)
                // rising bubbles
                for (i in 0..7) {
                    val bx = x + sin(i * 2.2f) * 44f; val by = y + 40f - ((t * 22f + i * 15f) % 92f)
                    col(Color.argb(90, 0xAA, 0xEE, 0xE8)); circ(bx, by, 3f)
                    col(Color.argb(160, 255, 255, 255)); circ(bx - 1f, by - 1f, 1f)
                }
                // heavy robe, layered, tattered hem
                grad(Color.rgb(0x0C, 0x34, 0x30), Color.rgb(0x02, 0x12, 0x12), y - 20f, y + 46f)
                val robe = Path()
                robe.moveTo(x - 34f, y - 18f + bob); robe.lineTo(x + 34f, y - 18f + bob)
                robe.lineTo(x + 42f, y + 40f)
                for (i in 4 downTo -4) robe.lineTo(x + i * 10f, y + 40f + (if (i % 2 == 0) 8f else 0f))
                robe.lineTo(x - 42f, y + 40f); robe.close()
                p.style = Paint.Style.FILL; cv.drawPath(robe, p)
                grad(Color.rgb(0x2A, 0x7A, 0x6E), Color.rgb(0x12, 0x3E, 0x3A), y - 16f, y + 44f)
                pathFill(listOf(x - 18f to y - 16f + bob, x + 18f to y - 16f + bob, x + 24f to y + 44f, x - 24f to y + 44f))
                // gold trim + barnacles + starfish
                col(Color.rgb(0x8A, 0x7A, 0x3A)); line(x - 18f, y - 14f + bob, x - 23f, y + 42f, 3f); line(x + 18f, y - 14f + bob, x + 23f, y + 42f, 3f)
                col(Color.rgb(0xC8, 0xD8, 0xC8))
                circ(x - 28f, y + 14f, 5f); circ(x - 20f, y + 22f, 3.5f); circ(x + 30f, y + 28f, 5f); circ(x + 22f, y + 34f, 3f)
                col(Color.rgb(0xE8, 0x8A, 0x55))
                for (i in 0..4) { val a = i * 1.257f - 1.57f; line(x - 30f, y + 30f, x - 30f + cos(a) * 8f, y + 30f + sin(a) * 8f, 4f) }
                // drips
                col(Color.argb(190, 0x88, 0xE8, 0xE0))
                for (i in 0..3) circ(x - 30f + i * 20f, y + 46f + ((t * 30f + i * 11f) % 14f), 2.6f)
                // great trident
                grad(Color.rgb(0xC8, 0xB8, 0x55), Color.rgb(0x6A, 0x5A, 0x28), y - 70f, y + 40f)
                line(x + 50f, y + 40f, x + 50f, y - 40f + bob, 6f)
                for (i in -1..1) {
                    line(x + 50f + i * 13f, y - 30f + bob, x + 50f + i * 13f, y - 58f + bob, 5f)
                    tri(x + 50f + i * 13f - 5f, y - 56f + bob, x + 50f + i * 13f + 5f, y - 56f + bob, x + 50f + i * 13f, y - 72f + bob)
                    col(Color.rgb(0x2A, 0xB8, 0xA8)); circ(x + 50f + i * 13f, y - 44f + bob, 2.5f)
                    grad(Color.rgb(0xC8, 0xB8, 0x55), Color.rgb(0x6A, 0x5A, 0x28), y - 70f, y + 40f)
                }
                line(x + 37f, y - 30f + bob, x + 63f, y - 30f + bob, 5f)
                // arms: one gripping trident, one reaching
                grad(Color.rgb(0x2A, 0x7A, 0x6E), Color.rgb(0x12, 0x3E, 0x3A), y - 10f, y + 20f)
                line(x + 30f, y - 8f + bob, x + 48f, y + 8f + bob, 13f)
                line(x - 30f, y - 8f + bob, x - 50f, y + 10f + bob, 13f)
                col(Color.rgb(0x7A, 0xB8, 0xA0)); circ(x + 49f, y + 9f + bob, 8f); circ(x - 52f, y + 12f + bob, 8f)
                col(Color.rgb(0xD8, 0xE8, 0xD8))
                for (i in 0..2) tri(x - 58f + i * 6f, y + 16f + bob, x - 54f + i * 6f, y + 16f + bob, x - 56f + i * 6f, y + 26f + bob)
                // drowned face: sunken, glowing eyes
                grad(Color.rgb(0xC8, 0xD8, 0xC0), Color.rgb(0x5A, 0x7A, 0x66), y - 58f, y - 18f)
                oval(x - 21f, y - 58f + bob, x + 21f, y - 16f + bob)
                col(Color.argb(90, 0x0E, 0x3A, 0x32)); oval(x - 16f, y - 46f + bob, x - 2f, y - 32f + bob); oval(x + 2f, y - 46f + bob, x + 16f, y - 32f + bob)
                col(Color.argb(160, 0x55, 0xFF, 0xE0)); circ(x - 8f, y - 39f + bob, 5.5f); circ(x + 8f, y - 39f + bob, 5.5f)
                col(Color.rgb(0xD8, 0xFF, 0xF8)); circ(x - 8f, y - 39f + bob, 2.2f); circ(x + 8f, y - 39f + bob, 2.2f)
                // seaweed hair + beard, swaying
                for (i in -3..3) {
                    val bx = x + i * 6f; val sway = sin(t * 2.5f + i * 0.9f) * 4f
                    col(if (i % 2 == 0) Color.rgb(0x2E, 0x7A, 0x44) else Color.rgb(0x1E, 0x5E, 0x38))
                    line(bx, y - 26f + bob, bx + sway, y + 8f + bob - abs(i) * 4f, 6f)
                    line(x + i * 7f, y - 54f + bob, x + i * 8f + sway, y - 34f + bob, 5f)
                }
                // lamprey mouths in the robe + drowned hands reaching from the hem
                for (i in 0..1) {
                    val mx = x - 16f + i * 32f; val my = y + 22f
                    col(Color.rgb(0x3A, 0x14, 0x1A)); circ(mx, my, 8f)
                    col(Color.rgb(0xE8, 0xD8, 0xB8))
                    for (j in 0..7) { val a = j * 0.785f; tri(mx + cos(a) * 5f - 1.5f, my + sin(a) * 5f, mx + cos(a) * 5f + 1.5f, my + sin(a) * 5f, mx + cos(a) * 2f, my + sin(a) * 2f) }
                }
                for (s in intArrayOf(-1, 1)) {
                    col(Color.rgb(0x7A, 0xB8, 0xA0)); line(x + s * 30f, y + 44f, x + s * 42f, y + 58f, 8f)
                    for (i in 0..3) line(x + s * 42f, y + 58f, x + s * (50f + i * 2f), y + 50f + i * 5f, 3f)
                }
                // rusty hooks on chains + a moray eel at his shoulder
                for (s in intArrayOf(-1, 1)) {
                    col(Color.rgb(0x3A, 0x3A, 0x3A)); line(x + s * 34f, y - 14f + bob, x + s * 46f, y + 18f + bob, 3f)
                    col(Color.rgb(0x7A, 0x6A, 0x55))
                    p.style = Paint.Style.STROKE; p.strokeWidth = 4f
                    cv.drawArc(RectF(x + s * 46f - 9f, y + 16f + bob, x + s * 46f + 9f, y + 36f + bob), if (s < 0) 90f else 0f, 220f, false, p)
                    p.style = Paint.Style.FILL
                }
                grad(Color.rgb(0x2E, 0x6A, 0x3A), Color.rgb(0x12, 0x34, 0x1E), y - 30f, y + 6f)
                line(x - 36f, y + 2f + bob, x - 48f, y - 18f + bob, 10f)
                oval(x - 58f, y - 30f + bob, x - 38f, y - 14f + bob)
                col(Color.rgb(0x08, 0x14, 0x0A)); oval(x - 58f, y - 24f + bob, x - 46f, y - 16f + bob)
                col(Color.rgb(0xFF, 0xE8, 0x88)); circ(x - 46f, y - 26f + bob, 2f)
                col(Color.WHITE)
                tri(x - 56f, y - 23f + bob, x - 52f, y - 23f + bob, x - 54f, y - 17f + bob)
                tri(x - 50f, y - 23f + bob, x - 46f, y - 23f + bob, x - 48f, y - 17f + bob)
                // tarnished crown, tilted, jewel
                cv.save(); cv.rotate(-9f, x, y - 56f + bob)
                grad(Color.rgb(0xE8, 0xC8, 0x66), Color.rgb(0x7A, 0x62, 0x28), y - 76f, y - 50f)
                p.style = Paint.Style.FILL; cv.drawRect(RectF(x - 22f, y - 62f + bob, x + 22f, y - 50f + bob), p)
                for (i in -2..2) tri(x + i * 10f - 5f, y - 62f + bob, x + i * 10f + 5f, y - 62f + bob, x + i * 10f, y - 62f - (18f - abs(i) * 3f) + bob)
                col(Color.rgb(0x2A, 0xB8, 0xA8)); circ(x, y - 56f + bob, 4.5f)
                col(Color.rgb(0xB8, 0x3A, 0x4A)); circ(x - 13f, y - 56f + bob, 3f); circ(x + 13f, y - 56f + bob, 3f)
                cv.restore()
            }
            else -> {   // LADY_HOLLOW
                col(Color.argb(38, 0x9A, 0x7A, 0xD8)); circ(x, y + bob, 60f)
                // tattered translucent gown, layered
                grad(Color.argb(230, 0x3A, 0x2E, 0x52), Color.argb(150, 0x0A, 0x06, 0x16), y - 30f, y + 48f)
                val gown = Path()
                gown.moveTo(x, y - 32f + bob)
                gown.quadTo(x + 36f, y + 8f, x + 38f, y + 36f)
                for (i in 4 downTo -4) gown.lineTo(x + i * 9f, y + 36f + sin(t * 3f + i * 1.4f) * 5f + (if (i % 2 == 0) 11f else 0f))
                gown.quadTo(x - 36f, y + 8f, x, y - 32f + bob)
                gown.close(); p.style = Paint.Style.FILL; cv.drawPath(gown, p)
                grad(Color.argb(180, 0x6A, 0x5A, 0x8E), Color.argb(90, 0x1A, 0x12, 0x2E), y - 28f, y + 44f)
                pathFill(listOf(x to y - 28f + bob, x + 20f to y + 40f, x - 20f to y + 40f))
                // torn holes in gown
                col(Color.argb(120, 0x1A, 0x12, 0x2E)); oval(x - 24f, y + 16f, x - 14f, y + 30f); oval(x + 16f, y + 24f, x + 25f, y + 36f)
                // long arms reaching, claw fingers
                col(Color.argb(225, 0xD8, 0xC8, 0xF0))
                line(x - 10f, y - 22f + bob, x - 48f, y - 6f + bob, 9f)
                line(x + 10f, y - 22f + bob, x + 48f, y - 6f + bob, 9f)
                for (s in intArrayOf(-1, 1)) for (i in 0..3)
                    line(x + s * 48f, y - 6f + bob, x + s * (58f + i * 2f), y + 2f + i * 6f + bob, 3.5f)
                // hair mass flowing past shoulders
                grad(Color.rgb(0x30, 0x22, 0x4A), Color.rgb(0x0E, 0x0A, 0x1E), y - 66f, y + 14f)
                val hair = Path()
                hair.moveTo(x - 22f, y - 64f + bob); hair.lineTo(x + 22f, y - 64f + bob)
                hair.quadTo(x + 34f, y - 20f + bob, x + 28f, y + 14f + bob)
                hair.lineTo(x + 18f, y - 2f + bob); hair.lineTo(x + 10f, y + 10f + bob); hair.lineTo(x, y - 4f + bob)
                hair.lineTo(x - 10f, y + 10f + bob); hair.lineTo(x - 18f, y - 2f + bob); hair.lineTo(x - 28f, y + 14f + bob)
                hair.quadTo(x - 34f, y - 20f + bob, x - 22f, y - 64f + bob)
                hair.close(); p.style = Paint.Style.FILL; cv.drawPath(hair, p)
                // pale elongated face
                grad(Color.rgb(0xF6, 0xF2, 0xFC), Color.rgb(0xC8, 0xBC, 0xE0), y - 64f, y - 20f)
                oval(x - 15f, y - 64f + bob, x + 15f, y - 20f + bob)
                // hollow eyes with faint violet glow deep inside
                col(Color.rgb(0x06, 0x04, 0x10))
                oval(x - 11f, y - 54f + bob, x - 2f, y - 38f + bob)
                oval(x + 2f, y - 54f + bob, x + 11f, y - 38f + bob)
                col(Color.argb(200, 0x9A, 0x6A, 0xFF)); circ(x - 6.5f, y - 46f + bob, 1.8f); circ(x + 6.5f, y - 46f + bob, 1.8f)
                // tear streaks + screaming mouth
                col(Color.argb(130, 0x2A, 0x1E, 0x44))
                line(x - 6.5f, y - 38f + bob, x - 7.5f, y - 26f + bob, 3f)
                line(x + 6.5f, y - 38f + bob, x + 7.5f, y - 26f + bob, 3f)
                col(Color.rgb(0x06, 0x04, 0x10)); oval(x - 5.5f, y - 34f + bob, x + 5.5f, y - 19f + bob)
                // eyes opening all over the gown + a second screaming face in her hair
                for (i in 0..4) {
                    val ex2 = x + sin(i * 2.3f) * 22f; val ey2 = y + 6f + i * 8f
                    col(Color.rgb(0x06, 0x04, 0x10)); oval(ex2 - 5f, ey2 - 3f, ex2 + 5f, ey2 + 3f)
                    col(Color.rgb(0xB8, 0x8A, 0xFF)); circ(ex2, ey2, 1.8f)
                }
                col(Color.argb(190, 0xE8, 0xE0, 0xF4)); oval(x + 20f, y - 44f + bob, x + 34f, y - 24f + bob)
                col(Color.rgb(0x06, 0x04, 0x10))
                oval(x + 23f, y - 38f + bob, x + 26f, y - 32f + bob); oval(x + 28f, y - 38f + bob, x + 31f, y - 32f + bob)
                oval(x + 25f, y - 30f + bob, x + 29f, y - 24f + bob)
                // black tendrils writhing from the gown
                for (s in intArrayOf(-1, 1)) for (i in 0..2) {
                    val sway = sin(t * 3.2f + i * 1.7f + s) * 8f
                    col(Color.argb(220, 0x0E, 0x0A, 0x1E))
                    line(x + s * (18f + i * 8f), y + 30f, x + s * (44f + i * 10f) + sway, y + 52f + i * 4f, 6f - i)
                    col(Color.argb(200, 0x6A, 0x4A, 0x9A)); circ(x + s * (44f + i * 10f) + sway, y + 52f + i * 4f, 3f)
                }
                // cracked face
                col(Color.rgb(0x3A, 0x2E, 0x52))
                line(x - 12f, y - 58f + bob, x - 8f, y - 50f + bob, 1.8f)
                line(x + 11f, y - 56f + bob, x + 7f, y - 48f + bob, 1.8f)
                line(x - 4f, y - 22f + bob, x - 8f, y - 14f + bob, 1.8f)
                // veil wisps + orbiting souls
                for (i in 0..2) {
                    val a = t * 1.4f + i * 2.1f
                    val wx = x + cos(a) * 46f; val wy = y - 14f + sin(a) * 30f + bob
                    col(Color.argb(120, 0xD8, 0xC8, 0xFF)); circ(wx, wy, 7f)
                    col(Color.argb(200, 0xF0, 0xEC, 0xFF)); circ(wx, wy - 1f, 3.5f)
                    col(Color.rgb(0x1A, 0x12, 0x2E)); circ(wx - 1.2f, wy - 1.5f, 0.9f); circ(wx + 1.2f, wy - 1.5f, 0.9f)
                }
            }
        }
        cv.restore()
    }
}
