package com.vortex.mmorpg

/**
 * v7.74 Scenery: where the dead trees, bones, crystals and the rest go.
 *
 * Pure rules (no Android): the same fixed map and the same fixed seed give the
 * same layout on every phone, so nothing needs to be synced. Props are drawn by
 * SceneryArt; GameView only feeds in the map and draws what comes out.
 *
 * Rules of the road:
 *  - nothing on a room feature (crypt, pond, chapel, statue, well, garden, gate,
 *    the graveyard plot) or next to a grave;
 *  - tall props keep the passages and the "roads" (door to room centre) clear;
 *  - flat ground marks (cracks, bones, mist...) may lie anywhere free, but never
 *    block;
 *  - only three kinds block movement (great dead tree, boulder, broken pillar),
 *    only on a tile with a free 5x5 around it, far from doors, roads and each
 *    other, and a few per room - so no pocket, corridor or spawn is ever sealed.
 */
object SceneryRules {
    const val SEED = 0x7A74C0DE
    const val TILE = 60f

    // ---- kinds (append-only; the numbers are not saved anywhere) ----
    const val TREE = 0
    const val GREAT_TREE = 1   // blocks
    const val STUMP = 2
    const val LOG = 3
    const val BUSH = 4
    const val THORNS = 5
    const val ROCKS = 6
    const val BOULDER = 7      // blocks
    const val BONES = 8
    const val SKULLS = 9
    const val RIBS = 10
    const val GRAVE = 11
    const val PILLAR = 12      // blocks
    const val RUIN = 13
    const val CRYSTAL = 14   // v7.75: kept (append-only) but never placed
    const val RUNE = 15
    const val MIST = 16
    const val WISPS = 17
    const val CRACKS = 18
    const val SCORCH = 19
    const val CAMPFIRE = 20
    const val CART = 21
    const val BANNER = 22
    const val KIND_COUNT = 23

    val KIND_NAMES = arrayOf("dead tree", "great dead tree", "stump", "fallen log", "dead bush", "thorns",
        "rocks", "boulder", "bones", "skull pile", "giant ribcage", "gravestone", "broken pillar", "ruin wall",
        "vortex crystal", "rune stone", "ground mist", "wisps", "cracked ground", "scorch mark",
        "burnt campfire", "broken cart", "tattered banner")

    /** Tall props are drawn in the depth-sorted pass (behind or in front of heroes and monsters). */
    private val TALL = booleanArrayOf(true, true, false, false, false, false, false, true, false, false, true,
        true, true, true, true, true, false, false, false, false, false, true, true)
    private val BLOCKS = booleanArrayOf(false, true, false, false, false, false, false, true, false, false, false,
        false, true, false, false, false, false, false, false, false, false, false, false)
    /** Footprint radius in pixels, used for spacing. */
    private val RADIUS = floatArrayOf(26f, 40f, 16f, 36f, 18f, 22f, 14f, 34f, 14f, 14f, 36f, 18f, 28f, 38f, 26f,
        24f, 30f, 20f, 28f, 28f, 22f, 40f, 16f)

    fun isTall(kind: Int) = TALL[kind]
    fun blocksKind(kind: Int) = BLOCKS[kind]
    fun radius(kind: Int) = RADIUS[kind]
    fun scale(size: Int) = when (size) { 0 -> 0.85f; 2 -> 1.2f; else -> 1.0f }

    // ---- themes: one per room, in room order, then the passages ----
    const val T_GRAVEYARD = 0
    const val T_CRYPT = 1
    const val T_SWAMP = 2
    const val T_CHAPEL = 3
    const val T_SHRINE = 4
    const val T_VILLAGE = 5
    const val T_GARDEN = 6
    const val T_GATE = 7
    const val T_PASSAGE = 8
    val THEME_NAMES = arrayOf("reaper's graveyard", "skull throne crypt", "necromancer's circle", "haunted bell tower", "dragon skeleton",
        "cursed soul fountain", "witch's hut", "vortex portal", "passage")
    private val ROOM_THEMES = intArrayOf(T_GRAVEYARD, T_CRYPT, T_SWAMP, T_CHAPEL, T_SHRINE, T_VILLAGE, T_GARDEN, T_GATE)

    /** Props per free tile, by theme. */
    private val DENSITY = doubleArrayOf(0.36, 0.32, 0.38, 0.32, 0.36, 0.34, 0.38, 0.34, 0.16)
    const val DENSITY_MIN = 0.12
    const val DENSITY_MAX = 0.45
    const val MAX_BLOCKERS_PER_ROOM = 5
    const val BLOCKERS_WANTED = 3

    /** kind, weight, kind, weight ... */
    private val MIX: Array<IntArray> = arrayOf(
        // graveyard: dead trees, graves, bones, mist
        intArrayOf(TREE, 11, GREAT_TREE, 3, GRAVE, 12, BONES, 8, SKULLS, 5, RIBS, 3, BUSH, 5, THORNS, 4, ROCKS, 4,
            MIST, 7, CRACKS, 4, STUMP, 3, CRYSTAL, 1, WISPS, 3, BOULDER, 2, LOG, 2),
        // crypt: ruins, pillars, graves, skulls, a little vortex
        intArrayOf(PILLAR, 5, RUIN, 9, GRAVE, 8, SKULLS, 6, BONES, 6, CRACKS, 7, ROCKS, 5, TREE, 4, MIST, 5,
            RUNE, 4, CRYSTAL, 3, BANNER, 3, BOULDER, 3, BUSH, 3, WISPS, 3, STUMP, 2),
        // pond: dead reeds and logs, mist, wisps
        intArrayOf(TREE, 10, GREAT_TREE, 3, STUMP, 7, LOG, 8, BUSH, 8, THORNS, 5, MIST, 12, WISPS, 9, ROCKS, 4,
            BONES, 3, SKULLS, 2, RIBS, 2, CRYSTAL, 2, BOULDER, 2, CRACKS, 2),
        // chapel: ruins, banners, rune stones
        intArrayOf(RUIN, 9, PILLAR, 5, BANNER, 7, GRAVE, 7, CRACKS, 6, RUNE, 4, CRYSTAL, 4, TREE, 5, BONES, 4,
            ROCKS, 4, MIST, 4, CAMPFIRE, 2, WISPS, 3, BOULDER, 2, SKULLS, 2),
        // angel shrine: vortex crystals and rune stones
        intArrayOf(CRYSTAL, 14, RUNE, 10, WISPS, 9, MIST, 8, ROCKS, 5, BOULDER, 3, TREE, 4, CRACKS, 5, PILLAR, 3,
            BUSH, 3, BONES, 2, GREAT_TREE, 1, RUIN, 2),
        // well: a ruined camp
        intArrayOf(CART, 5, CAMPFIRE, 5, BANNER, 5, STUMP, 6, LOG, 6, TREE, 6, BUSH, 5, ROCKS, 5, BONES, 4,
            SKULLS, 3, RUIN, 5, SCORCH, 4, CRACKS, 3, BOULDER, 2, MIST, 3, RUNE, 2, GRAVE, 3),
        // garden: thorns and dead brush
        intArrayOf(THORNS, 12, BUSH, 10, TREE, 8, GREAT_TREE, 3, GRAVE, 4, BONES, 4, STUMP, 4, LOG, 4, MIST, 6,
            WISPS, 5, ROCKS, 3, CRYSTAL, 2, SKULLS, 2, BOULDER, 2),
        // gate: scorched ground, burnt camps, banners, bones
        intArrayOf(SCORCH, 12, CAMPFIRE, 6, CART, 6, BANNER, 7, RIBS, 4, SKULLS, 6, BONES, 7, CRACKS, 8,
            BOULDER, 4, PILLAR, 3, RUIN, 5, TREE, 4, ROCKS, 6, RUNE, 3, CRYSTAL, 2, MIST, 3),
        // passages: flat marks only
        intArrayOf(BONES, 4, CRACKS, 5, ROCKS, 4, SCORCH, 2, MIST, 4, BUSH, 3)
    )

    fun themeOfZone(zone: Int) = if (zone < ROOM_THEMES.size) ROOM_THEMES[zone] else T_PASSAGE
    fun mixOf(theme: Int): IntArray = MIX[theme]

    /** Room features, inclusive tile boxes x0,y0,x1,y1, with a margin for their drawings. Nothing goes here. */
    val FEATURES: List<IntArray> = listOf(
        intArrayOf(3, 12, 16, 21),   // graveyard plot: tombstones, dead tree, bones, graves
        intArrayOf(24, 5, 32, 13),   // crypt, steps, gargoyles
        intArrayOf(44, 7, 54, 16),   // pond and lilies
        intArrayOf(65, 5, 74, 13),   // chapel, bell
        intArrayOf(6, 31, 12, 38),   // weeping angel
        intArrayOf(26, 32, 32, 38),  // well
        intArrayOf(45, 31, 53, 38),  // wildflower garden
        intArrayOf(65, 39, 75, 44)   // iron gate
    )

    class Prop(val kind: Int, val variant: Int, val size: Int, val x: Float, val y: Float,
               val tx: Int, val ty: Int, val h: Int, val zone: Int) {
        val tall get() = TALL[kind]
        val blocks get() = BLOCKS[kind]
        /** Kept in the low-detail setting (every blocker stays - it still blocks). */
        val lite get() = blocks || ((h ushr 5) and 0x7F) < 56
        /** A crow sits on about one dead tree in four. */
        val crow get() = kind == TREE && ((h ushr 12) and 3) == 0
        val phase get() = ((h ushr 3) and 0xFF) / 255f * 6.2831855f
        val scale get() = scale(size)
    }

    /** A tiny deterministic generator (xorshift32). Same numbers on every JVM and phone. */
    class Rng(seed: Int) {
        private var s = if (seed == 0) 0x1234567 else seed
        fun next(): Int { var x = s; x = x xor (x shl 13); x = x xor (x ushr 17); x = x xor (x shl 5); s = x; return x }
        fun nextInt(n: Int): Int = (next() ushr 1) % n
    }

    private fun inBox(b: IntArray, tx: Int, ty: Int) = tx >= b[0] && tx <= b[2] && ty >= b[1] && ty <= b[3]
    fun onFeature(tx: Int, ty: Int): Boolean { for (b in FEATURES) if (inBox(b, tx, ty)) return true; return false }
    private fun inArea(a: IntArray, tx: Int, ty: Int, m: Int) =
        tx >= a[0] - m && tx < a[0] + a[2] + m && ty >= a[1] - m && ty < a[1] + a[3] + m

    /** True when a passage (grown by [m] tiles) covers the tile. */
    fun nearPassage(passages: List<IntArray>, tx: Int, ty: Int, m: Int): Boolean {
        for (p in passages) if (inArea(p, tx, ty, m)) return true
        return false
    }

    /** The "roads": for each room, a line from its centre to each doorway. Returns [x1,y1,x2,y2] in tile units. */
    fun roads(rooms: List<IntArray>, passages: List<IntArray>): List<FloatArray> {
        val out = ArrayList<FloatArray>()
        for (r in rooms) {
            val cx = r[0] + r[2] / 2f
            val cy = r[1] + r[3] / 2f
            for (p in passages) {
                // the passage touches or overlaps the room
                val touches = p[0] <= r[0] + r[2] && p[0] + p[2] >= r[0] && p[1] <= r[1] + r[3] && p[1] + p[3] >= r[1]
                if (touches) out.add(floatArrayOf(cx, cy, p[0] + p[2] / 2f, p[1] + p[3] / 2f))
            }
        }
        return out
    }

    /** Distance, in tiles, from a tile centre to the nearest road. */
    fun roadDist(roads: List<FloatArray>, tx: Int, ty: Int): Float {
        val px = tx + 0.5f
        val py = ty + 0.5f
        var best = 1e9f
        for (s in roads) {
            val dx = s[2] - s[0]; val dy = s[3] - s[1]
            val l2 = dx * dx + dy * dy
            var t = if (l2 <= 0f) 0f else ((px - s[0]) * dx + (py - s[1]) * dy) / l2
            if (t < 0f) t = 0f; if (t > 1f) t = 1f
            val qx = s[0] + dx * t - px; val qy = s[1] + dy * t - py
            val d = Math.sqrt((qx * qx + qy * qy).toDouble()).toFloat()
            if (d < best) best = d
        }
        return best
    }

    /** Tall props stay this far (tiles) from a road; blockers this far. */
    const val TALL_ROAD_CLEAR = 1.4f
    const val BLOCK_ROAD_CLEAR = 2.8f

    /** Free tiles of a zone: open, not on a feature, not reserved by the caller. */
    fun freeTiles(area: IntArray, mapW: Int, mapH: Int, solid: (Int, Int) -> Boolean,
                  reserved: (Int, Int) -> Boolean): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>()
        for (ty in area[1] until area[1] + area[3]) for (tx in area[0] until area[0] + area[2]) {
            if (tx < 0 || ty < 0 || tx >= mapW || ty >= mapH) continue
            if (solid(tx, ty) || onFeature(tx, ty) || reserved(tx, ty)) continue
            out.add(tx to ty)
        }
        return out
    }

    // ---- v7.76 footprints: the drawn size of each kind, so no two props overlap ----
    /** Ground decals lie flat: mist, cracked ground, scorch marks. They keep apart from each other and from everything else too. */
    fun isDecal(kind: Int) = kind == MIST || kind == CRACKS || kind == SCORCH

    /** Drawn box of a kind at size 1, relative to its baseline: left, top, right, bottom (top is negative). */
    fun artBox(kind: Int): FloatArray = when (kind) {
        TREE -> floatArrayOf(-78f, -112f, 66f, 8f)
        GREAT_TREE -> floatArrayOf(-96f, -170f, 96f, 20f)
        STUMP -> floatArrayOf(-24f, -28f, 24f, 8f)
        LOG -> floatArrayOf(-44f, -26f, 44f, 10f)
        BUSH -> floatArrayOf(-24f, -42f, 30f, 6f)
        THORNS -> floatArrayOf(-32f, -26f, 48f, 10f)
        ROCKS -> floatArrayOf(-30f, -20f, 30f, 8f)
        BOULDER -> floatArrayOf(-42f, -54f, 42f, 12f)
        BONES -> floatArrayOf(-30f, -14f, 30f, 10f)
        SKULLS -> floatArrayOf(-30f, -28f, 30f, 10f)
        RIBS -> floatArrayOf(-60f, -40f, 60f, 12f)
        GRAVE -> floatArrayOf(-26f, -54f, 26f, 10f)
        PILLAR -> floatArrayOf(-32f, -86f, 42f, 12f)
        RUIN -> floatArrayOf(-56f, -50f, 56f, 12f)
        CART -> floatArrayOf(-60f, -40f, 64f, 14f)
        CRACKS -> floatArrayOf(-50f, -12f, 50f, 24f)
        CRYSTAL -> floatArrayOf(-36f, -66f, 36f, 12f)
        RUNE -> floatArrayOf(-28f, -54f, 28f, 10f)
        MIST -> floatArrayOf(-100f, -28f, 100f, 28f)
        WISPS -> floatArrayOf(-30f, -52f, 30f, 6f)
        SCORCH -> floatArrayOf(-42f, -14f, 42f, 16f)
        CAMPFIRE -> floatArrayOf(-26f, -44f, 26f, 12f)
        BANNER -> floatArrayOf(-22f, -92f, 24f, 8f)
        else -> floatArrayOf(-40f, -60f, 40f, 12f)
    }

    /** Minimum gap between two footprints, plus a little extra margin (pixels). */
    const val GAP = 6f
    const val MARGIN = 4f
    const val CLEARANCE = GAP + MARGIN
    /** Jittered-grid cell size (pixels). */
    const val CELL = 64f
    /** Chance that a cell also gets a neighbour close by (a natural cluster), as long as nothing overlaps. */
    const val CLUSTER_CHANCE = 0.30f

    /** The footprint of a prop: [left, top, right, bottom] in world pixels. */
    fun footprint(kind: Int, size: Int, x: Float, y: Float): FloatArray {
        val b = artBox(kind)
        val s = scale(size)
        return floatArrayOf(x + b[0] * s, y + b[1] * s, x + b[2] * s, y + b[3] * s)
    }
    fun footprint(p: Prop): FloatArray = footprint(p.kind, p.size, p.x, p.y)

    /** True when two boxes are closer than [gap] (touching counts as too close). */
    fun tooClose(a: FloatArray, b: FloatArray, gap: Float = CLEARANCE): Boolean =
        a[0] - gap < b[2] && b[0] - gap < a[2] && a[1] - gap < b[3] && b[1] - gap < a[3]

    /** Big props are placed before the small ones. */
    fun isBig(kind: Int) = kind == TREE || kind == RIBS || kind == CART || kind == RUIN || kind == LOG || kind == PILLAR || kind == BANNER

    /** Per-mille of non-blocker props kept (thins the grid evenly to about 500-550 props). */
    const val KEEP = 920

    private fun tileBox(tx: Int, ty: Int) = floatArrayOf(tx * TILE, ty * TILE, (tx + 1) * TILE, (ty + 1) * TILE)

    /**
     * v7.76: builds the whole map's props with a jittered grid, sorted by baseline (y, then x).
     * [rooms] and [passages] are x,y,w,h in tiles; [solid] is the wall map as the scenery sees it (the old walled map:
     * graves and the zones are decided on it); [reserved] adds tiles that must stay clear (graves and their neighbours).
     * [openSolid] is the wall map as it is now (v7.75 opened the interior walls); props may stand on the former wall
     * tiles. Pass null to use [solid].
     *
     * Every prop has a footprint from its drawn size, and two footprints always keep CLEARANCE pixels apart.
     * Footprints also stay off the feature boxes, the reserved tiles and the solid tiles.
     */
    fun generate(mapW: Int, mapH: Int, rooms: List<IntArray>, passages: List<IntArray>,
                 solid: (Int, Int) -> Boolean, reserved: (Int, Int) -> Boolean, seed: Int = SEED,
                 openSolid: ((Int, Int) -> Boolean)? = null): List<Prop> {
        val nowSolid = openSolid ?: solid
        val zones = rooms + passages
        val roadList = roads(rooms, passages)
        val all = ArrayList<Prop>()
        val keepRolls = ArrayList<Int>()
        val blockers = ArrayList<Pair<Int, Int>>()
        val boxes = ArrayList<FloatArray>()
        // tiles that a footprint must not touch: features, reserved tiles, walls that remain
        fun blockedTile(tx: Int, ty: Int): Boolean {
            if (tx < 0 || ty < 0 || tx >= mapW || ty >= mapH) return true
            return nowSolid(tx, ty) || onFeature(tx, ty) || reserved(tx, ty)
        }
        fun footprintClear(f: FloatArray): Boolean {
            val l = f[0] - CLEARANCE; val t = f[1] - CLEARANCE; val r = f[2] + CLEARANCE; val b = f[3] + CLEARANCE
            if (l < 2 * TILE || t < 2 * TILE || r > (mapW - 2) * TILE || b > (mapH - 2) * TILE) return false
            val tx0 = Math.floor((l / TILE).toDouble()).toInt(); val tx1 = Math.floor((r / TILE).toDouble()).toInt()
            val ty0 = Math.floor((t / TILE).toDouble()).toInt(); val ty1 = Math.floor((b / TILE).toDouble()).toInt()
            for (ty in ty0..ty1) for (tx in tx0..tx1) if (blockedTile(tx, ty)) return false
            for (o in boxes) if (tooClose(f, o)) return false
            return true
        }
        // zone of a tile: its room or passage, else the nearest room (former wall tiles)
        fun zoneOf(tx: Int, ty: Int): Int {
            for (i in zones.indices) { val a = zones[i]; if (tx >= a[0] && tx < a[0] + a[2] && ty >= a[1] && ty < a[1] + a[3]) return i }
            var best = 0; var bd = 1e18
            for (i in rooms.indices) {
                val cx = rooms[i][0] + rooms[i][2] / 2.0; val cy = rooms[i][1] + rooms[i][3] / 2.0
                val d = (tx + 0.5 - cx) * (tx + 0.5 - cx) + (ty + 0.5 - cy) * (ty + 0.5 - cy)
                if (d < bd) { bd = d; best = i }
            }
            return best
        }
        fun tileFree(tx: Int, ty: Int) = tx >= 2 && ty >= 2 && tx < mapW - 2 && ty < mapH - 2 &&
            !nowSolid(tx, ty) && !onFeature(tx, ty) && !reserved(tx, ty)

        // ---- blockers first: same rules as before, on the old zones ----
        val roomBlockCount = IntArray(rooms.size)
        for (z in rooms.indices) {
            val theme = themeOfZone(z)
            val rng = Rng(seed xor ((z + 1) * -1640531535) xor 0x51ED27)
            val free = freeTiles(zones[z], mapW, mapH, solid, reserved)
            if (free.isEmpty()) continue
            val mix = MIX[theme]
            val bk = ArrayList<Int>()
            var q = 0
            while (q < mix.size) { if (BLOCKS[mix[q]]) bk.add(mix[q]); q += 2 }
            if (bk.isEmpty()) bk.add(BOULDER)
            var want = BLOCKERS_WANTED
            var tries = free.size * 3
            while (want > 0 && tries-- > 0) {
                val (tx, ty) = free[rng.nextInt(free.size)]
                val kind = bk[rng.nextInt(bk.size)]
                val h = rng.next()
                if (roomBlockCount[z] >= MAX_BLOCKERS_PER_ROOM) break
                if (nearPassage(passages, tx, ty, 3)) continue
                if (roadDist(roadList, tx, ty) < BLOCK_ROAD_CLEAR) continue
                var ok = true
                for (dy in -2..2) for (dx in -2..2) {
                    val ax = tx + dx; val ay = ty + dy
                    if (ax < 0 || ay < 0 || ax >= mapW || ay >= mapH || nowSolid(ax, ay)) ok = false
                    if (Math.abs(dx) <= 1 && Math.abs(dy) <= 1 && (onFeature(ax, ay) || reserved(ax, ay))) ok = false
                }
                if (!ok) continue
                for (b in blockers) if (Math.max(Math.abs(b.first - tx), Math.abs(b.second - ty)) < 3) { ok = false; break }
                if (!ok) continue
                val x = (tx + 0.5f) * TILE
                val y = (ty + 0.62f) * TILE
                val size = (h ushr 20) % 3
                val f = footprint(kind, size, x, y)
                if (!footprintClear(f)) continue
                roomBlockCount[z]++
                blockers.add(tx to ty)
                boxes.add(f)
                all.add(Prop(kind, (h ushr 2) and 3, size, x, y, tx, ty, h, z))
                want--
            }
        }

        // ---- everything else: jittered grid over the open map ----
        // Two passes: the big props first (so they find room), then the rest. KEEP thins the result evenly to the
        // target count; a prop that is dropped leaves its spot bare and moves nothing else.
        val rng = Rng(seed xor 0x2F6E1B3D.toInt())
        val x0 = 2 * TILE; val y0 = 2 * TILE
        val cols = Math.ceil(((mapW - 4) * TILE / CELL).toDouble()).toInt()
        val rows = Math.ceil(((mapH - 4) * TILE / CELL).toDouble()).toInt()
        val order = ArrayList<Int>()
        for (i in 0 until cols * rows) order.add(i)
        for (i in order.size - 1 downTo 1) { val j = rng.nextInt(i + 1); val t = order[i]; order[i] = order[j]; order[j] = t }
        class Cand(val px: Float, val py: Float, val tx: Int, val ty: Int, val z: Int, val picks: IntArray, val hs: IntArray)
        val cands = ArrayList<Cand>()
        for (ci in order) {
            val gx = ci % cols; val gy = ci / cols
            val slots = 1 + (if (rng.nextInt(100) < (CLUSTER_CHANCE * 100).toInt()) 1 else 0)
            for (slot in 0 until slots) {
                val jx = (rng.nextInt(1000) / 1000f)
                val jy = (rng.nextInt(1000) / 1000f)
                val px = x0 + (gx + 0.15f + jx * 0.7f) * CELL
                val py = y0 + (gy + 0.15f + jy * 0.7f) * CELL
                val picks = IntArray(4) { rng.nextInt(100000) }
                val hs = IntArray(4) { rng.next() }
                val keepRoll = rng.nextInt(1000)
                val tx = Math.floor((px / TILE).toDouble()).toInt()
                val ty = Math.floor((py / TILE).toDouble()).toInt()
                if (!tileFree(tx, ty)) continue
                cands.add(Cand(px, py, tx, ty, zoneOf(tx, ty), picks, hs))
                keepRolls.add(keepRoll)
            }
        }
        for (pass in 0..1) {
            for (c in cands) {
                val theme = themeOfZone(c.z)
                val inPassage = c.z >= rooms.size
                val mix = MIX[theme]
                var wsum = 0
                var i = 0
                while (i < mix.size) { wsum += mix[i + 1]; i += 2 }
                var done = false
                for (attempt in 0 until 4) {
                    if (done) break
                    var pick = c.picks[attempt] % wsum
                    var kind = mix[0]
                    var k = 0
                    while (k < mix.size) { pick -= mix[k + 1]; if (pick < 0) { kind = mix[k]; break }; k += 2 }
                    val h = c.hs[attempt]
                    if (BLOCKS[kind] || kind == CRYSTAL) continue
                    val big = isBig(kind)
                    if ((pass == 0) != big) continue
                    if (inPassage && TALL[kind]) continue
                    if (!inPassage && TALL[kind]) {
                        if (nearPassage(passages, c.tx, c.ty, 1)) continue
                        if (roadDist(roadList, c.tx, c.ty) < TALL_ROAD_CLEAR) continue
                    }
                    val size = (h ushr 20) % 3
                    val f = footprint(kind, size, c.px, c.py)
                    if (!footprintClear(f)) continue
                    boxes.add(f)
                    all.add(Prop(kind, (h ushr 2) and 3, size, c.px, c.py, c.tx, c.ty, h, c.z))
                    done = true
                }
            }
        }
        // thin to the target count, evenly, never dropping a blocker
        if (KEEP < 1000) {
            val kept = ArrayList<Prop>()
            var n = 0
            for (p in all) {
                if (p.blocks) { kept.add(p); continue }
                val roll = ((p.h ushr 9) and 0x3FF) % 1000
                if (roll < KEEP) kept.add(p)
                n++
            }
            all.clear(); all.addAll(kept)
        }
        all.sortWith(compareBy<Prop>({ it.y }, { it.x }, { it.kind }))
        return all
    }

    /** Index of the first prop whose baseline is >= y (props are sorted by y). */
    fun firstAtOrAfter(props: List<Prop>, y: Float): Int {
        var lo = 0; var hi = props.size
        while (lo < hi) { val m = (lo + hi) ushr 1; if (props[m].y < y) lo = m + 1 else hi = m }
        return lo
    }

    /** How far a prop's drawing can reach around its baseline, for culling. */
    fun cullReach(kind: Int): Float = if (kind == GREAT_TREE) 190f else if (kind == TREE) 140f else 110f
}
