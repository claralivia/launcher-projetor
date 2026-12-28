package dev.claralivia.projector.home

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import dev.claralivia.projector.BuildConfig
import dev.claralivia.projector.R
import dev.claralivia.projector.apps.AppRepository
import dev.claralivia.projector.apps.Favorites
import dev.claralivia.projector.apps.Tile
import dev.claralivia.projector.system.AdbFirewall
import dev.claralivia.projector.system.ProjectionLight
import java.util.Calendar

/** The home screen: hero area for the focused card, then rows of cards. */
class HomeActivity : Activity(), TileListener {

    private lateinit var repository: AppRepository
    private lateinit var favorites: Favorites
    private lateinit var shortcuts: Shortcuts
    private lateinit var scroll: ScrollView
    private lateinit var hero: HeroArea
    private lateinit var greeting: TextView
    private lateinit var favoritesRow: HomeRow
    private lateinit var appsRow: HomeRow
    private lateinit var shortcutsRow: HomeRow
    private val rows get() = listOf(favoritesRow, appsRow, shortcutsRow)

    /** Card to focus again after the rows are rebuilt (app installed, favorite moved, ...). */
    private var focusedTileId: String? = null

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = reload()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val light = ProjectionLight(this)
        repository = AppRepository(this)
        favorites = Favorites(this)
        shortcuts = Shortcuts(this, light) { reload() }

        bindViews()
        watchPackages()
        reload()
        focusFirstCard()

        // Neither the LED level nor the firewall rules survive a reboot
        light.restore()
        AdbFirewall.apply(this)
    }

    private fun bindViews() {
        scroll = findViewById(R.id.scroll)
        greeting = findViewById(R.id.greeting)
        hero = HeroArea(findViewById(R.id.heroTitle), findViewById(R.id.heroSubtitle), findViewById(R.id.heroImage))

        val avatar = findViewById<TextView>(R.id.avatar)
        avatar.text = BuildConfig.OWNER_NAME.take(1).uppercase()
        avatar.visibility = if (BuildConfig.OWNER_NAME.isEmpty()) View.GONE else View.VISIBLE

        findViewById<View>(R.id.settingsButton).setOnClickListener {
            open(Intent(Settings.ACTION_SETTINGS))
        }

        val container = findViewById<LinearLayout>(R.id.rows)
        favoritesRow = HomeRow(this, container, R.string.row_favorites, CardSize.LARGE, this)
        appsRow = HomeRow(this, container, R.string.row_apps, CardSize.NORMAL, this)
        shortcutsRow = HomeRow(this, container, R.string.row_shortcuts, CardSize.NORMAL, this)
    }

    private fun watchPackages() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(this, packageReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onDestroy() {
        unregisterReceiver(packageReceiver)
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        val salutation = getString(greetingFor(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)))
        greeting.text = if (BuildConfig.OWNER_NAME.isEmpty()) {
            salutation
        } else {
            getString(R.string.greeting_with_name, salutation, BuildConfig.OWNER_NAME)
        }
    }

    /** Home pressed while already home: back to the first card. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        focusFirstCard()
    }

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION", "MissingSuperCall")
    override fun onBackPressed() {
        // There is nothing to go back to from the home screen
        focusFirstCard()
    }

    private fun reload() {
        val apps = repository.installedApps()
        val byPackage = apps.associateBy { it.packageName }
        val favoriteTiles = favorites.list().mapNotNull { byPackage[it] }
        val favoriteIds = favoriteTiles.map { it.id }.toSet()

        favoritesRow.show(favoriteTiles)
        appsRow.show(apps.filter { it.id !in favoriteIds })
        shortcutsRow.show(shortcuts.tiles())

        focusedTileId?.let { id -> scroll.post { focusTile(id) } }
    }

    private fun focusFirstCard() {
        scroll.post {
            scroll.scrollTo(0, 0)
            rows.firstOrNull { !it.isEmpty }?.focusAt(0)
        }
    }

    private fun focusTile(id: String) {
        for (row in rows) {
            val index = row.indexOf(id)
            if (index >= 0) return row.focusAt(index)
        }
    }

    override fun onTileFocused(tile: Tile) {
        focusedTileId = tile.id
        val packageName = tile.packageName
        val hint = when {
            packageName == null -> R.string.hint_open
            packageName in favorites -> R.string.hint_organize
            else -> R.string.hint_add_favorite
        }
        hero.show(tile, hint)
    }

    override fun onTileClicked(tile: Tile) {
        try {
            tile.launch(this)
        } catch (e: ActivityNotFoundException) {
            showOpenFailure(tile.label)
        } catch (e: SecurityException) {
            showOpenFailure(tile.label)
        }
    }

    /** Long press on OK: organize favorites or open the app's info screen. */
    override fun onTileLongClicked(tile: Tile) {
        val packageName = tile.packageName ?: return
        val options = buildList<Pair<Int, () -> Unit>> {
            if (packageName in favorites) {
                add(R.string.menu_move_left to { favorites.move(packageName, -1) })
                add(R.string.menu_move_right to { favorites.move(packageName, +1) })
                add(R.string.menu_remove_favorite to { favorites.remove(packageName) })
            } else {
                add(R.string.menu_add_favorite to { favorites.add(packageName) })
            }
            add(R.string.menu_app_info to { openAppInfo(packageName) })
        }

        AlertDialog.Builder(this, R.style.Dialog_Projector)
            .setTitle(tile.label)
            .setItems(options.map { getString(it.first) }.toTypedArray()) { _, which ->
                options[which].second()
                focusedTileId = tile.id
                reload()
            }
            .show()
    }

    private fun openAppInfo(packageName: String) =
        open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))

    private fun open(intent: Intent) {
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            showOpenFailure(getString(R.string.shortcut_settings))
        }
    }

    private fun showOpenFailure(label: String) =
        Toast.makeText(this, getString(R.string.open_failed, label), Toast.LENGTH_SHORT).show()
}
