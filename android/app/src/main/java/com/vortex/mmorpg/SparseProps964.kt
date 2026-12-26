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
 * Collision footprint is an ellipse whose width is exactly the
 * sprite's measured base width (alpha in the bottom band) and whose
 * height is 0.42x that width; GameView draws the base centred on it
 * with the base bottom on its south edge, so art covers the solid
 * footprint exactly.
 * GameView relocates placements for wall clearance and prop spacing.
 */
object SparseProps964 {
    const val COUNT = 10

    class Prop(val kind: Int, val x: Float, val y: Float, val scale: Float,
               val sprite: Int, val flip: Boolean, val height: Float, val radius: Float,
               val baseDx: Float = 0f)   // v9.82: base centre offset from sprite centre, local px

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
    // v9.82: measured base-band alpha widths (bottom 12% of each 256px
    // sprite) and base centres, in sprite order. Footprint width =
    // drawn base width exactly.
    private val WIDTHS = floatArrayOf(179f, 126f, 101f, 126f, 208f, 163f, 172f, 157f, 169f, 164f, 106f, 194f, 157f, 147f, 205f, 74f, 82f, 87f, 156f, 184f, 229f, 135f, 196f, 135f, 149f, 187f, 157f, 171f, 170f, 160f, 92f, 82f, 74f, 196f, 106f, 161f, 123f, 174f, 116f)
    private val BASE_CENTRES = floatArrayOf(126.5f, 123f, 128.5f, 133f, 126f, 129.5f, 128f, 127.5f, 126.5f, 127f, 127f, 133f, 127.5f, 127.5f, 128.5f, 127f, 111f, 126.5f, 129f, 117f, 127.5f, 122.5f, 130f, 127.5f, 127.5f, 129.5f, 127.5f, 124.5f, 124f, 128f, 128f, 131f, 127f, 128f, 141f, 129.5f, 127.5f, 128f, 128f)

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
                // Footprint half-width = drawn base half-width exactly.
                val r = h * (WIDTHS[sprite] / 256f) * 0.5f
                val baseDx = (BASE_CENTRES[sprite] - 128f) / 256f * h
                Prop(fallbackKind(v), (SPOTS[i][0] + ox) * arenaW,
                    (SPOTS[i][1] + oy) * arenaH, SCALES[i], sprite, i % 2 == 1, h, r, baseDx)
            }.sortedBy { it.y }
        }
    }
}
