package maro.notes.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

fun newId(): String = UUID.randomUUID().toString()

/** A saved filter that a smart folder applies to every note. */
@Serializable
data class SmartQuery(
    val tag: String? = null,
    val pinnedOnly: Boolean = false,
    val lockedOnly: Boolean = false,
)

@Serializable
data class Folder(
    val id: String = newId(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val system: Boolean = false,
    /** True when this folder shows the result of [query] instead of its own notes. */
    val smart: Boolean = false,
    val query: SmartQuery? = null,
)

@Serializable
data class Note(
    val id: String = newId(),
    val folderId: String,
    val blocks: List<Block> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val pinned: Boolean = false,
    val tags: List<String> = emptyList(),
    val locked: Boolean = false,
    val trashed: Boolean = false,
    val deletedAt: Long? = null,
) {
    val title: String
        get() {
            val first = blocks.firstOrNull()
            if (first is ParagraphBlock && first.style == ParagraphStyle.TITLE) {
                val t = first.text.trim()
                if (t.isNotEmpty()) return t
            }
            val any = plainText.trim().lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
            return any
        }

    val plainText: String
        get() = blocks.joinToString("\n") { b ->
            when (b) {
                is ParagraphBlock -> b.text
                is ChecklistBlock -> b.items.joinToString("\n") { it.text }
                is ImageBlock -> ""
                is FileBlock -> b.name
                is TableBlock -> b.rows.joinToString("\n") { row -> row.joinToString("  ") }
                is DividerBlock -> ""
            }
        }

    val preview: String
        get() {
            val body = blocks.drop(1).joinToString(" ") { b ->
                when (b) {
                    is ParagraphBlock -> b.text
                    is ChecklistBlock -> b.items.joinToString(" ") { it.text }
                    is ImageBlock -> "Image"
                    is FileBlock -> b.name
                    is TableBlock -> "Table"
                    is DividerBlock -> ""
                }
            }.replace('\n', ' ').trim()
            return body
        }

    /** Tags written as #tag anywhere in the note. */
    val computedTags: List<String>
        get() {
            val found = Regex("#([\\p{L}0-9_]+)").findAll(plainText).map { it.groupValues[1].lowercase() }
            return found.distinct().toList()
        }

    val isEmpty: Boolean
        get() = blocks.all { b ->
            when (b) {
                is ParagraphBlock -> b.text.isBlank()
                is ChecklistBlock -> b.items.all { it.text.isBlank() }
                else -> false
            }
        }
}

@Serializable
sealed class Block {
    abstract val id: String
}

@Serializable
enum class ParagraphStyle { TITLE, HEADING, SUBHEADING, BODY, MONO, BULLET, DASH, NUMBERED, QUOTE }

@Serializable
@SerialName("para")
data class ParagraphBlock(
    override val id: String = newId(),
    val style: ParagraphStyle = ParagraphStyle.BODY,
    val text: String = "",
) : Block()

@Serializable
data class ChecklistItem(
    val id: String = newId(),
    val text: String = "",
    val checked: Boolean = false,
)

@Serializable
@SerialName("check")
data class ChecklistBlock(
    override val id: String = newId(),
    val items: List<ChecklistItem> = listOf(ChecklistItem()),
) : Block()

@Serializable
@SerialName("image")
data class ImageBlock(
    override val id: String = newId(),
    val path: String = "",
) : Block()

/** A file the user attached to the note: copied into app storage, opened on tap. */
@Serializable
@SerialName("file")
data class FileBlock(
    override val id: String = newId(),
    val path: String = "",
    val name: String = "",
    val mime: String = "",
    val size: Long = 0L,
) : Block()

@Serializable
@SerialName("table")
data class TableBlock(
    override val id: String = newId(),
    val rows: List<List<String>> = listOf(listOf("", ""), listOf("", "")),
) : Block()

@Serializable
@SerialName("divider")
data class DividerBlock(override val id: String = newId()) : Block()

fun newNote(folderId: String): Note = Note(
    folderId = folderId,
    blocks = listOf(ParagraphBlock(style = ParagraphStyle.TITLE)),
)
