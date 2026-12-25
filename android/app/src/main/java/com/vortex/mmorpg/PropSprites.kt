package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF

/** v8.90: generated painted scenery props, keyed by SceneryRules kind. */
object PropSprites {
    private val cache = HashMap<Int, Bitmap?>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    init { paint.colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
        1.9f, 0f, 0f, 0f, 18f, 0f, 1.9f, 0f, 0f, 18f, 0f, 0f, 1.9f, 0f, 18f, 0f, 0f, 0f, 1f, 0f))) }
    private fun drawableId(kind: Int): Int = when (kind) {
        0 -> R.drawable.prop_tree
        1 -> R.drawable.prop_great_tree
        2 -> R.drawable.prop_stump
        3 -> R.drawable.prop_log
        4 -> R.drawable.prop_bush
        5 -> R.drawable.prop_thorns
        6 -> R.drawable.prop_rocks
        7 -> R.drawable.prop_boulder
        8 -> R.drawable.prop_bones
        9 -> R.drawable.prop_skulls
        10 -> R.drawable.prop_ribs
        11 -> R.drawable.prop_grave
        12 -> R.drawable.prop_pillar
        13 -> R.drawable.prop_ruin
        14 -> R.drawable.prop_crystal
        15 -> R.drawable.prop_rune
        16 -> R.drawable.prop_mist
        17 -> R.drawable.prop_wisps
        18 -> R.drawable.prop_cracks
        19 -> R.drawable.prop_scorch
        20 -> R.drawable.prop_campfire
        21 -> R.drawable.prop_cart
        22 -> R.drawable.prop_banner
        else -> 0
    }
    /** Draw centred at (0,0) in the caller's translated space, base near y=0. */
    fun draw(cv: Canvas, kind: Int, tall: Boolean, res: Resources): Boolean {
        val id = drawableId(kind); if (id == 0) return false
        val bmp = cache.getOrPut(kind) {
            try { BitmapFactory.decodeResource(res, id) } catch (e: Exception) { null }
        } ?: return false
        val size = if (tall) 200f else 140f   // v9.65: larger + brighter (was 150/96, 1.25x) — dark sprites were invisible on dark floors
        val scale = size / maxOf(bmp.width, bmp.height)
        val w = bmp.width * scale; val h = bmp.height * scale
        cv.drawBitmap(bmp, null, RectF(-w / 2f, -h * 0.82f, w / 2f, h * 0.18f), paint)
        return true
    }
}
