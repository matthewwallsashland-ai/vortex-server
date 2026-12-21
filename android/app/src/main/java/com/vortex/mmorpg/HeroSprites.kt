package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.cos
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
    fun draw(cv: Canvas, cls: String, x: Float, y: Float, t: Float, flash: Boolean,
             res: Resources, running: Boolean, faceX: Float): Boolean {
        val id = drawableId(cls); if (id == 0) return false
        val bmp = cache.getOrPut(cls) {
            try { BitmapFactory.decodeResource(res, id) } catch (e: Exception) { null }
        } ?: return false
        val baseH = 112f
        val phase = t * 10f
        val hop = if (running) abs(sin(phase)) * 8f else 0f
        val breathe = if (running) 0f else sin(t * 2.4f) * 0.02f
        val squash = if (running) cos(phase * 2f) * 0.045f else 0f
        val h = baseH * (1f + breathe + squash)
        val w = baseH * bmp.width / bmp.height * (1f - breathe * 0.7f - squash * 0.8f)
        val bob = (if (running) 0f else sin(t * 2.2f) * 2.5f) - hop
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        paint.colorFilter = if (flash) LightingColorFilter(0xFFFFFFFF.toInt(), 0xFF888888.toInt())
            else ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
                1.75f, 0f, 0f, 0f, 0f, 0f, 1.75f, 0f, 0f, 0f, 0f, 0f, 1.75f, 0f, 0f, 0f, 0f, 0f, 1f, 0f)))
        cv.save()
        cv.translate(x, y + bob)
        if (running) cv.rotate(sin(phase) * 2.5f)
        cv.scale(if (faceX < 0f) -1f else 1f, 1f)
        cv.drawBitmap(bmp, null, RectF(-w / 2f, -h * 0.78f, w / 2f, h * 0.22f), paint)
        cv.restore()
        return true
    }
}
