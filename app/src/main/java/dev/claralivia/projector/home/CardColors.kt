package dev.claralivia.projector.home

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable

/** Picks card colors from app icons, without pulling in the Palette library. */
object CardColors {

    private const val SAMPLE = 12

    /** The icon's average opaque color, darkened so white text stays readable on it. */
    fun tintFor(icon: Drawable?): Int? {
        val average = averageColor(icon ?: return null) ?: return null
        val hsv = FloatArray(3)
        Color.colorToHSV(average, hsv)
        hsv[1] = (hsv[1] * 0.9f).coerceAtMost(0.75f)
        hsv[2] = hsv[2].coerceIn(0.22f, 0.42f)
        return Color.HSVToColor(hsv)
    }

    private fun averageColor(drawable: Drawable): Int? {
        val bitmap = Bitmap.createBitmap(SAMPLE, SAMPLE, Bitmap.Config.ARGB_8888)
        val oldBounds = drawable.copyBounds()
        drawable.setBounds(0, 0, SAMPLE, SAMPLE)
        drawable.draw(Canvas(bitmap))
        drawable.bounds = oldBounds

        val pixels = IntArray(SAMPLE * SAMPLE)
        bitmap.getPixels(pixels, 0, SAMPLE, 0, 0, SAMPLE, SAMPLE)
        bitmap.recycle()

        // Skip the transparent corners of round icons
        val opaque = pixels.filter { Color.alpha(it) >= 128 }
        if (opaque.isEmpty()) return null
        return Color.rgb(
            opaque.sumOf { Color.red(it) } / opaque.size,
            opaque.sumOf { Color.green(it) } / opaque.size,
            opaque.sumOf { Color.blue(it) } / opaque.size,
        )
    }
}
