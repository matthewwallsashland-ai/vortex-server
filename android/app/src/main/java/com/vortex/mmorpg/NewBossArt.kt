package com.vortex.mmorpg

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin

/** v8.81: hand-drawn art for the four new-map bosses (they were generic blobs). */
object NewBossArt {
    fun handles(name: String) = name == "PYRE_TYRANT" || name == "RIME_QUEEN" ||
        name == "DROWNED_KING" || name == "LADY_HOLLOW"

    fun draw(cv: Canvas, name: String, x: Float, y: Float, t: Float, flash: Boolean) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        fun col(c: Int) { p.color = if (flash) Color.WHITE else c }
        fun tri(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
            val path = Path(); path.moveTo(x1, y1); path.lineTo(x2, y2); path.lineTo(x3, y3); path.close()
            p.style = Paint.Style.FILL; cv.drawPath(path, p)
        }
        fun circ(cx: Float, cy: Float, r: Float) { p.style = Paint.Style.FILL; cv.drawCircle(cx, cy, r, p) }
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, w: Float) {
            p.style = Paint.Style.STROKE; p.strokeWidth = w; p.strokeCap = Paint.Cap.ROUND; cv.drawLine(x1, y1, x2, y2, p)
        }
        val bob = sin(t * 2.2f) * 3f
        when (name) {
            "PYRE_TYRANT" -> {
                // flame crown
                for (i in -2..2) {
                    val fx = x + i * 13f; val fh = 34f - kotlin.math.abs(i) * 6f + sin(t * 9f + i * 1.7f) * 6f
                    col(Color.rgb(0xFF, 0x8A, 0x2A)); tri(fx - 8f, y - 44f + bob, fx + 8f, y - 44f + bob, fx, y - 44f - fh + bob)
                    col(Color.rgb(0xFF, 0xD8, 0x55)); tri(fx - 4f, y - 44f + bob, fx + 4f, y - 44f + bob, fx, y - 44f - fh * 0.55f + bob)
                }
                // horns
                col(Color.rgb(0x2A, 0x18, 0x10))
                tri(x - 20f, y - 38f + bob, x - 46f, y - 62f + bob, x - 12f, y - 24f + bob)
                tri(x + 20f, y - 38f + bob, x + 46f, y - 62f + bob, x + 12f, y - 24f + bob)
                // obsidian body: broad shoulders tapering down
                col(Color.rgb(0x33, 0x1C, 0x14))
                val body = Path()
                body.moveTo(x - 38f, y - 18f + bob); body.lineTo(x + 38f, y - 18f + bob)
                body.lineTo(x + 24f, y + 38f); body.lineTo(x - 24f, y + 38f); body.close()
                p.style = Paint.Style.FILL; cv.drawPath(body, p)
                // lava cracks
                col(Color.rgb(0xFF, 0x6A, 0x1A))
                line(x - 24f, y + 2f + bob, x - 6f, y + 14f + bob, 4f)
                line(x - 6f, y + 14f + bob, x - 14f, y + 30f, 3f)
                line(x + 22f, y - 4f + bob, x + 8f, y + 10f + bob, 4f)
                line(x + 8f, y + 10f + bob, x + 16f, y + 28f, 3f)
                // molten core
                val pulse = 0.75f + 0.25f * sin(t * 5f)
                col(Color.argb((200 * pulse).toInt(), 0xFF, 0x9A, 0x2A)); circ(x, y + 8f + bob, 13f)
                col(Color.rgb(0xFF, 0xE8, 0x88)); circ(x, y + 8f + bob, 6f)
                // head + burning eyes + fanged jaw
                col(Color.rgb(0x40, 0x24, 0x18)); circ(x, y - 34f + bob, 21f)
                col(Color.rgb(0xFF, 0xC8, 0x33)); circ(x - 8f, y - 37f + bob, 3.5f); circ(x + 8f, y - 37f + bob, 3.5f)
                col(Color.rgb(0xFF, 0xF2, 0xD8))
                tri(x - 10f, y - 24f + bob, x - 5f, y - 24f + bob, x - 7.5f, y - 16f + bob)
                tri(x + 5f, y - 24f + bob, x + 10f, y - 24f + bob, x + 7.5f, y - 16f + bob)
                // clawed arms
                col(Color.rgb(0x33, 0x1C, 0x14))
                line(x - 36f, y - 12f + bob, x - 52f, y + 18f, 13f)
                line(x + 36f, y - 12f + bob, x + 52f, y + 18f, 13f)
                col(Color.rgb(0xE8, 0xD8, 0xC0))
                for (s in intArrayOf(-1, 1)) for (i in 0..2)
                    tri(x + s * 52f + (i - 1) * 7f, y + 20f, x + s * 52f + (i - 1) * 7f + 4f, y + 20f, x + s * 52f + (i - 1) * 7f + 2f, y + 32f)
            }
            "RIME_QUEEN" -> {
                // ice gown
                col(Color.rgb(0x7A, 0xC8, 0xE8))
                val gown = Path()
                gown.moveTo(x, y - 26f + bob); gown.lineTo(x + 36f, y + 40f); gown.lineTo(x - 36f, y + 40f); gown.close()
                p.style = Paint.Style.FILL; cv.drawPath(gown, p)
                col(Color.rgb(0xB8, 0xEC, 0xFF))
                val inner = Path()
                inner.moveTo(x, y - 22f + bob); inner.lineTo(x + 20f, y + 40f); inner.lineTo(x - 20f, y + 40f); inner.close()
                cv.drawPath(inner, p)
                // frost sparkles on the gown
                col(Color.WHITE)
                for (i in 0..5) {
                    val sx = x + sin(i * 2.4f) * 20f; val sy = y + 2f + i * 6f
                    if (sin(t * 3f + i * 1.3f) > 0f) circ(sx, sy, 2f)
                }
                // arms out, frost at fingertips
                col(Color.rgb(0xD8, 0xF2, 0xFF))
                line(x - 8f, y - 18f + bob, x - 38f, y + 2f + bob, 8f)
                line(x + 8f, y - 18f + bob, x + 38f, y + 2f + bob, 8f)
                col(Color.argb(160, 0xB8, 0xEC, 0xFF)); circ(x - 42f, y + 4f + bob, 8f); circ(x + 42f, y + 4f + bob, 8f)
                // pale face, long white hair
                col(Color.rgb(0xEE, 0xF6, 0xFF))
                val hair = Path()
                hair.moveTo(x - 17f, y - 52f + bob); hair.lineTo(x + 17f, y - 52f + bob)
                hair.lineTo(x + 22f, y - 6f + bob); hair.lineTo(x - 22f, y - 6f + bob); hair.close()
                cv.drawPath(hair, p)
                col(Color.rgb(0xF2, 0xFA, 0xFF)); circ(x, y - 40f + bob, 15f)
                col(Color.rgb(0x2A, 0x6A, 0x9A)); circ(x - 5.5f, y - 41f + bob, 2.6f); circ(x + 5.5f, y - 41f + bob, 2.6f)
                col(Color.rgb(0x7A, 0xB8, 0xD8)); line(x - 3f, y - 32f + bob, x + 3f, y - 32f + bob, 2.5f)
                // ice crown spikes
                for (i in -2..2) {
                    val cx = x + i * 8f; val ch = 26f - kotlin.math.abs(i) * 5f
                    col(Color.rgb(0x9A, 0xDC, 0xF8)); tri(cx - 4.5f, y - 52f + bob, cx + 4.5f, y - 52f + bob, cx, y - 52f - ch + bob)
                    col(Color.WHITE); tri(cx - 2f, y - 52f + bob, cx + 2f, y - 52f + bob, cx, y - 52f - ch * 0.6f + bob)
                }
                col(Color.rgb(0x55, 0xC8, 0xFF)); circ(x, y - 50f + bob, 3.5f)
            }
            "DROWNED_KING" -> {
                // waterlogged robe
                col(Color.rgb(0x14, 0x44, 0x44))
                val robe = Path()
                robe.moveTo(x - 30f, y - 16f + bob); robe.lineTo(x + 30f, y - 16f + bob)
                robe.lineTo(x + 36f, y + 40f); robe.lineTo(x - 36f, y + 40f); robe.close()
                p.style = Paint.Style.FILL; cv.drawPath(robe, p)
                col(Color.rgb(0x1E, 0x5E, 0x58))
                val inner = Path()
                inner.moveTo(x - 16f, y - 14f + bob); inner.lineTo(x + 16f, y - 14f + bob)
                inner.lineTo(x + 20f, y + 40f); inner.lineTo(x - 20f, y + 40f); inner.close()
                cv.drawPath(inner, p)
                // barnacles + drips
                col(Color.rgb(0xC8, 0xD8, 0xC8))
                circ(x - 24f, y + 16f, 4f); circ(x - 17f, y + 22f, 3f); circ(x + 26f, y + 26f, 4f)
                col(Color.argb(190, 0x88, 0xE8, 0xE0))
                for (i in 0..2) {
                    val dx = x - 22f + i * 22f; val dy = y + 42f + ((t * 26f + i * 13f) % 16f)
                    circ(dx, dy, 2.6f)
                }
                // trident in right hand
                col(Color.rgb(0x8A, 0x7A, 0x3A)); line(x + 44f, y + 34f, x + 44f, y - 44f + bob, 5f)
                col(Color.rgb(0xC8, 0xB8, 0x55))
                for (i in -1..1) {
                    line(x + 44f + i * 11f, y - 34f + bob, x + 44f + i * 11f, y - 56f + bob, 4f)
                    tri(x + 44f + i * 11f - 4f, y - 54f + bob, x + 44f + i * 11f + 4f, y - 54f + bob, x + 44f + i * 11f, y - 66f + bob)
                }
                line(x + 33f, y - 34f + bob, x + 55f, y - 34f + bob, 4f)
                col(Color.rgb(0x6A, 0xC8, 0xA8)); circ(x + 38f, y + 6f + bob, 8f)   // hand on shaft
                // drowned face + seaweed beard
                col(Color.rgb(0x8A, 0xC8, 0xB0)); circ(x, y - 36f + bob, 19f)
                col(Color.rgb(0x2E, 0x6A, 0x3A))
                for (i in -2..2) {
                    val bx = x + i * 7f; val sway = sin(t * 2.5f + i) * 3f
                    line(bx, y - 24f + bob, bx + sway, y + 2f + bob - kotlin.math.abs(i) * 3f, 5f)
                }
                col(Color.rgb(0x0E, 0x2E, 0x2A)); circ(x - 7f, y - 39f + bob, 3.2f); circ(x + 7f, y - 39f + bob, 3.2f)
                col(Color.rgb(0x55, 0xFF, 0xE0)); circ(x - 7f, y - 39f + bob, 1.4f); circ(x + 7f, y - 39f + bob, 1.4f)
                // tarnished crown, tilted
                cv.save(); cv.rotate(-8f, x, y - 52f + bob)
                col(Color.rgb(0xB8, 0x9A, 0x3A))
                p.style = Paint.Style.FILL; cv.drawRect(RectF(x - 19f, y - 58f + bob, x + 19f, y - 48f + bob), p)
                for (i in -1..1) tri(x + i * 13f - 5f, y - 58f + bob, x + i * 13f + 5f, y - 58f + bob, x + i * 13f, y - 72f + bob)
                col(Color.rgb(0x2A, 0xB8, 0xA8)); circ(x, y - 53f + bob, 3.5f)
                cv.restore()
            }
            else -> {   // LADY_HOLLOW
                // tattered ghost gown, translucent, wavy hem
                col(Color.argb(205, 0xC8, 0xB8, 0xE8))
                val gown = Path()
                gown.moveTo(x, y - 30f + bob)
                gown.lineTo(x + 30f, y + 34f)
                for (i in 3 downTo -3) {
                    val hx = x + i * 9f; val hy = y + 34f + sin(t * 3f + i * 1.4f) * 6f + (if (i % 2 == 0) 8f else 0f)
                    gown.lineTo(hx, hy)
                }
                gown.lineTo(x - 30f, y + 34f); gown.close()
                p.style = Paint.Style.FILL; cv.drawPath(gown, p)
                col(Color.argb(150, 0xE8, 0xE0, 0xFF))
                val inner = Path()
                inner.moveTo(x, y - 26f + bob); inner.lineTo(x + 16f, y + 32f); inner.lineTo(x - 16f, y + 32f); inner.close()
                cv.drawPath(inner, p)
                // long arms reaching out, claw fingers
                col(Color.argb(215, 0xD8, 0xC8, 0xF0))
                line(x - 8f, y - 20f + bob, x - 42f, y - 2f + bob, 8f)
                line(x + 8f, y - 20f + bob, x + 42f, y - 2f + bob, 8f)
                for (s in intArrayOf(-1, 1)) for (i in 0..2)
                    line(x + s * 42f, y - 2f + bob, x + s * (52f + i * 2f), y + 4f + i * 5f + bob, 3f)
                // dark hair mass + pale hollow face
                col(Color.rgb(0x24, 0x18, 0x38))
                val hair = Path()
                hair.moveTo(x - 20f, y - 58f + bob); hair.lineTo(x + 20f, y - 58f + bob)
                hair.lineTo(x + 26f, y + 6f + bob); hair.lineTo(x - 26f, y + 6f + bob); hair.close()
                cv.drawPath(hair, p)
                col(Color.rgb(0xF0, 0xEC, 0xF8))
                p.style = Paint.Style.FILL
                cv.drawOval(RectF(x - 13f, y - 58f + bob, x + 13f, y - 24f + bob), p)
                // hollow black eyes + open mouth
                col(Color.rgb(0x0A, 0x06, 0x14))
                cv.drawOval(RectF(x - 9f, y - 48f + bob, x - 2f, y - 37f + bob), p)
                cv.drawOval(RectF(x + 2f, y - 48f + bob, x + 9f, y - 37f + bob), p)
                cv.drawOval(RectF(x - 4.5f, y - 33f + bob, x + 4.5f, y - 22f + bob), p)
                // veil wisps drifting
                col(Color.argb(110, 0xD8, 0xC8, 0xFF))
                for (i in 0..2) {
                    val wx = x + sin(t * 1.6f + i * 2.1f) * 34f; val wy = y - 20f + i * 22f + cos(t * 2f + i) * 5f
                    circ(wx, wy, 6f - i)
                }
            }
        }
    }
}
