package maro.notes

import android.app.Application
import android.content.Intent
import android.os.Process
import maro.notes.data.Graph

class MaroNotesApp : Application() {

    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
        installCrashGuard()
    }

    /**
     * A crash must never cost the user their note and must never just close the
     * app: the note is flushed to disk, the whole error text is saved, and the
     * app reopens on a screen that shows it with a copy button.
     */
    private fun installCrashGuard() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            val handled = runCatching {
                Graph.repo.flush()
                val text = CrashLog.write(this, error)
                if (!alreadyHandling && !isRepeat(error)) {
                    alreadyHandling = true
                    markHandled()
                    val show = Intent(this, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        putExtra(MainActivity.EXTRA_CRASH_STACK, text)
                    }
                    startActivity(show)
                    Process.killProcess(Process.myPid())
                }
            }.isSuccess
            if (!handled || isRepeat(error)) runCatching { previous?.uncaughtException(thread, error) }
        }
    }

    /** A crash inside the crash screen, or a second crash right after one, closes normally. */
    private fun isRepeat(error: Throwable): Boolean {
        val trace = error.stackTraceToString()
        if (trace.contains("maro.notes.CrashScreen")) return true
        val marker = java.io.File(filesDir, "crash_handled.marker")
        val age = System.currentTimeMillis() - marker.lastModified()
        return marker.exists() && age in 0..20_000
    }

    private fun markHandled() {
        runCatching { java.io.File(filesDir, "crash_handled.marker").writeText(System.currentTimeMillis().toString()) }
    }

    private companion object {
        /** One relaunch per crash, so a broken screen cannot loop the app. */
        var alreadyHandling = false
    }
}
