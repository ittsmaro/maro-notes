package maro.notes.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class NotesData(
    val folders: List<Folder> = emptyList(),
    val notes: List<Note> = emptyList(),
    val seeded: Boolean = false,
)

class NotesRepository(context: Context) {

    private val dir: File = File(context.filesDir, "store").apply { mkdirs() }
    private val file = File(dir, "notes.json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var saveJob: Job? = null

    private val _data = MutableStateFlow(load())
    val data: StateFlow<NotesData> = _data

    init {
        if (!_data.value.seeded) seed()
    }

    private fun load(): NotesData = try {
        if (file.exists()) json.decodeFromString(NotesData.serializer(), file.readText()) else NotesData()
    } catch (t: Throwable) {
        NotesData()
    }

    private fun scheduleSave(data: NotesData) {
        saveJob?.cancel()
        saveJob = scope.launch {
            delay(250)
            writeNow(data)
        }
    }

    fun flush() {
        writeNow(_data.value)
    }

    private fun writeNow(data: NotesData) {
        try {
            val tmp = File(dir, "notes.json.tmp")
            tmp.writeText(json.encodeToString(NotesData.serializer(), data))
            if (file.exists()) file.delete()
            tmp.renameTo(file)
        } catch (_: Throwable) {
        }
    }

    private fun update(transform: (NotesData) -> NotesData) {
        val next = transform(_data.value)
        _data.value = next
        scheduleSave(next)
    }

    // ---- folders ----

    fun folder(id: String): Folder? = _data.value.folders.firstOrNull { it.id == id }

    fun createFolder(name: String): Folder {
        val folder = Folder(name = name.ifBlank { "New Folder" })
        update { it.copy(folders = it.folders + folder) }
        return folder
    }

    fun renameFolder(id: String, name: String) {
        update { d ->
            d.copy(folders = d.folders.map { if (it.id == id) it.copy(name = name.ifBlank { it.name }) else it })
        }
    }

    fun deleteFolder(id: String) {
        update { d ->
            d.copy(
                folders = d.folders.filterNot { it.id == id },
                notes = d.notes.map { if (it.folderId == id) it.copy(trashed = true, deletedAt = System.currentTimeMillis()) else it },
            )
        }
    }

    fun noteCount(folderId: String): Int =
        _data.value.notes.count { it.folderId == folderId && !it.trashed }

    // ---- notes ----

    fun note(id: String): Note? = _data.value.notes.firstOrNull { it.id == id }

    fun notesIn(folderId: String): List<Note> {
        val folder = folder(folderId)
        if (folder != null && folder.smart) return notesMatching(folder.query ?: SmartQuery())
        return _data.value.notes
            .filter { it.folderId == folderId && !it.trashed }
            .sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.updatedAt })
    }

    /** Notes that satisfy a saved smart-folder query. */
    fun notesMatching(query: SmartQuery): List<Note> = _data.value.notes
        .filter { !it.trashed }
        .filter { note -> query.tag == null || note.tags.any { it.equals(query.tag, ignoreCase = true) } }
        .filter { note -> !query.pinnedOnly || note.pinned }
        .filter { note -> !query.lockedOnly || note.locked }
        .sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.updatedAt })

    /** Case-insensitive search over titles and body text, newest first. */
    fun search(text: String): List<Note> {
        val needle = text.trim()
        if (needle.isEmpty()) return emptyList()
        return _data.value.notes
            .filter { !it.trashed }
            .filter { it.title.contains(needle, ignoreCase = true) || it.plainText.contains(needle, ignoreCase = true) }
            .sortedByDescending { it.updatedAt }
    }

    /** Every tag in use, most used first. */
    fun allTags(): List<String> = _data.value.notes
        .filter { !it.trashed }
        .flatMap { it.tags }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { it.key }

    fun createSmartFolder(name: String, query: SmartQuery): Folder {
        val folder = Folder(name = name.ifBlank { "Smart Folder" }, smart = true, query = query)
        update { it.copy(folders = it.folders + folder) }
        return folder
    }

    fun allNotes(): List<Note> = _data.value.notes.filter { !it.trashed }

    fun createNote(folderId: String): Note {
        val note = newNote(folderId).let { it.copy(tags = it.computedTags) }
        update { it.copy(notes = it.notes + note) }
        return note
    }

    fun saveNote(note: Note) {
        val stamped = note.copy(updatedAt = System.currentTimeMillis()).let { it.copy(tags = it.computedTags) }
        update { d -> d.copy(notes = d.notes.map { if (it.id == stamped.id) stamped else it }) }
    }

    fun setPinned(id: String, pinned: Boolean) {
        update { d -> d.copy(notes = d.notes.map { if (it.id == id) it.copy(pinned = pinned, updatedAt = System.currentTimeMillis()) else it }) }
    }

    fun setLocked(id: String, locked: Boolean) {
        update { d -> d.copy(notes = d.notes.map { if (it.id == id) it.copy(locked = locked) else it }) }
    }

    fun trashNote(id: String) {
        update { d ->
            d.copy(notes = d.notes.map { if (it.id == id) it.copy(trashed = true, pinned = false, deletedAt = System.currentTimeMillis()) else it })
        }
    }

    fun restoreNote(id: String) {
        update { d -> d.copy(notes = d.notes.map { if (it.id == id) it.copy(trashed = false, deletedAt = null) else it }) }
    }

    fun deleteForever(id: String) {
        update { d -> d.copy(notes = d.notes.filterNot { it.id == id }) }
    }

    fun moveNote(id: String, folderId: String) {
        update { d -> d.copy(notes = d.notes.map { if (it.id == id) it.copy(folderId = folderId) else it }) }
    }

    fun trashedNotes(): List<Note> = _data.value.notes
        .filter { it.trashed }
        .sortedByDescending { it.deletedAt ?: it.updatedAt }

    // ---- seed ----

    private fun seed() {
        val now = System.currentTimeMillis()
        val notesFolder = Folder(name = "Notes", system = true, createdAt = now)
        val ideas = Folder(name = "Ideas", createdAt = now + 1)
        val work = Folder(name = "Work", createdAt = now + 2)
        val personal = Folder(name = "Personal", createdAt = now + 3)

        fun p(style: ParagraphStyle, text: String) = ParagraphBlock(style = style, text = text)

        val welcome = Note(
            folderId = notesFolder.id,
            createdAt = now,
            updatedAt = now,
            blocks = listOf(
                p(ParagraphStyle.TITLE, "Welcome to Maro Notes"),
                p(ParagraphStyle.BODY, "Everything lives on this device. No account, no sync, no waiting."),
                p(ParagraphStyle.HEADING, "A few things to try"),
                p(ParagraphStyle.BULLET, "Tap the button at the bottom right to start a note"),
                p(ParagraphStyle.BULLET, "Swipe a note to delete it, and undo from the bar below"),
                p(ParagraphStyle.BULLET, "Use the Aa button in a note to change how a line looks"),
            ),
        )
        val ideasNote = Note(
            folderId = notesFolder.id,
            createdAt = now - 90_000,
            updatedAt = now - 90_000,
            blocks = listOf(
                p(ParagraphStyle.TITLE, "Ideas"),
                p(ParagraphStyle.BODY, "A notes app should open before the screen finishes turning on."),
                p(ParagraphStyle.BULLET, "Search that keeps up with typing"),
                p(ParagraphStyle.BULLET, "Nothing between the finger and the page"),
            ),
        )
        val shopping = Note(
            folderId = notesFolder.id,
            createdAt = now - 5_400_000,
            updatedAt = now - 5_400_000,
            blocks = listOf(
                p(ParagraphStyle.TITLE, "Shopping"),
                p(ParagraphStyle.BODY, "Saturday, before the market closes."),
                ChecklistBlock(
                    items = listOf(
                        ChecklistItem(text = "Coffee beans", checked = true),
                        ChecklistItem(text = "Olive oil"),
                        ChecklistItem(text = "Notebook and two pens"),
                    ),
                ),
                p(ParagraphStyle.BODY, "Call about the water heater if there is time."),
            ),
        )
        val workNote = Note(
            folderId = notesFolder.id,
            createdAt = now - 90_000_000,
            updatedAt = now - 90_000_000,
            blocks = listOf(
                p(ParagraphStyle.TITLE, "Monday sync"),
                p(ParagraphStyle.BODY, "Ship the first build, then measure how fast the list scrolls."),
                p(ParagraphStyle.BULLET, "Open a note in under a second"),
                p(ParagraphStyle.BULLET, "Search returns while typing"),
            ),
        )
        val weekend = Note(
            folderId = personal.id,
            createdAt = now - 180_000_000,
            updatedAt = now - 180_000_000,
            blocks = listOf(
                p(ParagraphStyle.TITLE, "Weekend"),
                p(ParagraphStyle.BODY, "Book the train for Friday night, and call about the water heater."),
            ),
        )
        val sketches = Note(
            folderId = ideas.id,
            createdAt = now - 200_000_000,
            updatedAt = now - 200_000_000,
            blocks = listOf(
                p(ParagraphStyle.TITLE, "App sketches"),
                p(ParagraphStyle.BODY, "Three screens is enough: folders, list, page. Everything else is a sheet."),
            ),
        )
        val launch = Note(
            folderId = work.id,
            createdAt = now - 260_000_000,
            updatedAt = now - 260_000_000,
            blocks = listOf(
                p(ParagraphStyle.TITLE, "Launch checklist"),
                p(ParagraphStyle.BULLET, "Signed build"),
                p(ParagraphStyle.BULLET, "Screenshots for the page"),
                p(ParagraphStyle.BULLET, "Write the download page copy"),
            ),
        )

        _data.value = NotesData(
            folders = listOf(notesFolder, ideas, work, personal),
            notes = listOf(welcome, ideasNote, shopping, workNote, weekend, sketches, launch),
            seeded = true,
        )
        writeNow(_data.value)
    }
}
