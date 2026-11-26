package com.ayhankorkmaz.loca.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings as AndroidSettings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.ayhankorkmaz.loca.BuildConfig
import com.ayhankorkmaz.loca.data.AppsRepo
import com.ayhankorkmaz.loca.data.DreamStyle
import com.ayhankorkmaz.loca.data.I18n
import com.ayhankorkmaz.loca.data.Markets
import com.ayhankorkmaz.loca.data.Settings
import com.ayhankorkmaz.loca.data.SortMode
import com.ayhankorkmaz.loca.data.Store
import com.ayhankorkmaz.loca.data.TvApp
import com.ayhankorkmaz.loca.data.Usage
import com.ayhankorkmaz.loca.pano.PanoServer
import kotlinx.coroutines.delay

private val Night = Color(0xFF0F2236)
private val Pale = Color(0xFFB5D4F4)
private val Soft = Color(0xFFD3D1C7)

private enum class Section { APPS, HOME, DREAM, LANG, BACKUP }

private enum class Edit { NAME, CITY, MARKETS }

/**
 * Kumandayla gezilen ayarlar. Solda bölümler (odaklanınca açılır), sağda satırlar.
 * Her satır Tamam ile değişir; seçenekli satırlar sıradaki seçeneğe geçer.
 */
@Composable
fun SettingsScreen(apps: List<TvApp>, usage: Usage, panoUrl: String?, onClose: () -> Unit) {
    val st by Store.settings.collectAsState()
    val s = I18n.s
    var section by remember { mutableStateOf(Section.APPS) }
    var moving by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<Edit?>(null) }
    val navReqs = remember { Section.entries.associateWith { FocusRequester() } }
    val contentFr = remember { FocusRequester() }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Row(
            Modifier.fillMaxSize().background(Night)
                .onPreviewKeyEvent { e ->
                    // Taşırken geri tuşu önce taşımayı bırakır.
                    if (moving != null && e.key == Key.Back) {
                        if (e.type == KeyEventType.KeyUp) moving = null
                        true
                    } else false
                }
                .padding(horizontal = 36.dp, vertical = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Column(Modifier.width(230.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("⚙  " + s.settings, color = Amber, fontFamily = FontFamily.Serif, fontSize = 30.sp, modifier = Modifier.padding(bottom = 10.dp))
                val labels = mapOf(
                    Section.APPS to s.secApps, Section.HOME to s.secHome, Section.DREAM to s.secDream,
                    Section.LANG to s.secLang, Section.BACKUP to s.secBackup,
                )
                Section.entries.forEach { sec ->
                    // Sağ tuş her zaman bölümün ilk satırına gider (yan hizadaki satıra değil).
                    NavItem(labels.getValue(sec), selected = section == sec,
                        modifier = Modifier.focusRequester(navReqs.getValue(sec)).focusProperties { right = contentFr },
                        onFocus = { if (moving == null) section = sec })
                }
                Spacer(Modifier.weight(1f))
                Text(s.backToClose, color = Soft.copy(alpha = 0.6f), fontSize = 12.sp)
            }
            Box(
                Modifier.weight(1f).fillMaxHeight()
                    // Sol tuşla çıkınca açık bölümün menü öğesine dön (başka bölüme kaymasın).
                    .focusProperties {
                        onExit = { if (requestedFocusDirection == FocusDirection.Left) navReqs.getValue(section).requestFocus() }
                    }
                    .focusRequester(contentFr).focusGroup(),
            ) {
                when (section) {
                    Section.APPS -> AppsSection(apps, st, usage, moving) { moving = it }
                    Section.HOME -> Rows {
                        item { ValueRow(s.nameRow, st.name ?: "—") { editing = Edit.NAME } }
                        item { ValueRow(s.cityRow, st.city ?: s.automatic) { editing = Edit.CITY } }
                        item { ValueRow(s.marketsRow, st.markets ?: Markets.DEFAULT) { editing = Edit.MARKETS } }
                        item { Spacer(Modifier.height(6.dp)) }
                        toggle(s.tGreeting, st.showGreeting) { copy(showGreeting = it) }
                        toggle(s.tMarkets, st.showMarkets) { copy(showMarkets = it) }
                        toggle(s.tWeather, st.showWeather) { copy(showWeather = it) }
                        toggle(s.tCalendar, st.showCalendar) { copy(showCalendar = it) }
                        toggle(s.tPano, st.showPano) { copy(showPano = it) }
                        toggle(s.tUsage, st.showUsage) { copy(showUsage = it) }
                        toggle(s.tSlogans, st.showSlogans) { copy(showSlogans = it) }
                        toggle(s.tPrecip, st.showPrecip) { copy(showPrecip = it) }
                    }
                    Section.DREAM -> DreamSection(st)
                    Section.LANG -> Rows {
                        item {
                            val opts = listOf("auto" to s.langAuto, "tr" to "Türkçe", "en" to "English")
                            ChoiceRow(s.langRow, opts.map { it.second }, opts.indexOfFirst { it.first == st.lang }.coerceAtLeast(0)) { i ->
                                Store.update { it.copy(lang = opts[i].first) }
                            }
                        }
                        item {
                            ChoiceRow(s.tempRow, listOf("°C", "°F"), if (st.fahrenheit) 1 else 0) { i -> Store.update { it.copy(fahrenheit = i == 1) } }
                        }
                        item {
                            ChoiceRow(s.clockRow, listOf(s.h24, s.h12), if (st.clock24) 0 else 1) { i -> Store.update { it.copy(clock24 = i == 0) } }
                        }
                    }
                    Section.BACKUP -> BackupSection(panoUrl)
                }
            }
        }
        LaunchedEffect(Unit) { delay(120); runCatching { navReqs.getValue(Section.APPS).requestFocus() } }
    }

    when (editing) {
        Edit.NAME -> TextDialog(s.nameDialogTitle, st.name, null, KeyboardCapitalization.Words) { r ->
            if (r != null) Store.setName(r); editing = null
        }
        Edit.CITY -> TextDialog(s.cityDialog, st.city, s.cityHint, KeyboardCapitalization.Words) { r ->
            if (r != null) Store.setCity(r); editing = null
        }
        Edit.MARKETS -> TextDialog(s.marketsDialog, st.markets ?: Markets.DEFAULT, s.marketsHint, KeyboardCapitalization.Characters) { r ->
            if (r != null) Store.setMarkets(r.takeIf { it != Markets.DEFAULT }); editing = null
        }
        null -> {}
    }
}

@Composable
private fun NavItem(label: String, selected: Boolean, modifier: Modifier, onFocus: () -> Unit) {
    Surface(
        onClick = onFocus,
        modifier = modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) onFocus() },
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) Color.White.copy(alpha = 0.10f) else Color.Transparent,
            focusedContainerColor = Amber,
            contentColor = if (selected) Color.White else Soft, focusedContentColor = Brown,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
    ) {
        Text(label, fontSize = 17.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp))
    }
}

@Composable
private fun Rows(content: LazyListScope.() -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 52.dp, bottom = 24.dp, start = 6.dp, end = 6.dp),
        modifier = Modifier.fillMaxSize(),
        content = content,
    )
}

private fun LazyListScope.toggle(label: String, value: Boolean, change: Settings.(Boolean) -> Settings) {
    item(key = label) { ToggleRow(label, value) { Store.update { it.change(!value) } } }
}

@Composable
private fun rowColors() = ClickableSurfaceDefaults.colors(
    containerColor = Color.White.copy(alpha = 0.06f), focusedContainerColor = Cream,
    contentColor = Color.White, focusedContentColor = Brown,
)

@Composable
private fun RowSurface(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
        colors = rowColors(),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f),
    ) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { content() }
    }
}

@Composable
private fun ValueRow(label: String, value: String, onClick: () -> Unit) {
    RowSurface(onClick) {
        Text(label, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Text(value, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 16.dp).widthIn(max = 380.dp))
        Text("  ›", fontSize = 17.sp)
    }
}

@Composable
private fun ToggleRow(label: String, value: Boolean, onToggle: () -> Unit) {
    RowSurface(onToggle) {
        Text(label, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Pill(if (value) I18n.s.on else I18n.s.off, value)
    }
}

@Composable
private fun Pill(text: String, on: Boolean) {
    Text(
        text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        color = if (on) Color.White else Brown,
        modifier = Modifier.clip(RoundedCornerShape(50))
            .background(if (on) Color(0xFF1D9E75) else Color(0xFFD3D1C7))
            .padding(horizontal = 12.dp, vertical = 3.dp),
    )
}

/** Tamam ile sıradaki seçeneğe geçer. */
@Composable
private fun ChoiceRow(label: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    RowSurface({ onSelect((selected + 1) % options.size) }) {
        Text(label, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEachIndexed { i, o ->
                Text(
                    o, fontSize = 14.sp,
                    fontWeight = if (i == selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (i == selected) Brown else Color.Unspecified,
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(if (i == selected) Amber else Color.Transparent)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun Help(text: String) {
    Text(text, color = Pale, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
}

@Composable
private fun AppsSection(apps: List<TvApp>, st: Settings, usage: Usage, moving: String?, setMoving: (String?) -> Unit) {
    val s = I18n.s
    val listState = rememberLazyListState()
    // Sıralama değişikliği kartlara anında yansısın diye yerel kopya; Store'a her adımda yazılır.
    var order by remember(apps) { mutableStateOf(apps.map { it.pkg }) }
    val byPkg = remember(apps) { apps.associateBy { it.pkg } }

    fun persist(newOrder: List<String>) {
        order = newOrder
        Store.update { it.copy(sort = SortMode.CUSTOM, order = newOrder) }
    }

    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 52.dp, bottom = 24.dp, start = 6.dp, end = 6.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "sort") {
            val modes = listOf(SortMode.CUSTOM to s.sortCustom, SortMode.USAGE to s.sortUsage, SortMode.ALPHA to s.sortAlpha)
            ChoiceRow(s.sortTitle, modes.map { it.second }, modes.indexOfFirst { it.first == st.sort }) { i ->
                Store.update { it.copy(sort = modes[i].first) }
            }
        }
        item(key = "help") { Help(if (st.sort == SortMode.USAGE) s.appsUsageHelp else s.appsHelp) }
        items(order, key = { it }) { pkg ->
            val app = byPkg[pkg] ?: return@items
            val hidden = pkg in st.hidden
            val isMoving = moving == pkg
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.animateItem()) {
                Surface(
                    onClick = {
                        if (isMoving) setMoving(null)
                        else {
                            // Elle taşımaya başlamak "Benim sıram"a geçirir (ekrandaki sırayla başlar).
                            if (st.sort != SortMode.CUSTOM) persist(order)
                            setMoving(pkg)
                        }
                    },
                    modifier = Modifier.weight(1f).onPreviewKeyEvent { e ->
                        if (!isMoving || e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        val i = order.indexOf(pkg)
                        val j = when (e.key) { Key.DirectionUp -> i - 1; Key.DirectionDown -> i + 1; else -> return@onPreviewKeyEvent e.key == Key.DirectionLeft || e.key == Key.DirectionRight }
                        if (j in order.indices) persist(order.toMutableList().apply { add(j, removeAt(i)) })
                        true
                    },
                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                    colors = if (isMoving) ClickableSurfaceDefaults.colors(
                        containerColor = Amber, focusedContainerColor = Amber, contentColor = Brown, focusedContentColor = Brown,
                    ) else rowColors(),
                    border = ClickableSurfaceDefaults.border(
                        focusedBorder = Border(BorderStroke(if (isMoving) 3.dp else 0.dp, Color.White), shape = RoundedCornerShape(14.dp)),
                    ),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = if (isMoving) 1.04f else 1.02f),
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(app.brand.bg),
                            contentAlignment = Alignment.Center) {
                            Text(app.label.take(1).uppercase(), color = app.brand.fg, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            app.label, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                            color = if (hidden && !isMoving) Soft.copy(alpha = 0.55f) else Color.Unspecified,
                        )
                        if (st.sort == SortMode.USAGE) usage.totals[pkg]?.let {
                            Text(s.duration(it), fontSize = 13.sp, color = Pale)
                        }
                        if (hidden) Text(s.hiddenTag, fontSize = 13.sp, color = Color(0xFFF7C1C1))
                        if (isMoving) Text(s.moving, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    onClick = {
                        Store.update { c -> c.copy(hidden = if (hidden) c.hidden - pkg else c.hidden + pkg) }
                    },
                    enabled = !isMoving,
                    modifier = Modifier.width(110.dp),
                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                    colors = rowColors(),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
                ) {
                    Text(if (hidden) s.show else s.hide, fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 12.dp).align(Alignment.Center))
                }
            }
        }
    }
    // Taşınan satır görünür kalsın.
    LaunchedEffect(order, moving) {
        val i = moving?.let { order.indexOf(it) } ?: return@LaunchedEffect
        val visible = listState.layoutInfo.visibleItemsInfo.map { it.index }
        val row = i + 2
        if (visible.isNotEmpty() && (row <= visible.first() || row >= visible.last())) listState.animateScrollToItem((row - 3).coerceAtLeast(0))
    }
}

@Composable
private fun DreamSection(st: Settings) {
    val s = I18n.s
    val ctx = LocalContext.current
    Rows {
        item {
            ChoiceRow(s.dreamStyle, listOf(s.dreamArt, s.dreamClock), if (st.dreamStyle == DreamStyle.ART) 0 else 1) { i ->
                Store.update { it.copy(dreamStyle = if (i == 0) DreamStyle.ART else DreamStyle.CLOCK) }
            }
        }
        if (st.dreamStyle == DreamStyle.ART) item {
            val opts = Settings.DREAM_MINUTES
            ChoiceRow(s.dreamEvery, opts.map { s.minutes(it) }, opts.indexOf(st.dreamMinutes).coerceAtLeast(0)) { i ->
                Store.update { it.copy(dreamMinutes = opts[i]) }
            }
        }
        toggle(s.dreamAgenda, st.dreamAgenda) { copy(dreamAgenda = it) }
        item { Spacer(Modifier.height(6.dp)) }
        item { ValueRow(s.dreamSystem, s.open) { openDreamSettings(ctx) } }
        item { Help(s.dreamSystemHelp) }
    }
}

private fun openTvSettings(ctx: Context) {
    runCatching { ctx.startActivity(Intent(AndroidSettings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

/** Android'in kendi kaldırma onayını açar; kullanıcı vazgeçerse hiçbir şey olmaz. */
private fun uninstallSelf(ctx: Context) {
    runCatching {
        ctx.startActivity(Intent(Intent.ACTION_DELETE, android.net.Uri.parse("package:" + ctx.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

private fun openDreamSettings(ctx: Context) {
    val tries = listOf(AndroidSettings.ACTION_DREAM_SETTINGS, AndroidSettings.ACTION_DISPLAY_SETTINGS, AndroidSettings.ACTION_SETTINGS)
    for (a in tries) {
        if (runCatching { ctx.startActivity(Intent(a).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess) return
    }
}

@Composable
private fun BackupSection(panoUrl: String?) {
    val s = I18n.s
    val ctx = LocalContext.current
    var confirm by remember { mutableStateOf(false) }
    var done by remember { mutableIntStateOf(0) }
    // Ekran her açıldığında yeniden bakılır: kullanıcı arada başka bir ana ekranı açmış olabilir.
    val others = remember { AppsRepo.otherHomes(ctx) }
    val disabled = remember { AppsRepo.disabledHomes(ctx) }
    val homeKeyOn = remember { com.ayhankorkmaz.loca.home.HomeKeyService.isEnabled(ctx) }
    Rows {
        // Yalnız sorun varken: servis kapalı ve HOME'u tutan başka bir ana ekran açık. Normalde bu satır hiç görünmez.
        if (!homeKeyOn && others.isNotEmpty()) {
            item {
                ValueRow(s.homeKeyRow, s.open) {
                    runCatching { ctx.startActivity(Intent(AndroidSettings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
            }
            item { Help(s.homeKeyHelp) }
            item { Spacer(Modifier.height(6.dp)) }
        }
        item { ValueRow(s.tvSettings, s.open) { openTvSettings(ctx) } }
        item { Help(s.tvSettingsHelp) }
        item { Spacer(Modifier.height(6.dp)) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.06f)).padding(16.dp)) {
                val bmp = remember(panoUrl) { panoUrl?.let { PanoServer.qr(it, 260).asImageBitmap() } }
                if (bmp != null) Image(bmp, null, Modifier.size(96.dp).clip(RoundedCornerShape(8.dp)))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(s.pBackupTitle, color = Amber, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(s.backupHelp, color = Soft, fontSize = 14.sp, lineHeight = 19.sp)
                    if (panoUrl != null) Text(panoUrl, color = Pale, fontSize = 12.sp)
                }
            }
        }
        item {
            ValueRow(s.resetRow, when { done > 0 -> s.resetDone; confirm -> s.resetConfirm; else -> "" }) {
                if (confirm) { Store.resetSettings(); confirm = false; done++ } else confirm = true
            }
        }
        item { Help(s.resetHelp) }
        item { Spacer(Modifier.height(6.dp)) }
        if (others.isNotEmpty()) {
            item { ValueRow(s.uninstallRow, "") { uninstallSelf(ctx) } }
            item { Help(s.uninstallHelp) }
        } else {
            item { Help("⚠ " + s.uninstallBlocked(disabled.joinToString(", "))) }
        }
        item { Spacer(Modifier.height(10.dp)) }
        item { InfoRow(s.version, BuildConfig.VERSION_NAME) }
        item { InfoRow(s.developer, "Ayhan Korkmaz · x.com/ayhankorkmaz_") }
        item { InfoRow(s.source, BuildConfig.SOURCE_URL.removePrefix("https://")) }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp)) {
        Text(label, color = Soft, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color.White, fontSize = 15.sp)
    }
}

/** Kumandanın klavyesiyle tek satırlık metin girişi (ad, şehir, piyasa listesi). */
@Composable
internal fun TextDialog(
    title: String, initial: String?, hint: String?, caps: KeyboardCapitalization, onClose: (String?) -> Unit,
) {
    val s = I18n.s
    var text by remember { mutableStateOf(initial ?: "") }
    val fr = remember { FocusRequester() }
    Dialog(onDismissRequest = { onClose(null) }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().padding(top = 40.dp), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.width(520.dp)
                    // Klavye kapalıyken geri tuşu pencereyi kapatsın (metin alanı tuşu yutuyordu).
                    .onPreviewKeyEvent { e ->
                        if (e.key == Key.Back && e.type == KeyEventType.KeyUp) { onClose(null); true } else false
                    }
                    .clip(RoundedCornerShape(20.dp)).background(Cream).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(title, color = Brown, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                BasicTextField(
                    value = text, onValueChange = { text = it.take(120) }, singleLine = true,
                    textStyle = TextStyle(color = Brown, fontSize = 22.sp, fontFamily = FontFamily.Serif),
                    keyboardOptions = KeyboardOptions(capitalization = caps, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onClose(text.trim()) }),
                    modifier = Modifier.fillMaxWidth().focusRequester(fr)
                        .clip(RoundedCornerShape(10.dp)).background(Color(0xFFFFF3A8)).padding(horizontal = 14.dp, vertical = 10.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = { onClose(text.trim()) },
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
                        colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xFFB3261E), focusedContainerColor = Color(0xFFD03A2F), contentColor = Color.White, focusedContentColor = Color.White),
                    ) { Text(s.save, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) }
                    Surface(
                        onClick = { onClose(null) },
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
                        colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent, focusedContainerColor = Color(0x22412402), contentColor = Brown, focusedContentColor = Brown),
                    ) { Text(s.cancel, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) }
                }
                if (hint != null) Text(hint, color = Color(0xFF854F0B), fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
    }
    LaunchedEffect(Unit) { delay(150); runCatching { fr.requestFocus() } }
}
