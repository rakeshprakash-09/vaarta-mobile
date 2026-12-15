package com.vaarta.mobile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.layout.layout
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.BreakIterator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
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
    data object Actions : Screen
    data class Detail(val id: String) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        themeMode = Store.theme(this)
        // Splash only on a cold start, and not when the app opens onto a running recording.
        val coldStart = savedInstanceState == null && !RecorderService.recording.value
        setContent {
            VaartaTheme {
                var splash by rememberSaveable { mutableStateOf(coldStart) }
                Surface(Modifier.fillMaxSize(), color = Ground) {
                    Crossfade(splash, animationSpec = tween(if (motionOn()) 300 else 0), label = "splash") {
                        if (it) Splash { splash = false } else Root()
                    }
                }
            }
        }
    }
}

@Composable
private fun Root() {
    val ctx = LocalContext.current
    var meetings by remember { mutableStateOf<List<Meeting>?>(null) }   // null until the first load
    var groups by remember { mutableStateOf(Store.groups(ctx)) }
    val scope = rememberCoroutineScope()
    var filter by remember { mutableStateOf("") }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var note by remember { mutableStateOf("") }
    val motion = motionOn()

    fun refresh() {
        scope.launch {
            meetings = withContext(Dispatchers.IO) { Store.list(ctx) }   // parses every meeting file
            groups = Store.groups(ctx)
            if (filter.isNotEmpty() && filter !in groups) filter = ""
        }
    }

    val recording by RecorderService.recording.collectAsState()
    val elapsed by RecorderService.elapsedSec.collectAsState()
    val status by RecorderService.status.collectAsState()
    val finishing by RecorderService.finishing.collectAsState()
    val stalled by RecorderService.stalled.collectAsState()
    val committed by RecorderService.liveText.collectAsState()
    val spoken by RecorderService.interim.collectAsState()
    val level by RecorderService.level.collectAsState()

    // The meeting is saved before its summary: show it, postmark dashed, while the summary is written.
    LaunchedEffect(status) { if (status == "Summarizing…" && screen !is Screen.Record) refresh() }

    // Load the list on entry, whatever is running: opening onto a live recording must not leave Home blank.
    LaunchedEffect(Unit) { refresh() }

    LaunchedEffect(recording) {
        if (!recording) {
            refresh()
            if (screen is Screen.Record) screen = Screen.Home
        }
    }

    // Back returns to the list from anywhere, recording or not: the live log is a screen now, not a mode.
    BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }

    var picking by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf("" to "") }   // group and previous meeting, kept while the mic permission is asked
    val perms = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[Manifest.permission.RECORD_AUDIO] == true) { RecorderService.start(ctx, chosen.first, chosen.second); screen = Screen.Record }
        else note = "Vaarta needs the microphone to record. Allow it in Settings › Apps › Vaarta."
    }

    fun startRecording() {
        val missing = listOf("stt", "llm").map { Store.cfg(ctx, it) }.firstOrNull { it.key.isBlank() }
        if (missing != null) {
            note = "Add your ${Providers.name(missing.provider)} API key to start transcribing."
            screen = Screen.Settings
            return
        }
        picking = true
    }

    fun beginRecording(group: String, prev: String) {
        picking = false
        chosen = group to prev
        val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) { RecorderService.start(ctx, group, prev); screen = Screen.Record } else
            perms.launch(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS))
    }

    if (picking) StartDialog(meetings.orEmpty(), groups, onStart = ::beginRecording, onDismiss = { picking = false })

    val prevId by RecorderService.prevId.collectAsState()
    val chain = remember(meetings, prevId) { prevChain(meetings.orEmpty(), prevId) }
    val current: Screen = screen
    // Both the record FAB and the stop button sit bottom-centre, so recording grows out of / back into that point.
    val fromButton = TransformOrigin(0.5f, 0.9f)

    // ponytail: each screen keeps its own nav-bar inset, so a recording visit to Settings leaves a small
    // gap above the bar. Unify the inset if it grates; the bar is the one place Stop must stay reachable.
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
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
                        targetState is Screen.Detail || targetState is Screen.Settings || targetState is Screen.Actions ->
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
                    Screen.Record -> RecordScreen(elapsed, status, committed.takeLast(5_000), spoken, level, motion, stalled, chain,
                        onToggle = { id, line -> scope.launch(Dispatchers.IO) { Store.update(ctx, id) { it.copy(done = if (line in it.done) it.done - line else it.done + line) }; refresh() } },
                        onStop = { RecorderService.stop(ctx) }, onBack = { screen = Screen.Home })
                    Screen.Settings -> SettingsScreen(onBack = { screen = Screen.Home }, onSaved = { screen = Screen.Home; note = "" })
                    Screen.Actions -> ActionsScreen(meetings.orEmpty(), groups, onBack = { screen = Screen.Home }, onOpen = { screen = Screen.Detail(it) }, onChanged = { refresh() })
                    Screen.Home -> meetings?.let { loaded -> HomeScreen(
                        meetings = loaded,
                        groups = groups,
                        filter = filter,
                        note = note,
                        status = status,
                        recording = recording || finishing,   // no new recording until the last one is saved
                        onFilter = { filter = it },
                        onChanged = { refresh() },
                        onOpen = { screen = Screen.Detail(it) },
                        onSettings = { screen = Screen.Settings },
                        onActions = { screen = Screen.Actions },
                        onRecord = { startRecording() },
                    ) }
                    is Screen.Detail -> DetailScreen(
                        id = target.id,
                        onBack = { screen = Screen.Home; refresh() },
                        onChanged = { refresh() },
                    )
                }
            }
        }
        if (recording && current !is Screen.Record) RecordingBar(elapsed, status, onOpen = { screen = Screen.Record })
    }
}

/** While a recording runs this bar rides under every screen but the live log itself. Tap it for the
 *  log, or press STOP here: the one control that must never be out of reach. */
@Composable
private fun RecordingBar(elapsed: Int, status: String, onOpen: () -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxWidth().background(Container).navigationBarsPadding()) {
        HorizontalDivider(color = Outline)
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onOpen)
                .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(Live))
            Spacer(Modifier.width(9.dp))
            Text("RECORDING", style = Label, color = Live)
            Spacer(Modifier.width(12.dp))
            Text(fmtDur(elapsed), style = Label, color = Ink)
            if (status.isNotBlank() && status != "Recording…") {
                Spacer(Modifier.width(12.dp))
                Text(status, style = Label, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            } else Spacer(Modifier.weight(1f))
            Button(
                onClick = { RecorderService.stop(ctx) },
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.padding(end = 8.dp).height(40.dp).semantics { contentDescription = "Stop recording" },
            ) {
                Icon(painterResource(R.drawable.ic_stop), null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Stop", style = LabelKey)
            }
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
    recording: Boolean,
    onFilter: (String) -> Unit,
    onChanged: () -> Unit,
    onOpen: (String) -> Unit,
    onSettings: () -> Unit,
    onActions: () -> Unit,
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
            // Nothing to press while a recording runs: the bar at the foot of the screen carries STOP.
            if (!recording) ExtendedFloatingActionButton(
                onClick = onRecord,
                icon = { Icon(painterResource(R.drawable.ic_mic), null, Modifier.size(22.dp)) },
                text = { Text("Record", style = LabelKey) },
                shape = CircleShape,
                containerColor = Accent,
                contentColor = OnAccent,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
                modifier = Modifier.padding(bottom = 20.dp).height(60.dp)
                    .graphicsLayer { alpha = rise.value; translationY = (1f - rise.value) * 24.dp.toPx() }
                    .semantics { contentDescription = "Start recording" },
            )
        },
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Vaarta", style = MaterialTheme.typography.headlineMedium, color = Accent, modifier = Modifier.weight(1f))
                IconButton(onClick = onActions) { Icon(Icons.Default.Check, "Action items", tint = Accent) }
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = Accent) }
            }
            if (meetings.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("${meetings.size} recording${if (meetings.size == 1) "" else "s"}", style = Label, color = Muted)
                    Text(fmtDur(meetings.sumOf { it.durationSec }), style = Label, color = Muted)
                }
            }
            if (groups.isNotEmpty()) Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                var open by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick = { open = true }, border = BorderStroke(1.dp, Accent)) {
                        Text(filter.ifEmpty { "All" }, style = MaterialTheme.typography.labelLarge, color = Accent, maxLines = 1)
                        Icon(Icons.Default.KeyboardArrowDown, "Choose group", tint = Accent)
                    }
                    DropdownMenu(
                        expanded = open, onDismissRequest = { open = false },
                        modifier = Modifier.background(Container),
                    ) {
                        (listOf("") + groups).forEach { g ->
                            val on = g == filter
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        g.ifEmpty { "All" }, style = MaterialTheme.typography.bodyLarge,
                                        color = if (on) Accent else Ink, fontWeight = if (on) FontWeight.SemiBold else null,
                                    )
                                },
                                trailingIcon = if (on) {
                                    { Icon(Icons.Default.Check, null, Modifier.size(18.dp), tint = Accent) }
                                } else null,
                                onClick = { onFilter(g); open = false },
                            )
                        }
                    }
                }
                // Editing groups is an action, not a filter: an icon button, set apart from the dropdown.
                IconButton(onClick = { manage = true }) { Icon(Icons.Default.Edit, "Edit groups", tint = Accent) }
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

/** Section header: whole row toggles, so the tap target is the width of the list. Blue caps, no rule:
 *  the rows under it carry their own. */
@Composable
private fun GroupHeader(label: String, count: Int, collapsed: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onToggle).heightIn(min = 48.dp)
            .padding(start = 20.dp, end = 20.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label.uppercase(Locale.ROOT), style = MaterialTheme.typography.labelMedium, color = Second, modifier = Modifier.weight(1f))
        Text("$count", style = MaterialTheme.typography.labelMedium, color = Second)
        Spacer(Modifier.width(6.dp))
        Icon(
            if (collapsed) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
            if (collapsed) "Expand $label" else "Collapse $label",
            tint = Second, modifier = Modifier.size(18.dp),
        )
    }
}

/** Action items and open points of every summary, by group. A tick is saved on the meeting. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ActionsScreen(meetings: List<Meeting>, groups: List<String>, onBack: () -> Unit, onOpen: (String) -> Unit, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var collapsed by remember { mutableStateOf(setOf<String>()) }
    val sections = remember(meetings, groups) {
        groupSections(meetings.filter { actionItems(it.summary).isNotEmpty() || openPoints(it.summary).isNotEmpty() }, groups)
    }
    Scaffold(
        containerColor = Ground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Ground, titleContentColor = Ink),
                title = { Text("Action items", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Ink) } },
            )
        },
    ) { pad ->
        if (sections.isEmpty()) Text(
            "No action items yet. They appear after a summary is written.",
            style = MaterialTheme.typography.bodyMedium, color = Muted,
            modifier = Modifier.padding(pad).padding(horizontal = 20.dp, vertical = 24.dp),
        ) else LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            sections.forEach { (name, list) ->
                val key = "g-$name"
                val isCollapsed = key in collapsed
                item(key = key) {
                    GroupHeader(name.ifBlank { "Uncategorized" }, list.sumOf { actionItems(it.summary).size }, isCollapsed) {
                        collapsed = if (isCollapsed) collapsed - key else collapsed + key
                    }
                }
                if (!isCollapsed) items(list, key = { it.id }) { m ->
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Text(m.title, style = MaterialTheme.typography.titleSmall, color = Ink,
                            modifier = Modifier.clickable { onOpen(m.id) }.padding(vertical = 12.dp))
                        ActionRows(m) { line ->
                            scope.launch(Dispatchers.IO) { Store.update(ctx, m.id) { it.copy(done = if (line in it.done) it.done - line else it.done + line) }; onChanged() }
                        }
                    }
                }
            }
        }
    }
}

/** Two sections, action items then open points. Each line has a checkbox: a point can be discussed and closed. */
@Composable
private fun ActionRows(m: Meeting, onToggle: (String) -> Unit) {
    @Composable fun section(title: String, lines: List<String>) {
        if (lines.isEmpty()) return
        Text(title.uppercase(Locale.ROOT), style = MaterialTheme.typography.labelMedium, color = Second, modifier = Modifier.padding(top = 8.dp))
        lines.forEach { line ->
            val on = line in m.done
            Row(Modifier.fillMaxWidth().clickable { onToggle(line) }, verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Checkbox(on, onCheckedChange = null, modifier = Modifier.padding(end = 8.dp))
                Text(line, style = MaterialTheme.typography.bodyMedium, color = if (on) Muted else Ink,
                    textDecoration = if (on) androidx.compose.ui.text.style.TextDecoration.LineThrough else null)
            }
        }
    }
    section("Action items", actionItems(m.summary))
    section("Open points", openPoints(m.summary))
}

/** Action items and open points of every linked earlier meeting, nearest first. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrevItemsSheet(chain: List<Meeting>, onToggle: (String, String) -> Unit, onClose: () -> Unit) {
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onClose, containerColor = Container) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            chain.forEach { m ->
                Text(m.title, style = MaterialTheme.typography.titleSmall, color = Ink, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                if (actionItems(m.summary).isEmpty() && openPoints(m.summary).isEmpty())
                    Text("No action items or open points.", style = MaterialTheme.typography.bodyMedium, color = Muted)
                ActionRows(m) { onToggle(m.id, it) }
            }
        }
    }
}

/** Shown after Record is tapped. Pick a group and the meeting this one follows; Skip starts with neither. */
@Composable
private fun StartDialog(meetings: List<Meeting>, groups: List<String>, onStart: (group: String, prev: String) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var group by remember { mutableStateOf(Store.lastGroup(ctx).takeIf { it in groups } ?: "") }
    fun pool(g: String) = meetings.filter { (g.isEmpty() || it.group == g) && it.summary.isNotBlank() }
    var prev by remember { mutableStateOf(pool(group).firstOrNull()?.id.orEmpty()) }
    @Composable fun <T> Pick(label: String, options: List<Pair<T, String>>, shown: String, onPick: (T) -> Unit) {
        var open by remember { mutableStateOf(false) }
        var q by remember { mutableStateOf("") }
        Text(label, style = Label, color = Muted, modifier = Modifier.padding(top = 12.dp))
        Box {
            OutlinedButton(onClick = { open = true }, border = BorderStroke(1.dp, Accent), modifier = Modifier.fillMaxWidth()) {
                Text(shown, color = Accent, maxLines = 1, modifier = Modifier.weight(1f))
                Icon(Icons.Default.KeyboardArrowDown, label, tint = Accent)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false; q = "" }, modifier = Modifier.background(Container)) {
                androidx.compose.material3.OutlinedTextField(
                    q, { q = it }, singleLine = true, placeholder = { Text("Search") },
                    modifier = Modifier.padding(horizontal = 8.dp).fillMaxWidth(),
                )
                options.filter { it.second.contains(q, ignoreCase = true) }.forEach { (v, t) ->
                    DropdownMenuItem(text = { Text(t, color = Ink, maxLines = 1) }, onClick = { onPick(v); open = false; q = "" })
                }
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Container,
        title = { Text("Start recording", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Pick("Group", listOf("" to "None") + groups.map { it to it }, group.ifEmpty { "None" }) { g ->
                    group = g; prev = pool(g).firstOrNull()?.id.orEmpty()
                }
                Pick("Previous meeting", listOf("" to "None") + pool(group).map { it.id to it.title },
                    meetings.firstOrNull { it.id == prev }?.title ?: "None") { prev = it }
            }
        },
        confirmButton = { TextButton({ Store.setLastGroup(ctx, group); onStart(group, prev) }) { Text("Start", color = Accent) } },
        dismissButton = { TextButton({ onStart("", "") }) { Text("Skip", color = Muted) } },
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
            .clip(RoundedCornerShape(8.dp)).background(Container)
            .border(1.dp, Outline, RoundedCornerShape(8.dp)).padding(horizontal = 14.dp, vertical = 10.dp),
    ) { Text(text, style = MaterialTheme.typography.bodyMedium, color = Ink) }
}

/** A meeting row is a letter: the stamp carries the language, the postmark carries the length and the date
 *  (dashed until the summary arrives), one rule under it. [order] staggers the rows when Home first shows;
 *  [arrive] is false after that. */
@Composable
private fun MeetingRow(m: Meeting, order: Int = 0, arrive: Boolean = false, onClick: () -> Unit) {
    // A stamp is pressed: two steps, no curve. Rows arrive one after another, 40 ms apart.
    val a = remember { Animatable(if (arrive) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (a.value < 1f) { delay(40L * order.coerceAtMost(8)); a.animateTo(1f, tween(180, easing = Steps)) }
    }
    Column(Modifier.fillMaxWidth().graphicsLayer { alpha = a.value; translationY = (1f - a.value) * 5.dp.toPx() }) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick)
                .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StampMark(Modifier.size(width = 38.dp, height = 44.dp)) {
                if (m.lang == "unknown") Icon(painterResource(R.drawable.ic_mic), "Language unknown", tint = OnStamp, modifier = Modifier.size(18.dp))
                else Text(
                    langGlyph(m.lang), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, lineHeight = 22.sp), color = OnStamp,
                    modifier = Modifier.semantics { contentDescription = langEnglish(m.lang) },
                )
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
            }
            Spacer(Modifier.width(10.dp))
            Postmark(fmtDur(m.durationSec), postDate(m.createdAt), inked = m.summary.isNotBlank())
        }
        HorizontalDivider(Modifier.padding(start = 20.dp, end = 16.dp), color = Rule)
    }
}

/** A white stamp with perforated edges: ground-coloured holes punched along every side. */
@Composable
internal fun StampMark(modifier: Modifier, content: @Composable () -> Unit) {
    val paper = Stamp
    val hole = Ground
    Box(
        modifier.drawBehind {
            drawRect(paper)
            val r = 1.8.dp.toPx()
            val step = 6.dp.toPx()
            var x = step / 2
            while (x < size.width) { drawCircle(hole, r, Offset(x, 0f)); drawCircle(hole, r, Offset(x, size.height)); x += step }
            var y = step / 2
            while (y < size.height) { drawCircle(hole, r, Offset(0f, y)); drawCircle(hole, r, Offset(size.width, y)); y += step }
        },
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** The postmark: length over date in a tilted ring. Dashed while the summary is still coming; inked once it is ready. */
@Composable
private fun Postmark(length: String, date: String, inked: Boolean) {
    val ink = if (inked) Second else Muted
    // The summary arrives: the postmark is pressed, from 1.5x to rest, as on the splash.
    val motion = motionOn()
    val press = remember { Animatable(1f) }
    var was by remember { mutableStateOf(inked) }
    LaunchedEffect(inked) {
        if (inked && !was && motion) { press.snapTo(1.5f); press.animateTo(1f, tween(300, easing = Emphasized)) }
        was = inked
    }
    Box(
        Modifier.defaultMinSize(60.dp, 60.dp).graphicsLayer { scaleX = press.value; scaleY = press.value }.rotate(-8f)
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                drawCircle(
                    ink, radius = maxOf(size.width, size.height) / 2 - stroke,
                    style = Stroke(stroke, pathEffect = if (inked) null else PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))),
                )
            }
            .padding(6.dp)
            .clearAndSetSemantics { contentDescription = "$length, $date, " + if (inked) "summary ready" else "summary not ready" },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(length, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp), color = ink, maxLines = 1)
            Text(date, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.6.sp), color = ink, maxLines = 1)
        }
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
            TextButton(onClick = { onDone(v.trim()) }, enabled = v.isNotBlank()) { Text("Save", color = Accent) }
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
        if (selected) Icon(Icons.Default.Check, "Selected", tint = Accent, modifier = Modifier.size(20.dp))
    }
}

/** Stop: a round orange button, bottom centre, where the Record pill was. */
@Composable
private fun RoundAction(icon: Int, label: String, onClick: () -> Unit, halo: Float = 0f) {
    Box(contentAlignment = Alignment.Center) {
        if (halo > 0f) {
            // soft orange ring = live mic level; it only exists while recording
            Box(Modifier.size(76.dp).scale(1f + halo).clip(CircleShape).background(Accent.copy(alpha = 0.22f)))
        }
        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = Accent,
            contentColor = OnAccent,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
            modifier = Modifier.size(72.dp).semantics { contentDescription = label },
        ) { Icon(painterResource(icon), null, Modifier.size(28.dp)) }
    }
}

/* ───────────────────────────── recording ───────────────────────────── */

@Composable
private fun RecordScreen(elapsed: Int, status: String, committed: String, spoken: String, level: Float, motion: Boolean, stalled: Boolean, chain: List<Meeting>, onToggle: (String, String) -> Unit, onStop: () -> Unit, onBack: () -> Unit) {
    val pulse = if (motion) rememberInfiniteTransition(label = "rec").animateFloat(
        1f, 0.45f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "dot",
    ).value else 1f
    val amp = sqrt(level.coerceIn(0f, 1f))
    val halo by animateFloatAsState(
        0.08f + 0.42f * amp,
        if (motion) spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow) else tween(0),
        label = "halo",
    )
    // The log prints paragraph by paragraph; the numbers are the machine's, not the speaker's.
    val entries = remember(committed) { committed.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() } }
    val scroll = rememberScrollState()
    LaunchedEffect(entries.size, spoken) { if (entries.isNotEmpty() || spoken.isNotBlank()) scroll.animateScrollTo(scroll.maxValue) }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        val ctx = LocalContext.current
        var tip by remember { mutableStateOf(!Store.backTipSeen(ctx)) }
        var showPrev by remember { mutableStateOf(false) }
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            // Back is a visible key: the recording carries on, and the tip says so once.
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back to recordings. Recording continues.", tint = Accent) }
            Spacer(Modifier.width(4.dp))
            // Stamp red, not the accent: the accent means "press me"; the dot means "the mic is on"
            Box(Modifier.size(10.dp).alpha(pulse).clip(CircleShape).background(Live))
            Spacer(Modifier.width(8.dp))
            Text("RECORDING", style = Label, color = Live)
            Spacer(Modifier.weight(1f))
            if (status.isNotBlank() && status != "Recording…") Text(status, style = Label, color = Muted)
            if (chain.isNotEmpty()) IconButton({ showPrev = true }) { Icon(Icons.AutoMirrored.Filled.List, "Previous items", tint = Accent) }
        }
        if (showPrev) PrevItemsSheet(chain, onToggle) { showPrev = false }
        if (tip) Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 8.dp).clip(RoundedCornerShape(10.dp)).background(Accent)
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Go back any time. Recording keeps running.", style = MaterialTheme.typography.bodySmall, color = OnAccent, modifier = Modifier.weight(1f))
            TextButton({ Store.setBackTipSeen(ctx); tip = false }) { Text("Got it", color = OnAccent, style = MaterialTheme.typography.labelLarge) }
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
        // The printed total. Its size follows the page, so it never runs off at 1.3x or 2x type.
        val stamp = fmtDur(elapsed)
        val fontScale = LocalDensity.current.fontScale
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            val size = min(54f, (maxWidth.value - 8f) / (0.62f * stamp.length * fontScale))
            Text(
                stamp,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = size.sp, lineHeight = (size * 1.1f).sp),
                color = Ink,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Elapsed $elapsed seconds" },
                textAlign = TextAlign.Center,
            )
        }
        HorizontalDivider(Modifier.padding(top = 10.dp, start = 20.dp, end = 20.dp), color = Outline)
        Spacer(Modifier.height(10.dp))
        Waveform(amp, motion)
        HorizontalDivider(Modifier.padding(top = 12.dp), color = Outline)

        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(bottom = 8.dp)) {
            if (entries.isEmpty() && spoken.isBlank()) Text(
                "Listening… Speak normally. Words appear here as you talk.",
                style = MaterialTheme.typography.bodyLarge, color = Muted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            )
            entries.forEachIndexed { i, text ->
                LogEntry(text = text, print = i == entries.lastIndex, motion = motion)
            }
            // Speech the machine has heard but not yet printed.
            if (spoken.isNotBlank()) Text(
                spoken,
                style = MaterialTheme.typography.bodyLarge, color = Muted,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
            )
        }

        Column(Modifier.fillMaxWidth().padding(bottom = 18.dp, top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            RoundAction(icon = R.drawable.ic_stop, label = "Stop and transcribe", onClick = onStop, halo = halo)
            Spacer(Modifier.height(12.dp))
            Text("Stop & transcribe", style = MaterialTheme.typography.labelLarge, color = Ink)
            Text("Keeps recording if you leave the app", style = Label, color = Muted, modifier = Modifier.padding(top = 4.dp))
            Text("Stops by itself at ${RecorderService.MAX_SEC / 3600} h", style = Label, color = Muted)
        }
    }
}

/** One entry: the number in the margin when there is one, the words, a rule under them. A new entry prints
 *  — two steps, no curve — and never animates again.
 *  The transcript passes a number and the live log does not: a saved transcript is a fixed record, so its
 *  numbers do not move. The log is still being written, and there a number would only count the display
 *  order and change under the reader. */
@Composable
private fun LogEntry(text: String, print: Boolean, motion: Boolean, inset: Dp = 20.dp, number: Int? = null) {
    val a = remember { Animatable(if (print && motion) 0f else 1f) }
    LaunchedEffect(Unit) { if (a.value < 1f) a.animateTo(1f, tween(220, easing = Steps)) }
    Column(Modifier.fillMaxWidth().graphicsLayer { alpha = a.value; translationY = (1f - a.value) * 4.dp.toPx() }) {
        Row(Modifier.fillMaxWidth().padding(start = inset, end = inset, top = 10.dp, bottom = 10.dp)) {
            if (number != null) Text(
                "%02d".format(number), style = MaterialTheme.typography.labelSmall, color = Muted,
                modifier = Modifier.width(32.dp).padding(top = 4.dp),
            )
            SelectionContainer(Modifier.weight(1f)) {
                Text(text, style = MaterialTheme.typography.bodyLarge, color = Ink)
            }
        }
        HorizontalDivider(Modifier.padding(start = inset, end = inset), color = Rule)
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
            Box(Modifier.width(4.dp).height(56.dp * h).clip(RoundedCornerShape(2.dp)).background(Accent.copy(alpha = 0.35f + 0.65f * f)))
        }
    }
}

/* ───────────────────────────── detail ───────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreen(id: String, onBack: () -> Unit, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val motion = motionOn()
    val scope = rememberCoroutineScope()
    var m by remember { mutableStateOf(Store.get(ctx, id)) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var showTranscript by rememberSaveable(id) { mutableStateOf(false) }
    var groups by remember { mutableStateOf(Store.groups(ctx)) }

    // The recorder writes the translation and the summary into this file while the screen is open.
    // Reload on each step, or the screen keeps an old copy and does not show the new summary.
    val recStatus by RecorderService.status.collectAsState()
    LaunchedEffect(recStatus) { Store.get(ctx, id)?.let { m = it } }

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
                                "${dayStamp(it.createdAt)} · ${fmtDur(it.durationSec)}",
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
                        // Summary, action items and open points only. The transcript has its own button.
                        m?.let {
                            if (it.summary.isBlank()) err = "No summary yet — nothing to share. Summarise this meeting first."
                            else share(ctx, "Share summary", summaryText(it))
                        }
                    }) { Icon(Icons.Default.Share, "Share summary", tint = Ink) }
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
                Modifier.heightIn(min = 40.dp).clip(CircleShape).border(1.dp, Accent, CircleShape)
                    .clickable { picking = true }.padding(start = 14.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (cur.group.isBlank()) "Add to a group" else cur.group,
                    style = MaterialTheme.typography.labelLarge,
                    color = Accent,
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Default.KeyboardArrowDown, "Change group", tint = Accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(16.dp))

            if (renaming) TextPromptDialog(
                title = "Recording title",
                initial = cur.title,
                onDone = { v ->
                    renaming = false
                    if (v.isNotBlank() && v != cur.title) {
                        // Change the title only, on the newest file: the recorder may be writing a summary now.
                        m = Store.update(ctx, cur.id) { it.copy(title = v) } ?: m; onChanged()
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
                        val upd = Store.update(ctx, cur.id) { it.copy(group = g) }
                        if (g.isNotBlank()) Store.addGroup(ctx, g)
                        groups = Store.groups(ctx); m = upd ?: m; onChanged()
                    }
                },
                onClose = { picking = false },
            )

            val generate = {
                busy = true; err = ""
                scope.launch {
                    val res = withContext(Dispatchers.IO) { runCatching { Llm.summarize(Store.cfg(ctx, "llm"), cur.transcript, Store.outLang(ctx) == "english") } }
                    res.onSuccess { s -> m = Store.update(ctx, cur.id) { it.copy(summary = s) } ?: m; onChanged() }
                        .onFailure { err = "Couldn't summarise: ${it.message?.take(120) ?: "network error"}. Try again." }
                    busy = false
                }
            }
            if (cur.summary.isNotBlank()) Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Container).padding(18.dp),
            ) {
                val opensWithHeading = remember(cur.summary) {
                    cur.summary.lines().firstOrNull { it.isNotBlank() }?.let { isHeading(it.trim()) } ?: false
                }
                if (!opensWithHeading) SectionLabel("SUMMARY", Second)
                SelectionContainer { SummaryBody(cur.summary) }
            }
            if (cur.transcript.isNotBlank() && cur.summary.isBlank()) FilledTonalButton(
                onClick = { generate() }, enabled = !busy,
            ) { Text(if (busy) "Summarising…" else "Summarise this meeting") }
            if (err.isNotBlank()) Text(err, style = MaterialTheme.typography.bodySmall, color = Danger, modifier = Modifier.padding(top = 8.dp))

            // The perforation: the summary and the transcript are torn apart and shared apart.
            Spacer(Modifier.height(20.dp))
            Perforation()
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().clickable { showTranscript = !showTranscript },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { SectionLabel("Transcript", Ink) }
                if (cur.transcript.isNotBlank()) IconButton(onClick = {
                    share(ctx, "Share transcript", transcriptText(cur))
                }) { Icon(Icons.Default.Share, "Share transcript", tint = Muted, modifier = Modifier.size(20.dp)) }
                Icon(
                    if (showTranscript) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    if (showTranscript) "Minimise transcript" else "View transcript",
                    tint = Muted,
                )
            }
            // The record itself: the same entries the machine printed while people talked.
            AnimatedVisibility(
                visible = showTranscript,
                enter = expandVertically(tween(if (motion) 220 else 0)) + fadeIn(tween(if (motion) 220 else 0)),
                exit = shrinkVertically(tween(if (motion) 160 else 0)) + fadeOut(tween(if (motion) 120 else 0)),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    val paras = remember(cur.transcript) {
                        cur.transcript.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
                    }
                    if (paras.isEmpty()) Text(
                        "No speech was detected in this recording.",
                        style = MaterialTheme.typography.bodyLarge, color = Muted,
                        modifier = Modifier.padding(vertical = 12.dp),
                    ) else paras.forEachIndexed { i, t ->
                        LogEntry(text = t, print = false, motion = false, inset = 0.dp, number = i + 1)
                    }
                }
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}

/** A row of punched holes across the whole page, out past the 20 dp gutters, with its one cue. */
@Composable
private fun Perforation() {
    val hole = Rule
    Box(
        Modifier.layout { m, c ->
            val bleed = 20.dp.roundToPx()
            val p = m.measure(c.copy(minWidth = c.maxWidth + 2 * bleed, maxWidth = c.maxWidth + 2 * bleed))
            layout(c.maxWidth, p.height) { p.place(-bleed, 0) }
        }.height(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.fillMaxSize().clearAndSetSemantics { }.drawBehind {
            val step = 8.dp.toPx()
            var x = step / 2
            while (x < size.width) { drawCircle(hole, 2.dp.toPx(), Offset(x, size.height / 2)); x += step }
        })
        Text(
            "Shared separately", style = Label, color = Muted,
            modifier = Modifier.background(Ground).padding(horizontal = 10.dp),
        )
    }
}

@Composable
private fun SectionLabel(text: String, color: Color) {
    Text(text.uppercase(Locale.getDefault()), style = MaterialTheme.typography.labelMedium, color = color, modifier = Modifier.padding(bottom = 8.dp))
}

/* ───────────────────────────── settings ───────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(onBack: () -> Unit, onSaved: () -> Unit) {
    val ctx = LocalContext.current
    val keys = remember { mutableStateMapOf<String, String>().apply { Providers.NAMES.forEach { (id, _) -> put(id, Store.apiKey(ctx, id)) } } }
    var stt by remember { mutableStateOf(Store.cfg(ctx, "stt")) }
    var llm by remember { mutableStateOf(Store.cfg(ctx, "llm")) }
    var lang by remember { mutableStateOf(Store.lang(ctx)) }
    var expandLang by remember { mutableStateOf(false) }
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
                onClick = {
                    keys.forEach { (id, k) -> Store.setApiKey(ctx, id, k) }
                    Store.setCfg(ctx, "stt", stt.provider, stt.model)
                    Store.setCfg(ctx, "llm", llm.provider, llm.model)
                    Store.setLang(ctx, lang); Store.setOutLang(ctx, outLang); onSaved()
                },
                // Each chosen provider needs its key; an unused provider's key may stay empty.
                enabled = !keys[stt.provider].isNullOrBlank() && !keys[llm.provider].isNullOrBlank(),
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp).height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) { Text("Save", style = LabelKey) }
        },
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            SectionLabel("Speech to text (live)", Second)
            ProviderPicker(
                Providers.STT, stt.provider, stt.model,
                onProvider = { p -> stt = stt.copy(provider = p, model = Providers.STT.getValue(p).first()) },
                onModel = { stt = stt.copy(model = it) },
            )
            Spacer(Modifier.height(28.dp))
            SectionLabel("Summary", Second)
            ProviderPicker(
                Providers.LLM, llm.provider, llm.model,
                onProvider = { p -> llm = llm.copy(provider = p, model = Providers.LLM.getValue(p).first()) },
                onModel = { llm = llm.copy(model = it) },
            )

            Spacer(Modifier.height(28.dp))
            SectionLabel("API keys", Second)
            Providers.NAMES.forEach { (id, name) ->
                var show by remember { mutableStateOf(false) }
                val k = keys[id].orEmpty()
                OutlinedTextField(
                    value = k,
                    onValueChange = { keys[id] = it },
                    label = { Text(name) },
                    placeholder = { Text("Paste your key", color = Muted) },
                    singleLine = true,
                    visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = { if (k.isNotBlank()) TextButton(onClick = { show = !show }) { Text(if (show) "Hide" else "Show") } },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                )
            }
            Text(
                "Gemini: aistudio.google.com → API keys. Sarvam: dashboard.sarvam.ai. Keys are encrypted and stay on this phone.",
                style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 2.dp),
            )

            Spacer(Modifier.height(28.dp))
            SectionLabel("Spoken language", Second)
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Container)
                    .border(1.dp, Outline, RoundedCornerShape(8.dp))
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
                Column(Modifier.padding(top = 8.dp).clip(RoundedCornerShape(8.dp)).background(Container)) {
                    LazyColumn(Modifier.height(300.dp).fillMaxWidth()) {
                        items(LANGS) { (code, english, native) ->
                            Row(
                                Modifier.fillMaxWidth().clickable { lang = code; expandLang = false }.padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(native, style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.width(120.dp))
                                Text(english, style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.weight(1f))
                                if (code == lang) Icon(Icons.Default.Check, "Selected", tint = Accent, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            SectionLabel("Transcript and summary language", Second)
            Segments(listOf("meeting" to "Meeting language", "english" to "English"), outLang) { outLang = it }
            Text(
                "English translates the transcript and writes the summary in English. The original wording is not kept.",
                style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 6.dp),
            )

            Spacer(Modifier.height(28.dp))
            SectionLabel("Theme", Second)
            Segments(listOf("system" to "System", "light" to "Light", "dark" to "Dark"), themeMode) { themeMode = it; Store.setTheme(ctx, it) }

            Spacer(Modifier.height(32.dp))
            SectionLabel("Privacy", Second)
            Text(
                "Audio streams to ${Providers.name(stt.provider)} (${stt.model}) live while you record. The transcript is sent to ${Providers.name(llm.provider)} (${llm.model}) for the summary. Meetings are stored only on this phone.",
                style = MaterialTheme.typography.bodySmall, color = Muted,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ───────────────────────────── helpers ───────────────────────────── */

/** A provider dropdown, then a dropdown of that provider's models. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProviderPicker(
    models: Map<String, List<String>>, provider: String, model: String,
    onProvider: (String) -> Unit, onModel: (String) -> Unit,
) {
    Dropdown("Provider", Providers.name(provider), Providers.NAMES.map { it.first to it.second }, onProvider)
    Spacer(Modifier.height(10.dp))
    Dropdown("Model", model, models.getValue(provider).map { it to it }, onModel)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Dropdown(label: String, shown: String, options: List<Pair<String, String>>, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = it }) {
        OutlinedTextField(
            value = shown,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.menuAnchor().fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { (id, text) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { onPick(id); open = false })
            }
        }
    }
}

/** Material segmented buttons in the letter's ink: pill ends, the chosen segment filled blue. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Segments(options: List<Pair<String, String>>, selected: String, onPick: (String) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { i, (id, label) ->
            SegmentedButton(
                selected = selected == id,
                onClick = { onPick(id) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = Accent, activeContentColor = OnAccent, activeBorderColor = Accent,
                    inactiveContainerColor = Color.Transparent, inactiveContentColor = Accent, inactiveBorderColor = Accent,
                ),
                label = { Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1) },
            )
        }
    }
}

/** The model returns markdown. Render the three things it emits; never ship asterisks. */
@Composable
private fun SummaryBody(raw: String) {
    val lines = remember(raw) { raw.lines().map { it.trim() }.filter { it.isNotEmpty() } }
    val lift = with(LocalDensity.current) { 2.dp.roundToPx() }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lines.forEach { line ->
            val isBullet = line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• ")
            when {
                // The dot sits on the first line's x-height, whatever face the line falls back to.
                isBullet -> Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.alignBy { it.measuredHeight + lift }.size(5.dp).clip(CircleShape).background(Accent))
                    Spacer(Modifier.width(10.dp))
                    Text(cleanMd(line.drop(2)), style = MaterialTheme.typography.bodyLarge, color = Ink, modifier = Modifier.alignBy(FirstBaseline))
                }
                line.startsWith("# ") -> Text(   // topic header, multi-topic meetings only
                    cleanMd(line),
                    style = MaterialTheme.typography.titleMedium, color = Ink,
                    modifier = Modifier.padding(top = 16.dp),
                )
                isHeading(line) -> Text(
                    cleanMd(line).uppercase(Locale.ROOT),
                    style = MaterialTheme.typography.labelMedium, color = Second,
                    modifier = Modifier.padding(top = 10.dp),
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

/* ── sharing ──
 * Two sheets, never one: the summary carries Summary, action items and open points; the transcript
 * is the raw record and goes only through its own button. */

/** The summary alone. The date line says which meeting this is. */
internal fun summaryText(m: Meeting) = buildString {
    appendLine("${m.title} · ${dayStamp(m.createdAt)}")
    appendLine()
    appendLine(m.summary.trim())
}

internal fun transcriptText(m: Meeting) = buildString {
    appendLine("${m.title} · ${dayStamp(m.createdAt)}")
    appendLine()
    appendLine(m.transcript.trim())
}

private fun share(ctx: android.content.Context, label: String, body: String) {
    ctx.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, body.lineSequence().firstOrNull().orEmpty())
                .putExtra(Intent.EXTRA_TEXT, body),
            label,
        )
    )
}

private fun dayStamp(ts: Long): String =
    if (ts == 0L) "Meeting" else SimpleDateFormat("EEE d MMM, h:mm a", Locale.getDefault()).format(Date(ts))

/** The postmark date: day and month, as a post office prints it. */
private fun postDate(ts: Long): String =
    if (ts == 0L) "—" else SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(ts)).uppercase(Locale.getDefault())

