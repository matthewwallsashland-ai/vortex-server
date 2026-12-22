package com.vortex.mmorpg

import org.json.JSONArray
import org.json.JSONObject

/** v9.21 player-to-player trade: offer encoding over the existing gm relay (no server change). */
object Trade921 {
    const val MAX_GEAR = 4
    const val MAX_POTIONS = 20

    class Offer {
        val gearIds = ArrayList<Int>()          // own bag instance ids (local only)
        var gearJson = JSONArray()              // full instances, for the partner / execution
        var coins = 0
        val potions = LinkedHashMap<String, Int>()
        fun isEmpty() = gearIds.isEmpty() && gearJson.length() == 0 && coins <= 0 && potions.values.all { it <= 0 }
        fun clear() { gearIds.clear(); gearJson = JSONArray(); coins = 0; potions.clear() }
    }

    fun gearToJson(g: GearInstance): JSONObject = JSONObject()
        .put("w", if (g.isWeapon) 1 else 0).put("n", g.itemName).put("r", g.rarity)
        .put("lv", g.level).put("set", g.setId)
        .put("af", JSONArray().also { a -> for (p in g.affixes) a.put(JSONArray().put(p.first).put(p.second)) })
        .put("en", JSONArray().also { a -> for (e in g.enchants) a.put(e) })

    fun offerToJson(o: Offer): JSONObject = JSONObject()
        .put("gear", o.gearJson).put("coins", o.coins)
        .put("pot", JSONObject().also { p -> for ((k, v) in o.potions) if (v > 0) p.put(k, v) })

    fun offerFromJson(j: JSONObject?): Offer {
        val o = Offer(); if (j == null) return o
        val g = j.optJSONArray("gear"); if (g != null) for (i in 0 until minOf(g.length(), MAX_GEAR)) g.optJSONObject(i)?.let { o.gearJson.put(it) }
        o.coins = j.optInt("coins", 0).coerceAtLeast(0)
        val p = j.optJSONObject("pot")
        if (p != null) { val ks = p.keys(); while (ks.hasNext()) { val k = ks.next(); val v = p.optInt(k, 0); if (v > 0) o.potions[k] = minOf(v, MAX_POTIONS) } }
        return o
    }

    fun gearLabel(j: JSONObject): String {
        val name = j.optString("n", "?")
        val label = if (j.optInt("w", 1) == 1) runCatching { Weapon.valueOf(name).label }.getOrNull()
            else runCatching { Armor.valueOf(name).label }.getOrNull()
        val lv = j.optInt("lv", 0)
        return (label ?: name) + (if (lv > 0) " +" + lv else "") + " [" + GearLootRules.rarityName(j.optInt("r", 0)) + "]"
    }

    fun offerLines(o: Offer, potionLabel: (String) -> String): List<String> {
        val out = ArrayList<String>()
        for (i in 0 until o.gearJson.length()) o.gearJson.optJSONObject(i)?.let { out.add("• " + gearLabel(it)) }
        if (o.coins > 0) out.add("• " + o.coins + " coins")
        for ((k, v) in o.potions) if (v > 0) out.add("• " + potionLabel(k) + " x" + v)
        if (out.isEmpty()) out.add("• (nothing yet)")
        return out
    }
}
