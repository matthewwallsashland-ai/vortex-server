package com.vortex.mmorpg

/**
 * v9.64 sparse solid props, v9.81 map-matched art.
 *
 * Exactly [COUNT] props on each of the 13 PvM maps, none on Invasion.
 * Each map has three painted props made for that map (39 sprites total);
 * placements cycle the three, alternate a horizontal flip, and use a
 * small scale range so repeats do not read as clones. Heights are
 * assigned per prop (trees/pillars/masts tall, boulders/shells/anvils
 * low and wide) instead of forcing every sprite into one box.
 * Collision radius is derived from each sprite's real content width
 * and assigned height, so the solid footprint matches the drawn base.
 * GameView relocates placements for wall clearance and prop spacing.
 */
object SparseProps964 {
    const val COUNT = 10

    class Prop(val kind: Int, val x: Float, val y: Float, val scale: Float,
               val sprite: Int, val flip: Boolean, val height: Float, val radius: Float)

    private val SPOTS = arrayOf(
        floatArrayOf(0.16f, 0.20f), floatArrayOf(0.34f, 0.16f),
        floatArrayOf(0.54f, 0.22f), floatArrayOf(0.72f, 0.16f),
        floatArrayOf(0.86f, 0.26f), floatArrayOf(0.18f, 0.54f),
        floatArrayOf(0.84f, 0.56f), floatArrayOf(0.28f, 0.82f),
        floatArrayOf(0.56f, 0.78f), floatArrayOf(0.80f, 0.84f)
    )
    private val SCALES = floatArrayOf(1.0f, 0.95f, 1.06f, 0.97f, 1.03f, 0.94f, 1.07f, 0.98f, 1.0f, 1.04f)
    private val VARIANTS = intArrayOf(0, 1, 2, 0, 2, 1, 0, 1, 2, 1)

    // Sprite order: 3 per map in mapIndex() order. Names in PropSprites.
    private val HEIGHTS = floatArrayOf(235.0f, 275.0f, 260.0f, 275.0f, 205.0f, 225.0f, 270.0f, 245.0f, 230.0f, 255.0f, 275.0f, 205.0f, 260.0f, 260.0f, 200.0f, 270.0f, 255.0f, 240.0f, 235.0f, 205.0f, 215.0f, 275.0f, 220.0f, 255.0f, 235.0f, 210.0f, 245.0f, 275.0f, 230.0f, 240.0f, 270.0f, 225.0f, 270.0f, 245.0f, 205.0f, 230.0f, 240.0f, 245.0f, 260.0f)
    private val WIDTHS = floatArrayOf(198.0f, 156.0f, 104.0f, 156.0f, 226.0f, 170.0f, 176.0f, 157.0f, 176.0f, 165.0f, 141.0f, 216.0f, 157.0f, 147.0f, 234.0f, 76.0f, 133.0f, 130.0f, 170.0f, 240.0f, 229.0f, 220.0f, 200.0f, 135.0f, 149.0f, 207.0f, 157.0f, 178.0f, 198.0f, 160.0f, 92.0f, 196.0f, 100.0f, 196.0f, 219.0f, 182.0f, 123.0f, 174.0f, 116.0f) // content px in 256 canvas

    private fun mapIndex(map: ArenaMap): Int = when (map) {
        ArenaMap.GRAVEYARD -> 0
        ArenaMap.DARK_FOREST -> 1
        ArenaMap.ASHEN_WASTES -> 2
        ArenaMap.FROZEN_HOLLOW -> 3
        ArenaMap.SUNKEN_RUINS -> 4
        ArenaMap.HAUNTED_MANOR -> 5
        ArenaMap.THE_SCAR -> 6
        ArenaMap.THE_HULL -> 7
        ArenaMap.CRYSTAL_CAVERNS -> 8
        ArenaMap.BLOOD_MIRE -> 9
        ArenaMap.SKY_RUINS -> 10
        ArenaMap.EMBER_DEPTHS -> 11
        ArenaMap.FROST_KINGS_TOMB -> 12
        else -> -1 // Invasion maps: no props
    }

    // Generic fallback kind per variant if a sprite ever fails to decode.
    private fun fallbackKind(variant: Int): Int = when (variant) {
        0 -> SceneryRules.BOULDER
        1 -> SceneryRules.TREE
        else -> SceneryRules.PILLAR
    }

    private val cache = HashMap<ArenaMap, List<Prop>>()

    fun props(map: ArenaMap, arenaW: Float, arenaH: Float): List<Prop> {
        val mi = mapIndex(map)
        if (mi < 0 || map.isInvasionMap()) return emptyList()
        return cache.getOrPut(map) {
            val ox = ((map.ordinal * 37) % 5 - 2) * 0.012f
            val oy = ((map.ordinal * 53) % 5 - 2) * 0.014f
            (0 until COUNT).map { i ->
                val v = VARIANTS[i]
                val sprite = mi * 3 + v
                val h = HEIGHTS[sprite]
                // Solid base = ~72% of the drawn content half-width.
                val r = (h * (WIDTHS[sprite] / 256f) * 0.36f).coerceIn(26f, 58f)
                Prop(fallbackKind(v), (SPOTS[i][0] + ox) * arenaW,
                    (SPOTS[i][1] + oy) * arenaH, SCALES[i], sprite, i % 2 == 1, h, r)
            }.sortedBy { it.y }
        }
    }
}
