package com.vortex.mmorpg

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.InputFilter
import android.text.InputType
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * v8.00 lobby screen: rooms and players on the left, lobby chat on the right, built for a phone in landscape.
 * It is a full-screen dialog whose window resizes when the soft keyboard opens, so the message box is never
 * hidden; with the keyboard up, the side lists and the top bar fold away to leave room for the chat.
 * All it knows about the game is [GameView]'s lobby functions and [LobbyModel].
 */
class LobbyDialog(private val act: Activity, private val game: GameView, private val onClosed: () -> Unit) {
    private val dm = act.resources.displayMetrics
    private fun dp(v: Float) = (v * dm.density + 0.5f).toInt()
    private val handler = Handler(Looper.getMainLooper())
    private var dialog: Dialog? = null

    private lateinit var root: LinearLayout
    private lateinit var topBar: LinearLayout
    private lateinit var statusView: TextView
    private lateinit var leftCol: LinearLayout
    private lateinit var roomsHeader: TextView
    private lateinit var playersHeader: TextView
    private lateinit var roomsBox: LinearLayout
    private lateinit var playersBox: LinearLayout
    private lateinit var blockedHeader: TextView
    private lateinit var blockedBox: LinearLayout
    private lateinit var blockedScroll: ScrollView
    private lateinit var leaveBtn: Button
    private lateinit var roomEdit: EditText
    private lateinit var chatScroll: ScrollView
    private lateinit var chatBox: LinearLayout
    private lateinit var input: EditText

    private var seenList = -1
    private var seenBlocked = -1
    private var seenEpoch = -1
    private var seenSeq = 0L
    private var seenInRoom = false
    private var compact = false

    fun isShowing(): Boolean = dialog?.isShowing == true

    fun dismiss() { try { dialog?.dismiss() } catch (e: Exception) { } }

    private fun roundBg(color: Int, radiusDp: Float, strokeColor: Int = 0): GradientDrawable = GradientDrawable().apply {
        setColor(color); setCornerRadius(dp(radiusDp).toFloat())
        if (strokeColor != 0) setStroke(dp(1.5f), strokeColor)
    }

    private fun button(label: String, color: Int, onClick: () -> Unit): Button = Button(act).apply {
        text = label
        textSize = 12f
        setAllCaps(false)
        setTextColor(MenuUiArt.GOLD_TEXT)   // v10.27
        typeface = Typeface.DEFAULT_BOLD
        minHeight = 0; minimumHeight = dp(40f)
        minWidth = 0; minimumWidth = dp(56f)
        setPadding(dp(10f), 0, dp(10f), 0)
        background = roundBg(Color.BLACK, 12f, MenuUiArt.SILVER_RIM)   // v10.27 black/gold/silver
        setOnClickListener { onClick() }
    }

    private fun header(label: String): TextView = TextView(act).apply {
        text = label
        textSize = 12f
        setTextColor(Color.rgb(0xF2, 0xCC, 0x33))
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(4f), dp(6f), 0, dp(2f))
    }

    private fun scrollList(box: LinearLayout): ScrollView = ScrollView(act).apply {
        isFillViewport = false
        addView(box, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    fun show() {
        if (isShowing()) return
        val d = Dialog(act, android.R.style.Theme_DeviceDefault_NoActionBar)
        dialog = d

        root = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(MenuUiArt.BG_VOID)
            setPadding(dp(10f), dp(8f), dp(10f), dp(8f))
        }

        // top bar: title, then the buttons
        topBar = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; setGravity(Gravity.CENTER_VERTICAL) }
        topBar.addView(TextView(act).apply {
            text = "ONLINE LOBBY"; textSize = 17f; setTextColor(MenuUiArt.GOLD_BRIGHT); typeface = Typeface.DEFAULT_BOLD
        })
        statusView = TextView(act).apply {
            textSize = 12f; setTextColor(Color.rgb(0xF2, 0xCC, 0x33)); typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL; maxLines = 1
            setPadding(dp(12f), 0, dp(8f), 0)
        }
        topBar.addView(statusView, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        topBar.addView(button("ROOM / SERVER", Color.rgb(0x2A, 0x5A, 0x8A)) { dismiss(); game.openRoomDialog() })
        topBar.addView(button("DISCONNECT", Color.rgb(0x8A, 0x3A, 0x3A)) { game.onlineDisconnect(); dismiss() },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = dp(6f) })
        topBar.addView(button("CLOSE", Color.rgb(0x44, 0x44, 0x55)) { dismiss() },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = dp(6f) })
        root.addView(topBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val body = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }

        // left column: rooms (tap to join), a room code box, players
        leftCol = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBg(MenuUiArt.BG_PANEL_DARK, 14f, MenuUiArt.SILVER_RIM)
            setPadding(dp(8f), dp(4f), dp(8f), dp(8f))
        }
        roomsHeader = header("ROOMS - tap one to join")
        leftCol.addView(roomsHeader)
        roomsBox = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        leftCol.addView(scrollList(roomsBox), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        val joinRow = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; setGravity(Gravity.CENTER_VERTICAL) }
        roomEdit = EditText(act).apply {
            hint = "Room code"; textSize = 14f
            setTextColor(MenuUiArt.GOLD_TEXT); setHintTextColor(Color.argb(150, 0xC0, 0xC8, 0xD4))
            filters = arrayOf(InputFilter.LengthFilter(LobbyRules.MAX_ROOM_CODE))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            imeOptions = EditorInfo.IME_ACTION_GO or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            setSingleLine(true)
            setOnEditorActionListener { _, actionId, _ -> if (actionId == EditorInfo.IME_ACTION_GO) { game.lobbyJoinRoom(text.toString()); true } else false }
        }
        joinRow.addView(roomEdit, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        joinRow.addView(button("JOIN / NEW", Color.rgb(0x2E, 0x7D, 0x32)) { game.lobbyJoinRoom(roomEdit.text.toString()) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = dp(4f) })
        leftCol.addView(joinRow)
        leaveBtn = button("LEAVE ROOM (stay in lobby)", Color.rgb(0x8A, 0x5A, 0x2A)) { game.lobbyLeaveRoom(); seenInRoom = false; refresh() }
        leftCol.addView(leaveBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(4f) })
        playersHeader = header("PLAYERS ONLINE")
        leftCol.addView(playersHeader)
        playersBox = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        leftCol.addView(scrollList(playersBox), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        // Blocked players (tap to unblock); hidden while nobody is blocked.
        blockedHeader = header("BLOCKED - tap to unblock")
        leftCol.addView(blockedHeader)
        blockedBox = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        blockedScroll = scrollList(blockedBox)
        leftCol.addView(blockedScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.7f))
        body.addView(leftCol, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 4f))

        // right column: the chat, and the message box under it
        val rightCol = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        chatBox = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(6f), dp(4f), dp(6f), dp(4f)) }
        chatScroll = ScrollView(act).apply {
            background = roundBg(MenuUiArt.BG_PANEL_DARK, 14f, MenuUiArt.SILVER_RIM)
            addView(chatBox, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        rightCol.addView(chatScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        val inputRow = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; setGravity(Gravity.CENTER_VERTICAL) }
        input = EditText(act).apply {
            hint = "Message everyone in the lobby"; textSize = 15f
            setTextColor(MenuUiArt.GOLD_TEXT); setHintTextColor(Color.argb(150, 0xC0, 0xC8, 0xD4))
            filters = arrayOf(InputFilter.LengthFilter(LobbyRules.MAX_TEXT))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            imeOptions = EditorInfo.IME_ACTION_SEND or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            setSingleLine(true)
            setOnEditorActionListener { _, actionId, _ -> if (actionId == EditorInfo.IME_ACTION_SEND) { sendChat(); true } else false }
        }
        inputRow.addView(input, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        inputRow.addView(button("SEND", Color.rgb(0x2E, 0x7D, 0x32)) { sendChat() },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = dp(6f) })
        rightCol.addView(inputRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(4f) })
        body.addView(rightCol, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 6f).apply { leftMargin = dp(8f) })

        root.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f).apply { topMargin = dp(6f) })

        d.setContentView(root)
        d.window?.apply {
            setBackgroundDrawable(ColorDrawable(MenuUiArt.BG_VOID))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            // the window shrinks when the keyboard opens, so the message box stays visible
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
        }
        // With the keyboard up there is little height left: fold the side lists and the top bar away.
        root.viewTreeObserver.addOnGlobalLayoutListener {
            val c = root.height in 1 until dp(250f)
            if (c != compact) { compact = c; applyCompact() }
        }
        d.setOnDismissListener {
            handler.removeCallbacksAndMessages(null)
            dialog = null
            onClosed()
        }
        seenList = -1; seenBlocked = -1; seenEpoch = -1; seenSeq = 0L; seenInRoom = false; compact = false
        d.show()
        refresh()
        handler.postDelayed(object : Runnable {
            override fun run() {
                if (dialog?.isShowing != true) return
                refresh()
                handler.postDelayed(this, 250)
            }
        }, 250)
    }

    private fun applyCompact() {
        val v = if (compact) View.GONE else View.VISIBLE
        topBar.visibility = v
        leftCol.visibility = v
        scrollChatToEnd()
    }

    private fun sendChat() {
        val t = input.text.toString()
        if (LobbyRules.cleanOutgoing(t).isEmpty()) return
        if (game.lobbySendChat(t)) input.setText("")
        else game.lobbyModel.addSystem("Not connected - message not sent")
    }

    private fun scrollChatToEnd() { chatScroll.post { chatScroll.fullScroll(View.FOCUS_DOWN) } }

    private fun classLabel(cls: String): String = runCatching { HeroClass.valueOf(cls).label }.getOrDefault(cls.lowercase().replaceFirstChar { it.uppercase() })

    private fun row(text: CharSequence, bg: Int, onClick: (() -> Unit)?): TextView = TextView(act).apply {
        this.text = text
        textSize = 13f
        setTextColor(MenuUiArt.GOLD_TEXT)
        setPadding(dp(8f), dp(8f), dp(8f), dp(8f))
        minHeight = dp(44f)
        gravity = Gravity.CENTER_VERTICAL
        background = roundBg(Color.BLACK, 8f, MenuUiArt.SILVER_RIM_DIM)   // v10.27
        if (onClick != null) setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(3f) }
    }

    private fun rebuildLists() {
        val m = game.lobbyModel
        roomsBox.removeAllViews()
        roomsHeader.text = "ROOMS (" + m.rooms.size + ") - tap one to join"
        if (m.rooms.isEmpty()) {
            roomsBox.addView(row("No rooms yet. Type a code below to start one, then tell friends.", Color.TRANSPARENT, null).apply { setTextColor(Color.argb(180, 0xF4, 0xD0, 0x6F)); textSize = 12f })
        }
        for (r in m.rooms) {
            val mine = r.code == game.lobbyRoomCode()
            val full = !LobbyRules.canJoin(r)
            val label = LobbyRules.roomLine(r) + (if (mine) "   (you)" else "")
            roomsBox.addView(row(label, if (mine) Color.rgb(0x1F, 0x5A, 0x3A) else if (full) Color.rgb(0x33, 0x33, 0x3C) else Color.rgb(0x2A, 0x3A, 0x5A)) {
                if (full && !mine) game.lobbyModel.addSystem("Room " + r.code + " is full") else game.lobbyJoinRoom(r.code)
            })
        }
        playersBox.removeAllViews()
        playersHeader.text = "PLAYERS ONLINE (" + m.online + ") - BLOCK hides their chat"
        for (p in LobbyRules.sortPlayers(m.players)) {
            val me = p.id.isNotEmpty() && p.id == game.lobbyMyId()
            val blocked = !me && game.isBlocked(p.name)
            val shown = p.copy(name = ChatModeration.filter(p.name))
            val line = LobbyRules.playerLine(shown, classLabel(p.cls)) +
                (if (me) "  (you)" else if (blocked) "  (blocked)" else "")
            val canFollow = p.room.isNotEmpty() && !me
            val nameRow = row(line, if (me) Color.rgb(0x1F, 0x5A, 0x3A) else Color.rgb(0x28, 0x28, 0x36), if (canFollow) ({ game.lobbyJoinRoom(p.room) }) else null)
            if (blocked) nameRow.setTextColor(MenuUiArt.SILVER_RIM_DIM)
            if (me) {
                playersBox.addView(nameRow)
            } else {
                val wrap = LinearLayout(act).apply {
                    orientation = LinearLayout.HORIZONTAL; setGravity(Gravity.CENTER_VERTICAL)
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                }
                nameRow.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { bottomMargin = dp(3f); rightMargin = dp(4f) }
                wrap.addView(nameRow)
                wrap.addView(button(if (blocked) "UNBLOCK" else "BLOCK", Color.BLACK) {
                    val now = game.toggleBlocked(p.name)
                    game.lobbyModel.addSystem(
                        if (now) "Blocked " + ChatModeration.filter(p.name) + " - their chat is hidden"
                        else "Unblocked " + ChatModeration.filter(p.name))
                    rebuildLists()
                }.apply { textSize = 11f; minimumWidth = dp(72f) },
                    LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(3f) })
                playersBox.addView(wrap)
            }
        }
        // Blocked list: unblock even when they are offline / not in the lobby.
        val blockedNames = game.blockedNameList()
        val showBlocked = blockedNames.isNotEmpty()
        blockedHeader.visibility = if (showBlocked) View.VISIBLE else View.GONE
        blockedScroll.visibility = if (showBlocked) View.VISIBLE else View.GONE
        blockedBox.removeAllViews()
        if (showBlocked) {
            blockedHeader.text = "BLOCKED (" + blockedNames.size + ") - tap to unblock"
            for (name in blockedNames) {
                blockedBox.addView(row(ChatModeration.filter(name), Color.BLACK) {
                    game.toggleBlocked(name)
                    game.lobbyModel.addSystem("Unblocked " + ChatModeration.filter(name))
                    rebuildLists()
                }.apply { setTextColor(MenuUiArt.SILVER_RIM_DIM) })
            }
        }
    }

    private fun lineText(l: LobbyModel.Line): CharSequence {
        val sb = SpannableStringBuilder()
        if (l.system) {
            sb.append(l.text)
            sb.setSpan(ForegroundColorSpan(Color.rgb(0xF2, 0xA6, 0x33)), 0, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sb.setSpan(StyleSpan(Typeface.ITALIC), 0, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            return sb
        }
        if (l.room.isNotEmpty()) {
            val s = sb.length
            sb.append("[" + l.room + "] ")
            sb.setSpan(ForegroundColorSpan(MenuUiArt.SILVER_RIM), s, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        val s2 = sb.length
        sb.append(ChatModeration.filter(l.name))
        sb.setSpan(ForegroundColorSpan(MenuUiArt.GOLD_TEXT), s2, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        sb.setSpan(StyleSpan(Typeface.BOLD), s2, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        sb.append(": ")
        val s3 = sb.length
        sb.append(ChatModeration.filter(l.text))
        sb.setSpan(ForegroundColorSpan(MenuUiArt.GOLD_TEXT), s3, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return sb
    }

    private fun refresh() {
        val m = game.lobbyModel
        val (txt, col) = game.lobbyStatus()
        statusView.text = txt
        statusView.setTextColor(col)
        val inRoom = game.lobbyInRoom()
        if (inRoom != seenInRoom) { seenInRoom = inRoom; seenList = -1 }
        leaveBtn.visibility = if (inRoom) View.VISIBLE else View.GONE
        if (m.listVersion != seenList) { seenList = m.listVersion; rebuildLists() }
        if (m.chatEpoch != seenEpoch) { seenEpoch = m.chatEpoch; chatBox.removeAllViews(); seenSeq = 0L }
        // Blocking/unblocking redraws the chat so hidden lines vanish at once.
        if (game.blockedVersion != seenBlocked) {
            seenBlocked = game.blockedVersion
            chatBox.removeAllViews(); seenSeq = 0L
            rebuildLists()
        }
        val fresh = m.linesAfter(seenSeq)
        if (fresh.isNotEmpty()) {
            val atEnd = chatScroll.scrollY + chatScroll.height >= chatBox.height - dp(40f)
            for (l in fresh) {
                if (l.system || l.mine || !game.isBlocked(l.name)) {
                    chatBox.addView(TextView(act).apply {
                        text = lineText(l); textSize = 14f
                        setPadding(0, dp(2f), 0, dp(2f))
                    })
                }
                seenSeq = l.seq
            }
            while (chatBox.childCount > LobbyRules.MAX_LINES) chatBox.removeViewAt(0)
            if (atEnd || chatBox.childCount == fresh.size) scrollChatToEnd()
        }
    }
}
