package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF

/** v8.96: painted Graveyard set pieces, brightened 25% to match the map. */
object SetPieces {
    private val cache = HashMap<String, Bitmap?>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    init {
        paint.colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
            1.25f, 0f, 0f, 0f, 0f, 0f, 1.25f, 0f, 0f, 0f, 0f, 0f, 1.25f, 0f, 0f, 0f, 0f, 0f, 1f, 0f)))
    }
    private fun drawableId(key: String): Int = when (key) {
        "reaper" -> R.drawable.set_reaper
        "throne" -> R.drawable.set_throne
        "altar" -> R.drawable.set_altar
        "tower" -> R.drawable.set_tower
        "dragon" -> R.drawable.set_dragon
        "fountain" -> R.drawable.set_fountain
        "hut" -> R.drawable.set_hut
        "cauldron" -> R.drawable.set_cauldron
        "stone" -> R.drawable.set_stone
        "well" -> R.drawable.set_well
        "angel" -> R.drawable.set_angel
        "crypt" -> R.drawable.set_crypt
        "chapel" -> R.drawable.set_chapel
        "bell" -> R.drawable.set_bell
        "gate" -> R.drawable.set_gate
        "gravestone" -> R.drawable.set_gravestone
        "df_world_tree" -> R.drawable.df_world_tree
        "df_cavern" -> R.drawable.df_cavern
        "df_crag" -> R.drawable.df_crag
        "df_bramble" -> R.drawable.df_bramble
        "df_mire" -> R.drawable.df_mire
        "df_keep" -> R.drawable.df_keep
        "df_mushroom_ring" -> R.drawable.df_mushroom_ring
        "df_pine" -> R.drawable.df_pine
        "df_oak" -> R.drawable.df_oak
        "df_pillar" -> R.drawable.df_pillar
        "df_boulder" -> R.drawable.df_boulder
        "df_log" -> R.drawable.df_log
        "df_fern" -> R.drawable.df_fern
        "df_mushroom" -> R.drawable.df_mushroom
        "df_rune_ring" -> R.drawable.df_rune_ring
        "df_well" -> R.drawable.df_well
        "nm_ashen_pillar" -> R.drawable.nm_ashen_pillar
        "nm_frozen_spire" -> R.drawable.nm_frozen_spire
        "nm_sunken_column" -> R.drawable.nm_sunken_column
        "nm_manor_fireplace" -> R.drawable.nm_manor_fireplace
        "nm_manor_stairs" -> R.drawable.nm_manor_stairs
        "nm_manor_table" -> R.drawable.nm_manor_table
        "nm_manor_bookshelf" -> R.drawable.nm_manor_bookshelf
        "nm_manor_armor" -> R.drawable.nm_manor_armor
        "nm_manor_bed" -> R.drawable.nm_manor_bed
        "nm_manor_clock" -> R.drawable.nm_manor_clock
        "nm_manor_piano" -> R.drawable.nm_manor_piano
        "nm_manor_bath" -> R.drawable.nm_manor_bath
        "nm_ashen_throne" -> R.drawable.nm_ashen_throne
        "nm_ashen_dragon" -> R.drawable.nm_ashen_dragon
        "nm_ashen_forge" -> R.drawable.nm_ashen_forge
        "nm_ashen_tree" -> R.drawable.nm_ashen_tree
        "nm_frozen_throne" -> R.drawable.nm_frozen_throne
        "nm_frozen_mammoth" -> R.drawable.nm_frozen_mammoth
        "nm_frozen_crystals" -> R.drawable.nm_frozen_crystals
        "nm_frozen_pine" -> R.drawable.nm_frozen_pine
        "nm_sunken_altar" -> R.drawable.nm_sunken_altar
        "nm_sunken_clam" -> R.drawable.nm_sunken_clam
        "nm_sunken_statue" -> R.drawable.nm_sunken_statue
        "nm_sunken_chest" -> R.drawable.nm_sunken_chest
        else -> 0
    }
    fun keyForShowId(id: Int): String = when (id) {
        Showpieces.REAPER -> "reaper"
        Showpieces.THRONE -> "throne"
        Showpieces.ALTAR -> "altar"
        Showpieces.TOWER -> "tower"
        Showpieces.DRAGON -> "dragon"
        Showpieces.FOUNTAIN -> "fountain"
        Showpieces.HUT -> "hut"
        Showpieces.CAULDRON -> "cauldron"
        else -> "stone"
    }
    /** Draw with base at (x, y), scaled to height h. */
    fun draw(cv: Canvas, key: String, x: Float, y: Float, h: Float, res: Resources): Boolean {
        val id = drawableId(key); if (id == 0) return false
        val bmp = cache.getOrPut(key) {
            try { BitmapFactory.decodeResource(res, id) } catch (e: Exception) { null }
        } ?: return false
        val w = h * bmp.width / bmp.height
        cv.drawBitmap(bmp, null, RectF(x - w / 2f, y - h, x + w / 2f, y), paint)
        return true
    }
}
