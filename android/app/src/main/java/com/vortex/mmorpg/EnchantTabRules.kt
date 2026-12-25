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
    const val SORT_ORGANIZED = 3   // v9.63: ready triples first, then biggest stacks
    val SORT_LABELS = listOf("RANK ↓", "TARGET", "NAME", "TRIPLES")

    fun nextSort(s: Int) = (s.coerceIn(0, 3) + 1) % 4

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
            SORT_ORGANIZED -> out.sortedWith(
                compareByDescending<Group> { it.count >= 3 && it.rank < EnchantRules.MAX_RANK }
                    .thenByDescending { it.count }.thenByDescending { it.rank }
                    .thenBy { kindOrder(it.id) }.thenBy { name(it) })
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

    /** v9.63 ORGANIZE: indices ordered so identical sigils sit together,
     *  ready triples (3+ of a kind below max rank) first, then biggest stacks,
     *  then kind, name, rank. Used by the tab and the combine picker. */
    fun organizedIndices(scrolls: List<String>): List<Int> {
        val counts = HashMap<String, Int>()
        for (sc in scrolls) { val p = EnchantRules.parse(sc) ?: continue; val k = p.first + ":" + p.second; counts[k] = (counts[k] ?: 0) + 1 }
        fun name(id: String) = EnchantRules.byId(id)?.label ?: id
        return scrolls.indices.sortedWith(compareByDescending<Int> { i ->
                val p = EnchantRules.parse(scrolls[i]); p != null && (counts[p.first + ":" + p.second] ?: 0) >= 3 && p.second < EnchantRules.MAX_RANK }
            .thenByDescending { i -> EnchantRules.parse(scrolls[i])?.let { counts[it.first + ":" + it.second] ?: 0 } ?: 0 }
            .thenBy { i -> EnchantRules.parse(scrolls[i])?.let { kindOrder(it.first) } ?: 4 }
            .thenBy { i -> EnchantRules.parse(scrolls[i])?.let { name(it.first) } ?: scrolls[i] }
            .thenByDescending { i -> EnchantRules.parse(scrolls[i])?.second ?: 0 }
            .thenBy { it })
    }

    /** v9.63: the scroll list itself reorganized (identical sigils together, triples first). */
    fun organized(scrolls: List<String>): List<String> = organizedIndices(scrolls).map { scrolls[it] }

    /** v9.63: how many 3-of-a-kind upgrades are ready right now. */
    fun tripleCount(scrolls: List<String>): Int {
        val counts = HashMap<String, Int>()
        for (sc in scrolls) { val p = EnchantRules.parse(sc) ?: continue; if (p.second >= EnchantRules.MAX_RANK) continue; val k = p.first + ":" + p.second; counts[k] = (counts[k] ?: 0) + 1 }
        return counts.values.sumOf { it / 3 }
    }
}
