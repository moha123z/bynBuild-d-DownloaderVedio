package com.vdl.app

import android.Manifest
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ───────────────────────── الألوان (فاتح + داكن) ─────────────────────────

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF8C9CFF), onPrimary = Color(0xFF0B0E1A),
    primaryContainer = Color(0xFF2A3170), onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFF5CE1C6), onSecondary = Color(0xFF00201A),
    background = Color(0xFF0B0D13), onBackground = Color(0xFFE8EAF2),
    surface = Color(0xFF141824), onSurface = Color(0xFFE8EAF2),
    surfaceVariant = Color(0xFF1D2231), onSurfaceVariant = Color(0xFFA9AFC2),
    outline = Color(0xFF3A4052), outlineVariant = Color(0xFF2A3042),
    error = Color(0xFFFF7B7B), errorContainer = Color(0xFF4A1F24), onErrorContainer = Color(0xFFFFDAD6)
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF4655E0), onPrimary = Color.White,
    primaryContainer = Color(0xFFE1E4FF), onPrimaryContainer = Color(0xFF0B1070),
    secondary = Color(0xFF008F7A), onSecondary = Color.White,
    background = Color(0xFFF5F6FB), onBackground = Color(0xFF161925),
    surface = Color.White, onSurface = Color(0xFF161925),
    surfaceVariant = Color(0xFFE9ECF6), onSurfaceVariant = Color(0xFF596075),
    outline = Color(0xFFB4BACB), outlineVariant = Color(0xFFDDE1EE),
    error = Color(0xFFD32F2F), errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
)

/** لون مميّز لكل مستوى جودة (واضح في الفاتح والداكن) */
private fun qColor(q: Int): Color = when {
    q >= 2100 -> Color(0xFFF5A300)
    q >= 1400 -> Color(0xFFFF7043)
    q >= 1000 -> Color(0xFF7C6CFF)
    q >= 700 -> Color(0xFF1E9BF0)
    q >= 450 -> Color(0xFF14B8A6)
    else -> Color(0xFF8A94A8)
}

private fun labelColor(label: String, fallback: Color): Color = when {
    label.startsWith("8K") || label.startsWith("4K") -> qColor(2160)
    label.startsWith("2K") -> qColor(1440)
    label.startsWith("صوت") -> fallback
    else -> label.filter { it.isDigit() }.toIntOrNull()?.let { qColor(it) } ?: fallback
}

class MainActivity : ComponentActivity() {
    private var shared by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        shared = urlFrom(intent)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkScheme else LightScheme) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Root(shared) { shared = null }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        shared = urlFrom(intent)
    }

    private fun urlFrom(i: Intent?): String? =
        i?.takeIf { it.action == Intent.ACTION_SEND }?.getStringExtra(Intent.EXTRA_TEXT)
            ?.let { cleanUrl(it) }
}

// ───────────────────────── الهيكل العام ─────────────────────────

@Composable
fun Root(shared: String?, consume: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val c = MaterialTheme.colorScheme
    var tab by remember { mutableIntStateOf(0) }
    var url by rememberSaveable { mutableStateOf("") }
    var auto by remember { mutableStateOf(false) }
    var updating by remember { mutableStateOf(false) }
    val tasks by Engine.tasks.collectAsState()
    val items by Store.items.collectAsState()
    val running = tasks.count { it.st == St.RUNNING }
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) perm.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    LaunchedEffect(shared) {
        if (shared != null) { url = shared; tab = 0; auto = true; consume() }
    }

    // السطح الجذري يحدد لون النص الافتراضي (كان سبب اختفاء الكتابة)
    Surface(Modifier.fillMaxSize(), color = c.background, contentColor = c.onBackground) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(c.primary.copy(alpha = 0.14f), Color.Transparent), endY = 1100f)
            )
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                contentColor = c.onBackground,
                topBar = {
                    Row(
                        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(c.primary, c.secondary))),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.Download, null, tint = c.onPrimary) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("محمّل الفيديو", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            Text(
                                if (running > 0) "جارٍ تنزيل $running ملف…" else "حمّل بالجودة التي تريد وبحجم معروف",
                                color = if (running > 0) c.secondary else c.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        IconButton(onClick = { ctx.startActivity(Intent(ctx, LoginActivity::class.java)) }) {
                            Icon(Icons.Rounded.AccountCircle, "تسجيل الدخول")
                        }
                        IconButton(enabled = !updating, onClick = {
                            if (!Engine.online(ctx)) {
                                Toast.makeText(ctx, "لا يوجد اتصال بالإنترنت.", Toast.LENGTH_SHORT).show()
                            } else {
                                updating = true
                                Toast.makeText(ctx, "جارٍ تحديث المحرّك…", Toast.LENGTH_SHORT).show()
                                scope.launch {
                                    val m = Engine.update(ctx)
                                    updating = false
                                    Toast.makeText(ctx, m, Toast.LENGTH_LONG).show()
                                }
                            }
                        }) {
                            if (updating) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            else Icon(Icons.Rounded.Refresh, "تحديث المحرّك")
                        }
                    }
                },
                bottomBar = {
                    NavigationBar(containerColor = c.surface, contentColor = c.onSurface) {
                        val colors = NavigationBarItemDefaults.colors(
                            indicatorColor = c.primaryContainer,
                            selectedIconColor = c.onPrimaryContainer, selectedTextColor = c.primary,
                            unselectedIconColor = c.onSurfaceVariant, unselectedTextColor = c.onSurfaceVariant
                        )
                        NavigationBarItem(
                            selected = tab == 0, onClick = { tab = 0 }, colors = colors,
                            icon = { Icon(Icons.Rounded.Download, null) }, label = { Text("تحميل") }
                        )
                        NavigationBarItem(
                            selected = tab == 1, onClick = { tab = 1 }, colors = colors,
                            icon = {
                                BadgedBox(badge = { if (running > 0) Badge { Text("$running") } }) {
                                    Icon(Icons.Rounded.VideoLibrary, null)
                                }
                            },
                            label = { Text("المكتبة" + if (items.isNotEmpty()) " (${items.size})" else "") }
                        )
                    }
                }
            ) { pad ->
                Box(Modifier.padding(pad).fillMaxSize()) {
                    if (tab == 0) HomeScreen(url, { url = it }, auto, { auto = false }) { tab = 1 }
                    else LibraryScreen(tasks, items) { tab = 0 }
                }
            }
        }
    }
}

// ───────────────────────── مكوّنات مشتركة ─────────────────────────

@Composable
private fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = c.surface, contentColor = c.onSurface,
        border = BorderStroke(1.dp, c.outlineVariant)
    ) { Column(content = content) }
}

@Composable
private fun Pill(text: String, bg: Color = MaterialTheme.colorScheme.primaryContainer, fg: Color = MaterialTheme.colorScheme.onPrimaryContainer) {
    Text(
        text, color = fg, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(bg).padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun GradientButton(text: String, icon: ImageVector?, modifier: Modifier = Modifier, enabled: Boolean = true, loading: Boolean = false, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    val fg = if (enabled) c.onPrimary else c.onSurfaceVariant
    val brush = if (enabled) Brush.linearGradient(listOf(c.primary, c.secondary))
    else Brush.linearGradient(listOf(c.surfaceVariant, c.surfaceVariant))
    Row(
        modifier.clip(shape).background(brush).clickable(enabled = enabled && !loading, onClick = onClick).padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = fg)
        else {
            if (icon != null) { Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)) }
            Text(text, color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Toggle(options: List<Pair<String, ImageVector>>, sel: Int, onSel: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surfaceVariant).padding(4.dp)) {
        options.forEachIndexed { idx, (txt, ic) ->
            val on = idx == sel
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .background(if (on) c.primary else Color.Transparent)
                    .clickable { onSel(idx) }.padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(ic, null, Modifier.size(19.dp), tint = if (on) c.onPrimary else c.onSurfaceVariant)
                Spacer(Modifier.width(8.dp))
                Text(txt, fontWeight = FontWeight.Bold, color = if (on) c.onPrimary else c.onSurfaceVariant)
            }
        }
    }
}

/** كارت جودة فيديو: الاسم بلونه + الحجم بوضوح */
@Composable
private fun QualityCard(o: QOpt, sel: Boolean, best: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val acc = qColor(o.q)
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier.clip(shape)
            .background(if (sel) acc.copy(alpha = 0.16f) else c.surface)
            .border(if (sel) 2.dp else 1.dp, if (sel) acc else c.outlineVariant, shape)
            .clickable(onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(o.label ?: qLabel(o.q), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = acc, modifier = Modifier.weight(1f))
            if (sel) Icon(Icons.Rounded.CheckCircle, null, tint = acc, modifier = Modifier.size(22.dp))
            else if (best) Pill("الأعلى", acc.copy(alpha = 0.18f), acc)
        }
        Text(o.tag ?: qTag(o.q), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            sizeLabel(o.bytes, o.approx), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall,
            color = if (o.bytes > 0) c.onSurface else c.onSurfaceVariant
        )
    }
}

@Composable
private fun AudioCard(title: String, desc: String, size: String, sel: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val acc = c.secondary
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier.clip(shape)
            .background(if (sel) acc.copy(alpha = 0.16f) else c.surface)
            .border(if (sel) 2.dp else 1.dp, if (sel) acc else c.outlineVariant, shape)
            .clickable(onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = acc, modifier = Modifier.weight(1f))
            if (sel) Icon(Icons.Rounded.CheckCircle, null, tint = acc, modifier = Modifier.size(22.dp))
        }
        Text(desc, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(size, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
    }
}

@Composable
private fun Thumb(thumb: String?, audio: Boolean, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Box(modifier.clip(RoundedCornerShape(14.dp)).background(c.surfaceVariant), contentAlignment = Alignment.Center) {
        if (thumb != null) {
            val model: Any = if (thumb.startsWith("/")) File(thumb) else thumb
            AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Icon(if (audio) Icons.Rounded.MusicNote else Icons.Rounded.Movie, null, tint = c.onSurfaceVariant)
        }
    }
}

@Composable
private fun ErrorBox(msg: String, raw: String? = null) {
    val c = MaterialTheme.colorScheme
    val clip = LocalClipboardManager.current
    val ctx = LocalContext.current
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.errorContainer).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.ErrorOutline, null, tint = c.onErrorContainer)
            Text(msg, color = c.onErrorContainer, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        }
        if (raw != null) TextButton(onClick = {
            clip.setText(AnnotatedString(raw))
            Toast.makeText(ctx, "تم نسخ تفاصيل الخطأ", Toast.LENGTH_SHORT).show()
        }) { Text("نسخ تفاصيل الخطأ", color = c.onErrorContainer) }
    }
}

// ───────────────────────── شاشة التحميل ─────────────────────────

@Composable
fun HomeScreen(url: String, onUrl: (String) -> Unit, auto: Boolean, onAuto: () -> Unit, onStarted: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val clip = LocalClipboardManager.current
    val focus = LocalFocusManager.current
    val c = MaterialTheme.colorScheme
    val es by Engine.state.collectAsState()
    var loading by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<Info?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    var audio by remember { mutableStateOf(Prefs.audio) }
    var q by remember { mutableStateOf<Int?>(null) }
    var afmt by remember { mutableStateOf(Prefs.afmt) }

    fun analyze(raw: String) {
        focus.clearFocus()
        val u = cleanUrl(raw)
        if (u == null) { err = "الصق رابطًا صحيحًا يبدأ بـ http أو https."; return }
        if (!Engine.online(ctx)) { err = "لا يوجد اتصال بالإنترنت."; return }
        err = null; info = null; loading = true
        scope.launch {
            try {
                val i = Engine.analyze(u)
                info = i
                audio = if (i.hasVideo) Prefs.audio else true
                val pref = Prefs.q
                q = i.opts.firstOrNull { it.q <= pref }?.q ?: i.opts.lastOrNull()?.q
            } catch (e: Throwable) {
                err = Engine.friendly(e)
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(auto) { if (auto) { onAuto(); analyze(url) } }

    val cur = info
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp).animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (cur == null) {
                Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("حمّل أي فيديو", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text("الصق الرابط، اختر الجودة، وشوف الحجم قبل ما تبدأ.", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Panel {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = url, onValueChange = onUrl, singleLine = true,
                        placeholder = { Text("الصق رابط الفيديو هنا") },
                        leadingIcon = { Icon(Icons.Rounded.Link, null) },
                        trailingIcon = {
                            if (url.isNotEmpty()) IconButton(onClick = { onUrl(""); info = null; err = null }) { Icon(Icons.Rounded.Close, "مسح") }
                            else IconButton(onClick = {
                                val t = clip.getText()?.text?.trim()
                                if (t.isNullOrBlank()) Toast.makeText(ctx, "الحافظة فارغة", Toast.LENGTH_SHORT).show()
                                else { onUrl(t); analyze(t) }
                            }) { Icon(Icons.Rounded.ContentPaste, "لصق", tint = c.primary) }
                        },
                        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { analyze(url) })
                    )
                    GradientButton("تحليل الرابط", Icons.Rounded.Search, Modifier.fillMaxWidth(), enabled = url.isNotBlank(), loading = loading) { analyze(url) }
                }
            }

            if (es == 0) {
                Panel {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("جارٍ تجهيز المحرّك (أول تشغيل فقط)…", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)))
                    }
                }
            }
            if (es == 2) ErrorBox("تعذّر تجهيز المحرّك: ${Engine.initError}")
            err?.let { ErrorBox(it, Engine.lastRaw.takeIf { r -> r.isNotBlank() }) }

            if (cur == null && !loading && err == null) {
                Panel {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(
                            "١" to "انسخ رابط الفيديو أو شاركه مباشرة للتطبيق",
                            "٢" to "اضغط على أيقونة اللصق وسيتم التحليل تلقائيًا",
                            "٣" to "اختر الجودة وشوف حجمها قبل التحميل"
                        ).forEach { (n, t) ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(Modifier.size(30.dp).clip(CircleShape).background(c.primaryContainer), contentAlignment = Alignment.Center) {
                                    Text(n, color = c.onPrimaryContainer, fontWeight = FontWeight.Bold)
                                }
                                Text(t, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Text("📁 الملفات تُحفظ في $FOLDER_LABEL", color = c.secondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (cur != null) {
                Panel {
                    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                        if (cur.thumb != null) AsyncImage(
                            model = cur.thumb, contentDescription = null, contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().background(c.surfaceVariant)
                        ) else Box(Modifier.fillMaxSize().background(c.surfaceVariant))
                        Box(
                            Modifier.fillMaxSize().background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)), startY = 120f)
                            )
                        )
                        if (cur.dur > 0) Text(
                            fmtDur(cur.dur), color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                                .clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                        if (cur.site.isNotBlank()) Box(Modifier.align(Alignment.TopStart).padding(10.dp)) {
                            Pill(cur.site, Color.Black.copy(alpha = 0.6f), Color.White)
                        }
                    }
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(cur.title, maxLines = 3, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                        if (cur.by.isNotBlank()) Text(cur.by, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        if (cur.note.isNotBlank()) Text(cur.note, color = c.secondary, style = MaterialTheme.typography.bodySmall)
                    }
                }

                val isPhoto = cur.direct?.images?.isNotEmpty() == true
                if (cur.hasVideo) {
                    Toggle(
                        listOf(
                            (if (isPhoto) "صور" else "فيديو") to (if (isPhoto) Icons.Rounded.Image else Icons.Rounded.Videocam),
                            "صوت" to Icons.Rounded.Audiotrack
                        ),
                        if (audio) 1 else 0
                    ) { audio = it == 1 }
                } else {
                    Toggle(listOf("صوت" to Icons.Rounded.Audiotrack), 0) { }
                }

                if (!audio) {
                    Text("اختر الجودة", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    if (cur.opts.isEmpty()) {
                        Panel { Text("سيتم تحميل أفضل جودة متاحة (الحجم غير معروف).", Modifier.padding(14.dp), color = c.onSurfaceVariant) }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            cur.opts.chunked(2).forEachIndexed { row, pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEachIndexed { k, o ->
                                        QualityCard(o, q == o.q, row == 0 && k == 0, Modifier.weight(1f)) { q = o.q }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Text("صيغة الصوت", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    if (cur.direct != null) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AudioCard("MP3", "الصوت الأصلي للمنشور", sizeLabel(cur.audioBytes, cur.audioApprox), true, Modifier.weight(1f)) { }
                        Spacer(Modifier.weight(1f))
                    } else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AudioCard("MP3", "متوافق مع كل الأجهزة", sizeLabel(cur.mp3Bytes(), true), afmt == "mp3", Modifier.weight(1f)) { afmt = "mp3" }
                        AudioCard("M4A", "جودة أصلية • حجم أصغر", sizeLabel(cur.audioBytes, cur.audioApprox), afmt == "m4a", Modifier.weight(1f)) { afmt = "m4a" }
                    }
                }
                Text(
                    "علامة ~ تعني حجمًا تقديريًا وقد يختلف قليلًا عن الحجم النهائي.",
                    color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall
                )
                if (cur.report.isNotBlank()) TextButton(onClick = {
                    clip.setText(AnnotatedString(cur.report))
                    Toast.makeText(ctx, "تم نسخ تقرير التحليل", Toast.LENGTH_SHORT).show()
                }) { Text("نسخ تقرير التحليل (للدعم)") }
            }
        }

        AnimatedVisibility(visible = cur != null, enter = fadeIn() + slideInVertically { it / 2 }) {
            if (cur != null) {
                val selBytes: Long
                val selApprox: Boolean
                if (audio) {
                    if (afmt == "mp3" && cur.direct == null) { selBytes = cur.mp3Bytes(); selApprox = true } else { selBytes = cur.audioBytes; selApprox = cur.audioApprox }
                } else {
                    val o = cur.opts.firstOrNull { it.q == q }
                    selBytes = o?.bytes ?: 0L; selApprox = o?.approx ?: true
                }
                val free = Engine.freeBytes(ctx)
                val low = selBytes > 0 && free < selBytes * 2.1
                val accent = if (audio) c.secondary else qColor(q ?: 0)
                Surface(
                    color = c.surface, contentColor = c.onSurface, tonalElevation = 6.dp, shadowElevation = 12.dp,
                    shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Pill(
                                if (audio) "صوت • " + (if (cur.direct != null) "MP3" else afmt.uppercase()) else (q?.let { qq -> cur.opts.firstOrNull { it.q == qq }?.label ?: qLabel(qq) } ?: "الأفضل"),
                                accent.copy(alpha = 0.18f), accent
                            )
                            Spacer(Modifier.weight(1f))
                            Text("الحجم  ", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            Text(sizeLabel(selBytes, selApprox), color = c.onSurface, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                        }
                        if (low) Text(
                            "المساحة المتاحة (${fmtSize(free)}) أقل من المطلوب للتنزيل.",
                            color = c.error, style = MaterialTheme.typography.bodySmall
                        )
                        GradientButton("بدء التحميل", Icons.Rounded.Download, Modifier.fillMaxWidth(), enabled = !low) {
                            if (!Engine.online(ctx)) {
                                err = "لا يوجد اتصال بالإنترنت."
                            } else {
                                Prefs.audio = audio; Prefs.afmt = afmt
                                if (!audio) q?.let { Prefs.q = it }
                                Engine.download(ctx, Req(cur, audio, if (audio) null else q, afmt))
                                Toast.makeText(ctx, "بدأ التحميل", Toast.LENGTH_SHORT).show()
                                onStarted()
                            }
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── المكتبة ─────────────────────────

private fun whenText(t: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = t }
    val now = Calendar.getInstance()
    val y = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    fun same(a: Calendar, b: Calendar) = a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    val time = SimpleDateFormat("HH:mm", Locale.US).format(Date(t))
    return when {
        same(c, now) -> "اليوم $time"
        same(c, y) -> "أمس $time"
        else -> SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(t))
    }
}

private fun openFile(ctx: Context, uri: String, mime: String) {
    try {
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri), mime)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (e: Exception) {
        Toast.makeText(ctx, "تعذّر فتح الملف. ستجده في مجلد $FOLDER_LABEL", Toast.LENGTH_LONG).show()
    }
}

private fun shareFile(ctx: Context, item: Item) {
    try {
        val send = Intent(Intent.ACTION_SEND).setType(item.mime)
            .putExtra(Intent.EXTRA_STREAM, Uri.parse(item.uri))
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        ctx.startActivity(Intent.createChooser(send, "مشاركة").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(ctx, "تعذّرت المشاركة.", Toast.LENGTH_SHORT).show()
    }
}

private fun openFolder(ctx: Context) {
    try {
        ctx.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(ctx, "افتح تطبيق الملفات ← Download ← $FOLDER", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun LibraryScreen(tasks: List<Task>, items: List<Item>, onHome: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val c = MaterialTheme.colorScheme
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableIntStateOf(0) } // 0 الكل، 1 فيديو، 2 صوت
    var del by remember { mutableStateOf<Item?>(null) }
    var alsoFile by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { Store.prune(ctx) } }

    val shown = items.filter {
        (filter == 0 || (filter == 2) == it.audio) && (query.isBlank() || it.title.contains(query.trim(), true))
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 6.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (tasks.isNotEmpty()) {
            item(key = "h_tasks") { Text("قيد التنزيل (${tasks.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium) }
            items(tasks.asReversed(), key = { "t" + it.id }) { TaskCard(it) }
        }

        if (items.isEmpty()) {
            if (tasks.isEmpty()) item(key = "empty") {
                Column(
                    Modifier.fillMaxWidth().padding(top = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.size(96.dp).clip(CircleShape).background(c.primaryContainer), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.CloudDownload, null, Modifier.size(48.dp), tint = c.onPrimaryContainer)
                    }
                    Text("مكتبتك فارغة", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                    Text("كل ما تحمّله سيظهر هنا ويبقى محفوظًا حتى بعد إغلاق التطبيق.", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    GradientButton("ابدأ التحميل", Icons.Rounded.Download, Modifier.padding(top = 8.dp).width(200.dp)) { onHome() }
                }
            }
        } else {
            item(key = "summary") {
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(
                        Brush.linearGradient(listOf(c.primary.copy(alpha = 0.28f), c.secondary.copy(alpha = 0.18f)))
                    ).border(1.dp, c.outlineVariant, RoundedCornerShape(22.dp))
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${items.size} ملف", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                            Text("المساحة: " + fmtSize(items.sumOf { it.bytes }), color = c.onSurface, style = MaterialTheme.typography.bodyMedium)
                            Text(FOLDER_LABEL, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                        FilledTonalButton(onClick = { openFolder(ctx) }, shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Rounded.FolderOpen, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp)); Text("فتح المجلد")
                        }
                    }
                }
            }
            item(key = "search") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it }, singleLine = true,
                        placeholder = { Text("ابحث في التنزيلات") },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, "مسح") } },
                        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("الكل", "فيديو", "صوت").forEachIndexed { idx, l ->
                            FilterChip(selected = filter == idx, onClick = { filter = idx }, label = { Text(l) })
                        }
                    }
                }
            }
            if (shown.isEmpty()) item(key = "none") {
                Text("لا توجد نتائج مطابقة.", color = c.onSurfaceVariant, modifier = Modifier.padding(top = 24.dp))
            }
            items(shown, key = { it.id }) { ItemCard(it) { del = it } }
        }
    }

    del?.let { d ->
        AlertDialog(
            onDismissRequest = { del = null },
            title = { Text("حذف من المكتبة؟") },
            text = {
                Column {
                    Text(d.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(Modifier.clickable { alsoFile = !alsoFile }.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = alsoFile, onCheckedChange = { alsoFile = it })
                        Text("حذف الملف من الجهاز أيضًا")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val x = d
                    del = null
                    scope.launch(Dispatchers.IO) { Store.remove(ctx, x.id, alsoFile) }
                }) { Text("حذف", color = c.error) }
            },
            dismissButton = { TextButton(onClick = { del = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun ItemCard(item: Item, onDelete: () -> Unit) {
    val ctx = LocalContext.current
    val c = MaterialTheme.colorScheme
    val acc = labelColor(item.quality, c.secondary)
    Panel(Modifier.clip(RoundedCornerShape(22.dp)).clickable { openFile(ctx, item.uri, item.mime) }) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                Thumb(item.thumb, item.audio, Modifier.width(112.dp).height(66.dp))
                Box(
                    Modifier.align(Alignment.Center).size(30.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.PlayArrow, null, Modifier.size(20.dp), tint = Color.White) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(item.quality, acc.copy(alpha = 0.18f), acc)
                    Text(fmtSize(item.bytes), color = c.onSurface, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    listOf(whenText(item.at), item.site).filter { it.isNotBlank() }.joinToString(" • "),
                    color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall
                )
            }
            Column {
                IconButton(onClick = { shareFile(ctx, item) }, modifier = Modifier.size(38.dp)) { Icon(Icons.Rounded.Share, "مشاركة", Modifier.size(20.dp)) }
                IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) { Icon(Icons.Rounded.Delete, "حذف", Modifier.size(20.dp), tint = c.error) }
            }
        }
    }
}

@Composable
private fun TaskCard(t: Task) {
    val ctx = LocalContext.current
    val c = MaterialTheme.colorScheme
    val acc = labelColor(t.label, c.secondary)
    val prog by animateFloatAsState(t.p / 100f, label = "progress")
    Panel {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Thumb(t.thumb, t.req.audio, Modifier.width(96.dp).height(58.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Pill(t.label, acc.copy(alpha = 0.18f), acc)
                    Text(t.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                }
                when (t.st) {
                    St.RUNNING -> {
                        LinearProgressIndicator(
                            progress = { prog },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                        )
                        val parts = mutableListOf("${t.p.toInt()}%")
                        if (t.phase.isNotEmpty() && t.phase != "جارٍ التنزيل") parts += t.phase
                        else {
                            if (t.speed.isNotEmpty()) parts += "\u200E" + t.speed
                            if (t.eta.isNotEmpty()) parts += "متبقي \u200E" + t.eta
                            if (t.total > 0) parts += fmtSize((t.total * t.p / 100f).toLong()) + " / ~" + fmtSize(t.total)
                        }
                        Text(parts.joinToString(" • "), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                    St.ERROR -> Text(t.msg, color = c.error, style = MaterialTheme.typography.bodySmall)
                    St.CANCELED -> Text("أُلغي", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    St.DONE -> {}
                }
            }
            when (t.st) {
                St.RUNNING -> IconButton(onClick = { Engine.cancel(t.id) }) { Icon(Icons.Rounded.Close, "إلغاء") }
                else -> Column {
                    IconButton(onClick = { Engine.retry(ctx, t.id) }, modifier = Modifier.size(38.dp)) { Icon(Icons.Rounded.Replay, "إعادة المحاولة", Modifier.size(20.dp), tint = c.primary) }
                    IconButton(onClick = { Engine.remove(t.id) }, modifier = Modifier.size(38.dp)) { Icon(Icons.Rounded.Delete, "إزالة", Modifier.size(20.dp)) }
                }
            }
        }
    }
}
