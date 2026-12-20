package com.vortex.mmorpg

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit

/**
 * v7.49 online mode: the connection to the Vortex relay server.
 *
 * Everything here is safe to call from the game thread: OkHttp
 * opens the socket and sends on its own threads, and messages
 * from the server are parsed there and queued. The game drains
 * the queue with [poll] once a frame, so it never waits on the
 * network.
 *
 * Plain OkHttp + org.json only (no Android classes), so the
 * protocol can be tested off the phone too.
 */
class OnlineClient {

    enum class Status { OFF, CONNECTING, ONLINE, RETRYING }

    /** One message from the server, already parsed. */
    sealed class Msg {
        data class Welcome(val myId: String, val room: String, val players: List<PlayerInfo>, val host: String) : Msg()
        /** v7.50: the room's host changed (the old one left). */
        data class Host(val id: String) : Msg()
        /** v7.50 shared battles: ms, hurt, hit, fx, sync, cast, sw - read by the game. */
        data class Game(val t: String, val o: JSONObject) : Msg()
        data class Joined(val p: PlayerInfo) : Msg()
        data class Left(val id: String, val name: String, val why: String) : Msg()
        data class State(val id: String, val x: Float, val y: Float, val f: Float, val area: String, val dead: Boolean = false, val hp: Int = 100) : Msg()
        data class Info(val p: PlayerInfo) : Msg()
        data class Chat(val id: String, val name: String, val text: String) : Msg()
        data class Notice(val text: String, val error: Boolean) : Msg()
        /** v8.00 lobby: the full lobby (answer to our hello). */
        data class Lobby(val myId: String, val online: Int, val history: List<LobbyLine>, val players: List<LobbyPlayer>, val rooms: List<LobbyRoom>) : Msg()
        /** v8.00: the player and room lists changed. */
        data class LobbyState(val online: Int, val players: List<LobbyPlayer>, val rooms: List<LobbyRoom>) : Msg()
        data class LobbyChat(val line: LobbyLine) : Msg()
        data class LobbyNote(val text: String) : Msg()
        /** v8.00: we left the game room (still in the lobby). */
        object RoomLeft : Msg()
        /** v8.00: the server never answered our lobby hello - it is an older one without a lobby. */
        object LobbyUnavailable : Msg()
        object Connected : Msg()
        data class Disconnected(val why: String) : Msg()
    }

    data class PlayerInfo(
        val id: String, val name: String, val cls: String, val lv: Int,
        val main: Int, val trim: Int, val x: Float, val y: Float, val f: Float, val area: String,
        val dead: Boolean = false, val hp: Int = 100
    )

    data class LobbyPlayer(val id: String, val name: String, val cls: String, val lv: Int, val room: String)
    data class LobbyRoom(val code: String, val n: Int, val max: Int, val host: String)
    data class LobbyLine(val id: String, val name: String, val text: String, val ts: Long, val room: String)

    /** What we tell the server about our hero when joining. */
    data class Hero(val name: String, val cls: String, val lv: Int, val main: Int, val trim: Int)

    companion object {
        const val PLACEHOLDER_URL = "wss://your-server.onrender.com"
        const val MAX_CHAT = 120

        /** "your-server.onrender.com" or "https://..." become a ws(s):// URL. */
        fun normalizeUrl(raw: String): String {
            var u = raw.trim()
            if (u.isEmpty()) return u
            if (u.startsWith("https://", true)) u = "wss://" + u.substring(8)
            else if (u.startsWith("http://", true)) u = "ws://" + u.substring(7)
            else if (!u.startsWith("ws://", true) && !u.startsWith("wss://", true)) u = "wss://$u"
            return u
        }

        fun parsePlayer(o: JSONObject) = PlayerInfo(
            o.optString("id"), o.optString("name", "Hero"), o.optString("cls", "APPRENTICE"),
            o.optInt("lv", 1), o.optInt("main", 0), o.optInt("trim", 0),
            o.optDouble("x", 0.0).toFloat(), o.optDouble("y", 0.0).toFloat(),
            o.optDouble("f", 0.0).toFloat(), o.optString("a", ""),
            o.optInt("dd", 0) != 0, o.optInt("hp", 100)
        )

        fun parseLobbyPlayers(arr: org.json.JSONArray?): List<LobbyPlayer> {
            val out = ArrayList<LobbyPlayer>()
            if (arr != null) for (i in 0 until arr.length()) arr.optJSONObject(i)?.let {
                out.add(LobbyPlayer(it.optString("id"), it.optString("name", "Hero"), it.optString("cls", "APPRENTICE"), it.optInt("lv", 1), it.optString("room", "")))
            }
            return out
        }
        fun parseLobbyRooms(arr: org.json.JSONArray?): List<LobbyRoom> {
            val out = ArrayList<LobbyRoom>()
            if (arr != null) for (i in 0 until arr.length()) arr.optJSONObject(i)?.let {
                out.add(LobbyRoom(it.optString("code"), it.optInt("n", 0), it.optInt("max", 16), it.optString("host", "")))
            }
            return out
        }
        fun parseLobbyLine(o: JSONObject) = LobbyLine(o.optString("id"), o.optString("name", "Hero"), o.optString("text"), o.optLong("ts", 0L), o.optString("rm", ""))

        /** Server JSON -> Msg. Returns null for anything unknown or broken. */
        fun parse(text: String): Msg? = try {
            val o = JSONObject(text)
            when (o.optString("t")) {
                "welcome" -> {
                    val arr = o.optJSONArray("players")
                    val list = ArrayList<PlayerInfo>()
                    if (arr != null) for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { list.add(parsePlayer(it)) }
                    Msg.Welcome(o.optString("id"), o.optString("room"), list, o.optString("host"))
                }
                "joined" -> o.optJSONObject("p")?.let { Msg.Joined(parsePlayer(it)) }
                "left" -> Msg.Left(o.optString("id"), o.optString("name"), o.optString("why"))
                "st" -> Msg.State(o.optString("id"), o.optDouble("x", 0.0).toFloat(),
                    o.optDouble("y", 0.0).toFloat(), o.optDouble("f", 0.0).toFloat(), o.optString("a", ""),
                    o.optInt("dd", 0) != 0, o.optInt("hp", 100))
                "host" -> Msg.Host(o.optString("id"))
                "ms", "hurt", "hit", "fx", "sync", "cast", "sw", "ob", "oh", "ov", "vx" -> Msg.Game(o.optString("t"), o)
                "info" -> o.optJSONObject("p")?.let { Msg.Info(parsePlayer(it)) }
                "chat" -> Msg.Chat(o.optString("id"), o.optString("name"), o.optString("text"))
                "lobby" -> {
                    val hist = ArrayList<LobbyLine>()
                    o.optJSONArray("history")?.let { a -> for (i in 0 until a.length()) a.optJSONObject(i)?.let { hist.add(parseLobbyLine(it)) } }
                    val players = parseLobbyPlayers(o.optJSONArray("players"))
                    Msg.Lobby(o.optString("id"), o.optInt("online", players.size), hist, players, parseLobbyRooms(o.optJSONArray("rooms")))
                }
                "lstate" -> {
                    val players = parseLobbyPlayers(o.optJSONArray("players"))
                    Msg.LobbyState(o.optInt("online", players.size), players, parseLobbyRooms(o.optJSONArray("rooms")))
                }
                "lchat" -> Msg.LobbyChat(parseLobbyLine(o))
                "lsys" -> Msg.LobbyNote(o.optString("text"))
                "rleft" -> Msg.RoomLeft
                "sys" -> Msg.Notice(o.optString("text"), false)
                "err" -> Msg.Notice(o.optString("text"), true)
                else -> null
            }
        } catch (e: Exception) { null }

        fun joinJson(room: String, h: Hero, x: Float, y: Float, f: Float, area: String): String =
            JSONObject().put("t", "join").put("room", room).put("name", h.name).put("cls", h.cls)
                .put("lv", h.lv).put("main", h.main).put("trim", h.trim)
                .put("x", x.toDouble()).put("y", y.toDouble()).put("f", f.toDouble()).put("a", area).toString()

        fun stateJson(x: Float, y: Float, f: Float, area: String, dead: Boolean = false, hpPct: Int = 100): String =
            JSONObject().put("t", "st").put("x", Math.round(x).toInt()).put("y", Math.round(y).toInt())
                .put("f", Math.round(f * 100f) / 100.0).put("a", area)
                .put("dd", if (dead) 1 else 0).put("hp", hpPct.coerceIn(0, 100)).toString()

        fun infoJson(h: Hero): String =
            JSONObject().put("t", "info").put("name", h.name).put("cls", h.cls).put("lv", h.lv)
                .put("main", h.main).put("trim", h.trim).toString()

        fun lobbyHelloJson(h: Hero): String =
            JSONObject().put("t", "lobby").put("name", h.name).put("cls", h.cls).put("lv", h.lv).toString()

        fun lobbyChatJson(text: String): String =
            JSONObject().put("t", "lchat").put("text", text.take(MAX_CHAT)).toString()

        fun leaveJson(): String = JSONObject().put("t", "leave").toString()
        fun pingJson(): String = JSONObject().put("t", "ping").toString()

        fun chatJson(text: String): String =
            JSONObject().put("t", "chat").put("text", text.take(MAX_CHAT)).toString()
    }

    private val http = OkHttpClient.Builder()
        .connectTimeout(75, TimeUnit.SECONDS)   // v7.72: the free server can take about a minute to wake
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    private val inbox = ConcurrentLinkedQueue<Msg>()
    @Volatile private var socket: WebSocket? = null
    /** Bumped on every connect/disconnect, so callbacks from an old socket are ignored. */
    @Volatile private var generation = 0

    @Volatile var status = Status.OFF
        private set
    var url = ""
        private set
    var room = ""
        private set
    var myId = ""
        private set
    /** v8.00: our id as the lobby knows it (set by the lobby answer; empty on an older server). */
    @Volatile var lobbyId = ""
        private set
    /** v8.00: we said hello to the lobby and have no answer yet. */
    @Volatile private var lobbyPending = false
    private var lobbyT = 0f
    private var pingT = 0f
    /** Seconds until the next reconnect try (game thread only). */
    private var retryT = 0f
    private var retryDelay = 2f
    private var hero = Hero("Hero", "APPRENTICE", 1, 0, 0)
    private var joinX = 0f
    private var joinY = 0f
    private var joinF = 0f
    private var joinArea = ""

    val wanted get() = status != Status.OFF

    /** Start (or restart) the connection. Returns at once. v8.00: an empty [roomCode] = the lobby only, no game room yet. */
    fun connect(rawUrl: String, roomCode: String, h: Hero) {
        url = normalizeUrl(rawUrl)
        room = roomCode.trim().uppercase()
        hero = h
        retryDelay = 2f
        open()
    }

    /** Where to appear when (re)joining. */
    fun setSpawn(x: Float, y: Float, f: Float, area: String) {
        joinX = x; joinY = y; joinF = f; joinArea = area
    }

    private fun open() {
        val gen = ++generation
        socket?.cancel()
        socket = null
        myId = ""
        lobbyId = ""
        status = Status.CONNECTING
        val req = try {
            Request.Builder().url(url).build()
        } catch (e: Exception) {
            status = Status.OFF
            inbox.add(Msg.Notice("Bad server URL: $url", true))
            return
        }
        socket = http.newWebSocket(req, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (gen != generation) return
                status = Status.ONLINE
                retryDelay = 2f
                // v8.00: join the lobby first (an older server ignores this), then the game room if one was asked for.
                lobbyPending = true; lobbyT = 0f; pingT = 0f
                webSocket.send(lobbyHelloJson(hero))
                if (room.isNotEmpty()) webSocket.send(joinJson(room, hero, joinX, joinY, joinF, joinArea))
                inbox.add(Msg.Connected)
            }
            override fun onMessage(webSocket: WebSocket, text: String) {
                if (gen != generation) return
                val m = parse(text) ?: return
                if (m is Msg.Welcome) myId = m.myId
                if (m is Msg.Lobby) { lobbyId = m.myId; lobbyPending = false }
                inbox.add(m)
            }
            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
            }
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                lost(gen, "closed")
            }
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                lost(gen, t.message ?: t.javaClass.simpleName)
            }
        })
    }

    private fun lost(gen: Int, why: String) {
        if (gen != generation) return
        socket = null
        myId = ""
        lobbyId = ""
        lobbyPending = false
        status = Status.RETRYING
        inbox.add(Msg.Disconnected(why))
    }

    /** Leave for good (until connect is called again). */
    fun disconnect() {
        generation++
        socket?.close(1000, "bye")
        socket = null
        myId = ""
        lobbyId = ""
        lobbyPending = false
        status = Status.OFF
    }

    /** Game thread, once a frame: counts down reconnects. */
    fun tick(dt: Float) {
        if (status == Status.ONLINE) {
            // v8.00: no answer to the lobby hello = an older server.
            if (lobbyPending) {
                lobbyT += dt
                if (lobbyT >= LobbyRules.HELLO_TIMEOUT_S) { lobbyPending = false; inbox.add(Msg.LobbyUnavailable) }
            }
            // In the lobby but not in a room: nothing else is sent, so ping to stay connected.
            if (lobbyId.isNotEmpty() && myId.isEmpty()) {
                pingT += dt
                if (pingT >= LobbyRules.PING_S) { pingT = 0f; socket?.send(pingJson()) }
            }
            return
        }
        if (status != Status.RETRYING) return
        if (retryT <= 0f) retryT = retryDelay
        retryT -= dt
        if (retryT <= 0f) {
            retryDelay = minOf(retryDelay * 2f, 30f)
            open()
        }
    }

    /** Seconds until the next reconnect try, for the status label. */
    fun retryIn(): Int = if (status == Status.RETRYING) (if (retryT > 0f) retryT else retryDelay).toInt() + 1 else 0

    /** Next message from the server, or null. */
    fun poll(): Msg? = inbox.poll()

    private fun sendRaw(s: String) {
        if (status == Status.ONLINE && myId.isNotEmpty()) socket?.send(s)
    }

    /** v8.00: join (or switch to) a game room over the same connection. */
    fun joinRoom(code: String, h: Hero) {
        room = code.trim().uppercase()
        hero = h
        myId = ""
        if (status == Status.ONLINE) socket?.send(joinJson(room, hero, joinX, joinY, joinF, joinArea))
    }

    /** v8.00: a join was refused: we are in no room (nothing to tell the server). */
    fun forgetRoom() { room = ""; myId = "" }

    /** v8.00: leave the game room, stay in the lobby. */
    fun leaveRoom() {
        room = ""
        myId = ""
        if (status == Status.ONLINE) socket?.send(leaveJson())
    }

    /** v8.00: say something to the whole lobby. False if there is no lobby connection. */
    fun sendLobbyChat(text: String): Boolean {
        val t = text.trim()
        if (t.isEmpty() || status != Status.ONLINE || lobbyId.isEmpty()) return false
        return socket?.send(lobbyChatJson(t)) ?: false
    }

    fun sendState(x: Float, y: Float, f: Float, area: String, dead: Boolean = false, hpPct: Int = 100) =
        sendRaw(stateJson(x, y, f, area, dead, hpPct))
    /** v7.50: any game message (ms, hurt, hit, fx, sync, cast, sw). */
    fun sendGame(o: JSONObject) = sendRaw(o.toString())
    fun sendInfo(h: Hero) { hero = h; sendRaw(infoJson(h)) }
    fun sendChat(text: String) { val t = text.trim(); if (t.isNotEmpty()) sendRaw(chatJson(t)) }
}
