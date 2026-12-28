package dev.claralivia.projector.home

import android.content.Context
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dev.claralivia.projector.R
import dev.claralivia.projector.apps.Tile

/** A titled horizontal row of cards; hidden while it has none. */
class HomeRow(
    context: Context,
    container: ViewGroup,
    @StringRes title: Int,
    size: CardSize,
    listener: TileListener,
) {
    private val adapter = TileAdapter(size, listener)
    private val density = context.resources.displayMetrics.density

    private val titleView = TextView(context).apply {
        setText(title)
        setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
        setPadding(0, dp(8), 0, 0)
    }

    private val list = RecyclerView(context).apply {
        layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        adapter = this@HomeRow.adapter
        clipChildren = false
        clipToPadding = false
        // Room for the focused card to grow without being cut off
        setPadding(dp(14), dp(12), dp(14), dp(4))
        itemAnimator = null
        overScrollMode = View.OVER_SCROLL_NEVER
    }

    init {
        container.addView(titleView)
        container.addView(list)
    }

    val isEmpty: Boolean get() = adapter.itemCount == 0

    fun show(tiles: List<Tile>) {
        adapter.tiles = tiles
        val visibility = if (tiles.isEmpty()) View.GONE else View.VISIBLE
        titleView.visibility = visibility
        list.visibility = visibility
    }

    fun indexOf(tileId: String): Int = adapter.tiles.indexOfFirst { it.id == tileId }

    fun focusAt(index: Int) {
        list.scrollToPosition(index)
        list.post {
            list.findViewHolderForAdapterPosition(index)?.itemView?.findViewById<View>(R.id.card)?.requestFocus()
        }
    }

    private fun dp(value: Int) = (value * density).toInt()
}
