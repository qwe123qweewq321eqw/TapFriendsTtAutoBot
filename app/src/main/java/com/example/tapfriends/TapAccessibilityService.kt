package com.example.tapfriends

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent

/**
 * Safe alpha scaffold.
 * It intentionally does NOT tap anything yet. The supplied screenshots show examples,
 * but not enough independent samples to build a reliable detector that can safely
 * distinguish every moving target from hazards on every frame.
 */
class TapAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var busy = false

    private val loop = object : Runnable {
        override fun run() {
            val enabled = getSharedPreferences("bot", MODE_PRIVATE).getBoolean("enabled", false)
            if (enabled && Build.VERSION.SDK_INT >= 30 && !busy) {
                busy = true
                takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
                    override fun onSuccess(screenshot: ScreenshotResult) {
                        try {
                            val buffer = screenshot.hardwareBuffer
                            val bitmap = Bitmap.wrapHardwareBuffer(buffer, screenshot.colorSpace)
                            buffer.close()
                            if (bitmap != null) {
                                // TODO: run validated template/object detection here.
                                // Fail-closed: no taps until confidence and hazard checks are implemented.
                                bitmap.recycle()
                            }
                        } catch (_: Exception) {
                        } finally {
                            busy = false
                        }
                    }
                    override fun onFailure(errorCode: Int) { busy = false }
                })
            }
            handler.postDelayed(this, 350)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.post(loop)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { handler.removeCallbacks(loop) }

    override fun onDestroy() {
        handler.removeCallbacks(loop)
        super.onDestroy()
    }
}
