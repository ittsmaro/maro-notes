package maro.notes

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import maro.notes.data.Graph
import maro.notes.widget.MaroWidgetProvider

/** What the app was opened with: a note to show, or text shared from another app. */
data class LaunchRequest(val noteId: String?, val sharedText: String?)

class MainActivity : FragmentActivity() {

    private var request by mutableStateOf<LaunchRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        request = read(intent)
        setContent {
            MaroApp(
                startNoteId = request?.noteId,
                sharedText = request?.sharedText,
                onConsumeIntent = { request = null },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        request = read(intent)
    }

    override fun onPause() {
        super.onPause()
        Graph.repo.flush()
        MaroWidgetProvider.refresh(this)
    }

    private fun read(intent: Intent?): LaunchRequest? {
        if (intent == null) return null
        val noteId = intent.getStringExtra(EXTRA_NOTE_ID)
        val shared = if (intent.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            intent.getStringExtra(Intent.EXTRA_TEXT)
        } else null
        return if (noteId == null && shared == null) null else LaunchRequest(noteId, shared)
    }

    companion object {
        const val EXTRA_NOTE_ID = "maro.notes.extra.NOTE_ID"
    }
}
