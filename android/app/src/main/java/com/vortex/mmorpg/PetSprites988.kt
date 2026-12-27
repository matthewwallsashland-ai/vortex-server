package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.sin

/** v9.88: painted pet sprites (52 species); drawn fallback in GameView. */
object PetSprites988 {
    private val cache = HashMap<String, Bitmap?>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private fun drawableId(id: String): Int = when (id) {
        "bone_pup" -> R.drawable.pet988_bone_pup
        "grave_bat" -> R.drawable.pet988_grave_bat
        "thorn_fox" -> R.drawable.pet988_thorn_fox
        "moss_owl" -> R.drawable.pet988_moss_owl
        "ember_salamander" -> R.drawable.pet988_ember_salamander
        "ash_jackal" -> R.drawable.pet988_ash_jackal
        "frost_wolf_pup" -> R.drawable.pet988_frost_wolf_pup
        "rime_lynx" -> R.drawable.pet988_rime_lynx
        "tide_crab" -> R.drawable.pet988_tide_crab
        "coral_seahorse" -> R.drawable.pet988_coral_seahorse
        "haunted_cat" -> R.drawable.pet988_haunted_cat
        "manor_raven" -> R.drawable.pet988_manor_raven
        "shard_wolf" -> R.drawable.pet988_shard_wolf
        "void_kitten" -> R.drawable.pet988_void_kitten
        "hull_parrot" -> R.drawable.pet988_hull_parrot
        "brass_beetle" -> R.drawable.pet988_brass_beetle
        "crystal_fox" -> R.drawable.pet988_crystal_fox
        "geode_turtle" -> R.drawable.pet988_geode_turtle
        "mire_frog" -> R.drawable.pet988_mire_frog
        "blood_bat" -> R.drawable.pet988_blood_bat
        "sky_griffin" -> R.drawable.pet988_sky_griffin
        "cloud_serpent" -> R.drawable.pet988_cloud_serpent
        "magma_pup" -> R.drawable.pet988_magma_pup
        "ember_phoenix" -> R.drawable.pet988_ember_phoenix
        "frost_dragon" -> R.drawable.pet988_frost_dragon
        "snow_owl" -> R.drawable.pet988_snow_owl
        "crypt_spider" -> R.drawable.pet989_crypt_spider
        "ghost_ferret" -> R.drawable.pet989_ghost_ferret
        "briar_boar" -> R.drawable.pet989_briar_boar
        "moon_moth" -> R.drawable.pet989_moon_moth
        "cinder_scorpion" -> R.drawable.pet989_cinder_scorpion
        "smoke_serpent" -> R.drawable.pet989_smoke_serpent
        "ice_penguin" -> R.drawable.pet989_ice_penguin
        "glacier_yak" -> R.drawable.pet989_glacier_yak
        "pearl_octopus" -> R.drawable.pet989_pearl_octopus
        "lantern_eel" -> R.drawable.pet989_lantern_eel
        "clockwork_mouse" -> R.drawable.pet989_clockwork_mouse
        "gargoyle_pup" -> R.drawable.pet989_gargoyle_pup
        "crater_lizard" -> R.drawable.pet989_crater_lizard
        "star_shardling" -> R.drawable.pet989_star_shardling
        "bilge_rat" -> R.drawable.pet989_bilge_rat
        "rope_monkey" -> R.drawable.pet989_rope_monkey
        "quartz_bunny" -> R.drawable.pet989_quartz_bunny
        "prism_moth" -> R.drawable.pet989_prism_moth
        "thorn_turtle" -> R.drawable.pet989_thorn_turtle
        "leech_whelp" -> R.drawable.pet989_leech_whelp
        "zephyr_hawk" -> R.drawable.pet989_zephyr_hawk
        "thunder_foal" -> R.drawable.pet989_thunder_foal
        "cinder_bat" -> R.drawable.pet989_cinder_bat
        "forge_golem" -> R.drawable.pet989_forge_golem
        "tomb_yeti" -> R.drawable.pet989_tomb_yeti
        "aurora_fox" -> R.drawable.pet989_aurora_fox
        else -> 0
    }

    fun draw(cv: Canvas, id: String, x: Float, y: Float, t: Float, res: Resources,
             face: Float, scale: Float, moving: Float, alpha: Int = 255): Boolean {
        val rid = drawableId(id); if (rid == 0) return false
        val bmp = cache.getOrPut(id) {
            try { BitmapFactory.decodeResource(res, rid) } catch (e: Exception) { null }
        } ?: return false
        val hop = abs(sin(t * 9f)) * 7f * moving.coerceIn(0f, 1f)
        val h = 122f * scale
        val w = h * bmp.width / bmp.height.coerceAtLeast(1)
        val bottom = y + 30f * scale - hop
        paint.alpha = alpha
        cv.save()
        if (face < 0f) cv.scale(-1f, 1f, x, y)
        cv.drawBitmap(bmp, null, RectF(x - w / 2f, bottom - h, x + w / 2f, bottom), paint)
        cv.restore()
        paint.alpha = 255
        return true
    }
}
