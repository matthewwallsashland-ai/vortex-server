package com.vortex.mmorpg

/**
 * v7.72: the game's online relay server is built in, so players only pick a
 * room code. A saved server address that is empty, a placeholder, or a
 * localhost/LAN address is replaced by the built-in one on load. Any other
 * address a player typed is kept, and can be changed again under
 * "Change server (advanced)" in the online box.
 */
object OnlineServerRules {
    const val DEFAULT_URL = "wss://vortex-server-wxh2.onrender.com"
    /** The old default (a placeholder players had to replace by hand). */
    const val OLD_PLACEHOLDER = "wss://your-server.onrender.com"
    /** Seconds after CONNECT during which a failed attempt is shown as "waking server...". */
    const val WAKE_WINDOW_S = 90f
    const val WAKE_HINT = "The free server may take about a minute to wake up on the first connect."

    private fun hostOf(url: String): String {
        var u = url.trim().lowercase()
        val i = u.indexOf("://")
        if (i >= 0) u = u.substring(i + 3)
        u = u.substringBefore("/").substringBefore("?").substringBefore("#")
        u = u.substringAfter("@")
        if (u.startsWith("[")) return u.substringBefore("]").removePrefix("[")   // IPv6
        return if (u.count { it == ':' } == 1) u.substringBefore(":") else u
    }

    private fun isPrivateV4(h: String): Boolean {
        val p = h.split(".")
        if (p.size != 4) return false
        val n = p.map { it.toIntOrNull() ?: return false }
        if (n.any { it !in 0..255 }) return false
        return n[0] == 10 || n[0] == 127 || n[0] == 0 ||
            (n[0] == 192 && n[1] == 168) ||
            (n[0] == 172 && n[1] in 16..31) ||
            (n[0] == 169 && n[1] == 254)
    }

    /** True when a saved address should be replaced by the built-in server. */
    fun isStale(saved: String?): Boolean {
        if (saved == null) return true
        val s = saved.trim()
        if (s.isEmpty()) return true
        val h = hostOf(s)
        if (h.isEmpty()) return true
        if (h == "your-server.onrender.com" || h.contains("your-server") || h.contains("your_server")) return true
        if (h == "localhost" || h.endsWith(".localhost") || h.endsWith(".local")) return true
        if (h == "::1" || h == "0:0:0:0:0:0:0:1") return true
        if (h.startsWith("fc") || h.startsWith("fd") || h.startsWith("fe80")) if (h.contains(":")) return true
        if (isPrivateV4(h)) return true
        if (h == "example.com" || h.endsWith(".example.com") || h == "server" || h == "placeholder") return true
        return false
    }

    /** The address to use for a saved value: the built-in one when the saved one is stale, else the saved one (trimmed). */
    fun migrate(saved: String?): String = if (isStale(saved)) DEFAULT_URL else saved!!.trim()

    /** What CONNECT uses for what the player typed: empty means the built-in server. */
    fun resolveTyped(typed: String?): String {
        val s = typed?.trim() ?: ""
        return if (s.isEmpty()) DEFAULT_URL else s
    }

    fun isDefault(url: String) = url.trim().trimEnd('/').equals(DEFAULT_URL, ignoreCase = true)

    /** Status text while connecting: the free server can take about a minute to wake. */
    fun waking(sinceConnectS: Float) = sinceConnectS < WAKE_WINDOW_S
}
