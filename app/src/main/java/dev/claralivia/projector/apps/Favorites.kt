package dev.claralivia.projector.apps

import android.content.Context
import androidx.core.content.edit

/** Ordered list of favorite package names, shown first and larger on the home screen. */
class Favorites(context: Context) {

    private val preferences = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun list(): List<String> =
        preferences.getString(KEY, null)?.split(',')?.filter { it.isNotEmpty() } ?: DEFAULT

    operator fun contains(packageName: String): Boolean = packageName in list()

    fun add(packageName: String) {
        if (packageName !in this) save(list() + packageName)
    }

    fun remove(packageName: String) = save(list() - packageName)

    /** Moves a favorite one position left (delta -1) or right (delta +1). */
    fun move(packageName: String, delta: Int) = save(list().moved(packageName, delta))

    private fun save(list: List<String>) = preferences.edit { putString(KEY, list.joinToString(",")) }

    private companion object {
        const val KEY = "packages"
        val DEFAULT = listOf(
            "com.google.android.youtube.tv",
            "com.amazon.amazonvideo.livingroom",
            "com.spotify.tv.android",
        )
    }
}

/** A copy of the list with [item] shifted by [delta]; unchanged when that would leave the list. */
fun <T> List<T>.moved(item: T, delta: Int): List<T> {
    val from = indexOf(item)
    val to = from + delta
    if (from < 0 || to !in indices) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}
