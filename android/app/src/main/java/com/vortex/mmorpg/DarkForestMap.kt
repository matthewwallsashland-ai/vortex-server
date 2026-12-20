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
 * v8.18: Dark Forest arena map (80x48 tiles, TILE = 60f — exact 1:1 match with GameView.TILE!).
 * Features:
 * - Zero invisible blocks: every solid/scBlock tile matches a rendered object at exact tile*60f coordinates.
 * - Centerpiece: Ancient World Tree Shrine in Ancient Clearing (only the 2x2 central trunk is solid; dais steps are walkable).
 * - 6 Large Boss Landmarks around the outer zones where Dark Forest bosses emerge.
 */
object DarkForestMap {
    const val W = 80
    const val H = 48
    const val TILE = 60f   // v8.18 FIX: matches GameView.TILE (60f) so collision & visuals align 1:1!

    data class Zone(val name: String, val x0: Int, val y0: Int, val x1: Int, val y1: Int, val tint: Int)

    val ZONES: List<Zone> = listOf(
        Zone("Ancient Clearing", 28, 16, 51, 31, Color.rgb(0x28, 0x4E, 0x46)),
        Zone("Thornwood", 2, 2, 22, 22, Color.rgb(0x20, 0x36, 0x24)),
        Zone("Whispering Glade", 23, 2, 44, 15, Color.rgb(0x24, 0x42, 0x34)),
        Zone("Spider Hollow", 45, 2, 62, 18, Color.rgb(0x22, 0x28, 0x30)),
        Zone("Elder Grove", 63, 2, 77, 23, Color.rgb(0x1E, 0x3E, 0x2A)),
        Zone("Blighted Bog", 2, 23, 24, 45, Color.rgb(0x24, 0x34, 0x22)),
        Zone("Mossy Ruins", 25, 32, 55, 45, Color.rgb(0x28, 0x34, 0x2E)),
        Zone("Shadow Thicket", 56, 24, 77, 45, Color.rgb(0x1A, 0x2C, 0x22))
    )

    // Large landmark IDs
    const val LM_WORLD_TREE = 0     // Centerpiece: Ancient World Tree Shrine
    const val LM_CAVERN = 1         // Webbed Spider Cavern -> Broodmother
    const val LM_CRAG = 2           // Moonlit Wolf Crag -> Fenrir
    const val LM_BRAMBLE = 3        // Bramble Throne Ruins -> Bramble Queen / Thornmaw
    const val LM_MIRE = 4           // Sunken Hydra Mire -> Mire Hydra
    const val LM_KEEP = 5           // Fallen Knight's Keep -> Hollow Knight / Dusk Dragon / Storm Wyrm
    const val LM_MUSHROOM = 6       // Giant Glowing Mushroom Ring -> Fungal Colossus / Elder Treant

    data class Landmark(
        val id: Int,
        val name: String,
        val cx: Float,
        val cy: Float,
        val spawnX: Float,
        val spawnY: Float,
        val solidTiles: List<Pair<Int, Int>>,
        val mapColor: Int
    )

    val LANDMARKS: List<Landmark> = listOf(
        // Centerpiece: Ancient World Tree Shrine (only central 2x2 trunk tiles 39..40, 23..24 are solid; dais is walkable)
        Landmark(
            LM_WORLD_TREE, "Ancient World Tree Shrine",
            40f * TILE, 24f * TILE, 40f * TILE, 27.5f * TILE,
            listOf(39 to 23, 40 to 23, 39 to 24, 40 to 24),
            Color.rgb(0x55, 0xFF, 0xCC)
        ),
        // 1. Webbed Spider Cavern (Spider Hollow)
        Landmark(
            LM_CAVERN, "Webbed Spider Cavern",
            54.5f * TILE, 10f * TILE, 54.5f * TILE, 12.8f * TILE,
            listOf(53 to 9, 54 to 9, 55 to 9, 53 to 10, 54 to 10, 55 to 10),
            Color.rgb(0xAA, 0x55, 0xDD)
        ),
        // 2. Moonlit Wolf Crag (Shadow Thicket)
        Landmark(
            LM_CRAG, "Moonlit Wolf Crag",
            68.5f * TILE, 34f * TILE, 68.5f * TILE, 36.8f * TILE,
            listOf(67 to 33, 68 to 33, 69 to 33, 67 to 34, 68 to 34, 69 to 34),
            Color.rgb(0x88, 0xCC, 0xFF)
        ),
        // 3. Bramble Throne Ruins (Thornwood)
        Landmark(
            LM_BRAMBLE, "Bramble Throne Ruins",
            13.5f * TILE, 11f * TILE, 13.5f * TILE, 13.8f * TILE,
            listOf(12 to 10, 13 to 10, 14 to 10, 12 to 11, 13 to 11, 14 to 11),
            Color.rgb(0xEE, 0x44, 0x77)
        ),
        // 4. Sunken Hydra Mire (Blighted Bog)
        Landmark(
            LM_MIRE, "Sunken Hydra Mire",
            14.5f * TILE, 34f * TILE, 14.5f * TILE, 36.8f * TILE,
            listOf(13 to 33, 14 to 33, 15 to 33, 13 to 34, 14 to 34, 15 to 34),
            Color.rgb(0x44, 0xEE, 0x88)
        ),
        // 5. Fallen Knight's Keep (Mossy Ruins)
        Landmark(
            LM_KEEP, "Fallen Knight's Keep",
            40f * TILE, 39f * TILE, 40f * TILE, 41.8f * TILE,
            listOf(39 to 38, 40 to 38, 39 to 39, 40 to 39),
            Color.rgb(0x66, 0xFF, 0xDD)
        ),
        // 6. Giant Glowing Mushroom Ring (Elder Grove)
        Landmark(
            LM_MUSHROOM, "Giant Glowing Mushroom Ring",
            67.5f * TILE, 12f * TILE, 67.5f * TILE, 14.8f * TILE,
            listOf(66 to 11, 67 to 11, 68 to 11, 66 to 12, 67 to 12, 68 to 12),
            Color.rgb(0x55, 0xEE, 0xEE)
        )
    )

    val LANDMARKS_BY_Y: List<Landmark> = LANDMARKS.sortedBy { it.cy }

    fun landmarkById(id: Int): Landmark = LANDMARKS.firstOrNull { it.id == id } ?: LANDMARKS[0]

    fun landmarkForBoss(typeName: String): Landmark = when (typeName) {
        "BROODMOTHER" -> landmarkById(LM_CAVERN)
        "FENRIR" -> landmarkById(LM_CRAG)
        "BRAMBLE_QUEEN", "THORNMAW" -> landmarkById(LM_BRAMBLE)
        "MIRE_HYDRA" -> landmarkById(LM_MIRE)
        "HOLLOW_KNIGHT", "DUSK_DRAGON", "STORM_WYRM" -> landmarkById(LM_KEEP)
        "FUNGAL_COLOSSUS", "ELDER_TREANT" -> landmarkById(LM_MUSHROOM)
        else -> landmarkById(LM_KEEP)
    }

    // Prop kinds
    const val P_PINE = 0
    const val P_OAK = 1
    const val P_PILLAR = 2
    const val P_BOULDER = 3
    const val P_LOG = 4
    const val P_FERN = 5
    const val P_MUSHROOM = 6
    const val P_RUNE_RING = 7

    data class Prop(
        val kind: Int,
        val tx: Int,
        val ty: Int,
        val x: Float,
        val y: Float,
        val scale: Float,
        val variant: Int,
        val tall: Boolean,
        val blocks: Boolean
    )

    data class Wisp(val x: Float, val y: Float, val phase: Float, val color: Int, val radius: Float)

    val solid: Array<BooleanArray> = Array(H) { BooleanArray(W) }
    val scBlock: Array<BooleanArray> = Array(H) { BooleanArray(W) }
    val trail: Array<BooleanArray> = Array(H) { BooleanArray(W) }
    val water: Array<BooleanArray> = Array(H) { BooleanArray(W) }
    val openTiles: List<Pair<Int, Int>>
    val redSpawns: List<Pair<Int, Int>>
    val blueSpawns: List<Pair<Int, Int>>
    val flatProps: List<Prop>
    val tallProps: List<Prop>
    val wisps: List<Wisp>

    init {
        // 1. Solid 2-tile outer forest wall
        for (ty in 0 until H) {
            for (tx in 0 until W) {
                if (tx < 2 || ty < 2 || tx >= W - 2 || ty >= H - 2) solid[ty][tx] = true
            }
        }

        // 2. Winding dark-dirt trails connecting all 6 Boss Landmarks & zones to the central Ancient World Tree Shrine
        fun carveTrail(x0: Int, y0: Int, x1: Int, y1: Int, halfW: Int = 1) {
            val steps = max(abs(x1 - x0), abs(y1 - y0)).coerceAtLeast(1)
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val cx = (x0 + (x1 - x0) * t + sin(t * 6.283f) * 1.3f).toInt()
                val cy = (y0 + (y1 - y0) * t + cos(t * 6.283f) * 1.0f).toInt()
                for (dy in -halfW..halfW) for (dx in -halfW..halfW) {
                    val tx = cx + dx; val ty = cy + dy
                    if (tx in 3 until W - 3 && ty in 3 until H - 3) trail[ty][tx] = true
                }
            }
        }
        // Spokes from Ancient Clearing (40, 24) to all 6 landmark entrances
        carveTrail(13, 14, 40, 24, 1)   // Bramble Throne -> Shrine
        carveTrail(14, 37, 40, 24, 1)   // Hydra Mire -> Shrine
        carveTrail(54, 13, 40, 24, 1)   // Spider Cavern -> Shrine
        carveTrail(67, 15, 40, 24, 1)   // Mushroom Ring -> Shrine
        carveTrail(68, 37, 40, 24, 1)   // Wolf Crag -> Shrine
        carveTrail(40, 42, 40, 24, 1)   // Fallen Knight's Keep -> Shrine
        // Outer perimeter ring for fast flanking
        carveTrail(13, 14, 34, 8, 1)
        carveTrail(34, 8, 54, 13, 1)
        carveTrail(54, 13, 67, 15, 1)
        carveTrail(13, 14, 10, 36, 1)
        carveTrail(67, 15, 70, 36, 1)
        carveTrail(14, 37, 40, 42, 1)
        carveTrail(40, 42, 68, 37, 1)

        // 3. Apply exact solid core tiles for the World Tree Shrine & all 6 Boss Landmarks (and keep clear buffers around them)
        val landmarkClear = Array(H) { BooleanArray(W) }
        for (lm in LANDMARKS) {
            for ((sx, sy) in lm.solidTiles) {
                if (sx in 2 until W - 2 && sy in 2 until H - 2) {
                    solid[sy][sx] = true
                    trail[sy][sx] = false
                }
            }
            val ltx = floor(lm.cx / TILE).toInt()
            val lty = floor(lm.cy / TILE).toInt()
            val buf = if (lm.id == LM_WORLD_TREE) 5 else 4
            for (dy in -buf..buf) for (dx in -buf..buf) {
                val nx = ltx + dx; val ny = lty + dy
                if (nx in 0 until W && ny in 0 until H) landmarkClear[ny][nx] = true
            }
        }

        // Shallow decorative bog water around Blighted Bog (walkable, never blocks!)
        for (ty in 38..42) for (tx in 6..10) if ((tx - 8) * (tx - 8) + (ty - 40) * (ty - 40) <= 5) water[ty][tx] = true

        // 4. Props: exact tile*60f coordinates matching scBlock[ty][tx] 1:1
        val flat = ArrayList<Prop>()
        val tall = ArrayList<Prop>()
        val used = Array(H) { BooleanArray(W) }

        fun addProp(kind: Int, tx: Int, ty: Int, scale: Float, variant: Int) {
            if (tx !in 3 until W - 3 || ty !in 3 until H - 3) return
            if (solid[ty][tx] || used[ty][tx] || landmarkClear[ty][tx]) return
            val isTall = kind == P_PINE || kind == P_OAK || kind == P_PILLAR || kind == P_BOULDER
            val blocks = isTall
            if (blocks && (trail[ty][tx] || water[ty][tx])) return
            used[ty][tx] = true
            if (blocks) scBlock[ty][tx] = true
            val px = (tx + 0.5f) * TILE
            val py = (ty + 0.5f) * TILE
            val p = Prop(kind, tx, ty, px, py, scale, variant, isTall, blocks)
            if (isTall) tall.add(p) else flat.add(p)
        }

        var seed = 0x5F3759DF
        fun nextInt(): Int {
            seed = seed * 1664525 + 1013904223
            return seed ushr 1
        }
        fun nextF(): Float = (nextInt() and 0xFFFF) / 65536f

        fun inSpawnPocket(tx: Int, ty: Int): Boolean =
            (tx in 5..10 && ty in 10..15) || (tx in 5..10 && ty in 33..38) ||
            (tx in 70..75 && ty in 10..15) || (tx in 70..75 && ty in 33..38)

        for (ty in 3 until H - 3) {
            for (tx in 3 until W - 3) {
                if (solid[ty][tx] || used[ty][tx] || water[ty][tx] || landmarkClear[ty][tx] || inSpawnPocket(tx, ty)) continue
                val r = nextF()
                if (!trail[ty][tx]) {
                    var nearBlock = false
                    for (dy in -2..2) for (dx in -2..2) {
                        val nx = tx + dx; val ny = ty + dy
                        if (nx in 0 until W && ny in 0 until H && (scBlock[ny][nx] || solid[ny][nx])) nearBlock = true
                    }
                    if (!nearBlock && r < 0.13f) {
                        val kind = when {
                            r < 0.06f -> P_PINE
                            r < 0.10f -> P_OAK
                            else -> P_BOULDER
                        }
                        addProp(kind, tx, ty, 0.9f + nextF() * 0.3f, nextInt() and 3)
                        continue
                    }
                }
                val fr = nextF()
                if (!trail[ty][tx] && fr < 0.10f) {
                    val kind = when {
                        fr < 0.05f -> P_FERN
                        fr < 0.085f -> P_MUSHROOM
                        else -> P_LOG
                    }
                    addProp(kind, tx, ty, 0.85f + nextF() * 0.35f, nextInt() and 3)
                }
            }
        }

        tall.sortBy { it.y }
        flatProps = flat
        tallProps = tall

        // 5. Open tiles & team spawn tiles
        val open = ArrayList<Pair<Int, Int>>()
        val reds = ArrayList<Pair<Int, Int>>()
        val blues = ArrayList<Pair<Int, Int>>()
        for (ty in 3 until H - 3) {
            for (tx in 3 until W - 3) {
                if (!solid[ty][tx] && !scBlock[ty][tx] && !water[ty][tx]) {
                    open.add(tx to ty)
                    if (tx in 5..14) reds.add(tx to ty)
                    if (tx in (W - 15)..(W - 6)) blues.add(tx to ty)
                }
            }
        }
        openTiles = open
        redSpawns = reds
        blueSpawns = blues

        // 6. Drifting glowing forest wisps / fireflies (concentrated around the World Tree Shrine & clearings)
        val ws = ArrayList<Wisp>()
        val wColors = intArrayOf(
            Color.rgb(0x88, 0xFF, 0xB0),
            Color.rgb(0x66, 0xEE, 0xFF),
            Color.rgb(0xFF, 0xEE, 0x77),
            Color.rgb(0xB8, 0x88, 0xFF)
        )
        for (i in 0 until 64) {
            val wx = (4 + nextF() * (W - 8)) * TILE
            val wy = (4 + nextF() * (H - 8)) * TILE
            ws.add(Wisp(wx, wy, nextF() * 6.283f, wColors[i % wColors.size], 3.2f + nextF() * 2.8f))
        }
        // Extra golden-emerald fireflies orbiting the Ancient World Tree Shrine
        for (i in 0 until 18) {
            val a = i * (6.283f / 18f)
            val rad = 95f + (i % 3) * 42f
            ws.add(Wisp(40f * TILE + cos(a) * rad, 24f * TILE + sin(a) * rad, a, if (i % 2 == 0) Color.rgb(0xFF, 0xEE, 0x77) else Color.rgb(0x66, 0xFF, 0xCC), 3.6f))
        }
        wisps = ws
    }

    fun zoneAt(x: Float, y: Float): Zone {
        val tx = floor(x / TILE).toInt().coerceIn(0, W - 1)
        val ty = floor(y / TILE).toInt().coerceIn(0, H - 1)
        for (z in ZONES) if (tx in z.x0..z.x1 && ty in z.y0..z.y1) return z
        return ZONES[0]
    }

    fun zoneNameAt(x: Float, y: Float): String = zoneAt(x, y).name

    fun firstTallAtOrAfter(y: Float): Int {
        var lo = 0; var hi = tallProps.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (tallProps[mid].y < y) lo = mid + 1 else hi = mid
        }
        return lo
    }
}

/**
 * v8.18: Rich Dark Forest renderer — mossy floor & trails, 6 large Boss Landmarks,
 * the multi-layered animated Ancient World Tree Shrine centerpiece, and minimap with landmarks.
 */
object DarkForestArt {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rf = RectF()

    fun drawFloorAndBorders(canvas: Canvas, camX: Float, camY: Float, viewW: Float, viewH: Float, time: Float) {
        val tile = DarkForestMap.TILE
        val arenaW = DarkForestMap.W * tile
        val arenaH = DarkForestMap.H * tile

        p.style = Paint.Style.FILL
        p.shader = null
        p.color = Color.rgb(0x1E, 0x33, 0x22)
        canvas.drawRect(0f, 0f, arenaW, arenaH, p)

        val tx0 = max(0, ((camX - viewW / 2f - tile) / tile).toInt())
        val tx1 = min(DarkForestMap.W - 1, ((camX + viewW / 2f + tile) / tile).toInt())
        val ty0 = max(0, ((camY - viewH / 2f - tile) / tile).toInt())
        val ty1 = min(DarkForestMap.H - 1, ((camY + viewH / 2f + tile) / tile).toInt())

        for (ty in ty0..ty1) {
            for (tx in tx0..tx1) {
                val x = tx * tile
                val y = ty * tile
                val h = (tx * 73856093) xor (ty * 19349663)
                if (tx < 2 || ty < 2 || tx >= DarkForestMap.W - 2 || ty >= DarkForestMap.H - 2) {
                    // Dense shadowed outer border woods
                    p.color = Color.rgb(0x10, 0x20, 0x15)
                    canvas.drawRect(x, y, x + tile, y + tile, p)
                    p.color = if ((h and 1) == 0) Color.rgb(0x18, 0x34, 0x20) else Color.rgb(0x13, 0x2A, 0x1B)
                    canvas.drawCircle(x + tile * 0.5f, y + tile * 0.45f, tile * 0.48f, p)
                    continue
                }
                if (DarkForestMap.water[ty][tx]) {
                    p.color = Color.rgb(0x1A, 0x34, 0x26)
                    canvas.drawRect(x, y, x + tile, y + tile, p)
                    val rip = sin(time * 2.0f + (tx + ty) * 0.8f) * 2.5f
                    p.color = Color.argb(65, 0x55, 0x99, 0x66)
                    canvas.drawCircle(x + tile * 0.5f, y + tile * 0.5f, 14f + rip, p)
                    continue
                }
                if (DarkForestMap.trail[ty][tx]) {
                    p.color = Color.rgb(0x36, 0x2C, 0x20)
                    canvas.drawRect(x, y, x + tile, y + tile, p)
                    p.color = Color.rgb(0x46, 0x39, 0x2A)
                    canvas.drawCircle(x + 15f + (h and 15), y + 16f + ((h ushr 4) and 15), 4.5f, p)
                    canvas.drawCircle(x + 40f - ((h ushr 8) and 11), y + 40f - ((h ushr 12) and 11), 3f, p)
                } else {
                    val shade = (h ushr 3) and 3
                    p.color = when (shade) {
                        0 -> Color.rgb(0x23, 0x3C, 0x27)
                        1 -> Color.rgb(0x1C, 0x30, 0x20)
                        2 -> Color.rgb(0x25, 0x3E, 0x2C)
                        else -> Color.rgb(0x1F, 0x36, 0x23)
                    }
                    canvas.drawRect(x + 2f, y + 2f, x + tile - 2f, y + tile - 2f, p)
                    val sway = sin(time * 1.4f + (h and 63)) * 1.5f
                    p.color = Color.rgb(0x32, 0x58, 0x36)
                    p.strokeWidth = 2f
                    val bx = x + 16f + (h and 23)
                    val by = y + 22f + ((h ushr 6) and 23)
                    canvas.drawLine(bx, by, bx + sway, by - 8f, p)
                }
            }
        }
    }

    /** Ground bases of all landmarks (walkable stone dais, glowing runes, mire pool, web carpet) drawn behind heroes/monsters. */
    fun drawLandmarkGrounds(canvas: Canvas, camX: Float, camY: Float, viewW: Float, viewH: Float, time: Float) {
        val hw = viewW / 2f + 320f
        val hh = viewH / 2f + 320f
        for (lm in DarkForestMap.LANDMARKS) {
            if (abs(lm.cx - camX) > hw || abs(lm.cy - camY) > hh) continue
            DarkForestLandmarkArt.drawGround(canvas, lm, time)
        }
    }

    /** Towering upper structures of all landmarks, Y-sorted with players & monsters. */
    fun drawLandmarkUpper(canvas: Canvas, lm: DarkForestMap.Landmark, time: Float) {
        DarkForestLandmarkArt.drawUpper(canvas, lm, time)
    }

    fun drawProp(canvas: Canvas, prop: DarkForestMap.Prop, time: Float) {
        val x = prop.x; val y = prop.y; val s = prop.scale
        p.style = Paint.Style.FILL
        p.shader = null
        when (prop.kind) {
            DarkForestMap.P_PINE -> {
                p.color = Color.argb(95, 0, 0, 0)
                rf.set(x - 28f * s, y - 6f * s, x + 28f * s, y + 18f * s); canvas.drawOval(rf, p)
                p.color = Color.rgb(0x36, 0x24, 0x18)
                canvas.drawRect(x - 7f * s, y - 34f * s, x + 7f * s, y + 8f * s, p)
                val sway = sin(time * 1.1f + prop.tx) * 2.2f
                p.color = Color.rgb(0x14, 0x36, 0x22); canvas.drawCircle(x + sway * 0.4f, y - 36f * s, 30f * s, p)
                p.color = Color.rgb(0x1D, 0x4A, 0x2C); canvas.drawCircle(x + sway * 0.7f, y - 54f * s, 24f * s, p)
                p.color = Color.rgb(0x28, 0x5E, 0x38); canvas.drawCircle(x + sway, y - 70f * s, 15f * s, p)
            }
            DarkForestMap.P_OAK -> {
                p.color = Color.argb(100, 0, 0, 0)
                rf.set(x - 32f * s, y - 8f * s, x + 32f * s, y + 18f * s); canvas.drawOval(rf, p)
                p.color = Color.rgb(0x3E, 0x2B, 0x1C)
                canvas.drawRect(x - 9f * s, y - 30f * s, x + 9f * s, y + 10f * s, p)
                val sway = sin(time * 0.9f + prop.ty) * 2f
                p.color = Color.rgb(0x19, 0x3E, 0x24)
                canvas.drawCircle(x - 15f * s + sway, y - 44f * s, 24f * s, p)
                canvas.drawCircle(x + 15f * s + sway, y - 42f * s, 23f * s, p)
                p.color = Color.rgb(0x24, 0x52, 0x30)
                canvas.drawCircle(x + sway, y - 56f * s, 26f * s, p)
            }
            DarkForestMap.P_PILLAR -> {
                p.color = Color.argb(95, 0, 0, 0)
                rf.set(x - 22f * s, y - 4f * s, x + 22f * s, y + 16f * s); canvas.drawOval(rf, p)
                p.color = Color.rgb(0x46, 0x50, 0x4E)
                canvas.drawRect(x - 14f * s, y - 54f * s, x + 14f * s, y + 8f * s, p)
                p.color = Color.rgb(0x5E, 0x6A, 0x66)
                canvas.drawRect(x - 17f * s, y - 60f * s, x + 17f * s, y - 48f * s, p)
                p.color = Color.argb(170, 0x66, 0xEE, 0xCC); canvas.drawCircle(x, y - 28f * s, 5f * s, p)
            }
            DarkForestMap.P_BOULDER -> {
                p.color = Color.argb(90, 0, 0, 0)
                rf.set(x - 24f * s, y - 4f * s, x + 24f * s, y + 14f * s); canvas.drawOval(rf, p)
                p.color = Color.rgb(0x3D, 0x46, 0x44); canvas.drawCircle(x, y - 10f * s, 20f * s, p)
                p.color = Color.rgb(0x52, 0x5C, 0x58); canvas.drawCircle(x - 5f * s, y - 15f * s, 12f * s, p)
                p.color = Color.rgb(0x2C, 0x5A, 0x32); canvas.drawCircle(x + 6f * s, y - 16f * s, 7f * s, p)
            }
            DarkForestMap.P_LOG -> {
                p.color = Color.rgb(0x3D, 0x2B, 0x1D)
                rf.set(x - 22f * s, y - 6f * s, x + 22f * s, y + 7f * s); canvas.drawRoundRect(rf, 6f, 6f, p)
                p.color = Color.rgb(0x2D, 0x5E, 0x34)
                canvas.drawCircle(x - 7f * s, y - 4f * s, 5.5f * s, p)
                canvas.drawCircle(x + 9f * s, y - 3f * s, 4.5f * s, p)
            }
            DarkForestMap.P_FERN -> {
                p.color = Color.rgb(0x28, 0x58, 0x30)
                for (a in 0 until 5) {
                    val ang = a * 1.256f + prop.variant
                    canvas.drawCircle(x + cos(ang) * 9f * s, y + sin(ang) * 6.5f * s, 5.5f * s, p)
                }
                p.color = Color.rgb(0x3A, 0x76, 0x40); canvas.drawCircle(x, y, 4.5f * s, p)
            }
            DarkForestMap.P_MUSHROOM -> {
                val glow = if ((prop.variant and 1) == 0) Color.rgb(0x55, 0xEE, 0xDD) else Color.rgb(0xBB, 0x77, 0xFF)
                p.color = Color.argb(55, Color.red(glow), Color.green(glow), Color.blue(glow))
                canvas.drawCircle(x, y, 15f * s, p)
                p.color = Color.rgb(0xD8, 0xD2, 0xC0); canvas.drawRect(x - 2f, y - 2f, x + 2f, y + 7f, p)
                p.color = glow
                canvas.drawCircle(x, y - 4f, 5.5f * s, p); canvas.drawCircle(x + 8f * s, y + 2f, 4f * s, p)
            }
            DarkForestMap.P_RUNE_RING -> {
                p.style = Paint.Style.STROKE; p.strokeWidth = 3f
                p.color = Color.argb(120, 0x66, 0xDD, 0xBB); canvas.drawCircle(x, y, 34f * s, p)
                p.style = Paint.Style.FILL
            }
        }
    }

    fun drawWisps(canvas: Canvas, camX: Float, camY: Float, viewW: Float, viewH: Float, time: Float) {
        p.style = Paint.Style.FILL
        p.shader = null
        val hw = viewW / 2f + 80f
        val hh = viewH / 2f + 80f
        for (w in DarkForestMap.wisps) {
            val wx = w.x + sin(time * 0.9f + w.phase) * 24f
            val wy = w.y + cos(time * 1.15f + w.phase * 1.3f) * 18f
            if (abs(wx - camX) > hw || abs(wy - camY) > hh) continue
            val pulse = 0.65f + 0.35f * sin(time * 3.0f + w.phase)
            p.color = Color.argb((65 * pulse).toInt(), Color.red(w.color), Color.green(w.color), Color.blue(w.color))
            canvas.drawCircle(wx, wy, w.radius * 3.0f, p)
            p.color = Color.argb((215 * pulse).toInt(), Color.red(w.color), Color.green(w.color), Color.blue(w.color))
            canvas.drawCircle(wx, wy, w.radius, p)
        }
    }

    fun drawTwilightOverlay(canvas: Canvas, w: Float, h: Float) {
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            0f, 0f, 0f, h,
            Color.argb(40, 0x16, 0x48, 0x3A),
            Color.argb(88, 0x08, 0x14, 0x1C),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null
    }

    fun drawMinimap(
        canvas: Canvas,
        map: ArenaMap,
        left: Float,
        top: Float,
        mapW: Float,
        mapH: Float,
        hx: Float,
        hz: Float,
        remotes: List<Triple<Float, Float, Int>>
    ) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.color = Color.argb(185, 0x0C, 0x12, 0x14)
        rf.set(left - 3f, top - 3f, left + mapW + 3f, top + mapH + 3f)
        canvas.drawRoundRect(rf, 8f, 8f, p)

        val sx = mapW / (DarkForestMap.W * DarkForestMap.TILE)
        val sy = mapH / (DarkForestMap.H * DarkForestMap.TILE)

        if (map == ArenaMap.DARK_FOREST) {
            p.color = Color.rgb(0x1B, 0x30, 0x20)
            canvas.drawRect(left, top, left + mapW, top + mapH, p)
            for (z in DarkForestMap.ZONES) {
                p.color = z.tint
                canvas.drawRect(
                    left + z.x0 * DarkForestMap.TILE * sx,
                    top + z.y0 * DarkForestMap.TILE * sy,
                    left + (z.x1 + 1) * DarkForestMap.TILE * sx,
                    top + (z.y1 + 1) * DarkForestMap.TILE * sy,
                    p
                )
            }
            // Show all 6 Boss Landmarks & the Ancient World Tree Shrine clearly on the minimap
            for (lm in DarkForestMap.LANDMARKS) {
                val lx = left + lm.cx * sx
                val ly = top + lm.cy * sy
                p.color = Color.argb(190, 0, 0, 0)
                canvas.drawCircle(lx, ly, if (lm.id == DarkForestMap.LM_WORLD_TREE) 6.0f else 4.6f, p)
                p.color = lm.mapColor
                canvas.drawCircle(lx, ly, if (lm.id == DarkForestMap.LM_WORLD_TREE) 4.8f else 3.4f, p)
            }
        } else {
            p.color = Color.rgb(0x2A, 0x3D, 0x24)
            canvas.drawRect(left, top, left + mapW, top + mapH, p)
        }

        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.5f
        p.color = if (map == ArenaMap.DARK_FOREST) Color.rgb(0x55, 0xAA, 0x88) else Color.rgb(0x88, 0x99, 0xAA)
        canvas.drawRect(left, top, left + mapW, top + mapH, p)
        p.style = Paint.Style.FILL

        for ((rx, ry, col) in remotes) {
            p.color = col
            canvas.drawCircle(left + rx * sx, top + ry * sy, 3.0f, p)
        }
        p.color = Color.WHITE
        canvas.drawCircle(left + hx * sx, top + hz * sy, 3.8f, p)
        p.color = Color.rgb(0xFF, 0xEE, 0x55)
        canvas.drawCircle(left + hx * sx, top + hz * sy, 2.2f, p)
    }

    private fun drawOctagon(canvas: Canvas, cx: Float, cy: Float, r: Float, col: Int) {
        p.style = Paint.Style.FILL
        p.color = col
        path.reset()
        for (i in 0 until 8) {
            val a = i * 0.7854f + 0.3927f
            val px = cx + cos(a) * r; val py = cy + sin(a) * r
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, p)
    }
}
