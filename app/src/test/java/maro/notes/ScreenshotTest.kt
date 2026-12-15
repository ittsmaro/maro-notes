package maro.notes

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import maro.notes.data.Graph
import maro.notes.data.ThemeMode
import maro.notes.ui.Lang
import maro.notes.ui.LocalStrings
import maro.notes.ui.Strings
import maro.notes.feature.editor.EditorScreen
import maro.notes.feature.folders.FolderRowUi
import maro.notes.feature.folders.FoldersScreen
import maro.notes.feature.notes.NotesListScreen
import maro.notes.feature.search.SearchScreen
import maro.notes.feature.search.SearchUiState
import maro.notes.feature.settings.SettingsScreen
import maro.notes.security.LockScreen
import maro.notes.feature.trash.TrashScreen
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

    private fun saveBitmap(name: String, bitmap: Bitmap) {
        val dir = File("screenshots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private fun applySystemInsets() {
        val view = rule.activity.window.decorView
        val insets = androidx.core.view.WindowInsetsCompat.Builder()
            .setInsets(
                androidx.core.view.WindowInsetsCompat.Type.systemBars(),
                androidx.core.graphics.Insets.of(0, 72, 0, 48),
            )
            .build()
        androidx.core.view.ViewCompat.dispatchApplyWindowInsets(view, insets)
        rule.waitForIdle()
    }

    private fun set(dark: Boolean, ar: Boolean = false, content: @Composable () -> Unit) {
        rule.setContent {
            MaroTheme(dark = dark, accentId = "yellow") {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalStrings provides Strings(if (ar) Lang.AR else Lang.EN),
                    androidx.compose.ui.platform.LocalLayoutDirection provides
                        if (ar) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr,
                ) {
                    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) { content() }
                }
            }
        }
        applySystemInsets()
    }

    private fun repo() = Graph.repo

    @Test
    fun foldersLight() {
        val data = repo().data.value
        set(false) {
            FoldersScreen(
                folders = data.folders.map { f ->
                    FolderRowUi(f.id, f.name, data.notes.count { it.folderId == f.id && !it.trashed })
                },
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
                folders = data.folders.map { f ->
                    FolderRowUi(f.id, f.name, data.notes.count { it.folderId == f.id && !it.trashed })
                },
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
                onThemeMode = {}, onAccent = {}, onBack = {}, versionName = BuildConfig.VERSION_NAME,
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

    @Test
    fun checklistLight() {
        val note = repo().data.value.notes.first { it.title == "Shopping" }
        set(false) { EditorScreen(noteId = note.id, backLabel = "Notes", onBack = {}) }
        capture("09_checklist_light")
    }

    @Test
    fun checklistDark() {
        val note = repo().data.value.notes.first { it.title == "Shopping" }
        set(true) { EditorScreen(noteId = note.id, backLabel = "Notes", onBack = {}) }
        capture("10_checklist_dark")
    }

    @Test
    fun imageBlockLight() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val file = java.io.File(context.filesDir, "test-image.jpg")
        if (!file.exists()) {
            val bmp = Bitmap.createBitmap(900, 675, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val paint = android.graphics.Paint()
            val gradient = android.graphics.LinearGradient(
                0f, 0f, 900f, 675f,
                intArrayOf(0xFFFFD60A.toInt(), 0xFFFF9F0A.toInt(), 0xFFFF375F.toInt()),
                null, android.graphics.Shader.TileMode.CLAMP,
            )
            paint.shader = gradient
            canvas.drawRect(0f, 0f, 900f, 675f, paint)
            FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        }
        val folder = repo().data.value.folders.first()
        val note = repo().createNote(folder.id).copy(
            blocks = listOf(
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.TITLE, text = "Notes from the trip"),
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.BODY, text = "The light at the station was worth the wait."),
                maro.notes.data.ImageBlock(path = file.absolutePath),
            ),
        )
        repo().saveNote(note)
        set(false) { EditorScreen(noteId = note.id, backLabel = "Notes", onBack = {}) }
        capture("11_image_light")
    }

    @Test
    fun tableLight() {
        val folder = repo().data.value.folders.first()
        val note = repo().createNote(folder.id).copy(
            blocks = listOf(
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.TITLE, text = "Term plan"),
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.BODY, text = "Two weeks, three subjects, one table."),
                maro.notes.data.TableBlock(
                    rows = listOf(
                        listOf("Subject", "Pages", "Due"),
                        listOf("Syntax", "40", "Sunday"),
                        listOf("Hadith", "25", "Tuesday"),
                        listOf("Translation", "12", "Thursday"),
                    ),
                ),
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.BODY, text = "Review every night before bed."),
            ),
        )
        repo().saveNote(note)
        set(false) { EditorScreen(noteId = note.id, backLabel = "Notes", onBack = {}) }
        capture("12_table_light")
    }

    @Test
    fun searchLight() {
        val folder = repo().data.value.folders.first()
        repo().createNote(folder.id).copy(
            blocks = listOf(
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.TITLE, text = "Study plan"),
                maro.notes.data.ParagraphBlock(
                    style = maro.notes.data.ParagraphStyle.BODY,
                    text = "Study every morning before the study group meets. #study",
                ),
            ),
        ).let { repo().saveNote(it) }
        repo().createNote(folder.id).copy(
            blocks = listOf(
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.TITLE, text = "Reading list"),
                maro.notes.data.ParagraphBlock(
                    style = maro.notes.data.ParagraphStyle.BODY,
                    text = "Finish the study notes for chapter four, then start the summary. #study #books",
                ),
            ),
        ).let { repo().saveNote(it) }
        val data = repo().data.value
        val query = "study"
        set(false) {
            SearchScreen(
                state = SearchUiState(
                    query = query,
                    results = data.notes.filter { !it.trashed && it.plainText.contains(query, true) }
                        .sortedByDescending { it.updatedAt },
                    tags = data.notes.flatMap { it.tags }.distinct(),
                    loading = false,
                ),
                onQueryChange = {}, onOpenNote = {}, onTag = {}, onClose = {},
            )
        }
        capture("13_search_light")
    }

    @Test
    fun smartFoldersLight() {
        val folder = repo().data.value.folders.first()
        repo().createNote(folder.id).copy(
            blocks = listOf(
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.TITLE, text = "Chemistry notes"),
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.BODY, text = "Titration curves. #study"),
            ),
        ).let { repo().saveNote(it) }
        repo().createSmartFolder("Study", maro.notes.data.SmartQuery(tag = "study"))
        val data = repo().data.value
        set(false) {
            FoldersScreen(
                folders = data.folders.filterNot { it.smart }.map { f ->
                    FolderRowUi(f.id, f.name, data.notes.count { it.folderId == f.id && !it.trashed })
                },
                smartFolders = data.folders.filter { it.smart }.map { f ->
                    FolderRowUi(
                        id = f.id,
                        name = f.name,
                        noteCount = data.notes.count { n -> n.tags.any { it.equals(f.query?.tag, true) } },
                        smart = true,
                        subtitle = f.query?.tag?.let { "#$it" },
                    )
                },
                onOpenFolder = {}, onNewFolder = {}, onNewNote = {}, onSearch = {}, onSettings = {}, onRecentlyDeleted = {},
            )
        }
        capture("14_smart_folders_light")
    }

    @Test
    fun fileBlockLight() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val file = java.io.File(context.filesDir, "attachments").apply { mkdirs() }
            .resolve("term-plan.pdf")
        if (!file.exists()) file.writeText("not a real pdf")
        val folder = repo().data.value.folders.first()
        val note = repo().createNote(folder.id).copy(
            blocks = listOf(
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.TITLE, text = "Term plan"),
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.BODY, text = "Everything for the term in one place."),
                maro.notes.data.FileBlock(path = file.absolutePath, name = "term-plan.pdf", mime = "application/pdf", size = 348_000),
                maro.notes.data.FileBlock(path = file.absolutePath, name = "reading-list.docx", mime = "application/vnd.openxmlformats-officedocument.wordprocessingml.document", size = 24_000),
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.BODY, text = "Print both before Sunday."),
            ),
        )
        repo().saveNote(note)
        set(false) { EditorScreen(noteId = note.id, backLabel = "Notes", onBack = {}) }
        capture("15_files_light")
    }

    @Test
    fun lockScreenLight() {
        set(false) {
            LockScreen(
                title = "Locked Note",
                subtitle = "Unlock with your fingerprint or screen lock",
                available = true,
                onUnlock = {},
            )
        }
        capture("16_lock_light")
    }

    @Test
    fun lockScreenUnavailableDark() {
        set(true) {
            LockScreen(
                title = "Locked Note",
                subtitle = "Unlock with your fingerprint or screen lock",
                available = false,
                onUnlock = {},
            )
        }
        capture("17_lock_unavailable_dark")
    }

    @Test
    fun lockedNoteInListLight() {
        val folder = repo().data.value.folders.first()
        val note = repo().createNote(folder.id).copy(
            blocks = listOf(
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.TITLE, text = "Bank details"),
                maro.notes.data.ParagraphBlock(style = maro.notes.data.ParagraphStyle.BODY, text = "Something private."),
            ),
        )
        repo().saveNote(note)
        repo().setLocked(note.id, true)
        val data = repo().data.value
        set(false) {
            NotesListScreen(
                title = folder.name,
                notes = data.notes.filter { it.folderId == folder.id },
                onOpenNote = {}, onNewNote = {}, onBack = {}, onSearch = {}, onRename = {}, onDeleteFolder = {},
                onDeleteNote = {}, onTogglePin = {},
            )
        }
        capture("18_locked_note_light")
    }

    @Test
    fun widgetLight() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val host = android.widget.FrameLayout(context)
        val views = android.widget.RemoteViews(context.packageName, R.layout.widget_maro)
        val view = views.apply(context, host)
        val list = view.findViewById<android.widget.LinearLayout>(R.id.widget_list)
        list.removeAllViews()
        val inflater = android.view.LayoutInflater.from(context)
        listOf(
            "Term plan" to "Today",
            "Shopping" to "Yesterday",
            "Ideas" to "12 December",
            "Monday sync" to "12 December",
        ).forEach { (title, meta) ->
            val row = inflater.inflate(R.layout.widget_row, list, false)
            row.findViewById<android.widget.TextView>(R.id.row_title).text = title
            row.findViewById<android.widget.TextView>(R.id.row_meta).text = meta
            list.addView(row)
        }
        val width = 980
        view.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(width, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(700, android.view.View.MeasureSpec.AT_MOST),
        )
        view.layout(0, 0, width, view.measuredHeight)
        val height = view.measuredHeight.coerceAtLeast(240)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(0xFFD8D8DE.toInt())
        view.draw(canvas)
        saveBitmap("19_widget_light", bitmap)
    }

    @Test
    fun foldersArabic() {
        val data = repo().data.value
        set(false, ar = true) {
            FoldersScreen(
                folders = data.folders.map { f ->
                    FolderRowUi(f.id, f.name, data.notes.count { it.folderId == f.id && !it.trashed })
                },
                onOpenFolder = {}, onNewFolder = {}, onNewNote = {}, onSearch = {}, onSettings = {}, onRecentlyDeleted = {},
            )
        }
        capture("20_folders_ar")
    }

    @Test
    fun notesArabic() {
        val data = repo().data.value
        val folder = data.folders.first()
        set(false, ar = true) {
            NotesListScreen(
                title = folder.name,
                notes = data.notes.filter { it.folderId == folder.id },
                onOpenNote = {}, onNewNote = {}, onBack = {}, onSearch = {}, onRename = {}, onDeleteFolder = {},
                onDeleteNote = {}, onTogglePin = {},
            )
        }
        capture("21_notes_ar")
    }

    @Test
    fun editorArabic() {
        val note = repo().data.value.notes.first()
        set(false, ar = true) { EditorScreen(noteId = note.id, backLabel = "Notes", onBack = {}) }
        capture("22_editor_ar")
    }

    @Test
    fun settingsArabic() {
        set(false, ar = true) {
            SettingsScreen(
                themeMode = ThemeMode.SYSTEM,
                accentId = "yellow",
                onThemeMode = {}, onAccent = {}, onBack = {}, versionName = "1.9.0",
                language = "ar",
            )
        }
        capture("23_settings_ar")
    }
}
