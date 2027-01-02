package com.vortex.mmorpg

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sqrt

/**
 * v7.76 Monster chase: monsters go straight at their target (no room or doorway graph).
 * Local avoidance keeps them from getting stuck on walls, boulders and cobblestone segments:
 *  - axis-separated movement: if the straight step is blocked, try the x part alone, then the y part (slide along the wall);
 *  - if still blocked for a moment, a short sidestep / steering offset to the side;
 *  - if stuck for about a second, a short-range BFS finds the nearest tile with line of sight to the target,
 *    and the monster walks the path to it.
 * Pure rules (no Android), so the tests can drive them.
 */
object ChaseRules {
    const val TILE = 60f
    const val SIDESTEP_AFTER = 0.3f   // seconds blocked before a sidestep
    const val BFS_AFTER = 1.0f        // seconds blocked before the short-range search
    const val BFS_RANGE = 20          // tiles
    const val PATH_TTL = 9f

    class State {
        var stuckT = 0f
        var side = 0f            // chosen sidestep direction sign, 0 = none
        var sideT = 0f
        var refD = Float.MAX_VALUE    // best distance to target in this progress window
        var winT = 0f
        var noProgressT = 0f          // seconds without getting closer to the target
        var path: ArrayList<FloatArray>? = null
        var pathT = 0f
        var pathIdx = 0
        var wpBest = Float.MAX_VALUE
        var wpStuckT = 0f
    }

    /** A body of radius [r] centred at (x, y) overlaps a solid tile. */
    fun blocked(x: Float, y: Float, r: Float, solid: (Int, Int) -> Boolean, mapW: Int, mapH: Int,
                extra: ((Float, Float, Float) -> Boolean)? = null): Boolean {
        if (extra != null && extra(x, y, r)) return true   // v9.83: prop footprints
        val x0 = floor((x - r) / TILE).toInt(); val x1 = floor((x + r) / TILE).toInt()
        val y0 = floor((y - r) / TILE).toInt(); val y1 = floor((y + r) / TILE).toInt()
        for (ty in y0..y1) for (tx in x0..x1) {
            if (tx < 0 || ty < 0 || tx >= mapW || ty >= mapH) return true
            if (!solid(tx, ty)) continue
            val nx = x.coerceIn(tx * TILE, tx * TILE + TILE)
            val ny = y.coerceIn(ty * TILE, ty * TILE + TILE)
            val dx = x - nx; val dy = y - ny
            if (dx * dx + dy * dy < r * r - 0.01f) return true
        }
        return false
    }

    fun tileSolid(tx: Int, ty: Int, solid: (Int, Int) -> Boolean, mapW: Int, mapH: Int) =
        tx < 0 || ty < 0 || tx >= mapW || ty >= mapH || solid(tx, ty)

    /** Straight line between two points crosses no solid tile (sampled every 20 units). */
    fun los(x1: Float, y1: Float, x2: Float, y2: Float, solid: (Int, Int) -> Boolean, mapW: Int, mapH: Int,
            extra: ((Float, Float, Float) -> Boolean)? = null): Boolean {
        val dx = x2 - x1; val dy = y2 - y1
        val dist = sqrt(dx * dx + dy * dy)
        val steps = (dist / 20f).toInt().coerceAtLeast(1)
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            if (tileSolid(floor((x1 + dx * t) / TILE).toInt(), floor((y1 + dy * t) / TILE).toInt(), solid, mapW, mapH)) return false
            if (extra != null && extra(x1 + dx * t, y1 + dy * t, 0f)) return false
        }
        return true
    }

    /**
     * Moves a body from (x, y) by (dx, dy), sliding along walls. Returns the new position.
     * [moved] is set to the distance actually moved.
     */
    fun slide(x: Float, y: Float, dx: Float, dy: Float, r: Float, solid: (Int, Int) -> Boolean, mapW: Int, mapH: Int,
              extra: ((Float, Float, Float) -> Boolean)? = null): FloatArray {
        if (!blocked(x + dx, y + dy, r, solid, mapW, mapH, extra)) return floatArrayOf(x + dx, y + dy)
        val canX = dx != 0f && !blocked(x + dx, y, r, solid, mapW, mapH, extra)
        val canY = dy != 0f && !blocked(x, y + dy, r, solid, mapW, mapH, extra)
        if (canX && canY) return if (abs(dx) >= abs(dy)) floatArrayOf(x + dx, y) else floatArrayOf(x, y + dy)
        if (canX) return floatArrayOf(x + dx, y)
        if (canY) return floatArrayOf(x, y + dy)
        return floatArrayOf(x, y)
    }

    /** Short-range BFS from the monster's tile to the nearest tile with line of sight to the target.
     *  Returns waypoints (tile centres) from the first step to that tile, or null. */
    fun findPath(mx: Float, my: Float, tx: Float, ty: Float, r: Float, solid: (Int, Int) -> Boolean, mapW: Int, mapH: Int,
                 extra: ((Float, Float, Float) -> Boolean)? = null): ArrayList<FloatArray>? {
        val sx = floor(mx / TILE).toInt(); val sy = floor(my / TILE).toInt()
        if (sx < 0 || sy < 0 || sx >= mapW || sy >= mapH) return null
        val w = BFS_RANGE * 2 + 1
        val prev = IntArray(w * w) { -2 }
        val qx = IntArray(w * w); val qy = IntArray(w * w)
        var head = 0; var tail = 0
        fun idx(x: Int, y: Int) = (y - sy + BFS_RANGE) * w + (x - sx + BFS_RANGE)
        prev[idx(sx, sy)] = -1
        qx[tail] = sx; qy[tail] = sy; tail++
        var gx = -1; var gy = -1
        var bestD = Float.MAX_VALUE
        val dHere = sqrt((tx - mx) * (tx - mx) + (ty - my) * (ty - my))
        while (head < tail) {
            val x = qx[head]; val y = qy[head]; head++
            val cx = (x + 0.5f) * TILE; val cy = (y + 0.5f) * TILE
            if (!(x == sx && y == sy) && !blocked(cx, cy, r, solid, mapW, mapH, extra) && los(cx, cy, tx, ty, solid, mapW, mapH, extra)) {
                // a way out: a tile that sees the target and is closer to it than we are
                val dd = sqrt((tx - cx) * (tx - cx) + (ty - cy) * (ty - cy))
                if (dd < bestD) { bestD = dd; gx = x; gy = y }
            }
            val dirs = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
            for (d in dirs) {
                val nx = x + d[0]; val ny = y + d[1]
                if (abs(nx - sx) > BFS_RANGE || abs(ny - sy) > BFS_RANGE) continue
                if (nx < 0 || ny < 0 || nx >= mapW || ny >= mapH) continue
                if (prev[idx(nx, ny)] != -2) continue
                if (tileSolid(nx, ny, solid, mapW, mapH)) continue
                if (blocked((nx + 0.5f) * TILE, (ny + 0.5f) * TILE, r - 0.5f, solid, mapW, mapH, extra)) continue
                prev[idx(nx, ny)] = idx(x, y)
                qx[tail] = nx; qy[tail] = ny; tail++
            }
        }
        if (gx < 0) return null
        val out = ArrayList<FloatArray>()
        var cur = idx(gx, gy)
        while (cur >= 0 && prev[cur] != -1) {
            val x = cur % w + sx - BFS_RANGE
            val y = cur / w + sy - BFS_RANGE
            out.add(floatArrayOf((x + 0.5f) * TILE, (y + 0.5f) * TILE))
            cur = prev[cur]
        }
        out.reverse()
        return out
    }

    /**
     * One movement step of a chasing monster. (x, y) is where it is now, (nx, ny) where its normal movement wants it
     * to be, (tx, ty) the target. Returns the new position. [st] holds the stuck timers.
     */
    /** True when a straight step toward the target is not blocked (so direct chasing works). */
    fun canGoStraight(x: Float, y: Float, tx: Float, ty: Float, want: Float, r: Float, solid: (Int, Int) -> Boolean, mapW: Int, mapH: Int,
                      extra: ((Float, Float, Float) -> Boolean)? = null): Boolean {
        val dx = tx - x; val dy = ty - y
        val d = sqrt(dx * dx + dy * dy)
        if (d < 0.01f) return true
        val k = (if (want > 0f) want else 4f) * 3f
        val kk = minOf(1f, k / d)
        return !blocked(x + dx * kk, y + dy * kk, r, solid, mapW, mapH, extra)
    }

    fun step(st: State, x: Float, y: Float, nx: Float, ny: Float, tx: Float, ty: Float, dt: Float, r: Float,
             solid: (Int, Int) -> Boolean, mapW: Int, mapH: Int,
             extra: ((Float, Float, Float) -> Boolean)? = null): FloatArray {
        val wantX = nx - x; val wantY = ny - y
        val want = sqrt(wantX * wantX + wantY * wantY)
        val dTarget = sqrt((tx - x) * (tx - x) + (ty - y) * (ty - y))
        // progress: getting closer to the target
        // progress is judged over a short window, so jitter against a wall doesn't count as progress
        st.winT += dt
        if (st.winT >= 0.4f) {
            if (dTarget < st.refD - 6f) st.noProgressT = 0f else st.noProgressT += st.winT
            st.refD = dTarget
            st.winT = 0f
        }
        // following a BFS path?
        val path = st.path
        if (path != null) {
            st.pathT -= dt
            if (st.pathT <= 0f || st.pathIdx >= path.size) {
                st.path = null
            } else {
                val wp = path[st.pathIdx]
                val ddx = wp[0] - x; val ddy = wp[1] - y
                val dd = sqrt(ddx * ddx + ddy * ddy)
                if (dd < 8f) { st.pathIdx++; st.wpBest = Float.MAX_VALUE; st.wpStuckT = 0f; return floatArrayOf(x, y) }
                val k = minOf(1f, want / dd)
                var res = slide(x, y, ddx * k, ddy * k, r, solid, mapW, mapH, extra)
                if (res[0] == x && res[1] == y) {
                    // wedged (often a hair off the centre line of a one-tile gap or a corner):
                    // step a little toward the centre of the current tile, on the axis across the move
                    val ccx = (floor(x / TILE) + 0.5f) * TILE; val ccy = (floor(y / TILE) + 0.5f) * TILE
                    val horiz = abs(ddx) >= abs(ddy)
                    val sx = if (horiz) 0f else (ccx - x).coerceIn(-2f, 2f)
                    val sy = if (horiz) (ccy - y).coerceIn(-2f, 2f) else 0f
                    if ((sx != 0f || sy != 0f) && !blocked(x + sx, y + sy, r, solid, mapW, mapH, extra)) res = floatArrayOf(x + sx, y + sy)
                }
                // stuck against a corner on the way to this waypoint: skip it and aim for the next
                if (dd < st.wpBest - 0.5f) { st.wpBest = dd; st.wpStuckT = 0f } else st.wpStuckT += dt
                if (st.wpStuckT > 0.6f) { st.pathIdx++; st.wpBest = Float.MAX_VALUE; st.wpStuckT = 0f }
                return res
            }
        }
        var res = slide(x, y, wantX, wantY, r, solid, mapW, mapH, extra)
        var moved = sqrt((res[0] - x) * (res[0] - x) + (res[1] - y) * (res[1] - y))
        val blockedNow = want > 0.01f && moved < want * 0.35f
        if (blockedNow) st.stuckT += dt else st.stuckT = (st.stuckT - dt * 2f).coerceAtLeast(0f)
        if (st.sideT > 0f) st.sideT -= dt
        // sidestep: after a moment of being blocked, slide along the wall to one side (the side is kept for a while)
        if (st.stuckT > SIDESTEP_AFTER && want > 0.01f) {
            val ux = wantX / want; val uy = wantY / want
            if (st.side == 0f || st.sideT <= 0f) {
                val lx = -uy; val ly = ux
                val l = slide(x, y, lx * want, ly * want, r, solid, mapW, mapH, extra)
                val rr = slide(x, y, -lx * want, -ly * want, r, solid, mapW, mapH, extra)
                val lm = sqrt((l[0] - x) * (l[0] - x) + (l[1] - y) * (l[1] - y))
                val rm = sqrt((rr[0] - x) * (rr[0] - x) + (rr[1] - y) * (rr[1] - y))
                st.side = if (lm >= rm) 1f else -1f
                st.sideT = 1.2f
            }
            val lx = -uy * st.side; val ly = ux * st.side
            val s = slide(x, y, (lx * 0.95f + ux * 0.15f) * want, (ly * 0.95f + uy * 0.15f) * want, r, solid, mapW, mapH, extra)
            val sm = sqrt((s[0] - x) * (s[0] - x) + (s[1] - y) * (s[1] - y))
            if (sm > moved) { res = s; moved = sm }
        } else if (!blockedNow && st.noProgressT < 0.5f) st.side = 0f
        // not getting closer for about a second: short-range BFS to a tile that sees the target
        if (st.path == null && (st.noProgressT > BFS_AFTER || st.stuckT > BFS_AFTER)) {
            val p = findPath(x, y, tx, ty, r, solid, mapW, mapH, extra)
            st.noProgressT = 0f
            st.stuckT = 0f
            if (p != null && p.isNotEmpty()) {
                st.path = p; st.pathIdx = 0; st.pathT = PATH_TTL; st.wpBest = Float.MAX_VALUE; st.wpStuckT = 0f
            }
        }
        return res
    }
}
