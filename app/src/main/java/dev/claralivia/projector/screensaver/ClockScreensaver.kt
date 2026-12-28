package dev.claralivia.projector.screensaver

import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService
import android.view.View
import dev.claralivia.projector.R
import kotlin.random.Random

/**
 * A large clock and date on black that changes place from time to time. The screen is dimmed while it
 * runs (less LED heat), and the system's own sleep timeout turns a forgotten projector off later.
 */
class ClockScreensaver : DreamService() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var content: View

    private val move = object : Runnable {
        override fun run() {
            moveToRandomSpot()
            handler.postDelayed(this, MOVE_EVERY_MS)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = false
        setContentView(R.layout.screensaver)
        content = findViewById(R.id.screensaverContent)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        content.alpha = 0f
        content.post(move)
    }

    override fun onDreamingStopped() {
        handler.removeCallbacks(move)
        super.onDreamingStopped()
    }

    /** Fade out, jump somewhere else on the screen, fade in. */
    private fun moveToRandomSpot() {
        val parent = content.parent as? View ?: return
        val maxX = (parent.width - content.width).coerceAtLeast(0)
        val maxY = (parent.height - content.height).coerceAtLeast(0)
        content.animate().alpha(0f).setDuration(800).withEndAction {
            content.translationX = Random.nextInt(maxX + 1).toFloat()
            content.translationY = Random.nextInt(maxY + 1).toFloat()
            content.animate().alpha(1f).setDuration(1500).start()
        }.start()
    }

    private companion object {
        const val MOVE_EVERY_MS = 60_000L
    }
}
