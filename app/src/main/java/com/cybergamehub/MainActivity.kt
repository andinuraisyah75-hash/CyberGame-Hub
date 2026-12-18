package com.cybergamehub

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("hub", MODE_PRIVATE) }
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var status: TextView
    private var page = "HOME"
    private val blue = Color.rgb(0, 160, 255)
    private val bg = Color.rgb(7, 12, 25)
    private val panel = Color.rgb(17, 29, 50)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildShell()
        showHome()
    }

    private fun buildShell() {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(22, 24, 22, 18) }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL }
        val logo = TextView(this).apply { text = "CYBERGAME  HUB"; textSize = 22f; setTextColor(white); typeface = android.graphics.Typeface.DEFAULT_BOLD }
        header.addView(logo, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(makeButton("HOME") { showHome() })
        header.addView(makeButton("GAMEPAD") { showGamepad() })
        root.addView(header)
        status = TextView(this).apply { text = "GAMING INTERFACE  •  ANDROID 16 READY"; textSize = 11f; setTextColor(blue); setPadding(0, 16, 0, 16) }
        root.addView(status)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply { text = label; textSize = 11f; setTextColor(white); setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel)); setOnClickListener { action() } }

    private fun title(text: String) {
        content.addView(TextView(this).apply { this.text = text; textSize = 25f; setTextColor(white); typeface = android.graphics.Typeface.DEFAULT_BOLD; setPadding(0, 14, 0, 12) })
    }

    private fun card(name: String, detail: String, action: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(18, 16, 18, 16); setBackgroundColor(panel)
            val t = TextView(this@MainActivity).apply { text = name; textSize = 18f; setTextColor(white); typeface = android.graphics.Typeface.DEFAULT_BOLD }
            val d = TextView(this@MainActivity).apply { text = detail; textSize = 12f; setTextColor(Color.LTGRAY); setPadding(0, 6, 0, 0) }
            addView(t); addView(d); isFocusable = true; isClickable = true; setOnClickListener { action() }
        }
        val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = 12; content.addView(box, lp)
    }

    private fun showHome() {
        page = "HOME"; content.removeAllViews()
        title("Welcome back.")
        card("YOUR GAME LIBRARY", "Launch games and apps from one place.", {}) 
        val selected = prefs.getStringSet("apps", emptySet()) ?: emptySet()
        val pm = packageManager
        selected.forEach { pkg ->
            try {
                val app = pm.getApplicationInfo(pkg, 0)
                val label = pm.getApplicationLabel(app).toString()
                card(label, pkg) {
                    val launch = pm.getLaunchIntentForPackage(pkg)
                    if (launch != null) startActivity(launch) else toast("Aplikasi tidak memiliki launcher activity.")
                }
            } catch (_: Exception) { }
        }
        card("+ ADD APPLICATION", "Pilih aplikasi/game yang sudah terpasang.", { showAppPicker() })
        card("CONTROLLER TEST", "Tes tombol, D-pad, analog, trigger dan koneksi.", { showGamepad() })
        card("SET AS DEFAULT HOME", "Pilih Cybergame Hub sebagai aplikasi Home bawaan.", {
            try { startActivity(Intent("android.settings.HOME_SETTINGS")) } catch (_: Exception) { toast("Buka Pengaturan Android > Aplikasi default > Aplikasi Home.") }
        })
    }

    private fun showAppPicker() {
        val pm = packageManager
        val apps = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), PackageManager.MATCH_ALL)
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
        val names = apps.map { it.loadLabel(pm).toString() }.toTypedArray()
        val pkgs = apps.map { it.activityInfo.packageName }
        AlertDialog.Builder(this).setTitle("Add application")
            .setItems(names) { _, which ->
                val set = (prefs.getStringSet("apps", emptySet()) ?: emptySet()).toMutableSet()
                set.add(pkgs[which]); prefs.edit().putStringSet("apps", set).apply(); showHome()
            }.setNegativeButton("CANCEL", null).show()
    }

    private fun showGamepad() {
        page = "GAMEPAD"; content.removeAllViews()
        title("Controller diagnostics")
        card("INPUT DEVICE", "Hubungkan gamepad Bluetooth atau USB OTG. Android akan mengirim input ke aplikasi.", {})
        val deviceNames = InputDevice.getDeviceIds()
            .map { deviceId -> InputDevice.getDevice(deviceId) }
            .filterNotNull()
            .filter { device -> device.supportsSource(InputDevice.SOURCE_GAMEPAD) || device.supportsSource(InputDevice.SOURCE_JOYSTICK) }
            .joinToString("\n") { device -> "• ${device.name}  |  ID ${device.id}" }
        card("CONNECTED CONTROLLERS", if (deviceNames.isBlank()) "Belum terdeteksi. Tekan tombol gamepad setelah menghubungkan." else deviceNames, {})
        card("BUTTON MAP", "A / B / X / Y  •  L1 / R1  •  L2 / R2\nSTART / SELECT / HOME  •  L3 / R3\nD-PAD: UP / DOWN / LEFT / RIGHT", {})
        card("LIVE INPUT", "Tekan tombol atau gerakkan analog. Nilai yang diterima Android akan tampil di bawah.", {})
        val live = TextView(this).apply { text = "Menunggu input gamepad…"; textSize = 16f; setTextColor(blue); setPadding(12, 18, 12, 18); tag = "live" }
        content.addView(live)
        card("ANALOG STICKS", "Left X/Y dan Right X/Y: rentang normal -1.00 sampai +1.00. Trigger: 0.00 sampai 1.00.", {})
        card("VIBRATION", "Uji getaran belum diaktifkan pada versi awal. Dukungan bergantung pada perangkat dan API kontroler.", {})
        status.text = "CONTROLLER TEST  •  BLUETOOTH / USB INPUT"
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (page == "GAMEPAD" && event.source and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD) {
            val label = KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
            updateLive("${if (event.action == KeyEvent.ACTION_DOWN) "DOWN" else "UP"}  •  $label")
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (page == "GAMEPAD" && event.source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK &&
            event.action == MotionEvent.ACTION_MOVE) {
            val text = "LX ${axis(event, MotionEvent.AXIS_X)}   LY ${axis(event, MotionEvent.AXIS_Y)}\n" +
                "RX ${axis(event, MotionEvent.AXIS_Z)}   RY ${axis(event, MotionEvent.AXIS_RZ)}\n" +
                "L2 ${axis(event, MotionEvent.AXIS_LTRIGGER)}   R2 ${axis(event, MotionEvent.AXIS_RTRIGGER)}"
            updateLive(text)
            return true
        }
        return super.onGenericMotionEvent(event)
    }

    private fun axis(e: MotionEvent, a: Int): String = "%.2f".format(e.getAxisValue(a))
    private fun updateLive(text: String) {
        val v = content.findViewWithTag<TextView>("live")
        v?.text = text
    }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
