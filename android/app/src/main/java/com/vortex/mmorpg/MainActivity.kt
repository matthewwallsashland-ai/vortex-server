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
        checkForUpdate()   // v7.73
    }

    // ---- v7.73: check GitHub Releases for a newer APK, in the background ----
    private var updateChecked = false
    private var updateDialog: AlertDialog? = null
    private var updateDead = false

    private fun installedVersion(): String = try {
        packageManager.getPackageInfo(packageName, 0).versionName ?: ""
    } catch (e: Exception) { "" }

    private fun checkForUpdate() {
        if (updateChecked) return
        updateChecked = true
        val installed = installedVersion()
        Thread {
            val json = try {
                val c = (java.net.URL(UpdateRules.LATEST_URL).openConnection() as java.net.HttpURLConnection)
                try {
                    c.connectTimeout = UpdateRules.TIMEOUT_MS
                    c.readTimeout = UpdateRules.TIMEOUT_MS
                    c.setRequestProperty("Accept", UpdateRules.ACCEPT)
                    c.setRequestProperty("User-Agent", UpdateRules.USER_AGENT)
                    if (c.responseCode != 200) null else c.inputStream.bufferedReader().use { r ->
                        val sb = StringBuilder()
                        val buf = CharArray(8192)
                        while (sb.length < 512_000) { val n = r.read(buf); if (n < 0) break; sb.append(buf, 0, n) }
                        sb.toString()
                    }
                } finally { c.disconnect() }
            } catch (e: Throwable) { null }   // offline, timeout, rate-limited: say nothing
            val rel = UpdateRules.parseRelease(json) ?: return@Thread
            runOnUiThread {
                try {
                    if (isFinishing || updateDead) return@runOnUiThread
                    val prefs = getSharedPreferences("vortex_save", Context.MODE_PRIVATE)
                    if (UpdateRules.shouldPrompt(rel, installed, prefs.getString(UpdateRules.PREF_SKIPPED, null))) showUpdateDialog(rel, installed)
                } catch (e: Throwable) { }
            }
        }.apply { isDaemon = true; name = "vortex-update-check" }.start()
    }

    private fun showUpdateDialog(rel: UpdateRules.Release, installed: String) {
        val notes = rel.body.trim().take(400)
        val d = AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle(UpdateRules.promptText(rel, installed))
            .setMessage(if (notes.isEmpty()) "Tap UPDATE to download the new version, then open it to install." else notes)
            .setPositiveButton("UPDATE") { _, _ -> if (rel.apkUrl != null) downloadAndInstall(rel) else openUpdateUrl(rel.openUrl) }
            .setNegativeButton("LATER", null)
            .setNeutralButton("SKIP THIS VERSION") { _, _ ->
                try { getSharedPreferences("vortex_save", Context.MODE_PRIVATE).edit().putString(UpdateRules.PREF_SKIPPED, rel.tag).apply() } catch (e: Exception) { }
            }
            .create()
        d.setOnDismissListener { hideSystemUi() }
        updateDialog = d
        d.show()
    }

    // ---- v8.72: in-game patcher — download the APK here, then install it ----
    private var installReceiver: android.content.BroadcastReceiver? = null

    private fun downloadAndInstall(rel: UpdateRules.Release) {
        val url = rel.apkUrl ?: return
        val msg = android.widget.TextView(this).apply { text = "Downloading " + UpdateRules.display(rel.tag) + "… 0%"; textSize = 18f; setPadding(48, 32, 48, 32) }
        val dlg = AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Patching Vortex").setView(msg).setCancelable(false).create()
        dlg.show()
        Thread {
            try {
                val c = (java.net.URL(url).openConnection() as java.net.HttpURLConnection)
                c.connectTimeout = 15000; c.readTimeout = 30000
                c.setRequestProperty("User-Agent", UpdateRules.USER_AGENT)
                val total = c.contentLength.toLong()
                val bytes = java.io.ByteArrayOutputStream()
                c.inputStream.use { input ->
                    val buf = ByteArray(65536); var done = 0L
                    while (true) {
                        val n = input.read(buf); if (n < 0) break
                        bytes.write(buf, 0, n); done += n
                        if (total > 0) { val pct = (done * 100 / total).toInt()
                            runOnUiThread { msg.text = "Downloading " + UpdateRules.display(rel.tag) + "… " + pct + "%" } }
                    }
                }
                c.disconnect()
                val apk = bytes.toByteArray()
                runOnUiThread { msg.text = "Installing… tap Install when Android asks." }
                installApk(apk)
                runOnUiThread { dlg.dismiss() }
            } catch (e: Throwable) {
                runOnUiThread {
                    dlg.dismiss()
                    android.widget.Toast.makeText(this, "Patch download failed — opening the release page instead.", android.widget.Toast.LENGTH_LONG).show()
                    openUpdateUrl(rel.openUrl)
                }
            }
        }.apply { isDaemon = true; name = "vortex-patcher" }.start()
    }

    private fun installApk(apk: ByteArray) {
        val installer = packageManager.packageInstaller
        val params = android.content.pm.PackageInstaller.SessionParams(
            android.content.pm.PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            session.openWrite("vortex-update.apk", 0, apk.size.toLong()).use { out ->
                out.write(apk); session.fsync(out)
            }
            val action = packageName + ".INSTALL_DONE"
            if (installReceiver == null) {
                installReceiver = object : android.content.BroadcastReceiver() {
                    override fun onReceive(ctx: Context, intent: android.content.Intent) {
                        when (intent.getIntExtra(android.content.pm.PackageInstaller.EXTRA_STATUS, -1)) {
                            android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                                val confirm = intent.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)
                                if (confirm != null) try { startActivity(confirm.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (e: Throwable) { }
                            }
                            android.content.pm.PackageInstaller.STATUS_SUCCESS ->
                                android.widget.Toast.makeText(ctx, "Vortex updated!", android.widget.Toast.LENGTH_LONG).show()
                            else ->
                                android.widget.Toast.makeText(ctx, "Install didn't finish — you can update from the release page.", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                }
                val filter = android.content.IntentFilter(action)
                if (android.os.Build.VERSION.SDK_INT >= 33) registerReceiver(installReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
                else registerReceiver(installReceiver, filter)
            }
            val pending = android.app.PendingIntent.getBroadcast(
                this, sessionId, android.content.Intent(action).setPackage(packageName),
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_MUTABLE)
            session.commit(pending.intentSender)
        }
    }

    private fun openUpdateUrl(url: String) {
        try {
            startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Throwable) {
            try { android.widget.Toast.makeText(this, "No browser found. Get the update at " + url, android.widget.Toast.LENGTH_LONG).show() } catch (e2: Throwable) { }
        }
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

    override fun onResume() {
        super.onResume()
        hideSystemUi()
        gameView.resumeGame()
    }

    override fun onDestroy() {
        updateDead = true
        try { updateDialog?.dismiss() } catch (e: Exception) { }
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
