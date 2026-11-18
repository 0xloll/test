package com.quranapp

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Replay10
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import com.quranapp.core.designsystem.QuranAppTheme
import com.quranapp.core.designsystem.ThemeMode
import com.quranapp.core.library.RecordRepository
import com.quranapp.core.library.BookmarkRepository
import com.quranapp.core.database.BookmarkEntity
import com.quranapp.core.database.SegmentEntity
import com.quranapp.core.library.SegmentRepository
import com.quranapp.core.database.AudioAvailability
import com.quranapp.core.database.RecordEntity
import com.quranapp.core.storage.AudioImporter
import com.quranapp.core.player.AudioPlayerController
import com.quranapp.core.database.QuranDatabase
import com.quranapp.core.backup.BackupManager
import com.quranapp.core.preferences.SettingsKeys
import com.quranapp.core.preferences.quranSettingsDataStore
import androidx.datastore.preferences.core.edit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as QuranApplication).recordRepository
        val bookmarkRepository = (application as QuranApplication).bookmarkRepository
        val segmentRepository = (application as QuranApplication).segmentRepository
        val database = (application as QuranApplication).database
        setContent { QuranAppShell(repository, bookmarkRepository, segmentRepository, database) }
    }
}

// Phase 1 shell: navigation and presentation only; feature data arrives in Phase 2.

@Composable
private fun QuranAppShell(recordRepository: RecordRepository, bookmarkRepository: BookmarkRepository, segmentRepository: SegmentRepository, database: QuranDatabase) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themeModeName by context.quranSettingsDataStore.data
        .map { it[SettingsKeys.themeMode] ?: ThemeMode.SYSTEM.name }
        .collectAsState(initial = ThemeMode.SYSTEM.name)
    QuranAppTheme(ThemeMode.valueOf(themeModeName)) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            var selectedTab by remember { mutableIntStateOf(0) }
            val tabs = listOf("الرئيسية", "التسجيلات", "الإعدادات")

            Scaffold(
                bottomBar = {
                    NavigationBar {
                        tabs.forEachIndexed { index, label ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = when (index) {
                                            0 -> Icons.Outlined.Home
                                            1 -> Icons.Outlined.LibraryMusic
                                            else -> Icons.Outlined.Settings
                                        },
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            ) { paddingValues ->
                Surface(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (selectedTab) {
                        0 -> DashboardScreen(recordRepository)
                        1 -> LibraryScreen(recordRepository, bookmarkRepository, segmentRepository)
                        else -> SettingsScreen(
                            selectedMode = ThemeMode.valueOf(themeModeName),
                            database = database,
                            onModeSelected = { mode ->
                                scope.launch { context.quranSettingsDataStore.edit { it[SettingsKeys.themeMode] = mode.name } }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryScreen(recordRepository: RecordRepository, bookmarkRepository: BookmarkRepository, segmentRepository: SegmentRepository) {
    val records by recordRepository.observeRecords().collectAsState(initial = emptyList())
    val deletedRecords by recordRepository.observeDeleted().collectAsState(initial = emptyList())
    val context = LocalContext.current
    val player = remember { AudioPlayerController(context) }
    var currentRecord by remember { mutableStateOf<RecordEntity?>(null) }
    var playerPosition by remember { mutableStateOf(0L) }
    var playerDuration by remember { mutableStateOf(0L) }
    var playerIsPlaying by remember { mutableStateOf(false) }
    var editingBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    var activeSegment by remember { mutableStateOf<SegmentEntity?>(null) }
    var activeSegmentQueue by remember { mutableStateOf<List<SegmentEntity>>(emptyList()) }
    var activeSegmentIndex by remember { mutableStateOf(0) }
    var segmentRepeatsRemaining by remember { mutableStateOf(0) }
    var segmentInfinite by remember { mutableStateOf(false) }
    var segmentToPlay by remember { mutableStateOf<SegmentEntity?>(null) }
    var createSegmentDialog by remember { mutableStateOf(false) }
    var detailsRecord by remember { mutableStateOf<RecordEntity?>(null) }
    var showDeleted by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<RecordEntity?>(null) }
    var bookmarkQueue by remember { mutableStateOf<List<BookmarkEntity>>(emptyList()) }
    var bookmarkIndex by remember { mutableStateOf(0) }
    var repeatFullRecord by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableStateOf(1f) }
    val bookmarkFlow = remember(currentRecord?.id) {
        currentRecord?.let { bookmarkRepository.observeForRecord(it.id) } ?: flowOf(emptyList())
    }
    val bookmarks by bookmarkFlow.collectAsState(initial = emptyList())
    val segmentFlow = remember(currentRecord?.id) {
        currentRecord?.let { segmentRepository.observeForRecord(it.id) } ?: flowOf(emptyList())
    }
    val segments by segmentFlow.collectAsState(initial = emptyList())
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<RecordEntity?>(null) }
    var relinkingRecord by remember { mutableStateOf<RecordEntity?>(null) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val imported = AudioImporter.import(context, uri)
        if (imported == null) {
            scope.launch { snackbarHostState.showSnackbar("الملف غير مدعوم. اختر MP3 أو M4A.") }
        } else if (relinkingRecord != null) {
            val record = relinkingRecord
            if (record != null) scope.launch { recordRepository.relinkAudio(record, imported) }
            relinkingRecord = null
        } else {
            scope.launch { recordRepository.addImportedAudio(imported) }
        }
    }

    DisposableEffect(Unit) { onDispose { player.release() } }
    LaunchedEffect(currentRecord?.id) {
        while (currentRecord != null) {
            playerPosition = player.positionMs
            playerDuration = player.durationMs
            playerIsPlaying = player.isPlaying
            currentRecord?.let { record ->
                recordRepository.updatePlayback(record.id, playerPosition, playerDuration.takeIf { it > 0 })
            }
            activeSegment?.let { segment ->
                if (player.isPlaying && player.positionMs >= segment.endMs) {
                    if (segmentInfinite || segmentRepeatsRemaining > 1) {
                        if (!segmentInfinite) segmentRepeatsRemaining -= 1
                        player.seekTo(segment.startMs)
                    } else if (activeSegmentIndex + 1 < activeSegmentQueue.size) {
                        activeSegmentIndex += 1
                        val next = activeSegmentQueue[activeSegmentIndex]
                        activeSegment = next
                        segmentRepeatsRemaining = 1
                        player.seekTo(next.startMs)
                    } else {
                        player.toggle()
                        activeSegment = null
                        activeSegmentQueue = emptyList()
                        segmentRepeatsRemaining = 0
                    }
                }
            }
            if (bookmarkQueue.size > 1 && bookmarkIndex + 1 < bookmarkQueue.size && player.positionMs >= bookmarkQueue[bookmarkIndex + 1].positionMs) {
                bookmarkIndex += 1
                player.seekTo(bookmarkQueue[bookmarkIndex].positionMs)
            }
            delay(5000)
        }
    }

    LaunchedEffect(records) {
        records.forEach { record ->
            val availability = record.audioUri?.let { uriString ->
                try {
                    context.contentResolver.openFileDescriptor(android.net.Uri.parse(uriString), "r")
                        ?.use { AudioAvailability.AVAILABLE }
                        ?: AudioAvailability.MISSING
                } catch (_: SecurityException) {
                    AudioAvailability.PERMISSION_LOST
                } catch (_: Exception) {
                    AudioAvailability.MISSING
                }
            } ?: AudioAvailability.UNKNOWN
            recordRepository.updateAvailability(record, availability)
        }
    }

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
        if (records.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("التسجيلات", style = MaterialTheme.typography.headlineMedium)
                Text(
                    modifier = Modifier.padding(top = 10.dp),
                    text = "استورد تسجيلًا من جهازك لبدء الحفظ والمراجعة.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilledTonalButton(
                    modifier = Modifier.padding(top = 20.dp),
                    onClick = { launcher.launch(arrayOf("audio/*")) }
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("استيراد تسجيل")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            placeholder = { Text("ابحث في التسجيلات") }
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilledTonalButton(onClick = { launcher.launch(arrayOf("audio/*")) }) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("استيراد")
                            }
                            Spacer(Modifier.width(8.dp))
                            TextButton(onClick = { showDeleted = true }) { Text("المحذوفة") }
                            Spacer(Modifier.width(8.dp))
                            TextButton(onClick = { favoritesOnly = !favoritesOnly }) {
                                Icon(
                                    if (favoritesOnly) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (favoritesOnly) "كل التسجيلات" else "المفضلة")
                            }
                        }
                    }
                }
                val visibleRecords = records.filter { record ->
                    (!favoritesOnly || record.isFavorite) &&
                        (searchQuery.isBlank() || record.title.contains(searchQuery, ignoreCase = true) ||
                            record.description.orEmpty().contains(searchQuery, ignoreCase = true))
                }
                items(visibleRecords) { record ->
                    RecentRecordRow(
                        title = record.title,
                        isFavorite = record.isFavorite,
                        availability = record.audioAvailability,
                        onPlayClick = {
                            if (player.play(record)) {
                                currentRecord = record
                                activeSegment = null
                                activeSegmentQueue = emptyList()
                                bookmarkQueue = emptyList()
                                player.setRepeatOne(repeatFullRecord)
                            }
                            else scope.launch { snackbarHostState.showSnackbar("لا يمكن تشغيل هذا التسجيل") }
                        },
                        onFavoriteClick = { scope.launch { recordRepository.setFavorite(record, !record.isFavorite) } },
                        onEditClick = { editingRecord = record },
                        onRelinkClick = { relinkingRecord = record; launcher.launch(arrayOf("audio/*")) },
                        onOpenClick = { detailsRecord = record },
                        onDeleteClick = { deleteTarget = record }
                    )
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
        )
        currentRecord?.let { record ->
            Column(modifier = Modifier.align(Alignment.BottomCenter)) {
                BookmarkPanel(
                    bookmarks = bookmarks,
                    onJump = { player.seekTo(it.positionMs); playerPosition = it.positionMs },
                    onEdit = { editingBookmark = it },
                    onDelete = { scope.launch { bookmarkRepository.delete(it) } }
                )
                SegmentPanel(
                    segments = segments,
                    onPlay = { segmentToPlay = it },
                    onDelete = { scope.launch { segmentRepository.delete(it) } }
                )
                PlayerBar(
                    modifier = Modifier,
                    title = record.title,
                    isPlaying = playerIsPlaying,
                    positionMs = playerPosition,
                    durationMs = playerDuration,
                    onToggle = { player.toggle(); playerIsPlaying = player.isPlaying },
                    onSeek = { player.seekTo(it); playerPosition = it },
                    onBack = { player.skipBy(-10_000) },
                    onForward = { player.skipBy(10_000) },
                    onAddBookmark = {
                        scope.launch {
                            bookmarkRepository.add(record.id, player.positionMs, "نقطة ${formatTime(player.positionMs)}")
                        }
                    },
                    onCreateSegment = { createSegmentDialog = true },
                    repeatEnabled = repeatFullRecord,
                    speed = playbackSpeed,
                    onRepeatToggle = { repeatFullRecord = !repeatFullRecord; player.setRepeatOne(repeatFullRecord) },
                    onSpeedCycle = {
                        playbackSpeed = when (playbackSpeed) {
                            1f -> 1.25f
                            1.25f -> 1.5f
                            1.5f -> 0.75f
                            else -> 1f
                        }
                        player.setSpeed(playbackSpeed)
                    }
                )
            }
        }
    }

    editingRecord?.let { record ->
        EditRecordDialog(
            record = record,
            onDismiss = { editingRecord = null },
            onSave = { title, description ->
                scope.launch { recordRepository.updateMetadata(record, title, description) }
                editingRecord = null
            }
        )
    }
    editingBookmark?.let { bookmark ->
        EditBookmarkDialog(
            bookmark = bookmark,
            onDismiss = { editingBookmark = null },
            onSave = { name ->
                scope.launch { bookmarkRepository.rename(bookmark, name) }
                editingBookmark = null
            }
        )
    }
    segmentToPlay?.let { segment ->
        SegmentRepeatDialog(
            segment = segment,
            onDismiss = { segmentToPlay = null },
            onConfirm = { repeats, infinite ->
                currentRecord?.let { record ->
                    if (player.playSegment(record, segment)) {
                        activeSegment = segment
                        activeSegmentQueue = listOf(segment)
                        activeSegmentIndex = 0
                        segmentRepeatsRemaining = repeats
                        segmentInfinite = infinite
                        bookmarkQueue = emptyList()
                        currentRecord = record
                    }
                }
                segmentToPlay = null
            }
        )
    }
    if (createSegmentDialog && currentRecord != null) {
        CreateSegmentDialog(
            startMs = player.positionMs,
            durationMs = player.durationMs,
            onDismiss = { createSegmentDialog = false },
            onCreate = { startMs, endMs, name ->
                scope.launch { segmentRepository.add(currentRecord!!.id, startMs, endMs, name) }
                createSegmentDialog = false
            }
        )
    }
    detailsRecord?.let { record ->
        RecordDetailsScreen(
            record = record,
            bookmarkRepository = bookmarkRepository,
            segmentRepository = segmentRepository,
            player = player,
            onBack = { detailsRecord = null },
            onPlayBookmarks = { selected ->
                if (selected.isNotEmpty() && player.play(record)) {
                    currentRecord = record
                    bookmarkQueue = selected.sortedBy { it.positionMs }
                    bookmarkIndex = 0
                    player.seekTo(bookmarkQueue.first().positionMs)
                    activeSegment = null
                    activeSegmentQueue = emptyList()
                }
            },
            onPlaySegments = { selected, repeats, infinite ->
                if (selected.isNotEmpty() && player.playSegment(record, selected.first())) {
                    currentRecord = record
                    activeSegmentQueue = selected.sortedBy { it.startMs }
                    activeSegmentIndex = 0
                    activeSegment = activeSegmentQueue.first()
                    segmentRepeatsRemaining = repeats
                    segmentInfinite = infinite
                    bookmarkQueue = emptyList()
                }
            }
        )
    }
    if (showDeleted) {
        DeletedRecordsOverlay(
            records = deletedRecords,
            onBack = { showDeleted = false },
            onRestore = { scope.launch { recordRepository.restore(it) } }
        )
    }
    deleteTarget?.let { record ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف التسجيل؟") },
            text = { Text("سيُزال من مكتبة التطبيق فقط ولن يتم حذف ملف الصوت الأصلي أو الـ Bookmarks أو الـ Segments.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { recordRepository.softDelete(record) }
                    if (currentRecord?.id == record.id) {
                        player.stop()
                        currentRecord = null
                    }
                    deleteTarget = null
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun DeletedRecordsOverlay(
    records: List<RecordEntity>,
    onBack: () -> Unit,
    onRestore: (RecordEntity) -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowForward, contentDescription = "رجوع") }
                Text("التسجيلات المحذوفة", style = MaterialTheme.typography.headlineSmall)
            }
            if (records.isEmpty()) {
                Text("لا توجد تسجيلات محذوفة.", modifier = Modifier.padding(top = 24.dp))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(records) { record ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(record.title, style = MaterialTheme.typography.titleMedium)
                                    Text("ملف الصوت والبيانات محفوظة", style = MaterialTheme.typography.bodySmall)
                                }
                                TextButton(onClick = { onRestore(record) }) { Text("استرجاع") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookmarkPanel(
    bookmarks: List<BookmarkEntity>,
    onJump: (BookmarkEntity) -> Unit,
    onEdit: (BookmarkEntity) -> Unit,
    onDelete: (BookmarkEntity) -> Unit
) {
    if (bookmarks.isEmpty()) return
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text("نقاط الحفظ", style = MaterialTheme.typography.labelLarge)
            bookmarks.takeLast(3).forEach { bookmark ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { onJump(bookmark) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = null)
                        Spacer(Modifier.width(5.dp))
                        Text("${bookmark.name} · ${formatTime(bookmark.positionMs)}", maxLines = 1)
                    }
                    IconButton(onClick = { onEdit(bookmark) }) { Icon(Icons.Outlined.Edit, contentDescription = "تعديل النقطة") }
                    IconButton(onClick = { onDelete(bookmark) }) { Icon(Icons.Outlined.Delete, contentDescription = "حذف النقطة") }
                }
            }
        }
    }
}

@Composable
private fun EditBookmarkDialog(bookmark: BookmarkEntity, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember(bookmark.id) { mutableStateOf(bookmark.name) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل Bookmark") },
        text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onSave(name.trim()) }) { Text("حفظ") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun SegmentPanel(
    segments: List<SegmentEntity>,
    onPlay: (SegmentEntity) -> Unit,
    onDelete: (SegmentEntity) -> Unit
) {
    if (segments.isEmpty()) return
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text("المقاطع", style = MaterialTheme.typography.labelLarge)
            segments.forEach { segment ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { onPlay(segment) }, modifier = Modifier.weight(1f)) {
                        Text("${segment.name ?: "مقطع"} · ${formatTime(segment.startMs)} - ${formatTime(segment.endMs)}", maxLines = 1)
                    }
                    IconButton(onClick = { onDelete(segment) }) { Icon(Icons.Outlined.Delete, contentDescription = "حذف المقطع") }
                }
            }
        }
    }
}

@Composable
private fun SegmentRepeatDialog(segment: SegmentEntity, onDismiss: () -> Unit, onConfirm: (Int, Boolean) -> Unit) {
    var repeats by remember(segment.id) { mutableStateOf("1") }
    var infinite by remember(segment.id) { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تشغيل المقطع") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = repeats, onValueChange = { repeats = it.filter(Char::isDigit) }, label = { Text("عدد مرات التكرار") }, singleLine = true, enabled = !infinite)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = infinite, onCheckedChange = { infinite = it })
                    Text("تكرار مستمر")
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(repeats.toIntOrNull()?.coerceAtLeast(1) ?: 1, infinite) }) { Text("تشغيل") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun CreateSegmentDialog(
    startMs: Long,
    durationMs: Long,
    onDismiss: () -> Unit,
    onCreate: (Long, Long, String?) -> Unit
) {
    var start by remember { mutableStateOf((startMs / 1000).toString()) }
    var end by remember { mutableStateOf(((startMs + 30_000).coerceAtMost(durationMs.coerceAtLeast(startMs + 1)) / 1000).toString()) }
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إنشاء Segment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("الأوقات بالثواني", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = start, onValueChange = { start = it.filter(Char::isDigit) }, label = { Text("البداية") }, singleLine = true)
                OutlinedTextField(value = end, onValueChange = { end = it.filter(Char::isDigit) }, label = { Text("النهاية") }, singleLine = true)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم اختياري") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val startValue = (start.toLongOrNull() ?: 0) * 1000
                val endValue = (end.toLongOrNull() ?: 0) * 1000
                if (endValue > startValue) onCreate(startValue, endValue, name.trim().ifBlank { null })
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun EditRecordDialog(
    record: com.quranapp.core.database.RecordEntity,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember(record.id) { mutableStateOf(record.title) }
    var description by remember(record.id) { mutableStateOf(record.description.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل التسجيل") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("الاسم") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("الوصف") })
            }
        },
        confirmButton = { TextButton(onClick = { if (title.isNotBlank()) onSave(title.trim(), description.trim()) }) { Text("حفظ") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun RecordDetailsScreen(
    record: RecordEntity,
    bookmarkRepository: BookmarkRepository,
    segmentRepository: SegmentRepository,
    player: AudioPlayerController,
    onBack: () -> Unit,
    onPlayBookmarks: (List<BookmarkEntity>) -> Unit,
    onPlaySegments: (List<SegmentEntity>, Int, Boolean) -> Unit
) {
    var selectedTab by rememberSaveable(record.id) { mutableIntStateOf(0) }
    var selectedBookmarks by remember(record.id) { mutableStateOf(setOf<Long>()) }
    var selectedSegments by remember(record.id) { mutableStateOf(setOf<Long>()) }
    var editingBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    var editingSegment by remember { mutableStateOf<SegmentEntity?>(null) }
    var createSegment by remember { mutableStateOf(false) }
    val bookmarks by bookmarkRepository.observeForRecord(record.id).collectAsState(initial = emptyList())
    val segments by segmentRepository.observeForRecord(record.id).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowForward, contentDescription = "رجوع") }
                Column(modifier = Modifier.weight(1f)) {
                    Text(record.title, style = MaterialTheme.typography.headlineSmall)
                    Text("تفاصيل التسجيل", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = { selectedTab = 0 }) { Text("Bookmarks") }
                TextButton(onClick = { selectedTab = 1 }) { Text("Segments") }
            }
            if (selectedTab == 0) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(onClick = { scope.launch { bookmarkRepository.add(record.id, player.positionMs) } }) {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("إضافة Bookmark")
                    }
                    if (selectedBookmarks.isNotEmpty()) {
                        TextButton(onClick = { onPlayBookmarks(bookmarks.filter { it.id in selectedBookmarks }) }) { Text("تشغيل المحدد") }
                        TextButton(onClick = {
                            scope.launch { bookmarkRepository.deleteAll(bookmarks.filter { it.id in selectedBookmarks }) }
                            selectedBookmarks = emptySet()
                        }) { Text("حذف المحدد") }
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    items(bookmarks) { bookmark ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = bookmark.id in selectedBookmarks,
                                onCheckedChange = { checked -> selectedBookmarks = if (checked) selectedBookmarks + bookmark.id else selectedBookmarks - bookmark.id }
                            )
                            TextButton(onClick = { player.seekTo(bookmark.positionMs) }, modifier = Modifier.weight(1f)) {
                                Text("${bookmark.name} · ${formatTime(bookmark.positionMs)}")
                            }
                            IconButton(onClick = { editingBookmark = bookmark }) { Icon(Icons.Outlined.Edit, contentDescription = "تعديل") }
                        }
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(onClick = { createSegment = true }) {
                        Icon(Icons.Outlined.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("إضافة Segment")
                    }
                    if (selectedSegments.isNotEmpty()) {
                        TextButton(onClick = { onPlaySegments(segments.filter { it.id in selectedSegments }, 1, false) }) { Text("تشغيل المحدد") }
                        TextButton(onClick = {
                            scope.launch { segmentRepository.deleteAll(segments.filter { it.id in selectedSegments }) }
                            selectedSegments = emptySet()
                        }) { Text("حذف المحدد") }
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    items(segments) { segment ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = segment.id in selectedSegments,
                                onCheckedChange = { checked -> selectedSegments = if (checked) selectedSegments + segment.id else selectedSegments - segment.id }
                            )
                            TextButton(onClick = { onPlaySegments(listOf(segment), 1, false) }, modifier = Modifier.weight(1f)) {
                                Text("${segment.name ?: "Segment"} · ${formatTime(segment.startMs)} - ${formatTime(segment.endMs)}")
                            }
                            IconButton(onClick = { scope.launch { segmentRepository.duplicate(segment) } }) { Icon(Icons.Outlined.Add, contentDescription = "نسخ") }
                            IconButton(onClick = { editingSegment = segment }) { Icon(Icons.Outlined.Edit, contentDescription = "تعديل") }
                        }
                    }
                }
            }
        }
    }

    editingBookmark?.let { bookmark ->
        EditBookmarkDialog(bookmark, onDismiss = { editingBookmark = null }) { name ->
            scope.launch { bookmarkRepository.rename(bookmark, name) }
            editingBookmark = null
        }
    }
    editingSegment?.let { segment ->
        EditSegmentDialog(segment, onDismiss = { editingSegment = null }) { name, description, startMs, endMs ->
            scope.launch { segmentRepository.update(segment, name, description, startMs, endMs) }
            editingSegment = null
        }
    }
    if (createSegment) {
        CreateSegmentDialog(
            startMs = player.positionMs,
            durationMs = player.durationMs,
            onDismiss = { createSegment = false },
            onCreate = { startMs, endMs, name ->
                scope.launch { segmentRepository.add(record.id, startMs, endMs, name) }
                createSegment = false
            }
        )
    }
}

@Composable
private fun EditSegmentDialog(segment: SegmentEntity, onDismiss: () -> Unit, onSave: (String?, String?, Long, Long) -> Unit) {
    var name by remember(segment.id) { mutableStateOf(segment.name.orEmpty()) }
    var description by remember(segment.id) { mutableStateOf(segment.description.orEmpty()) }
    var start by remember(segment.id) { mutableStateOf((segment.startMs / 1000).toString()) }
    var end by remember(segment.id) { mutableStateOf((segment.endMs / 1000).toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل Segment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("الاسم") }, singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("الوصف") }, singleLine = true)
                OutlinedTextField(start, { start = it.filter(Char::isDigit) }, label = { Text("البداية بالثواني") }, singleLine = true)
                OutlinedTextField(end, { end = it.filter(Char::isDigit) }, label = { Text("النهاية بالثواني") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val startMs = (start.toLongOrNull() ?: 0) * 1000
                val endMs = (end.toLongOrNull() ?: 0) * 1000
                if (endMs > startMs) onSave(name.trim().ifBlank { null }, description.trim().ifBlank { null }, startMs, endMs)
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun DashboardScreen(recordRepository: RecordRepository) {
    val records by recordRepository.observeRecords().collectAsState(initial = emptyList())
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text("السلام عليكم", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("رحلتك مع الحفظ والمراجعة", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("متابعة الاستماع", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .78f), style = MaterialTheme.typography.labelLarge)
                    Text(
                        modifier = Modifier.padding(top = 6.dp),
                        text = "لا يوجد تسجيل مستمر حاليًا",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    FilledTonalButton(modifier = Modifier.padding(top = 16.dp), onClick = {}, enabled = false) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("استئناف")
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardAction(Modifier.weight(1f), Icons.Outlined.Add, "استيراد تسجيل")
                DashboardAction(Modifier.weight(1f), Icons.Outlined.FavoriteBorder, "المفضلة")
            }
        }
        item { SectionHeader("المُضاف مؤخرًا", "عرض الكل") }
        if (records.isEmpty()) {
            item { Text("لم تضف تسجيلات بعد.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(records.take(3)) { record -> RecentRecordRow(record.title, availability = record.audioAvailability) }
        }
    }
}

@Composable
private fun DashboardAction(modifier: Modifier, icon: ImageVector, title: String) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.secondary)
            Text(modifier = Modifier.padding(top = 8.dp), text = title, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SectionHeader(title: String, action: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(action, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun RecentRecordRow(
    title: String,
    isFavorite: Boolean = false,
    availability: AudioAvailability = AudioAvailability.AVAILABLE,
    onPlayClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onRelinkClick: () -> Unit = {},
    onOpenClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .82f))) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(42.dp), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primary.copy(alpha = .12f)) {
                IconButton(onClick = onPlayClick) { Icon(Icons.Outlined.PlayArrow, contentDescription = "تشغيل $title") }
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (availability == AudioAvailability.AVAILABLE) "تسجيل صوتي · متاح" else "التسجيل الأصلي غير موجود",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (availability == AudioAvailability.AVAILABLE) Color.Gray else MaterialTheme.colorScheme.error
                )
            }
            if (availability != AudioAvailability.AVAILABLE) {
                TextButton(onClick = onRelinkClick) { Text("إعادة ربط") }
            }
            IconButton(onClick = onEditClick) { Icon(Icons.Outlined.Edit, contentDescription = "تعديل $title") }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "مفضلة $title",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else LocalContentColor.current
                )
            }
            IconButton(onClick = onDeleteClick) { Icon(Icons.Outlined.Delete, contentDescription = "حذف $title") }
            IconButton(onClick = onOpenClick) { Icon(Icons.Outlined.ArrowForward, contentDescription = "فتح $title") }
        }
    }
}

@Composable
private fun PlayerBar(
    modifier: Modifier,
    title: String,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    onToggle: () -> Unit,
    onSeek: (Long) -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onAddBookmark: () -> Unit,
    onCreateSegment: () -> Unit,
    repeatEnabled: Boolean,
    speed: Float,
    onRepeatToggle: () -> Unit,
    onSpeedCycle: () -> Unit
) {
    val safeDuration = durationMs.coerceAtLeast(1)
    Card(modifier = modifier.fillMaxWidth().padding(10.dp)) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Slider(
                value = positionMs.coerceIn(0, safeDuration).toFloat(),
                onValueChange = { onSeek(it.toLong()) },
                valueRange = 0f..safeDuration.toFloat(),
                enabled = durationMs > 0
            )
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                IconButton(onClick = onAddBookmark) { Icon(Icons.Outlined.BookmarkBorder, contentDescription = "حفظ Bookmark") }
                TextButton(onClick = onCreateSegment) { Text("مقطع") }
                IconButton(onClick = onRepeatToggle) {
                    Icon(Icons.Outlined.Repeat, contentDescription = "تكرار التسجيل", tint = if (repeatEnabled) MaterialTheme.colorScheme.primary else LocalContentColor.current)
                }
                IconButton(onClick = onBack) { Icon(Icons.Outlined.Replay10, contentDescription = "رجوع عشر ثوان") }
                IconButton(onClick = onToggle) { Icon(if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = "تشغيل وإيقاف") }
                IconButton(onClick = onForward) { Icon(Icons.Outlined.Forward10, contentDescription = "تقديم عشر ثوان") }
                TextButton(onClick = onSpeedCycle) { Text("${speed}x") }
                Text("${formatTime(positionMs)} / ${formatTime(durationMs)}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private fun formatTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds / 1000).coerceAtLeast(0)
    return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Composable
private fun PlaceholderScreen(title: String, subtitle: String) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(10.dp))
        Text(subtitle, textAlign = TextAlign.Center, fontSize = 16.sp)
    }
}

@Composable
private fun SettingsScreen(selectedMode: ThemeMode, database: QuranDatabase, onModeSelected: (ThemeMode) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingRestore by remember { mutableStateOf<android.net.Uri?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            status = BackupManager.exportSnapshot(context, uri, database).fold({ "تم تصدير النسخة الاحتياطية" }, { "فشل التصدير: ${it.message ?: "خطأ غير معروف"}" })
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> pendingRestore = uri }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text("الإعدادات", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Text(
            modifier = Modifier.padding(top = 8.dp),
            text = "الخيارات الأساسية للتطبيق",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            modifier = Modifier.padding(top = 28.dp),
            text = "المظهر",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        ThemeMode.entries.forEach { mode ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = when (mode) {
                        ThemeMode.SYSTEM -> "حسب إعدادات الجهاز"
                        ThemeMode.LIGHT -> "فاتح"
                        ThemeMode.DARK -> "داكن"
                    },
                    modifier = Modifier.padding(end = 8.dp)
                )
                RadioButton(selected = selectedMode == mode, onClick = { onModeSelected(mode) })
            }
        }
        Text(
            modifier = Modifier.padding(top = 30.dp),
            text = "يمكنك تصدير واستيراد بياناتك من قسم النسخ الاحتياطي.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End
        )
        Text("النسخ الاحتياطي", modifier = Modifier.padding(top = 28.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Row(modifier = Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { exportLauncher.launch("quranapp-backup.json") }) { Text("تصدير") }
            FilledTonalButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/json", "*/*")) }) { Text("استيراد") }
        }
        status?.let { Text(it, modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    pendingRestore?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text("استبدال بيانات التطبيق؟") },
            text = { Text("سيتم استبدال التسجيلات والـ Bookmarks والـ Segments الحالية. ملفات الصوت لا تدخل في النسخة وستحتاج لإعادة الربط.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        status = BackupManager.restore(context, uri, database).fold({ "تم الاسترجاع. أعد ربط ملفات الصوت يدويًا." }, { "فشل الاسترجاع: ${it.message ?: "ملف غير صالح"}" })
                        pendingRestore = null
                    }
                }) { Text("استبدال واسترجاع") }
            },
            dismissButton = { TextButton(onClick = { pendingRestore = null }) { Text("إلغاء") } }
        )
    }
}


