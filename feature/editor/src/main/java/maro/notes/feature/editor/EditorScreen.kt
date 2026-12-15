package maro.notes.feature.editor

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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import maro.notes.data.ChecklistItem
import maro.notes.util.AttachmentStore
import maro.notes.util.ExportLine
import maro.notes.util.Exporter
import maro.notes.util.ImageStore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import maro.notes.data.Block
import maro.notes.data.ChecklistBlock
import maro.notes.data.DividerBlock
import maro.notes.data.Graph
import maro.notes.data.FileBlock
import maro.notes.data.ImageBlock
import maro.notes.data.Note
import maro.notes.data.ParagraphBlock
import maro.notes.data.ParagraphStyle
import maro.notes.data.TableBlock
import maro.notes.data.newId
import maro.notes.ui.LocalMaroActivityResults
import maro.notes.ui.LocalStrings
import maro.notes.ui.theme.MaroText
import maro.notes.ui.theme.squircle
import maro.notes.ui.Strings
import maro.notes.ui.components.FloatingSheet
import maro.notes.ui.components.IosPopover
import maro.notes.ui.components.PopoverItem
import maro.notes.ui.components.GlassCircle
import maro.notes.ui.components.GlassGroup
import maro.notes.ui.components.GroupButton
import maro.notes.ui.components.Icons
import maro.notes.ui.components.mirrorForRtl
import maro.notes.ui.components.RowDivider
import maro.notes.ui.components.ToolbarIcon
import maro.notes.ui.components.TopBar
import maro.notes.ui.components.pressable
import maro.notes.ui.theme.Latin
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroColors
import maro.notes.util.formatEditorDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    noteId: String,
    backLabel: String,
    onBack: () -> Unit,
    onShare: (String) -> Unit = {},
    onNewNote: () -> Unit = {},
) {
    val strings = LocalStrings.current
    val colors = LocalMaroColors.current
    val vm: EditorViewModel = viewModel(
        key = "editor-$noteId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = EditorViewModel(noteId) as T
        },
    )
    val blocks = vm.blocks
    val focusRequesters = remember { mutableStateMapOf<String, FocusRequester>() }
    var focusId by remember { mutableStateOf<String?>(null) }
    var activeId by remember { mutableStateOf<String?>(null) }
    var showFormat by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun anchorId(): String? = activeId ?: blocks.lastOrNull()?.id

    LaunchedEffect(focusId) {
        val id = focusId
        if (id != null) focusRequesters[id]?.requestFocus()
    }

    val activityResults = LocalMaroActivityResults.current

    fun onImagePicked(uri: android.net.Uri?) {
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val path = runCatching { ImageStore.import(context, uri) }.getOrNull()
                if (path != null) {
                    withContext(Dispatchers.Main) { vm.addImage(path, anchorId()) }
                }
            }
        }
    }

    fun onFilePicked(uri: android.net.Uri?) {
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                // Any provider can fail here (revoked permission, dead stream, odd
                // cursor). Nothing on this path may take the app down.
                val described = runCatching {
                    val (name, size) = AttachmentStore.describe(context, uri)
                    val mime = AttachmentStore.mimeOf(context, uri)
                    val path = AttachmentStore.import(context, uri, name)
                    if (path == null) null else Triple(path, name, size) to mime
                }.getOrNull()
                if (described != null) {
                    val (info, mime) = described
                    withContext(Dispatchers.Main) {
                        vm.addFile(info.first, info.second, mime, info.third, anchorId())
                    }
                }
            }
        }
    }

    DisposableEffect(activityResults) {
        activityResults?.onImagePicked = { uri -> onImagePicked(uri) }
        activityResults?.onFilePicked = { uri -> onFilePicked(uri) }
        onDispose {
            activityResults?.onImagePicked = null
            activityResults?.onFilePicked = null
        }
    }

    fun exportLines(): List<ExportLine> = buildList {
        blocks.forEach { block ->
            when (block) {
                is ParagraphBlock -> add(
                    ExportLine(
                        text = block.text,
                        bold = block.style == ParagraphStyle.TITLE || block.style == ParagraphStyle.HEADING,
                        size = when (block.style) {
                            ParagraphStyle.TITLE -> 22f
                            ParagraphStyle.HEADING -> 16f
                            ParagraphStyle.SUBHEADING -> 13f
                            else -> 11f
                        },
                        indent = when (block.style) {
                            ParagraphStyle.BULLET, ParagraphStyle.DASH, ParagraphStyle.NUMBERED, ParagraphStyle.QUOTE -> 14f
                            else -> 0f
                        },
                    ),
                )
                is ChecklistBlock -> block.items.forEach { item ->
                    add(ExportLine((if (item.checked) "\u2611  " else "\u2610  ") + item.text, indent = 8f))
                }
                is TableBlock -> block.rows.forEach { row -> add(ExportLine(row.joinToString("  |  "))) }
                is FileBlock -> add(ExportLine("Attachment: ${block.name}", size = 10f))
                is ImageBlock -> add(ExportLine("[Image]", size = 10f))
                is DividerBlock -> add(ExportLine("\u2014\u2014\u2014", size = 10f))
            }
        }
    }

    fun export(pdf: Boolean) {
        vm.flush()
        val heading = blocks.filterIsInstance<ParagraphBlock>().firstOrNull()?.text.orEmpty()
        val lines = exportLines()
        scope.launch(Dispatchers.IO) {
            val file = if (pdf) {
                Exporter.writePdf(context, heading, lines)
            } else {
                Exporter.writeDocx(context, heading, lines)
            }
            if (file != null) {
                withContext(Dispatchers.Main) {
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.files",
                        file,
                    )
                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND)
                        .setType(if (pdf) "application/pdf" else "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                        .putExtra(android.content.Intent.EXTRA_STREAM, uri)
                        .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    runCatching { context.startActivity(android.content.Intent.createChooser(intent, file.name)) }
                }
            }
        }
    }

    fun noteText(): String = buildString {
        blocks.forEach { block ->
            when (block) {
                is ParagraphBlock -> appendLine(block.text)
                is ChecklistBlock -> block.items.forEach { item ->
                    appendLine((if (item.checked) "[x] " else "[ ] ") + item.text)
                }
                is TableBlock -> block.rows.forEach { row -> appendLine(row.joinToString(" | ")) }
                is FileBlock -> appendLine(block.name)
                is ImageBlock -> Unit
                is DividerBlock -> appendLine("---")
            }
        }
    }.trim()

    fun close() {
        vm.flush()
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassCircle(
                    icon = Icons.ChevronLeft,
                    onClick = { close() },
                    contentDescription = backLabel,
                    iconSize = 22.dp,
                    modifier = Modifier.mirrorForRtl(),
                )
                Spacer(Modifier.weight(1f))
                GlassGroup {
                    GroupButton(Icons.Undo, onClick = { vm.undo() }, enabled = vm.canUndo, contentDescription = strings.undo)
                    GroupButton(Icons.Redo, onClick = { vm.redo() }, enabled = vm.canRedo, contentDescription = strings.redo)
                    GroupButton(Icons.Share, onClick = { onShare(noteText()) }, contentDescription = strings.share)
                    IosPopover(
                        expanded = showMore,
                        onDismiss = { showMore = false },
                        anchor = { GroupButton(Icons.More, onClick = { showMore = true }, contentDescription = strings.more) },
                    ) {
                        PopoverItem(text = strings.styleTable, onClick = { showMore = false; vm.insertTable(anchorId()) }, icon = Icons.Table)
                        PopoverItem(
                            text = strings.styleImage,
                            onClick = {
                                showMore = false
                                activeId = activeId ?: blocks.lastOrNull()?.id
                                activityResults?.pickImage?.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            icon = Icons.Image,
                        )
                        PopoverItem(
                            text = strings.attach,
                            onClick = {
                                showMore = false
                                activeId = activeId ?: blocks.lastOrNull()?.id
                                activityResults?.pickFile?.launch(arrayOf("*/*"))
                            },
                            icon = Icons.Paperclip,
                        )
                        PopoverItem(text = strings.exportPdf, onClick = { showMore = false; export(pdf = true) })
                        PopoverItem(text = strings.exportDocx, onClick = { showMore = false; export(pdf = false) })
                    }
                }
                Spacer(Modifier.width(8.dp))
                GlassCircle(
                    icon = Icons.Check,
                    onClick = { close() },
                    contentDescription = strings.done,
                    filled = true,
                    iconSize = 20.dp,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp),
            ) {
                Spacer(Modifier.height(6.dp))
                Text(formatEditorDate(vm.createdAt, strings.isArabic), style = MaroText.footnote, color = colors.secondaryLabel)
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
                                    vm.setText(block.id, newText.substring(0, newline))
                                    focusId = vm.insertAfter(block.id, newText.substring(newline + 1))
                                } else {
                                    vm.setText(block.id, newText)
                                }
                            },
                            onBackspaceEmpty = { focusId = vm.deleteBlock(block.id) },
                            onFocused = { activeId = block.id },
                        )
                        is ChecklistBlock -> ChecklistField(
                            block = block,
                            focusRequesters = focusRequesters,
                            onItemText = { itemId, newText ->
                                val newline = newText.indexOf('\n')
                                if (newline >= 0) {
                                    vm.setItemText(block.id, itemId, newText.substring(0, newline))
                                    focusId = vm.insertItemAfter(block.id, itemId, newText.substring(newline + 1))
                                } else {
                                    vm.setItemText(block.id, itemId, newText)
                                }
                            },
                            onToggle = { itemId -> vm.toggleItem(block.id, itemId) },
                            onBackspaceEmpty = { itemId -> focusId = vm.removeItem(block.id, itemId) },
                            onFocused = { activeId = block.id },
                        )
                        is ImageBlock -> ImageField(block = block)
                        is FileBlock -> FileField(block = block)
                        is TableBlock -> TableField(
                            block = block,
                            onCell = { row, col, text -> vm.setCell(block.id, row, col, text) },
                            onAddRow = { vm.addRow(block.id) },
                            onAddColumn = { vm.addColumn(block.id) },
                            onRemoveRow = { vm.removeRow(block.id) },
                            onRemoveColumn = { vm.removeColumn(block.id) },
                        )
                        is DividerBlock -> Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .height(0.5.dp)
                                .background(colors.separator),
                        )
                    }
                }
                Spacer(Modifier.height(160.dp))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                GlassGroup {
                    GroupButton(Icons.Checklist, onClick = { vm.toggleChecklist(anchorId()) }, contentDescription = strings.checklist)
                    GroupButton(Icons.Paperclip, onClick = {
                        activeId = activeId ?: blocks.lastOrNull()?.id
                        activityResults?.pickFile?.launch(arrayOf("*/*"))
                    }, contentDescription = strings.attach)
                    GroupButton(label = "Aa", onClick = {
                        activeId = activeId ?: blocks.lastOrNull()?.id
                        showFormat = true
                    })
                }
                GlassCircle(
                    icon = Icons.Compose,
                    onClick = onNewNote,
                    iconSize = 21.dp,
                )
            }
        }
    }

    if (showFormat) {
        FloatingSheet(title = strings.format, onDismiss = { showFormat = false }) {
            ParagraphStyle.entries.forEach { style ->
                StyleRow(style = style, strings = strings, onClick = {
                    val target = activeId
                    if (target != null) vm.setStyle(target, style)
                    showFormat = false
                })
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
private fun TableField(
    block: TableBlock,
    onCell: (Int, Int, String) -> Unit,
    onAddRow: () -> Unit,
    onAddColumn: () -> Unit,
    onRemoveRow: () -> Unit,
    onRemoveColumn: () -> Unit,
) {
    val colors = LocalMaroColors.current
    var menuOpen by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(6.dp))
            .border(0.5.dp, colors.separator, RoundedCornerShape(6.dp)),
    ) {
        block.rows.forEachIndexed { rowIndex, cells ->
            Row(Modifier.fillMaxWidth()) {
                cells.forEachIndexed { colIndex, value ->
                    Box(
                        Modifier
                            .weight(1f)
                            .drawBehind {
                                if (colIndex > 0) {
                                    drawLine(
                                        color = colors.separator,
                                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                        end = androidx.compose.ui.geometry.Offset(0f, size.height),
                                        strokeWidth = 0.5.dp.toPx(),
                                    )
                                }
                            },
                    ) {
                        BasicTextField(
                            value = value,
                            onValueChange = { onCell(rowIndex, colIndex, it) },
                            textStyle = blockStyle(ParagraphStyle.BODY).copy(color = colors.label),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                        )
                    }
                }
            }
            if (rowIndex != block.rows.lastIndex) {
                Box(Modifier.fillMaxWidth().height(0.5.dp).background(colors.separator))
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TableAction("+ Row", onAddRow)
            TableAction("+ Column", onAddColumn)
            Spacer(Modifier.weight(1f))
            Box {
                TableAction("...") { menuOpen = true }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Delete last row", style = MaroText.button) },
                        onClick = { menuOpen = false; onRemoveRow() },
                    )
                    DropdownMenuItem(
                        text = { Text("Delete last column", style = MaroText.button) },
                        onClick = { menuOpen = false; onRemoveColumn() },
                    )
                }
            }
        }
    }
}

@Composable
private fun TableAction(label: String, onClick: () -> Unit) {
    val colors = LocalMaroColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .pressable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(label, style = MaroText.footnote, color = colors.accent)
    }
}

@Composable
private fun FileField(block: FileBlock) {
    val colors = LocalMaroColors.current
    val context = LocalContext.current
    val size = remember(block.size) { AttachmentStore.humanSize(block.size) }
    fun open() {
        if (block.path.isBlank()) return
        val file = java.io.File(block.path)
        if (!file.exists() || !file.canRead()) return
        try {
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.files",
                file,
            )
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
                .setDataAndType(uri, block.mime.ifBlank { "*/*" })
                .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(android.content.Intent.createChooser(intent, block.name))
        } catch (_: Throwable) {
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.searchFill)
            .pressable(onClick = { open() })
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Paperclip, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = block.name.ifBlank { "Attachment" },
                style = MaroText.rowSubtitle.copy(fontWeight = FontWeight.Medium),
                color = colors.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (size.isNotEmpty()) {
                Text(size, style = MaroText.footnote, color = colors.secondaryLabel)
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
            style = TextStyle(fontFamily = Latin, fontWeight = FontWeight.Medium, fontSize = 18.sp),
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
    ParagraphStyle.TITLE -> TextStyle(fontFamily = MaroText.family, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    ParagraphStyle.HEADING -> TextStyle(fontFamily = MaroText.family, fontWeight = FontWeight.SemiBold, fontSize = 19.sp)
    ParagraphStyle.SUBHEADING -> TextStyle(fontFamily = MaroText.family, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
    ParagraphStyle.BODY -> TextStyle(fontFamily = MaroText.family, fontWeight = FontWeight.Normal, fontSize = 17.sp)
    ParagraphStyle.MONO -> TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp)
    ParagraphStyle.BULLET -> TextStyle(fontFamily = MaroText.family, fontSize = 17.sp)
    ParagraphStyle.DASH -> TextStyle(fontFamily = MaroText.family, fontSize = 17.sp)
    ParagraphStyle.NUMBERED -> TextStyle(fontFamily = MaroText.family, fontSize = 17.sp)
    ParagraphStyle.QUOTE -> TextStyle(fontFamily = MaroText.family, fontSize = 17.sp)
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
    val style = blockStyle(block.style, block.text).copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content)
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

private fun blockStyle(style: ParagraphStyle, text: String = ""): TextStyle = when (style) {
    ParagraphStyle.TITLE -> TextStyle(fontFamily = MaroText.forText(text), fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.3).sp)
    ParagraphStyle.HEADING -> TextStyle(fontFamily = MaroText.forText(text), fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp)
    ParagraphStyle.SUBHEADING -> TextStyle(fontFamily = MaroText.forText(text), fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 23.sp)
    ParagraphStyle.BODY -> TextStyle(fontFamily = MaroText.forText(text), fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 24.sp)
    ParagraphStyle.MONO -> TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp, lineHeight = 21.sp)
    ParagraphStyle.BULLET -> TextStyle(fontFamily = MaroText.forText(text), fontSize = 17.sp, lineHeight = 24.sp)
    ParagraphStyle.DASH -> TextStyle(fontFamily = MaroText.forText(text), fontSize = 17.sp, lineHeight = 24.sp)
    ParagraphStyle.NUMBERED -> TextStyle(fontFamily = MaroText.forText(text), fontSize = 17.sp, lineHeight = 24.sp)
    ParagraphStyle.QUOTE -> TextStyle(fontFamily = MaroText.forText(text), fontSize = 17.sp, lineHeight = 24.sp)
}
