package com.cybergamehub

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ActivityInfo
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
    private val bg = Color.rgb(5, 9, 22)
    private val panel = Color.rgb(17, 27, 48)
    private val blue = Color.rgb(0, 145, 255)
    private val muted = Color.rgb(157, 174, 201)
    private val white = Color.WHITE
    private var page = "HOME"
    private var selectedIndex = 0
    private var packages: List<String> = emptyList()
    private lateinit var root: LinearLayout
    private lateinit var body: LinearLayout
    private lateinit var status: TextView
    private lateinit var heroTitle: TextView
    private lateinit var heroSubtitle: TextView
    private lateinit var heroIcon: ImageView
    private lateinit var carousel: LinearLayout
    private lateinit var liveInput: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildShell()
        showHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()
    private fun lp(w: Int, h: Int, weight: Float = 0f) = LinearLayout.LayoutParams(w, h, weight)
    private fun shape(color: Int, radius: Int = 16, stroke: Int = 0) =
        GradientDrawable().apply {
            setColor(color); cornerRadius = dp(radius).toFloat()
            if (stroke != 0) setStroke(dp(2), stroke)
        }
    private fun gradient(a: Int, b: Int) =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(a, b)).apply {
            cornerRadius = dp(22).toFloat()
        }
    private fun txt(value: String, size: Float, color: Int = white, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    private fun buildShell() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(8), dp(18), dp(8))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(txt("CYBERGAME HUB", 18f, white, true))
        brand.addView(txt("YOUR PERSONAL GAMING SPACE", 8f, blue, true))
        header.addView(brand, lp(0, -2, 1f))
        header.addView(nav("DISCOVER") { showHome() })
        header.addView(View(this), lp(dp(8), 1))
        header.addView(nav("CONTROLLER") { showGamepad() })
        header.addView(View(this), lp(dp(8), 1))
        header.addView(nav("＋ ADD GAME") { showAppPicker() })
        root.addView(header, lp(-1, dp(54)))
        status = txt("●  SYSTEM READY", 9f, muted, true).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), 0, 0, dp(4))
        }
        root.addView(status, lp(-1, dp(24)))
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(body, lp(-1, 0, 1f))
        setContentView(root)
    }

    private fun nav(value: String, action: () -> Unit) = txt(value, 9f, white, true).apply {
        gravity = Gravity.CENTER
        setPadding(dp(13), dp(10), dp(13), dp(10))
        background = shape(Color.rgb(22, 39, 65), 12, Color.rgb(43, 75, 116))
        isFocusable = true; isClickable = true; setOnClickListener { action() }
    }

    private fun showHome() {
        page = "HOME"; body.removeAllViews()
        packages = (prefs.getStringSet("apps", emptySet()) ?: emptySet()).toList().sorted()
        if (selectedIndex >= packages.size) selectedIndex = (packages.size - 1).coerceAtLeast(0)

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
        }
        val feature = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(22), dp(15), dp(22), dp(15))
            background = gradient(Color.rgb(10, 72, 137), Color.rgb(35, 29, 91))
        }
        val copy = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL
        }
        copy.addView(txt("WELCOME BACK, PLAYER", 9f, Color.rgb(183, 220, 255), true))
        heroTitle = txt("READY TO PLAY?", 25f, white, true).apply { setPadding(0, dp(7), 0, dp(5)) }
        copy.addView(heroTitle)
        heroSubtitle = txt("Your games. One place. Let's play.", 11f, Color.rgb(222, 235, 255))
        copy.addView(heroSubtitle)
        copy.addView(txt("▶   PLAY NOW", 10f, white, true).apply {
            gravity = Gravity.CENTER; setPadding(dp(17), dp(11), dp(17), dp(11))
            background = shape(blue, 12); isFocusable = true; isClickable = true
            setOnClickListener { launchSelected() }
        }, lp(-2, -2).apply { topMargin = dp(16) })
        feature.addView(copy, lp(0, -1, 1f))
        heroIcon = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageResource(android.R.drawable.ic_media_play)
            setColorFilter(white)
        }
        feature.addView(heroIcon, lp(dp(112), dp(112)))
        main.addView(feature, lp(0, -1, 1.65f))

        val side = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(13), dp(8), dp(13))
        }
        side.addView(txt("YOUR GAMING SPACE", 10f, blue, true))
        side.addView(txt("GAMES LIBRARY", 17f, white, true).apply { setPadding(0, dp(6), 0, dp(4)) })
        side.addView(txt(packages.size.toString() + " INSTALLED APP(S)", 10f, muted, true))
        side.addView(txt("Select a game below with your controller or touch.", 10f, muted).apply {
            setPadding(0, dp(9), 0, 0)
        })
        side.addView(nav("⌘  CONTROLLER SETUP") { showGamepad() }, lp(-2, -2).apply { topMargin = dp(13) })
        main.addView(side, lp(0, -1, 1f))
        body.addView(main, lp(-1, 0, 1f))

        val libraryHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(8), dp(2), dp(5))
        }
        libraryHeader.addView(txt("YOUR GAMES", 11f, white, true), lp(0, -2, 1f))
        libraryHeader.addView(txt("←  →  SELECT     •     A / ENTER  PLAY", 8f, muted, true))
        body.addView(libraryHeader, lp(-1, dp(28)))
        val scroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false; clipToPadding = false
        }
        carousel = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        scroll.addView(carousel)
        body.addView(scroll, lp(-1, dp(116)))
        buildCarousel()
        updateHero()
        status.text = "●  " + packages.size + " GAMES IN LIBRARY  •  BLUETOOTH / USB GAMEPAD READY"
    }

    private fun buildCarousel() {
        carousel.removeAllViews()
        packages.forEachIndexed { index, pkg ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                setPadding(dp(10), dp(7), dp(10), dp(7))
                background = shape(
                    if (index == selectedIndex) Color.rgb(20, 55, 91) else panel,
                    14, if (index == selectedIndex) blue else Color.rgb(35, 50, 75)
                )
                isFocusable = true; isClickable = true
                setOnClickListener { selectedIndex = index; refreshSelection() }
            }
            val icon = ImageView(this).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                try { setImageDrawable(packageManager.getApplicationIcon(pkg)) }
                catch (_: Exception) { setImageResource(android.R.drawable.sym_def_app_icon) }
            }
            card.addView(icon, lp(dp(49), dp(49)))
            val name = try {
                packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
            } catch (_: Exception) { pkg.substringAfterLast(".") }
            card.addView(txt(name, 9f, white, true).apply {
                gravity = Gravity.CENTER; maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }, lp(dp(112), dp(23)))
            carousel.addView(card, lp(dp(132), dp(106)).apply { rightMargin = dp(9) })
        }
        val add = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            background = shape(Color.rgb(13, 25, 44), 14, Color.rgb(0, 112, 205))
            isFocusable = true; isClickable = true; setOnClickListener { showAppPicker() }
        }
        add.addView(txt("＋", 30f, blue, true))
        add.addView(txt("ADD GAME", 9f, white, true))
        carousel.addView(add, lp(dp(132), dp(106)))
    }

    private fun refreshSelection() {
        buildCarousel(); updateHero()
        if (selectedIndex in 0 until carousel.childCount) carousel.getChildAt(selectedIndex).requestFocus()
    }

    private fun updateHero() {
        if (packages.isEmpty()) {
            heroTitle.text = "READY TO PLAY?"
            heroSubtitle.text = "Add your Android games to build your library."
            heroIcon.setImageResource(android.R.drawable.ic_media_play)
            heroIcon.setColorFilter(white)
        } else {
            val pkg = packages[selectedIndex]
            try {
                val info = packageManager.getApplicationInfo(pkg, 0)
                heroTitle.text = packageManager.getApplicationLabel(info).toString()
                heroSubtitle.text = "Selected game  •  Press PLAY NOW or A to launch"
                heroIcon.clearColorFilter()
                heroIcon.setImageDrawable(packageManager.getApplicationIcon(info))
            } catch (_: Exception) { heroTitle.text = "YOUR SELECTED GAME"; heroSubtitle.text = pkg }
        }
    }

    private fun launchSelected() {
        if (packages.isEmpty()) { showAppPicker(); return }
        val intent = packageManager.getLaunchIntentForPackage(packages[selectedIndex])
        if (intent != null) startActivity(intent) else toast("Game tidak bisa dibuka.")
    }

    private fun showAppPicker() {
        val pm = packageManager
        val apps = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), PackageManager.MATCH_ALL
        ).sortedBy { it.loadLabel(pm).toString().lowercase() }
        val names = apps.map { it.loadLabel(pm).toString() }.toTypedArray()
        val pkgs = apps.map { it.activityInfo.packageName }
        AlertDialog.Builder(this).setTitle("ADD GAME TO LIBRARY").setItems(names) { _, which ->
            val set = (prefs.getStringSet("apps", emptySet()) ?: emptySet()).toMutableSet()
            set.add(pkgs[which]); prefs.edit().putStringSet("apps", set).apply(); showHome()
        }.setNegativeButton("CANCEL", null).show()
    }

    private fun showGamepad() {
        page = "GAMEPAD"; body.removeAllViews()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(25), dp(15), dp(15), dp(15))
            background = gradient(Color.rgb(9, 65, 119), Color.rgb(25, 27, 70))
        }
        left.addView(txt("CYBERGAME HUB", 10f, Color.rgb(185, 220, 255), true))
        left.addView(txt("CONTROLLER\nCENTER", 27f, white, true).apply { setPadding(0, dp(8), 0, dp(8)) })
        left.addView(txt("Bluetooth & USB OTG support", 11f, muted))
        left.addView(nav("←  BACK TO LIBRARY") { showHome() }, lp(-2, -2).apply { topMargin = dp(17) })
        row.addView(left, lp(0, -1, 1f))
        val right = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(12), dp(8), dp(8))
        }
        right.addView(txt("CONNECTED CONTROLLERS", 12f, blue, true))
        val devices = mutableListOf<InputDevice>()
        for (deviceId in InputDevice.getDeviceIds()) {
            val device: InputDevice? = InputDevice.getDevice(deviceId)
            if (device != null &&
                (device.supportsSource(InputDevice.SOURCE_GAMEPAD) ||
                 device.supportsSource(InputDevice.SOURCE_JOYSTICK))) {
                devices.add(device)
            }
        }
        val deviceText = if (devices.isEmpty()) "No gamepad detected.\nPair Bluetooth or connect USB OTG."
            else devices.joinToString("\n") { "●  " + it.name }
        right.addView(txt(deviceText, 12f, white, true).apply {
            setPadding(dp(14), dp(13), dp(14), dp(13)); background = shape(panel, 14, Color.rgb(42, 63, 92))
        }, lp(-1, -2).apply { topMargin = dp(8) })
        right.addView(txt("LIVE BUTTON TEST", 11f, blue, true).apply { setPadding(0, dp(14), 0, dp(7)) })
        liveInput = txt("Press any controller button…", 13f, white, true).apply {
            gravity = Gravity.CENTER; background = shape(Color.rgb(9, 24, 43), 14, blue)
        }
        right.addView(liveInput, lp(-1, 0, 1f))
        row.addView(right, lp(0, -1, 1.2f))
        body.addView(row, lp(-1, -1))
        status.text = "●  CONTROLLER DIAGNOSTICS  •  " + devices.size + " DEVICE(S) DETECTED"
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && page == "HOME") {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    if (packages.isNotEmpty()) { selectedIndex = (selectedIndex - 1).coerceAtLeast(0); refreshSelection() }
                    return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (packages.isNotEmpty()) { selectedIndex = (selectedIndex + 1).coerceAtMost(packages.lastIndex); refreshSelection() }
                    return true
                }
                KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_CENTER -> {
                    launchSelected(); return true
                }
                KeyEvent.KEYCODE_BUTTON_Y -> { showAppPicker(); return true }
            }
        }
        if (page == "GAMEPAD" && event.source and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD) {
            liveInput.text = (if (event.action == KeyEvent.ACTION_DOWN) "PRESSED  •  " else "RELEASED  •  ") +
                KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (page == "GAMEPAD" && event.source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK &&
            event.action == MotionEvent.ACTION_MOVE) {
            liveInput.text = "LEFT  " + axis(event, MotionEvent.AXIS_X) + " / " + axis(event, MotionEvent.AXIS_Y) +
                "\nRIGHT  " + axis(event, MotionEvent.AXIS_Z) + " / " + axis(event, MotionEvent.AXIS_RZ)
            return true
        }
        return super.onGenericMotionEvent(event)
    }

    private fun axis(event: MotionEvent, axis: Int) = "%.2f".format(event.getAxisValue(axis))
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
