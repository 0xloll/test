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
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Edit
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
import com.quranapp.core.designsystem.QuranAppTheme
import com.quranapp.core.designsystem.ThemeMode
import com.quranapp.core.library.RecordRepository
import com.quranapp.core.database.AudioAvailability
import com.quranapp.core.database.RecordEntity
import com.quranapp.core.storage.AudioImporter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as QuranApplication).recordRepository
        setContent { QuranAppShell(repository) }
    }
}

// Phase 1 shell: navigation and presentation only; feature data arrives in Phase 2.

@Composable
private fun QuranAppShell(recordRepository: RecordRepository) {
    var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM.name) }
    QuranAppTheme(ThemeMode.valueOf(themeMode)) {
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
                        0 -> DashboardScreen()
                        1 -> LibraryScreen(recordRepository)
                        else -> SettingsScreen(
                            selectedMode = ThemeMode.valueOf(themeMode),
                            onModeSelected = { themeMode = it.name }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryScreen(recordRepository: RecordRepository) {
    val records by recordRepository.observeRecords().collectAsState(initial = emptyList())
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<RecordEntity?>(null) }
    var relinkingRecord by remember { mutableStateOf<RecordEntity?>(null) }
    val context = LocalContext.current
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
                        onFavoriteClick = { scope.launch { recordRepository.setFavorite(record, !record.isFavorite) } },
                        onEditClick = { editingRecord = record },
                        onRelinkClick = { relinkingRecord = record; launcher.launch(arrayOf("audio/*")) }
                    )
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
        )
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
private fun DashboardScreen() {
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
        items(listOf("تسجيل تجريبي", "ورد المراجعة")) { RecentRecordRow(it) }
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
    onFavoriteClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onRelinkClick: () -> Unit = {}
) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .82f))) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(42.dp), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primary.copy(alpha = .12f)) {
                IconButton(onClick = {}) { Icon(Icons.Outlined.PlayArrow, contentDescription = "تشغيل $title") }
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
            Icon(Icons.Outlined.ArrowForward, contentDescription = "فتح $title")
        }
    }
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
private fun SettingsScreen(selectedMode: ThemeMode, onModeSelected: (ThemeMode) -> Unit) {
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
            text = "النسخ الاحتياطي وإدارة التسجيلات ستتوفر في المراحل التالية.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End
        )
    }
}


