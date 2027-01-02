package com.vortex.mmorpg

import org.json.JSONArray
import org.json.JSONObject

/** v9.21 player-to-player trade: offer encoding over the existing gm relay (no server change). */
object Trade921 {
    const val MAX_GEAR = 4
    const val MAX_POTIONS = 20
    const val MAX_RUNES = 4          // v9.22
    const val MAX_SCROLLS = 20       // v9.22 total scrolls per offer
    const val MAX_SHARDS = 20        // v9.29 total raw shards per offer
    const val MAX_COINS = 10_000_000 // v9.39 receive cap (a crafted offer cannot mint a fortune)

    class Offer {
        val gearIds = ArrayList<Int>()          // own bag instance ids (local only)
        var gearJson = JSONArray()              // full instances, for the partner / execution
        var coins = 0
        val potions = LinkedHashMap<String, Int>()
        val runeIds = ArrayList<Long>()              // v9.22 own rune ids (local only)
        var runeJson = JSONArray()                   // v9.22 serialized runes, for partner / execution
        val scrolls = LinkedHashMap<String, Int>()   // v9.22 "ENCHANT:rank" -> count
        val shards = LinkedHashMap<String, Int>()    // v9.29 affinity name -> count
        fun isEmpty() = gearIds.isEmpty() && gearJson.length() == 0 && coins <= 0 && potions.values.all { it <= 0 } &&
            runeIds.isEmpty() && runeJson.length() == 0 && scrolls.values.all { it <= 0 } && shards.values.all { it <= 0 }
        fun clear() { gearIds.clear(); gearJson = JSONArray(); coins = 0; potions.clear(); runeIds.clear(); runeJson = JSONArray(); scrolls.clear(); shards.clear() }
    }

    fun gearToJson(g: GearInstance): JSONObject = JSONObject()
        .put("w", if (g.isWeapon) 1 else 0).put("n", g.itemName).put("r", g.rarity)
        .put("lv", g.level).put("set", g.setId).put("shop", g.shopCost)   // v9.77 marker travels with the copy
        .put("af", JSONArray().also { a -> for (p in g.affixes) a.put(JSONArray().put(p.first).put(p.second)) })
        .put("en", JSONArray().also { a -> for (e in g.enchants) a.put(e) })

    fun offerToJson(o: Offer): JSONObject = JSONObject()
        .put("gear", o.gearJson).put("coins", o.coins)
        .put("pot", JSONObject().also { p -> for ((k, v) in o.potions) if (v > 0) p.put(k, v) })
        .put("runes", o.runeJson)
        .put("scrolls", JSONObject().also { p -> for ((k, v) in o.scrolls) if (v > 0) p.put(k, v) })
        .put("shards", JSONObject().also { p -> for ((k, v) in o.shards) if (v > 0) p.put(k, v) })

    fun offerFromJson(j: JSONObject?): Offer {
        val o = Offer(); if (j == null) return o
        val g = j.optJSONArray("gear"); if (g != null) for (i in 0 until minOf(g.length(), MAX_GEAR)) g.optJSONObject(i)?.let { o.gearJson.put(it) }
        o.coins = j.optInt("coins", 0).coerceIn(0, MAX_COINS)   // v9.39
        val p = j.optJSONObject("pot")
        // v9.39: only real potion ids (a crafted "magic9" used to crash the tier-name lookup
        // when the offer was drawn), and MAX_POTIONS across the whole offer, not per kind.
        if (p != null) { var total = 0; val ks = p.keys(); while (ks.hasNext() && total < MAX_POTIONS) { val k = ks.next(); val v = p.optInt(k, 0); if (v > 0 && PotionAlchemyRules.validAny(k)) { val take = minOf(v, MAX_POTIONS - total); o.potions[k] = take; total += take } } }
        val rn = j.optJSONArray("runes")
        if (rn != null) for (i in 0 until minOf(rn.length(), MAX_RUNES)) rn.optString(i).takeIf { it.isNotEmpty() && Rune.parse(it) != null }?.let { o.runeJson.put(it) }
        val sc = j.optJSONObject("scrolls")
        if (sc != null) { var total = 0; val ks = sc.keys(); while (ks.hasNext() && total < MAX_SCROLLS) { val k = ks.next(); val v = sc.optInt(k, 0); if (v > 0 && EnchantRules.parse(k) != null) { val take = minOf(v, MAX_SCROLLS - total); o.scrolls[k] = take; total += take } } }
        val sh = j.optJSONObject("shards")
        if (sh != null) { var total = 0; val ks = sh.keys(); while (ks.hasNext() && total < MAX_SHARDS) { val k = ks.next(); val v = sh.optInt(k, 0); if (v > 0 && Shards925.byName(k) != null) { val take = minOf(v, MAX_SHARDS - total); o.shards[k] = take; total += take } } }
        return o
    }

    fun gearLabel(j: JSONObject): String {
        val name = j.optString("n", "?")
        val label = if (j.optInt("w", 1) == 1) runCatching { Weapon.valueOf(name).label }.getOrNull()
            else runCatching { Armor.valueOf(name).label }.getOrNull()
        val lv = j.optInt("lv", 0)
        return (label ?: name) + (if (lv > 0) " +" + lv else "") + " [" + GearLootRules.rarityName(j.optInt("r", 0)) + "]"
    }

    fun offerLines(o: Offer, potionLabel: (String) -> String, scrollLabel: (String, Int) -> String = { id, r -> id + " " + r }): List<String> {
        val out = ArrayList<String>()
        for (i in 0 until o.gearJson.length()) o.gearJson.optJSONObject(i)?.let { out.add("• " + gearLabel(it)) }
        for (i in 0 until o.runeJson.length()) Rune.parse(o.runeJson.optString(i))?.let { out.add("• " + it.name + " [" + it.tier.label + " rune]") }
        for ((k, v) in o.scrolls) if (v > 0) EnchantRules.parse(k)?.let { out.add("• " + scrollLabel(it.first, it.second) + " scroll x" + v) }
        for ((k, v) in o.shards) if (v > 0 && Shards925.byName(k) != null) out.add("• " + k + " shard x" + v)
        if (o.coins > 0) out.add("• " + o.coins + " coins")
        for ((k, v) in o.potions) if (v > 0) out.add("• " + potionLabel(k) + " x" + v)
        if (out.isEmpty()) out.add("• (nothing yet)")
        return out
    }
}
