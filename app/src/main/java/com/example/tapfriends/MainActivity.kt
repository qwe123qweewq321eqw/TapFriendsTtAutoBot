package com.example.tapfriends

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        val title = TextView(this).apply {
            text = "Tap Friends AutoBot\\n\\nРежим ранней сборки"
            textSize = 23f
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = "Сначала включи службу специальных возможностей. Автонажатия пока отключены: сначала нужно проверить распознавание на реальных кадрах."
            textSize = 16f
            gravity = Gravity.CENTER
        }
        val accessibility = Button(this).apply {
            text = "Открыть специальные возможности"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val status = TextView(this).apply {
            text = if (prefs.getBoolean("enabled", false)) "Сканирование включено" else "Сканирование выключено"
            textSize = 16f
            gravity = Gravity.CENTER
        }
        val toggle = Button(this).apply {
            text = "Включить / выключить сканирование"
            setOnClickListener {
                val next = !prefs.getBoolean("enabled", false)
                prefs.edit().putBoolean("enabled", next).apply()
                status.text = if (next) "Сканирование включено" else "Сканирование выключено"
            }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            addView(title)
            addView(info)
            addView(accessibility)
            addView(toggle)
            addView(status)
        }
        setContentView(layout)
    }
}
