package com.example.businessbot

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.DateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private val prefs by lazy { getSharedPreferences(GameAccessibilityService.PREFS, MODE_PRIVATE) }
    private lateinit var status: TextView
    private lateinit var output: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = TextView(this).apply { text = "Business Bot · Screen Reader"; textSize = 24f; setPadding(20, 28, 20, 16) }
        status = TextView(this).apply { textSize = 15f; setPadding(20, 8, 20, 12) }
        output = TextView(this).apply { textSize = 14f; setPadding(20, 12, 20, 20) }
        val enable = Button(this).apply { text = "Enable Screen Inspection"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } }
        val capture = Button(this).apply { text = "Capture and Read Current Screen"; setOnClickListener {
            val service = GameAccessibilityService.instance
            if (service == null) status.text = "Enable Business Bot Screen Reader in Android Accessibility settings first."
            else { status.text = "Capturing screen and running on-device OCR…"; service.captureAndRead() }
        } }
        val refresh = Button(this).apply { text = "Refresh Recognised Text"; setOnClickListener { refreshResult() } }
        val suggestion = Button(this).apply { text = "Use Suggestion Mode"; setOnClickListener { prefs.edit().putString("mode", "SUGGESTION").apply(); refreshResult() } }
        val auto = Button(this).apply { text = "Select Autonomous Mode (not active yet)"; setOnClickListener { prefs.edit().putString("mode", "AUTONOMOUS").apply(); refreshResult() } }
        val note = TextView(this).apply {
            text = "Privacy: OCR is processed on this phone. This prototype reads visible text only. It does NOT identify every board tile yet and does NOT tap game buttons. Autonomous mode is a saved preference only until recognition and action validation are implemented."
            textSize = 13f; setPadding(20, 18, 20, 20)
        }
        setContentView(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; addView(title); addView(status); addView(enable); addView(capture); addView(refresh); addView(suggestion); addView(auto); addView(output); addView(note) })
        refreshResult()
    }

    override fun onResume() { super.onResume(); refreshResult() }

    private fun refreshResult() {
        val mode = prefs.getString("mode", "SUGGESTION") ?: "SUGGESTION"
        status.text = "Mode: $mode\nScreen service: ${if (GameAccessibilityService.instance != null) "CONNECTED" else "NOT ENABLED"}"
        val text = prefs.getString("ocr_text", "No screen captured yet.") ?: "No screen captured yet."
        val time = prefs.getLong("capture_time", 0L)
        val error = prefs.getString("last_error", "") ?: ""
        val stamp = if (time > 0) DateFormat.getDateTimeInstance().format(Date(time)) else "—"
        output.text = "Last capture: $stamp\n${if (error.isNotBlank()) "Status: $error\n\n" else ""}RECOGNISED TEXT\n\n$text"
    }
}
