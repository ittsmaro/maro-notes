package maro.notes.ui

import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The activity-result launchers, registered once in the activity's onCreate and
 * handed down from there.
 *
 * Registering a launcher from inside a screen, a sheet or a dialog that opens on
 * a tap makes the registry fall back to `startActivityForResult` with a request
 * code that carries bits above the lower 16, which Android rejects with
 * "Can only use lower 16 bits for requestCode" and takes the app down. One
 * registration per activity, up front, removes that path entirely.
 */
class MaroActivityResults(
    val pickImage: ActivityResultLauncher<PickVisualMediaRequest>,
    val pickFile: ActivityResultLauncher<Array<String>>,
) {
    /** Set by whichever screen is currently asking; cleared when it leaves. */
    var onImagePicked: ((Uri?) -> Unit)? = null
    var onFilePicked: ((Uri?) -> Unit)? = null

    fun deliverImage(uri: Uri?) {
        onImagePicked?.invoke(uri)
    }

    fun deliverFile(uri: Uri?) {
        onFilePicked?.invoke(uri)
    }
}

val LocalMaroActivityResults = staticCompositionLocalOf<MaroActivityResults?> { null }
