package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.sin

/** v8.84: generated painted sprites for monsters/bosses; drawn art is the fallback. */
object MonsterSprites {
    private val cache = HashMap<String, Bitmap?>()
    private fun drawableId(name: String): Int = when (name) {
        "PYRE_TYRANT" -> R.drawable.boss_pyre_tyrant
        "RIME_QUEEN" -> R.drawable.boss_rime_queen
        "DROWNED_KING" -> R.drawable.boss_drowned_king
        "LADY_HOLLOW" -> R.drawable.boss_lady_hollow
        "LICH" -> R.drawable.boss_lich
        "THORNMAW" -> R.drawable.boss_thornmaw
        "GRAVE_COLOSSUS" -> R.drawable.boss_grave_colossus
        "STORM_WYRM" -> R.drawable.boss_storm_wyrm
        "SHADOW_TWIN" -> R.drawable.boss_shadow_twin
        "BROODMOTHER" -> R.drawable.boss_broodmother
        "ELDER_TREANT" -> R.drawable.boss_elder_treant
        "FENRIR" -> R.drawable.boss_fenrir
        "BRAMBLE_QUEEN" -> R.drawable.boss_bramble_queen
        "MIRE_HYDRA" -> R.drawable.boss_mire_hydra
        "HOLLOW_KNIGHT" -> R.drawable.boss_hollow_knight
        "DUSK_DRAGON" -> R.drawable.boss_dusk_dragon
        "FUNGAL_COLOSSUS" -> R.drawable.boss_fungal_colossus
        "GREAT_WITCH" -> R.drawable.boss_great_witch
        "NECROMANCER" -> R.drawable.boss_necromancer
        "SPECTRAL_SERPENT" -> R.drawable.boss_spectral_serpent
        "GRIM_REAPER" -> R.drawable.boss_grim_reaper
        "LICH_KING" -> R.drawable.boss_lich_king
        "BAT_QUEEN" -> R.drawable.boss_bat_queen
        "BONE_DRAGON" -> R.drawable.boss_bone_dragon
        "VOID_HORROR" -> R.drawable.boss_void_horror
        "CUSTOMS" -> R.drawable.mon_customs
        "SHARD" -> R.drawable.mon_shard
        "HOUND" -> R.drawable.mon_hound
        "RAT" -> R.drawable.mon_rat
        "DIREWOLF" -> R.drawable.mon_direwolf
        "FERALDOG" -> R.drawable.mon_feraldog
        "THORNHOUND" -> R.drawable.mon_thornhound
        "ASHHOUND" -> R.drawable.mon_ashhound
        "SCRAPHOUND" -> R.drawable.mon_scraphound
        "BAT" -> R.drawable.mon_bat
        "SKELETON" -> R.drawable.mon_skeleton
        "SKELETON_MAGE" -> R.drawable.mon_skeleton_mage
        "SKELETON_ARCHER" -> R.drawable.mon_skeleton_archer
        "DEMON_SPIDER" -> R.drawable.mon_demon_spider
        "ZOMBIE" -> R.drawable.mon_zombie
        "CORPSE_CROW" -> R.drawable.mon_corpse_crow
        "GHOUL" -> R.drawable.mon_ghoul
        "GHOST" -> R.drawable.mon_ghost
        "PLAGUE_BEARER" -> R.drawable.mon_plague_bearer
        "GRAVE_DIGGER" -> R.drawable.mon_grave_digger
        "BANSHEE" -> R.drawable.mon_banshee
        "WRAITH" -> R.drawable.mon_wraith
        "VAMPIRE" -> R.drawable.mon_vampire
        "BONE_COLOSSUS" -> R.drawable.mon_bone_colossus
        "SAPLING" -> R.drawable.mon_sapling
        "CULTIST" -> R.drawable.mon_cultist
        "GARGOYLE" -> R.drawable.mon_gargoyle
        "WILL_O_WISP" -> R.drawable.mon_will_o_wisp
        "BONE_HOUND" -> R.drawable.mon_bone_hound
        "IMP" -> R.drawable.mon_imp
        "VOID_SPAWN" -> R.drawable.mon_void_spawn
        "MOSSY_TREANT" -> R.drawable.mon_mossy_treant
        "DIRE_BEAR" -> R.drawable.mon_dire_bear
        "SHADOW_PANTHER" -> R.drawable.mon_shadow_panther
        "GIANT_HORNET" -> R.drawable.mon_giant_hornet
        "SPORE_SHROOM" -> R.drawable.mon_spore_shroom
        "FOREST_TROLL" -> R.drawable.mon_forest_troll
        "SPIDERLING" -> R.drawable.mon_spiderling
        "BRIAR_SPRITE" -> R.drawable.mon_briar_sprite
        "MOSS_GOLEM" -> R.drawable.mon_moss_golem
        "MOON_WOLF" -> R.drawable.mon_moon_wolf
        "BOG_HAG" -> R.drawable.mon_bog_hag
        "TIMBER_STAG" -> R.drawable.mon_timber_stag
        else -> 0
    }
    fun handles(name: String) = drawableId(name) != 0
    fun draw(cv: Canvas, name: String, x: Float, y: Float, t: Float, flash: Boolean, res: Resources, big: Boolean): Boolean {
        val id = drawableId(name); if (id == 0) return false
        val bmp = cache.getOrPut(name) {
            try { BitmapFactory.decodeResource(res, id) } catch (e: Exception) { null }
        } ?: return false
        val h = if (big) 215f else 120f
        val w = h * bmp.width / bmp.height
        val bob = sin(t * 2.2f) * 4f
        val aura = Paint(Paint.ANTI_ALIAS_FLAG)
        aura.color = Color.argb(44, 0xB8, 0x98, 0xFF)
        cv.drawCircle(x, y + bob, h * 0.38f, aura)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        if (flash) paint.colorFilter = LightingColorFilter(0xFFFFFFFF.toInt(), 0xFF888888.toInt())
        cv.drawBitmap(bmp, null, RectF(x - w / 2f, y - h * 0.72f + bob, x + w / 2f, y + h * 0.28f + bob), paint)
        return true
    }
}
