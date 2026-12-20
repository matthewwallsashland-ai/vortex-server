package com.vortex.mmorpg

/**
 * v8.00 online lobby: the pure logic, with no Android classes so it can be tested off the phone.
 * [LobbyModel] holds what the server told us (players, rooms, chat) for the lobby screen to draw;
 * the screen polls [LobbyModel.listVersion] / [LobbyModel.chatEpoch] / [LobbyModel.linesAfter].
 */
object LobbyRules {
    const val MAX_LINES = 200            // chat lines kept on the phone
    const val MAX_TEXT = 120             // same cap as the server
    const val MAX_ROOM_CODE = 16
    const val HELLO_TIMEOUT_S = 5f       // no lobby answer in this long = an older server without a lobby
    const val PING_S = 5f                // a phone in the lobby but not in a room pings, so the server keeps it
    const val UNSUPPORTED_MEMORY_S = 120f
    const val UNAVAILABLE_NOTE = "Lobby unavailable - update the server. Using room codes instead."

    /** What goes out as a lobby line: control characters dropped, spaces collapsed, trimmed, 120 chars. */
    fun cleanOutgoing(raw: String): String =
        raw.filter { !it.isISOControl() || it == ' ' }.replace(Regex("\\s+"), " ").trim().take(MAX_TEXT)

    /** A room code as typed: no spaces, upper case, 16 chars. */
    fun cleanRoom(raw: String): String = raw.filter { !it.isWhitespace() && !it.isISOControl() }.uppercase().take(MAX_ROOM_CODE)

    fun roomLine(r: OnlineClient.LobbyRoom): String =
        r.code + "   " + r.n + "/" + r.max + (if (r.n >= r.max) " FULL" else "") + (if (r.host.isNotEmpty()) "   host " + r.host else "")

    fun canJoin(r: OnlineClient.LobbyRoom): Boolean = r.n < r.max

    fun playerLine(p: OnlineClient.LobbyPlayer, classLabel: String): String =
        p.name + "  -  " + classLabel + " Lv" + p.lv + (if (p.room.isNotEmpty()) "  -  in " + p.room else "")

    /** Players first who are in a room, then the rest, each by name (the server already sorts by name). */
    fun sortPlayers(list: List<OnlineClient.LobbyPlayer>): List<OnlineClient.LobbyPlayer> =
        list.sortedWith(compareBy({ it.room.isEmpty() }, { it.name.lowercase() }))
}

class LobbyModel {
    class Line(val seq: Long, val name: String, val text: String, val room: String, val mine: Boolean, val system: Boolean, val ts: Long)

    /** null = not known yet; false = this server has no lobby (an older one). */
    @Volatile var supported: Boolean? = null
    var online = 0
        private set
    var players: List<OnlineClient.LobbyPlayer> = emptyList()
        private set
    var rooms: List<OnlineClient.LobbyRoom> = emptyList()
        private set
    /** Bumped whenever the player or room list changes. */
    var listVersion = 0
        private set
    /** Bumped when the chat is replaced as a whole (reset, or the history of a new connection). */
    var chatEpoch = 0
        private set
    private val lines = ArrayList<Line>()
    private var seq = 0L

    @Synchronized fun reset() {
        supported = null
        online = 0; players = emptyList(); rooms = emptyList()
        lines.clear()
        listVersion++; chatEpoch++
    }

    /** The full lobby from the server: lists, and the recent chat replaces what is shown. */
    @Synchronized fun applyFull(m: OnlineClient.Msg.Lobby) {
        supported = true
        online = m.online; players = m.players; rooms = m.rooms
        lines.clear()
        for (h in m.history) lines.add(Line(++seq, h.name, h.text, h.room, h.id == m.myId, false, h.ts))
        listVersion++; chatEpoch++
    }

    @Synchronized fun applyState(m: OnlineClient.Msg.LobbyState) {
        online = m.online; players = m.players; rooms = m.rooms
        listVersion++
    }

    @Synchronized fun addChat(l: OnlineClient.LobbyLine, mine: Boolean) {
        lines.add(Line(++seq, l.name, l.text, l.room, mine, false, l.ts))
        while (lines.size > LobbyRules.MAX_LINES) lines.removeAt(0)
    }

    @Synchronized fun addSystem(text: String) {
        lines.add(Line(++seq, "", text, "", false, true, 0L))
        while (lines.size > LobbyRules.MAX_LINES) lines.removeAt(0)
    }

    /** Chat lines newer than [afterSeq] (0 = all). */
    @Synchronized fun linesAfter(afterSeq: Long): List<Line> = lines.filter { it.seq > afterSeq }

    @Synchronized fun lineCount(): Int = lines.size
}
