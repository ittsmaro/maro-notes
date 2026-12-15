package maro.notes

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The last crash, kept on disk as plain text so the user can copy it and send
 * it, instead of the app closing and taking the reason with it.
 */
object CrashLog {

    private fun dir(context: Context): File = File(context.filesDir, "crashes").apply { mkdirs() }

    fun file(context: Context): File = File(dir(context), "last_crash.txt")

    fun write(context: Context, error: Throwable): String {
        val text = buildString {
            appendLine("Maro Notes crash")
            appendLine("time: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())}")
            appendLine(deviceInfo())
            appendLine()
            appendLine(android.util.Log.getStackTraceString(error))
        }
        runCatching { file(context).writeText(text) }
        return text
    }

    fun read(context: Context): String? =
        runCatching { file(context).takeIf { it.exists() }?.readText() }.getOrNull()

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }

    fun deviceInfo(): String = buildString {
        append("device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
        append(" / Android ${android.os.Build.VERSION.RELEASE} (SDK ${android.os.Build.VERSION.SDK_INT})")
        append(" / Maro Notes ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
    }
}
