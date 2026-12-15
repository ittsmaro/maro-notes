package maro.notes.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.util.UUID

/** Copies picked files into app storage and describes them for the note block. */
object AttachmentStore {

    private fun dir(context: Context): File = File(context.filesDir, "attachments").apply { mkdirs() }

    /** Display name and byte size the picker reports, with a safe fallback. */
    /** MIME type reported by the provider, or "" when it cannot be read. */
    fun mimeOf(context: Context, uri: Uri): String = try {
        context.contentResolver.getType(uri).orEmpty()
    } catch (_: Throwable) {
        ""
    }

    fun describe(context: Context, uri: Uri): Pair<String, Long> {
        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "Attachment"
        var size = 0L
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0 && !cursor.isNull(nameIndex)) name = cursor.getString(nameIndex)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
                }
            }
        } catch (_: Throwable) {
        }
        return name to size
    }

    /** Copies [uri] into the attachments folder and returns the stored path. */
    fun import(context: Context, uri: Uri, name: String): String? = try {
        val safe = name.replace(Regex("[^A-Za-z0-9._-]"), "_").take(60).ifBlank { "file" }
        val target = File(dir(context), "${UUID.randomUUID()}-$safe")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        target.absolutePath
    } catch (_: Throwable) {
        null
    }

    fun delete(path: String) {
        try { File(path).delete() } catch (_: Throwable) { }
    }

    /** "12 KB", "3.4 MB". */
    fun humanSize(bytes: Long): String = when {
        bytes <= 0L -> ""
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
        else -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    }
}
