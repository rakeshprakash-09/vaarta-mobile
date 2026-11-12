package com.vaarta.mobile

import android.Manifest
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.border
import androidx.compose.animation.core.Animatable
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.BreakIterator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

/** code, English label, native-script label. Native script is what Indian users scan for. */
private val LANGS = listOf(
    Triple("unknown", "Auto-detect", "Auto"),
    Triple("hi-IN", "Hindi", "हिन्दी"),
    Triple("en-IN", "English", "English"),
    Triple("bn-IN", "Bengali", "বাংলা"),
    Triple("mr-IN", "Marathi", "मराठी"),
    Triple("te-IN", "Telugu", "తెలుగు"),
    Triple("kn-IN", "Kannada", "ಕನ್ನಡ"),
    Triple("ml-IN", "Malayalam", "മലയാളം"),
    Triple("gu-IN", "Gujarati", "ગુજરાતી"),
    Triple("pa-IN", "Punjabi", "ਪੰਜਾਬੀ"),
    Triple("or-IN", "Odia", "ଓଡ଼ିଆ"),
    Triple("as-IN", "Assamese", "অসমীয়া"),
    Triple("ne-NP", "Nepali", "नेपाली"),
    Triple("sd-Arab-IN", "Sindhi", "سنڌي"),
)

/** A language outside the picker (Tamil, Urdu…) still gets its own name from the platform: "ta-IN" → "தமிழ்". */
private fun localeName(code: String, inLocale: (Locale) -> Locale): String {
    val loc = Locale.forLanguageTag(code)
    return loc.getDisplayLanguage(inLocale(loc)).takeIf { it.isNotBlank() && it != loc.language } ?: code
}

internal fun langNative(code: String) = LANGS.firstOrNull { it.first == code }?.third ?: localeName(code) { it }
internal fun langEnglish(code: String) = LANGS.firstOrNull { it.first == code }?.second ?: localeName(code) { Locale.ENGLISH }

/** First grapheme of the native name: "हि", "த", "తె". Used as the row's language mark. */
internal fun langGlyph(code: String): String {
    if (code == "en-IN") return "En"
    val s = langNative(code)
    val it = BreakIterator.getCharacterInstance().apply { setText(s) }
    return s.substring(0, it.next().coerceAtLeast(1))
}

private sealed interface Screen {
    data object Home : Screen
    data object Record : Screen
    data object Settings : Screen
    data class Detail(val id: String) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        themeMode = Store.theme(this)
        setContent {
            VaartaTheme {
                Surface(Modifier.fillMaxSize(), color = Ground) { Root() }
            }
        }
    }
}

@Composable
private fun Root() {
    val ctx = LocalContext.current
    var meetings by remember { mutableStateOf(Store.list(ctx)) }
    var groups by remember { mutableStateOf(Store.groups(ctx)) }
    var filter by remember { mutableStateOf("") }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var note by remember { mutableStateOf("") }
    val motion = motionOn()

    fun refresh() {
        meetings = Store.list(ctx)
        groups = Store.groups(ctx)
        if (filter.isNotEmpty() && filter !in groups) filter = ""
    }

    val recording by RecorderService.recording.collectAsState()
    val elapsed by RecorderService.elapsedSec.collectAsState()
    val status by RecorderService.status.collectAsState()
    val stalled by RecorderService.stalled.collectAsState()
    val committed by RecorderService.liveText.collectAsState()
    val spoken by RecorderService.interim.collectAsState()
    val live = listOf(committed, spoken).filter { it.isNotBlank() }.joinToString("\n\n")
    val level by RecorderService.level.collectAsState()

    LaunchedEffect(recording) {
        if (!recording) {
            refresh()
            if (screen is Screen.Record) screen = Screen.Home
        }
    }

    BackHandler(enabled = !recording && screen != Screen.Home) { screen = Screen.Home }

    val perms = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[Manifest.permission.RECORD_AUDIO] == true) RecorderService.start(ctx)
        else note = "Vaarta needs the microphone to record. Allow it in Settings › Apps › Vaarta."
    }

    fun startRecording() {
        if (Store.apiKey(ctx).isBlank()) {
            note = "Add your Gemini API key to start transcribing."
            screen = Screen.Settings
            return
        }
        val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) RecorderService.start(ctx) else
            perms.launch(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS))
    }

    val current: Screen = if (recording) Screen.Record else screen
    // Both the record FAB and the stop button sit bottom-centre, so recording grows out of / back into that point.
    val fromButton = TransformOrigin(0.5f, 0.9f)

    AnimatedContent(
        targetState = current,
        transitionSpec = {
            if (!motion) EnterTransition.None togetherWith ExitTransition.None
            else when {
                targetState is Screen.Record ->
                    (scaleIn(tween(380, easing = Emphasized), initialScale = 0.6f, transformOrigin = fromButton) + fadeIn(tween(220))) togetherWith
                        fadeOut(tween(140))
                initialState is Screen.Record ->
                    fadeIn(tween(240, delayMillis = 60)) togetherWith
                        (scaleOut(tween(240), targetScale = 0.6f, transformOrigin = fromButton) + fadeOut(tween(200)))
                targetState is Screen.Detail || targetState is Screen.Settings ->
                    (slideInHorizontally(tween(320, easing = Emphasized)) { w -> w / 6 } + fadeIn(tween(240))) togetherWith
                        (slideOutHorizontally(tween(320, easing = Emphasized)) { w -> -w / 12 } + fadeOut(tween(160)))
                else ->
                    (slideInHorizontally(tween(320, easing = Emphasized)) { w -> -w / 12 } + fadeIn(tween(240))) togetherWith
                        (slideOutHorizontally(tween(260)) { w -> w / 6 } + fadeOut(tween(160)))
            }
        },
        label = "screen",
    ) { target ->
        when (target) {
            Screen.Record -> RecordScreen(elapsed, status, live, level, motion, stalled, onStop = { RecorderService.stop(ctx) })
            Screen.Settings -> SettingsScreen(onBack = { screen = Screen.Home }, onSaved = { screen = Screen.Home; note = "" })
            Screen.Home -> HomeScreen(
                meetings = meetings,
                groups = groups,
                filter = filter,
                note = note,
                status = status,
                onFilter = { filter = it },
                onChanged = { refresh() },
                onOpen = { screen = Screen.Detail(it) },
                onSettings = { screen = Screen.Settings },
                onRecord = { startRecording() },
            )
            is Screen.Detail -> DetailScreen(
                id = target.id,
                onBack = { screen = Screen.Home; refresh() },
                onChanged = { refresh() },
            )
        }
    }
}

/* ───────────────────────────── home ───────────────────────────── */

@Composable
private fun HomeScreen(
    meetings: List<Meeting>,
    groups: List<String>,
    filter: String,
    note: String,
    status: String,
    onFilter: (String) -> Unit,
    onChanged: () -> Unit,
    onOpen: (String) -> Unit,
    onSettings: () -> Unit,
    onRecord: () -> Unit,
) {
    val ctx = LocalContext.current
    var manage by remember { mutableStateOf(false) }
    var collapsed by remember { mutableStateOf(setOf<String>()) }
    val shown = if (filter.isEmpty()) meetings else meetings.filter { it.group == filter }

    if (manage) ManageGroupsDialog(
        groups = groups,
        onAdd = { Store.addGroup(ctx, it); onChanged() },
        onRename = { from, to -> Store.renameGroup(ctx, from, to); if (filter == from) onFilter(to.trim()); onChanged() },
        onDelete = { g -> Store.deleteGroup(ctx, g); if (filter == g) onFilter(""); onChanged() },
        onClose = { manage = false },
    )

    // Rows and the Record pill arrive once, when Home first shows; rows scrolled in later just appear.
    val motion = motionOn()
    var arriving by remember { mutableStateOf(motion) }
    LaunchedEffect(Unit) { delay(700); arriving = false }
    val rise = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) { delay(120); rise.animateTo(1f, tween(450, easing = Emphasized)) }

    Scaffold(
        containerColor = Ground,
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.Center,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onRecord,
                icon = { Icon(painterResource(R.drawable.ic_mic), null, Modifier.size(24.dp)) },
                text = { Text("Record", style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)) },
                shape = RoundedCornerShape(30.dp),
                containerColor = Orange,
                contentColor = OnOrange,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
                modifier = Modifier.padding(bottom = 20.dp).height(60.dp)
                    .graphicsLayer { alpha = rise.value; translationY = (1f - rise.value) * 24.dp.toPx() }
                    .semantics { contentDescription = "Start recording" },
            )
        },
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painterResource(R.drawable.ic_logo), null, Modifier.size(30.dp))
                Spacer(Modifier.width(10.dp))
                Text("Vaarta", style = MaterialTheme.typography.headlineMedium, color = Ink, modifier = Modifier.weight(1f))
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = Muted) }
            }
            if (meetings.isNotEmpty()) {
                Text(
                    "${meetings.size} meeting${if (meetings.size == 1) "" else "s"} · ${fmtDur(meetings.sumOf { it.durationSec })} recorded",
                    style = MaterialTheme.typography.bodyMedium, color = Muted,
                    modifier = Modifier.padding(start = 16.dp, top = 2.dp, bottom = 4.dp),
                )
            }
            if (groups.isNotEmpty()) Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GroupChip("All", filter.isEmpty()) { onFilter("") }
                groups.forEach { g -> GroupChip(g, filter == g) { onFilter(g) } }
                GroupChip("Edit", false) { manage = true }
            }
            if (note.isNotBlank()) Banner(note)
            if (status.isNotBlank() && status != "Recording…" && status != "Saved") {
                Text(status, style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
            }

            when {
                meetings.isEmpty() -> EmptyHome()
                shown.isEmpty() -> Text(
                    "No recordings in “$filter” yet.",
                    style = MaterialTheme.typography.bodyMedium, color = Muted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                )
                else -> {
                    val sections = remember(shown, groups) { groupSections(shown, groups) }
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 4.dp, bottom = 120.dp)) {
                        var n = 0
                        sections.forEach { (name, list) ->
                            val key = "g-$name"
                            val isCollapsed = key in collapsed
                            item(key = key) {
                                GroupHeader(
                                    label = name.ifBlank { "Uncategorized" },
                                    count = list.size,
                                    collapsed = isCollapsed,
                                    onToggle = { collapsed = if (isCollapsed) collapsed - key else collapsed + key },
                                )
                            }
                            if (!isCollapsed) {
                                val first = n; n += list.size
                                itemsIndexed(list, key = { _, m -> m.id }) { i, m ->
                                    MeetingRow(m, order = first + i, arrive = arriving) { onOpen(m.id) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * One section per group that has recordings, in group-list order, then any group value the list
 * does not know, then Uncategorized (blank group) last. Empty groups get no section — the chips
 * at the top already show every group.
 */
internal fun groupSections(meetings: List<Meeting>, groups: List<String>): List<Pair<String, List<Meeting>>> {
    val by = meetings.groupBy { it.group }
    val named = groups.filter { by.containsKey(it) } +
        by.keys.filter { it.isNotBlank() && it !in groups }
    return named.map { it to by.getValue(it) } + listOfNotNull(by[""]?.let { "" to it })
}

/** Section header: whole row toggles, so the tap target is the width of the list. */
@Composable
private fun GroupHeader(label: String, count: Int, collapsed: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onToggle)
            .padding(start = 16.dp, end = 20.dp, top = 18.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Ink, modifier = Modifier.weight(1f))
        Text("$count", style = MaterialTheme.typography.labelSmall, color = Muted)
        Spacer(Modifier.width(6.dp))
        Icon(
            if (collapsed) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
            if (collapsed) "Expand $label" else "Collapse $label",
            tint = Muted, modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun GroupChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        label = { Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium), maxLines = 1) },
        leadingIcon = if (selected) {
            { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            labelColor = Muted,
            selectedContainerColor = ContainerHigh, selectedLabelColor = Ink, selectedLeadingIconColor = Ink,
        ),
        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = Outline),
    )
}

/** Add, rename and delete. A group holds no recordings of its own, so deleting one only clears labels. */
@Composable
private fun ManageGroupsDialog(
    groups: List<String>,
    onAdd: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onClose: () -> Unit,
) {
    var editing by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Container,
        title = { Text("Groups", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                if (groups.isEmpty()) Text(
                    "No groups yet. Name one below, then add recordings to it from their page.",
                    style = MaterialTheme.typography.bodyMedium, color = Muted,
                )
                groups.forEach { g ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(g, style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
                        IconButton({ editing = g }) { Icon(Icons.Default.Edit, "Rename $g", tint = Muted, modifier = Modifier.size(20.dp)) }
                        IconButton({ onDelete(g) }) { Icon(Icons.Default.Delete, "Delete $g", tint = Muted, modifier = Modifier.size(20.dp)) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                var fresh by remember { mutableStateOf("") }
                OutlinedTextField(
                    value = fresh,
                    onValueChange = { fresh = it },
                    placeholder = { Text("New group name", color = Muted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        TextButton(onClick = { onAdd(fresh); fresh = "" }, enabled = fresh.isNotBlank()) { Text("Add") }
                    },
                )
            }
        },
        confirmButton = { TextButton(onClose) { Text("Done") } },
    )

    editing?.let { old ->
        TextPromptDialog(
            title = "Rename group",
            initial = old,
            onDone = { v -> editing = null; onRename(old, v) },
            onCancel = { editing = null },
        )
    }
}

@Composable
private fun EmptyHome() {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 40.dp).padding(bottom = 96.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painterResource(R.drawable.ic_logo), null, Modifier.size(88.dp))
        Spacer(Modifier.height(20.dp))
        Text("Record your first meeting", style = MaterialTheme.typography.titleLarge, color = Ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Talk in Hindi, English, or any of 13 Indian languages — or mix them. Vaarta writes it down as you speak and sums it up.",
            style = MaterialTheme.typography.bodyMedium, color = Muted, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Banner(text: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp)).background(ContainerHigh).padding(horizontal = 14.dp, vertical = 10.dp),
    ) { Text(text, style = MaterialTheme.typography.bodyMedium, color = Ink) }
}

/** A meeting row. [order] staggers the slide-in when Home first shows; [arrive] is false after that. */
@Composable
private fun MeetingRow(m: Meeting, order: Int = 0, arrive: Boolean = false, onClick: () -> Unit) {
    val a = remember { Animatable(if (arrive) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (a.value < 1f) { delay(40L * order.coerceAtMost(8)); a.animateTo(1f, tween(400, easing = Emphasized)) }
    }
    Row(
        Modifier.fillMaxWidth()
            .graphicsLayer { alpha = a.value; translationX = (a.value - 1f) * 14.dp.toPx() }
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(ContainerHigh), contentAlignment = Alignment.Center) {
            if (m.lang == "unknown") Icon(painterResource(R.drawable.ic_mic), null, tint = Ink, modifier = Modifier.size(18.dp))
            else Text(langGlyph(m.lang), style = MaterialTheme.typography.titleMedium, color = Ink)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            val empty = m.transcript.isBlank() && m.summary.isBlank()
            val snippet = headlineOf(m)
            Text(
                m.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (empty) Muted else Ink,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            if (snippet.isNotBlank() && snippet != m.title) {
                Spacer(Modifier.height(3.dp))
                Text(
                    snippet,
                    style = MaterialTheme.typography.bodySmall, color = Muted,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(4.dp))
            // The section header already names the group, so the meta line is time and summary state.
            Row {
                Text(stampOf(m.createdAt), style = MaterialTheme.typography.labelSmall, color = Muted)
                if (m.summary.isNotBlank()) Text("  ·  Summary ready", style = MaterialTheme.typography.labelSmall, color = Orange)
            }
        }
        Spacer(Modifier.width(12.dp))
        // Lengths line up in one right-hand column, so a long meeting is easy to spot.
        Text(fmtDur(m.durationSec), style = MaterialTheme.typography.labelSmall, color = Muted, modifier = Modifier.padding(top = 2.dp))
    }
}

/** One text field, one value. Used for the recording title, a new group, and a renamed group. */
@Composable
private fun TextPromptDialog(
    title: String,
    initial: String,
    onDone: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var v by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = Container,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = v,
                onValueChange = { v = it },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onDone(v.trim()) }, enabled = v.isNotBlank()) { Text("Save", color = Orange) }
        },
        dismissButton = { TextButton(onCancel) { Text("Cancel", color = Muted) } },
    )
}

/** Pick an existing group, clear it, or name a new one without leaving the dialog. */
@Composable
private fun GroupPickerDialog(
    groups: List<String>,
    current: String,
    onPick: (String) -> Unit,
    onClose: () -> Unit,
) {
    var fresh by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Container,
        title = { Text("Group", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                GroupOption("No group", current.isEmpty()) { onPick("") }
                groups.forEach { g -> GroupOption(g, current == g) { onPick(g) } }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = fresh,
                    onValueChange = { fresh = it },
                    placeholder = { Text("New group name", color = Muted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        TextButton(onClick = { onPick(fresh.trim()) }, enabled = fresh.isNotBlank()) { Text("Add") }
                    },
                )
            }
        },
        confirmButton = { TextButton(onClose) { Text("Done") } },
    )
}

@Composable
private fun GroupOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
        if (selected) Icon(Icons.Default.Check, "Selected", tint = Orange, modifier = Modifier.size(20.dp))
    }
}

/** Stop: a round orange button, bottom centre, where the Record pill was. */
@Composable
private fun RoundAction(icon: Int, label: String, onClick: () -> Unit, halo: Float = 0f) {
    Box(contentAlignment = Alignment.Center) {
        if (halo > 0f) {
            // soft orange ring = live mic level; it only exists while recording
            Box(Modifier.size(76.dp).scale(1f + halo).clip(CircleShape).background(Orange.copy(alpha = 0.22f)))
        }
        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = Orange,
            contentColor = OnOrange,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
            modifier = Modifier.size(72.dp).semantics { contentDescription = label },
        ) { Icon(painterResource(icon), null, Modifier.size(28.dp)) }
    }
}

/* ───────────────────────────── recording ───────────────────────────── */

@Composable
private fun RecordScreen(elapsed: Int, status: String, live: String, level: Float, motion: Boolean, stalled: Boolean, onStop: () -> Unit) {
    val pulse = if (motion) rememberInfiniteTransition(label = "rec").animateFloat(
        1f, 0.45f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "dot",
    ).value else 1f
    val amp = sqrt(level.coerceIn(0f, 1f))
    val halo by animateFloatAsState(
        0.08f + 0.42f * amp,
        if (motion) spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow) else tween(0),
        label = "halo",
    )
    val scroll = rememberScrollState()
    LaunchedEffect(live) { if (live.isNotBlank()) scroll.animateScrollTo(scroll.maxValue) }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            // Red dot, not orange: orange means "press me"; the dot means "the mic is on"
            Box(Modifier.size(10.dp).alpha(pulse).clip(CircleShape).background(Live))
            Spacer(Modifier.width(8.dp))
            Text("Recording", style = MaterialTheme.typography.labelMedium, color = Live)
            Spacer(Modifier.weight(1f))
            if (status.isNotBlank() && status != "Recording…") Text(status, style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        if (stalled) Row(
            Modifier.fillMaxWidth().background(Danger.copy(alpha = 0.10f))
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                "Transcription stopped — speech right now is lost.",
                style = MaterialTheme.typography.bodySmall, color = Danger,
            )
        }
        // Last 10 min of the v1 cap: a banner, not a dialog, so Stop stays reachable. Flash reuses the slow
        // 0.9 s dot pulse (well under 3 flashes/s) and is static when motion is off.
        val left = RecorderService.MAX_SEC - elapsed
        if (left in 1..RecorderService.BUZZ_LEFT_SEC.first()) Row(
            Modifier.fillMaxWidth().background(Danger.copy(alpha = 0.18f * pulse))
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Recording limit: stops automatically", style = MaterialTheme.typography.bodySmall, color = Danger)
            Text(
                fmtDur(left) + " left", style = MaterialTheme.typography.labelLarge, color = Danger,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { contentDescription = "${left / 60} minutes ${left % 60} seconds left" },
            )
        }
        Text(
            fmtDur(elapsed),
            style = MaterialTheme.typography.displayMedium, color = Ink,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Elapsed $elapsed seconds" },
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Waveform(amp, motion)
        HorizontalDivider(Modifier.padding(top = 16.dp), color = Rule)

        SelectionContainer(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 24.dp, vertical = 20.dp)) {
            Text(
                live.ifBlank { "Listening… Speak normally. Words appear here as you talk." },
                style = MaterialTheme.typography.bodyLarge,
                color = if (live.isBlank()) Muted else Ink,
            )
        }

        Column(Modifier.fillMaxWidth().padding(bottom = 18.dp, top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            RoundAction(icon = R.drawable.ic_stop, label = "Stop and transcribe", onClick = onStop, halo = halo)
            Spacer(Modifier.height(12.dp))
            Text("Stop & transcribe", style = MaterialTheme.typography.labelLarge, color = Ink)
            Text("Keeps recording if you leave the app", style = MaterialTheme.typography.bodySmall, color = Muted)
            Text("Stops by itself at ${RecorderService.MAX_SEC / 60} min", style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

/** 24 bars follow the real mic level, each on its own spring; an 8 dp floor makes silence read as rest. */
@Composable
private fun Waveform(amp: Float, motion: Boolean) {
    val factors = remember { listOf(.3f, .55f, .8f, .5f, .95f, .6f, .4f, .75f, 1f, .65f, .45f, .85f, .7f, .5f, .9f, .6f, .35f, .8f, .55f, .7f, .4f, .6f, .45f, .3f) }
    Row(
        Modifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    ) {
        factors.forEachIndexed { i, f ->
            val h by animateFloatAsState(
                (8f + 48f * amp * f) / 56f,
                if (motion) spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow) else tween(0),
                label = "bar$i",
            )
            Box(Modifier.width(4.dp).height(56.dp * h).clip(RoundedCornerShape(2.dp)).background(Orange.copy(alpha = 0.35f + 0.65f * f)))
        }
    }
}

/* ───────────────────────────── detail ───────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreen(id: String, onBack: () -> Unit, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var m by remember { mutableStateOf(Store.get(ctx, id)) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var showTranscript by rememberSaveable(id) { mutableStateOf(true) }
    var groups by remember { mutableStateOf(Store.groups(ctx)) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this meeting?") },
            text = { Text("The transcript and summary are removed from this phone. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = { m?.let { Store.delete(ctx, it.id) }; confirmDelete = false; onChanged(); onBack() }) {
                    Text("Delete", color = Danger)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Keep") } },
            containerColor = Container,
        )
    }

    Scaffold(
        containerColor = Ground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Ground, titleContentColor = Ink),
                title = {
                    Column {
                        Text(
                            m?.title ?: "Meeting",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        m?.let {
                            Text(
                                "${dayStamp(it.createdAt)}  ·  ${fmtDur(it.durationSec)}  ·  ${langNative(it.lang)}",
                                style = MaterialTheme.typography.labelSmall, color = Muted,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Ink) } },
                actions = {
                    IconButton(onClick = { renaming = true }) { Icon(Icons.Default.Edit, "Rename", tint = Ink) }
                    IconButton(onClick = {
                        m?.let {
                            val body = buildString {
                                appendLine(dayStamp(it.createdAt))
                                if (it.summary.isNotBlank()) { appendLine(); appendLine(it.summary) }
                                appendLine(); appendLine(it.transcript)
                            }
                            ctx.startActivity(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, body),
                                    "Share meeting",
                                )
                            )
                        }
                    }) { Icon(Icons.Default.Share, "Share", tint = Ink) }
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, "Delete", tint = Muted) }
                },
            )
        },
    ) { pad ->
        val cur = m
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(horizontal = 20.dp),
        ) {
            if (cur == null) {
                Text("This meeting no longer exists.", style = MaterialTheme.typography.bodyMedium, color = Muted)
                return@Column
            }

            Spacer(Modifier.height(8.dp))
            // Material assist chip: the group, tap to change it
            Row(
                Modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(10.dp)).border(1.dp, Outline, RoundedCornerShape(10.dp))
                    .clickable { picking = true }.padding(start = 12.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (cur.group.isBlank()) "Add to a group" else cur.group,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (cur.group.isBlank()) Muted else Ink,
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Default.KeyboardArrowDown, "Change group", tint = Muted, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(16.dp))

            if (renaming) TextPromptDialog(
                title = "Recording title",
                initial = cur.title,
                onDone = { v ->
                    renaming = false
                    if (v.isNotBlank() && v != cur.title) {
                        val upd = cur.copy(title = v); Store.save(ctx, upd); m = upd; onChanged()
                    }
                },
                onCancel = { renaming = false },
            )
            if (picking) GroupPickerDialog(
                groups = groups,
                current = cur.group,
                onPick = { g ->
                    picking = false
                    if (g != cur.group) {
                        val upd = cur.copy(group = g); Store.save(ctx, upd)
                        if (g.isNotBlank()) Store.addGroup(ctx, g)
                        groups = Store.groups(ctx); m = upd; onChanged()
                    }
                },
                onClose = { picking = false },
            )

            when {
                cur.summary.isNotBlank() -> Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Container).padding(18.dp),
                ) {
                    val opensWithHeading = remember(cur.summary) {
                        cur.summary.lines().firstOrNull { it.isNotBlank() }?.let { isHeading(it.trim()) } ?: false
                    }
                    if (!opensWithHeading) SectionLabel("Summary", Ink)
                    SelectionContainer { SummaryBody(cur.summary) }
                }
                cur.transcript.isNotBlank() -> FilledTonalButton(onClick = {
                    busy = true; err = ""
                    scope.launch {
                        val res = withContext(Dispatchers.IO) { runCatching { Gemini.summarize(Store.apiKey(ctx), cur.transcript, Store.outLang(ctx) == "english") } }
                        res.onSuccess { s -> val upd = cur.copy(summary = s); Store.save(ctx, upd); m = upd; onChanged() }
                            .onFailure { err = "Couldn't summarise: ${it.message?.take(120) ?: "network error"}. Try again." }
                        busy = false
                    }
                }, enabled = !busy) { Text(if (busy) "Summarising…" else "Summarise this meeting") }
            }
            if (err.isNotBlank()) Text(err, style = MaterialTheme.typography.bodySmall, color = Danger, modifier = Modifier.padding(top = 8.dp))

            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.fillMaxWidth().clickable { showTranscript = !showTranscript },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { SectionLabel("Transcript", Muted) }
                Icon(
                    if (showTranscript) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    if (showTranscript) "Minimise transcript" else "View transcript",
                    tint = Muted,
                )
            }
            if (showTranscript) SelectionContainer {
                Text(
                    cur.transcript.ifBlank { "No speech was detected in this recording." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (cur.transcript.isBlank()) Muted else Ink,
                )
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String, color: Color) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
}

/* ───────────────────────────── settings ───────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(onBack: () -> Unit, onSaved: () -> Unit) {
    val ctx = LocalContext.current
    var key by remember { mutableStateOf(Store.apiKey(ctx)) }
    var lang by remember { mutableStateOf(Store.lang(ctx)) }
    var expandLang by remember { mutableStateOf(false) }
    var showKey by remember { mutableStateOf(false) }
    var buzz by remember { mutableStateOf(Store.buzz(ctx)) }
    var outLang by remember { mutableStateOf(Store.outLang(ctx)) }

    Scaffold(
        containerColor = Ground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Ground, titleContentColor = Ink),
                title = { Text("Settings", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Ink) } },
            )
        },
        bottomBar = {
            Button(
                onClick = { Store.setApiKey(ctx, key); Store.setLang(ctx, lang); Store.setBuzz(ctx, buzz); Store.setOutLang(ctx, outLang); onSaved() },
                enabled = key.isNotBlank(),
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp).height(52.dp),
                shape = RoundedCornerShape(26.dp),
            ) { Text("Save", style = MaterialTheme.typography.labelLarge) }
        },
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            SectionLabel("Gemini API key", Ink)
            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                placeholder = { Text("Paste your key", color = Muted) },
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    if (key.isNotBlank()) TextButton(onClick = { showKey = !showKey }) { Text(if (showKey) "Hide" else "Show") }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Get one at aistudio.google.com → API keys. It stays on this phone.",
                style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 6.dp),
            )

            Spacer(Modifier.height(28.dp))
            SectionLabel("Spoken language", Ink)
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Container)
                    .clickable { expandLang = !expandLang }.padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (lang == "unknown") "Auto-detect" else "${langNative(lang)}  ·  ${langEnglish(lang)}",
                    style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f),
                )
                Icon(if (expandLang) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, if (expandLang) "Collapse" else "Expand", tint = Muted)
            }
            Text(
                "Auto-detect handles mixed speech like Hinglish. Pick one language for better accuracy when a meeting stays in it.",
                style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 6.dp),
            )
            if (expandLang) {
                Column(Modifier.padding(top = 8.dp).clip(RoundedCornerShape(12.dp)).background(Container)) {
                    LazyColumn(Modifier.height(300.dp).fillMaxWidth()) {
                        items(LANGS) { (code, english, native) ->
                            Row(
                                Modifier.fillMaxWidth().clickable { lang = code; expandLang = false }.padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(native, style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.width(120.dp))
                                Text(english, style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.weight(1f))
                                if (code == lang) Icon(Icons.Default.Check, "Selected", tint = Orange, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            SectionLabel("Transcript and summary language", Ink)
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Container).padding(4.dp)) {
                listOf("meeting" to "Meeting language", "english" to "English").forEach { (id, label) ->
                    val on = outLang == id
                    Text(
                        label, style = MaterialTheme.typography.labelLarge,
                        color = if (on) OnOrange else Ink, textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .background(if (on) Orange else Color.Transparent)
                            .clickable { outLang = id }
                            .padding(vertical = 11.dp),
                    )
                }
            }
            Text(
                "English translates the transcript and writes the summary in English. The original wording is not kept.",
                style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 6.dp),
            )

            Spacer(Modifier.height(28.dp))
            SectionLabel("Theme", Ink)
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Container).padding(4.dp)) {
                listOf("system" to "System", "light" to "Light", "dark" to "Dark").forEach { (id, label) ->
                    val on = themeMode == id
                    Text(
                        label, style = MaterialTheme.typography.labelLarge,
                        color = if (on) OnOrange else Ink, textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .background(if (on) Orange else Color.Transparent)
                            .clickable { themeMode = id; Store.setTheme(ctx, id) }
                            .padding(vertical = 11.dp),
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            SectionLabel("Time-limit buzz", Ink)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Recordings stop at 60 min. Buzz the phone at 10, 5 and 1 min left.",
                    style = MaterialTheme.typography.bodyMedium, color = Ink, modifier = Modifier.weight(1f),
                )
                androidx.compose.material3.Switch(checked = buzz, onCheckedChange = { buzz = it })
            }

            Spacer(Modifier.height(32.dp))
            SectionLabel("Privacy", Ink)
            Text(
                "Audio streams to Google Gemini live while you record (Gemini 3.5 Transcribe, 13 Indian languages + English, auto-detect). Summaries use Gemini 3.8 Flash. Meetings are stored only on this phone.",
                style = MaterialTheme.typography.bodySmall, color = Muted,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ───────────────────────────── helpers ───────────────────────────── */

/** The model returns markdown. Render the three things it emits; never ship asterisks. */
@Composable
private fun SummaryBody(raw: String) {
    val lines = remember(raw) { raw.lines().map { it.trim() }.filter { it.isNotEmpty() } }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lines.forEach { line ->
            val isBullet = line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• ")
            when {
                isBullet -> Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.padding(top = 10.dp).size(5.dp).clip(CircleShape).background(Orange))
                    Spacer(Modifier.width(10.dp))
                    Text(cleanMd(line.drop(2)), style = MaterialTheme.typography.bodyLarge, color = Ink)
                }
                line.startsWith("# ") -> Text(   // topic header, multi-topic meetings only
                    cleanMd(line),
                    style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 16.dp),
                )
                isHeading(line) -> Text(
                    cleanMd(line),
                    style = MaterialTheme.typography.labelMedium, color = Ink, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp),
                )
                else -> Text(cleanMd(line), style = MaterialTheme.typography.bodyLarge, color = Ink)
            }
        }
    }
}

private fun cleanMd(s: String): String = s.replace("**", "").replace("__", "").replace("`", "").replace("#", "").trim().trimEnd(':')

private fun isHeading(line: String): Boolean {
    val t = line.trim()
    if (t.startsWith("#") || (t.startsWith("**") && t.endsWith("**"))) return true
    return t.length <= 26 && t.none { it.isDigit() } && !t.endsWith(".") && t.firstOrNull()?.isUpperCase() == true
}

private fun headlineOf(m: Meeting): String {
    // first real line of the summary, else the transcript: skip a bare "Summary" heading
    val src = m.summary.ifBlank { m.transcript }
    if (src.isBlank()) return "No speech detected"
    val line = src.lines().map { cleanMd(it.removePrefix("- ").removePrefix("* ")) }.firstOrNull { it.isNotBlank() && !isHeading(it) }
    return (line ?: cleanMd(src)).replace("\n", " ").take(160)
}

private fun fmtDur(s: Int): String = if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60) else "%d:%02d".format(s / 60, s % 60)

private fun dayStamp(ts: Long): String =
    if (ts == 0L) "Meeting" else SimpleDateFormat("EEE d MMM, h:mm a", Locale.getDefault()).format(Date(ts))

private fun stampOf(ts: Long): String = SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(Date(ts))

