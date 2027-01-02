package com.vortex.mmorpg

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * v7.78 room set pieces: eight centrepieces that replace the old room features, plus the small-clutter thinning rule.
 * Pure rules (no Android), so the tests and the preview use exactly what the game uses.
 */
object Showpieces {
    const val TILE = 60f
    const val REAPER = 0; const val THRONE = 1; const val ALTAR = 2; const val TOWER = 3; const val DRAGON = 4
    const val FOUNTAIN = 5; const val HUT = 6; const val CAULDRON = 7; const val STONE = 8
    const val G_CIRCLE = 0; const val G_TAIL = 1; const val G_FOUNTAIN = 2; const val G_PORTAL = 3

    /** Something drawn standing up, sorted by its base line (x, y) together with monsters and the hero. */
    class Item(val id: Int, val variant: Int, val x: Float, val y: Float)
    /** Something drawn flat on the ground, behind everything that moves. r = culling radius. */
    class Ground(val id: Int, val x: Float, val y: Float, val r: Float)

    val ITEMS: List<Item> = listOf(
        Item(REAPER, 0, 14 * TILE + 30f, 17 * TILE),
        Item(THRONE, 0, 29 * TILE, 10 * TILE),
        Item(ALTAR, 0, 49 * TILE + 30f, 9 * TILE),
        Item(TOWER, 0, 70 * TILE, 11 * TILE),
        Item(DRAGON, 0, 9 * TILE, 36 * TILE),
        Item(FOUNTAIN, 0, 30 * TILE, 36 * TILE),
        Item(HUT, 0, 52 * TILE, 35 * TILE),
        Item(CAULDRON, 0, 3030f, 2124f),
        Item(STONE, 0, 72 * TILE + 30f, 42 * TILE + 44f),
        Item(STONE, 1, 4290f, 2668f),
        Item(STONE, 2, 4170f, 2668f),
        Item(STONE, 3, 68 * TILE + 30f, 42 * TILE + 44f),
        Item(STONE, 4, 4170f, 2460f),
        Item(STONE, 5, 4290f, 2460f)
    ).sortedBy { it.y }

    val GROUNDS: List<Ground> = listOf(
        Ground(G_CIRCLE, 49 * TILE + 30f, 12 * TILE, 240f),
        Ground(G_TAIL, 9 * TILE, 36 * TILE, 300f),
        Ground(G_FOUNTAIN, 30 * TILE, 36 * TILE - 10f, 170f),
        Ground(G_PORTAL, 4230f, 2550f, 170f)
    )

    /** The tiles the set pieces block (all at least 3 tiles from the border). */
    val BLOCK_TILES: List<Pair<Int, Int>> = listOf(
        14 to 16,                                              // the reaper statue
        28 to 8, 29 to 8, 28 to 9, 29 to 9,                    // the skull throne
        49 to 8,                                               // the altar
        69 to 9, 70 to 9, 69 to 10, 70 to 10,                  // the bell tower
        8 to 34, 9 to 34, 8 to 35, 9 to 35,                    // the dragon's skull and ribcage
        29 to 34, 30 to 34, 29 to 35, 30 to 35,                // the fountain
        51 to 33, 52 to 33, 51 to 34, 52 to 34,                // the witch's hut
        68 to 42, 72 to 42                                     // the two big portal stones
    )

    val NAMES = arrayOf("reaper's graveyard", "skull throne crypt", "necromancer's circle", "haunted bell tower",
        "dragon skeleton", "cursed soul fountain", "witch's hut", "vortex portal")

    /** [left, top, right, bottom] of what an item or ground piece covers, relative to its base point. */
    fun extents(id: Int): FloatArray = when (id) {
        REAPER -> floatArrayOf(-70f, -280f, 70f, 24f)
        THRONE -> floatArrayOf(-150f, -262f, 156f, 30f)
        ALTAR -> floatArrayOf(-50f, -90f, 50f, 12f)
        TOWER -> floatArrayOf(-100f, -290f, 100f, 30f)
        DRAGON -> floatArrayOf(-140f, -190f, 180f, 30f)
        FOUNTAIN -> floatArrayOf(-110f, -270f, 110f, 40f)
        HUT -> floatArrayOf(-125f, -250f, 130f, 30f)
        CAULDRON -> floatArrayOf(-50f, -90f, 50f, 14f)
        else -> floatArrayOf(-40f, -130f, 40f, 16f)    // STONE
    }

    /** World boxes that the set pieces cover: props that touch one are dropped (nothing else moves). */
    fun artBoxes(): List<FloatArray> {
        val l = ArrayList<FloatArray>()
        for (it in ITEMS) { val e = extents(it.id); l.add(floatArrayOf(it.x + e[0], it.y + e[1], it.x + e[2], it.y + e[3])) }
        l.add(floatArrayOf(49 * TILE + 30f - 215f, 12 * TILE - 190f, 49 * TILE + 30f + 215f, 12 * TILE + 190f))   // the ritual circle
        l.add(floatArrayOf(9 * TILE + 80f, 36 * TILE - 30f, 9 * TILE + 250f, 36 * TILE + 112f))                       // the dragon's tail
        l.add(floatArrayOf(30 * TILE - 120f, 36 * TILE - 80f, 30 * TILE + 120f, 36 * TILE + 60f))                    // the fountain glow
        l.add(floatArrayOf(4230f - 125f, 2550f - 125f, 4230f + 125f, 2550f + 125f))                                   // the portal
        return l
    }
    fun collides(p: SceneryRules.Prop): Boolean {
        val f = SceneryRules.footprint(p)
        for (b in artBoxes()) if (SceneryRules.tooClose(f, b)) return true
        return false
    }

    /** v7.78: small clutter (grass tufts, thorns, pebbles, bones, skulls, rib piles, cracks, scorch marks, wisps) is halved:
     *  every other one of each kind, in the order the generator made them. No prop moves. */
    val SMALL = setOf(SceneryRules.BUSH, SceneryRules.THORNS, SceneryRules.ROCKS, SceneryRules.BONES, SceneryRules.SKULLS,
        SceneryRules.RIBS, SceneryRules.CRACKS, SceneryRules.SCORCH, SceneryRules.WISPS)
    fun thin(props: List<SceneryRules.Prop>): List<SceneryRules.Prop> {
        val n = IntArray(SceneryRules.KIND_COUNT)
        val out = ArrayList<SceneryRules.Prop>()
        for (p in props) {
            if (p.kind !in SMALL) { out.add(p); continue }
            if (n[p.kind]++ % 2 == 0) out.add(p)
        }
        return out
    }
}

object ShowArt {
    private fun rgb(r: Int, g: Int, b: Int, a: Int = 255) = (a shl 24) or (r shl 16) or (g shl 8) or b
    private fun al(c: Int, a: Int) = (a.coerceIn(0, 255) shl 24) or (c and 0xFFFFFF)
    private fun shade(c: Int, f: Float): Int {
        val r = (((c shr 16) and 255) * f).toInt().coerceIn(0, 255)
        val g = (((c shr 8) and 255) * f).toInt().coerceIn(0, 255)
        val b = ((c and 255) * f).toInt().coerceIn(0, 255)
        return (c and (255 shl 24)) or (r shl 16) or (g shl 8) or b
    }
    private fun hsh(a: Int, b: Int = 0): Int { var h = (a * 73856093) xor (b * 19349663); h = h * 1664525 + 1013904223; return h xor (h ushr 15) }
    private fun rnd(a: Int, b: Int = 0): Float = ((hsh(a, b) ushr 6) and 0xFFFF) / 65535f
    private fun glow(c: ArtCanvas, x: Float, y: Float, r: Float, col: Int, a: Int, n: Int = 4) {
        for (i in 0 until n) c.disc(x, y, r * (n - i) / n, al(col, a / n))
    }
    private fun slab(c: ArtCanvas, l: Float, t: Float, r: Float, b: Float, d: Float, col: Int) {
        c.box(l, t, r, b, col)
        c.poly(floatArrayOf(l, t, l + d * 0.5f, t - d * 0.55f, r + d * 0.5f, t - d * 0.55f, r, t), shade(col, 1.25f))
        c.poly(floatArrayOf(r, t, r + d * 0.5f, t - d * 0.55f, r + d * 0.5f, b - d * 0.55f, r, b), shade(col, 0.68f))
        c.line(l, t, r, t, 1.2f, shade(col, 0.6f))
    }
    private fun joints(c: ArtCanvas, l: Float, t: Float, r: Float, b: Float, rowH: Float, col: Int, seed: Int) {
        var y = t + rowH; var row = 0
        while (y < b - 1f) {
            c.line(l, y, r, y, 1.1f, shade(col, 0.66f))
            var x = l + 8f + rnd(seed, row) * 14f
            while (x < r - 4f) { c.line(x, y - rowH, x, y, 1.1f, shade(col, 0.66f)); x += 16f + rnd(seed + 5, row + (x * 3f).toInt()) * 14f }
            y += rowH; row++
        }
    }
    private val BONE = rgb(0xE6, 0xDE, 0xC8)
    private val DARK = rgb(0x12, 0x10, 0x14)
    private fun skull(c: ArtCanvas, x: Float, y: Float, r: Float, bone: Int = BONE) {
        c.oval(x - r * 0.62f, y + r * 0.35f, x + r * 0.62f, y + r * 1.2f, shade(bone, 0.82f))
        c.disc(x, y, r, bone)
        c.disc(x - r * 0.4f, y - r * 0.02f, r * 0.26f, DARK); c.disc(x + r * 0.4f, y - r * 0.02f, r * 0.26f, DARK)
        c.poly(floatArrayOf(x, y + r * 0.2f, x - r * 0.12f, y + r * 0.5f, x + r * 0.12f, y + r * 0.5f), DARK)
        c.line(x - r * 0.35f, y + r * 0.86f, x + r * 0.35f, y + r * 0.86f, 1f, DARK)
    }
    private fun flick(t: Float, i: Int): Float = 0.78f + 0.16f * sin(t * 9.1f + i * 2.3f) + 0.08f * sin(t * 23f + i * 5.1f)

    // ---------------------------------------------------------------------------------------------------------------
    fun isBaked(id: Int) = true
    fun drawStatic(c: ArtCanvas, id: Int, v: Int) {
        when (id) {
            Showpieces.REAPER -> reaperStatic(c)
            Showpieces.THRONE -> throneStatic(c)
            Showpieces.ALTAR -> altarStatic(c)
            Showpieces.TOWER -> towerStatic(c)
            Showpieces.DRAGON -> dragonStatic(c)
            Showpieces.FOUNTAIN -> fountainStatic(c)
            Showpieces.HUT -> hutStatic(c)
            Showpieces.CAULDRON -> cauldronStatic(c)
            else -> stoneStatic(c, v)
        }
    }
    fun drawLive(c: ArtCanvas, id: Int, v: Int, t: Float) {
        when (id) {
            Showpieces.REAPER -> reaperLive(c, t)
            Showpieces.THRONE -> throneLive(c, t)
            Showpieces.ALTAR -> altarLive(c, t)
            Showpieces.TOWER -> towerLive(c, t)
            Showpieces.DRAGON -> dragonLive(c, t)
            Showpieces.FOUNTAIN -> fountainLive(c, t)
            Showpieces.HUT -> hutLive(c, t)
            Showpieces.CAULDRON -> cauldronLive(c, t)
            else -> stoneLive(c, v, t)
        }
    }
    fun drawGround(c: ArtCanvas, id: Int, t: Float) {
        when (id) {
            Showpieces.G_CIRCLE -> circleGround(c, t)
            Showpieces.G_TAIL -> tailGround(c)
            Showpieces.G_FOUNTAIN -> fountainGround(c, t)
            else -> portalGround(c, t)
        }
    }

    // ---- 1. the grim reaper statue ---------------------------------------------------------------------------------
    private fun reaperStatic(c: ArtCanvas) {
        val stone = rgb(0x6E, 0x6C, 0x66)
        c.oval(-50f, -9f, 58f, 15f, rgb(0, 0, 0, 70))
        slab(c, -36f, -26f, 36f, 0f, 14f, rgb(0x74, 0x72, 0x6A))
        joints(c, -36f, -26f, 36f, 0f, 12f, rgb(0x74, 0x72, 0x6A), 11)
        slab(c, -28f, -50f, 28f, -26f, 12f, rgb(0x7C, 0x7A, 0x72))
        c.line(36f, -50f, 36f, -264f, 5f, rgb(0x4A, 0x3E, 0x30))
        val robe = floatArrayOf(-27f, -50f, -33f, -62f, -24f, -122f, -17f, -166f, -21f, -186f, -14f, -216f, 0f, -234f, 14f, -216f, 21f, -186f, 17f, -166f, 24f, -122f, 33f, -62f, 27f, -50f)
        c.poly(robe, stone)
        c.poly(floatArrayOf(-27f, -50f, -33f, -62f, -24f, -122f, -17f, -166f, -21f, -186f, -14f, -216f, 0f, -234f, -3f, -150f, -8f, -50f), shade(stone, 0.78f))
        for (i in 0 until 5) { val x = -20f + i * 10f; c.line(x, -54f, x * 0.55f, -150f, 1.6f, shade(stone, 0.6f)) }
        c.line(-14f, -166f, -38f, -146f, 13f, stone); c.line(14f, -168f, 36f, -146f, 13f, stone); c.line(18f, -140f, 36f, -112f, 11f, stone)
        c.oval(-14f, -226f, 14f, -174f, shade(stone, 0.45f))
        c.oval(-10f, -218f, 10f, -180f, rgb(6, 6, 9))
        c.line(-14f, -218f, 0f, -234f, 2f, shade(stone, 1.3f)); c.line(0f, -234f, 14f, -218f, 2f, shade(stone, 1.15f))
        c.disc(36f, -146f, 6f, BONE); c.disc(36f, -112f, 5.5f, BONE); c.disc(-40f, -144f, 6f, BONE)
        // the scythe blade
        c.poly(floatArrayOf(36f, -266f, 18f, -278f, 0f, -276f, -18f, -264f, -32f, -242f, -14f, -256f, 2f, -262f, 18f, -258f, 36f, -250f), rgb(0xB4, 0xB8, 0xC0))
        c.line(34f, -268f, 0f, -272f, 1.6f, rgb(0xEA, 0xEE, 0xF2)); c.line(0f, -272f, -26f, -250f, 1.6f, rgb(0xEA, 0xEE, 0xF2))
        // the lantern on a chain
        c.line(-42f, -140f, -46f, -124f, 1.8f, rgb(0x20, 0x20, 0x26))
        c.poly(floatArrayOf(-55f, -124f, -37f, -124f, -46f, -134f), rgb(0x20, 0x20, 0x26))
        c.box(-53f, -124f, -39f, -96f, rgb(0x20, 0x20, 0x26))
        c.box(-50f, -121f, -42f, -99f, rgb(0x2A, 0x5A, 0x34))
        c.line(-46f, -122f, -46f, -98f, 1.2f, rgb(0x20, 0x20, 0x26)); c.box(-54f, -98f, -38f, -94f, rgb(0x20, 0x20, 0x26))
        // moss, ivy, cracks, fallen chips
        c.oval(-36f, -22f, -10f, -6f, rgb(0x3C, 0x62, 0x34, 210)); c.oval(14f, -50f, 30f, -38f, rgb(0x3C, 0x62, 0x34, 200))
        c.line(30f, 0f, 26f, -14f, 2f, rgb(0x2C, 0x52, 0x2A)); c.line(26f, -14f, 30f, -26f, 2f, rgb(0x2C, 0x52, 0x2A)); c.disc(31f, -22f, 3f, rgb(0x3C, 0x70, 0x34))
        c.disc(24f, -12f, 2.6f, rgb(0x3C, 0x70, 0x34)); c.disc(27f, -34f, 2.6f, rgb(0x3C, 0x70, 0x34))
        c.line(-6f, -18f, -2f, -4f, 1.2f, shade(stone, 0.45f)); c.line(10f, -90f, 14f, -70f, 1.2f, shade(stone, 0.5f))
        c.poly(floatArrayOf(-50f, 4f, -42f, -4f, -34f, 4f, -40f, 8f), rgb(0x6A, 0x68, 0x62)); c.poly(floatArrayOf(40f, 6f, 48f, 0f, 56f, 6f, 48f, 10f), rgb(0x60, 0x5E, 0x58))
    }
    private fun reaperLive(c: ArtCanvas, t: Float) {
        val f = flick(t, 0)
        c.oval(-104f, -6f, 8f, 18f, rgb(70, 255, 120, (46 * f).toInt()))
        glow(c, -46f, -108f, 54f, rgb(70, 255, 120), (84 * f).toInt(), 5)
        c.box(-50f, -121f, -42f, -99f, rgb(150, 255, 170, (230 * f).toInt()))
        c.box(-48f, -119f, -44f, -101f, rgb(230, 255, 235, (200 * f).toInt()))
        val e = 150 + (60 * sin(t * 2f)).toInt()
        c.disc(-4f, -199f, 1.9f, rgb(120, 255, 150, e)); c.disc(4f, -199f, 1.9f, rgb(120, 255, 150, e))
    }

    // ---- 2. the skull throne ------------------------------------------------------------------------------------------
    private val CANDLES = arrayOf(floatArrayOf(-104f, -4f, 26f), floatArrayOf(-76f, -26f, 20f), floatArrayOf(-56f, -48f, 16f),
        floatArrayOf(56f, -48f, 22f), floatArrayOf(78f, -26f, 26f), floatArrayOf(104f, -4f, 18f))
    private fun throneStatic(c: ArtCanvas) {
        val st = rgb(0x4C, 0x4A, 0x48)
        c.oval(-104f, -14f, 104f, 22f, rgb(0, 0, 0, 80))
        slab(c, -84f, -24f, 84f, 0f, 16f, st); joints(c, -84f, -24f, 84f, 0f, 12f, st, 21)
        slab(c, -64f, -46f, 64f, -24f, 12f, rgb(0x58, 0x55, 0x52))
        c.box(-36f, -206f, 36f, -64f, rgb(0x22, 0x1E, 0x1C))
        val boneD = shade(BONE, 0.78f)
        for (i in 0..5) c.line(-36f, -86f - i * 22f, 36f, -86f - i * 22f, 4.5f, boneD)
        for (sx in listOf(-1f, 1f)) {
            val x = sx * 42f
            c.line(x, -60f, x, -214f, 12f, shade(BONE, 0.9f)); c.line(x - 3f, -60f, x - 3f, -214f, 3f, shade(BONE, 1.05f))
            for (k in 0..4) skull(c, x, -80f - k * 28f, 10f)
            c.box(x - 9f, -102f - 4f, x + 9f, -96f, shade(BONE, 0.7f))
        }
        skull(c, 0f, -210f, 22f)
        for (sx in listOf(-1f, 1f)) { c.line(sx * 16f, -226f, sx * 36f, -252f, 5f, boneD); c.line(sx * 28f, -240f, sx * 44f, -240f, 4f, boneD); c.line(sx * 32f, -246f, sx * 42f, -262f, 4f, boneD) }
        for (sx in listOf(-1f, 1f)) { c.box(sx * 52f - 8f, -100f, sx * 52f + 8f, -60f, shade(BONE, 0.88f)); skull(c, sx * 52f, -106f, 9f) }
        val velvet = rgb(0x5A, 0x16, 0x1E)
        slab(c, -42f, -72f, 42f, -48f, 16f, velvet)
        c.poly(floatArrayOf(-42f, -48f, -34f, -40f, -26f, -48f, -14f, -37f, -4f, -48f, 8f, -40f, 18f, -48f, 30f, -38f, 42f, -48f), shade(velvet, 0.75f))
        // the rusted crown
        val rust = rgb(0xA8, 0x5A, 0x26); val rustD = rgb(0x6E, 0x38, 0x1A)
        c.box(-14f, -88f, 14f, -78f, rust)
        for (i in 0..4) { val x = -12f + i * 6f; c.poly(floatArrayOf(x - 3.2f, -88f, x, -102f - (i % 2) * 4f, x + 3.2f, -88f), rust) }
        c.box(-14f, -82f, 14f, -78f, rustD); c.disc(0f, -84f, 2.3f, rgb(0xC0, 0x20, 0x30)); c.disc(-8f, -84f, 1.6f, rgb(0x30, 0x80, 0x50)); c.disc(8f, -84f, 1.6f, rgb(0x30, 0x80, 0x50))
        c.disc(-5f, -92f, 1.5f, rustD); c.disc(6f, -86f, 1.4f, rustD)
        // melting candles
        val wax = rgb(0xE4, 0xD8, 0xB4)
        for ((i, cd) in CANDLES.withIndex()) {
            val x = cd[0]; val y = cd[1]; val h = cd[2]
            c.oval(x - 9f, y - 3f, x + 9f, y + 4f, shade(wax, 0.8f))
            c.box(x - 4f, y - h, x + 4f, y, wax); c.oval(x - 4f, y - h - 1.6f, x + 4f, y - h + 1.6f, shade(wax, 1.1f))
            c.line(x + 3f, y - h + 1f, x + 3f, y - h + 8f + (i % 3) * 3f, 2.2f, wax); c.line(x - 3f, y - h + 1f, x - 3f, y - h + 5f, 2f, wax)
            c.line(x, y - h, x, y - h - 3f, 0.9f, DARK)
        }
        // the tattered banner
        c.line(120f, -4f, 120f, -228f, 4f, rgb(0x4A, 0x36, 0x24)); c.line(98f, -218f, 142f, -218f, 3.5f, rgb(0x4A, 0x36, 0x24))
        c.poly(floatArrayOf(102f, -216f, 138f, -216f, 138f, -148f, 131f, -136f, 126f, -154f, 119f, -124f, 112f, -150f, 107f, -138f, 102f, -152f), rgb(0x6A, 0x14, 0x22))
        c.poly(floatArrayOf(102f, -216f, 112f, -216f, 112f, -150f, 107f, -138f, 102f, -152f), rgb(0x52, 0x0E, 0x1A))
        skull(c, 120f, -190f, 7f, rgb(0xB0, 0x9A, 0x58)); c.line(112f, -170f, 128f, -170f, 1.6f, rgb(0xB0, 0x9A, 0x58))
        c.line(114f, -148f, 113f, -138f, 1f, rgb(0x6A, 0x14, 0x22)); c.line(126f, -154f, 128f, -142f, 1f, rgb(0x6A, 0x14, 0x22))
        // cobwebs and bones at the foot
        c.line(-64f, -46f, -40f, -84f, 0.9f, rgb(255, 255, 255, 80)); c.line(-64f, -46f, -34f, -62f, 0.9f, rgb(255, 255, 255, 80)); c.line(-52f, -62f, -44f, -50f, 0.8f, rgb(255, 255, 255, 70))
        c.line(-30f, 8f, -14f, 12f, 3f, BONE); c.disc(-32f, 8f, 3f, BONE); c.disc(-12f, 12f, 3f, BONE); c.disc(36f, 10f, 5f, BONE); c.disc(34f, 9f, 1.2f, DARK); c.disc(38f, 9f, 1.2f, DARK)
    }
    private fun throneLive(c: ArtCanvas, t: Float) {
        if (crownTaken) {   // v7.80 the Lich King has taken his crown from the cushion
            c.box(-22f, -110f, 22f, -76f, rgb(0x22, 0x1E, 0x1C))
            c.line(-36f, -86f, 36f, -86f, 4.5f, shade(BONE, 0.78f)); c.line(-36f, -108f, 36f, -108f, 4.5f, shade(BONE, 0.78f))
            val velvet = rgb(0x5A, 0x16, 0x1E)
            slab(c, -42f, -72f, 42f, -48f, 16f, velvet)
            c.poly(floatArrayOf(-42f, -48f, -34f, -40f, -26f, -48f, -14f, -37f, -4f, -48f, 8f, -40f, 18f, -48f, 30f, -38f, 42f, -48f), shade(velvet, 0.75f))
            glow(c, 0f, -80f, 30f, rgb(150, 210, 255), 40, 3)
        }
        for ((i, cd) in CANDLES.withIndex()) {
            val f = flick(t, i); val x = cd[0] + sin(t * 3f + i) * 0.8f; val y = cd[1] - cd[2]
            glow(c, x, y - 8f, 26f, rgb(255, 180, 70), (70 * f).toInt(), 4)
            c.oval(x - 3.2f, y - 14f * f - 3f, x + 3.2f, y + 1f, rgb(255, 150, 40, 230))
            c.oval(x - 1.7f, y - 9f * f - 1f, x + 1.7f, y + 1f, rgb(255, 240, 150))
        }
        val e = 130 + (90 * sin(t * 1.6f)).toInt()
        glow(c, -8.4f, -211f, 9f, rgb(120, 255, 170), e / 2, 3); glow(c, 8.4f, -211f, 9f, rgb(120, 255, 170), e / 2, 3)
        c.disc(-8.4f, -211f, 2.6f, rgb(170, 255, 200, e)); c.disc(8.4f, -211f, 2.6f, rgb(170, 255, 200, e))
        val sw = sin(t * 1.3f) * 2.5f
        c.line(114f + sw, -146f, 113f + sw, -134f, 1.2f, rgb(0x6A, 0x14, 0x22, 220))
    }

    // ---- 3. the altar (circle) ---------------------------------------------------------------------------------------
    private fun altarStatic(c: ArtCanvas) {
        val st = rgb(0x4E, 0x4A, 0x58)
        c.oval(-40f, -9f, 44f, 11f, rgb(0, 0, 0, 80))
        slab(c, -30f, -12f, 30f, 0f, 8f, shade(st, 0.9f)); slab(c, -25f, -40f, 25f, -12f, 10f, st)
        joints(c, -25f, -40f, 25f, -12f, 14f, st, 33)
        slab(c, -30f, -47f, 30f, -40f, 10f, shade(st, 1.15f))
        skull(c, -10f, -58f, 8.5f)
        c.box(2f, -50f, 26f, -46f, rgb(0x10, 0x0A, 0x16))
        c.poly(floatArrayOf(3f, -49f, 14f, -52f, 14f, -61f, 3f, -58f), rgb(0x1E, 0x14, 0x28)); c.poly(floatArrayOf(14f, -52f, 25f, -49f, 25f, -58f, 14f, -61f), rgb(0x24, 0x18, 0x30))
        c.line(14f, -52f, 14f, -61f, 1f, rgb(0x08, 0x05, 0x0C))
    }
    private fun altarLive(c: ArtCanvas, t: Float) {
        val p = 0.5f + 0.5f * sin(t * 1.3f)
        glow(c, 14f, -62f, 26f, rgb(170, 90, 255), (50 + 40 * p).toInt(), 4)
        val a = (150 + 90 * p).toInt()
        for (k in 0..2) { c.line(5f, -52f - k * 2.6f, 12f, -54f - k * 2.6f, 1.1f, rgb(200, 140, 255, a)); c.line(16f, -54f - k * 2.6f, 23f, -52f - k * 2.6f, 1.1f, rgb(200, 140, 255, a)) }
        c.disc(-12f, -59f, 1.6f, rgb(190, 110, 255, a)); c.disc(-8f, -59f, 1.6f, rgb(190, 110, 255, a))
        for (k in 0..2) c.line(-14f + k * 14f, -34f, -14f + k * 14f, -18f, 1.4f, rgb(190, 110, 255, (90 + 100 * p).toInt()))
    }

    // ---- 4. the haunted bell tower -----------------------------------------------------------------------------------
    private val TOP_X = floatArrayOf(-50f, -44f, -36f, -30f, -22f, -14f, -6f, 2f, 10f, 20f, 30f, 38f, 44f, 50f)
    private val TOP_Y = floatArrayOf(-246f, -252f, -240f, -258f, -250f, -236f, -252f, -260f, -244f, -232f, -240f, -224f, -230f, -214f)
    private fun towerStatic(c: ArtCanvas) {
        val st = rgb(0x6E, 0x6C, 0x66); val dark = shade(st, 0.62f)
        c.oval(-74f, -12f, 88f, 22f, rgb(0, 0, 0, 80))
        c.box(-60f, -24f, 60f, 0f, shade(st, 0.82f)); joints(c, -60f, -24f, 60f, 0f, 12f, shade(st, 0.82f), 41)
        val n = TOP_X.size
        val shaft = FloatArray((n + 2) * 2)
        shaft[0] = -50f; shaft[1] = -22f
        for (i in 0 until n) { shaft[2 + i * 2] = TOP_X[i]; shaft[3 + i * 2] = TOP_Y[i] }
        shaft[2 + n * 2] = 50f; shaft[3 + n * 2] = -22f
        c.poly(shaft, st)
        c.poly(floatArrayOf(-50f, -22f, -50f, -246f, -40f, -250f, -40f, -22f), shade(st, 1.14f))
        c.poly(floatArrayOf(40f, -22f, 40f, -228f, 50f, -214f, 50f, -22f), shade(st, 0.72f))
        joints(c, -50f, -222f, 50f, -22f, 20f, st, 42)
        // the broken crown of the tower: lighter cap on every merlon
        for (i in 0 until n - 1) c.poly(floatArrayOf(TOP_X[i], TOP_Y[i], TOP_X[i + 1], TOP_Y[i + 1], TOP_X[i + 1], TOP_Y[i + 1] - 7f, TOP_X[i], TOP_Y[i] - 7f), shade(st, 1.3f))
        // the doorway, boarded up
        c.box(-14f, -56f, 14f, -22f, rgb(0x14, 0x10, 0x12)); c.oval(-14f, -70f, 14f, -42f, rgb(0x14, 0x10, 0x12))
        c.line(-16f, -50f, 16f, -38f, 4f, rgb(0x4A, 0x36, 0x24)); c.line(-16f, -36f, 16f, -52f, 4f, rgb(0x3E, 0x2C, 0x1E))
        // slits
        c.box(-3f, -122f, 3f, -100f, rgb(0x10, 0x0E, 0x12)); c.box(-3f, -88f, 3f, -70f, rgb(0x10, 0x0E, 0x12))
        // the open belfry arch
        c.box(-31f, -190f, 31f, -128f, shade(st, 1.2f)); c.oval(-31f, -222f, 31f, -158f, shade(st, 1.2f))
        c.box(-26f, -190f, 26f, -128f, rgb(0x12, 0x10, 0x18)); c.oval(-26f, -216f, 26f, -164f, rgb(0x12, 0x10, 0x18))
        for (k in 0..6) c.line(-31f + k * 10.3f, -218f + abs(k - 3) * 6f, -29f + k * 10f, -206f + abs(k - 3) * 7f, 1f, dark)
        c.line(-27f, -198f, 27f, -198f, 5f, rgb(0x4A, 0x36, 0x24))
        // the cracked bronze bell and its rope
        val bz = rgb(0xB0, 0x78, 0x2E)
        c.poly(floatArrayOf(-5f, -196f, 5f, -196f, 8f, -184f, 14f, -170f, 19f, -154f, -19f, -154f, -14f, -170f, -8f, -184f), bz)
        c.poly(floatArrayOf(-5f, -196f, -8f, -184f, -14f, -170f, -19f, -154f, -9f, -154f, -7f, -172f, -3f, -190f), rgb(0xD8, 0xA0, 0x48))
        c.box(-20f, -155f, 20f, -150f, rgb(0x7E, 0x52, 0x1E)); c.disc(0f, -147f, 3.2f, rgb(0x5A, 0x3A, 0x18))
        c.line(2f, -190f, -1f, -176f, 1.5f, rgb(0x2A, 0x1A, 0x08)); c.line(-1f, -176f, 4f, -166f, 1.5f, rgb(0x2A, 0x1A, 0x08)); c.line(4f, -166f, 0f, -156f, 1.5f, rgb(0x2A, 0x1A, 0x08))
        c.line(12f, -151f, 13f, -132f, 2.2f, rgb(0x9A, 0x84, 0x58)); c.line(13f, -132f, 11f, -110f, 2f, rgb(0x9A, 0x84, 0x58)); c.disc(13f, -132f, 2.6f, rgb(0x7E, 0x6A, 0x44))
        c.line(11f, -110f, 9f, -100f, 1f, rgb(0x9A, 0x84, 0x58)); c.line(11f, -110f, 13f, -101f, 1f, rgb(0x9A, 0x84, 0x58))
        // moss, ivy, cracks
        c.oval(-52f, -100f, -30f, -78f, rgb(0x3C, 0x62, 0x34, 200)); c.oval(-60f, -26f, -20f, -4f, rgb(0x3C, 0x62, 0x34, 210)); c.oval(30f, -170f, 50f, -150f, rgb(0x3C, 0x62, 0x34, 190))
        var ix = 44f; var iy = 0f
        for (k in 0..14) { val nx = 44f + sin(k * 1.3f) * 5f; val ny = -k * 10f; c.line(ix, iy, nx, ny, 2.1f, rgb(0x2C, 0x52, 0x2A)); if (k % 2 == 0) c.disc(nx + (if (k % 4 == 0) 4f else -4f), ny, 3.2f, rgb(0x3C, 0x74, 0x34)); ix = nx; iy = ny }
        for (k in 0..3) { c.line(-28f + k * 6f, -194f, -28f + k * 6f, -178f - k * 3f, 1.6f, rgb(0x2C, 0x52, 0x2A)); c.disc(-28f + k * 6f, -178f - k * 3f, 2.6f, rgb(0x3C, 0x74, 0x34)) }
        c.line(-40f, -60f, -34f, -42f, 1.4f, dark); c.line(-34f, -42f, -38f, -26f, 1.4f, dark); c.line(32f, -140f, 38f, -118f, 1.4f, dark)
        c.box(30f, -100f, 44f, -86f, dark)
        // fallen stones at the base
        slab(c, 44f, -14f, 72f, 0f, 8f, shade(st, 0.9f)); c.line(48f, -7f, 66f, -7f, 1f, dark)
        c.poly(floatArrayOf(-78f, 2f, -66f, -10f, -54f, -2f, -58f, 8f, -74f, 10f), shade(st, 0.95f)); c.poly(floatArrayOf(-40f, 8f, -30f, 2f, -20f, 8f, -26f, 14f), shade(st, 0.8f))
        c.poly(floatArrayOf(20f, 12f, 30f, 6f, 40f, 12f, 32f, 17f), shade(st, 0.85f)); c.disc(80f, 6f, 5f, shade(st, 0.8f)); c.disc(-86f, 8f, 4f, shade(st, 0.8f)); c.disc(60f, 14f, 3f, shade(st, 0.9f))
    }
    private fun towerLive(c: ArtCanvas, t: Float) {
        val g = 0.6f + 0.4f * sin(t * 1.1f)
        glow(c, 0f, -176f, 46f, rgb(120, 255, 170), (38 * g).toInt(), 4)
        glow(c, 0f, -112f, 30f, rgb(120, 255, 170), (14 * g).toInt(), 2)
        c.disc(0f, -150f, 3f, rgb(0x1E, 0x14, 0x08))
        if (bellSwing > 0f) {   // v7.80 the bell toll: cover the still bell and swing it about its beam
            val bz = rgb(0xB0, 0x78, 0x2E)
            c.box(-25f, -195f, 25f, -142f, rgb(0x12, 0x10, 0x18))
            val ang = sin(t * 10f) * 0.55f * bellSwing.coerceIn(0f, 1f)
            val ca = cos(ang); val sa = sin(ang)
            fun rot(p: FloatArray): FloatArray { val q = p.copyOf(); var i = 0; while (i < q.size) { val x = p[i]; val y = p[i + 1] + 196f; q[i] = x * ca - y * sa; q[i + 1] = x * sa + y * ca - 196f; i += 2 }; return q }
            c.poly(rot(floatArrayOf(-5f, -196f, 5f, -196f, 8f, -184f, 14f, -170f, 19f, -154f, -19f, -154f, -14f, -170f, -8f, -184f)), bz)
            c.poly(rot(floatArrayOf(-5f, -196f, -8f, -184f, -14f, -170f, -19f, -154f, -9f, -154f, -7f, -172f, -3f, -190f)), rgb(0xD8, 0xA0, 0x48))
            c.poly(rot(floatArrayOf(-20f, -155f, 20f, -155f, 20f, -150f, -20f, -150f)), rgb(0x7E, 0x52, 0x1E))
            val cl = rot(floatArrayOf(sin(t * 10f - 0.6f) * 6f, -147f)); c.disc(cl[0], cl[1], 3.2f, rgb(0x5A, 0x3A, 0x18))
            for (i in 0..2) { val s = ((t * 2f + i / 3f) % 1f); c.ring(0f, -170f, 30f + s * 120f, 2.5f, rgb(255, 220, 130, (200 * (1f - s) * bellSwing).toInt())) }
        }
        // bats circle the broken top
        for (i in 0 until 4) {
            val a = t * (1.0f + 0.17f * i) + i * 1.57f
            val x = cos(a) * (66f + 8f * i); val y = -262f - 6f * i + sin(a) * 22f
            val fl = sin(t * 15f + i * 2f) * 6f
            val s = if (sin(a) > 0) 1f else 0.85f
            val col = rgb(0x18, 0x12, 0x1E)
            c.poly(floatArrayOf(x, y, x - 11f * s, y - 4f - fl, x - 6f * s, y + 3f), col)
            c.poly(floatArrayOf(x, y, x + 11f * s, y - 4f + fl, x + 6f * s, y + 3f), col)
            c.disc(x, y, 2.6f, col)
        }
    }

    // ---- 5. the dragon skeleton -------------------------------------------------------------------------------------------
    private val DIRT = rgb(0x4A, 0x3A, 0x28)
    private fun arc(c: ArtCanvas, cx: Float, base: Float, rx: Float, h: Float, w: Float, col: Int) {
        var px = cx - rx; var py = base
        for (k in 1..10) {
            val a = PI.toFloat() * k / 10f
            val x = cx - cos(a) * rx; val y = base - sin(a) * h
            c.line(px, py, x, y, w, col); px = x; py = y
        }
    }
    private fun dragonStatic(c: ArtCanvas) {
        val bone = rgb(0xD8, 0xD0, 0xBA)
        c.oval(-124f, -34f, 176f, 22f, rgb(0, 0, 0, 80))
        c.oval(-118f, -30f, 170f, 16f, DIRT); c.oval(-100f, -32f, 150f, 6f, shade(DIRT, 1.2f))
        // the ribcage
        c.oval(14f, -118f, 150f, -10f, rgb(0x1C, 0x18, 0x14, 230))
        for (i in 0..4) {
            val x = 36f + i * 26f; val h = 124f - abs(i - 2) * 16f
            arc(c, x, -12f, 20f, h, 9f, shade(bone, 0.62f)); arc(c, x - 2f, -12f, 20f, h, 6f, if (i % 2 == 0) bone else shade(bone, 0.92f))
            c.disc(x, -12f, 6f, shade(bone, 0.8f))
        }
        c.line(24f, -14f, 150f, -14f, 6f, shade(bone, 0.7f))
        for (i in 0..5) c.disc(26f + i * 24f, -17f, 4.6f, bone)
        // the horned skull
        c.poly(floatArrayOf(-8f, -84f, 12f, -116f, 38f, -134f, 66f, -138f, 44f, -122f, 22f, -102f, 8f, -80f), shade(bone, 0.82f))
        c.poly(floatArrayOf(-28f, -84f, -10f, -122f, 18f, -148f, 52f, -158f, 28f, -136f, 4f, -108f, -6f, -80f), bone)
        c.line(-14f, -108f, 36f, -150f, 1.2f, shade(bone, 0.6f))
        c.oval(-42f, -88f, 38f, -26f, bone)
        c.poly(floatArrayOf(-34f, -62f, -70f, -52f, -98f, -42f, -102f, -26f, -60f, -22f, -34f, -34f), bone)
        c.poly(floatArrayOf(-98f, -28f, -56f, -22f, -52f, -10f, -92f, -12f), shade(bone, 0.8f))
        for (k in 0..4) c.poly(floatArrayOf(-92f + k * 11f, -24f, -87f + k * 11f, -24f, -90f + k * 11f, -14f), rgb(0xF4, 0xF0, 0xE4))
        c.oval(-26f, -74f, -4f, -48f, rgb(0x0E, 0x0A, 0x0A)); c.disc(-96f, -42f, 3.4f, rgb(0x0E, 0x0A, 0x0A))
        c.line(-34f, -76f, -6f, -84f, 3f, shade(bone, 0.65f)); c.line(0f, -80f, 6f, -50f, 1.2f, shade(bone, 0.55f)); c.line(6f, -50f, 0f, -36f, 1.2f, shade(bone, 0.55f))
        c.oval(-30f, -92f, 0f, -80f, rgb(0x3C, 0x62, 0x34, 200))
        c.oval(-130f, -14f, -20f, 18f, DIRT); c.oval(-120f, -12f, -40f, 8f, shade(DIRT, 1.15f))
        c.oval(110f, -18f, 168f, 12f, DIRT)
        for (k in 0..4) c.line(-110f + k * 12f, 14f, -112f + k * 12f, 6f, 1.6f, rgb(0x3C, 0x62, 0x34))
    }
    private fun dragonLive(c: ArtCanvas, t: Float) {
        val p = 0.5f + 0.5f * sin(t * 1.7f)
        glow(c, -15f, -61f, 18f, rgb(255, 90, 40), (60 + 50 * p).toInt(), 3)
        c.disc(-15f, -61f, 3f, rgb(255, 170, 90, (200 + 50 * p).toInt()))
    }
    private val TAIL = floatArrayOf(150f, -8f, 190f, -2f, 224f, 14f, 236f, 40f, 222f, 66f, 192f, 84f, 154f, 92f, 120f, 90f, 96f, 80f)
    private fun tailGround(c: ArtCanvas) {
        val bone = rgb(0xD8, 0xD0, 0xBA)
        val m = TAIL.size / 2
        c.oval(130f, -14f, 250f, 100f, rgb(0, 0, 0, 36))
        for (i in 0 until m) {
            val x = TAIL[i * 2]; val y = TAIL[i * 2 + 1]
            val r = 10f - i * 0.8f
            if (i > 0) c.line(TAIL[i * 2 - 2], TAIL[i * 2 - 1], x, y, r * 0.8f, shade(bone, 0.7f))
            c.oval(x - r - 3f, y - 1f, x + r + 3f, y + r * 0.9f + 3f, rgb(0x3C, 0x2E, 0x20, 150))
            c.line(x, y - 2f, x - 1f, y - r - 5f + (i % 2) * 2f, 2.4f, bone)
            c.disc(x, y - 1f, r, if (i % 3 == 0) bone else shade(bone, 0.9f))
            if (i % 3 == 1) c.oval(x - r * 0.7f, y - r * 0.4f, x + r * 0.7f, y + r * 0.7f, rgb(0x4A, 0x3A, 0x28, 160))
        }
        c.oval(96f - 6f, 84f - 2f, 104f, 90f, DIRT)
    }

    // ---- 6. the cursed soul fountain ----------------------------------------------------------------------------------
    private fun cyl(c: ArtCanvas, cx: Float, yb: Float, rx: Float, ry: Float, h: Float, body: Int, top: Int) {
        c.oval(cx - rx, yb - ry, cx + rx, yb + ry, shade(body, 0.7f))
        c.box(cx - rx, yb - h, cx + rx, yb, body)
        c.oval(cx - rx, yb - h - ry, cx + rx, yb - h + ry, top)
    }
    private fun fountainStatic(c: ArtCanvas) {
        val st = rgb(0x62, 0x62, 0x6C)
        c.oval(-100f, -16f, 100f, 28f, rgb(0, 0, 0, 80))
        cyl(c, 0f, -6f, 88f, 24f, 28f, st, shade(st, 1.18f))
        for (k in 0..8) c.line(-86f + k * 21.5f, -32f, -86f + k * 21.5f, -8f, 1.2f, shade(st, 0.6f))
        c.oval(-76f, -52f, 76f, -16f, rgb(0x14, 0x2E, 0x5A))
        c.box(-12f, -100f, 12f, -34f, shade(st, 0.95f)); c.box(-12f, -100f, -4f, -34f, shade(st, 1.2f))
        cyl(c, 0f, -90f, 52f, 15f, 14f, shade(st, 1.05f), shade(st, 1.25f))
        c.oval(-44f, -112f, 44f, -92f, rgb(0x16, 0x34, 0x66))
        c.box(-5f, -152f, 5f, -104f, shade(st, 0.95f))
        c.poly(floatArrayOf(-12f, -152f, 12f, -152f, 6f, -166f, -6f, -166f), shade(st, 1.1f))
        c.oval(-5f, -160f, 5f, -150f, shade(st, 1.2f))
        // carved faces on the basin and moss
        for (sx in listOf(-50f, 0f, 50f)) { c.disc(sx - 4f, -22f, 2.2f, DARK); c.disc(sx + 4f, -22f, 2.2f, DARK); c.line(sx - 4f, -14f, sx + 4f, -14f, 1.2f, DARK) }
        c.oval(-92f, -20f, -56f, -4f, rgb(0x3C, 0x62, 0x34, 200)); c.oval(60f, -26f, 90f, -10f, rgb(0x3C, 0x62, 0x34, 190))
        c.line(40f, -34f, 52f, -22f, 1.2f, shade(st, 0.5f)); c.poly(floatArrayOf(70f, -34f, 80f, -38f, 82f, -30f, 74f, -28f), shade(st, 0.8f))
        c.disc(100f, 6f, 5f, shade(st, 0.8f)); c.disc(-102f, 8f, 4f, shade(st, 0.75f))
    }
    private fun fountainLive(c: ArtCanvas, t: Float) {
        val p = 0.5f + 0.5f * sin(t * 1.5f)
        c.oval(-70f, -48f, 70f, -20f, rgb(90, 170, 255, (90 + 40 * p).toInt()))
        for (k in 0..3) { val s = ((t * 0.5f + k * 0.25f) % 1f); c.ring(0f, -34f, 20f + s * 48f, 1.6f, rgb(180, 220, 255, ((1f - s) * 150).toInt())) }
        c.oval(-40f, -110f, 40f, -94f, rgb(110, 190, 255, (110 + 40 * p).toInt()))
        glow(c, 0f, -160f, 20f, rgb(120, 200, 255), (90 + 60 * p).toInt(), 3); c.disc(0f, -160f, 4.5f, rgb(220, 240, 255))
        // spectral water falling from the upper bowl
        for (k in 0..6) {
            val ang = k * 0.9f; val x = cos(ang) * 40f
            val s = ((t * 1.3f + k * 0.37f) % 1f)
            c.line(x, -92f + s * 50f, x, -88f + s * 54f + 6f, 2.2f, rgb(160, 215, 255, (200 * (1f - s)).toInt()))
        }
        // ghostly wisps rising and fading
        for (i in 0 until 7) {
            val s = (t * 0.22f + i / 7f) % 1f
            val x = sin(s * 7f + i * 1.9f) * (16f + 4f * (i % 3)) + (i - 3) * 6f
            val y = -112f - s * 150f
            val a = (sin(s * PI.toFloat()) * 210f).toInt()
            glow(c, x, y, 10f - s * 3f, rgb(130, 200, 255), a / 3, 3)
            c.disc(x, y, 3.4f - s * 1.4f, rgb(225, 245, 255, a))
            c.line(x, y, x - sin(s * 7f + i * 1.9f) * 3f, y + 10f, 2f, rgb(150, 210, 255, a / 2))
        }
    }
    private fun fountainGround(c: ArtCanvas, t: Float) {
        val p = 0.5f + 0.5f * sin(t * 1.5f)
        glow(c, 0f, 0f, 150f, rgb(70, 150, 255), (56 + 24 * p).toInt(), 6)
        c.ring(0f, 0f, 118f, 3f, rgb(130, 190, 255, (50 + 40 * p).toInt()))
        for (k in 0..7) { val a = k * PI.toFloat() / 4f + t * 0.1f; c.disc(cos(a) * 118f, sin(a) * 118f, 2.6f, rgb(170, 215, 255, (110 + 80 * p).toInt())) }
    }

    // ---- 7. the witch's hut and her cauldron ----------------------------------------------------------------------------
    private fun hutStatic(c: ArtCanvas) {
        val wood = rgb(0x6E, 0x4E, 0x32)
        c.oval(-86f, -14f, 92f, 24f, rgb(0, 0, 0, 80))
        c.box(-56f, -18f, 56f, 0f, rgb(0x55, 0x53, 0x4D)); joints(c, -56f, -18f, 56f, 0f, 9f, rgb(0x55, 0x53, 0x4D), 61)
        c.poly(floatArrayOf(-52f, -18f, -50f, -110f, 54f, -106f, 52f, -18f), wood)
        c.poly(floatArrayOf(54f, -106f, 70f, -120f, 70f, -30f, 52f, -18f), shade(wood, 0.64f))
        for (k in 0..7) c.line(-44f + k * 13f, -18f, -43f + k * 13f, -108f, 1.2f, shade(wood, 0.62f))
        c.poly(floatArrayOf(-50f, -60f, -30f, -64f, -28f, -48f, -48f, -46f), rgb(0x84, 0x62, 0x3E)); c.poly(floatArrayOf(10f, -40f, 30f, -38f, 28f, -24f, 8f, -26f), rgb(0x5A, 0x40, 0x28))
        c.box(-30f, -78f, -6f, -18f, rgb(0x34, 0x22, 0x14)); c.oval(-30f, -90f, -6f, -66f, rgb(0x34, 0x22, 0x14)); c.line(-26f, -76f, -26f, -18f, 1f, rgb(0x20, 0x14, 0x0A)); c.disc(-10f, -48f, 2f, rgb(0xB0, 0x90, 0x40))
        c.box(18f, -94f, 44f, -66f, rgb(0x2A, 0x1C, 0x10)); c.box(21f, -91f, 41f, -69f, rgb(0x18, 0x14, 0x0C)); c.line(31f, -91f, 31f, -69f, 1.6f, rgb(0x2A, 0x1C, 0x10)); c.line(21f, -80f, 41f, -80f, 1.6f, rgb(0x2A, 0x1C, 0x10))
        // the pointed, patched roof
        c.oval(-80f, -118f, 84f, -92f, rgb(0x24, 0x18, 0x2E))
        val roof = floatArrayOf(-74f, -104f, -42f, -150f, -14f, -196f, 8f, -222f, 26f, -236f, 32f, -228f, 22f, -206f, 40f, -170f, 62f, -130f, 80f, -102f)
        c.poly(roof, rgb(0x3E, 0x2B, 0x4F))
        c.poly(floatArrayOf(-74f, -104f, -42f, -150f, -14f, -196f, 8f, -222f, 0f, -150f, -10f, -104f), rgb(0x4C, 0x36, 0x5E))
        for (k in 0..4) c.line(-66f + k * 10f, -108f + k * 2f, 14f + k * 12f, -108f, 1.2f, rgb(0x2A, 0x1C, 0x38))
        for (k in 0..3) c.line(-52f + k * 12f, -132f + k * 4f, 8f + k * 12f, -132f + k * 4f, 1.2f, rgb(0x2A, 0x1C, 0x38))
        c.poly(floatArrayOf(-30f, -146f, -10f, -150f, -8f, -130f, -28f, -126f), rgb(0x2C, 0x5A, 0x44)); c.poly(floatArrayOf(20f, -150f, 38f, -146f, 40f, -128f, 24f, -130f), rgb(0x6B, 0x4E, 0x7A)); c.poly(floatArrayOf(-4f, -190f, 10f, -196f, 14f, -178f, -2f, -176f), rgb(0x84, 0x44, 0x44))
        c.line(-28f, -138f, -10f, -140f, 1f, rgb(0xB0, 0xA0, 0x80)); c.line(24f, -140f, 38f, -138f, 1f, rgb(0xB0, 0xA0, 0x80))
        c.box(40f, -166f, 56f, -118f, rgb(0x5A, 0x58, 0x52)); c.box(38f, -170f, 58f, -164f, rgb(0x6A, 0x68, 0x62))
        // hanging herbs
        for (k in 0..6) {
            val x = -44f + k * 15f
            c.line(x, -100f, x, -90f, 1.3f, rgb(0x3A, 0x2A, 0x1A))
            val g = when (k % 3) { 0 -> rgb(0x4C, 0x7A, 0x3C); 1 -> rgb(0x7A, 0x84, 0x3A); else -> rgb(0x86, 0x56, 0x3C) }
            c.oval(x - 4.5f, -91f, x + 4.5f, -68f - (k % 2) * 6f, g)
            c.line(x, -90f, x - 2f, -72f, 1f, shade(g, 0.6f))
        }
        // the potion shelves
        for (sx in listOf(66f, 106f)) c.line(sx, -4f, sx, -100f, 3f, rgb(0x4A, 0x36, 0x24))
        for (sy in listOf(-30f, -62f, -94f)) { c.box(62f, sy, 110f, sy + 4f, rgb(0x5A, 0x40, 0x28)); c.box(62f, sy + 4f, 110f, sy + 6f, rgb(0x34, 0x22, 0x14)) }
        c.line(-62f, -2f, -48f, -104f, 3f, rgb(0x6A, 0x4C, 0x2A)); c.poly(floatArrayOf(-64f, -2f, -70f, 14f, -50f, 14f, -56f, -2f), rgb(0xB8, 0x9A, 0x4A))
        c.disc(-96f, 0f, 3f, rgb(0x6A, 0x68, 0x62)); c.disc(-88f, 6f, 2f, rgb(0x6A, 0x68, 0x62))
    }
    private val POTION = arrayOf(rgb(120, 255, 90), rgb(190, 90, 255), rgb(255, 80, 90), rgb(80, 170, 255), rgb(255, 200, 70), rgb(80, 255, 200))
    private fun hutLive(c: ArtCanvas, t: Float) {
        // the lit window and the chimney smoke
        val f = flick(t, 3)
        c.box(21f, -91f, 41f, -69f, rgb(0xB8, 0xE0, 0x60, (110 + 90 * f).toInt()))
        c.line(31f, -91f, 31f, -69f, 1.6f, rgb(0x2A, 0x1C, 0x10)); c.line(21f, -80f, 41f, -80f, 1.6f, rgb(0x2A, 0x1C, 0x10))
        for (k in 0..2) { val s = (t * 0.3f + k / 3f) % 1f; c.disc(48f + sin(s * 6f + k) * 6f, -172f - s * 54f, 5f + s * 7f, rgb(190, 190, 200, ((1f - s) * 80).toInt())) }
        // glowing potion bottles
        var i = 0
        for (sy in listOf(-30f, -62f, -94f)) for (k in 0..2) {
            val x = 72f + k * 16f; val col = POTION[(i + k) % POTION.size]; val gl = 0.65f + 0.35f * sin(t * 2.2f + i * 1.7f + k)
            glow(c, x, sy - 8f, 12f, col, (70 * gl).toInt(), 3)
            c.oval(x - 4.5f, sy - 12f, x + 4.5f, sy, al(col, (170 + 70 * gl).toInt()))
            c.box(x - 1.6f, sy - 17f, x + 1.6f, sy - 11f, rgb(0xB8, 0xB0, 0xA0)); c.box(x - 2.2f, sy - 19f, x + 2.2f, sy - 17f, rgb(0x8A, 0x5A, 0x30))
            c.disc(x - 1.5f, sy - 8f, 1.2f, rgb(255, 255, 255, 140))
            i++
        }
    }
    private fun cauldronStatic(c: ArtCanvas) {
        c.oval(-36f, -6f, 40f, 12f, rgb(0, 0, 0, 80))
        for (sx in listOf(-20f, 0f, 20f)) c.line(sx, -6f, sx + sx * 0.12f, 6f, 3f, rgb(0x14, 0x14, 0x16))
        c.line(-18f, 4f, 16f, 8f, 4.5f, rgb(0x4A, 0x36, 0x24)); c.line(-16f, 8f, 18f, 3f, 4.5f, rgb(0x3E, 0x2C, 0x1E))
        c.oval(-28f, -42f, 28f, -2f, rgb(0x1C, 0x1C, 0x20)); c.oval(-22f, -36f, 6f, -12f, rgb(0x34, 0x34, 0x3A))
        c.oval(-27f, -52f, 27f, -34f, rgb(0x2A, 0x2A, 0x30)); c.oval(-23f, -50f, 23f, -37f, rgb(0x1A, 0x1A, 0x1E))
    }
    private fun cauldronLive(c: ArtCanvas, t: Float) {
        for (k in 0..2) { val x = -8f + k * 8f; val f = flick(t, k + 9); c.oval(x - 5f, -10f - 12f * f, x + 5f, 4f, rgb(255, 140, 30, 200)); c.oval(x - 2.5f, -6f - 7f * f, x + 2.5f, 3f, rgb(255, 230, 120)) }
        glow(c, 0f, -43f, 46f, rgb(100, 255, 90), 46, 4)
        c.oval(-21f, -49f, 21f, -38f, rgb(110, 240, 80, 235)); c.oval(-14f, -47f, 8f, -41f, rgb(190, 255, 150, 160))
        for (k in 0..3) {
            val s = (t * 0.8f + k * 0.26f) % 1f
            val x = -12f + k * 8f + sin(k * 3f) * 3f; val r = 2f + 3f * s
            c.ring(x, -44f - 6f * s, r, 1.4f, rgb(200, 255, 170, (230 * (1f - s * s)).toInt()))
        }
        for (k in 0..4) { val s = (t * 0.35f + k * 0.2f) % 1f; c.oval(-8f + sin(s * 5f + k) * 12f - 6f * s, -56f - s * 50f, 8f + sin(s * 5f + k) * 12f + 6f * s, -48f - s * 50f + 8f * s, rgb(190, 255, 190, ((1f - s) * 90).toInt())) }
    }

    // ---- 8. the vortex portal ------------------------------------------------------------------------------------------
    private fun stoneStatic(c: ArtCanvas, v: Int) {
        val st = rgb(0x66, 0x66, 0x72)
        val h = if (v == 0 || v == 3) 112f else 96f + (v % 3) * 4f
        val w = if (v == 0 || v == 3) 20f else 17f
        c.oval(-w - 12f, -8f, w + 16f, 12f, rgb(0, 0, 0, 80))
        c.poly(floatArrayOf(-w, 0f, -w - 2f, -h * 0.7f, -w * 0.5f, -h, w * 0.4f, -h + 8f - (v % 2) * 6f, w + 2f, -h * 0.76f, w, 0f), st)
        c.poly(floatArrayOf(-w, 0f, -w - 2f, -h * 0.7f, -w * 0.5f, -h, -w * 0.1f, -h * 0.5f, -w * 0.3f, 0f), shade(st, 1.2f))
        c.poly(floatArrayOf(w, 0f, w + 2f, -h * 0.76f, w * 0.4f, -h + 8f, w * 0.1f, -h * 0.5f, w * 0.4f, 0f), shade(st, 0.7f))
        c.oval(-w - 2f, -12f, w - 2f, 2f, rgb(0x3C, 0x62, 0x34, 200))
        c.line(-w * 0.2f, -h * 0.9f, w * 0.3f, -h * 0.5f, 1.2f, shade(st, 0.5f))
    }
    private fun runeGlyph(c: ArtCanvas, x: Float, y: Float, k: Int, s: Float, col: Int) {
        when (k % 4) {
            0 -> { c.line(x, y - s, x, y + s, 2f, col); c.line(x, y - s * 0.2f, x + s * 0.8f, y - s, 2f, col) }
            1 -> { c.line(x - s * 0.7f, y - s, x + s * 0.7f, y + s, 2f, col); c.line(x + s * 0.7f, y - s, x - s * 0.7f, y + s, 2f, col) }
            2 -> { c.line(x - s * 0.7f, y, x, y - s, 2f, col); c.line(x, y - s, x + s * 0.7f, y, 2f, col); c.line(x, y - s, x, y + s, 2f, col) }
            else -> { c.line(x - s * 0.7f, y - s, x - s * 0.7f, y + s, 2f, col); c.line(x - s * 0.7f, y, x + s * 0.7f, y - s * 0.4f, 2f, col); c.line(x + s * 0.7f, y - s * 0.4f, x + s * 0.7f, y + s, 2f, col) }
        }
    }
    private fun stoneLive(c: ArtCanvas, v: Int, t: Float) {
        val p = 0.5f + 0.5f * sin(t * 1.6f + v * 1.1f)
        val col = if (v % 2 == 0) rgb(190, 120, 255, (140 + 100 * p).toInt()) else rgb(110, 180, 255, (140 + 100 * p).toInt())
        glow(c, 0f, -62f, 20f, col, (30 + 24 * p).toInt(), 3)
        runeGlyph(c, 0f, -78f, v, 7f, col); runeGlyph(c, 0f, -50f, v + 1, 7f, col); runeGlyph(c, 0f, -26f, v + 2, 6f, col)
    }
    private fun portalGround(c: ArtCanvas, t: Float) {
        val p = 0.5f + 0.5f * sin(t * 1.4f)
        val pb = portalBoost.coerceIn(0f, 1f)
        glow(c, 0f, 0f, 130f + 60f * pb, rgb(130, 90, 255), (60 + 30 * p + 90 * pb).toInt(), 6)
        c.disc(0f, 0f, 100f, rgb(14, 8, 40, 235)); c.disc(0f, 0f, 88f, rgb(24, 12, 64, 235))
        for (arm in 0..3) {
            val col = if (arm % 2 == 0) rgb(170, 90, 255) else rgb(70, 150, 255)
            var px = 0f; var py = 0f
            for (k in 1..14) {
                val r = 4f + k * 6.4f; val a = arm * PI.toFloat() / 2f + t * (1.5f + 4.5f * pb) + r * 0.05f
                val x = cos(a) * r; val y = sin(a) * r
                if (k > 1) c.line(px, py, x, y, 8f - k * 0.45f, al(col, 210 - k * 6))
                px = x; py = y
            }
        }
        glow(c, 0f, 0f, 30f + 30f * pb, rgb(220, 200, 255), 160, 4); c.disc(0f, 0f, 7f + 6f * pb, rgb(255, 250, 255))
        c.ring(0f, 0f, 104f, 4f, rgb(190, 130, 255, (150 + 90 * p).toInt())); c.ring(0f, 0f, 112f, 1.6f, rgb(120, 190, 255, (120 + 80 * p).toInt()))
        for (k in 0..7) { val a = k * PI.toFloat() / 4f - t * 0.25f; runeGlyph(c, cos(a) * 94f, sin(a) * 94f, k, 5f, rgb(220, 190, 255, (120 + 120 * sin(t * 2f + k * 0.8f) * sin(t * 2f + k * 0.8f)).toInt())) }
    }

    // ---- the ritual circle (flat, fully walkable) ----------------------------------------------------------------------
    /** v7.79: 0..1, how hard the circle blazes while the Necromancer stands in it (set by the game each frame). */
    var circleBoost = 0f
    /** v7.80 (set by the game each frame): set pieces hidden while their boss is up (the statue / skeleton came alive). */
    val hiddenItems = BooleanArray(16)
    var hideTail = false
    /** v7.80: the Lich King is up and wears the crown (the throne's cushion is empty). */
    var crownTaken = false
    /** v7.80: 0..1, the Bat Queen's bell toll (the bell swings). */
    var bellSwing = 0f
    /** v7.80: 0..1, the Void Horror is up (the portal spins faster and glows). */
    var portalBoost = 0f
    /** What is left on the spot while the statue / skeleton walks: a broken plinth or a scatter of bone dust. */
    fun drawEmpty(c: ArtCanvas, id: Int, t: Float) {
        val st = rgb(0x5A, 0x58, 0x5E)
        if (id == Showpieces.DRAGON) {
            c.oval(-120f, -20f, 120f, 30f, rgb(0x20, 0x30, 0x20, 120))
            for (k in 0..9) { val x = -100f + rnd(k, 7) * 200f; val y = -14f + rnd(k, 9) * 36f; c.line(x, y, x + 14f, y + 4f, 3f, rgb(0xC8, 0xC0, 0xA8)) }
            glow(c, 0f, 0f, 60f, rgb(110, 255, 100), (30 + 20 * sin(t * 2f)).toInt(), 3)
            return
        }
        c.oval(-40f, -10f, 44f, 14f, rgb(0, 0, 0, 80))
        slab(c, -28f, -16f, 28f, 0f, 10f, st)
        c.line(-10f, -16f, -4f, -6f, 1.4f, shade(st, 0.5f)); c.line(-4f, -6f, 6f, -2f, 1.4f, shade(st, 0.5f))
        for (k in 0..5) { val x = -36f + rnd(k, 3) * 72f; val y = -2f + rnd(k, 5) * 14f; c.disc(x, y, 3f + rnd(k, 8) * 3f, shade(st, 0.8f + rnd(k, 1) * 0.4f)) }
        glow(c, 0f, -8f, 40f, rgb(110, 255, 150), (24 + 16 * sin(t * 2.4f)).toInt(), 3)
    }
    private fun circleGround(c: ArtCanvas, t: Float) {
        val p = 0.5f + 0.5f * sin(t * 1.3f)
        val bo = circleBoost.coerceIn(0f, 1f)
        glow(c, 0f, 0f, 200f + 40f * bo, rgb(150, 70, 230), (46 + 30 * p + 90 * bo).toInt(), 6)
        c.disc(0f, 0f, 176f, rgb(22, 8, 36, 90))
        val pa = (150 + 90 * p + 15 * bo).toInt().coerceAtMost(255)
        if (bo > 0f) {
            c.ring(0f, 0f, 170f, 14f, rgb(200, 120, 255, (110 * bo).toInt())); c.ring(0f, 0f, 124f, 10f, rgb(200, 120, 255, (90 * bo).toInt()))
            for (k in 0..11) { val a = k * PI.toFloat() / 6f + t * 0.6f; glow(c, cos(a) * 142f, sin(a) * 142f, 16f, rgb(220, 160, 255), (150 * bo).toInt(), 3) }
        }
        c.ring(0f, 0f, 170f, 5f, rgb(170, 90, 255, pa)); c.ring(0f, 0f, 160f, 2f, rgb(210, 150, 255, pa - 40)); c.ring(0f, 0f, 124f, 3f, rgb(170, 90, 255, pa)); c.ring(0f, 0f, 117f, 1.4f, rgb(210, 150, 255, pa - 40))
        for (k in 0..4) {
            val a1 = -PI.toFloat() / 2f + k * 2f * PI.toFloat() / 5f; val a2 = a1 + 4f * PI.toFloat() / 5f
            c.line(cos(a1) * 117f, sin(a1) * 117f, cos(a2) * 117f, sin(a2) * 117f, 3f, rgb(190, 110, 255, pa))
        }
        c.ring(0f, 0f, 44f, 2.4f, rgb(210, 150, 255, pa)); c.disc(0f, 0f, 5f + 2f * p, rgb(235, 190, 255, 230))
        for (k in 0..11) { val a = k * PI.toFloat() / 6f; runeGlyph(c, cos(a) * 142f, sin(a) * 142f, k, 6f, rgb(215, 160, 255, pa - 20)) }
        for (k in 0..4) { val a = -PI.toFloat() / 2f + k * 2f * PI.toFloat() / 5f; c.disc(cos(a) * 117f, sin(a) * 117f, 4f, rgb(240, 200, 255, pa)) }
        // black candles with flickering flames
        for (i in 0 until 6) {
            val a = i * PI.toFloat() / 3f + 0.5f; val x = cos(a) * 192f; val y = sin(a) * 178f + 6f
            val f = flick(t, i)
            c.oval(x - 8f, y - 3f, x + 8f, y + 4f, rgb(10, 6, 14, 150))
            c.box(x - 4f, y - 18f, x + 4f, y, rgb(18, 14, 24)); c.box(x - 4f, y - 18f, x - 1.6f, y, rgb(46, 38, 60)); c.oval(x - 4f, y - 20f, x + 4f, y - 16f, rgb(60, 50, 78))
            glow(c, x, y - 26f, 28f, rgb(190, 110, 255), (70 * f).toInt(), 4)
            c.oval(x - 3.2f, y - 36f * 0.0f - 16f - 14f * f, x + 3.2f, y - 18f, rgb(190, 120, 255, 235)); c.oval(x - 1.6f, y - 14f - 8f * f, x + 1.6f, y - 18f, rgb(245, 225, 255))
        }
        // sparks and wisps drifting up
        for (i in 0 until 10) {
            val s = (t * 0.3f + i * 0.1f) % 1f
            val ang = i * 2.4f; val rr = 30f + (i % 4) * 32f
            val x = cos(ang) * rr + sin(t * 2f + i) * 6f; val y = sin(ang) * rr * 0.8f - s * 100f
            val a = (sin(s * PI.toFloat()) * 220f).toInt()
            if (i % 3 == 0) glow(c, x, y, 9f, rgb(190, 110, 255), a / 2, 3)
            c.disc(x, y, if (i % 3 == 0) 3f else 2f, rgb(230, 180, 255, a))
        }
    }
}
