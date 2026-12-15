package maro.notes.feature.editor

import android.os.SystemClock
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import maro.notes.data.Block
import maro.notes.data.ChecklistBlock
import maro.notes.data.ChecklistItem
import maro.notes.data.Graph
import maro.notes.data.FileBlock
import maro.notes.data.ImageBlock
import maro.notes.data.Note
import maro.notes.data.ParagraphBlock
import maro.notes.data.ParagraphStyle
import maro.notes.data.TableBlock
import maro.notes.data.newId

/**
 * Owns the edited note: its blocks, the undo history and every mutation the
 * editor performs. The screen only renders [blocks] and calls these methods.
 */
class EditorViewModel(private val noteId: String) : ViewModel() {

    private val initial: Note? = Graph.repo.note(noteId)

    /** Current blocks in document order. */
    val blocks = mutableStateListOf<Block>().apply {
        addAll(initial?.blocks?.ifEmpty { listOf(ParagraphBlock(style = ParagraphStyle.TITLE)) }
            ?: listOf(ParagraphBlock(style = ParagraphStyle.TITLE)))
    }

    /** Created date of the note, shown above the title. */
    val createdAt: Long = initial?.createdAt ?: System.currentTimeMillis()

    private val undoStack = mutableStateListOf<List<Block>>()
    private val redoStack = mutableStateListOf<List<Block>>()
    private var lastEditAt = 0L
    private var lastEditBlock: String? = null

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    private fun persist() {
        val note = initial ?: return
        Graph.repo.saveNote(note.copy(blocks = blocks.toList()))
    }

    private fun recordUndo(blockId: String?) {
        val now = SystemClock.uptimeMillis()
        if (now - lastEditAt < 700 && blockId != null && blockId == lastEditBlock) {
            lastEditAt = now
            return
        }
        undoStack.add(blocks.toList())
        if (undoStack.size > 80) undoStack.removeAt(0)
        redoStack.clear()
        lastEditAt = now
        lastEditBlock = blockId
    }

    /** Replaces a paragraph's text. */
    fun setText(id: String, text: String) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index < 0) return
        val block = blocks[index] as? ParagraphBlock ?: return
        recordUndo(id)
        blocks[index] = block.copy(text = text)
        persist()
    }

    /** Inserts a paragraph after [id] and returns the new block id to focus. */
    fun insertAfter(id: String, text: String): String? {
        val index = blocks.indexOfFirst { it.id == id }
        if (index < 0) return null
        val current = blocks[index]
        val style = when {
            current is ParagraphBlock && current.style == ParagraphStyle.TITLE -> ParagraphStyle.BODY
            current is ParagraphBlock -> current.style
            else -> ParagraphStyle.BODY
        }
        recordUndo(id)
        val block = ParagraphBlock(id = newId(), style = style, text = text)
        blocks.add(index + 1, block)
        persist()
        return block.id
    }

    /** Deletes a paragraph and returns the block id to focus, if any. */
    fun deleteBlock(id: String): String? {
        val index = blocks.indexOfFirst { it.id == id }
        if (index <= 0 || blocks.size <= 1) return null
        recordUndo(id)
        blocks.removeAt(index)
        persist()
        return blocks[(index - 1).coerceAtLeast(0)].id
    }

    /** Changes a paragraph's style. */
    fun setStyle(id: String, style: ParagraphStyle) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index < 0) return
        val block = blocks[index] as? ParagraphBlock ?: return
        recordUndo(id)
        blocks[index] = block.copy(style = style)
        persist()
    }

    /** Inserts a block after the anchor. */
    fun insertBlockAfter(anchor: String?, block: Block) {
        val index = blocks.indexOfFirst { it.id == anchor }
        val at = if (index < 0) blocks.size else index + 1
        recordUndo(anchor)
        blocks.add(at, block)
        persist()
    }

    /** Turns the anchor paragraph into a checklist, or a checklist back into text. */
    fun toggleChecklist(anchor: String?) {
        val index = blocks.indexOfFirst { it.id == anchor }
        if (index < 0) return
        val block = blocks[index]
        recordUndo(anchor)
        when (block) {
            is ChecklistBlock -> blocks[index] = ParagraphBlock(
                id = block.id,
                style = ParagraphStyle.BODY,
                text = block.items.joinToString("\n") { it.text },
            )
            is ParagraphBlock -> blocks[index] = ChecklistBlock(
                id = block.id,
                items = listOf(ChecklistItem(text = block.text)),
            )
            else -> return
        }
        persist()
    }

    fun setItemText(blockId: String, itemId: String, text: String) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val block = blocks[index] as? ChecklistBlock ?: return
        recordUndo(blockId)
        blocks[index] = block.copy(items = block.items.map { if (it.id == itemId) it.copy(text = text) else it })
        persist()
    }

    fun toggleItem(blockId: String, itemId: String) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val block = blocks[index] as? ChecklistBlock ?: return
        recordUndo(blockId)
        blocks[index] = block.copy(items = block.items.map { if (it.id == itemId) it.copy(checked = !it.checked) else it })
        persist()
    }

    /** Inserts a checklist item after [itemId] and returns its id. */
    fun insertItemAfter(blockId: String, itemId: String, text: String): String? {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return null
        val block = blocks[index] as? ChecklistBlock ?: return null
        val position = block.items.indexOfFirst { it.id == itemId }
        if (position < 0) return null
        val item = ChecklistItem(text = text)
        recordUndo(blockId)
        val items = block.items.toMutableList().apply { add(position + 1, item) }
        blocks[index] = block.copy(items = items)
        persist()
        return item.id
    }

    /** Removes a checklist item, collapsing the checklist to text when it empties. */
    fun removeItem(blockId: String, itemId: String): String? {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return null
        val block = blocks[index] as? ChecklistBlock ?: return null
        val position = block.items.indexOfFirst { it.id == itemId }
        if (position < 0) return null
        recordUndo(blockId)
        if (block.items.size <= 1) {
            blocks[index] = ParagraphBlock(id = block.id, style = ParagraphStyle.BODY, text = "")
            persist()
            return block.id
        }
        val items = block.items.toMutableList().apply { removeAt(position) }
        blocks[index] = block.copy(items = items)
        persist()
        return items[(position - 1).coerceAtLeast(0)].id
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        redoStack.add(blocks.toList())
        val snapshot = undoStack.removeAt(undoStack.lastIndex)
        blocks.clear()
        blocks.addAll(snapshot)
        lastEditBlock = null
        persist()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        undoStack.add(blocks.toList())
        val snapshot = redoStack.removeAt(redoStack.lastIndex)
        blocks.clear()
        blocks.addAll(snapshot)
        lastEditBlock = null
        persist()
    }

    /** Replaces one table cell. */
    fun setCell(blockId: String, row: Int, col: Int, text: String) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val block = blocks[index] as? TableBlock ?: return
        if (row !in block.rows.indices || col !in block.rows[row].indices) return
        recordUndo(blockId)
        val rows = block.rows.mapIndexed { r, cells ->
            if (r != row) cells else cells.mapIndexed { c, value -> if (c == col) text else value }
        }
        blocks[index] = block.copy(rows = rows)
        persist()
    }

    /** Appends an empty row to a table. */
    fun addRow(blockId: String) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val block = blocks[index] as? TableBlock ?: return
        val width = block.rows.firstOrNull()?.size ?: 2
        recordUndo(blockId)
        blocks[index] = block.copy(rows = block.rows + listOf(List(width) { "" }))
        persist()
    }

    /** Appends an empty column to a table. */
    fun addColumn(blockId: String) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val block = blocks[index] as? TableBlock ?: return
        recordUndo(blockId)
        blocks[index] = block.copy(rows = block.rows.map { it + "" })
        persist()
    }

    /** Removes the last row, keeping at least one. */
    fun removeRow(blockId: String) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val block = blocks[index] as? TableBlock ?: return
        if (block.rows.size <= 1) return
        recordUndo(blockId)
        blocks[index] = block.copy(rows = block.rows.dropLast(1))
        persist()
    }

    /** Removes the last column, keeping at least one. */
    fun removeColumn(blockId: String) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val block = blocks[index] as? TableBlock ?: return
        if ((block.rows.firstOrNull()?.size ?: 0) <= 1) return
        recordUndo(blockId)
        blocks[index] = block.copy(rows = block.rows.map { it.dropLast(1) })
        persist()
    }

    /** Inserts a table after the anchor. */
    fun insertTable(anchor: String?) {
        insertBlockAfter(anchor, TableBlock())
    }

    /** Writes the current blocks to disk immediately. */
    fun flush() {
        persist()
        Graph.repo.flush()
    }

    /** Adds a picked image after the anchor. */
    fun addImage(path: String, anchor: String?) {
        insertBlockAfter(anchor, ImageBlock(path = path))
    }

    /** Adds an attached file after the anchor. */
    fun addFile(path: String, name: String, mime: String, size: Long, anchor: String?) {
        insertBlockAfter(anchor, FileBlock(path = path, name = name, mime = mime, size = size))
    }
}
