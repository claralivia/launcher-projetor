package dev.claralivia.projector.system

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import dadb.AdbKeyPair
import dadb.Dadb
import java.io.File
import java.util.concurrent.Executors

/**
 * Root shell for the launcher.
 *
 * Apps can't get root, but the userdebug firmware of these projectors runs adbd as root and keeps
 * ADB listening on port 5555. So the launcher talks to its own adbd on localhost (nothing leaves the
 * device) with a key pair of its own; the first time, the projector asks to allow it, once.
 */
object RootShell {

    private const val TAG = "RootShell"
    private const val ADB_PORT = 5555

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    /** Runs [command] off the main thread; [onDone] gets whether it succeeded. */
    fun run(context: Context, command: String, onDone: (Boolean) -> Unit = {}) {
        val appContext = context.applicationContext
        worker.execute {
            val succeeded = try {
                Dadb.create("127.0.0.1", ADB_PORT, keyPair(appContext)).use { it.shell(command).exitCode == 0 }
            } catch (e: Exception) {
                Log.w(TAG, "Local ADB unavailable: ${e.message}")
                false
            }
            main.post { onDone(succeeded) }
        }
    }

    private fun keyPair(context: Context): AdbKeyPair {
        val private = File(context.filesDir, "adbkey")
        val public = File(context.filesDir, "adbkey.pub")
        if (!private.exists() || !public.exists()) AdbKeyPair.generate(private, public)
        return AdbKeyPair.read(private, public)
    }
}
