package com.vortex.mmorpg

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/** v8.89: generated painted item icons. */
object ItemIcons {
    private val cache = HashMap<String, Bitmap?>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private fun drawableId(key: String): Int = when (key) {
        "weapon_BLADE" -> R.drawable.icon_weapon_blade
        "weapon_DAGGER" -> R.drawable.icon_weapon_dagger
        "weapon_AXE" -> R.drawable.icon_weapon_axe
        "weapon_BLUNT" -> R.drawable.icon_weapon_blunt
        "weapon_POLEARM" -> R.drawable.icon_weapon_polearm
        "weapon_BOW" -> R.drawable.icon_weapon_bow
        "weapon_CROSSBOW" -> R.drawable.icon_weapon_crossbow
        "weapon_STAFF" -> R.drawable.icon_weapon_staff
        "weapon_SHIELD" -> R.drawable.icon_weapon_shield
        "weapon_WHIP" -> R.drawable.icon_weapon_whip
        "weapon_SLING" -> R.drawable.icon_weapon_sling
        "weapon_BLOWGUN" -> R.drawable.icon_weapon_blowgun
        "weapon_RING" -> R.drawable.icon_weapon_ring
        "armor_CHEST" -> R.drawable.icon_armor_chest
        "armor_HELM" -> R.drawable.icon_armor_helm
        "armor_GLOVES" -> R.drawable.icon_armor_gloves
        "armor_LEGS" -> R.drawable.icon_armor_legs
        "armor_BOOTS" -> R.drawable.icon_armor_boots
        "armor_CLOAK" -> R.drawable.icon_armor_cloak
        "armor_SHIELD" -> R.drawable.icon_armor_shield
        "potion_heal" -> R.drawable.icon_potion_heal
        "potion_might" -> R.drawable.icon_potion_might
        "potion_swift" -> R.drawable.icon_potion_swift
        "potion_stone" -> R.drawable.icon_potion_stone
        "rune_SPELL" -> R.drawable.icon_rune_spell
        "rune_SKILL" -> R.drawable.icon_rune_skill
        "rune_COMBO" -> R.drawable.icon_rune_combo
        "rune_WEAPON" -> R.drawable.icon_rune_weapon
        "rune_ARMOR" -> R.drawable.icon_rune_armor
        "rune_ELEMENT" -> R.drawable.icon_rune_element
        "rune_CLASS" -> R.drawable.icon_rune_class
        "coins" -> R.drawable.icon_coins
        "school_Force" -> R.drawable.icon_school_force
        "school_Radiant" -> R.drawable.icon_school_radiant
        "school_Necrotic" -> R.drawable.icon_school_necrotic
        "school_Ember" -> R.drawable.icon_school_ember
        "school_Frost" -> R.drawable.icon_school_frost
        "school_Storm" -> R.drawable.icon_school_storm
        "school_Arcane" -> R.drawable.icon_school_arcane
        "school_Venom" -> R.drawable.icon_school_venom
        "school_Earth" -> R.drawable.icon_school_earth
        "school_Void" -> R.drawable.icon_school_void
        "school_Summoning" -> R.drawable.icon_school_summoning
        "school_Martial" -> R.drawable.icon_school_martial
        else -> 0
    }
    fun draw(cv: Canvas, key: String, cx: Float, cy: Float, size: Float, res: Resources): Boolean {
        val id = drawableId(key); if (id == 0) return false
        val bmp = cache.getOrPut(key) {
            try { BitmapFactory.decodeResource(res, id) } catch (e: Exception) { null }
        } ?: return false
        val scale = size / maxOf(bmp.width, bmp.height)
        val w = bmp.width * scale; val h = bmp.height * scale
        cv.drawBitmap(bmp, null, RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f), paint)
        return true
    }
}
