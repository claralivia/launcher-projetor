package dev.claralivia.projector.home

import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import dev.claralivia.projector.R
import dev.claralivia.projector.apps.Tile

/** The top of the screen: name of the focused card over its artwork. */
class HeroArea(
    private val title: TextView,
    private val subtitle: TextView,
    private val image: ImageView,
) {
    init {
        // Dimmed (and blurred where the system can) so bright banners don't glare on a projected image
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            image.setRenderEffect(RenderEffect.createBlurEffect(BLUR, BLUR, Shader.TileMode.CLAMP))
        }
        image.setColorFilter(Color.argb(170, 0, 0, 0), PorterDuff.Mode.SRC_ATOP)
    }

    fun show(tile: Tile, hint: Int) {
        title.text = tile.label
        subtitle.setText(hint)
        val art = tile.banner ?: ColorDrawable(
            (if (tile.isApp) CardColors.tintFor(tile.icon) else null)
                ?: ContextCompat.getColor(image.context, R.color.surface),
        )
        image.animate().cancel()
        image.alpha = 0.4f
        image.setImageDrawable(art)
        image.animate().alpha(1f).setDuration(200).start()
    }

    private companion object {
        const val BLUR = 24f
    }
}
