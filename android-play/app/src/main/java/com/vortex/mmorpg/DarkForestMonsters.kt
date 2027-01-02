package com.vortex.mmorpg

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin

/**
 * v8.16 + v8.17: Distinct custom Canvas drawings for all 11 Dark Forest monsters,
 * Spiderling adds, and all 8 Dark Forest-exclusive bosses.
 */
object DarkForestMonsters {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rf = RectF()

    fun handles(typeName: String): Boolean = when (typeName) {
        "MOSSY_TREANT", "DIRE_BEAR", "SHADOW_PANTHER", "GIANT_HORNET",
        "SPORE_SHROOM", "FOREST_TROLL", "SPIDERLING", "BROODMOTHER", "ELDER_TREANT",
        "BRIAR_SPRITE", "MOSS_GOLEM", "MOON_WOLF", "BOG_HAG", "TIMBER_STAG",
        "FENRIR", "BRAMBLE_QUEEN", "MIRE_HYDRA", "HOLLOW_KNIGHT", "DUSK_DRAGON", "FUNGAL_COLOSSUS" -> true
        else -> false
    }

    fun draw(
        canvas: Canvas,
        typeName: String,
        x: Float,
        y: Float,
        ex: Float,
        ey: Float,
        t: Float,
        flash: Boolean,
        b65St: Int = 0
    ) {
        p.style = Paint.Style.FILL
        p.shader = null
        val bob = sin(t * 5f) * 2.5f
        val px = -ey
        val py = ex

        when (typeName) {
            "MOSSY_TREANT" -> {
                p.color = Color.argb(95, 0, 0, 0)
                rf.set(x - 28f, y + 6f, x + 28f, y + 24f); canvas.drawOval(rf, p)
                p.color = if (flash) Color.WHITE else Color.rgb(0x4E, 0x3A, 0x26)
                rf.set(x - 18f, y - 28f + bob, x + 18f, y + 14f); canvas.drawRoundRect(rf, 9f, 9f, p)
                p.color = if (flash) Color.WHITE else Color.rgb(0x3B, 0x6B, 0x34)
                canvas.drawCircle(x - 16f, y - 20f + bob, 14f, p)
                canvas.drawCircle(x + 16f, y - 20f + bob, 14f, p)
                canvas.drawCircle(x, y - 34f + bob, 18f, p)
                p.color = Color.rgb(0x58, 0x8E, 0x44)
                canvas.drawCircle(x - 5f, y - 38f + bob, 9f, p)
                p.color = Color.rgb(0xFF, 0xCC, 0x44)
                canvas.drawCircle(x + ex * 6f - 5f, y - 14f + bob, 3.2f, p)
                canvas.drawCircle(x + ex * 6f + 5f, y - 14f + bob, 3.2f, p)
            }
            "DIRE_BEAR" -> {
                p.color = Color.argb(95, 0, 0, 0)
                rf.set(x - 30f, y + 8f, x + 30f, y + 24f); canvas.drawOval(rf, p)
                val bodyCol = if (flash) Color.WHITE else Color.rgb(0x5E, 0x3C, 0x24)
                val darkCol = if (flash) Color.WHITE else Color.rgb(0x3C, 0x24, 0x14)
                p.color = bodyCol
                rf.set(x - 26f, y - 22f + bob, x + 26f, y + 16f); canvas.drawOval(rf, p)
                val hx = x + ex * 16f; val hy = y - 10f + ey * 8f + bob
                p.color = darkCol
                canvas.drawCircle(hx - 10f, hy - 12f, 6f, p)
                canvas.drawCircle(hx + 10f, hy - 12f, 6f, p)
                p.color = bodyCol
                canvas.drawCircle(hx, hy, 15f, p)
                p.color = Color.rgb(0x88, 0x62, 0x44)
                canvas.drawCircle(hx + ex * 7f, hy + 4f, 6f, p)
                p.color = Color.rgb(0xFF, 0x66, 0x44)
                canvas.drawCircle(hx - 4f + ex * 4f, hy - 3f, 2.5f, p)
                canvas.drawCircle(hx + 4f + ex * 4f, hy - 3f, 2.5f, p)
            }
            "SHADOW_PANTHER" -> {
                p.color = Color.argb(85, 0x14, 0x08, 0x22)
                rf.set(x - 24f, y + 6f, x + 24f, y + 18f); canvas.drawOval(rf, p)
                val stride = sin(t * 11f) * 4f
                val bodyCol = if (flash) Color.WHITE else Color.rgb(0x22, 0x1A, 0x32)
                p.style = Paint.Style.STROKE; p.strokeWidth = 5f; p.color = bodyCol
                canvas.drawLine(x - ex * 14f, y, x - ex * 30f + px * stride, y - 10f, p)
                p.style = Paint.Style.FILL
                p.color = bodyCol
                rf.set(x - 22f, y - 12f + bob, x + 22f, y + 10f); canvas.drawOval(rf, p)
                val hx = x + ex * 16f; val hy = y - 8f + ey * 6f + bob
                canvas.drawCircle(hx, hy, 11f, p)
                path.reset(); path.moveTo(hx - 9f, hy - 6f); path.lineTo(hx - 5f, hy - 18f); path.lineTo(hx - 1f, hy - 8f); path.close(); canvas.drawPath(path, p)
                path.reset(); path.moveTo(hx + 9f, hy - 6f); path.lineTo(hx + 5f, hy - 18f); path.lineTo(hx + 1f, hy - 8f); path.close(); canvas.drawPath(path, p)
                p.color = Color.rgb(0xCC, 0x66, 0xFF)
                canvas.drawCircle(hx - 4f + ex * 3f, hy - 2f, 2.6f, p)
                canvas.drawCircle(hx + 4f + ex * 3f, hy - 2f, 2.6f, p)
            }
            "GIANT_HORNET" -> {
                val hover = sin(t * 10f) * 6f - 14f
                p.color = Color.argb(65, 0, 0, 0)
                rf.set(x - 16f, y + 10f, x + 16f, y + 20f); canvas.drawOval(rf, p)
                val wing = sin(t * 28f) * 8f
                p.color = Color.argb(145, 0xEE, 0xF8, 0xFF)
                rf.set(x - 24f, y + hover - 16f + wing, x - 2f, y + hover - 2f + wing); canvas.drawOval(rf, p)
                rf.set(x + 2f, y + hover - 16f - wing, x + 24f, y + hover - 2f - wing); canvas.drawOval(rf, p)
                p.color = if (flash) Color.WHITE else Color.rgb(0xF0, 0xC0, 0x24)
                rf.set(x - 18f, y + hover - 10f, x + 18f, y + hover + 10f); canvas.drawOval(rf, p)
                p.color = Color.rgb(0x1E, 0x1A, 0x14)
                canvas.drawRect(x - 9f, y + hover - 9f, x - 3f, y + hover + 9f, p)
                canvas.drawRect(x + 3f, y + hover - 9f, x + 9f, y + hover + 9f, p)
                p.color = Color.rgb(0x77, 0xFF, 0x44)
                canvas.drawCircle(x - ex * 20f, y + hover + 2f, 3.5f, p)
                p.color = Color.rgb(0xFF, 0x44, 0x33)
                canvas.drawCircle(x + ex * 12f, y + hover - 2f, 3.2f, p)
            }
            "SPORE_SHROOM" -> {
                p.color = Color.argb(85, 0, 0, 0)
                rf.set(x - 22f, y + 6f, x + 22f, y + 20f); canvas.drawOval(rf, p)
                p.color = if (flash) Color.WHITE else Color.rgb(0xD8, 0xD2, 0xC4)
                rf.set(x - 11f, y - 10f + bob, x + 11f, y + 14f); canvas.drawRoundRect(rf, 6f, 6f, p)
                p.color = if (flash) Color.WHITE else Color.rgb(0x66, 0x38, 0x8A)
                rf.set(x - 26f, y - 34f + bob, x + 26f, y - 4f + bob); canvas.drawOval(rf, p)
                p.color = Color.rgb(0x55, 0xEE, 0xDD)
                canvas.drawCircle(x - 11f, y - 22f + bob, 4.5f, p)
                canvas.drawCircle(x + 9f, y - 24f + bob, 5f, p)
                canvas.drawCircle(x, y - 15f + bob, 3.5f, p)
                p.color = Color.rgb(0x22, 0x22, 0x28)
                canvas.drawCircle(x - 4f + ex * 3f, y - 1f + bob, 2.5f, p)
                canvas.drawCircle(x + 4f + ex * 3f, y - 1f + bob, 2.5f, p)
            }
            "FOREST_TROLL" -> {
                p.color = Color.argb(95, 0, 0, 0)
                rf.set(x - 28f, y + 8f, x + 28f, y + 24f); canvas.drawOval(rf, p)
                val skin = if (flash) Color.WHITE else Color.rgb(0x46, 0x7A, 0x3C)
                p.color = skin
                rf.set(x - 22f, y - 26f + bob, x + 22f, y + 14f); canvas.drawRoundRect(rf, 12f, 12f, p)
                canvas.drawCircle(x - 22f, y - 4f + bob, 11f, p)
                canvas.drawCircle(x + 22f, y - 4f + bob, 11f, p)
                p.color = Color.rgb(0x28, 0x4E, 0x22)
                canvas.drawCircle(x, y - 30f + bob, 14f, p)
                p.color = skin
                canvas.drawCircle(x + ex * 4f, y - 24f + bob, 11f, p)
                p.color = Color.rgb(0xEE, 0xEA, 0xD2)
                canvas.drawCircle(x + ex * 6f - 5f, y - 18f + bob, 3f, p)
                canvas.drawCircle(x + ex * 6f + 5f, y - 18f + bob, 3f, p)
                p.color = Color.rgb(0xFF, 0xEE, 0x44)
                canvas.drawCircle(x + ex * 5f - 4f, y - 26f + bob, 2.6f, p)
                canvas.drawCircle(x + ex * 5f + 4f, y - 26f + bob, 2.6f, p)
            }
            "SPIDERLING" -> {
                p.color = Color.argb(70, 0, 0, 0)
                canvas.drawCircle(x, y + 6f, 12f, p)
                p.style = Paint.Style.STROKE; p.strokeWidth = 2.5f; p.color = Color.rgb(0x24, 0x12, 0x30)
                for (i in -1..1) {
                    val wy = sin(t * 14f + i) * 3f
                    canvas.drawLine(x, y, x - 16f, y + i * 7f + wy, p)
                    canvas.drawLine(x, y, x + 16f, y + i * 7f - wy, p)
                }
                p.style = Paint.Style.FILL
                p.color = if (flash) Color.WHITE else Color.rgb(0x4E, 0x28, 0x64)
                canvas.drawCircle(x, y, 10f, p)
                p.color = Color.rgb(0x55, 0xFF, 0x88)
                canvas.drawCircle(x + ex * 5f - 3f, y - 2f, 2f, p)
                canvas.drawCircle(x + ex * 5f + 3f, y - 2f, 2f, p)
            }
            // ---- v8.17: 5 new Dark Forest monsters ----
            "BRIAR_SPRITE" -> {
                val hover = sin(t * 8f) * 5f - 10f
                p.color = Color.argb(60, 0x44, 0xFF, 0x66)
                canvas.drawCircle(x, y + hover, 22f, p)
                val wing = sin(t * 20f) * 5f
                p.color = Color.argb(170, 0x99, 0xFF, 0xAA)
                rf.set(x - 22f, y + hover - 12f + wing, x - 3f, y + hover + 4f + wing); canvas.drawOval(rf, p)
                rf.set(x + 3f, y + hover - 12f - wing, x + 22f, y + hover + 4f - wing); canvas.drawOval(rf, p)
                p.color = if (flash) Color.WHITE else Color.rgb(0x44, 0xCC, 0x55)
                canvas.drawCircle(x, y + hover, 11f, p)
                p.color = Color.rgb(0xEE, 0xFF, 0x88)
                canvas.drawCircle(x + ex * 4f - 3f, y + hover - 2f, 2.2f, p)
                canvas.drawCircle(x + ex * 4f + 3f, y + hover - 2f, 2.2f, p)
            }
            "MOSS_GOLEM" -> {
                p.color = Color.argb(105, 0, 0, 0)
                rf.set(x - 32f, y + 8f, x + 32f, y + 26f); canvas.drawOval(rf, p)
                val rock = if (flash) Color.WHITE else Color.rgb(0x5A, 0x64, 0x60)
                p.color = rock
                rf.set(x - 26f, y - 34f + bob * 0.5f, x + 26f, y + 16f); canvas.drawRoundRect(rf, 10f, 10f, p)
                canvas.drawCircle(x - 24f, y - 8f + bob * 0.5f, 13f, p)
                canvas.drawCircle(x + 24f, y - 8f + bob * 0.5f, 13f, p)
                // Mossy patches + glowing rune eyes
                p.color = Color.rgb(0x36, 0x6E, 0x36)
                canvas.drawCircle(x - 10f, y - 28f, 10f, p)
                canvas.drawCircle(x + 12f, y - 22f, 8f, p)
                p.color = Color.rgb(0x66, 0xFF, 0xCC)
                canvas.drawCircle(x + ex * 6f - 6f, y - 16f, 3.2f, p)
                canvas.drawCircle(x + ex * 6f + 6f, y - 16f, 3.2f, p)
            }
            "MOON_WOLF" -> {
                p.color = Color.argb(85, 0, 0, 0)
                rf.set(x - 24f, y + 6f, x + 24f, y + 18f); canvas.drawOval(rf, p)
                val fur = if (flash) Color.WHITE else Color.rgb(0xB8, 0xC6, 0xDC)
                val mane = if (flash) Color.WHITE else Color.rgb(0x66, 0x76, 0x90)
                p.color = fur
                rf.set(x - 22f, y - 12f + bob, x + 22f, y + 10f); canvas.drawOval(rf, p)
                val hx = x + ex * 16f; val hy = y - 8f + ey * 6f + bob
                p.color = mane; canvas.drawCircle(hx - ex * 4f, hy + 2f, 13f, p)
                p.color = fur; canvas.drawCircle(hx, hy, 11f, p)
                path.reset(); path.moveTo(hx - 8f, hy - 7f); path.lineTo(hx - 5f, hy - 19f); path.lineTo(hx - 1f, hy - 8f); path.close(); canvas.drawPath(path, p)
                path.reset(); path.moveTo(hx + 8f, hy - 7f); path.lineTo(hx + 5f, hy - 19f); path.lineTo(hx + 1f, hy - 8f); path.close(); canvas.drawPath(path, p)
                p.color = Color.rgb(0x88, 0xEE, 0xFF)
                canvas.drawCircle(hx - 3.5f + ex * 3f, hy - 2f, 2.5f, p)
                canvas.drawCircle(hx + 3.5f + ex * 3f, hy - 2f, 2.5f, p)
            }
            "BOG_HAG" -> {
                p.color = Color.argb(85, 0, 0, 0)
                rf.set(x - 22f, y + 8f, x + 22f, y + 20f); canvas.drawOval(rf, p)
                // Tattered swamp cloak
                p.color = if (flash) Color.WHITE else Color.rgb(0x4A, 0x34, 0x58)
                path.reset(); path.moveTo(x, y - 34f + bob); path.lineTo(x - 22f, y + 14f); path.lineTo(x + 22f, y + 14f); path.close()
                canvas.drawPath(path, p)
                // Pointed hood & glowing purple hex orb
                p.color = Color.rgb(0x30, 0x22, 0x3C)
                canvas.drawCircle(x, y - 24f + bob, 11f, p)
                p.color = Color.rgb(0xCC, 0x66, 0xFF)
                canvas.drawCircle(x + ex * 18f, y - 10f + sin(t * 7f) * 4f, 6.5f, p)
                p.color = Color.rgb(0x99, 0xFF, 0x55)
                canvas.drawCircle(x + ex * 4f - 3.5f, y - 24f + bob, 2.2f, p)
                canvas.drawCircle(x + ex * 4f + 3.5f, y - 24f + bob, 2.2f, p)
            }
            "TIMBER_STAG" -> {
                p.color = Color.argb(90, 0, 0, 0)
                rf.set(x - 26f, y + 8f, x + 26f, y + 22f); canvas.drawOval(rf, p)
                val hide = if (flash) Color.WHITE else Color.rgb(0x7A, 0x56, 0x36)
                p.color = hide
                rf.set(x - 24f, y - 16f + bob, x + 24f, y + 12f); canvas.drawOval(rf, p)
                val hx = x + ex * 18f; val hy = y - 16f + ey * 6f + bob
                canvas.drawCircle(hx, hy, 11f, p)
                // Branching antlers
                p.style = Paint.Style.STROKE; p.strokeWidth = 3.5f; p.color = Color.rgb(0xD8, 0xC4, 0x9C)
                canvas.drawLine(hx - 5f, hy - 8f, hx - 16f, hy - 26f, p)
                canvas.drawLine(hx - 11f, hy - 18f, hx - 22f, hy - 20f, p)
                canvas.drawLine(hx + 5f, hy - 8f, hx + 16f, hy - 26f, p)
                canvas.drawLine(hx + 11f, hy - 18f, hx + 22f, hy - 20f, p)
                p.style = Paint.Style.FILL
                p.color = Color.rgb(0x88, 0xFF, 0x99)
                canvas.drawCircle(hx - 3f + ex * 3f, hy - 2f, 2.5f, p)
                canvas.drawCircle(hx + 3f + ex * 3f, hy - 2f, 2.5f, p)
            }
            // ---- v8.16 bosses ----
            "BROODMOTHER" -> {
                val pulse = 1f + sin(t * 4f) * 0.05f
                p.color = Color.argb(115, 0x12, 0x06, 0x1C)
                rf.set(x - 56f, y + 10f, x + 56f, y + 36f); canvas.drawOval(rf, p)
                p.style = Paint.Style.STROKE; p.strokeWidth = 6f; p.strokeCap = Paint.Cap.ROUND
                p.color = if (flash) Color.WHITE else Color.rgb(0x2C, 0x14, 0x3E)
                for (s in listOf(-1f, 1f)) {
                    for (k in 0..3) {
                        val ang = (k - 1.5f) * 0.45f
                        val wig = sin(t * 9f + k * 1.4f + s) * 6f
                        val mx = x + s * 42f + cos(ang) * 14f
                        val my = y - 16f + k * 8f + wig
                        val fx = x + s * 66f
                        val fy = y + (k - 1.5f) * 16f + wig * 0.5f
                        canvas.drawLine(x + s * 16f, y - 4f, mx, my, p)
                        canvas.drawLine(mx, my, fx, fy, p)
                    }
                }
                p.style = Paint.Style.FILL
                p.color = if (flash) Color.WHITE else Color.rgb(0x4C, 0x22, 0x66)
                rf.set(x - 34f * pulse, y - 44f * pulse, x + 34f * pulse, y + 10f * pulse); canvas.drawOval(rf, p)
                p.color = Color.rgb(0x44, 0xEE, 0x88)
                canvas.drawCircle(x, y - 24f, 9f * pulse, p)
                canvas.drawCircle(x - 12f, y - 14f, 4.5f, p)
                canvas.drawCircle(x + 12f, y - 14f, 4.5f, p)
                val hx = x + ex * 22f; val hy = y + 6f + ey * 10f
                p.color = if (flash) Color.WHITE else Color.rgb(0x34, 0x16, 0x48)
                canvas.drawCircle(hx, hy, 20f, p)
                p.color = Color.rgb(0x55, 0xFF, 0x88)
                for (dx in listOf(-8f, -3f, 3f, 8f)) canvas.drawCircle(hx + dx, hy - 4f, 3f, p)
            }
            "ELDER_TREANT" -> {
                p.color = Color.argb(120, 0, 0, 0)
                rf.set(x - 54f, y + 12f, x + 54f, y + 36f); canvas.drawOval(rf, p)
                if (b65St == 2) {
                    p.style = Paint.Style.STROKE; p.strokeWidth = 6f; p.color = Color.argb(200, 0xFF, 0xBB, 0x33)
                    canvas.drawCircle(x, y - 20f, 64f + sin(t * 10f) * 4f, p); p.style = Paint.Style.FILL
                }
                val bark = if (flash) Color.WHITE else Color.rgb(0x46, 0x32, 0x1E)
                p.color = bark
                rf.set(x - 32f, y - 58f + bob, x + 32f, y + 22f); canvas.drawRoundRect(rf, 16f, 16f, p)
                p.style = Paint.Style.STROKE; p.strokeWidth = 12f; p.strokeCap = Paint.Cap.ROUND; p.color = bark
                canvas.drawLine(x - 24f, y - 36f + bob, x - 56f, y - 52f + bob, p)
                canvas.drawLine(x + 24f, y - 36f + bob, x + 56f, y - 52f + bob, p)
                p.style = Paint.Style.FILL
                p.color = if (flash) Color.WHITE else Color.rgb(0x28, 0x56, 0x26)
                canvas.drawCircle(x - 32f, y - 58f + bob, 26f, p); canvas.drawCircle(x + 32f, y - 58f + bob, 26f, p)
                canvas.drawCircle(x, y - 74f + bob, 34f, p)
                p.color = Color.rgb(0xFF, 0xB8, 0x33)
                canvas.drawCircle(x, y - 14f + bob, 6f, p)
                canvas.drawCircle(x + ex * 8f - 9f, y - 36f + bob, 4.5f, p)
                canvas.drawCircle(x + ex * 8f + 9f, y - 36f + bob, 4.5f, p)
            }
            // ---- v8.17: 6 new Dark Forest bosses ----
            "FENRIR" -> {
                p.color = Color.argb(120, 0x0A, 0x0E, 0x18)
                rf.set(x - 54f, y + 10f, x + 54f, y + 34f); canvas.drawOval(rf, p)
                val dark = if (flash) Color.WHITE else Color.rgb(0x28, 0x2E, 0x3E)
                val silver = if (flash) Color.WHITE else Color.rgb(0x98, 0xA8, 0xC4)
                p.color = dark
                rf.set(x - 46f, y - 28f + bob, x + 46f, y + 20f); canvas.drawOval(rf, p)
                // Silver alpha mane & head
                val hx = x + ex * 30f; val hy = y - 16f + ey * 10f + bob
                p.color = silver; canvas.drawCircle(hx - ex * 10f, hy + 2f, 26f, p)
                p.color = dark; canvas.drawCircle(hx, hy, 20f, p)
                path.reset(); path.moveTo(hx - 14f, hy - 12f); path.lineTo(hx - 8f, hy - 34f); path.lineTo(hx - 2f, hy - 14f); path.close(); canvas.drawPath(path, p)
                path.reset(); path.moveTo(hx + 14f, hy - 12f); path.lineTo(hx + 8f, hy - 34f); path.lineTo(hx + 2f, hy - 14f); path.close(); canvas.drawPath(path, p)
                p.color = Color.rgb(0x66, 0xEE, 0xFF)
                canvas.drawCircle(hx - 6f + ex * 6f, hy - 4f, 4.5f, p)
                canvas.drawCircle(hx + 6f + ex * 6f, hy - 4f, 4.5f, p)
            }
            "BRAMBLE_QUEEN" -> {
                p.color = Color.argb(105, 0x1A, 0x08, 0x12)
                rf.set(x - 42f, y + 12f, x + 42f, y + 32f); canvas.drawOval(rf, p)
                // Dark-rose thorny gown
                p.color = if (flash) Color.WHITE else Color.rgb(0x68, 0x1C, 0x3C)
                path.reset(); path.moveTo(x, y - 62f + bob); path.lineTo(x - 36f, y + 22f); path.lineTo(x + 36f, y + 22f); path.close()
                canvas.drawPath(path, p)
                // Bramble vine crown + rose blooms
                p.color = Color.rgb(0x28, 0x5A, 0x2A)
                canvas.drawCircle(x, y - 48f + bob, 19f, p)
                p.color = Color.rgb(0xEE, 0x44, 0x77)
                canvas.drawCircle(x - 14f, y - 56f + bob, 7f, p)
                canvas.drawCircle(x + 14f, y - 56f + bob, 7f, p)
                canvas.drawCircle(x, y - 64f + bob, 8f, p)
                p.color = Color.rgb(0xFF, 0xEE, 0x88)
                canvas.drawCircle(x + ex * 5f - 5f, y - 46f + bob, 3.5f, p)
                canvas.drawCircle(x + ex * 5f + 5f, y - 46f + bob, 3.5f, p)
            }
            "MIRE_HYDRA" -> {
                p.color = Color.argb(115, 0x08, 0x1A, 0x10)
                rf.set(x - 56f, y + 10f, x + 56f, y + 34f); canvas.drawOval(rf, p)
                val body = if (flash) Color.WHITE else Color.rgb(0x28, 0x6E, 0x48)
                val scale = if (flash) Color.WHITE else Color.rgb(0x16, 0x42, 0x2A)
                p.color = body
                rf.set(x - 42f, y - 22f, x + 42f, y + 22f); canvas.drawOval(rf, p)
                // 3 serpentine hydra necks & heads
                for (i in -1..1) {
                    val sway = sin(t * 5.5f + i * 1.6f) * 8f
                    val hx = x + i * 30f + sway + ex * 10f
                    val hy = y - 56f + abs(i) * 10f + bob
                    p.style = Paint.Style.STROKE; p.strokeWidth = 11f; p.strokeCap = Paint.Cap.ROUND; p.color = scale
                    canvas.drawLine(x + i * 14f, y - 8f, hx, hy, p)
                    p.style = Paint.Style.FILL; p.color = body
                    canvas.drawCircle(hx, hy, 14f, p)
                    p.color = Color.rgb(0xAA, 0xFF, 0x44)
                    canvas.drawCircle(hx - 4f, hy - 3f, 3f, p)
                    canvas.drawCircle(hx + 4f, hy - 3f, 3f, p)
                }
            }
            "HOLLOW_KNIGHT" -> {
                p.color = Color.argb(115, 0x0A, 0x18, 0x16)
                rf.set(x - 44f, y + 12f, x + 44f, y + 32f); canvas.drawOval(rf, p)
                if (b65St == 2) {
                    p.style = Paint.Style.STROKE; p.strokeWidth = 6f; p.color = Color.argb(210, 0x66, 0xFF, 0xDD)
                    canvas.drawCircle(x, y - 24f, 58f + sin(t * 10f) * 4f, p); p.style = Paint.Style.FILL
                }
                val armor = if (flash) Color.WHITE else Color.rgb(0x3E, 0x56, 0x52)
                p.color = armor
                rf.set(x - 24f, y - 48f + bob, x + 24f, y + 18f); canvas.drawRoundRect(rf, 10f, 10f, p)
                // Horned spectral helm
                canvas.drawCircle(x, y - 56f + bob, 16f, p)
                p.color = Color.rgb(0x28, 0x64, 0x36)
                canvas.drawCircle(x - 16f, y - 42f + bob, 10f, p)
                // Spectral greatsword
                p.style = Paint.Style.STROKE; p.strokeWidth = 7f; p.color = Color.rgb(0x88, 0xFF, 0xEE)
                canvas.drawLine(x + 22f, y - 10f, x + 22f + ex * 44f, y - 46f + ey * 24f, p)
                p.style = Paint.Style.FILL
                p.color = Color.rgb(0x66, 0xFF, 0xDD)
                canvas.drawCircle(x + ex * 5f - 5f, y - 56f + bob, 3.5f, p)
                canvas.drawCircle(x + ex * 5f + 5f, y - 56f + bob, 3.5f, p)
            }
            "DUSK_DRAGON" -> {
                val flap = sin(t * 7f) * 14f
                p.color = Color.argb(110, 0x10, 0x08, 0x1A)
                rf.set(x - 62f, y + 14f, x + 62f, y + 36f); canvas.drawOval(rf, p)
                val wingCol = if (flash) Color.WHITE else Color.rgb(0x46, 0x24, 0x66)
                val bodyCol = if (flash) Color.WHITE else Color.rgb(0x2E, 0x72, 0x52)
                // Spreading emerald-and-violet wyvern wings
                p.color = wingCol
                path.reset(); path.moveTo(x - 10f, y - 18f); path.lineTo(x - 74f, y - 48f + flap); path.lineTo(x - 48f, y + 6f + flap * 0.5f); path.close(); canvas.drawPath(path, p)
                path.reset(); path.moveTo(x + 10f, y - 18f); path.lineTo(x + 74f, y - 48f + flap); path.lineTo(x + 48f, y + 6f + flap * 0.5f); path.close(); canvas.drawPath(path, p)
                // Dragon body & horned head
                p.color = bodyCol
                rf.set(x - 32f, y - 30f + bob, x + 32f, y + 18f); canvas.drawOval(rf, p)
                val hx = x + ex * 32f; val hy = y - 24f + ey * 10f + bob
                canvas.drawCircle(hx, hy, 18f, p)
                p.color = Color.rgb(0xCC, 0x66, 0xFF)
                canvas.drawCircle(hx - 5f + ex * 5f, hy - 3f, 4f, p)
                canvas.drawCircle(hx + 5f + ex * 5f, hy - 3f, 4f, p)
            }
            "FUNGAL_COLOSSUS" -> {
                p.color = Color.argb(120, 0x08, 0x18, 0x20)
                rf.set(x - 56f, y + 12f, x + 56f, y + 36f); canvas.drawOval(rf, p)
                // Towering pale fungal stalk
                p.color = if (flash) Color.WHITE else Color.rgb(0xCE, 0xC8, 0xB8)
                rf.set(x - 28f, y - 38f + bob, x + 28f, y + 22f); canvas.drawRoundRect(rf, 14f, 14f, p)
                // Massive bioluminescent teal-and-violet cap
                p.color = if (flash) Color.WHITE else Color.rgb(0x52, 0x2E, 0x7A)
                rf.set(x - 60f, y - 92f + bob, x + 60f, y - 26f + bob); canvas.drawOval(rf, p)
                p.color = Color.rgb(0x44, 0xEE, 0xEE)
                canvas.drawCircle(x - 28f, y - 62f + bob, 11f, p)
                canvas.drawCircle(x + 24f, y - 66f + bob, 12f, p)
                canvas.drawCircle(x, y - 48f + bob, 9f, p)
                canvas.drawCircle(x + ex * 6f - 8f, y - 14f + bob, 4.5f, p)
                canvas.drawCircle(x + ex * 6f + 8f, y - 14f + bob, 4.5f, p)
            }
        }
    }

    private fun abs(v: Int): Int = if (v < 0) -v else v
}
