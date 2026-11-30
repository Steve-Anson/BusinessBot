package com.example.businessbot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.graphics.Bitmap
import android.view.Display
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.atomic.AtomicBoolean

/** Event-driven screen reader. It never performs gestures or clicks. */
class GameAccessibilityService : AccessibilityService() {
    private val busy = AtomicBoolean(false)
    private val recognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    private var lastCaptureAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || Build.VERSION.SDK_INT < 30) return
        val pkg = event.packageName?.toString() ?: return
        // Avoid capturing unrelated apps; user can still manually request a capture from the bot UI.
        if (pkg == packageName) return
        val now = System.currentTimeMillis()
        if (now - lastCaptureAt < 1800L) return
        lastCaptureAt = now
        captureAndRead()
    }

    fun captureAndRead() {
        if (Build.VERSION.SDK_INT < 30 || !busy.compareAndSet(false, true)) return
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(result: ScreenshotResult) {
                val buffer = result.hardwareBuffer
                val bitmap = Bitmap.wrapHardwareBuffer(buffer, result.colorSpace)
                buffer.close()
                if (bitmap == null) { busy.set(false); return }
                runOcr(bitmap)
            }
            override fun onFailure(errorCode: Int) {
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString("last_error", "Screenshot failed (code $errorCode)").apply()
                busy.set(false)
            }
        })
    }

    private fun runOcr(bitmap: Bitmap) {
        recognizer.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { result ->
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString("ocr_text", result.text)
                    .putLong("capture_time", System.currentTimeMillis())
                    .putString("last_error", "")
                    .apply()
            }
            .addOnFailureListener { error ->
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString("last_error", "OCR failed: ${error.localizedMessage}").apply()
            }
            .addOnCompleteListener { bitmap.recycle(); busy.set(false) }
    }

    override fun onInterrupt() { }

    override fun onDestroy() {
        instance = null
        recognizer.close()
        super.onDestroy()
    }

    companion object {
        const val PREFS = "business_bot_state"
        @Volatile var instance: GameAccessibilityService? = null
            private set
    }
}
