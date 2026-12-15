package maro.notes

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import maro.notes.data.Graph
import maro.notes.data.ThemeMode
import maro.notes.ui.Lang
import maro.notes.ui.LocalStrings
import maro.notes.ui.Strings
import maro.notes.ui.screens.EditorScreen
import maro.notes.ui.screens.FoldersScreen
import maro.notes.ui.screens.NotesListScreen
import maro.notes.ui.screens.SettingsScreen
import maro.notes.ui.screens.TrashScreen
import maro.notes.ui.theme.MaroTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h914dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun capture(name: String) {
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val width = if (view.width > 0) view.width else 1233
        val height = if (view.height > 0) view.height else 2742
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val dir = File("screenshots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private fun set(dark: Boolean, content: @Composable () -> Unit) {
        rule.setContent {
            MaroTheme(dark = dark, accentId = "yellow") {
                androidx.compose.runtime.CompositionLocalProvider(LocalStrings provides Strings(Lang.EN)) {
                    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) { content() }
                }
            }
        }
    }

    private fun repo() = Graph.repo

    @Test
    fun foldersLight() {
        val data = repo().data.value
        set(false) {
            FoldersScreen(
                folders = data.folders,
                countFor = { id -> data.notes.count { it.folderId == id && !it.trashed } },
                onOpenFolder = {}, onNewFolder = {}, onNewNote = {}, onSearch = {}, onSettings = {}, onRecentlyDeleted = {},
            )
        }
        capture("01_folders_light")
    }

    @Test
    fun foldersDark() {
        val data = repo().data.value
        set(true) {
            FoldersScreen(
                folders = data.folders,
                countFor = { id -> data.notes.count { it.folderId == id && !it.trashed } },
                onOpenFolder = {}, onNewFolder = {}, onNewNote = {}, onSearch = {}, onSettings = {}, onRecentlyDeleted = {},
            )
        }
        capture("02_folders_dark")
    }

    @Test
    fun notesListLight() {
        val data = repo().data.value
        val folder = data.folders.first()
        set(false) {
            NotesListScreen(
                title = folder.name,
                notes = data.notes.filter { it.folderId == folder.id },
                onOpenNote = {}, onNewNote = {}, onBack = {}, onSearch = {}, onRename = {}, onDeleteFolder = {},
                onDeleteNote = {}, onTogglePin = {},
            )
        }
        capture("03_notes_light")
    }

    @Test
    fun notesListDark() {
        val data = repo().data.value
        val folder = data.folders.first()
        set(true) {
            NotesListScreen(
                title = folder.name,
                notes = data.notes.filter { it.folderId == folder.id },
                onOpenNote = {}, onNewNote = {}, onBack = {}, onSearch = {}, onRename = {}, onDeleteFolder = {},
                onDeleteNote = {}, onTogglePin = {},
            )
        }
        capture("04_notes_dark")
    }

    @Test
    fun editorLight() {
        val note = repo().data.value.notes.first()
        set(false) { EditorScreen(noteId = note.id, backLabel = "Notes", onBack = {}) }
        capture("05_editor_light")
    }

    @Test
    fun editorDark() {
        val note = repo().data.value.notes.first()
        set(true) { EditorScreen(noteId = note.id, backLabel = "Notes", onBack = {}) }
        capture("06_editor_dark")
    }

    @Test
    fun settingsLight() {
        set(false) {
            SettingsScreen(
                themeMode = ThemeMode.SYSTEM, accentId = "yellow",
                onThemeMode = {}, onAccent = {}, onBack = {}, versionName = "1.0",
            )
        }
        capture("07_settings_light")
    }

    @Test
    fun trashLight() {
        val notes = repo().data.value.notes.take(2).map { it.copy(trashed = true) }
        set(false) { TrashScreen(notes = notes, onRestore = {}, onDeleteForever = {}, onBack = {}) }
        capture("08_trash_light")
    }
}
