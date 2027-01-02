package com.vortex.mmorpg

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * v7.68: what the new classes put in the world, sent so every phone sees it.
 *
 * Owner visuals ride in the player's "ov" snapshot (about 10 a second while they
 * change), as three appended top-level lists that older phones skip:
 *   "ks" shots   [ability, x, y, vx, vy, life x10]
 *   "kt" traps   [ability, x, y, arm x10, life x10]
 *   "kz" zones   [ability, x, y, radius, left x10, duration x10]
 * plus two appended look keys inside "h": "64" the hero's own Divine Bubble time
 * (self-cast or from a friend) and "65" the Paladin/Bard aura and song codes it has
 * on (so a friend's aura shows even before "62" reaches a newer phone).
 * "ability" is the index in KitRules.ALL (append-only, like the enums).
 *
 * Monster marks ride in the existing per-monster effect object ("fx" from a guest,
 * the host's "ms" for everyone) as appended keys older phones skip:
 *   "kv"/"kq" vulnerable time / per-mille, "kw"/"kx" weakened time / per-mille,
 *   "kd" bleed / swarm time (shown only: its damage is the caster's own hits).
 * Every list is capped and every number clamped when read, so a bad or huge
 * message can never crash or flood a phone.
 */
object KitSync {
    const val KEY_SHOTS = "ks"
    const val KEY_TRAPS = "kt"
    const val KEY_ZONES = "kz"
    const val H_BUBBLE = "64"
    const val H_AURA = "65"
    const val SHOTS_MAX = 16
    const val TRAPS_MAX = 8
    const val ZONES_MAX = 6
    const val AURA_MAX = 4
    const val BUBBLE_MAX_T = 6f
    const val M_VULN_T = "kv"
    const val M_VULN_PM = "kq"
    const val M_WEAK_T = "kw"
    const val M_WEAK_PM = "kx"
    const val M_DOT_T = "kd"
    const val MARK_MAX_T = 30f
    const val PM_MAX = 900
    /** The server closes a phone that sends over 16 KB; snapshots are kept under this. */
    const val OV_MAX_CHARS = 12000

    class Shot(val ab: Int, val x: Float, val y: Float, val vx: Float, val vy: Float, val life: Float)
    class Trap(val ab: Int, val x: Float, val y: Float, val arm: Float, val life: Float)
    class Zone(val ab: Int, val x: Float, val y: Float, val r: Float, val t: Float, val dur: Float)
    class Marks(val vulnT: Float, val vulnPm: Int, val weakT: Float, val weakPm: Int, val dotT: Float) {
        val any get() = vulnT > 0.05f || weakT > 0.05f || dotT > 0.05f
    }

    private fun r1(v: Float) = Math.round(v * 10f) / 10.0
    private fun ri(v: Float) = if (v.isNaN()) 0 else v.roundToInt()
    private fun t10(v: Float) = if (v.isNaN()) 0 else (v * 10f).roundToInt()
    private fun cl(v: Float, lo: Float, hi: Float) = if (v.isNaN()) lo else v.coerceIn(lo, hi)
    private fun f(a: JSONArray, i: Int) = a.optDouble(i, 0.0).toFloat()
    private const val POS_LO = -2000f
    private const val POS_HI = 40000f

    private fun <T> newest(list: List<T>, max: Int): List<T> = if (list.size <= max) list else list.subList(list.size - max, list.size)

    fun encShots(list: List<Shot>): JSONArray? {
        if (list.isEmpty()) return null
        val a = JSONArray()
        for (s in newest(list, SHOTS_MAX)) a.put(JSONArray().put(s.ab).put(ri(s.x)).put(ri(s.y)).put(ri(s.vx)).put(ri(s.vy)).put(t10(s.life)))
        return a
    }
    fun encTraps(list: List<Trap>): JSONArray? {
        if (list.isEmpty()) return null
        val a = JSONArray()
        for (t in newest(list, TRAPS_MAX)) a.put(JSONArray().put(t.ab).put(ri(t.x)).put(ri(t.y)).put(t10(maxOf(0f, t.arm))).put(t10(t.life)))
        return a
    }
    fun encZones(list: List<Zone>): JSONArray? {
        if (list.isEmpty()) return null
        val a = JSONArray()
        for (z in newest(list, ZONES_MAX)) a.put(JSONArray().put(z.ab).put(ri(z.x)).put(ri(z.y)).put(ri(z.r)).put(t10(z.t)).put(t10(z.dur)))
        return a
    }

    /** nAb = KitRules.ALL.size on this phone: an ability a newer phone added is skipped. */
    fun decShots(a: JSONArray?, nAb: Int): List<Shot> {
        if (a == null) return emptyList()
        val out = ArrayList<Shot>()
        for (i in 0 until minOf(a.length(), SHOTS_MAX)) {
            val e = a.optJSONArray(i) ?: continue
            val ab = e.optInt(0, -1)
            if (ab !in 0 until nAb) continue
            out.add(Shot(ab, cl(f(e, 1), POS_LO, POS_HI), cl(f(e, 2), POS_LO, POS_HI), cl(f(e, 3), -3000f, 3000f), cl(f(e, 4), -3000f, 3000f), cl(f(e, 5) / 10f, 0f, 5f)))
        }
        return out
    }
    fun decTraps(a: JSONArray?, nAb: Int): List<Trap> {
        if (a == null) return emptyList()
        val out = ArrayList<Trap>()
        for (i in 0 until minOf(a.length(), TRAPS_MAX)) {
            val e = a.optJSONArray(i) ?: continue
            val ab = e.optInt(0, -1)
            if (ab !in 0 until nAb) continue
            out.add(Trap(ab, cl(f(e, 1), POS_LO, POS_HI), cl(f(e, 2), POS_LO, POS_HI), cl(f(e, 3) / 10f, 0f, 5f), cl(f(e, 4) / 10f, 0f, 60f)))
        }
        return out
    }
    fun decZones(a: JSONArray?, nAb: Int): List<Zone> {
        if (a == null) return emptyList()
        val out = ArrayList<Zone>()
        for (i in 0 until minOf(a.length(), ZONES_MAX)) {
            val e = a.optJSONArray(i) ?: continue
            val ab = e.optInt(0, -1)
            if (ab !in 0 until nAb) continue
            val dur = cl(f(e, 5) / 10f, 0.1f, 60f)
            out.add(Zone(ab, cl(f(e, 1), POS_LO, POS_HI), cl(f(e, 2), POS_LO, POS_HI), cl(f(e, 3), 0f, 1500f), cl(f(e, 4) / 10f, 0f, dur), dur))
        }
        return out
    }

    /** Aura / song codes the hero has on (own or a friend's), for "65". */
    fun encAura(codes: List<Int>): JSONArray? {
        val c = codes.filter { it > 0 }.distinct().take(AURA_MAX)
        if (c.isEmpty()) return null
        val a = JSONArray(); for (x in c) a.put(x); return a
    }
    fun decAura(a: JSONArray?, maxCode: Int): IntArray {
        if (a == null) return IntArray(0)
        val out = ArrayList<Int>()
        for (i in 0 until minOf(a.length(), 4 * AURA_MAX)) { if (out.size >= AURA_MAX) break; val c = a.optInt(i, 0); if (c in 1..maxCode && c !in out) out.add(c) }
        return out.toIntArray()
    }
    fun decBubble(h: JSONObject?): Float = cl((h?.optDouble(H_BUBBLE, 0.0) ?: 0.0).toFloat(), 0f, BUBBLE_MAX_T)

    // ---- monster marks ----
    fun putMarks(o: JSONObject, m: Marks) {
        if (m.vulnT > 0.05f) { o.put(M_VULN_T, r1(m.vulnT)); o.put(M_VULN_PM, m.vulnPm.coerceIn(0, PM_MAX)) }
        if (m.weakT > 0.05f) { o.put(M_WEAK_T, r1(m.weakT)); o.put(M_WEAK_PM, m.weakPm.coerceIn(0, PM_MAX)) }
        if (m.dotT > 0.05f) o.put(M_DOT_T, r1(m.dotT))
    }
    /** Absent keys read as "no mark" (the host's word); null object = nothing known. */
    fun readMarks(o: JSONObject?): Marks? {
        if (o == null) return null
        fun t(k: String) = cl(o.optDouble(k, 0.0).toFloat(), 0f, MARK_MAX_T)
        fun pm(k: String) = o.optInt(k, 0).coerceIn(0, PM_MAX)
        return Marks(t(M_VULN_T), pm(M_VULN_PM), t(M_WEAK_T), pm(M_WEAK_PM), t(M_DOT_T))
    }
    fun hasMarks(o: JSONObject?) = o != null && (o.has(M_VULN_T) || o.has(M_WEAK_T) || o.has(M_DOT_T))

    /**
     * Keep a snapshot under maxChars: halve the longest list (then drop a list of
     * one) until it fits. Lists are kept from the front. Returns the final text.
     */
    fun capOv(o: JSONObject, maxChars: Int = OV_MAX_CHARS): String {
        var str = o.toString()
        var guard = 0
        while (str.length > maxChars && guard++ < 60) {
            var bestK: String? = null; var bestN = 0
            for (k in o.keys()) { val arr = o.optJSONArray(k) ?: continue; if (arr.length() > bestN) { bestN = arr.length(); bestK = k } }
            val k = bestK ?: break
            if (bestN <= 1) o.remove(k) else {
                val src = o.getJSONArray(k); val keep = JSONArray()
                for (i in 0 until bestN / 2) keep.put(src.get(i))
                o.put(k, keep)
            }
            str = o.toString()
        }
        return str
    }
}
