package com.vortex.mmorpg

/**
 * v8.52 Backpack RUNES tab: kind filters and sorting of the rune bag for display only.
 * Pure rules, no Android types. Never changes the saved rune list or its order.
 */
object RuneTabRules {
    const val FILTER_ALL = -1
    const val SORT_TIER = 0
    const val SORT_TYPE = 1
    const val SORT_NAME = 2
    val SORT_LABELS = listOf("RARITY ↓", "TYPE", "NAME")

    fun nextSort(s: Int) = (s.coerceIn(0, 2) + 1) % 3

    class Item(val idx: Int, val kind: Int, val tier: Int, val total: Int, val name: String, val mythic: Boolean, val slots: Int = 0)

    fun matches(it: Item, filter: Int) = filter == FILTER_ALL || it.kind == filter

    /** v10.07: rarity rank floored by slot count (golden/God runes). */
    fun sortRank(it: Item): Int = RuneForgeRules.sortRank(it.tier, it.slots)

    /** Indices into the bag, filtered and sorted. v9.75: rarity order puts Mythic above Legendary
     *  etc., then more slots, then higher total bonus first.
     *  v10.07: rank floors 4+ slot golden/God runes by slot count. */
    fun order(items: List<Item>, filter: Int, sort: Int): List<Int> {
        val f = items.filter { matches(it, filter) }
        val sorted = when (sort) {
            SORT_TYPE -> f.sortedWith(compareBy<Item> { it.kind }.thenByDescending { sortRank(it) }.thenByDescending { it.slots }.thenByDescending { it.total }.thenBy { it.name })
            SORT_NAME -> f.sortedWith(compareBy<Item> { it.name }.thenByDescending { sortRank(it) }.thenByDescending { it.slots })
            else -> f.sortedWith(compareByDescending<Item> { sortRank(it) }.thenByDescending { it.slots }.thenByDescending { it.total }.thenBy { it.kind }.thenBy { it.name }.thenBy { it.idx })
        }
        return sorted.map { it.idx }
    }

    fun countKind(items: List<Item>, filter: Int) = items.count { matches(it, filter) }
}
