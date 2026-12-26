package com.vortex.mmorpg

/**
 * v9.64: sparse props are back, low count only.
 *
 * Matthew removed the full scenery layer in v9.59 because it made the game
 * laggy, then asked for some rocks/trees back at a low count. This is the
 * compromise: exactly [COUNT] precomputed painted props per PvM arena map
 * (13 maps x 10 = 130 total since v9.72, only the current map's 10 ever considered.
 * v9.67: the 6 Invasion maps have no sparse props at all, art or collision.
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
 * (cached painted bitmaps). v9.65: only tall, clearly visible kinds are used — flat ground marks
 * (scorch/cracks/bones/bush/thorns/stump/log/rocks/campfire/skulls) read as
 * invisible on dark floors yet blocked movement, so they are excluded.
 */
object SparseProps964 {
    const val COUNT = 10

    class Prop(val kind: Int, val x: Float, val y: Float, val scale: Float)

    // Fixed spread over the 4800x2880 arena, kept away from the centre
    // spawn area and the borders. Fractions of arena width/height.
    // v9.66: spots pulled in from the borders; GameView then relocates
    // each prop to the nearest open tile with real wall/prop clearance.
    private val SPOTS = arrayOf(
        floatArrayOf(0.16f, 0.20f), floatArrayOf(0.34f, 0.16f),
        floatArrayOf(0.54f, 0.22f), floatArrayOf(0.72f, 0.16f),
        floatArrayOf(0.86f, 0.26f), floatArrayOf(0.18f, 0.54f),
        floatArrayOf(0.84f, 0.56f), floatArrayOf(0.28f, 0.82f),
        floatArrayOf(0.56f, 0.78f), floatArrayOf(0.80f, 0.84f)
    )
    private val SCALES = floatArrayOf(1.0f, 0.9f, 1.12f, 0.95f, 1.05f, 0.9f, 1.1f, 0.95f, 1.0f, 1.08f)

    /** Themed kinds per map, exactly [COUNT] each, in spot order. */
    private fun kinds(map: ArenaMap): IntArray = when (map) {
        ArenaMap.GRAVEYARD -> intArrayOf(
            SceneryRules.TREE, SceneryRules.GRAVE, SceneryRules.BOULDER, SceneryRules.GRAVE,
            SceneryRules.BOULDER, SceneryRules.TREE, SceneryRules.PILLAR, SceneryRules.TREE,
            SceneryRules.RUIN, SceneryRules.GRAVE)
        ArenaMap.DARK_FOREST -> intArrayOf(
            SceneryRules.TREE, SceneryRules.TREE, SceneryRules.RUIN, SceneryRules.TREE,
            SceneryRules.BOULDER, SceneryRules.BOULDER, SceneryRules.TREE, SceneryRules.TREE,
            SceneryRules.TREE, SceneryRules.BOULDER)
        ArenaMap.ASHEN_WASTES -> intArrayOf(
            SceneryRules.BOULDER, SceneryRules.BOULDER, SceneryRules.CRYSTAL, SceneryRules.RUIN,
            SceneryRules.BOULDER, SceneryRules.GRAVE, SceneryRules.BOULDER, SceneryRules.BOULDER,
            SceneryRules.PILLAR, SceneryRules.CRYSTAL)
        ArenaMap.FROZEN_HOLLOW -> intArrayOf(
            SceneryRules.CRYSTAL, SceneryRules.BOULDER, SceneryRules.PILLAR, SceneryRules.CRYSTAL,
            SceneryRules.BOULDER, SceneryRules.GRAVE, SceneryRules.CRYSTAL, SceneryRules.PILLAR,
            SceneryRules.BOULDER, SceneryRules.CRYSTAL)
        ArenaMap.SUNKEN_RUINS -> intArrayOf(
            SceneryRules.PILLAR, SceneryRules.RUIN, SceneryRules.CRYSTAL, SceneryRules.BOULDER,
            SceneryRules.RUIN, SceneryRules.TREE, SceneryRules.PILLAR, SceneryRules.RUIN,
            SceneryRules.CRYSTAL, SceneryRules.BOULDER)
        ArenaMap.HAUNTED_MANOR -> intArrayOf(
            SceneryRules.BANNER, SceneryRules.PILLAR, SceneryRules.RUIN, SceneryRules.PILLAR,
            SceneryRules.BANNER, SceneryRules.PILLAR, SceneryRules.CART, SceneryRules.GRAVE,
            SceneryRules.RUIN, SceneryRules.BANNER)
        ArenaMap.THE_SCAR -> intArrayOf(
            SceneryRules.CRYSTAL, SceneryRules.BOULDER, SceneryRules.GRAVE, SceneryRules.CRYSTAL,
            SceneryRules.BOULDER, SceneryRules.RUIN, SceneryRules.CRYSTAL, SceneryRules.RIBS,
            SceneryRules.BOULDER, SceneryRules.CRYSTAL)
        ArenaMap.BASTION_SIEGE -> intArrayOf()   // v9.67: no props on Invasion maps
        ArenaMap.CROSSROADS_CITADEL -> intArrayOf()   // v9.67: no props on Invasion maps
        ArenaMap.FROSTPEAK_PASS -> intArrayOf()   // v9.67: no props on Invasion maps
        ArenaMap.SUNKEN_TEMPLE -> intArrayOf()   // v9.67: no props on Invasion maps
        ArenaMap.VOLCANIC_FOUNDRY -> intArrayOf()   // v9.67: no props on Invasion maps
        ArenaMap.MOONLIT_SANCTUM -> intArrayOf()   // v9.67: no props on Invasion maps
        // v9.72: six new arenas, tall visible kinds only
        ArenaMap.THE_HULL -> intArrayOf(
            SceneryRules.BANNER, SceneryRules.PILLAR, SceneryRules.CART, SceneryRules.RUIN,
            SceneryRules.BANNER, SceneryRules.CRYSTAL, SceneryRules.PILLAR, SceneryRules.CART,
            SceneryRules.RUIN, SceneryRules.BANNER)
        ArenaMap.CRYSTAL_CAVERNS -> intArrayOf(
            SceneryRules.CRYSTAL, SceneryRules.BOULDER, SceneryRules.CRYSTAL, SceneryRules.PILLAR,
            SceneryRules.CRYSTAL, SceneryRules.BOULDER, SceneryRules.CRYSTAL, SceneryRules.PILLAR,
            SceneryRules.BOULDER, SceneryRules.CRYSTAL)
        ArenaMap.BLOOD_MIRE -> intArrayOf(
            SceneryRules.TREE, SceneryRules.RIBS, SceneryRules.TREE, SceneryRules.BOULDER,
            SceneryRules.GRAVE, SceneryRules.TREE, SceneryRules.RIBS, SceneryRules.BOULDER,
            SceneryRules.TREE, SceneryRules.GRAVE)
        ArenaMap.SKY_RUINS -> intArrayOf(
            SceneryRules.PILLAR, SceneryRules.RUIN, SceneryRules.CRYSTAL, SceneryRules.PILLAR,
            SceneryRules.RUIN, SceneryRules.BANNER, SceneryRules.PILLAR, SceneryRules.RUIN,
            SceneryRules.CRYSTAL, SceneryRules.PILLAR)
        ArenaMap.EMBER_DEPTHS -> intArrayOf(
            SceneryRules.BOULDER, SceneryRules.CRYSTAL, SceneryRules.RIBS, SceneryRules.BOULDER,
            SceneryRules.PILLAR, SceneryRules.CRYSTAL, SceneryRules.BOULDER, SceneryRules.RIBS,
            SceneryRules.PILLAR, SceneryRules.CRYSTAL)
        ArenaMap.FROST_KINGS_TOMB -> intArrayOf(
            SceneryRules.GRAVE, SceneryRules.PILLAR, SceneryRules.CRYSTAL, SceneryRules.GRAVE,
            SceneryRules.RIBS, SceneryRules.PILLAR, SceneryRules.GRAVE, SceneryRules.CRYSTAL,
            SceneryRules.PILLAR, SceneryRules.GRAVE)
    }

    private val cache = HashMap<ArenaMap, List<Prop>>()

    /** The map's [COUNT] props in world pixels, sorted back-to-front by y. Built once per map, then cached. */
    fun props(map: ArenaMap, arenaW: Float, arenaH: Float): List<Prop> {
        if (map.isInvasionMap()) return emptyList()   // v9.67
        return cache.getOrPut(map) {
        val ks = kinds(map)
        // Small per-map nudge so the same spot template doesn't repeat identically.
        val ox = ((map.ordinal * 37) % 5 - 2) * 0.012f
        val oy = ((map.ordinal * 53) % 5 - 2) * 0.014f
        (0 until COUNT).map { i ->
            Prop(ks[i], (SPOTS[i][0] + ox) * arenaW, (SPOTS[i][1] + oy) * arenaH, SCALES[i])
        }.sortedBy { it.y }
        }
    }
}
