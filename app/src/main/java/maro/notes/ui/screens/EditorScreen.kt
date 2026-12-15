package maro.notes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import maro.notes.data.ChecklistItem
import maro.notes.util.ImageStore
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import maro.notes.data.Block
import maro.notes.data.ChecklistBlock
import maro.notes.data.DividerBlock
import maro.notes.data.Graph
import maro.notes.data.ImageBlock
import maro.notes.data.Note
import maro.notes.data.ParagraphBlock
import maro.notes.data.ParagraphStyle
import maro.notes.data.TableBlock
import maro.notes.data.newId
import maro.notes.ui.LocalStrings
import maro.notes.ui.theme.MaroText
import maro.notes.ui.Strings
import maro.notes.ui.components.Icons
import maro.notes.ui.components.RowDivider
import maro.notes.ui.components.ToolbarIcon
import maro.notes.ui.components.TopBar
import maro.notes.ui.components.pressable
import maro.notes.ui.theme.Inter
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroColors
import maro.notes.util.formatEditorDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(noteId: String, backLabel: String, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val colors = LocalMaroColors.current
    val repo = Graph.repo
    val initial: Note? = remember(noteId) { repo.note(noteId) }
    if (initial == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val blocks = remember(noteId) {
        mutableStateListOf<Block>().apply {
            val source = initial.blocks.ifEmpty { listOf(ParagraphBlock(style = ParagraphStyle.TITLE)) }
            addAll(source)
        }
    }
    val focusRequesters = remember { mutableStateMapOf<String, FocusRequester>() }
    var focusId by remember { mutableStateOf<String?>(null) }
    var activeId by remember { mutableStateOf<String?>(null) }
    var showFormat by remember { mutableStateOf(false) }
    val undoStack = remember { mutableStateListOf<List<Block>>() }
    val redoStack = remember { mutableStateListOf<List<Block>>() }
    var lastEditAt by remember { mutableStateOf(0L) }
    var lastEditBlock by remember { mutableStateOf<String?>(null) }
    val keyboard = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun persist() {
        repo.saveNote(initial.copy(blocks = blocks.toList()))
    }

    LaunchedEffect(focusId) {
        val id = focusId
        if (id != null) {
            focusRequesters[id]?.requestFocus()
        }
    }

    fun recordUndo(blockId: String?) {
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

    fun setText(id: String, text: String) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index < 0) return
        val block = blocks[index]
        if (block is ParagraphBlock) {
            recordUndo(id)
            blocks[index] = block.copy(text = text)
            persist()
        }
    }

    fun insertAfter(id: String, text: String) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index < 0) return
        val current = blocks[index]
        val style = when {
            current is ParagraphBlock && current.style == ParagraphStyle.TITLE -> ParagraphStyle.BODY
            current is ParagraphBlock -> current.style
            else -> ParagraphStyle.BODY
        }
        recordUndo(id)
        val block = ParagraphBlock(id = newId(), style = style, text = text)
        blocks.add(index + 1, block)
        focusId = block.id
        persist()
    }

    fun deleteBlock(id: String) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index <= 0 || blocks.size <= 1) return
        recordUndo(id)
        blocks.removeAt(index)
        focusId = blocks[(index - 1).coerceAtLeast(0)].id
        persist()
    }

    fun setStyle(id: String, style: ParagraphStyle) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index < 0) return
        val block = blocks[index]
        if (block is ParagraphBlock) {
            recordUndo(id)
            blocks[index] = block.copy(style = style)
            persist()
        }
    }

    fun anchorId(): String? = activeId ?: blocks.lastOrNull()?.id

    fun insertBlockAfterAnchor(block: Block) {
        val anchor = anchorId()
        val index = blocks.indexOfFirst { it.id == anchor }
        val at = if (index < 0) blocks.size else index + 1
        recordUndo(anchor)
        blocks.add(at, block)
        persist()
    }

    fun toggleChecklist() {
        val anchor = anchorId() ?: return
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

    fun insertItemAfter(blockId: String, itemId: String, text: String) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val block = blocks[index] as? ChecklistBlock ?: return
        val position = block.items.indexOfFirst { it.id == itemId }
        if (position < 0) return
        val item = ChecklistItem(text = text)
        recordUndo(blockId)
        val items = block.items.toMutableList().apply { add(position + 1, item) }
        blocks[index] = block.copy(items = items)
        focusId = item.id
        persist()
    }

    fun removeItem(blockId: String, itemId: String) {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return
        val block = blocks[index] as? ChecklistBlock ?: return
        val position = block.items.indexOfFirst { it.id == itemId }
        if (position < 0) return
        recordUndo(blockId)
        if (block.items.size <= 1) {
            blocks[index] = ParagraphBlock(id = block.id, style = ParagraphStyle.BODY, text = "")
        } else {
            val items = block.items.toMutableList().apply { removeAt(position) }
            blocks[index] = block.copy(items = items)
            focusId = items[(position - 1).coerceAtLeast(0)].id
        }
        persist()
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val path = ImageStore.import(context, uri)
                if (path != null) {
                    withContext(Dispatchers.Main) {
                        insertBlockAfterAnchor(ImageBlock(path = path))
                    }
                }
            }
        }
    }

    fun close() {
        persist()
        repo.flush()
        keyboard?.hide()
        onBack()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.card)
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
            .imePadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            TopBar(
                onBack = { close() },
                backLabel = backLabel,
                actions = {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .pressable(onClick = { close() })
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(strings.done, style = MaroText.button.copy(fontWeight = FontWeight.SemiBold), color = colors.accent)
                    }
                },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp),
            ) {
                Spacer(Modifier.height(6.dp))
                Text(formatEditorDate(initial.createdAt), style = MaroText.footnote, color = colors.secondaryLabel)
                Spacer(Modifier.height(10.dp))
                blocks.forEachIndexed { index, block ->
                    when (block) {
                        is ParagraphBlock -> ParagraphField(
                            block = block,
                            colors = colors,
                            strings = strings,
                            index = index,
                            focusRequester = focusRequesters.getOrPut(block.id) { FocusRequester() },
                            onTextChange = { newText ->
                                val newline = newText.indexOf('\n')
                                if (newline >= 0) {
                                    setText(block.id, newText.substring(0, newline))
                                    insertAfter(block.id, newText.substring(newline + 1))
                                } else {
                                    setText(block.id, newText)
                                }
                            },
                            onBackspaceEmpty = { deleteBlock(block.id) },
                            onFocused = { activeId = block.id },
                        )
                        is ChecklistBlock -> ChecklistField(
                            block = block,
                            focusRequesters = focusRequesters,
                            onItemText = { itemId, newText ->
                                val newline = newText.indexOf('\n')
                                if (newline >= 0) {
                                    setItemText(block.id, itemId, newText.substring(0, newline))
                                    insertItemAfter(block.id, itemId, newText.substring(newline + 1))
                                } else {
                                    setItemText(block.id, itemId, newText)
                                }
                            },
                            onToggle = { itemId -> toggleItem(block.id, itemId) },
                            onBackspaceEmpty = { itemId -> removeItem(block.id, itemId) },
                            onFocused = { activeId = block.id },
                        )
                        is ImageBlock -> ImageField(block = block)
                        is TableBlock -> PlaceholderBlock("Table")
                        is DividerBlock -> PlaceholderBlock("Divider")
                    }
                }
                Spacer(Modifier.height(160.dp))
            }
            RowDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.barBackground)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AaButton(onClick = {
                    activeId = activeId ?: blocks.lastOrNull()?.id
                    showFormat = true
                })
                ToolbarIcon(Icons.Checklist, label = "Checklist", onClick = { toggleChecklist() })
                ToolbarIcon(Icons.Image, label = "Image", onClick = {
                    activeId = activeId ?: blocks.lastOrNull()?.id
                    pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                })
                Spacer(Modifier.weight(1f))
                ToolbarIcon(Icons.Undo, label = "Undo", onClick = { undo() }, enabled = undoStack.isNotEmpty())
                ToolbarIcon(Icons.Redo, label = "Redo", onClick = { redo() }, enabled = redoStack.isNotEmpty())
            }
        }
    }

    if (showFormat) {
        ModalBottomSheet(
            onDismissRequest = { showFormat = false },
            sheetState = sheetState,
            containerColor = colors.card,
        ) {
            Column(Modifier.padding(bottom = 24.dp)) {
                Text(
                    strings.format,
                    style = MaroText.rowTitle,
                    color = colors.secondaryLabel,
                    modifier = Modifier.padding(start = 20.dp, bottom = 8.dp),
                )
                ParagraphStyle.entries.forEach { style ->
                    StyleRow(style = style, strings = strings, onClick = {
                        val target = activeId
                        if (target != null) setStyle(target, style)
                        showFormat = false
                    })
                }
            }
        }
    }
}

@Composable
private fun ChecklistField(
    block: ChecklistBlock,
    focusRequesters: MutableMap<String, FocusRequester>,
    onItemText: (String, String) -> Unit,
    onToggle: (String) -> Unit,
    onBackspaceEmpty: (String) -> Unit,
    onFocused: () -> Unit,
) {
    val colors = LocalMaroColors.current
    Column(Modifier.fillMaxWidth()) {
        block.items.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .pressable(onClick = { onToggle(item.id) }),
                    contentAlignment = Alignment.Center,
                ) {
                    val progress by animateFloatAsState(
                        targetValue = if (item.checked) 1f else 0f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "check",
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(colors.accent.copy(alpha = progress))
                            .border(
                                width = 1.5.dp,
                                color = if (item.checked) colors.accent else colors.tertiaryLabel,
                                shape = androidx.compose.foundation.shape.CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (progress > 0.05f) {
                            Icon(
                                imageVector = Icons.Check,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = progress),
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
                BasicTextField(
                    value = item.text,
                    onValueChange = { onItemText(item.id, it) },
                    textStyle = blockStyle(ParagraphStyle.BODY).copy(
                        color = if (item.checked) colors.secondaryLabel else colors.label,
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 5.dp)
                        .focusRequester(focusRequesters.getOrPut(item.id) { FocusRequester() })
                        .onFocusChanged { if (it.isFocused) onFocused() }
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace && item.text.isEmpty()) {
                                onBackspaceEmpty(item.id)
                                true
                            } else false
                        },
                )
            }
        }
    }
}

@Composable
private fun ImageField(block: ImageBlock) {
    val colors = LocalMaroColors.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = block.path) {
        value = withContext(Dispatchers.IO) { ImageStore.decode(block.path) }
    }
    val alpha by animateFloatAsState(
        targetValue = if (bitmap != null) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "image",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.searchFill)
            .aspectRatio(4f / 3f),
        contentAlignment = Alignment.Center,
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = alpha,
            )
        }
    }
}

@Composable
private fun AaButton(onClick: () -> Unit) {
    val colors = LocalMaroColors.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Aa",
            style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 18.sp),
            color = colors.accent,
        )
    }
}

@Composable
private fun StyleRow(style: ParagraphStyle, strings: Strings, onClick: () -> Unit) {
    val colors = LocalMaroColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = strings.styleName(style),
            style = stylePreview(style),
            color = colors.label,
        )
    }
}

private fun stylePreview(style: ParagraphStyle): TextStyle = when (style) {
    ParagraphStyle.TITLE -> TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    ParagraphStyle.HEADING -> TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 19.sp)
    ParagraphStyle.SUBHEADING -> TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
    ParagraphStyle.BODY -> TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 17.sp)
    ParagraphStyle.MONO -> TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp)
    ParagraphStyle.BULLET -> TextStyle(fontFamily = Inter, fontSize = 17.sp)
    ParagraphStyle.DASH -> TextStyle(fontFamily = Inter, fontSize = 17.sp)
    ParagraphStyle.NUMBERED -> TextStyle(fontFamily = Inter, fontSize = 17.sp)
    ParagraphStyle.QUOTE -> TextStyle(fontFamily = Inter, fontSize = 17.sp)
}

@Composable
private fun PlaceholderBlock(label: String) {
    val colors = LocalMaroColors.current
    Text(label, style = MaroText.rowSubtitle, color = colors.tertiaryLabel, modifier = Modifier.padding(vertical = 6.dp))
}

@Composable
private fun ParagraphField(
    block: ParagraphBlock,
    colors: MaroColors,
    strings: Strings,
    index: Int,
    focusRequester: FocusRequester,
    onTextChange: (String) -> Unit,
    onBackspaceEmpty: () -> Unit,
    onFocused: () -> Unit,
) {
    val style = blockStyle(block.style)
    val placeholder = when {
        block.style == ParagraphStyle.TITLE -> strings.noteTitleHint
        block.style == ParagraphStyle.BODY && index == 1 -> strings.noteBodyHint
        else -> ""
    }
    val marker = markerFor(block.style)
    Row(Modifier.fillMaxWidth().padding(vertical = blockSpacing(block.style))) {
        if (marker != null) {
            Text(text = marker, style = style, color = colors.secondaryLabel, modifier = Modifier.width(24.dp))
        }
        if (block.style == ParagraphStyle.QUOTE) {
            Box(
                Modifier
                    .padding(end = 10.dp)
                    .width(3.dp)
                    .height(20.dp)
                    .background(colors.accent),
            )
        }
        BasicTextField(
            value = block.text,
            onValueChange = onTextChange,
            textStyle = style.copy(color = colors.label),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onFocusChanged { if (it.isFocused) onFocused() }
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace && block.text.isEmpty()) {
                        onBackspaceEmpty()
                        true
                    } else false
                },
            decorationBox = { innerTextField ->
                Box {
                    if (block.text.isEmpty() && placeholder.isNotEmpty()) {
                        Text(placeholder, style = style.copy(color = colors.tertiaryLabel))
                    }
                    innerTextField()
                }
            },
        )
    }
}

private fun markerFor(style: ParagraphStyle): String? = when (style) {
    ParagraphStyle.BULLET -> "\u2022"
    ParagraphStyle.DASH -> "\u2013"
    ParagraphStyle.NUMBERED -> "1."
    else -> null
}

private fun blockSpacing(style: ParagraphStyle) = when (style) {
    ParagraphStyle.TITLE -> 2.dp
    ParagraphStyle.HEADING -> 6.dp
    ParagraphStyle.SUBHEADING -> 4.dp
    else -> 3.dp
}

private fun blockStyle(style: ParagraphStyle): TextStyle = when (style) {
    ParagraphStyle.TITLE -> TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.3).sp)
    ParagraphStyle.HEADING -> TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp)
    ParagraphStyle.SUBHEADING -> TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 23.sp)
    ParagraphStyle.BODY -> TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 24.sp)
    ParagraphStyle.MONO -> TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp, lineHeight = 21.sp)
    ParagraphStyle.BULLET -> TextStyle(fontFamily = Inter, fontSize = 17.sp, lineHeight = 24.sp)
    ParagraphStyle.DASH -> TextStyle(fontFamily = Inter, fontSize = 17.sp, lineHeight = 24.sp)
    ParagraphStyle.NUMBERED -> TextStyle(fontFamily = Inter, fontSize = 17.sp, lineHeight = 24.sp)
    ParagraphStyle.QUOTE -> TextStyle(fontFamily = Inter, fontSize = 17.sp, lineHeight = 24.sp)
}
