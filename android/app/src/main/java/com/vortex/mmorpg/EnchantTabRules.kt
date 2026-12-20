package com.vortex.mmorpg

/**
 * v8.51 Backpack ENCHANTS tab: grouping identical scrolls, sorting, target filters and the
 * same-scroll 3-for-1 upgrade. Pure data and math, no Android types. Works on the saved
 * scroll codes ("KEEN:2") without changing the save format.
 */
object EnchantTabRules {
    const val FILTER_ALL = 0
    const val FILTER_WEAPON = 1
    const val FILTER_ARMOR = 2
    const val FILTER_SHIELD = 3
    const val FILTER_FOCUS = 4
    val FILTER_LABELS = listOf("ALL", "WEAPON", "ARMOR", "SHIELD", "FOCUS")

    const val SORT_RANK = 0
    const val SORT_TARGET = 1
    const val SORT_NAME = 2
    val SORT_LABELS = listOf("RANK ↓", "TARGET", "NAME")

    fun nextSort(s: Int) = (s.coerceIn(0, 2) + 1) % 3

    class Group(val id: String, val rank: Int, val idx: Int, val count: Int)

    private fun kindOf(id: String) = EnchantRules.byId(id)?.kind
    fun kindOrder(id: String) = when (kindOf(id)) {
        EnchantKind.WEAPON -> 0; EnchantKind.ARMOR -> 1; EnchantKind.SHIELD -> 2; EnchantKind.FOCUS -> 3; null -> 4
    }
    fun matchesFilter(id: String, filter: Int): Boolean = when (filter) {
        FILTER_WEAPON -> kindOf(id) == EnchantKind.WEAPON
        FILTER_ARMOR -> kindOf(id) == EnchantKind.ARMOR
        FILTER_SHIELD -> kindOf(id) == EnchantKind.SHIELD
        FILTER_FOCUS -> kindOf(id) == EnchantKind.FOCUS
        else -> EnchantRules.byId(id) != null
    }

    /** Group identical scrolls (same id and rank). [idx] is the first real index in [scrolls]. */
    fun groups(scrolls: List<String>, filter: Int, sort: Int): List<Group> {
        val order = LinkedHashMap<String, IntArray>()   // key -> [first idx, count]
        for (i in scrolls.indices) {
            val p = EnchantRules.parse(scrolls[i]) ?: continue
            if (!matchesFilter(p.first, filter)) continue
            val key = p.first + ":" + p.second
            val e = order[key]
            if (e == null) order[key] = intArrayOf(i, 1) else e[1]++
        }
        val out = order.entries.map { e ->
            val p = EnchantRules.parse(e.key)!!
            Group(p.first, p.second, e.value[0], e.value[1])
        }
        fun name(g: Group) = EnchantRules.byId(g.id)?.label ?: g.id
        return when (sort) {
            SORT_TARGET -> out.sortedWith(compareBy<Group> { kindOrder(it.id) }.thenByDescending { it.rank }.thenBy { name(it) })
            SORT_NAME -> out.sortedWith(compareBy<Group> { name(it) }.thenByDescending { it.rank })
            else -> out.sortedWith(compareByDescending<Group> { it.rank }.thenBy { kindOrder(it.id) }.thenBy { name(it) })
        }
    }

    fun countSame(scrolls: List<String>, id: String, rank: Int) = scrolls.count { EnchantRules.parse(it) == (id to rank) }

    /** True if 3 of this exact scroll exist and it is below max rank. */
    fun canUpgradeSame(scrolls: List<String>, id: String, rank: Int) =
        rank in 1 until EnchantRules.MAX_RANK && countSame(scrolls, id, rank) >= 3

    /** True if any 3 scrolls share a rank below max, or... (combine any 3 same rank is allowed at any rank incl. max? keep existing: any rank). */
    fun anyCombinable(scrolls: List<String>): Boolean {
        val c = IntArray(EnchantRules.MAX_RANK + 1)
        for (s in scrolls) { val p = EnchantRules.parse(s) ?: continue; c[p.second]++ }
        return c.any { it >= 3 }
    }
    /** True if 3+ scrolls of one rank exist (for highlighting COMBINE 3→1). */
    fun rankCount(scrolls: List<String>, rank: Int) = scrolls.count { EnchantRules.parse(it)?.second == rank }

    /** Remove 3 of (id, rank) and add one of (id, rank+1). Returns the new list, or null if not possible. */
    fun upgradeSame(scrolls: List<String>, id: String, rank: Int): List<String>? {
        if (!canUpgradeSame(scrolls, id, rank)) return null
        val out = ArrayList(scrolls)
        var removed = 0
        var i = 0
        while (i < out.size && removed < 3) {
            if (EnchantRules.parse(out[i]) == (id to rank)) { out.removeAt(i); removed++ } else i++
        }
        out.add(EnchantRules.encode(id, rank + 1))
        return out
    }
}
