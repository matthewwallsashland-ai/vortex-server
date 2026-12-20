package com.vortex.mmorpg

import org.json.JSONObject

/**
 * v7.73: update check on app start. Pure logic (no Android classes): version
 * compare, parsing the GitHub "latest release" JSON, and the "skip this
 * version" rule. MainActivity does the network call and the dialog.
 */
object UpdateRules {
    const val LATEST_URL = "https://api.github.com/repos/matthewwallsashland-ai/vortex-server/releases/latest"
    const val ACCEPT = "application/vnd.github+json"
    const val USER_AGENT = "MMO-RPG-Vortex-Android"
    const val TIMEOUT_MS = 8000
    const val PREF_SKIPPED = "update_skipped_tag"
    const val RELEASES_PAGE = "https://github.com/matthewwallsashland-ai/vortex-server/releases/latest"

    class Release(val tag: String, val name: String, val body: String, val apkUrl: String?, val htmlUrl: String) {
        /** Where UPDATE goes: the APK, or the release page if the release has no APK. */
        val openUrl: String get() = apkUrl ?: htmlUrl
    }

    /** "v7.72" -> [7, 72]. Null if it isn't a dotted number (letters, empty parts...). */
    fun parseVersion(raw: String?): List<Long>? {
        if (raw == null) return null
        var s = raw.trim()
        if (s.startsWith("v") || s.startsWith("V")) s = s.substring(1).trim()
        // a suffix like "-beta" or "+build" is ignored
        s = s.substringBefore("-").substringBefore("+").trim()
        if (s.isEmpty()) return null
        val out = ArrayList<Long>()
        for (p in s.split(".")) {
            if (p.isEmpty() || p.length > 9 || !p.all { it in '0'..'9' }) return null
            out.add(p.toLong())
        }
        return out
    }

    /** <0, 0, >0 like compareTo; null if either side isn't a version. Missing parts count as 0 (7.72 == 7.72.0). */
    fun compare(a: String?, b: String?): Int? {
        val x = parseVersion(a) ?: return null
        val y = parseVersion(b) ?: return null
        for (i in 0 until maxOf(x.size, y.size)) {
            val p = x.getOrElse(i) { 0L }
            val q = y.getOrElse(i) { 0L }
            if (p != q) return if (p < q) -1 else 1
        }
        return 0
    }

    /** True only when [latest] parses, [installed] parses, and latest is strictly newer. */
    fun isNewer(latest: String?, installed: String?): Boolean = (compare(latest, installed) ?: 0) > 0

    /** Tags are compared without a leading "v" and case-insensitively. */
    fun normTag(tag: String?): String = (tag ?: "").trim().removePrefix("v").removePrefix("V").lowercase()

    private fun safeUrl(u: String?): String? {
        val s = u?.trim() ?: return null
        return if (s.startsWith("https://", true) || s.startsWith("http://", true)) s else null
    }

    /** The latest release, or null for malformed JSON, a draft/prerelease, or a tag that isn't a version. */
    fun parseRelease(json: String?): Release? {
        if (json.isNullOrBlank()) return null
        return try {
            val o = JSONObject(json)
            if (o.optBoolean("draft", false) || o.optBoolean("prerelease", false)) return null
            val tag = o.optString("tag_name", "").trim()
            if (parseVersion(tag) == null) return null
            var apk: String? = null
            val assets = o.optJSONArray("assets")
            if (assets != null) for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                if (a.optString("name", "").trim().endsWith(".apk", ignoreCase = true)) {
                    apk = safeUrl(a.optString("browser_download_url", ""))
                    if (apk != null) break
                }
            }
            val html = safeUrl(o.optString("html_url", "")) ?: RELEASES_PAGE
            Release(tag, o.optString("name", ""), o.optString("body", ""), apk, html)
        } catch (e: Exception) {
            null
        } catch (e: StackOverflowError) {
            null
        }
    }

    /** Show the dialog when the release is newer than the installed version and isn't the skipped tag. */
    fun shouldPrompt(release: Release?, installed: String?, skippedTag: String?): Boolean {
        if (release == null) return false
        if (!isNewer(release.tag, installed)) return false
        if (!skippedTag.isNullOrBlank() && normTag(skippedTag) == normTag(release.tag)) return false
        return true
    }

    /** "v7.73" for display. */
    fun display(v: String): String = "v" + normTag(v)

    fun promptText(release: Release, installed: String): String =
        "Update available: " + display(release.tag) + " (you have " + display(installed) + ")"
}
