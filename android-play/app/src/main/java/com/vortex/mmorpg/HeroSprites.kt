package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** v8.87: generated painted hero class sprites, procedurally animated like the monsters. */
object HeroSprites {
    private val cache = HashMap<String, Bitmap?>()
    private fun drawableId(name: String): Int = when (name) {
        "WARRIOR" -> R.drawable.hero_warrior
        "ROGUE" -> R.drawable.hero_rogue
        "MAGE" -> R.drawable.hero_mage
        "CLERIC" -> R.drawable.hero_cleric
        "NECROMANCER" -> R.drawable.hero_necromancer
        "APPRENTICE" -> R.drawable.hero_apprentice
        "PALADIN" -> R.drawable.hero_paladin
        "DRUID" -> R.drawable.hero_druid
        "RANGER" -> R.drawable.hero_ranger
        "MONK" -> R.drawable.hero_monk
        "BARD" -> R.drawable.hero_bard
        "BERSERKER" -> R.drawable.hero_berserker
        else -> 0
    }

    /**
     * v9.55 outfit tint: a per-channel multiplier from how the picked
     * colours differ from the class defaults. Picking the defaults (or
     * 0 = unset, e.g. a remote player who has not sent colours yet)
     * gives a factor of exactly 1, so the painted art is unchanged;
     * picking other colours shifts the whole sprite toward them, main
     * colour stronger than trim. The exponent keeps it subtle enough
     * that shading, skin and metal stay readable.
     */
    private fun tintFactor(picked: Int, default: Int, strength: Double): FloatArray {
        if (picked == 0 || default == 0 || picked == default) return floatArrayOf(1f, 1f, 1f)
        val p = intArrayOf(Color.red(picked), Color.green(picked), Color.blue(picked))
        val d = intArrayOf(Color.red(default), Color.green(default), Color.blue(default))
        return FloatArray(3) { i ->
            ((p[i] + 24.0) / (d[i] + 24.0)).coerceIn(0.45, 2.2).pow(strength).toFloat()
        }
    }

    fun draw(cv: Canvas, cls: String, x: Float, y: Float, t: Float, flash: Boolean,
             res: Resources, running: Boolean, faceX: Float,
             mainColor: Int = 0, trimColor: Int = 0,
             defaultMain: Int = 0, defaultTrim: Int = 0,
             scale: Float = 1f): Boolean {
        val id = drawableId(cls); if (id == 0) return false
        val bmp = cache.getOrPut(cls) {
            try { BitmapFactory.decodeResource(res, id) } catch (e: Exception) { null }
        } ?: return false
        val baseH = 112f * scale
        val phase = t * 10f
        val hop = if (running) abs(sin(phase)) * 8f * scale else 0f
        val breathe = if (running) 0f else sin(t * 2.4f) * 0.02f
        val squash = if (running) cos(phase * 2f) * 0.045f else 0f
        val h = baseH * (1f + breathe + squash)
        val w = baseH * bmp.width / bmp.height * (1f - breathe * 0.7f - squash * 0.8f)
        val bob = (if (running) 0f else sin(t * 2.2f) * 2.5f * scale) - hop
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        if (flash) {
            paint.colorFilter = LightingColorFilter(0xFFFFFFFF.toInt(), 0xFF888888.toInt())
        } else {
            // v8.87 brighten (1.75x) with the v9.55 outfit tint folded in.
            val mf = tintFactor(mainColor, defaultMain, 0.38)
            val tf = tintFactor(trimColor, defaultTrim, 0.16)
            val r = 1.75f * (mf[0] * tf[0]).coerceIn(0.55f, 1.65f)
            val g = 1.75f * (mf[1] * tf[1]).coerceIn(0.55f, 1.65f)
            val b = 1.75f * (mf[2] * tf[2]).coerceIn(0.55f, 1.65f)
            paint.colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
                r, 0f, 0f, 0f, 0f, 0f, g, 0f, 0f, 0f, 0f, 0f, b, 0f, 0f, 0f, 0f, 0f, 1f, 0f)))
        }
        cv.save()
        cv.translate(x, y + bob)
        if (running) cv.rotate(sin(phase) * 2.5f)
        cv.scale(if (faceX < 0f) -1f else 1f, 1f)
        cv.drawBitmap(bmp, null, RectF(-w / 2f, -h * 0.78f, w / 2f, h * 0.22f), paint)
        cv.restore()
        return true
    }
}
