package com.vortex.mmorpg

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout

class MainActivity : Activity(), GameView.NameInputHost, GameView.OnlineHost {
    private lateinit var gameView: GameView
    private lateinit var nameBox: LinearLayout
    private lateinit var nameEdit: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val root = FrameLayout(this)
        gameView = GameView(this)
        gameView.nameHost = this
        gameView.onlineHost = this
        root.addView(gameView, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Name entry overlay: shown only on the name step. A real
        // text field, so the keyboard works properly.
        nameBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.argb(245, 0, 0, 0))   // v10.27
            setPadding(48, 40, 48, 40)
            visibility = View.GONE
        }
        nameEdit = EditText(this).apply {
            hint = "Character's name"
            setTextColor(MenuUiArt.GOLD_TEXT)
            setHintTextColor(Color.argb(160, 0xC0, 0xC8, 0xD4))
            textSize = 26f
            filters = arrayOf(InputFilter.LengthFilter(12))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            imeOptions = EditorInfo.IME_ACTION_DONE
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    confirmName()
                    true
                } else false
            }
        }
        val doneBtn = Button(this).apply {
            text = "DONE"
            setOnClickListener { confirmName() }
        }
        nameBox.addView(nameEdit, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        nameBox.addView(doneBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 24 })
        val boxWidth = (resources.displayMetrics.widthPixels * 0.7f).toInt()
        root.addView(nameBox, FrameLayout.LayoutParams(boxWidth,
            FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))

        setContentView(root)
        hideSystemUi()
        // Play build: no in-game patcher/update check — Google Play handles updates.
    }

    private fun confirmName() {
        val name = nameEdit.text.toString()
        hideNameInput()
        gameView.confirmName(name)
    }

    override fun showNameInput(prefill: String) {
        nameEdit.setText(prefill)
        nameEdit.setSelection(nameEdit.text.length)
        nameBox.visibility = View.VISIBLE
        nameEdit.requestFocus()
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(nameEdit, InputMethodManager.SHOW_IMPLICIT)
    }

    override fun hideNameInput() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(nameEdit.windowToken, 0)
        nameBox.visibility = View.GONE
    }

    // ---- v7.49 online mode: the server box and the chat box ----

    private fun field(hint: String, value: String, max: Int, type: Int): EditText = EditText(this).apply {
        this.hint = hint
        setText(value)
        setSingleLine(true)
        textSize = 18f
        filters = arrayOf(InputFilter.LengthFilter(max))
        inputType = type
    }

    private fun label(text: String) = android.widget.TextView(this).apply {
        this.text = text
        textSize = 14f
        setPadding(0, 18, 0, 0)
    }

    override fun showOnlineDialog(url: String, room: String, name: String, online: Boolean) {
        // v7.72: the server is built in; the address box only shows under "Change server (advanced)".
        val custom = !OnlineServerRules.isDefault(url)
        var advancedOn = custom
        val urlEdit = field(OnlineServerRules.DEFAULT_URL, if (custom) url else OnlineServerRules.DEFAULT_URL, 200,
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI)
        val roomEdit = field("Room code, e.g. FRIENDS", room, 16,
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS)
        val nameEdit2 = field("Hero name", name, 12,
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        val serverBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (custom) android.view.View.VISIBLE else android.view.View.GONE
            addView(label("Server address (leave as is unless you run your own)"))
            addView(urlEdit)
            addView(android.widget.Button(this@MainActivity).apply {
                text = "USE BUILT-IN SERVER"
                setOnClickListener { urlEdit.setText(OnlineServerRules.DEFAULT_URL) }
            })
        }
        val advanced = android.widget.CheckBox(this).apply {
            text = "Change server (advanced)"
            isChecked = custom
            setOnCheckedChangeListener { _, on ->
                advancedOn = on
                serverBox.visibility = if (on) android.view.View.VISIBLE else android.view.View.GONE
                if (!on) urlEdit.setText(OnlineServerRules.DEFAULT_URL)
            }
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 8, 48, 0)
            addView(label("Uses the built-in Vortex server. Pick a room code, or leave it empty to open the lobby."))
            addView(label(OnlineServerRules.WAKE_HINT))
            addView(label("Room code (friends use the same one)"))
            addView(roomEdit)
            addView(label("Name others see"))
            addView(nameEdit2)
            addView(advanced)
            addView(serverBox)
        }
        val b = AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle(if (online) "Online - connected" else "Play online")
            .setView(android.widget.ScrollView(this).apply { addView(box) })
            .setPositiveButton(if (online) "RECONNECT" else "CONNECT") { _, _ ->
                gameView.onlineConnect(if (advancedOn) urlEdit.text.toString() else OnlineServerRules.DEFAULT_URL, roomEdit.text.toString(), nameEdit2.text.toString())
            }
            .setNegativeButton("CANCEL", null)
        if (online) b.setNeutralButton("DISCONNECT") { _, _ -> gameView.onlineDisconnect() }
        val d = b.create()
        d.setOnDismissListener { hideSystemUi() }
        d.show()
    }

    // ---- v8.00 online lobby ----
    private var lobbyDialog: LobbyDialog? = null

    override fun showLobby() {
        val cur = lobbyDialog
        if (cur != null && cur.isShowing()) return
        val ld = LobbyDialog(this, gameView) { hideSystemUi() }
        lobbyDialog = ld
        ld.show()
    }

    override fun closeLobby() {
        lobbyDialog?.dismiss()
    }

    override fun showNote(text: String) {
        android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_LONG).show()
    }

    override fun showChatInput() {
        val edit = field("Say something", "", 120,
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES).apply {
            imeOptions = EditorInfo.IME_ACTION_SEND
        }
        val wrap = FrameLayout(this).apply { setPadding(48, 16, 48, 0); addView(edit) }
        val d = AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Chat")
            .setView(wrap)
            .setPositiveButton("SEND") { _, _ -> gameView.onlineChat(edit.text.toString()) }
            .setNeutralButton("BLOCK / MUTE") { _, _ -> showBlockDialog() }
            .setNegativeButton("CANCEL", null)
            .create()
        edit.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                gameView.onlineChat(edit.text.toString())
                d.dismiss()
                true
            } else false
        }
        d.setOnDismissListener { hideSystemUi() }
        d.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        d.show()
        edit.requestFocus()
    }

    /** Block/mute players in this room, or unblock. Also in the lobby list. */
    private fun showBlockDialog() {
        val names = (gameView.roomPlayerNames() + gameView.blockedNameList())
            .distinctBy { ChatModeration.nameKey(it) }
            .sortedBy { it.lowercase() }
        val b = AlertDialog.Builder(this)
            .setTitle("Block / mute")
        if (names.isEmpty()) {
            b.setMessage("No other players in this room, and nobody is blocked. " +
                "You can also block players from the lobby player list. " +
                "Blocked players' chat is hidden; the block is saved on this phone.")
                .setPositiveButton("OK", null)
        } else {
            val items = names.map {
                (if (gameView.isBlocked(it)) "✓ Blocked: " else "Block: ") + ChatModeration.filter(it)
            }.toTypedArray()
            b.setItems(items) { _, which ->
                val now = gameView.toggleBlocked(names[which])
                android.widget.Toast.makeText(this,
                    if (now) "Blocked " + ChatModeration.filter(names[which]) + " - their chat is hidden"
                    else "Unblocked " + ChatModeration.filter(names[which]),
                    android.widget.Toast.LENGTH_SHORT).show()
                showBlockDialog()
            }.setNegativeButton("CLOSE", null)
        }
        val d = b.create()
        d.setOnDismissListener { hideSystemUi() }
        d.show()
    }

    override fun onResume() {
        super.onResume()
        hideSystemUi()
        gameView.resumeGame()
    }

    override fun onDestroy() {
        lobbyDialog?.dismiss()
        super.onDestroy()
    }

    override fun onPause() {
        super.onPause()
        gameView.pauseGame()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }

    private fun hideSystemUi() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            // Android 11+: edge-to-edge is the default, and the
            // old systemUiVisibility flags are deprecated. Hide
            // the system bars with the modern controller; they
            // reappear briefly on swipe and hide again, the same
            // as the old immersive-sticky mode.
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let { controller ->
                controller.hide(android.view.WindowInsets.Type.systemBars())
                controller.systemBarsBehavior = android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            // Android 8–10: the old flags are still the way.
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        }
    }
}
