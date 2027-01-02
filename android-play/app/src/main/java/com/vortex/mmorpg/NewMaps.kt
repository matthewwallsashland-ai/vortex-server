package com.vortex.mmorpg

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * v8.74: three new PvM/PvP/FFA arenas — Ashen Wastes, Frozen Hollow and
 * Sunken Ruins. Layouts are mirror-symmetric left/right so neither PvP
 * team gets a terrain advantage. Every solid tile is drawn as a pillar /
 * spike / block at the same tile, so there are no invisible walls.
 */
object NewMaps {
    const val W = 80
    const val H = 48
    const val TILE = 60f

    class Theme(val floorA: Int, val floorB: Int, val accent: Int, val pillar: Int, val pillarTop: Int, val glow: Int)

    private fun theme(m: ArenaMap): Theme = when (m) {
        ArenaMap.ASHEN_WASTES -> Theme(Color.rgb(0x2A,0x1E,0x1A), Color.rgb(0x24,0x18,0x14), Color.rgb(0xFF,0x6A,0x2A), Color.rgb(0x3A,0x2C,0x28), Color.rgb(0x55,0x40,0x38), Color.rgb(0xFF,0x8A,0x3A))
        ArenaMap.FROZEN_HOLLOW -> Theme(Color.rgb(0x2C,0x3E,0x52), Color.rgb(0x24,0x34,0x46), Color.rgb(0x9A,0xE6,0xFF), Color.rgb(0x7A,0xB8,0xD8), Color.rgb(0xD8,0xF2,0xFF), Color.rgb(0xB8,0xEC,0xFF))
        ArenaMap.HAUNTED_MANOR -> Theme(Color.rgb(0x2E,0x22,0x30), Color.rgb(0x26,0x1C,0x28), Color.rgb(0xB8,0x8A,0xFF), Color.rgb(0x4A,0x36,0x2A), Color.rgb(0x6A,0x50,0x3A), Color.rgb(0x9A,0xFF,0xC8))
        ArenaMap.THE_SCAR -> Theme(Color.rgb(0x1C,0x14,0x2A), Color.rgb(0x16,0x10,0x22), Color.rgb(0xB0,0x6B,0xFF), Color.rgb(0x2E,0x24,0x40), Color.rgb(0x4A,0x3A,0x66), Color.rgb(0xD0,0x9A,0xFF))
        // v9.72: six new arenas
        ArenaMap.THE_HULL -> Theme(Color.rgb(0x3A,0x2C,0x1E), Color.rgb(0x30,0x24,0x18), Color.rgb(0xFF,0xC8,0x6A), Color.rgb(0x5A,0x44,0x2E), Color.rgb(0x8A,0x6C,0x48), Color.rgb(0xFF,0xD8,0x8A))
        ArenaMap.CRYSTAL_CAVERNS -> Theme(Color.rgb(0x1E,0x1A,0x3A), Color.rgb(0x18,0x14,0x30), Color.rgb(0x8A,0xE6,0xFF), Color.rgb(0x3A,0x34,0x66), Color.rgb(0x6A,0x5E,0xA8), Color.rgb(0xC8,0x9A,0xFF))
        ArenaMap.BLOOD_MIRE -> Theme(Color.rgb(0x24,0x2E,0x1A), Color.rgb(0x1C,0x24,0x14), Color.rgb(0xC8,0x2A,0x3A), Color.rgb(0x3A,0x42,0x26), Color.rgb(0x5A,0x64,0x3A), Color.rgb(0x9A,0xE6,0x6A))
        ArenaMap.SKY_RUINS -> Theme(Color.rgb(0x2E,0x3E,0x52), Color.rgb(0x26,0x34,0x46), Color.rgb(0xFF,0xE0,0x8A), Color.rgb(0x7A,0x7E,0x8A), Color.rgb(0xC8,0xCC,0xD4), Color.rgb(0xFF,0xF0,0xB8))
        ArenaMap.EMBER_DEPTHS -> Theme(Color.rgb(0x2A,0x12,0x0E), Color.rgb(0x20,0x0E,0x0A), Color.rgb(0xFF,0x5A,0x1A), Color.rgb(0x3A,0x22,0x1E), Color.rgb(0x5E,0x3A,0x2E), Color.rgb(0xFF,0x9A,0x3A))
        ArenaMap.FROST_KINGS_TOMB -> Theme(Color.rgb(0x22,0x30,0x42), Color.rgb(0x1A,0x26,0x36), Color.rgb(0xA8,0xE4,0xFF), Color.rgb(0x4A,0x5E,0x74), Color.rgb(0xB8,0xD8,0xEC), Color.rgb(0x8A,0xFF,0xE0))
        else -> Theme(Color.rgb(0x1E,0x3A,0x3A), Color.rgb(0x18,0x30,0x32), Color.rgb(0x3A,0xD8,0xC8), Color.rgb(0x8A,0x7A,0x55), Color.rgb(0xB8,0xA8,0x78), Color.rgb(0x55,0xFF,0xE0))
    }

    fun isNew(m: ArenaMap) = m == ArenaMap.ASHEN_WASTES || m == ArenaMap.FROZEN_HOLLOW || m == ArenaMap.SUNKEN_RUINS || m == ArenaMap.HAUNTED_MANOR || m == ArenaMap.THE_SCAR ||
        // v9.72: six new arenas share the NewMaps grids/drawing
        m == ArenaMap.THE_HULL || m == ArenaMap.CRYSTAL_CAVERNS || m == ArenaMap.BLOOD_MIRE ||
        m == ArenaMap.SKY_RUINS || m == ArenaMap.EMBER_DEPTHS || m == ArenaMap.FROST_KINGS_TOMB

    /** Obstacle tiles (tx,ty), mirror-symmetric about the vertical centre. */
    private fun obstacles(m: ArenaMap): List<Pair<Int, Int>> {
        val out = mutableListOf<Pair<Int, Int>>()
        fun block(x: Int, y: Int, w: Int, h: Int) {
            for (dy in 0 until h) for (dx in 0 until w) {
                out.add((x + dx) to (y + dy))
                out.add((W - 1 - (x + dx)) to (y + dy))   // mirror
            }
        }
        when (m) {
            ArenaMap.ASHEN_WASTES -> {
                block(38, 22, 2, 4)          // central obsidian ring pillars (mirrored to 40..41)
                block(20, 10, 3, 2); block(20, 36, 3, 2)
                block(10, 22, 2, 4); block(30, 6, 2, 2); block(30, 40, 2, 2)
                block(14, 14, 2, 2); block(14, 32, 2, 2); block(34, 16, 1, 3); block(34, 29, 1, 3)
            }
            ArenaMap.FROZEN_HOLLOW -> {
                block(39, 23, 1, 2)          // centre ice spire (mirrored pair)
                block(16, 8, 4, 2); block(16, 38, 4, 2)
                block(8, 20, 2, 8); block(26, 18, 2, 3); block(26, 27, 2, 3)
                block(32, 10, 2, 2); block(32, 36, 2, 2); block(20, 23, 3, 2)
            }
            ArenaMap.HAUNTED_MANOR -> {
                // Manor rooms: wall runs with door gaps, mirrored wing to wing.
                block(12, 6, 14, 1); block(12, 41, 14, 1)        // north/south room walls
                block(12, 6, 1, 10); block(12, 32, 1, 10)        // west wing walls
                block(24, 16, 1, 6); block(24, 26, 1, 6)         // inner hall walls
                block(38, 20, 2, 8)                              // grand staircase block (mirrored)
                block(16, 22, 4, 1); block(16, 25, 4, 1)         // long dining tables
                block(30, 10, 2, 2); block(30, 36, 2, 2)         // fireplace blocks
                block(6, 22, 1, 4)                               // entry pillars
            }
            ArenaMap.THE_SCAR -> {
                // crater rim ring + shard spires, mirror-symmetric
                block(38, 18, 2, 3); block(38, 27, 2, 3)          // inner crater pillars
                block(30, 12, 3, 2); block(30, 34, 3, 2)
                block(18, 8, 2, 4); block(18, 36, 2, 4)
                block(10, 20, 2, 8); block(24, 22, 2, 4)
                block(34, 6, 2, 2); block(34, 40, 2, 2); block(14, 14, 2, 2); block(14, 32, 2, 2)
            }
            // v9.72: six new arenas, mirror-symmetric like the rest
            ArenaMap.THE_HULL -> {
                // ship deck: central keel/mast block, bulkhead walls with door gaps
                block(38, 20, 2, 8)
                block(14, 10, 10, 1); block(14, 37, 10, 1)
                block(14, 10, 1, 8); block(14, 30, 1, 8)
                block(28, 22, 4, 1); block(28, 25, 4, 1)         // mess tables
                block(32, 8, 2, 2); block(32, 38, 2, 2)          // cargo stacks
                block(6, 22, 1, 4)                               // entry pillars
            }
            ArenaMap.CRYSTAL_CAVERNS -> {
                // crystal clusters scattered through the cave
                block(38, 22, 2, 4)
                block(18, 10, 2, 3); block(18, 35, 2, 3)
                block(10, 22, 2, 4); block(28, 6, 2, 2); block(28, 40, 2, 2)
                block(14, 14, 2, 2); block(14, 32, 2, 2)
                block(32, 16, 2, 2); block(32, 30, 2, 2); block(24, 21, 1, 3)
            }
            ArenaMap.BLOOD_MIRE -> {
                // raised hummocks and drowned trunks between the pools
                block(38, 22, 2, 4)
                block(20, 12, 5, 2); block(20, 34, 5, 2)
                block(8, 20, 3, 3); block(8, 26, 3, 3)
                block(28, 18, 3, 2); block(28, 28, 3, 2)
                block(14, 6, 3, 2); block(14, 40, 3, 2)
            }
            ArenaMap.SKY_RUINS -> {
                // sparse island pillars, lots of open sky lanes
                block(38, 23, 2, 2)
                block(16, 10, 2, 2); block(16, 36, 2, 2)
                block(26, 20, 2, 2); block(26, 26, 2, 2)
                block(8, 22, 2, 4); block(32, 6, 2, 2); block(32, 40, 2, 2)
                block(20, 23, 3, 2)
            }
            ArenaMap.EMBER_DEPTHS -> {
                // lava-channel banks and basalt blocks under the Scar
                block(38, 18, 2, 3); block(38, 27, 2, 3)
                block(22, 10, 6, 2); block(22, 36, 6, 2)
                block(10, 22, 2, 4); block(30, 22, 2, 4)
                block(14, 14, 2, 2); block(14, 32, 2, 2)
            }
            ArenaMap.FROST_KINGS_TOMB -> {
                // crypt rows around the central sarcophagus block
                block(38, 20, 2, 8)
                block(16, 10, 8, 1); block(16, 37, 8, 1)
                block(16, 16, 1, 6); block(16, 26, 1, 6)
                block(28, 12, 2, 3); block(28, 33, 2, 3)
                block(8, 22, 2, 4); block(32, 22, 2, 4)
            }
            else -> {   // Sunken Ruins: broken colonnades
                for (y in intArrayOf(8, 14, 20, 26, 32, 38)) { block(18, y, 1, 1); block(30, y, 1, 1) }
                block(38, 21, 2, 6)
                block(10, 12, 2, 2); block(10, 34, 2, 2); block(24, 23, 2, 2)
            }
        }
        return out.distinct()
    }

    private val cache = HashMap<ArenaMap, Pair<Array<BooleanArray>, Array<BooleanArray>>>()

    fun grids(m: ArenaMap): Pair<Array<BooleanArray>, Array<BooleanArray>> = cache.getOrPut(m) {
        val solid = Array(H) { BooleanArray(W) }
        val block = Array(H) { BooleanArray(W) }
        for (x in 0 until W) { solid[0][x] = true; solid[H - 1][x] = true }
        for (y in 0 until H) { solid[y][0] = true; solid[y][W - 1] = true }
        for ((tx, ty) in obstacles(m)) if (tx in 1 until W - 1 && ty in 1 until H - 1) block[ty][tx] = true
        solid to block
    }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()

    // v9.02 Manor decor: (key, tileX, tileY) — drawn big, solid 2x2 at the base
    val MANOR_DECOR: List<Triple<String, Float, Float>> = listOf(
        Triple("nm_manor_bookshelf", 8f, 5f), Triple("nm_manor_bookshelf", 18f, 5f),
        Triple("nm_manor_bookshelf", 62f, 5f), Triple("nm_manor_bookshelf", 72f, 5f),
        Triple("nm_manor_bookshelf", 8f, 44f), Triple("nm_manor_bookshelf", 72f, 44f),
        Triple("nm_manor_fireplace", 20f, 12f), Triple("nm_manor_fireplace", 60f, 12f),
        Triple("nm_manor_fireplace", 20f, 38f), Triple("nm_manor_fireplace", 60f, 38f),
        Triple("nm_manor_stairs", 40f, 8f), Triple("nm_manor_stairs", 40f, 44f),
        Triple("nm_manor_bed", 10f, 28f), Triple("nm_manor_bed", 70f, 28f),
        Triple("nm_manor_table", 28f, 24f), Triple("nm_manor_table", 52f, 24f),
        Triple("nm_manor_armor", 34f, 18f), Triple("nm_manor_armor", 46f, 18f),
        Triple("nm_manor_armor", 34f, 32f), Triple("nm_manor_armor", 46f, 32f),
        Triple("nm_manor_clock", 14f, 18f), Triple("nm_manor_clock", 66f, 18f),
        Triple("nm_manor_piano", 14f, 34f), Triple("nm_manor_piano", 66f, 34f),
        Triple("nm_manor_bath", 28f, 44f), Triple("nm_manor_bath", 52f, 44f)
    )

    fun draw(canvas: Canvas, m: ArenaMap, camX: Float, camY: Float, w: Float, h: Float, time: Float, res: android.content.res.Resources? = null) {
        val t = theme(m)
        val x0 = max(0, ((camX - w / 2f) / TILE).toInt() - 1)
        val x1 = min(W - 1, ((camX + w / 2f) / TILE).toInt() + 1)
        val y0 = max(0, ((camY - h / 2f) / TILE).toInt() - 1)
        val y1 = min(H - 1, ((camY + h / 2f) / TILE).toInt() + 1)
        p.style = Paint.Style.FILL
        val painted886 = res != null && MapFloors.draw(canvas, m, res, W * TILE, H * TILE, camX, camY, w, h)
        for (ty in y0..y1) for (tx in x0..x1) {
            val l = tx * TILE; val tp = ty * TILE
            if (!painted886) {
                p.color = if ((tx + ty) % 2 == 0) t.floorA else t.floorB
                canvas.drawRect(l, tp, l + TILE, tp + TILE, p)
            }
            val seed = (tx * 73856093) xor (ty * 19349663)
            val sx = l + 10f + ((seed ushr 3) % 40)
            val sy = tp + 10f + ((seed ushr 9) % 40)
            if (!painted886) when (m) {
                ArenaMap.ASHEN_WASTES -> {
                    // glowing lava cracks
                    if (seed % 5 == 0) {
                        p.color = t.accent; p.alpha = 90 + (70 * (0.5f + 0.5f * sin(time * 2.4f + seed % 12))).toInt()
                        p.style = Paint.Style.STROKE; p.strokeWidth = 3f
                        canvas.drawLine(sx - 16f, sy, sx, sy + 6f, p); canvas.drawLine(sx, sy + 6f, sx + 18f, sy - 4f, p)
                        p.style = Paint.Style.FILL; p.alpha = 255
                    } else if (seed % 3 == 0) { p.color = Color.argb(60, 0, 0, 0); canvas.drawCircle(sx, sy, 5f, p) }
                }
                ArenaMap.FROZEN_HOLLOW -> {
                    // ice sheen + sparkle
                    if (seed % 4 == 0) {
                        p.color = t.accent; p.alpha = 50 + (60 * (0.5f + 0.5f * sin(time * 3f + seed % 9))).toInt()
                        canvas.drawCircle(sx, sy, 2.6f, p); p.alpha = 255
                    }
                    if (seed % 6 == 0) { p.color = Color.argb(45, 255, 255, 255); canvas.drawOval(RectF(l + 6f, tp + 18f, l + TILE - 6f, tp + 40f), p) }
                }
                ArenaMap.HAUNTED_MANOR -> {
                    // floorboards + ghost wisps
                    p.color = Color.argb(70, 0, 0, 0)
                    canvas.drawRect(l, tp + TILE - 3f, l + TILE, tp + TILE, p)
                    if (seed % 9 == 0) {
                        val wy = sy + 8f * sin(time * 1.6f + seed % 7)
                        p.color = t.glow; p.alpha = 60 + (50 * (0.5f + 0.5f * sin(time * 2f + seed % 5))).toInt()
                        canvas.drawCircle(sx, wy, 6f, p); canvas.drawCircle(sx, wy, 2.6f, p); p.alpha = 255
                    }
                }
                // v9.72: fallback floor detail for the six new arenas
                // (only drawn if the painted floor is unavailable)
                ArenaMap.THE_HULL, ArenaMap.CRYSTAL_CAVERNS, ArenaMap.BLOOD_MIRE,
                ArenaMap.SKY_RUINS, ArenaMap.EMBER_DEPTHS, ArenaMap.FROST_KINGS_TOMB -> {
                    if (seed % 4 == 0) {
                        p.color = t.glow; p.alpha = 50 + (60 * (0.5f + 0.5f * sin(time * 2.2f + seed % 9))).toInt()
                        canvas.drawCircle(sx, sy, 2.8f, p); p.alpha = 255
                    }
                    if (seed % 6 == 0) { p.color = Color.argb(50, 0, 0, 0); canvas.drawCircle(sx, sy, 6f, p) }
                }
                else -> {
                    // sunken ripples
                    if (seed % 5 == 0) {
                        p.color = t.accent; p.alpha = 45 + (40 * (0.5f + 0.5f * sin(time * 1.8f + seed % 11))).toInt()
                        p.style = Paint.Style.STROKE; p.strokeWidth = 2.5f
                        canvas.drawCircle(sx, sy, 9f + 4f * sin(time + seed % 6), p)
                        p.style = Paint.Style.FILL; p.alpha = 255
                    }
                }
            }
        }
        // centre emblem removed in v8.94 when the painted floor is showing
        val cx = W * TILE / 2f; val cy = H * TILE / 2f
        if (!painted886) {
        val pulse = 1f + 0.03f * sin(time * 2f)
        p.style = Paint.Style.STROKE; p.color = t.accent
        p.strokeWidth = 5f; p.alpha = 130; canvas.drawCircle(cx, cy, 155f * pulse, p)
        p.strokeWidth = 3f; p.alpha = 90; canvas.drawCircle(cx, cy, 112f * pulse, p)
        p.alpha = 110
        val d = 62f * pulse
        canvas.drawLine(cx, cy - d, cx + d, cy, p); canvas.drawLine(cx + d, cy, cx, cy + d, p)
        canvas.drawLine(cx, cy + d, cx - d, cy, p); canvas.drawLine(cx - d, cy, cx, cy - d, p)
        p.alpha = 255; p.style = Paint.Style.FILL
        }
        // border walls + obstacle pillars with bevel, cap and glow rune
        val (_, block) = grids(m)
        for (ty in y0..y1) for (tx in x0..x1) {
            val border = tx == 0 || ty == 0 || tx == W - 1 || ty == H - 1
            if (!border && !block[ty][tx]) continue
            val l = tx * TILE; val tp = ty * TILE
            p.color = Color.argb(110, 0, 0, 0)
            canvas.drawOval(RectF(l + 3f, tp + TILE - 15f, l + TILE - 3f, tp + TILE - 1f), p)
            // body with darker right edge
            p.color = t.pillar
            r.set(l + 6f, tp + 7f, l + TILE - 6f, tp + TILE - 5f)
            canvas.drawRoundRect(r, 9f, 9f, p)
            p.color = Color.argb(80, 0, 0, 0)
            r.set(l + TILE - 18f, tp + 10f, l + TILE - 6f, tp + TILE - 5f)
            canvas.drawRoundRect(r, 8f, 8f, p)
            // bevelled cap
            p.color = t.pillarTop
            r.set(l + 10f, tp + 7f, l + TILE - 10f, tp + 25f)
            canvas.drawRoundRect(r, 8f, 8f, p)
            p.color = Color.argb(90, 255, 255, 255)
            r.set(l + 13f, tp + 9f, l + TILE - 22f, tp + 15f)
            canvas.drawRoundRect(r, 5f, 5f, p)
            // glowing rune dot, pulsing
            val seed = (tx * 31 + ty * 17) % 9
            p.color = t.glow; p.alpha = 130 + (90 * (0.5f + 0.5f * sin(time * 2.6f + seed))).toInt()
            canvas.drawCircle(l + TILE / 2f, tp + 16f, 4f, p)
            p.alpha = 70; canvas.drawCircle(l + TILE / 2f, tp + 16f, 8f, p)
            p.alpha = 255
        }
        // v9.59: painted decor (thrones, dragons, crystals, trees, Manor furniture) removed for lag.
        // Obstacle pillars / Manor walls above stay: they are the real walls and still block.
    }
}
