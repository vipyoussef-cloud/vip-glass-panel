// app/src/main/java/com/oneui/glasspanel/MainActivity.kt
package com.oneui.glasspanel

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.SeekBar

class MainActivity : Activity() {
    private var isRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnToggle = findViewById<Button>(R.id.btnToggle)
        val seekAlpha = findViewById<SeekBar>(R.id.seekAlpha)

        btnToggle.setOnClickListener {
            if (!checkOverlayPermission()) return@setOnClickListener
            val intent = Intent(this, GlassOverlayService::class.java)
            if (!isRunning) {
                intent.putExtra("alpha", seekAlpha.progress)
                startService(intent)
                btnToggle.text = "إيقاف الطبقة الزجاجية"
                isRunning = true
            } else {
                stopService(intent)
                btnToggle.text = "تفعيل الطبقة الزجاجية"
                isRunning = false
            }
        }

        seekAlpha.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (isRunning) {
                    val intent = Intent(this@MainActivity, GlassOverlayService::class.java)
                    intent.putExtra("alpha", progress)
                    startService(intent)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun checkOverlayPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            return false
        }
        return true
    }
}
