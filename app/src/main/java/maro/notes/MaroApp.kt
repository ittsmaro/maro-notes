package maro.notes

import android.app.Activity
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.animate
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import maro.notes.security.Biometric
import maro.notes.security.LockScreen
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.launch
import maro.notes.data.Graph
import maro.notes.feature.settings.DiagnosticsScreen
import maro.notes.data.ParagraphBlock
import maro.notes.data.ParagraphStyle
import maro.notes.data.SmartQuery
import maro.notes.data.ThemeMode
import maro.notes.ui.Lang
import maro.notes.ui.LocalStrings
import maro.notes.ui.theme.ArabicFamily
import maro.notes.ui.theme.LatinFamily
import maro.notes.ui.theme.MaroText
import maro.notes.ui.Strings
import maro.notes.feature.editor.EditorScreen
import maro.notes.feature.folders.FoldersRoute
import maro.notes.feature.notes.NotesRoute
import maro.notes.feature.search.SearchRoute
import maro.notes.feature.settings.SettingsRoute
import maro.notes.feature.trash.TrashRoute
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroTheme

sealed interface Route {
    data object Folders : Route
    data class NotesList(val folderId: String) : Route
    data class Editor(val noteId: String) : Route
    data object Search : Route
    data object Settings : Route
    data object Trash : Route
    data object Diagnostics : Route
}

private fun depth(route: Route): Int = when (route) {
    Route.Folders -> 0
    is Route.NotesList -> 1
    Route.Search -> 1
    Route.Settings -> 1
    Route.Trash -> 1
    Route.Diagnostics -> 1
    is Route.Editor -> 2
}

@Composable
fun MaroApp(
    startNoteId: String? = null,
    sharedText: String? = null,
    onConsumeIntent: () -> Unit = {},
) {
    val settings = Graph.settings
    val repo = Graph.repo
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    var crashText by remember { mutableStateOf(CrashLog.read(appContext)) }
    val themeMode by settings.themeMode.collectAsState()
    val accentId by settings.accent.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaroTheme(dark = dark, accentId = accentId) {
        val colors = LocalMaroColors.current
        val data by repo.data.collectAsState()
        val languageCode by settings.language.collectAsState()
        val systemArabic = remember { java.util.Locale.getDefault().language == "ar" }
        val arabic = when (languageCode) {
            "ar" -> true
            "en" -> false
            else -> systemArabic
        }
        val strings = remember(arabic) { Strings(if (arabic) Lang.AR else Lang.EN) }
        MaroText.family = if (arabic) ArabicFamily else LatinFamily
        val snackbar = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        var stack by remember { mutableStateOf(listOf<Route>(Route.Folders)) }
        val appLockEnabled by settings.appLock.collectAsState()
        var appUnlocked by remember { mutableStateOf(!settings.appLock.value) }
        var unlockedNotes by remember { mutableStateOf(emptySet<String>()) }
        val context = LocalContext.current
        val activity = context as? FragmentActivity
        val canAuthenticate = remember { activity?.let { Biometric.canAuthenticate(it) } == true }
        val lifecycleOwner = LocalLifecycleOwner.current
        val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

        DisposableEffect(lifecycleOwner, appLockEnabled) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP && appLockEnabled) appUnlocked = false
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        fun unlockApp() {
            val host = activity
            if (host != null && canAuthenticate) {
                Biometric.prompt(host, strings.appLocked, strings.appLockHint, onSuccess = { appUnlocked = true }, onFailure = {})
            }
        }

        fun shareNote(text: String) {
            val body = text.trim().ifEmpty { return }
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, body)
            }
            context.startActivity(Intent.createChooser(send, null))
        }

        fun toggleLock(note: maro.notes.data.Note) {
            haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            val host = activity
            if (!note.locked) {
                repo.setLocked(note.id, true)
            } else if (host != null && canAuthenticate) {
                Biometric.prompt(
                    host,
                    strings.removeLock,
                    strings.lockedNoteHint,
                    onSuccess = { repo.setLocked(note.id, false) },
                    onFailure = {},
                )
            } else {
                scope.launch { snackbar.showSnackbar(strings.biometricUnavailableHint) }
            }
        }

        var showNewFolder by remember { mutableStateOf(false) }
        var showNewSmartFolder by remember { mutableStateOf(false) }
        var renameFolderId by remember { mutableStateOf<String?>(null) }
        var deleteFolderId by remember { mutableStateOf<String?>(null) }
        val view = LocalView.current

        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }

        LaunchedEffect(startNoteId, sharedText) {
            val shared = sharedText
            val target = startNoteId
            if (shared != null) {
                val folderId = data.folders.firstOrNull()?.id ?: repo.createFolder("Notes").id
                val note = repo.createNote(folderId).copy(
                    blocks = listOf(ParagraphBlock(style = ParagraphStyle.BODY, text = shared)),
                )
                repo.saveNote(note)
                stack = listOf(Route.Folders, Route.NotesList(folderId), Route.Editor(note.id))
            } else if (target != null) {
                val note = data.notes.firstOrNull { it.id == target }
                if (note != null) {
                    stack = listOf(Route.Folders, Route.NotesList(note.folderId), Route.Editor(note.id))
                }
            }
            if (shared != null || target != null) onConsumeIntent()
        }

        fun push(route: Route) { stack = stack + route }
        fun pop() { if (stack.size > 1) stack = stack.dropLast(1) }

        BackHandler(enabled = stack.size > 1) { pop() }

        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
        val edgePx = with(density) { 28.dp.toPx() }
        var dragX by remember { mutableFloatStateOf(0f) }
        val scopeDrag = rememberCoroutineScope()
        val previousRoute = stack.getOrNull(stack.size - 2)
        val swipeEnabled = previousRoute != null

        CompositionLocalProvider(
            LocalStrings provides strings,
            LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr,
        ) {
            if (appLockEnabled && !appUnlocked) {
                LockScreen(
                    title = strings.appLocked,
                    subtitle = strings.appLockHint,
                    available = canAuthenticate,
                    onUnlock = { unlockApp() },
                )
            } else
            Box(Modifier.fillMaxSize().background(colors.background)) {
                if (swipeEnabled && dragX > 0f) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { translationX = -screenWidthPx * 0.28f * (dragX / screenWidthPx) },
                    ) {
                        when (previousRoute) {
                            Route.Folders -> FoldersRoute(
                                onOpenFolder = {}, onNewNote = {}, onSearch = {}, onSettings = {}, onRecentlyDeleted = {},
                            )
                            is Route.NotesList -> NotesRoute(
                                folderId = previousRoute.folderId,
                                onOpenNote = {}, onNewNote = {}, onBack = {}, onSearch = {}, onRename = {}, onDeleteFolder = {},
                            )
                            else -> Box(Modifier.fillMaxSize().background(colors.background))
                        }
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.10f * (dragX / screenWidthPx))),
                        )
                    }
                }
                if (swipeEnabled) {
                    Box(
                        Modifier
                            .align(if (layoutDirection == LayoutDirection.Rtl) Alignment.CenterEnd else Alignment.CenterStart)
                            .width(24.dp)
                            .fillMaxHeight()
                            .zIndex(1f)
                            .pointerInput(swipeEnabled, layoutDirection, screenWidthPx) {
                                detectHorizontalDragGestures(
                                    onDragStart = { },
                                    onHorizontalDrag = { change, delta ->
                                        change.consume()
                                        val dx = if (layoutDirection == LayoutDirection.Rtl) -delta else delta
                                        dragX = (dragX + dx).coerceIn(0f, screenWidthPx)
                                    },
                                    onDragEnd = {
                                        val complete = dragX > screenWidthPx * 0.33f
                                        scopeDrag.launch {
                                            animate(
                                                initialValue = dragX,
                                                targetValue = if (complete) screenWidthPx else 0f,
                                                animationSpec = if (complete) tween(220) else spring(stiffness = Spring.StiffnessMediumLow),
                                            ) { value, _ -> dragX = value }
                                            if (complete) {
                                                dragX = 0f
                                                pop()
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        scopeDrag.launch {
                                            animate(
                                                initialValue = dragX,
                                                targetValue = 0f,
                                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                            ) { value, _ -> dragX = value }
                                        }
                                    },
                                )
                            },
                    )
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationX = if (layoutDirection == LayoutDirection.Rtl) -dragX else dragX },
                ) {
                AnimatedContent(
                    targetState = stack.last(),
                    transitionSpec = {
                        val openingNote = targetState is Route.Editor && initialState is Route.NotesList
                        val closingNote = initialState is Route.Editor && targetState is Route.NotesList
                        if (openingNote || closingNote) {
                            val entering = openingNote
                            (fadeIn(animationSpec = tween(200)) +
                                scaleIn(
                                    initialScale = if (entering) 0.92f else 1.03f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.9f),
                                ))
                                .togetherWith(
                                    fadeOut(animationSpec = tween(140)) +
                                        scaleOut(
                                            targetScale = if (entering) 1.03f else 0.96f,
                                            animationSpec = tween(200),
                                        ),
                                )
                        } else {
                        val forward = depth(targetState) >= depth(initialState)
                        if (forward) {
                            (slideInHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 1f)) { full -> full } +
                                fadeIn(animationSpec = tween(160)))
                                .togetherWith(
                                    slideOutHorizontally(animationSpec = tween(320)) { full -> -full / 4 } +
                                        fadeOut(animationSpec = tween(200)),
                                )
                        } else {
                            (slideInHorizontally(animationSpec = tween(320)) { full -> -full / 4 } +
                                fadeIn(animationSpec = tween(160)))
                                .togetherWith(
                                    slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 1f)) { full -> full } +
                                        fadeOut(animationSpec = tween(200)),
                                )
                        }
                        }
                    },
                    label = "navigation",
                ) { route ->
                    when (route) {
                        Route.Folders -> FoldersRoute(
                            onOpenFolder = { push(Route.NotesList(it)) },
                            onNewNote = { folderId ->
                                val note = repo.createNote(folderId)
                                push(Route.Editor(note.id))
                            },
                            onNewSmartFolder = { showNewSmartFolder = true },
                            onSearch = { push(Route.Search) },
                            onSettings = { push(Route.Settings) },
                            onRecentlyDeleted = { push(Route.Trash) },
                        )
                        is Route.NotesList -> NotesRoute(
                            folderId = route.folderId,
                            onOpenNote = { push(Route.Editor(it)) },
                            onNewNote = {
                                val note = repo.createNote(route.folderId)
                                push(Route.Editor(note.id))
                            },
                            onBack = { pop() },
                            onSearch = { push(Route.Search) },
                            onRename = { renameFolderId = route.folderId },
                            onDeleteFolder = { deleteFolderId = route.folderId },
                            onToggleLock = { note -> toggleLock(note) },
                            onNoteTrashed = { note ->
                                scope.launch {
                                    val result = snackbar.showSnackbar(
                                        message = strings.deleted,
                                        actionLabel = strings.undo,
                                        duration = androidx.compose.material3.SnackbarDuration.Short,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) repo.restoreNote(note.id)
                                }
                            },
                        )
                        is Route.Editor -> {
                            val note = data.notes.firstOrNull { it.id == route.noteId }
                            val folderName = note?.let { n -> data.folders.firstOrNull { it.id == n.folderId }?.name } ?: strings.notes
                            if (note != null && note.locked && route.noteId !in unlockedNotes) {
                                LockScreen(
                                    title = strings.lockedNote,
                                    subtitle = strings.lockedNoteHint,
                                    available = canAuthenticate,
                                    onUnlock = {
                                        val host = activity
                                        if (host != null && canAuthenticate) {
                                            Biometric.prompt(
                                                host,
                                                strings.lockedNote,
                                                strings.lockedNoteHint,
                                                onSuccess = { unlockedNotes = unlockedNotes + route.noteId },
                                                onFailure = {},
                                            )
                                        }
                                    },
                                )
                            } else {
                                EditorScreen(
                                    noteId = route.noteId,
                                    backLabel = folderName,
                                    onBack = { pop() },
                                    onShare = { text -> shareNote(text) },
                                    onNewNote = {
                                        val target = note?.folderId
                                        if (target != null) {
                                            val fresh = repo.createNote(target)
                                            stack = stack.dropLast(1) + Route.Editor(fresh.id)
                                        }
                                    },
                                )
                            }
                        }
                        Route.Search -> SearchRoute(
                            onOpenNote = { push(Route.Editor(it)) },
                            onClose = { pop() },
                        )
                        Route.Settings -> SettingsRoute(
                            versionName = BuildConfig.VERSION_NAME,
                            onBack = { pop() },
                            onDiagnostics = { push(Route.Diagnostics) },
                        )
                        Route.Trash -> TrashRoute(onBack = { pop() })
                        Route.Diagnostics -> DiagnosticsScreen(
                            info = CrashLog.deviceInfo(),
                            crashText = crashText,
                            onClear = {
                                CrashLog.clear(appContext)
                                crashText = CrashLog.read(appContext)
                            },
                            onBack = { pop() },
                        )
                    }
                }
                }
                SnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
                )
            }
        }

        if (showNewFolder) {
            TextInputDialog(
                title = strings.newFolder,
                label = strings.folderName,
                confirm = strings.save,
                onDismiss = { showNewFolder = false },
                onConfirm = { name ->
                    showNewFolder = false
                    repo.createFolder(name)
                },
            )
        }
        if (showNewSmartFolder) {
            SmartFolderDialog(
                onDismiss = { showNewSmartFolder = false },
                onCreate = { name, tag, pinnedOnly ->
                    showNewSmartFolder = false
                    repo.createSmartFolder(
                        name,
                        SmartQuery(tag = tag.trim().removePrefix("#").ifBlank { null }, pinnedOnly = pinnedOnly),
                    )
                },
            )
        }
        val renameId = renameFolderId
        if (renameId != null) {
            val current = data.folders.firstOrNull { it.id == renameId }
            TextInputDialog(
                title = strings.rename,
                label = strings.folderName,
                initial = current?.name ?: "",
                confirm = strings.save,
                onDismiss = { renameFolderId = null },
                onConfirm = { name ->
                    renameFolderId = null
                    repo.renameFolder(renameId, name)
                },
            )
        }
        val deleteId = deleteFolderId
        if (deleteId != null) {
            AlertDialog(
                onDismissRequest = { deleteFolderId = null },
                containerColor = colors.card,
                shape = RoundedCornerShape(14.dp),
                title = { Text(strings.deleteFolder, style = MaroText.rowTitle, color = colors.label) },
                text = { Text(strings.deleteFolderMessage, style = MaroText.rowSubtitle, color = colors.secondaryLabel) },
                confirmButton = {
                    TextButton(onClick = {
                        repo.deleteFolder(deleteId)
                        deleteFolderId = null
                        pop()
                    }) { Text(strings.delete, color = colors.destructive) }
                },
                dismissButton = {
                    TextButton(onClick = { deleteFolderId = null }) { Text(strings.cancel, color = colors.accent) }
                },
            )
        }
    }
}

@Composable
private fun SmartFolderDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, tag: String, pinnedOnly: Boolean) -> Unit,
) {
    val colors = LocalMaroColors.current
    val strings = LocalStrings.current
    var name by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var pinnedOnly by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        shape = RoundedCornerShape(14.dp),
        title = { Text(strings.newSmartFolder, style = MaroText.rowTitle, color = colors.label) },
        text = {
            androidx.compose.foundation.layout.Column {
                Text(strings.smartFolderHint, style = MaroText.footnote, color = colors.secondaryLabel)
                androidx.compose.foundation.layout.Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text(strings.folderName) },
                    shape = RoundedCornerShape(10.dp),
                )
                androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    singleLine = true,
                    label = { Text(strings.tagName) },
                    shape = RoundedCornerShape(10.dp),
                )
                androidx.compose.foundation.layout.Spacer(Modifier.height(4.dp))
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pinnedOnly = !pinnedOnly },
                ) {
                    androidx.compose.material3.Checkbox(checked = pinnedOnly, onCheckedChange = { pinnedOnly = it })
                    Text(strings.onlyPinned, style = MaroText.rowSubtitle, color = colors.label)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name, tag, pinnedOnly) },
                enabled = name.isNotBlank() || tag.isNotBlank(),
            ) { Text(strings.save, color = colors.accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel, color = colors.accent) }
        },
    )
}

@Composable
private fun TextInputDialog(
    title: String,
    label: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    initial: String = "",
) {
    val colors = LocalMaroColors.current
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        shape = RoundedCornerShape(14.dp),
        title = { Text(title, style = MaroText.rowTitle, color = colors.label) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
                label = { Text(label) },
                shape = RoundedCornerShape(10.dp),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(value.trim()) }) { Text(confirm, color = colors.accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LocalStrings.current.cancel, color = colors.accent) }
        },
    )
}
