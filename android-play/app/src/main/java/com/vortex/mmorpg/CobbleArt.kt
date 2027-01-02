package com.vortex.mmorpg

/**
 * v7.77 Cobblestone wall segments drawn as connected runs (rendering only; layout unchanged).
 * Each tile looks at its N/S/E/W wall neighbours (mask bits 1 = N, 2 = E, 4 = S, 8 = W):
 *  - the darker front (south) face is drawn only where the south neighbour is open, so a vertical run shows it
 *    only on its bottom tile, and a horizontal run shows one continuous front;
 *  - everywhere else the tile is top surface, so a vertical run is one continuous top with no seams between tiles;
 *  - open east/west sides get a shaded side edge, open ends get a cap edge;
 *  - crumbled ends and rubble only appear on the open ends of a run.
 * Draws in tile-local pixels (0..60), and may spill a little past the tile (shadow, rubble).
 */
object CobbleArt {
    const val TILE = 60f
    const val TOP_H = 18f          // depth of the top surface on a tile that shows its front face
    const val SIDE = 6f            // width of the shaded east/west side edge
    const val PAD = 14             // bitmap padding around a tile

    fun hash(tx: Int, ty: Int): Int {
        var h = (tx * 73856093) xor (ty * 19349663) xor 0x0C0B
        h = h * 1664525 + 1013904223
        return h
    }

    fun mask(tx: Int, ty: Int, wall: (Int, Int) -> Boolean): Int {
        var m = 0
        if (wall(tx, ty - 1)) m = m or 1
        if (wall(tx + 1, ty)) m = m or 2
        if (wall(tx, ty + 1)) m = m or 4
        if (wall(tx - 1, ty)) m = m or 8
        return m
    }

    private fun isEnd(m: Int): Boolean {
        val n = (m and 1) + ((m shr 1) and 1) + ((m shr 2) and 1) + ((m shr 3) and 1)
        return n <= 1
    }

    fun draw(c: ArtCanvas, tx: Int, ty: Int, m: Int) {
        val h = hash(tx, ty)
        val nN = m and 1 != 0; val nE = m and 2 != 0; val nS = m and 4 != 0; val nW = m and 8 != 0
        val vertical = (nN || nS) && !nE && !nW
        val front = !nS
        val T = TILE
        val topBottom = if (front) TOP_H else T
        val crumbled = isEnd(m) && ((h ushr 8) and 3) == 0

        // shadow on the ground
        if (front) c.box(4f, T - 4f, T + 6f, T + 8f, 0x50000000)
        else c.box(T - SIDE + 3f, 0f, T + 5f, T + 4f, 0x40000000)

        if (front) {
            // front face
            c.box(0f, TOP_H - 2f, T, T, 0xFF5E5C58.toInt())
            // joints on the front, offset by the tile so they don't line up into a grid
            val off = ((h ushr 16) and 7).toFloat()
            c.line(30f + off - 4f, TOP_H - 2f, 30f + off - 4f, 39f, 2f, 0xFF4A4844.toInt())
            c.line(0f, 39f, T, 39f, 2f, 0xFF4A4844.toInt())
            if (!nE) c.line(T - 30f + off, 39f, T - 30f + off, T, 2f, 0xFF4A4844.toInt())
            if (((h ushr 14) and 3) == 1) c.oval(34f, 42f, 52f, 52f, 0xFF3A5E2A.toInt())
            // end caps of the front face
            if (!nW) c.box(0f, TOP_H - 2f, 4f, T, 0xFF4A4844.toInt())
            if (!nE) c.box(T - 4f, TOP_H - 2f, T, T, 0xFF4A4844.toInt())
            // bottom edge
            c.box(0f, T - 3f, T, T, 0xFF45433F.toInt())
        }

        // top surface
        c.box(0f, 0f, T, topBottom, 0xFF8C8A82.toInt())
        // cobbles: staggered stones in world space so the pattern runs on across tile borders
        val stoneH = 15f
        var row = 0
        var yy = ty * T
        val yStart = ty * T
        // rows aligned to world y
        var wy = Math.floor((yStart / stoneH).toDouble()).toFloat() * stoneH
        while (wy < yStart + topBottom) {
            val ri = Math.floor((wy / stoneH).toDouble()).toInt()
            val shift = if (ri % 2 == 0) 0f else 11f
            var wx = Math.floor(((tx * T - shift) / 22f).toDouble()).toFloat() * 22f + shift
            while (wx < tx * T + T) {
                val l = wx - tx * T + 1.5f; val r = wx + 22f - tx * T - 1.5f
                val t = wy - yStart + 1.5f; val b = wy + stoneH - yStart - 1.5f
                val cl = maxOf(l, 0f); val cr = minOf(r, T); val ct = maxOf(t, 0f); val cb = minOf(b, topBottom)
                if (cr - cl > 1f && cb - ct > 1f) {
                    var sh = (Math.floor((wx / 22f).toDouble()).toInt() * 73856093) xor (ri * 19349663) xor 0x51
                    sh = sh * 1664525 + 1013904223
                    val tone = when ((sh ushr 9) and 3) { 0 -> 0xFF94928A.toInt(); 1 -> 0xFF86847C.toInt(); 2 -> 0xFF8E8C84.toInt(); else -> 0xFF82807A.toInt() }
                    c.box(cl, ct, cr, cb, tone)
                }
                wx += 22f
            }
            wy += stoneH
            row++
        }
        // moss bits on the top
        if (((h ushr 12) and 1) == 0) c.oval(8f, minOf(4f, topBottom - 8f), 26f, minOf(12f, topBottom - 1f), 0xFF3A5E2A.toInt())
        if (topBottom > 40f && ((h ushr 20) and 1) == 1) c.oval(30f, 36f, 48f, 46f, 0xFF3A5E2A.toInt())

        if (vertical || nN || nS) {
            // shaded side edges along a vertical run (and the vertical leg of an L)
            if (!nW) {
                c.box(0f, 0f, SIDE, topBottom, 0xFF6E6C66.toInt())
                c.line(SIDE, 0f, SIDE, topBottom, 1.5f, 0xFF5A5854.toInt())
            }
            if (!nE) {
                c.box(T - SIDE, 0f, T, topBottom, 0xFF5A5854.toInt())
                c.line(T - SIDE, 0f, T - SIDE, topBottom, 1.5f, 0xFF4A4844.toInt())
            }
        }
        // clean cap edge on an open north end
        if (!nN) c.box(0f, 0f, T, 3f, 0xFF6A6862.toInt())
        // edge line where the top meets the front
        if (front) c.line(0f, TOP_H, T, TOP_H, 2f, 0xFF4A4844.toInt())
        // open east/west ends of a horizontal run: cap edge
        if (!vertical && !(nN || nS)) {
            if (!nW) c.box(0f, 0f, 3f, topBottom, 0xFF6A6862.toInt())
            if (!nE) c.box(T - 3f, 0f, T, topBottom, 0xFF5A5854.toInt())
        }

        if (crumbled) {
            // broken end: a bite out of the open end, with rubble beside it
            val grass = 0xFF4C7234.toInt()
            when {
                !nS && (nN) -> { // south end of a vertical run: broken front
                    c.box(38f, T - 12f, T, T, grass)
                    c.disc(46f, T + 7f, 5f, 0xFF7A7870.toInt()); c.disc(55f, T + 10f, 3.5f, 0xFF6A6862.toInt())
                }
                !nN && nS -> { // north end of a vertical run
                    c.box(36f, 0f, T, 9f, grass)
                    c.disc(48f, -6f, 4.5f, 0xFF7A7870.toInt()); c.disc(56f, -2f, 3f, 0xFF6A6862.toInt())
                }
                !nE && nW -> { // east end of a horizontal run
                    c.box(T - 14f, 0f, T, 8f, grass)
                    c.disc(T + 6f, T + 5f, 5f, 0xFF7A7870.toInt()); c.disc(T + 11f, T - 4f, 3.5f, 0xFF6A6862.toInt())
                }
                !nW && nE -> { // west end
                    c.box(0f, 0f, 14f, 8f, grass)
                    c.disc(-6f, T + 5f, 5f, 0xFF7A7870.toInt()); c.disc(-11f, T - 3f, 3.5f, 0xFF6A6862.toInt())
                }
                else -> { // lone tile
                    c.box(40f, 0f, T, 8f, grass)
                    c.disc(48f, T + 6f, 5f, 0xFF7A7870.toInt()); c.disc(56f, T + 10f, 3.5f, 0xFF6A6862.toInt())
                }
            }
        }
    }

    /**
     * v7.77 gateway showpiece. Drawn in the local pixels of opening tile [i] (0 = left opening tile, 1 = right).
     * The opening tiles are walkable; the arch spans above them, between the two wall pieces.
     */
    fun drawArch(c: ArtCanvas, i: Int, tx: Int, ty: Int) {
        val T = TILE
        // ground shadow under the arch
        c.box(0f, 6f, T, T - 6f, 0x22000000)
        // the arch band across the top of the opening (a lintel), continuing the wall tops on both sides
        c.box(0f, -6f, T, 16f, 0xFF5E5C58.toInt())
        c.box(0f, -10f, T, 8f, 0xFF8C8A82.toInt())
        c.line(0f, 8f, T, 8f, 2f, 0xFF4A4844.toInt())
        // voussoir joints
        val jx = if (i == 0) 22f else 38f
        c.line(jx, -10f, jx + (if (i == 0) -4f else 4f), 8f, 2f, 0xFF4A4844.toInt())
        c.line(T / 2f + (if (i == 0) 8f else -8f), -10f, T / 2f + (if (i == 0) 8f else -8f), 8f, 2f, 0xFF4A4844.toInt())
        // broken middle: a missing stone at the crown
        if (i == 0) {
            c.poly(floatArrayOf(T - 12f, -10f, T, -10f, T, -2f, T - 6f, 2f), 0xFF4C7234.toInt())
        }
        // underside shadow of the lintel
        c.box(0f, 16f, T, 21f, 0x66000000)
        // ivy hanging from the arch
        val vx = if (i == 0) 14f else 44f
        c.line(vx, 14f, vx + 2f, 34f, 2.5f, 0xFF2F5A24.toInt())
        c.disc(vx - 3f, 24f, 3.5f, 0xFF3A6B2E.toInt())
        c.disc(vx + 4f, 30f, 3f, 0xFF477A34.toInt())
        c.disc(vx, 36f, 3f, 0xFF345F28.toInt())
        // moss on the lintel
        c.oval(if (i == 0) 30f else 6f, -8f, if (i == 0) 46f else 22f, -2f, 0xFF3A5E2A.toInt())
    }

    /** Taller end pillar on an arch end tile, drawn over the wall tile (local pixels). [west] = the west end. */
    fun drawPillar(c: ArtCanvas, west: Boolean) {
        val T = TILE
        val l = if (west) 4f else T - 30f
        val r = l + 26f
        // pillar rises above the wall top
        c.box(l + 3f, -30f, r + 4f, -4f, 0x50000000)
        c.box(l, -34f, r, 6f, 0xFF6A6862.toInt())
        c.box(l, -34f, l + 6f, 6f, 0xFF7E7C74.toInt())
        c.box(r - 5f, -34f, r, 6f, 0xFF52504C.toInt())
        // cap stone
        c.box(l - 4f, -40f, r + 4f, -32f, 0xFF8C8A82.toInt())
        c.box(l - 4f, -34f, r + 4f, -32f, 0xFF5E5C58.toInt())
        // joints
        c.line(l, -20f, r, -20f, 2f, 0xFF4A4844.toInt())
        c.line(l, -8f, r, -8f, 2f, 0xFF4A4844.toInt())
        // moss
        c.oval(l + 6f, -30f, l + 20f, -24f, 0xFF3A5E2A.toInt())
        if (west) {
            // banner hanging on the west pillar
            c.poly(floatArrayOf(l + 5f, -18f, r - 5f, -18f, r - 5f, 2f, (l + r) / 2f, -3f, l + 5f, 2f), 0xFF5A2A3A.toInt())
            c.line(l + 2f, -19f, r - 2f, -19f, 2.5f, 0xFF3A2A1A.toInt())
        } else {
            // torch sconce on the east pillar
            c.line((l + r) / 2f, -6f, (l + r) / 2f, -16f, 3f, 0xFF3A2A1A.toInt())
            c.disc((l + r) / 2f, -20f, 5f, 0xFFE08A2A.toInt())
            c.disc((l + r) / 2f, -22f, 2.5f, 0xFFFFD070.toInt())
        }
        // ivy climbing the pillar
        c.line(l + 3f, 4f, l + 6f, -22f, 2f, 0xFF2F5A24.toInt())
        c.disc(l + 8f, -12f, 3f, 0xFF3A6B2E.toInt())
    }
}
