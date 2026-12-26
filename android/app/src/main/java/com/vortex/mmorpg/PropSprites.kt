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

    // v9.81: 39 map-matched props, 3 per PvM map (order = SparseProps964).
    private val mapPaint981 = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
            1.18f, 0f, 0f, 0f, 8f, 0f, 1.18f, 0f, 0f, 8f, 0f, 0f, 1.18f, 0f, 8f, 0f, 0f, 0f, 1f, 0f)))
    }
    private val mapDrawables981 = intArrayOf(
        R.drawable.prop981_graveyard_tomb,
        R.drawable.prop981_graveyard_tree,
        R.drawable.prop981_graveyard_lantern,
        R.drawable.prop981_forest_pine,
        R.drawable.prop981_forest_boulder,
        R.drawable.prop981_forest_mushroom,
        R.drawable.prop981_ashen_tree,
        R.drawable.prop981_ashen_spire,
        R.drawable.prop981_ashen_crystal,
        R.drawable.prop981_frozen_spire,
        R.drawable.prop981_frozen_pine,
        R.drawable.prop981_frozen_boulder,
        R.drawable.prop981_sunken_pillar,
        R.drawable.prop981_sunken_statue,
        R.drawable.prop981_sunken_shell,
        R.drawable.prop981_manor_clock,
        R.drawable.prop981_manor_armor,
        R.drawable.prop981_manor_candelabra,
        R.drawable.prop981_scar_shard,
        R.drawable.prop981_scar_rock,
        R.drawable.prop981_scar_ribs,
        R.drawable.prop981_hull_mast,
        R.drawable.prop981_hull_cargo,
        R.drawable.prop981_hull_engine,
        R.drawable.prop981_crystal_cluster,
        R.drawable.prop981_crystal_geode,
        R.drawable.prop981_crystal_pillar,
        R.drawable.prop981_mire_cypress,
        R.drawable.prop981_mire_reeds,
        R.drawable.prop981_mire_idol,
        R.drawable.prop981_sky_pillar,
        R.drawable.prop981_sky_rock,
        R.drawable.prop981_sky_banner,
        R.drawable.prop981_ember_spire,
        R.drawable.prop981_ember_anvil,
        R.drawable.prop981_ember_crystal,
        R.drawable.prop981_tomb_sarcophagus,
        R.drawable.prop981_tomb_grave,
        R.drawable.prop981_tomb_statue)
    /** Draw a map prop at its assigned height, base at y=0. Square canvas,
     *  content bottom at 248/256, so the box is offset to land the base. */
    fun drawMapProp981(cv: Canvas, sprite: Int, height: Float, res: Resources): Boolean {
        if (sprite !in mapDrawables981.indices) return false
        val bmp = cache.getOrPut(1000 + sprite) {
            try { BitmapFactory.decodeResource(res, mapDrawables981[sprite]) } catch (e: Exception) { null }
        } ?: return false
        cv.drawBitmap(bmp, null, RectF(-height / 2f, -height * 0.97f, height / 2f, height * 0.03f), mapPaint981)
        return true
    }
}
