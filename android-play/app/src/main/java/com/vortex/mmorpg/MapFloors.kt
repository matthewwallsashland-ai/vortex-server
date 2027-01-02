package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF

/** v8.86: generated painted arena floors, mirror-tiled under the existing walls/props. */
object MapFloors {
    private val cache = HashMap<String, Bitmap?>()
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    // v9.26: The Scar reuses the Ashen floor under a dark violet crater tint
    private val scarPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
            0.55f, 0f, 0.25f, 0f, 8f, 0f, 0.38f, 0.12f, 0f, 0f, 0.35f, 0f, 0.85f, 0f, 22f, 0f, 0f, 0f, 1f, 0f)))
    }
    init { paint.colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
        1.25f, 0f, 0f, 0f, 0f, 0f, 1.25f, 0f, 0f, 0f, 0f, 0f, 1.25f, 0f, 0f, 0f, 0f, 0f, 1f, 0f))) }
    private fun drawableId(m: ArenaMap): Int = when (m) {
        ArenaMap.GRAVEYARD -> R.drawable.floor_graveyard
        ArenaMap.DARK_FOREST -> R.drawable.floor_dark_forest
        ArenaMap.ASHEN_WASTES -> R.drawable.floor_ashen_wastes
        ArenaMap.FROZEN_HOLLOW -> R.drawable.floor_frozen_hollow
        ArenaMap.SUNKEN_RUINS -> R.drawable.floor_sunken_ruins
        ArenaMap.HAUNTED_MANOR -> R.drawable.floor_haunted_manor
        ArenaMap.THE_SCAR -> R.drawable.floor_ashen_wastes   // v9.26 reused, dark violet tint below
        ArenaMap.BASTION_SIEGE -> R.drawable.floor_bastion_siege
        ArenaMap.CROSSROADS_CITADEL -> R.drawable.floor_crossroads_citadel
        ArenaMap.FROSTPEAK_PASS -> R.drawable.floor_frostpeak_pass
        ArenaMap.SUNKEN_TEMPLE -> R.drawable.floor_sunken_temple
        ArenaMap.VOLCANIC_FOUNDRY -> R.drawable.floor_volcanic_foundry
        ArenaMap.MOONLIT_SANCTUM -> R.drawable.floor_moonlit_sanctum
        // v9.72: tinted variants of existing painted floors (see README)
        ArenaMap.THE_HULL -> R.drawable.floor_the_hull
        ArenaMap.CRYSTAL_CAVERNS -> R.drawable.floor_crystal_caverns
        ArenaMap.BLOOD_MIRE -> R.drawable.floor_blood_mire
        ArenaMap.SKY_RUINS -> R.drawable.floor_sky_ruins
        ArenaMap.EMBER_DEPTHS -> R.drawable.floor_ember_depths
        ArenaMap.FROST_KINGS_TOMB -> R.drawable.floor_frost_kings_tomb
        else -> 0
    }
    /** Draw the painted floor over the arena rect, mirror-tiled so seams vanish. Returns false if unavailable. */
    fun draw(cv: Canvas, m: ArenaMap, res: Resources, arenaW: Float, arenaH: Float,
             camX: Float, camY: Float, viewW: Float, viewH: Float): Boolean {
        val id = drawableId(m); if (id == 0) return false
        val bmp = cache.getOrPut(m.name) {
            try { BitmapFactory.decodeResource(res, id) } catch (e: Exception) { null }
        } ?: return false
        val period = 1200f
        val x0 = ((camX - viewW / 2f) / period).toInt() - 1
        val x1 = ((camX + viewW / 2f) / period).toInt() + 1
        val y0 = ((camY - viewH / 2f) / period).toInt() - 1
        val y1 = ((camY + viewH / 2f) / period).toInt() + 1
        for (ty in y0..y1) for (tx in x0..x1) {
            val l = tx * period; val tp = ty * period
            if (l + period < 0f || tp + period < 0f || l > arenaW || tp > arenaH) continue
            cv.save()
            cv.clipRect(maxOf(l, 0f), maxOf(tp, 0f), minOf(l + period, arenaW), minOf(tp + period, arenaH))
            cv.translate(l + period / 2f, tp + period / 2f)
            cv.scale(if (tx % 2 == 0) 1f else -1f, if (ty % 2 == 0) 1f else -1f)
            cv.drawBitmap(bmp, null, RectF(-period / 2f, -period / 2f, period / 2f, period / 2f), if (m == ArenaMap.THE_SCAR) scarPaint else paint)
            cv.restore()
        }
        return true
    }
}
