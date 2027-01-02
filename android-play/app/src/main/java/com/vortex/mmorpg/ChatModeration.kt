package com.vortex.mmorpg

/**
 * Play build chat moderation: profanity filter + blocked-name list helpers.
 * Pure logic, no Android classes, so it can be tested off the phone.
 *
 * The filter censors whole words only (with common suffixes and simple
 * leetspeak / spaced-letter evasions), so innocent words that merely
 * contain a banned string ("class", "cocktail", "Scunthorpe") pass.
 * It is a basic word filter, not a guarantee: determined users can
 * always invent new spellings, which is why blocking exists too.
 */
object ChatModeration {
    const val MAX_BLOCKED = 100
    private const val CENSOR = "***"

    /** Exact words (after leet-normalising), matched as whole tokens. */
    private val WORDS = setOf(
        "ass", "asshole", "bastard", "bitch", "bollocks", "boner", "bullshit",
        "chink", "cock", "cocksucker", "cum", "cunt", "dick", "dildo", "dumbass",
        "dyke", "fag", "faggot", "fuck", "goddamn", "handjob", "blowjob",
        "horseshit", "jackass", "jizz", "kike", "motherfucker", "nigga",
        "nigger", "piss", "porn", "prick", "pussy", "retard", "shit", "slut",
        "spic", "tranny", "twat", "wank", "wetback", "whore"
    )

    /** Stems that stay banned with a common suffix (fucking, shits, bitchy...). */
    private val STEMS = listOf(
        "motherfuck", "asshole", "bastard", "faggot", "nigger", "jackass",
        "dumbass", "bitch", "nigga", "pussy", "retard", "whore", "fuck",
        "shit", "cunt", "dick", "cock", "piss", "slut", "twat", "wank", "prick"
    )
    private val SUFFIXES = setOf(
        "", "s", "es", "ed", "ing", "in", "er", "ers", "y", "ies", "ty",
        "head", "heads", "face", "hole", "holes", "bag", "bags", "wad", "tard", "tards"
    )

    private val TOKEN = Regex("[A-Za-z0-9@$!]+")

    /** Spaced / punctuated evasions: f.u.c.k, s h i t, b!tch-style leet included. */
    private val SEPARATED: List<Regex> = listOf(
        "fuck", "shit", "bitch", "cunt", "nigger", "faggot",
        "asshole", "bastard", "whore", "slut", "pussy", "dick"
    ).map { word ->
        val body = word.map { ch ->
            when (ch) {
                'a' -> "[aA@4]"
                'e' -> "[eE3]"
                'i' -> "[iI1!]"
                'o' -> "[oO0]"
                's' -> "[sS$5]"
                't' -> "[tT7]"
                else -> "[$ch${ch.uppercaseChar()}]"
            }
        }.joinToString("[^A-Za-z0-9]{1,3}")
        Regex("(?<![A-Za-z])$body(?![A-Za-z])")
    }

    /** Lowercase, undo common leetspeak, keep letters only. */
    private fun normalise(token: String): String {
        val sb = StringBuilder(token.length)
        for (c in token.lowercase()) {
            when (c) {
                in 'a'..'z' -> sb.append(c)
                '0' -> sb.append('o')
                '1', '!' -> sb.append('i')
                '3' -> sb.append('e')
                '4', '@' -> sb.append('a')
                '5', '$' -> sb.append('s')
                '7' -> sb.append('t')
                else -> { /* other digits/symbols dropped */ }
            }
        }
        return sb.toString()
    }

    /** "fuuuck" -> "fuck": runs of 3+ of the same letter become one. */
    private fun squeezeLongRuns(s: String): String {
        val sb = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            var j = i
            while (j < s.length && s[j] == s[i]) j++
            val run = j - i
            repeat(if (run >= 3) 1 else run) { sb.append(s[i]) }
            i = j
        }
        return sb.toString()
    }

    /** Every run of the same letter becomes one: "fuckk"/"shitty" -> "fuck"/"shity". */
    private fun squeezeAllRuns(s: String): String {
        val sb = StringBuilder(s.length)
        for (i in s.indices) if (i == 0 || s[i] != s[i - 1]) sb.append(s[i])
        return sb.toString()
    }

    private fun isProfane(token: String): Boolean {
        val norm = normalise(token)
        if (norm.length < 3) return false
        val candidates = setOf(norm, squeezeLongRuns(norm), squeezeAllRuns(norm))
        for (cand in candidates) {
            if (cand in WORDS) return true
            for (stem in STEMS) {
                if (cand.startsWith(stem) && cand.substring(stem.length) in SUFFIXES) return true
            }
        }
        return false
    }

    /** Substrings that make the full filter worth running (fast path below). */
    private val TRIGGERS = STEMS + listOf(
        "ass", "fag", "cum", "dyke", "spic", "kike", "chink", "tranny",
        "wetback", "dildo", "boner", "jizz", "porn", "damn", "bollocks",
        "blowjob", "handjob"
    )

    /** Censor profanity in [text]; everything else is returned unchanged. */
    fun filter(text: String): String {
        if (text.isEmpty()) return text
        // Fast path (names are filtered every frame): plain text with no
        // leetspeak characters and no banned root, even squeezed or with
        // spaces/punctuation removed, cannot contain a banned word.
        val lower = text.lowercase()
        if (lower.none { it.isDigit() || it == '@' || it == '$' || it == '!' }) {
            val letters = lower.filter { it in 'a'..'z' }
            val squeezed = squeezeAllRuns(letters)
            if (TRIGGERS.none { it in letters || it in squeezed }) return text
        }
        var out = text
        for (re in SEPARATED) out = re.replace(out, CENSOR)
        return TOKEN.replace(out) { m ->
            // A trailing "!" is punctuation, not leetspeak ("asshole!").
            val core = m.value.trimEnd('!')
            if (isProfane(core)) CENSOR + m.value.substring(core.length) else m.value
        }
    }

    // ---- blocked names (persisted by GameView in SharedPreferences) ----
    // There are no accounts, so a block is keyed by the character name the
    // other player shows. Renaming evades it; that limit is documented.

    /** Comparison key for a name: trimmed, single-spaced, lowercase. */
    fun nameKey(name: String): String =
        name.trim().replace(Regex("\\s+"), " ").lowercase()

    /** Display form stored for a blocked name (no newlines, capped). */
    fun cleanName(name: String): String =
        name.replace('\n', ' ').replace('\r', ' ').trim()
            .replace(Regex("\\s+"), " ").take(24)

    fun encodeBlocked(names: Collection<String>): String =
        names.map { cleanName(it) }.filter { it.isNotEmpty() }
            .distinctBy { nameKey(it) }.take(MAX_BLOCKED).joinToString("\n")

    fun decodeBlocked(raw: String?): List<String> =
        (raw ?: "").split("\n").map { cleanName(it) }.filter { it.isNotEmpty() }
            .distinctBy { nameKey(it) }.take(MAX_BLOCKED)
}
