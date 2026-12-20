package com.vortex.mmorpg

/**
 * v7.76 Cobblestone wall segments: short ruined walls scattered over the open map.
 * Pure rules (no Android). Seeded, so every phone gets the same walls.
 *
 * A segment is a straight run of 2-6 tiles or an L. Its tiles are solid for walking and line of sight,
 * like the border walls. A segment is only kept if:
 *  - every tile is open ground, not a feature, grave, reserved tile, prop tile or blocker, and clear of prop footprints;
 *  - it stays off the passages, the doorway roads and the border margin;
 *  - it keeps a gap from every other segment;
 *  - afterwards every open tile is still reachable and no open tile is squeezed (each open tile keeps
 *    at least two open neighbours), so no pocket or narrow dead end appears.
 */
object WallRules {
    const val SEED = 0x7A76C0B5
    const val TILE = 60f
    const val PER_ROOM = 4          // segments wanted in each former room area
    const val ON_OLD_WALLS = 12     // segments wanted on the old wall lines
    const val GAP_TILES = 3         // gap between two segments (Chebyshev)
    const val ROAD_CLEAR = 1.6f     // tiles from a doorway road
    const val PROP_CLEAR = 10f      // pixels between a wall tile and a prop footprint

    class Seg(val tiles: List<Pair<Int, Int>>, val shape: Int, val variant: Int)

    private fun inArea(a: IntArray, tx: Int, ty: Int, m: Int) =
        tx >= a[0] - m && tx < a[0] + a[2] + m && ty >= a[1] - m && ty < a[1] + a[3] + m

    /** Tiles of one segment: shape 0 horizontal, 1 vertical, 2..5 L shapes. */
    fun shapeTiles(shape: Int, len: Int, x: Int, y: Int): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>()
        when (shape) {
            0 -> for (i in 0 until len) out.add((x + i) to y)
            1 -> for (i in 0 until len) out.add(x to (y + i))
            else -> {
                val a = maxOf(2, len / 2 + 1)
                val b = maxOf(2, len - a + 1)
                when (shape) {
                    2 -> { for (i in 0 until a) out.add((x + i) to y); for (j in 1 until b) out.add((x + a - 1) to (y + j)) }
                    3 -> { for (i in 0 until a) out.add((x + i) to y); for (j in 1 until b) out.add(x to (y + j)) }
                    4 -> { for (j in 0 until a) out.add(x to (y + j)); for (i in 1 until b) out.add((x + i) to (y + a - 1)) }
                    else -> { for (j in 0 until a) out.add(x to (y + j)); for (i in 1 until b) out.add((x - i) to (y + a - 1)) }
                }
            }
        }
        return out
    }

    /**
     * [solidOld] is the walled map (tells old wall lines from rooms), [open] the current open map (true = solid).
     * [reserved] marks graves and their neighbours and the like. [propTiles] are tiles holding a prop or blocker,
     * [propBoxes] the prop footprints ([l, t, r, b] in pixels).
     * Returns the segments; the caller marks their tiles solid.
     */
    fun generate(mapW: Int, mapH: Int, rooms: List<IntArray>, passages: List<IntArray>,
                 solidOld: (Int, Int) -> Boolean, open: (Int, Int) -> Boolean, reserved: (Int, Int) -> Boolean,
                 propTiles: Set<Pair<Int, Int>>, propBoxes: List<FloatArray>,
                 roads: List<FloatArray>, seed: Int = SEED): List<Seg> {
        val rng = SceneryRules.Rng(seed)
        val occ = Array(mapH) { y -> BooleanArray(mapW) { x -> open(x, y) } }
        val segTiles = HashSet<Pair<Int, Int>>()
        val out = ArrayList<Seg>()

        fun roadDist(tx: Int, ty: Int): Float = SceneryRules.roadDist(roads, tx, ty)

        fun tileOk(tx: Int, ty: Int): Boolean {
            if (tx < 3 || ty < 3 || tx >= mapW - 3 || ty >= mapH - 3) return false
            if (occ[ty][tx] || reserved(tx, ty) || SceneryRules.onFeature(tx, ty)) return false
            if ((tx to ty) in propTiles) return false
            for (p in passages) if (inArea(p, tx, ty, 1)) return false
            if (roadDist(tx, ty) < ROAD_CLEAR) return false
            // gap from other segments
            for (dy in -GAP_TILES..GAP_TILES) for (dx in -GAP_TILES..GAP_TILES) if (((tx + dx) to (ty + dy)) in segTiles) return false
            // keep a 2-tile gap from other solid things (features, blockers, border), so no one-tile squeeze
            for (dy in -2..2) for (dx in -2..2) {
                val ax = tx + dx; val ay = ty + dy
                if (ax < 0 || ay < 0 || ax >= mapW || ay >= mapH) return false
                if (open(ax, ay) && !((ax to ay) in segTiles)) return false
            }
            // prop footprints
            val l = tx * TILE - PROP_CLEAR; val t = ty * TILE - PROP_CLEAR
            val r = (tx + 1) * TILE + PROP_CLEAR; val b = (ty + 1) * TILE + PROP_CLEAR
            for (pb in propBoxes) if (l < pb[2] && pb[0] < r && t < pb[3] && pb[1] < b) return false
            // a wall tile never sits right next to a feature or reserved tile
            for (dy in -1..1) for (dx in -1..1) {
                val ax = tx + dx; val ay = ty + dy
                if (ax < 0 || ay < 0 || ax >= mapW || ay >= mapH) return false
                if (SceneryRules.onFeature(ax, ay) || reserved(ax, ay)) return false
            }
            return true
        }

        fun allReachableAndOpen(): Boolean {
            var total = 0
            var sx = -1; var sy = -1
            for (y in 0 until mapH) for (x in 0 until mapW) if (!occ[y][x]) { total++; if (sx < 0) { sx = x; sy = y } }
            if (sx < 0) return false
            val seen = Array(mapH) { BooleanArray(mapW) }
            val qx = IntArray(mapW * mapH); val qy = IntArray(mapW * mapH)
            var head = 0; var tail = 0
            qx[tail] = sx; qy[tail] = sy; tail++; seen[sy][sx] = true
            var n = 0
            while (head < tail) {
                val x = qx[head]; val y = qy[head]; head++; n++
                for (d in 0 until 4) {
                    val nx = x + (if (d == 0) 1 else if (d == 1) -1 else 0)
                    val ny = y + (if (d == 2) 1 else if (d == 3) -1 else 0)
                    if (nx < 0 || ny < 0 || nx >= mapW || ny >= mapH || seen[ny][nx] || occ[ny][nx]) continue
                    seen[ny][nx] = true; qx[tail] = nx; qy[tail] = ny; tail++
                }
            }
            if (n != total) return false
            // no squeezed tiles: every open tile keeps at least two open neighbours (4-way)
            for (y in 1 until mapH - 1) for (x in 1 until mapW - 1) {
                if (occ[y][x]) continue
                var k = 0
                if (!occ[y][x + 1]) k++
                if (!occ[y][x - 1]) k++
                if (!occ[y + 1][x]) k++
                if (!occ[y - 1][x]) k++
                if (k < 2) return false
            }
            return true
        }

        fun tryPlace(tiles: List<Pair<Int, Int>>, shape: Int, variant: Int): Boolean {
            for ((tx, ty) in tiles) if (!tileOk(tx, ty)) return false
            for ((tx, ty) in tiles) occ[ty][tx] = true
            if (!allReachableAndOpen()) {
                for ((tx, ty) in tiles) occ[ty][tx] = false
                return false
            }
            for (t in tiles) segTiles.add(t)
            out.add(Seg(tiles, shape, variant))
            return true
        }

        fun attempt(x: Int, y: Int): Boolean {
            val shape = rng.nextInt(6)
            val len = 2 + rng.nextInt(5)
            val variant = rng.nextInt(4)
            return tryPlace(shapeTiles(shape, len, x, y), shape, variant)
        }

        // several per former room area
        for (r in rooms) {
            var placed = 0
            var tries = 400
            while (placed < PER_ROOM && tries-- > 0) {
                val x = r[0] + rng.nextInt(r[2])
                val y = r[1] + rng.nextInt(r[3])
                if (attempt(x, y)) placed++
            }
        }
        // some on the old wall lines
        val oldWalls = ArrayList<Pair<Int, Int>>()
        for (y in 3 until mapH - 3) for (x in 3 until mapW - 3) if (solidOld(x, y) && !open(x, y)) oldWalls.add(x to y)
        var placedOld = 0
        var tries = 1500
        while (placedOld < ON_OLD_WALLS && tries-- > 0 && oldWalls.isNotEmpty()) {
            val (x, y) = oldWalls[rng.nextInt(oldWalls.size)]
            if (attempt(x, y)) placedOld++
        }
        return out
    }
    // ---- v7.77 layout touch-ups (only the segments named below change) ----
    /** Tiles of the v7.76 L-shaped segment in the close-up's top-right corner, removed so the corner opens up. */
    val TOP_RIGHT_L = listOf(64 to 15, 64 to 16, 64 to 17, 65 to 17, 66 to 17)
    /** Bottom tile removed from the long vertical segment at x=52 (close-up bottom left). */
    val BOTTOM_LEFT_END = 52 to 25
    /** v7.77 showpiece: ruined gateway in the top-right corner area. Solid tiles; the opening between them is walkable. */
    val ARCH_LEFT = listOf(61 to 14, 62 to 14)
    val ARCH_RIGHT = listOf(65 to 14, 66 to 14)
    val ARCH_OPEN = listOf(63 to 14, 64 to 14)
    const val BORDER_GAP = 3   // open tiles required between a cobblestone tile and the border walls

    private fun borderGap(mapW: Int, mapH: Int, x: Int, y: Int) = minOf(x - 1, y - 1, mapW - 2 - x, mapH - 2 - y) - 1

    /** Applies the v7.77 touch-ups to the v7.76 segments. Returns the new segment list. */
    fun retouch(mapW: Int, mapH: Int, segs: List<Seg>): List<Seg> {
        val out = ArrayList<Seg>()
        for (s in segs) {
            if (s.tiles.toSet() == TOP_RIGHT_L.toSet()) continue
            var tiles = s.tiles.filter { it != BOTTOM_LEFT_END }
            tiles = tiles.filter { borderGap(mapW, mapH, it.first, it.second) >= BORDER_GAP }
            if (tiles.size < 2) continue   // a lone leftover tile is dropped
            out.add(if (tiles.size == s.tiles.size) s else Seg(tiles, s.shape, s.variant))
        }
        out.add(Seg(ARCH_LEFT, 0, 1))
        out.add(Seg(ARCH_RIGHT, 0, 1))
        return out
    }
}
