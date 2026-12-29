package com.vortex.mmorpg

/**
 * v9.95: the Vault — 100 storage slots (v10.17: back to 100) for anything the hero can carry.
 * v10.18: overflow-safe — a save over the cap (e.g. filled under v10.16's 150)
 * loads and re-saves in full; deposits stay blocked until back under the cap.
 * gear copies, runes, enchantment scrolls, raw shards and potions
 * (including Mixed Elixirs). Every single item takes one slot, stackables
 * included, so a stack of 10 shards fills 10 slots.
 *
 * An entry is a kind plus the item's own saved form as the payload:
 * gear uses GearLootRules.encode of the one copy, a rune uses
 * Rune.serialize, a scroll its "ID:rank" code, a shard its affinity name
 * and a potion its potion id. That way a stored copy keeps its rarity,
 * affixes, Blacksmith level, enchantments, set and shop cost exactly.
 *
 * Saved form: one entry per line, "KIND<TAB>payload", with %, tab and
 * newline escaped in the payload. Pure data, no Android types.
 */
object Vault995 {
    const val CAP = 100   // v10.17: back to 100

    const val GEAR = "GEAR"
    const val RUNE = "RUNE"
    const val SCROLL = "SCROLL"
    const val SHARD = "SHARD"
    const val POTION = "POTION"

    val KINDS = listOf(GEAR, RUNE, SCROLL, SHARD, POTION)

    class Entry(val kind: String, val payload: String)

    private fun esc(s: String): String =
        s.replace("%", "%25").replace("\t", "%09").replace("\n", "%0A").replace("\r", "%0D")

    private fun unesc(s: String): String =
        s.replace("%0D", "\r").replace("%0A", "\n").replace("%09", "\t").replace("%25", "%")

    /** Encode every entry, including any over-cap overflow (v10.18: never truncate on save). */
    fun encode(list: List<Entry>): String =
        list.joinToString("\n") { it.kind + "\t" + esc(it.payload) }

    /** Decode a saved vault. Unknown kinds and blank payloads are dropped; over-cap saves load in full (v10.18). */
    fun decode(s: String?): MutableList<Entry> {
        val out = ArrayList<Entry>()
        if (s.isNullOrEmpty()) return out
        for (line in s.split("\n")) {
            val i = line.indexOf('\t')
            if (i <= 0) continue
            val kind = line.substring(0, i)
            if (kind !in KINDS) continue
            val payload = unesc(line.substring(i + 1))
            if (payload.isEmpty()) continue
            out.add(Entry(kind, payload))
        }
        return out
    }
}
