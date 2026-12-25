package com.vortex.mmorpg

/**
 * v9.64: sparse props are back, low count only.
 *
 * Matthew removed the full scenery layer in v9.59 because it made the game
 * laggy, then asked for some rocks/trees back at a low count. This is the
 * compromise: exactly [COUNT] precomputed painted props per arena map
 * (13 maps x 10 = 130 total, only the current map's 10 ever considered,
 * viewport-culled before drawing). No per-tile scatter, no particles,
 * no generation at startup.
 *
 * Collision (Matthew's call): props are SOLID, matching the drawn prop's
 * base footprint (SceneryRules.radius x scale). GameView marks every tile
 * that footprint circle touches in scBlock, so players and monsters are
 * blocked by the same pushOutWalls/isOpenTile path as walls, spawns avoid
 * prop tiles, and the v9.52 stuck rescue (which tests isOpenTile) still
 * rescues anyone who ends up inside a prop. Canopy/art overhang above the
 * base does not block. At 10 props/map nothing can seal a lane.
 *
 * Positions are fixed fractions of the arena, nudged per map so layouts
 * differ; GameView additionally drops any prop whose base tile is already
 * solid (walls, Manor rooms, Invasion terrain), so a prop never sits
 * inside a wall. Kinds are SceneryRules kinds drawn via PropSprites
 * (cached painted bitmaps). Mist/wisps are deliberately unused.
 */
object SparseProps964 {
    const val COUNT = 10

    class Prop(val kind: Int, val x: Float, val y: Float, val scale: Float)

    // Fixed spread over the 4800x2880 arena, kept away from the centre
    // spawn area and the borders. Fractions of arena width/height.
    private val SPOTS = arrayOf(
        floatArrayOf(0.10f, 0.16f), floatArrayOf(0.30f, 0.10f),
        floatArrayOf(0.52f, 0.18f), floatArrayOf(0.74f, 0.11f),
        floatArrayOf(0.90f, 0.22f), floatArrayOf(0.14f, 0.52f),
        floatArrayOf(0.88f, 0.55f), floatArrayOf(0.24f, 0.86f),
        floatArrayOf(0.55f, 0.82f), floatArrayOf(0.82f, 0.88f)
    )
    private val SCALES = floatArrayOf(1.0f, 0.9f, 1.12f, 0.95f, 1.05f, 0.9f, 1.1f, 0.95f, 1.0f, 1.08f)

    /** Themed kinds per map, exactly [COUNT] each, in spot order. */
    private fun kinds(map: ArenaMap): IntArray = when (map) {
        ArenaMap.GRAVEYARD -> intArrayOf(
            SceneryRules.TREE, SceneryRules.GRAVE, SceneryRules.ROCKS, SceneryRules.BONES,
            SceneryRules.STUMP, SceneryRules.BUSH, SceneryRules.SKULLS, SceneryRules.THORNS,
            SceneryRules.LOG, SceneryRules.GRAVE)
        ArenaMap.DARK_FOREST -> intArrayOf(
            SceneryRules.TREE, SceneryRules.BUSH, SceneryRules.LOG, SceneryRules.TREE,
            SceneryRules.ROCKS, SceneryRules.STUMP, SceneryRules.THORNS, SceneryRules.TREE,
            SceneryRules.BUSH, SceneryRules.ROCKS)
        ArenaMap.ASHEN_WASTES -> intArrayOf(
            SceneryRules.ROCKS, SceneryRules.SCORCH, SceneryRules.CRYSTAL, SceneryRules.CRACKS,
            SceneryRules.BOULDER, SceneryRules.BONES, SceneryRules.ROCKS, SceneryRules.SCORCH,
            SceneryRules.PILLAR, SceneryRules.CRYSTAL)
        ArenaMap.FROZEN_HOLLOW -> intArrayOf(
            SceneryRules.CRYSTAL, SceneryRules.ROCKS, SceneryRules.PILLAR, SceneryRules.CRYSTAL,
            SceneryRules.BOULDER, SceneryRules.BONES, SceneryRules.CRYSTAL, SceneryRules.PILLAR,
            SceneryRules.ROCKS, SceneryRules.CRYSTAL)
        ArenaMap.SUNKEN_RUINS -> intArrayOf(
            SceneryRules.PILLAR, SceneryRules.RUIN, SceneryRules.CRYSTAL, SceneryRules.ROCKS,
            SceneryRules.LOG, SceneryRules.BUSH, SceneryRules.PILLAR, SceneryRules.RUIN,
            SceneryRules.CRYSTAL, SceneryRules.ROCKS)
        ArenaMap.HAUNTED_MANOR -> intArrayOf(
            SceneryRules.BANNER, SceneryRules.PILLAR, SceneryRules.RUIN, SceneryRules.SKULLS,
            SceneryRules.BANNER, SceneryRules.PILLAR, SceneryRules.CART, SceneryRules.BONES,
            SceneryRules.RUIN, SceneryRules.BANNER)
        ArenaMap.THE_SCAR -> intArrayOf(
            SceneryRules.CRYSTAL, SceneryRules.ROCKS, SceneryRules.BONES, SceneryRules.CRYSTAL,
            SceneryRules.SCORCH, SceneryRules.CRACKS, SceneryRules.CRYSTAL, SceneryRules.RIBS,
            SceneryRules.ROCKS, SceneryRules.CRYSTAL)
        ArenaMap.BASTION_SIEGE -> intArrayOf(
            SceneryRules.BANNER, SceneryRules.ROCKS, SceneryRules.CART, SceneryRules.BANNER,
            SceneryRules.PILLAR, SceneryRules.BONES, SceneryRules.RUIN, SceneryRules.BANNER,
            SceneryRules.ROCKS, SceneryRules.CAMPFIRE)
        ArenaMap.CROSSROADS_CITADEL -> intArrayOf(
            SceneryRules.BANNER, SceneryRules.PILLAR, SceneryRules.ROCKS, SceneryRules.TREE,
            SceneryRules.RUIN, SceneryRules.BUSH, SceneryRules.CART, SceneryRules.BANNER,
            SceneryRules.STUMP, SceneryRules.ROCKS)
        ArenaMap.FROSTPEAK_PASS -> intArrayOf(
            SceneryRules.CRYSTAL, SceneryRules.TREE, SceneryRules.ROCKS, SceneryRules.BOULDER,
            SceneryRules.PILLAR, SceneryRules.BUSH, SceneryRules.CRYSTAL, SceneryRules.TREE,
            SceneryRules.ROCKS, SceneryRules.BANNER)
        ArenaMap.SUNKEN_TEMPLE -> intArrayOf(
            SceneryRules.PILLAR, SceneryRules.BUSH, SceneryRules.RUIN, SceneryRules.TREE,
            SceneryRules.CRYSTAL, SceneryRules.LOG, SceneryRules.PILLAR, SceneryRules.THORNS,
            SceneryRules.RUIN, SceneryRules.ROCKS)
        ArenaMap.VOLCANIC_FOUNDRY -> intArrayOf(
            SceneryRules.ROCKS, SceneryRules.SCORCH, SceneryRules.PILLAR, SceneryRules.CRACKS,
            SceneryRules.BOULDER, SceneryRules.CAMPFIRE, SceneryRules.ROCKS, SceneryRules.SCORCH,
            SceneryRules.RUIN, SceneryRules.CRYSTAL)
        ArenaMap.MOONLIT_SANCTUM -> intArrayOf(
            SceneryRules.TREE, SceneryRules.CRYSTAL, SceneryRules.BUSH, SceneryRules.PILLAR,
            SceneryRules.TREE, SceneryRules.ROCKS, SceneryRules.RUIN, SceneryRules.BUSH,
            SceneryRules.CRYSTAL, SceneryRules.TREE)
    }

    private val cache = HashMap<ArenaMap, List<Prop>>()

    /** The map's [COUNT] props in world pixels, sorted back-to-front by y. Built once per map, then cached. */
    fun props(map: ArenaMap, arenaW: Float, arenaH: Float): List<Prop> = cache.getOrPut(map) {
        val ks = kinds(map)
        // Small per-map nudge so the same spot template doesn't repeat identically.
        val ox = ((map.ordinal * 37) % 5 - 2) * 0.012f
        val oy = ((map.ordinal * 53) % 5 - 2) * 0.014f
        (0 until COUNT).map { i ->
            Prop(ks[i], (SPOTS[i][0] + ox) * arenaW, (SPOTS[i][1] + oy) * arenaH, SCALES[i])
        }.sortedBy { it.y }
    }
}
