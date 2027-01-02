package com.vortex.mmorpg

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * v8.23: Data-driven 6-map Invasion-only fortress defense architecture (80x48, TILE = 60f).
 * Exact 1:1 collision parity with GameView.TILE = 60f (zero invisible walls).
 */
object InvasionMap {
    const val W = 80
    const val H = 48
    const val TILE = 60f

    data class Gate(val lane: Int, val name: String, val x: Float, val y: Float)

    data class Theme(
        val wallDark: Int,
        val wallMid: Int,
        val wallBevel: Int,
        val courtA: Int,
        val courtB: Int,
        val roadA: Int,
        val roadB: Int,
        val gatePadA: Int,
        val gatePadB: Int,
        val coreColor: Int,
        val gateGlow: Int,
        val minimapWall: Int,
        val minimapCourt: Int,
        val minimapRoad: Int,
        val overlayTop: Int,
        val overlayBot: Int,
        val isLava: Boolean = false,
        val isWater: Boolean = false,
        val isSnow: Boolean = false
    )

    class Layout(
        val map: ArenaMap,
        val coreX: Float,
        val coreY: Float,
        val gates: List<Gate>,
        val laneWaypoints: List<List<Pair<Float, Float>>>,
        val solid: Array<BooleanArray>,
        val scBlock: Array<BooleanArray>,
        val laneTile: Array<IntArray>, // 0=wall/hazard, 1=courtyard, 2=road/bridge, 3=gate-pad
        val baseSpawns: List<Pair<Int, Int>>,
        val flowDist: Array<IntArray>,
        val theme: Theme,
        val zoneFn: (Float, Float) -> String
    )

    private fun rgb(r: Int, g: Int, b: Int, a: Int = 255) =
        (a.coerceIn(0, 255) shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)

    private fun makeLayout(
        map: ArenaMap,
        coreTx: Int,
        coreTy: Int,
        gates: List<Gate>,
        laneWaypoints: List<List<Pair<Float, Float>>>,
        theme: Theme,
        zoneFn: (Float, Float) -> String,
        build: (carve: (Int, Int, Int, Int, Int) -> Unit, solid: Array<BooleanArray>) -> List<Pair<Int, Int>>
    ): Layout {
        val solid = Array(H) { BooleanArray(W) { true } }
        val scBlock = Array(H) { BooleanArray(W) }
        val laneTile = Array(H) { IntArray(W) { 0 } }
        fun carve(x0: Int, y0: Int, x1: Int, y1: Int, kind: Int) {
            val ax = min(x0, x1).coerceIn(2, W - 3)
            val bx = max(x0, x1).coerceIn(2, W - 3)
            val ay = min(y0, y1).coerceIn(2, H - 3)
            val by = max(y0, y1).coerceIn(2, H - 3)
            for (ty in ay..by) for (tx in ax..bx) {
                solid[ty][tx] = false
                laneTile[ty][tx] = max(laneTile[ty][tx], kind)
            }
        }
        val spawns = build(::carve, solid)
        // Guarantee every waypoint & gate tile is carved open (width 5x5) so bosses never snag
        for (g in gates) {
            val gx = floor(g.x / TILE).toInt(); val gy = floor(g.y / TILE).toInt()
            carve(gx - 2, gy - 2, gx + 2, gy + 2, 3)
        }
        for (wps in laneWaypoints) {
            for (i in 0 until wps.size - 1) {
                val (x0, y0) = wps[i]; val (x1, y1) = wps[i + 1]
                val steps = max(abs(x1 - x0), abs(y1 - y0)).toInt().coerceAtLeast(1) / 30 + 1
                for (s in 0..steps) {
                    val t = s.toFloat() / steps
                    val tx = floor((x0 + (x1 - x0) * t) / TILE).toInt()
                    val ty = floor((y0 + (y1 - y0) * t) / TILE).toInt()
                    carve(tx - 2, ty - 2, tx + 2, ty + 2, 2)
                }
            }
        }
        // Solid 2x2 Crystal Core pedestal
        for (ty in coreTy..(coreTy + 1)) for (tx in coreTx..(coreTx + 1)) {
            if (tx in 2 until W - 2 && ty in 2 until H - 2) solid[ty][tx] = true
        }
        val coreWorldX = (coreTx + 1f) * TILE
        val coreWorldY = (coreTy + 1f) * TILE
        val flowDist = buildFlowField(solid, coreWorldX, coreWorldY)
        val cleanSpawns = spawns.filter { (tx, ty) -> tx in 2 until W - 2 && ty in 2 until H - 2 && !solid[ty][tx] && flowDist[ty][tx] < Int.MAX_VALUE }
        return Layout(
            map, coreWorldX, coreWorldY,
            gates, laneWaypoints, solid, scBlock, laneTile,
            if (cleanSpawns.isNotEmpty()) cleanSpawns else listOf((coreTx + 3).coerceIn(3, W - 4) to coreTy.coerceIn(3, H - 4)),
            flowDist, theme, zoneFn
        )
    }

    private fun buildBastionSiege(): Layout {
        val cx = 7.5f * TILE; val cy = 24.0f * TILE
        val gates = listOf(
            Gate(0, "North Gate", 73.5f * TILE, 9.0f * TILE),
            Gate(1, "Center Gate", 73.5f * TILE, 24.0f * TILE),
            Gate(2, "South Gate", 73.5f * TILE, 39.0f * TILE)
        )
        val wps = listOf(
            listOf(70.5f * TILE to 9f * TILE, 54f * TILE to 9f * TILE, 34f * TILE to 9f * TILE, 16.5f * TILE to 9.5f * TILE, 15f * TILE to 16.5f * TILE, 11.5f * TILE to 20.5f * TILE, cx to cy),
            listOf(70.5f * TILE to 24f * TILE, 54f * TILE to 24f * TILE, 34f * TILE to 24f * TILE, 16.5f * TILE to 24f * TILE, 11.5f * TILE to 24f * TILE, cx to cy),
            listOf(70.5f * TILE to 39f * TILE, 54f * TILE to 39f * TILE, 34f * TILE to 39f * TILE, 16.5f * TILE to 38.5f * TILE, 15f * TILE to 31.5f * TILE, 11.5f * TILE to 27.5f * TILE, cx to cy)
        )
        val theme = Theme(
            rgb(0x1E, 0x22, 0x2B), rgb(0x2A, 0x30, 0x3C), rgb(0x3D, 0x46, 0x58),
            rgb(0x36, 0x3E, 0x4B), rgb(0x30, 0x38, 0x44), rgb(0x3A, 0x36, 0x32), rgb(0x32, 0x2E, 0x2A),
            rgb(0x28, 0x1A, 0x26), rgb(0x22, 0x15, 0x20), rgb(0x44, 0xDD, 0xFF), rgb(0xEE, 0x22, 0x55),
            rgb(0x18, 0x1C, 0x24), rgb(0x22, 0x48, 0x62), rgb(0x46, 0x42, 0x3C),
            rgb(0x22, 0x2A, 0x48, 32), rgb(0x10, 0x0A, 0x1E, 66)
        )
        return makeLayout(ArenaMap.BASTION_SIEGE, 6, 23, gates, wps, theme, { x, y ->
            val tx = floor(x / TILE).toInt(); val ty = floor(y / TILE).toInt()
            when { tx <= 15 -> "The Bastion"; tx >= 68 -> "Siege Gates"; ty <= 14 -> "North Ridge"; ty >= 33 -> "South Ravine"; else -> "Center Causeway" }
        }) { carve, _ ->
            carve(3, 14, 15, 34, 1)
            carve(13, 6, 75, 11, 2); carve(12, 11, 17, 16, 2)
            carve(14, 21, 75, 27, 2)
            carve(13, 36, 75, 41, 2); carve(12, 31, 17, 36, 2)
            carve(32, 9, 36, 39, 2); carve(52, 9, 56, 39, 2)
            val sp = ArrayList<Pair<Int, Int>>()
            for (ty in 18..30) for (tx in 9..14) sp.add(tx to ty)
            sp
        }
    }

    private fun buildCrossroadsCitadel(): Layout {
        val cx = 40.0f * TILE; val cy = 24.0f * TILE
        val gates = listOf(
            Gate(0, "North Gate", 40f * TILE, 5f * TILE),
            Gate(1, "South Gate", 40f * TILE, 43f * TILE),
            Gate(2, "West Gate", 6f * TILE, 24f * TILE),
            Gate(3, "East Gate", 74f * TILE, 24f * TILE)
        )
        val wps = listOf(
            listOf(40f * TILE to 8f * TILE, 40f * TILE to 16f * TILE, cx to cy),
            listOf(40f * TILE to 40f * TILE, 40f * TILE to 32f * TILE, cx to cy),
            listOf(10f * TILE to 24f * TILE, 26f * TILE to 24f * TILE, cx to cy),
            listOf(70f * TILE to 24f * TILE, 54f * TILE to 24f * TILE, cx to cy)
        )
        val theme = Theme(
            rgb(0x10, 0x1A, 0x2E), rgb(0x16, 0x26, 0x42), rgb(0x28, 0x44, 0x6E),
            rgb(0x3B, 0x42, 0x58), rgb(0x33, 0x3A, 0x4E), rgb(0x46, 0x4C, 0x5E), rgb(0x3C, 0x42, 0x52),
            rgb(0x28, 0x16, 0x32), rgb(0x20, 0x12, 0x28), rgb(0x77, 0xCC, 0xFF), rgb(0xCC, 0x33, 0xFF),
            rgb(0x10, 0x1E, 0x36), rgb(0x38, 0x52, 0x7A), rgb(0x52, 0x58, 0x6C),
            rgb(0x20, 0x28, 0x54, 34), rgb(0x0A, 0x0E, 0x22, 68), isWater = true
        )
        return makeLayout(ArenaMap.CROSSROADS_CITADEL, 39, 23, gates, wps, theme, { x, y ->
            val dx = x - cx; val dy = y - cy
            when {
                dx * dx + dy * dy < 600f * 600f -> "Citadel Island"
                abs(dx) > abs(dy) -> if (dx < 0) "West Bridge" else "East Bridge"
                else -> if (dy < 0) "North Bridge" else "South Bridge"
            }
        }) { carve, _ ->
            // Center octagonal island keep + walkable inner ring
            carve(30, 15, 50, 33, 1)
            carve(27, 18, 53, 30, 1)
            carve(33, 13, 47, 35, 1)
            // 4 broad stone bridges across the moat
            carve(37, 4, 43, 44, 2)
            carve(5, 21, 75, 27, 2)
            val sp = ArrayList<Pair<Int, Int>>()
            for (ty in 19..29) for (tx in 34..46) if (abs(tx - 40) >= 3 || abs(ty - 24) >= 3) sp.add(tx to ty)
            sp
        }
    }

    private fun buildFrostpeakPass(): Layout {
        val cx = 40.0f * TILE; val cy = 9.0f * TILE
        val gates = listOf(
            Gate(0, "Southwest Gate", 12f * TILE, 42f * TILE),
            Gate(1, "Southeast Gate", 68f * TILE, 42f * TILE)
        )
        val wps = listOf(
            listOf(14f * TILE to 39f * TILE, 22f * TILE to 30f * TILE, 38f * TILE to 23f * TILE, 40f * TILE to 16f * TILE, cx to cy),
            listOf(66f * TILE to 39f * TILE, 58f * TILE to 30f * TILE, 42f * TILE to 23f * TILE, 40f * TILE to 16f * TILE, cx to cy)
        )
        val theme = Theme(
            rgb(0x28, 0x38, 0x4E), rgb(0x3A, 0x52, 0x6E), rgb(0x88, 0xB4, 0xD8),
            rgb(0x52, 0x68, 0x80), rgb(0x48, 0x5E, 0x76), rgb(0x64, 0x7C, 0x94), rgb(0x58, 0x70, 0x88),
            rgb(0x2C, 0x22, 0x3C), rgb(0x24, 0x1A, 0x32), rgb(0x88, 0xF0, 0xFF), rgb(0x66, 0x88, 0xFF),
            rgb(0x28, 0x3B, 0x52), rgb(0x58, 0x84, 0xAA), rgb(0x70, 0x8E, 0xAA),
            rgb(0x99, 0xCC, 0xFF, 28), rgb(0x14, 0x22, 0x3C, 62), isSnow = true
        )
        return makeLayout(ArenaMap.FROSTPEAK_PASS, 39, 8, gates, wps, theme, { x, y ->
            val ty = floor(y / TILE).toInt()
            when { ty <= 14 -> "Frostpeak Keep"; ty in 15..25 -> "Glacier Bridge"; x < cx -> "West Canyon"; else -> "East Canyon" }
        }) { carve, _ ->
            // Snowy North Keep courtyard
            carve(27, 4, 53, 14, 1)
            // Single wide icy stone bridge chokepoint (8 tiles wide)
            carve(36, 14, 44, 25, 2)
            // Upper rocky ledge crossover between canyons
            carve(18, 28, 62, 32, 2)
            // Southwest & Southeast frozen canyon approaches
            carve(10, 37, 26, 44, 2)
            carve(54, 37, 70, 44, 2)
            val sp = ArrayList<Pair<Int, Int>>()
            for (ty in 10..14) for (tx in 33..47) sp.add(tx to ty)
            sp
        }
    }

    private fun buildSunkenTemple(): Layout {
        val cx = 40.0f * TILE; val cy = 39.0f * TILE
        val gates = listOf(
            Gate(0, "Northwest Gate", 10f * TILE, 7f * TILE),
            Gate(1, "North Gate", 40f * TILE, 5f * TILE),
            Gate(2, "Northeast Gate", 70f * TILE, 7f * TILE)
        )
        val wps = listOf(
            listOf(12f * TILE to 10f * TILE, 18f * TILE to 20f * TILE, 14f * TILE to 30f * TILE, 26f * TILE to 36f * TILE, cx to cy),
            listOf(40f * TILE to 9f * TILE, 34f * TILE to 19f * TILE, 46f * TILE to 27f * TILE, 40f * TILE to 34f * TILE, cx to cy),
            listOf(68f * TILE to 10f * TILE, 62f * TILE to 20f * TILE, 66f * TILE to 30f * TILE, 54f * TILE to 36f * TILE, cx to cy)
        )
        val theme = Theme(
            rgb(0x10, 0x36, 0x3A), rgb(0x16, 0x4E, 0x52), rgb(0x36, 0x8E, 0x8A),
            rgb(0x4C, 0x54, 0x3E), rgb(0x42, 0x4A, 0x36), rgb(0x5A, 0x54, 0x40), rgb(0x50, 0x4A, 0x38),
            rgb(0x22, 0x2E, 0x22), rgb(0x1A, 0x24, 0x1A), rgb(0x66, 0xFF, 0xAA), rgb(0x44, 0xEE, 0x88),
            rgb(0x12, 0x44, 0x48), rgb(0x4A, 0x6A, 0x44), rgb(0x68, 0x62, 0x4A),
            rgb(0x20, 0x48, 0x3A, 32), rgb(0x0A, 0x1E, 0x1C, 66), isWater = true
        )
        return makeLayout(ArenaMap.SUNKEN_TEMPLE, 39, 38, gates, wps, theme, { x, y ->
            val ty = floor(y / TILE).toInt()
            when { ty >= 33 -> "Sunken Sanctuary"; x < 28f * TILE -> "West Causeway"; x > 52f * TILE -> "East Causeway"; else -> "Flooded Ruins" }
        }) { carve, _ ->
            // Center-South jungle temple sanctuary
            carve(27, 33, 53, 44, 1)
            // Stepping-stone crossovers linking the winding bends
            carve(16, 19, 64, 22, 2)
            carve(18, 29, 62, 32, 2)
            val sp = ArrayList<Pair<Int, Int>>()
            for (ty in 34..37) for (tx in 33..47) sp.add(tx to ty)
            sp
        }
    }

    private fun buildVolcanicFoundry(): Layout {
        val cx = 40.0f * TILE; val cy = 40.0f * TILE
        val gates = listOf(
            Gate(0, "NW Magma Gate", 14f * TILE, 6f * TILE),
            Gate(1, "North Magma Gate", 40f * TILE, 6f * TILE),
            Gate(2, "NE Magma Gate", 66f * TILE, 6f * TILE)
        )
        val wps = listOf(
            listOf(14f * TILE to 10f * TILE, 14f * TILE to 24f * TILE, 14f * TILE to 36f * TILE, 28f * TILE to 39f * TILE, cx to cy),
            listOf(40f * TILE to 10f * TILE, 40f * TILE to 24f * TILE, 40f * TILE to 35f * TILE, cx to cy),
            listOf(66f * TILE to 10f * TILE, 66f * TILE to 24f * TILE, 66f * TILE to 36f * TILE, 52f * TILE to 39f * TILE, cx to cy)
        )
        val theme = Theme(
            rgb(0x4A, 0x16, 0x0A), rgb(0x88, 0x2A, 0x0C), rgb(0xFF, 0x77, 0x22),
            rgb(0x36, 0x30, 0x32), rgb(0x2E, 0x28, 0x2A), rgb(0x3C, 0x34, 0x38), rgb(0x32, 0x2A, 0x2E),
            rgb(0x38, 0x14, 0x12), rgb(0x2C, 0x10, 0x0E), rgb(0xFF, 0xCC, 0x44), rgb(0xFF, 0x55, 0x22),
            rgb(0x99, 0x33, 0x10), rgb(0x48, 0x3E, 0x40), rgb(0x52, 0x46, 0x4A),
            rgb(0x55, 0x1E, 0x0A, 32), rgb(0x24, 0x0A, 0x06, 68), isLava = true
        )
        return makeLayout(ArenaMap.VOLCANIC_FOUNDRY, 39, 39, gates, wps, theme, { x, y ->
            val ty = floor(y / TILE).toInt()
            when { ty >= 34 -> "Dwarven Forge"; x < 26f * TILE -> "West Obsidian Bridge"; x > 54f * TILE -> "East Obsidian Bridge"; else -> "Center Obsidian Bridge" }
        }) { carve, _ ->
            // South Dwarven forge fortress
            carve(12, 35, 68, 44, 1)
            // 3 obsidian bridges across lava rivers
            carve(12, 5, 16, 36, 2)
            carve(38, 5, 42, 36, 2)
            carve(64, 5, 68, 36, 2)
            // 2 horizontal iron-grate catwalks connecting the 3 bridges
            carve(12, 16, 68, 19, 2)
            carve(12, 26, 68, 29, 2)
            val sp = ArrayList<Pair<Int, Int>>()
            for (ty in 36..38) for (tx in 32..48) sp.add(tx to ty)
            sp
        }
    }

    private fun buildMoonlitSanctum(): Layout {
        val cx = 11.0f * TILE; val cy = 38.0f * TILE
        val gates = listOf(
            Gate(0, "North Gate", 16f * TILE, 5f * TILE),
            Gate(1, "Northeast Gate", 69f * TILE, 7f * TILE),
            Gate(2, "East Gate", 73f * TILE, 34f * TILE)
        )
        val wps = listOf(
            listOf(16f * TILE to 9f * TILE, 16f * TILE to 22f * TILE, 15f * TILE to 30f * TILE, cx to cy),
            listOf(65f * TILE to 10f * TILE, 48f * TILE to 19f * TILE, 30f * TILE to 28f * TILE, 18f * TILE to 34f * TILE, cx to cy),
            listOf(68f * TILE to 34f * TILE, 48f * TILE to 36f * TILE, 28f * TILE to 38f * TILE, cx to cy)
        )
        val theme = Theme(
            rgb(0x14, 0x24, 0x28), rgb(0x1C, 0x34, 0x38), rgb(0x46, 0x7A, 0x7E),
            rgb(0x30, 0x44, 0x48), rgb(0x28, 0x3B, 0x40), rgb(0x38, 0x4A, 0x4C), rgb(0x30, 0x40, 0x44),
            rgb(0x24, 0x1A, 0x34), rgb(0x1C, 0x14, 0x2A), rgb(0xAA, 0xFF, 0xEE), rgb(0xBB, 0x66, 0xFF),
            rgb(0x12, 0x28, 0x2C), rgb(0x34, 0x68, 0x6C), rgb(0x48, 0x60, 0x62),
            rgb(0x88, 0xCC, 0xEE, 26), rgb(0x0A, 0x1A, 0x22, 66)
        )
        return makeLayout(ArenaMap.MOONLIT_SANCTUM, 10, 37, gates, wps, theme, { x, y ->
            val tx = floor(x / TILE).toInt(); val ty = floor(y / TILE).toInt()
            when { tx <= 22 && ty >= 28 -> "Moonlit Sanctum"; ty <= 16 -> "North Glade"; tx >= 50 -> "Eastern Woods"; else -> "Silver Clearing" }
        }) { carve, _ ->
            // SW corner elven shrine courtyard
            carve(4, 30, 22, 44, 1)
            // Moonlit glade clearings connecting the 3 diagonal paths
            carve(26, 20, 42, 34, 2)
            carve(42, 16, 56, 36, 2)
            val sp = ArrayList<Pair<Int, Int>>()
            for (ty in 32..36) for (tx in 14..20) sp.add(tx to ty)
            sp
        }
    }

    val LAYOUTS: Map<ArenaMap, Layout> = mapOf(
        ArenaMap.BASTION_SIEGE to buildBastionSiege(),
        ArenaMap.CROSSROADS_CITADEL to buildCrossroadsCitadel(),
        ArenaMap.FROSTPEAK_PASS to buildFrostpeakPass(),
        ArenaMap.SUNKEN_TEMPLE to buildSunkenTemple(),
        ArenaMap.VOLCANIC_FOUNDRY to buildVolcanicFoundry(),
        ArenaMap.MOONLIT_SANCTUM to buildMoonlitSanctum()
    )

    var active: Layout = LAYOUTS[ArenaMap.BASTION_SIEGE]!!
        private set

    fun select(map: ArenaMap): Layout {
        val lay = LAYOUTS[map] ?: LAYOUTS[ArenaMap.BASTION_SIEGE]!!
        active = lay
        return lay
    }

    val BASE_CORE_X: Float get() = active.coreX
    val BASE_CORE_Y: Float get() = active.coreY
    val GATES: List<Gate> get() = active.gates
    val LANE_WAYPOINTS: List<List<Pair<Float, Float>>> get() = active.laneWaypoints
    val solid: Array<BooleanArray> get() = active.solid
    val scBlock: Array<BooleanArray> get() = active.scBlock
    val laneTile: Array<IntArray> get() = active.laneTile
    val baseSpawns: List<Pair<Int, Int>> get() = active.baseSpawns

    fun zoneNameAt(x: Float, y: Float): String = active.zoneFn(x, y)

    /**
     * v8.24: Weighted Dijkstra flow-field from the Base Crystal Core's attack ring outward to every
     * reachable open tile. Wall-hugging tiles carry a penalty (+8) so monsters & bosses naturally
     * steer down the center of every bridge, corridor, and bend, and diagonals never clip corners.
     */
    private fun buildFlowField(solid: Array<BooleanArray>, coreX: Float, coreY: Float): Array<IntArray> {
        val dist = Array(H) { IntArray(W) { Int.MAX_VALUE } }
        val wallAdj = Array(H) { BooleanArray(W) }
        for (ty in 1 until H - 1) for (tx in 1 until W - 1) {
            if (!solid[ty][tx]) {
                wallAdj[ty][tx] = solid[ty - 1][tx] || solid[ty + 1][tx] || solid[ty][tx - 1] || solid[ty][tx + 1]
            }
        }
        val pq = java.util.PriorityQueue<Int>(compareBy { key -> dist[key / W][key % W] })
        val seedR2 = (InvasionRules.BASE_ATTACK_RANGE * 0.95f) * (InvasionRules.BASE_ATTACK_RANGE * 0.95f)
        for (ty in 1 until H - 1) for (tx in 1 until W - 1) {
            if (solid[ty][tx]) continue
            val dx = (tx + 0.5f) * TILE - coreX
            val dy = (ty + 0.5f) * TILE - coreY
            if (dx * dx + dy * dy <= seedR2) {
                dist[ty][tx] = 0
                pq.add(ty * W + tx)
            }
        }
        val dirs = arrayOf(
            intArrayOf(1, 0, 10), intArrayOf(-1, 0, 10), intArrayOf(0, 1, 10), intArrayOf(0, -1, 10),
            intArrayOf(1, 1, 14), intArrayOf(-1, 1, 14), intArrayOf(1, -1, 14), intArrayOf(-1, -1, 14)
        )
        while (pq.isNotEmpty()) {
            val cur = pq.poll() ?: break
            val cy = cur / W; val cx = cur % W
            val cd = dist[cy][cx]
            for (d in dirs) {
                val nx = cx + d[0]; val ny = cy + d[1]
                if (nx !in 1 until W - 1 || ny !in 1 until H - 1) continue
                if (solid[ny][nx]) continue
                // Never cut diagonally across a solid wall corner
                if (d[0] != 0 && d[1] != 0 && (solid[cy][nx] || solid[ny][cx])) continue
                val step = d[2] + (if (wallAdj[ny][nx]) 8 else 0)
                val nd = cd + step
                if (nd < dist[ny][nx]) {
                    dist[ny][nx] = nd
                    pq.add(ny * W + nx)
                }
            }
        }
        return dist
    }

    /** Instant escape: center of the nearest reachable open tile to (x, y). */
    fun nearestOpenTile(x: Float, y: Float): Pair<Float, Float> {
        val lay = active
        val tx0 = floor(x / TILE).toInt().coerceIn(1, W - 2)
        val ty0 = floor(y / TILE).toInt().coerceIn(1, H - 2)
        if (!lay.solid[ty0][tx0] && lay.flowDist[ty0][tx0] < Int.MAX_VALUE) {
            return (tx0 + 0.5f) * TILE to (ty0 + 0.5f) * TILE
        }
        for (rad in 1..8) {
            var bestD = Int.MAX_VALUE; var bx = -1; var by = -1
            for (dy in -rad..rad) for (dx in -rad..rad) {
                if (abs(dx) != rad && abs(dy) != rad) continue
                val nx = tx0 + dx; val ny = ty0 + dy
                if (nx !in 1 until W - 1 || ny !in 1 until H - 1) continue
                val fd = lay.flowDist[ny][nx]
                if (!lay.solid[ny][nx] && fd < bestD) { bestD = fd; bx = nx; by = ny }
            }
            if (bx >= 0) return (bx + 0.5f) * TILE to (by + 0.5f) * TILE
        }
        return lay.coreX to lay.coreY
    }

    /**
     * Smooth flow-field steering target from ANY world point (x, y) toward the Base Crystal Core.
     * Escapes solid tiles immediately, never clips wall corners, and stays centered in corridors.
     */
    fun flowTarget(x: Float, y: Float): Pair<Float, Float> {
        val lay = active
        val tx = floor(x / TILE).toInt().coerceIn(1, W - 2)
        val ty = floor(y / TILE).toInt().coerceIn(1, H - 2)
        val curD = lay.flowDist[ty][tx]
        if (lay.solid[ty][tx] || curD == Int.MAX_VALUE) return nearestOpenTile(x, y)
        if (curD == 0) return lay.coreX to lay.coreY

        var bestD = curD; var bx = tx; var by = ty
        val dirs = arrayOf(
            intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1),
            intArrayOf(1, 1), intArrayOf(-1, 1), intArrayOf(1, -1), intArrayOf(-1, -1)
        )
        for (d in dirs) {
            val nx = tx + d[0]; val ny = ty + d[1]
            if (nx !in 1 until W - 1 || ny !in 1 until H - 1) continue
            if (lay.solid[ny][nx]) continue
            if (d[0] != 0 && d[1] != 0 && (lay.solid[ty][nx] || lay.solid[ny][tx])) continue
            val nd = lay.flowDist[ny][nx]
            if (nd < bestD) { bestD = nd; bx = nx; by = ny }
        }
        // Look 1 extra step ahead if straight & open for smoother corridor movement
        val stepDx = bx - tx; val stepDy = by - ty
        val lx = bx + stepDx; val ly = by + stepDy
        if (lx in 1 until W - 1 && ly in 1 until H - 1 && !lay.solid[ly][lx] &&
            (stepDx == 0 || stepDy == 0 || (!lay.solid[by][lx] && !lay.solid[ly][bx])) &&
            lay.flowDist[ly][lx] < bestD) {
            return (lx + 0.5f) * TILE to (ly + 0.5f) * TILE
        }
        return (bx + 0.5f) * TILE to (by + 0.5f) * TILE
    }

    /** Guaranteed walkable, reachable spawn coordinate at the given Enemy Gate. */
    fun safeGateSpawn(gateIdx: Int, jitterX: Float, jitterY: Float): Pair<Float, Float> {
        val lay = active
        val g = lay.gates[gateIdx.coerceIn(0, lay.gates.lastIndex)]
        val sx = g.x + jitterX; val sy = g.y + jitterY
        val tx = floor(sx / TILE).toInt().coerceIn(1, W - 2)
        val ty = floor(sy / TILE).toInt().coerceIn(1, H - 2)
        if (!lay.solid[ty][tx] && lay.flowDist[ty][tx] < Int.MAX_VALUE) return sx to sy
        return nearestOpenTile(g.x, g.y)
    }
}

object InvasionArt {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rf = RectF()
    private val path = Path()

    private fun rgb(r: Int, g: Int, b: Int, a: Int = 255) =
        (a.coerceIn(0, 255) shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)

    private fun glow(canvas: Canvas, x: Float, y: Float, r: Float, col: Int, alpha: Int, steps: Int = 4) {
        p.style = Paint.Style.FILL
        for (i in 0 until steps) {
            p.color = ((alpha / steps).coerceIn(0, 255) shl 24) or (col and 0xFFFFFF)
            canvas.drawCircle(x, y, r * (steps - i) / steps, p)
        }
    }

    private fun drawOctagon(canvas: Canvas, cx: Float, cy: Float, r: Float, col: Int) {
        p.style = Paint.Style.FILL
        p.color = col
        path.reset()
        for (i in 0 until 8) {
            val a = i * 0.785398f + 0.392699f
            val px = cx + cos(a) * r; val py = cy + sin(a) * r
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, p)
    }

    fun drawFloorAndWalls(canvas: Canvas, camX: Float, camY: Float, viewW: Float, viewH: Float, time: Float, baseHpFrac: Float, baseFlash: Float, map: ArenaMap? = null, res: android.content.res.Resources? = null) {
        val lay = InvasionMap.active
        val th = lay.theme
        val T = InvasionMap.TILE
        val x0 = max(0, floor((camX - viewW / 2f) / T).toInt() - 1)
        val x1 = min(InvasionMap.W - 1, floor((camX + viewW / 2f) / T).toInt() + 1)
        val y0 = max(0, floor((camY - viewH / 2f) / T).toInt() - 1)
        val y1 = min(InvasionMap.H - 1, floor((camY + viewH / 2f) / T).toInt() + 1)
        val coreTx = floor(lay.coreX / T).toInt() - 1
        val coreTy = floor(lay.coreY / T).toInt() - 1
        val waveAnim = 0.5f + 0.5f * sin(time * 2.4f)

        p.shader = null
        p.style = Paint.Style.FILL
        val painted888 = map != null && res != null &&
            MapFloors.draw(canvas, map, res, InvasionMap.W * T, InvasionMap.H * T, camX, camY, viewW, viewH)
        for (ty in y0..y1) {
            for (tx in x0..x1) {
                val left = tx * T; val top = ty * T
                val h = ((tx * 73856093) xor (ty * 19349663)) and 0xFF
                val kind = lay.laneTile[ty][tx]
                val isCore = tx in coreTx..(coreTx + 1) && ty in coreTy..(coreTy + 1)
                when {
                    lay.solid[ty][tx] && !isCore -> {
                        if (th.isLava) {
                            // Animated glowing molten lava rivers
                            val shimmer = 0.5f + 0.5f * sin(time * 3.0f + (tx + ty) * 0.45f)
                            p.color = th.wallDark; canvas.drawRect(left, top, left + T + 0.5f, top + T + 0.5f, p)
                            p.color = if (shimmer > 0.55f) th.wallBevel else th.wallMid
                            canvas.drawRect(left + 4f, top + 4f, left + T - 4f, top + T - 4f, p)
                        } else if (th.isWater) {
                            // Shimmering moat / temple pool water
                            val shimmer = 0.5f + 0.5f * sin(time * 2.0f + tx * 0.5f + ty * 0.35f)
                            p.color = th.wallDark; canvas.drawRect(left, top, left + T + 0.5f, top + T + 0.5f, p)
                            p.color = if (shimmer > 0.65f) th.wallBevel else th.wallMid
                            canvas.drawRect(left + 6f, top + 12f, left + T - 6f, top + 20f, p)
                        } else {
                            // Sculpted cliff / snowy ridge / elven forest wall
                            p.color = th.wallDark; canvas.drawRect(left, top, left + T + 0.5f, top + T + 0.5f, p)
                            p.color = th.wallMid; canvas.drawRect(left + 3f, top + 3f, left + T - 3f, top + T - 8f, p)
                            p.color = th.wallBevel; canvas.drawRect(left + 3f, top + 3f, left + T - 3f, top + 9f, p)
                            if (th.isSnow && (h and 15) == 0) {
                                p.color = rgb(0xC8, 0xE6, 0xFF, 160)
                                canvas.drawCircle(left + T * 0.5f, top + T * 0.45f, 16f, p)
                            }
                        }
                    }
                    kind == 1 -> {
                        if (!painted888) {
                            p.color = if ((tx + ty) % 2 == 0) th.courtA else th.courtB
                            canvas.drawRect(left, top, left + T + 0.5f, top + T + 0.5f, p)
                        }
                        p.style = Paint.Style.STROKE; p.strokeWidth = 1.1f; p.color = rgb(0, 0, 0, 55)
                        canvas.drawRect(left, top, left + T, top + T, p)
                        p.style = Paint.Style.FILL
                    }
                    kind == 3 -> {
                        if (!painted888) {
                            p.color = if ((tx + ty) % 2 == 0) th.gatePadA else th.gatePadB
                            canvas.drawRect(left, top, left + T + 0.5f, top + T + 0.5f, p)
                        }
                    }
                    else -> {
                        if (!painted888) {
                            p.color = if ((tx + ty) % 2 == 0) th.roadA else th.roadB
                            canvas.drawRect(left, top, left + T + 0.5f, top + T + 0.5f, p)
                        }
                        if ((h and 7) == 0) {
                            p.color = rgb(255, 255, 255, if (th.isSnow) 36 else 18)
                            canvas.drawCircle(left + 18f + (h % 24), top + 18f + ((h shr 3) % 24), 4.5f, p)
                        }
                    }
                }
            }
        }

        val cx = lay.coreX; val cy = lay.coreY
        val pulse = 0.75f + 0.25f * waveAnim
        val hpCol = when {
            baseFlash > 0f -> rgb(0xFF, 0x44, 0x44)
            baseHpFrac < 0.35f -> rgb(0xFF, 0x55, 0x33)
            baseHpFrac < 0.65f -> rgb(0xFF, 0xCC, 0x44)
            else -> th.coreColor
        }
        p.color = rgb(0, 0, 0, 100); canvas.drawCircle(cx, cy + 10f, 134f, p)
        drawOctagon(canvas, cx, cy, 126f, th.courtA)
        drawOctagon(canvas, cx, cy, 108f, th.roadA)
        drawOctagon(canvas, cx, cy, 86f, th.wallDark)
        glow(canvas, cx, cy, 148f, hpCol, (55 * pulse).toInt(), 4)
        p.style = Paint.Style.STROKE; p.strokeWidth = 3.5f
        p.color = (((180 * pulse).toInt().coerceIn(0, 255)) shl 24) or (hpCol and 0xFFFFFF)
        canvas.drawCircle(cx, cy, 118f, p)
        p.style = Paint.Style.FILL

        for (g in lay.gates) {
            if (abs(g.x - camX) > viewW / 2f + 220f || abs(g.y - camY) > viewH / 2f + 220f) continue
            glow(canvas, g.x, g.y, 105f, th.gateGlow, (65 * pulse).toInt(), 4)
            p.color = rgb(0x18, 0x0A, 0x16); canvas.drawCircle(g.x, g.y, 66f, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 3.5f
            p.color = (((190 * pulse).toInt().coerceIn(0, 255)) shl 24) or (th.gateGlow and 0xFFFFFF)
            canvas.drawCircle(g.x, g.y, 58f, p)
            p.style = Paint.Style.FILL
        }
    }

    fun drawUpperStructures(canvas: Canvas, camX: Float, camY: Float, viewW: Float, viewH: Float, time: Float, baseHpFrac: Float, baseFlash: Float) {
        val lay = InvasionMap.active
        val th = lay.theme
        val cx = lay.coreX; val cy = lay.coreY
        val pulse = 0.76f + 0.24f * sin(time * 3.0f)
        val hpCol = when {
            baseFlash > 0f -> rgb(0xFF, 0x33, 0x33)
            baseHpFrac < 0.35f -> rgb(0xFF, 0x55, 0x33)
            baseHpFrac < 0.65f -> rgb(0xFF, 0xCC, 0x44)
            else -> th.coreColor
        }
        if (abs(cx - camX) < viewW / 2f + 220f && abs(cy - camY) < viewH / 2f + 240f) {
            p.style = Paint.Style.FILL
            p.color = th.courtA; rf.set(cx - 42f, cy - 26f, cx + 42f, cy + 32f); canvas.drawRoundRect(rf, 10f, 10f, p)
            p.color = th.wallBevel; rf.set(cx - 34f, cy - 30f, cx + 34f, cy - 10f); canvas.drawRoundRect(rf, 6f, 6f, p)
            val bob = sin(time * 2.4f) * 6f
            val topY = cy - 134f + bob
            glow(canvas, cx, cy - 72f + bob, 68f, hpCol, (95 * pulse).toInt(), 4)
            path.reset()
            path.moveTo(cx, topY); path.lineTo(cx + 28f, cy - 68f + bob); path.lineTo(cx, cy - 22f + bob); path.lineTo(cx - 28f, cy - 68f + bob); path.close()
            p.color = hpCol; canvas.drawPath(path, p)
            path.reset()
            path.moveTo(cx, topY); path.lineTo(cx, cy - 22f + bob); path.lineTo(cx - 28f, cy - 68f + bob); path.close()
            p.color = rgb(0xFF, 0xFF, 0xFF, 110); canvas.drawPath(path, p)
            if (baseHpFrac < 0.65f) {
                p.style = Paint.Style.STROKE; p.strokeWidth = 2.5f; p.color = rgb(0x18, 0x08, 0x08)
                canvas.drawLine(cx - 12f, cy - 86f + bob, cx + 8f, cy - 62f + bob, p)
                canvas.drawLine(cx + 8f, cy - 62f + bob, cx - 6f, cy - 42f + bob, p)
                p.style = Paint.Style.FILL
            }
            canvas.save(); canvas.translate(cx, cy - 72f + bob); canvas.rotate(time * 40f)
            p.style = Paint.Style.STROKE; p.strokeWidth = 2.8f; p.color = rgb(0xFF, 0xEE, 0x88, 210)
            rf.set(-44f, -15f, 44f, 15f); canvas.drawOval(rf, p)
            canvas.restore()
            p.style = Paint.Style.FILL
        }
        for (g in lay.gates) {
            if (abs(g.x - camX) > viewW / 2f + 220f || abs(g.y - camY) > viewH / 2f + 220f) continue
            p.style = Paint.Style.FILL
            p.color = rgb(0x22, 0x16, 0x26)
            canvas.drawRect(g.x - 54f, g.y - 96f, g.x - 30f, g.y + 18f, p)
            canvas.drawRect(g.x + 30f, g.y - 96f, g.x + 54f, g.y + 18f, p)
            canvas.drawRect(g.x - 62f, g.y - 114f, g.x + 62f, g.y - 88f, p)
            p.color = (((190 * pulse).toInt().coerceIn(0, 255)) shl 24) or (th.gateGlow and 0xFFFFFF)
            rf.set(g.x - 28f, g.y - 86f, g.x + 28f, g.y + 12f); canvas.drawOval(rf, p)
            p.color = rgb(0xFF, 0xCC, 0xDD, (190 * pulse).toInt())
            rf.set(g.x - 14f, g.y - 64f, g.x + 14f, g.y - 8f); canvas.drawOval(rf, p)
        }
    }

    fun drawTwilightOverlay(canvas: Canvas, w: Float, h: Float) {
        val th = InvasionMap.active.theme
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(0f, 0f, 0f, h, th.overlayTop, th.overlayBot, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null
    }

    /** Data-driven minimap rendering exact terrain/hazards/lanes/base/gates/monsters for all 6 Invasion maps. */
    fun drawMinimap(
        canvas: Canvas,
        left: Float,
        top: Float,
        mapW: Float,
        mapH: Float,
        hx: Float,
        hz: Float,
        remotes: List<Triple<Float, Float, Int>>,
        monsters: List<Triple<Float, Float, Boolean>>
    ) {
        val lay = InvasionMap.active
        val th = lay.theme
        p.style = Paint.Style.FILL
        p.shader = null
        p.color = rgb(0x0A, 0x0E, 0x14, 195)
        rf.set(left - 3f, top - 3f, left + mapW + 3f, top + mapH + 3f)
        canvas.drawRoundRect(rf, 8f, 8f, p)

        val sx = mapW / (InvasionMap.W * InvasionMap.TILE)
        val sy = mapH / (InvasionMap.H * InvasionMap.TILE)
        val cellW = mapW / InvasionMap.W * 2f + 0.5f
        val cellH = mapH / InvasionMap.H * 2f + 0.5f
        p.color = th.minimapWall
        canvas.drawRect(left, top, left + mapW, top + mapH, p)

        // Draw exact carved lanes & base courtyard in 2x2 tile steps (fast, zero allocations)
        var ty = 0
        while (ty < InvasionMap.H) {
            var tx = 0
            while (tx < InvasionMap.W) {
                val k = lay.laneTile[ty][tx]
                if (k > 0) {
                    p.color = if (k == 1) th.minimapCourt else th.minimapRoad
                    canvas.drawRect(left + tx * InvasionMap.TILE * sx, top + ty * InvasionMap.TILE * sy,
                        left + tx * InvasionMap.TILE * sx + cellW, top + ty * InvasionMap.TILE * sy + cellH, p)
                }
                tx += 2
            }
            ty += 2
        }

        // Base Crystal Core
        p.color = th.coreColor
        canvas.drawCircle(left + lay.coreX * sx, top + lay.coreY * sy, 4.8f, p)
        // Enemy Siege Gates
        p.color = th.gateGlow
        for (g in lay.gates) canvas.drawCircle(left + g.x * sx, top + g.y * sy, 3.6f, p)
        // Monsters & Bosses
        for ((mx, my, isBoss) in monsters) {
            p.color = if (isBoss) rgb(0xFF, 0xDD, 0x33) else rgb(0xFF, 0x77, 0x33)
            canvas.drawCircle(left + mx * sx, top + my * sy, if (isBoss) 3.6f else 1.9f, p)
        }
        // Frame
        p.style = Paint.Style.STROKE; p.strokeWidth = 1.5f; p.color = th.coreColor
        canvas.drawRect(left, top, left + mapW, top + mapH, p)
        p.style = Paint.Style.FILL
        // Players
        for ((rx, ry, col) in remotes) {
            p.color = col; canvas.drawCircle(left + rx * sx, top + ry * sy, 3.0f, p)
        }
        p.color = Color.WHITE; canvas.drawCircle(left + hx * sx, top + hz * sy, 3.8f, p)
        p.color = rgb(0xFF, 0xEE, 0x55); canvas.drawCircle(left + hx * sx, top + hz * sy, 2.2f, p)
    }
}
