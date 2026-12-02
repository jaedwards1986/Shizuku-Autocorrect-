package com.shizuku.autoconnect

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var detail: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun buildScreen() {
        val background = Color.rgb(10, 18, 32)
        val panel = Color.rgb(19, 32, 51)
        val accent = Color.rgb(37, 190, 190)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 34, 24, 24)
            setBackgroundColor(background)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val title = TextView(this).apply {
            text = "SHIZUKU AUTOCONNECT"
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 8)
        }
        status = TextView(this).apply {
            textSize = 20f
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(12, 26, 12, 8)
        }
        detail = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(12, 8, 12, 24)
        }
        content.addView(title)
        content.addView(status)
        content.addView(detail)

        content.addView(actionButton("Open Shizuku", accent) {
            openShizuku()
        })
        content.addView(actionButton("Open Wireless Debugging", accent) {
            try {
                startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        })
        content.addView(actionButton("Open Developer Options", accent) {
            try {
                startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        })
        content.addView(actionButton("Check Connection", panel) {
            refreshStatus()
        })

        val note = TextView(this).apply {
            text = "First-time setup: enable Developer options and Wireless debugging, then start Shizuku using its Pairing or Start method. Android does not allow a normal app to silently start the ADB service. Once Shizuku is running, this app detects the connection automatically when you return."
            textSize = 13f
            setTextColor(Color.rgb(175, 190, 207))
            setPadding(12, 28, 12, 12)
        }
        content.addView(note)
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun actionButton(label: String, color: Int, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(color)
            isAllCaps = false
            textSize = 16f
            setPadding(12, 12, 12, 12)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 8, 0, 8)
            layoutParams = params
            setOnClickListener { action() }
        }
    }

    private fun openShizuku() {
        val launch = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
        if (launch != null) {
            startActivity(launch)
        } else {
            val market = Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/"))
            startActivity(market)
        }
    }

    private fun refreshStatus() {
        val connected = try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
        if (connected) {
            status.text = "CONNECTED"
            detail.text = "Shizuku service is running and available to this app."
        } else {
            status.text = "NOT CONNECTED"
            detail.text = "Start Shizuku, then return here and tap Check Connection."
        }
    }
}
