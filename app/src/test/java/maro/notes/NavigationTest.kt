package maro.notes

import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.app.ActivityOptionsCompat
import maro.notes.ui.LocalMaroActivityResults
import maro.notes.ui.MaroActivityResults
import org.junit.Assert.assertEquals
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import maro.notes.data.Graph
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Walks the whole app the way a person does, on the oldest Android the app
 * supports (API 29, the same generation as the user's Oppo). A crash on any
 * screen fails this test instead of reaching a phone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [29], qualifiers = "w411dp-h914dp-xxhdpi")
class NavigationTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun idle() = rule.waitForIdle()

    private fun clickText(text: String) {
        idle()
        rule.onAllNodesWithText(text, substring = true).onFirst().performClick()
        idle()
    }

    private fun clickDesc(desc: String) {
        idle()
        rule.onAllNodesWithContentDescription(desc).onFirst().performClick()
        idle()
    }

    private fun clickLastText(text: String) {
        idle()
        rule.onAllNodesWithText(text, substring = true).onLast().performClick()
        idle()
    }

    private fun back() {
        idle()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        idle()
    }

    /** Records launches instead of starting an activity, so the picker path runs in the test. */
    private class RecordingRegistry : ActivityResultRegistry() {
        val launched = mutableListOf<String>()
        override fun <I, O> onLaunch(
            requestCode: Int,
            contract: ActivityResultContract<I, O>,
            input: I,
            options: ActivityOptionsCompat?,
        ) {
            launched += contract::class.java.simpleName
        }
    }

    @Test
    fun everyScreenOpensAndCloses() {
        Graph.init(ApplicationProvider.getApplicationContext())
        val registry = RecordingRegistry()
        val results = MaroActivityResults(
            registry.register("pick_image", ActivityResultContracts.PickVisualMedia()) {},
            registry.register("pick_file", ActivityResultContracts.OpenDocument()) {},
        )
        rule.setContent {
            CompositionLocalProvider(LocalMaroActivityResults provides results) { MaroApp() }
        }
        idle()

        // Folders -> the Notes folder -> a note
        clickText("Folders")
        clickText("Notes")
        clickText("Welcome to Maro Notes")

        // The format sheet
        // Sheet and popover live in their own windows, which Robolectric does not expose to
        // semantics queries; tapping them still runs the code, so a crash fails the test.
        clickText("Aa")
        back()

        // The editor's more menu (export lives there)
        clickDesc("More")
        back()

        // Back out to the folder list
        back()
        back()

        // Search
        clickText("Search")
        idle()
        back()

        // Settings -> Diagnostics
        clickDesc("More")
        clickText("Settings")
        // the section header carries the same word as the row, so take the row (last match)
        clickLastText("Diagnostics")
        rule.onNodeWithText("No problems recorded").assertExists()
        back()
        back()

        // Recently Deleted
        clickDesc("More")
        clickText("Recently Deleted")
        rule.onNodeWithText("Recently Deleted").assertExists()
    }
}
