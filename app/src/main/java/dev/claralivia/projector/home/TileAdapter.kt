package dev.claralivia.projector.home

import android.graphics.Outline
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dev.claralivia.projector.R
import dev.claralivia.projector.apps.Tile

/** How the cards report back to the screen. */
interface TileListener {
    fun onTileFocused(tile: Tile)
    fun onTileClicked(tile: Tile)
    fun onTileLongClicked(tile: Tile)
}

/** Card size in dp. Favorites are a bit larger than the rest, as on Google TV. */
enum class CardSize(val widthDp: Int, val heightDp: Int) {
    LARGE(208, 117),
    NORMAL(160, 90),
}

/** Cards of one horizontal row. */
class TileAdapter(
    private val size: CardSize,
    private val listener: TileListener,
) : RecyclerView.Adapter<TileAdapter.Holder>() {

    var tiles: List<Tile> = emptyList()
        set(value) {
            field = value
            @Suppress("NotifyDataSetChanged") // rows are small and rebuilt only when apps change
            notifyDataSetChanged()
        }

    override fun getItemCount() = tiles.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tile, parent, false)
        val density = parent.resources.displayMetrics.density
        val width = (size.widthDp * density).toInt()
        val height = (size.heightDp * density).toInt()
        view.findViewById<FrameLayout>(R.id.card).layoutParams = LinearLayout.LayoutParams(width, height)
        view.findViewById<TextView>(R.id.caption).layoutParams.width = width
        return Holder(view, CORNER_DP * density)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(tiles[position])

    inner class Holder(view: View, cornerRadius: Float) : RecyclerView.ViewHolder(view) {
        private val card: FrameLayout = view.findViewById(R.id.card)
        private val banner: ImageView = view.findViewById(R.id.banner)
        private val fallback: View = view.findViewById(R.id.fallback)
        private val icon: ImageView = view.findViewById(R.id.icon)
        private val fallbackLabel: TextView = view.findViewById(R.id.fallbackLabel)
        private val caption: TextView = view.findViewById(R.id.caption)

        init {
            // Round the banner's corners too (the background shape only rounds itself)
            card.outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, cornerRadius)
                }
            }
            card.clipToOutline = true
        }

        fun bind(tile: Tile) {
            caption.text = tile.label
            card.contentDescription = tile.label
            if (tile.banner != null) showBanner(tile) else showIcon(tile)

            card.setOnClickListener { listener.onTileClicked(tile) }
            card.setOnLongClickListener { listener.onTileLongClicked(tile); true }
            card.setOnFocusChangeListener { _, hasFocus ->
                val scale = if (hasFocus) FOCUS_SCALE else 1f
                card.animate().scaleX(scale).scaleY(scale).setDuration(ANIMATION_MS).start()
                caption.animate().alpha(if (hasFocus) 1f else 0f).setDuration(ANIMATION_MS).start()
                if (hasFocus) listener.onTileFocused(tile)
            }
        }

        private fun showBanner(tile: Tile) {
            banner.setImageDrawable(tile.banner)
            banner.visibility = View.VISIBLE
            fallback.visibility = View.GONE
            card.setBackgroundResource(R.drawable.card_bg)
        }

        /** No TV artwork: icon and name on a card tinted with the icon's own color. */
        private fun showIcon(tile: Tile) {
            banner.visibility = View.GONE
            fallback.visibility = View.VISIBLE
            icon.setImageDrawable(tile.icon)
            fallbackLabel.text = tile.label
            val tint = if (tile.isApp) CardColors.tintFor(tile.icon) else null
            if (tint != null) card.background = ColorDrawable(tint) else card.setBackgroundResource(R.drawable.card_bg)
        }
    }

    private companion object {
        const val CORNER_DP = 12
        const val FOCUS_SCALE = 1.08f
        const val ANIMATION_MS = 120L
    }
}
