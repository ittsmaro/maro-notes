package maro.notes.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.util.UUID

object ImageStore {
    private fun dir(context: Context): File =
        File(context.filesDir, "images").apply { mkdirs() }

    fun import(context: Context, uri: Uri): String? = try {
        val target = File(dir(context), "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        target.absolutePath
    } catch (t: Throwable) {
        null
    }

    fun decode(path: String, maxSize: Int = 1600): Bitmap? = try {
        val file = File(path)
        if (!file.exists()) null else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxSize || bounds.outHeight / sample > maxSize) sample *= 2
            BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
        }
    } catch (t: Throwable) {
        null
    }
}
