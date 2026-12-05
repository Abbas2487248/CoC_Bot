package com.abbas.cocbot

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.text.method.ScrollingMovementMethod
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val captureRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        status = TextView(this).apply {
            text = "CoC Bot Android\n\n1) Enable Accessibility service\n2) Grant screen capture\n3) Start bot"
            textSize = 16f
            movementMethod = ScrollingMovementMethod()
        }
        layout.addView(status, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        layout.addView(button("Enable touch service") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        layout.addView(button("Grant screen capture") { requestCapture() })
        layout.addView(button("Start original bot") { startBot() })
        layout.addView(button("Stop bot") { stopService(Intent(this, BotRunnerService::class.java)); status.append("\nStopped.") })
        setContentView(layout)
        if (!Python.isStarted()) Python.start(AndroidPlatform(this))
    }

    private fun button(label: String, action: () -> Unit) =
        Button(this).apply { text = label; setOnClickListener { action() } }

    private fun requestCapture() {
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(), captureRequest)
    }

    @Deprecated("Deprecated in Android API; kept for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == captureRequest && resultCode == RESULT_OK && data != null) {
            val intent = Intent(this, CaptureService::class.java).apply {
                putExtra(CaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(CaptureService.EXTRA_DATA, data)
            }
            ContextCompat.startForegroundService(this, intent)
            status.append("\nScreen capture permission granted.")
        }
    }

    private fun startBot() {
        if (!CaptureService.isReady()) {
            status.append("\nGrant screen capture first.")
            return
        }
        if (BotAccessibilityService.instance == null) {
            status.append("\nEnable CoC Bot in Android Accessibility settings first.")
            return
        }
        ContextCompat.startForegroundService(this, Intent(this, BotRunnerService::class.java))
        status.append("\nBot service started.")
    }
}
