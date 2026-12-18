package com.cybergamehub

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.widget.*
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("hub", MODE_PRIVATE) }
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var status: TextView
    private var page = "HOME"
    private val bg = Color.rgb(5, 9, 20)
    private val panel = Color.rgb(17, 25, 43)
    private val blue = Color.rgb(0, 155, 255)
    private val muted = Color.rgb(155, 171, 195)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildShell()
        showHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()
    private fun rounded(color: Int, radius: Int = 18, stroke: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color); cornerRadius = dp(radius).toFloat()
            if (stroke != 0) setStroke(dp(1), stroke)
        }
    private fun gradient(a: Int, b: Int, radius: Int = 22) =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(a, b)).apply {
            cornerRadius = dp(radius).toFloat()
        }
    private fun label(text: String, size: Float, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    private fun buildShell() {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(22), dp(18), dp(22), dp(10))
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(label("CYBERGAME", 19f, white, true))
        brand.addView(label("H U B   •   GAMING SPACE", 9f, blue, true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(navChip("HOME") { showHome() })
        header.addView(View(this), LinearLayout.LayoutParams(dp(8), 1))
        header.addView(navChip("GAMEPAD") { showGamepad() })
        root.addView(header)
        status = label("●  SYSTEM ONLINE     ANDROID GAMING HUB", 10f, muted, true).apply {
            setPadding(dp(22), dp(7), dp(22), dp(12))
        }
        root.addView(status)
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(8), dp(18), dp(26))
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val footer = LinearLayout(this).apply {
            gravity = Gravity.CENTER; setPadding(dp(12), dp(10), dp(12), dp(12))
            setBackgroundColor(Color.rgb(9, 15, 28))
        }
        footer.addView(label("◉  YOUR CONSOLE. YOUR GAMES. YOUR SPACE.", 9f, muted, true))
        root.addView(footer)
        setContentView(root)
    }

    private fun navChip(text: String, action: () -> Unit): TextView =
        label(text, 10f, white, true).apply {
            gravity = Gravity.CENTER; setPadding(dp(13), dp(10), dp(13), dp(10))
            background = rounded(Color.rgb(25, 42, 68), 12, Color.rgb(40, 75, 115))
            isFocusable = true; isClickable = true; setOnClickListener { action() }
        }

    private fun section(text: String, subtitle: String? = null) {
        content.addView(label(text, 17f, white, true).apply { setPadding(dp(3), dp(19), dp(3), dp(5)) })
        if (subtitle != null) content.addView(label(subtitle, 11f, muted).apply {
            setPadding(dp(3), 0, dp(3), dp(10))
        })
    }

    private fun actionTile(icon: String, title: String, detail: String, action: () -> Unit) {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(14), dp(15), dp(14))
            background = rounded(panel, 17, Color.rgb(35, 54, 82))
            isFocusable = true; isClickable = true; setOnClickListener { action() }
        }
        tile.addView(label(icon, 24f, blue, true))
        tile.addView(label(title, 13f, white, true).apply { setPadding(0, dp(8), 0, dp(3)) })
        tile.addView(label(detail, 10f, muted))
        content.addView(tile, LinearLayout.LayoutParams(-1, dp(105)).apply { bottomMargin = dp(10) })
    }

    private fun showHome() {
        page = "HOME"; content.removeAllViews()
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(21), dp(23), dp(21), dp(22))
            background = gradient(Color.rgb(12, 72, 133), Color.rgb(34, 25, 91))
        }
        hero.addView(label("WELCOME TO YOUR", 10f, Color.rgb(190, 225, 255), true))
        hero.addView(label("GAMING UNIVERSE", 25f, white, true).apply { setPadding(0, dp(4), 0, dp(5)) })
        hero.addView(label("All your Android games, together in one place.", 11f, Color.rgb(220, 232, 250)))
        hero.addView(label("＋   ADD YOUR FIRST GAME", 11f, white, true).apply {
            gravity = Gravity.CENTER; setPadding(dp(15), dp(12), dp(15), dp(12))
            background = rounded(Color.rgb(0, 135, 235), 12)
            isFocusable = true; isClickable = true; setOnClickListener { showAppPicker() }
        }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(18) })
        content.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })

        section("MY GAME LIBRARY", "Your installed games and apps appear here.")
        val selected = prefs.getStringSet("apps", emptySet())?.toList()?.sorted() ?: emptyList()
        if (selected.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                setPadding(dp(18), dp(22), dp(18), dp(22))
                background = rounded(Color.rgb(12, 19, 33), 17, Color.rgb(35, 54, 82))
            }
            empty.addView(label("🎮", 34f))
            empty.addView(label("YOUR LIBRARY IS EMPTY", 13f, white, true).apply { setPadding(0, dp(10), 0, dp(5)) })
            empty.addView(label("Tap the blue button above to add games.", 10f, muted))
            content.addView(empty, LinearLayout.LayoutParams(-1, -2))
        } else {
            selected.forEach { pkg ->
                try {
                    val info = packageManager.getApplicationInfo(pkg, 0)
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                        setPadding(dp(13), dp(11), dp(13), dp(11)); background = rounded(panel, 15)
                        isFocusable = true; isClickable = true
                        setOnClickListener {
                            packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) }
                                ?: toast("Aplikasi tidak dapat dibuka.")
                        }
                    }
                    val icon = ImageView(this).apply {
                        setImageDrawable(packageManager.getApplicationIcon(info)); scaleType = ImageView.ScaleType.FIT_CENTER
                    }
                    row.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
                    val names = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
                    names.addView(label(packageManager.getApplicationLabel(info).toString(), 14f, white, true))
                    names.addView(label("TAP TO PLAY", 9f, blue, true).apply { setPadding(0, dp(3), 0, 0) })
                    row.addView(names, LinearLayout.LayoutParams(0, -2, 1f))
                    row.addView(label("▶", 17f, blue, true))
                    content.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
                } catch (_: Exception) { }
            }
        }

        section("QUICK ACCESS", "Manage your gaming setup.")
        actionTile("＋", "ADD GAMES & APPS", "Choose from apps installed on this phone.") { showAppPicker() }
        actionTile("⌘", "CONTROLLER CENTER", "Bluetooth and USB OTG gamepad diagnostics.") { showGamepad() }
        actionTile("⌂", "SET AS DEFAULT LAUNCHER", "Use Cybergame Hub as your Android Home app.") {
            try { startActivity(Intent("android.settings.HOME_SETTINGS")) }
            catch (_: Exception) { toast("Buka Pengaturan > Aplikasi default > Aplikasi Home.") }
        }
        status.text = "●  HOME     •     ${selected.size} APP(S) IN LIBRARY"
    }

    private fun showAppPicker() {
        val pm = packageManager
        val apps = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), PackageManager.MATCH_ALL
        ).sortedBy { it.loadLabel(pm).toString().lowercase() }
        val names = apps.map { it.loadLabel(pm).toString() }.toTypedArray()
        val pkgs = apps.map { it.activityInfo.packageName }
        AlertDialog.Builder(this).setTitle("ADD TO GAME LIBRARY").setItems(names) { _, which ->
            val set = (prefs.getStringSet("apps", emptySet()) ?: emptySet()).toMutableSet()
            set.add(pkgs[which]); prefs.edit().putStringSet("apps", set).apply(); showHome()
        }.setNegativeButton("CANCEL", null).show()
    }

    private fun showGamepad() {
        page = "GAMEPAD"; content.removeAllViews()
        section("CONTROLLER CENTER", "Connect a Bluetooth controller or USB OTG gamepad.")
        actionTile("◉", "CONNECTION STATUS", "Android input device detection") {}
        val deviceNames = InputDevice.getDeviceIds().map { deviceId -> InputDevice.getDevice(deviceId) }
            .filterNotNull()
            .filter { device -> device.supportsSource(InputDevice.SOURCE_GAMEPAD) || device.supportsSource(InputDevice.SOURCE_JOYSTICK) }
            .joinToString("\n") { "• ${it.name}  |  ID ${it.id}" }
        actionTile("⌘", "CONNECTED DEVICES", if (deviceNames.isBlank()) "No controller detected yet." else deviceNames) {}
        actionTile("✥", "BUTTON TEST", "A / B / X / Y • L1 / R1 • D-pad • Start / Select") {}
        actionTile("◎", "LIVE INPUT", "Press a button or move an analog stick.") {}
        val live = label("Waiting for controller input…", 14f, blue, true).apply {
            tag = "live"; gravity = Gravity.CENTER; setPadding(dp(12), dp(20), dp(12), dp(20))
            background = rounded(Color.rgb(10, 23, 42), 16, Color.rgb(0, 110, 190))
        }
        content.addView(live, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
        actionTile("〰", "ANALOG STICKS", "Left / right stick and trigger values will appear above.") {}
        actionTile("↩", "BACK TO HOME", "Return to your game library.") { showHome() }
        status.text = "●  CONTROLLER TEST     •     BLUETOOTH / USB"
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (page == "GAMEPAD" && event.source and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD) {
            val key = KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
            updateLive("${if (event.action == KeyEvent.ACTION_DOWN) "PRESSED" else "RELEASED"}  •  $key")
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (page == "GAMEPAD" && event.source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK &&
            event.action == MotionEvent.ACTION_MOVE) {
            updateLive("LX ${axis(event, MotionEvent.AXIS_X)}   LY ${axis(event, MotionEvent.AXIS_Y)}\n" +
                "RX ${axis(event, MotionEvent.AXIS_Z)}   RY ${axis(event, MotionEvent.AXIS_RZ)}\n" +
                "L2 ${axis(event, MotionEvent.AXIS_LTRIGGER)}   R2 ${axis(event, MotionEvent.AXIS_RTRIGGER)}")
            return true
        }
        return super.onGenericMotionEvent(event)
    }

    private fun axis(e: MotionEvent, a: Int) = "%.2f".format(e.getAxisValue(a))
    private fun updateLive(value: String) { content.findViewWithTag<TextView>("live")?.text = value }
    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
}
