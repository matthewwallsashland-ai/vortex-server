package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Color
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.cos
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
        "EMBER_IMP" -> R.drawable.mon_ember_imp
        "ASH_WRAITH" -> R.drawable.mon_ash_wraith
        "MAGMA_BRUTE" -> R.drawable.mon_magma_brute
        "FROST_WOLF" -> R.drawable.mon_frost_wolf
        "SNOW_GOLEM" -> R.drawable.mon_snow_golem
        "BLIZZARD_BANSHEE" -> R.drawable.mon_blizzard_banshee
        "DROWNED_SAILOR" -> R.drawable.mon_drowned_sailor
        "CORAL_CRAB" -> R.drawable.mon_coral_crab
        "ANGLER_HORROR" -> R.drawable.mon_angler_horror
        "HAUNTED_ARMOR" -> R.drawable.mon_haunted_armor
        "PORCELAIN_DOLL" -> R.drawable.mon_porcelain_doll
        "HEADLESS_BUTLER" -> R.drawable.mon_headless_butler
        "GRAVE_WARDEN" -> R.drawable.mon_grave_warden
        "TOMB_BANSHEE" -> R.drawable.mon_tomb_banshee
        "THORNBACK_BOAR" -> R.drawable.mon_thornback_boar
        "SWAMP_LURKER" -> R.drawable.mon_swamp_lurker
        "CINDER_HOUND" -> R.drawable.mon_cinder_hound
        "OBSIDIAN_GOLEM" -> R.drawable.mon_obsidian_golem
        "YETI" -> R.drawable.mon_yeti
        "ICE_WRAITH" -> R.drawable.mon_ice_wraith
        "TIDECALLER" -> R.drawable.mon_tidecaller
        "PEARL_SIREN" -> R.drawable.mon_pearl_siren
        "CLOCK_HORROR" -> R.drawable.mon_clock_horror
        "MIRROR_GHOST" -> R.drawable.mon_mirror_ghost
        "CRYPT_KEEPER" -> R.drawable.mon_crypt_keeper
        "BONE_CHIMERA" -> R.drawable.mon_bone_chimera
        "SOUL_REAPER" -> R.drawable.mon_soul_reaper
        "DIRE_STAG" -> R.drawable.mon_dire_stag
        "MOSSBACK_TURTLE" -> R.drawable.mon_mossback_turtle
        "NIGHTMARE_UNICORN" -> R.drawable.mon_nightmare_unicorn
        "LAVA_SERPENT" -> R.drawable.mon_lava_serpent
        "FROST_GIANT" -> R.drawable.mon_frost_giant
        "KRAKEN_HORROR" -> R.drawable.mon_kraken_horror
        "HAUNTED_BRIDE" -> R.drawable.mon_haunted_bride
        "GRAVE_TITAN" -> R.drawable.boss_grave_titan
        "ANCIENT_TREANT" -> R.drawable.boss_ancient_treant
        "PHOENIX" -> R.drawable.boss_phoenix
        "GLACIER_DRAGON" -> R.drawable.boss_glacier_dragon
        "LEVIATHAN" -> R.drawable.boss_leviathan
        "VAMPIRE_LORD" -> R.drawable.boss_vampire_lord
        "WORLD_HOLLOW_KING" -> R.drawable.world_hollow_king
        "WORLD_PYRE_GOD" -> R.drawable.world_pyre_god
        "WORLD_FROST_KING" -> R.drawable.world_frost_king
        "WORLD_MIRE_MOTHER" -> R.drawable.world_mire_mother
        "WORLD_SKY_TYRANT" -> R.drawable.world_sky_tyrant
        "WORLD_CRYSTAL_COLOSSUS" -> R.drawable.world_crystal_colossus
        "WORLD_GRAVE_SOVEREIGN" -> R.drawable.world_grave_sovereign
        "WORLD_THORN_EMPEROR" -> R.drawable.world_thorn_emperor
        "WORLD_CINDER_MAW" -> R.drawable.world_cinder_maw
        "WORLD_RIME_BEHEMOTH" -> R.drawable.world_rime_behemoth
        "WORLD_DROWNED_GOD" -> R.drawable.world_drowned_god
        "WORLD_MANOR_DEVOURER" -> R.drawable.world_manor_devourer
        "WORLD_HULLBREAKER" -> R.drawable.world_hullbreaker
        else -> 0
    }
    fun handles(name: String) = drawableId(name) != 0
    fun draw(cv: Canvas, name: String, x: Float, y: Float, t: Float, flash: Boolean, res: Resources, big: Boolean,
             speed: Float = 0f, phase: Float = 0f, face: Float = 1f, lunge: Float = 0f,
             mvx: Float = 0f, mvy: Float = 0f): Boolean {
        val id = drawableId(name); if (id == 0) return false
        val bmp = cache.getOrPut(name) {
            try { BitmapFactory.decodeResource(res, id) } catch (e: Exception) { null }
        } ?: return false
        val baseH = if (big) 215f else 120f
        val moving = (speed * 6f).coerceIn(0f, 1f)          // 0 idle .. 1 full stride
        // hop cycle while moving, gentle breathing while idle
        val hop = abs(sin(phase)) * (if (big) 7f else 10f) * moving
        val breathe = sin(t * 2.4f) * 0.022f * (1f - moving)
        val squash = cos(phase * 2f) * 0.055f * moving       // squash on landing, stretch mid-hop
        val scaleY = 1f + breathe + squash + lunge * 0.10f
        val scaleX = 1f - breathe * 0.7f - squash * 0.8f + lunge * 0.16f
        val h = baseH * scaleY
        val w = baseH * bmp.width / bmp.height * scaleX
        val bob = sin(t * 2.2f) * 3f * (1f - moving) - hop
        val lean = (mvx * 1.6f).coerceIn(-7f, 7f) * moving + sin(phase) * 2.5f * moving
        val lungeX = face * lunge * (if (big) 16f else 11f)
        val aura = Paint(Paint.ANTI_ALIAS_FLAG)
        aura.color = Color.argb(44, 0xB8, 0x98, 0xFF)
        cv.drawCircle(x, y + bob, baseH * 0.38f, aura)
        // ground shadow that shrinks as it hops
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG)
        shadow.color = Color.argb((70 - hop * 3f).toInt().coerceIn(18, 70), 0, 0, 0)
        cv.drawOval(RectF(x - w * 0.34f, y + baseH * 0.24f, x + w * 0.34f, y + baseH * 0.34f), shadow)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        paint.colorFilter = if (flash) LightingColorFilter(0xFFFFFFFF.toInt(), 0xFF888888.toInt())
            else ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
                1.75f, 0f, 0f, 0f, 0f, 0f, 1.75f, 0f, 0f, 0f, 0f, 0f, 1.75f, 0f, 0f, 0f, 0f, 0f, 1f, 0f)))
        cv.save()
        cv.translate(x + lungeX, y + bob)
        cv.rotate(lean)
        cv.scale(face, 1f)   // face movement direction
        cv.drawBitmap(bmp, null, RectF(-w / 2f, -h * 0.72f, w / 2f, h * 0.28f), paint)
        cv.restore()
        return true
    }
}
