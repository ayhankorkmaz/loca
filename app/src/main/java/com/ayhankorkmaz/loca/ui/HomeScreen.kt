package com.ayhankorkmaz.loca.ui

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.res.painterResource
import com.ayhankorkmaz.loca.R
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.DialogProperties
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.ayhankorkmaz.loca.data.AppsRepo
import com.ayhankorkmaz.loca.data.CalendarRepo
import com.ayhankorkmaz.loca.data.Demo
import com.ayhankorkmaz.loca.data.Event
import com.ayhankorkmaz.loca.data.Agenda
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.CalendarContract
import androidx.compose.runtime.DisposableEffect
import com.ayhankorkmaz.loca.data.Markets
import com.ayhankorkmaz.loca.data.PanoMessage
import com.ayhankorkmaz.loca.data.Precip
import com.ayhankorkmaz.loca.data.Quote
import com.ayhankorkmaz.loca.data.Store
import com.ayhankorkmaz.loca.data.TimeSlots
import com.ayhankorkmaz.loca.data.TvApp
import com.ayhankorkmaz.loca.data.Usage
import com.ayhankorkmaz.loca.data.UsageRepo
import com.ayhankorkmaz.loca.data.Weather
import com.ayhankorkmaz.loca.data.WeatherNow
import com.ayhankorkmaz.loca.pano.PanoServer
import androidx.compose.foundation.BorderStroke
import com.ayhankorkmaz.loca.data.I18n
import com.ayhankorkmaz.loca.data.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Serif = FontFamily.Serif
internal val Amber = Color(0xFFFAC775)
internal val Cream = Color(0xFFF4E3C9)
internal val Brown = Color(0xFF412402)

@Composable
fun HomeScreen(demo: Boolean, permTick: Int) {
    val ctx = LocalContext.current
    // Ayarlar değişince ekran yeniden çizilir; metinler her çizimde seçili dilden okunur.
    val st by Store.settings.collectAsState()
    val s = I18n.s
    var resumeTick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        resumeTick++
        onPauseOrDispose { }
    }

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000 - now % 1000)
        }
    }

    val allApps by produceState(emptyList<TvApp>(), resumeTick) {
        value = withContext(Dispatchers.IO) { if (demo) Demo.apps() else AppsRepo.load(ctx) }
    }
    val usage by produceState(Usage(emptyMap(), null), resumeTick) {
        value = withContext(Dispatchers.IO) {
            if (demo) Demo.usage() else runCatching { UsageRepo.load(ctx, System.currentTimeMillis()) }.getOrDefault(Usage(emptyMap(), null))
        }
    }
    val arranged = remember(allApps, st.sort, st.order, usage.totals) { AppsRepo.arrange(allApps, st, usage.totals) }
    val apps = remember(arranged, st.hidden) { arranged.filter { it.pkg !in st.hidden } }
    // Takvim değişince (senkron bitince) kart kendiliğinden yenilensin.
    var calTick by remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) {
        val obs = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { calTick++ }
        }
        runCatching { ctx.contentResolver.registerContentObserver(CalendarContract.CONTENT_URI, true, obs) }
        onDispose { ctx.contentResolver.unregisterContentObserver(obs) }
    }
    LaunchedEffect(resumeTick, permTick) { if (!demo) withContext(Dispatchers.IO) { CalendarRepo.requestSync(ctx) } }
    val agenda by produceState<Agenda?>(null, resumeTick, permTick, calTick) {
        value = withContext(Dispatchers.IO) { if (demo) Demo.agenda() else CalendarRepo.agenda(ctx, System.currentTimeMillis()) }
    }
    val profileName by produceState<String?>(null, permTick) {
        value = withContext(Dispatchers.IO) { CalendarRepo.profileFirstName(ctx) }
    }
    val name = if (demo) "Ayhan" else st.name ?: profileName

    val quotes by produceState(emptyList<Quote>(), st.markets, st.showMarkets, s.code) {
        if (!st.showMarkets) return@produceState
        while (true) {
            runCatching { withContext(Dispatchers.IO) { Markets.load(st.markets) } }.getOrNull()
                ?.takeIf { it.isNotEmpty() }?.let { value = it }
            delay(10 * 60_000L)
        }
    }
    var editingName by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    val weather by produceState<WeatherNow?>(null, st.city, st.fahrenheit, st.showWeather) {
        value = null
        if (!st.showWeather) return@produceState
        while (true) {
            runCatching { value = withContext(Dispatchers.IO) { Weather.load(st.city, st.fahrenheit, s.code) } }
            delay(10 * 60_000L)
        }
    }
    val storedMsg by Store.message.collectAsState()
    val msg = if (demo) remember { Demo.message() } else storedMsg?.takeIf { now - it.at < 12 * 3600_000L }
    val panoUrl by produceState<String?>(null, resumeTick) {
        while (true) {
            value = if (demo) "http://192.168.1.20:8080/?k=4821" else PanoServer.url(ctx)
            delay(60_000)
        }
    }

    var focused by remember { mutableStateOf<TvApp?>(null) }
    val favorite = usage.favoriteNow?.takeIf { f -> apps.any { it.pkg == f } }
    val hero = focused?.takeIf { f -> apps.any { it.pkg == f.pkg } } ?: apps.firstOrNull { it.pkg == favorite } ?: apps.firstOrNull()
    val brand = hero?.brand ?: AppsRepo.fallbackBrand
    val bg by animateColorAsState(brand.deep, tween(600), label = "bg")
    val blob by animateColorAsState(brand.blob, tween(600), label = "blob")

    Box(Modifier.fillMaxSize().background(bg)) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(blob, size.width * 0.12f, Offset(size.width * 0.99f, size.height * 1.03f))
        }
        val forced by Store.forcedPrecip.collectAsState()
        PrecipOverlay(forced ?: weather?.takeIf { st.showPrecip }?.let { Weather.precipNow(it) } ?: Precip.NONE)

        Column(
            Modifier.fillMaxSize().padding(start = 28.dp, end = 28.dp, top = 24.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val right = st.showCalendar || st.showPano
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LeftColumn(Modifier.weight(1.1f).fillMaxHeight(), now, st, name, quotes, weather) { editingName = true }
                val isFav = hero != null && hero.pkg == favorite
                HeroCard(
                    Modifier.weight(if (right) 1.3f else 2.4f).fillMaxHeight(), hero,
                    tag = when {
                        isFav -> s.classic(TimeSlots.label(now))
                        st.showSlogans && hero != null -> brand.tag
                        else -> null
                    },
                    line = hero?.let { st.lines[it.pkg] } ?: when {
                        hero == null -> s.fallbackLine
                        st.showSlogans -> brand.line
                        else -> null
                    },
                    weekMinutes = hero?.takeIf { st.showUsage }?.let { usage.weekMinutes[it.pkg] },
                )
                if (right) {
                    Column(Modifier.weight(1.1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (st.showCalendar) CalendarCard(agenda, now, st.clock24)
                        if (st.showPano) PanoCard(Modifier.weight(1f).fillMaxWidth(), msg, panoUrl, now)
                    }
                }
            }
            AppRow(apps, favorite, s.code, onFocus = { focused = it }, onSettings = { settingsOpen = true }) { app ->
                if (!demo && AppsRepo.launch(ctx, app)) Store.recordLaunch(TimeSlots.bucket(System.currentTimeMillis()), app.pkg)
            }
        }
    }
    if (editingName) TextDialog(s.nameDialogTitle, st.name ?: profileName, s.nameDialogHint, KeyboardCapitalization.Words) { result ->
        if (result != null) Store.setName(result)
        editingName = false
    }
    if (settingsOpen) SettingsScreen(arranged, usage, panoUrl) { settingsOpen = false }
}

/** Dörtten fazla kalem varsa 2x2 sayfalar 12 sn'de bir döner. */
@Composable
private fun QuotePages(quotes: List<Quote>) {
    val pages = quotes.chunked(4)
    var page by remember(pages.size) { mutableIntStateOf(0) }
    LaunchedEffect(pages.size) {
        while (pages.size > 1) {
            delay(12_000)
            page = (page + 1) % pages.size
        }
    }
    AnimatedContent(
        targetState = page.coerceIn(0, pages.lastIndex),
        transitionSpec = { (fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 6 }) togetherWith fadeOut(tween(300)) },
        label = "quotes",
    ) { p ->
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pages[p].chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { q -> QuoteCard(Modifier.weight(1f), q) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
    if (pages.size > 1) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(start = 4.dp)) {
            pages.indices.forEach { i ->
                Box(Modifier.size(width = if (i == page) 14.dp else 5.dp, height = 5.dp).clip(RoundedCornerShape(50))
                    .background(if (i == page) Amber else Color.White.copy(alpha = 0.3f)))
            }
        }
    }
}

@Composable
private fun LeftColumn(
    modifier: Modifier, now: Long, st: Settings, name: String?, quotes: List<Quote>, w: WeatherNow?, onEditName: () -> Unit,
) {
    val s = I18n.s
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            RollingText(
                SimpleDateFormat(if (st.clock24) "HH:mm" else "h:mm", s.locale).format(Date(now)),
                TextStyle(fontFamily = Serif, fontSize = 64.sp, color = Amber, lineHeight = 64.sp),
            )
            if (!st.clock24) Text(
                SimpleDateFormat("a", s.locale).format(Date(now)), color = Amber.copy(alpha = 0.7f), fontSize = 18.sp,
                modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
            )
        }
        if (st.showGreeting) Surface(
            onClick = onEditName,
            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(50)),
            colors = ClickableSurfaceDefaults.colors(
                containerColor = Color.Transparent, focusedContainerColor = Color.White.copy(alpha = 0.14f),
                contentColor = Color(0xFFE8E2D6), focusedContentColor = Color.White,
            ),
            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
        ) {
        Row(Modifier.padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (name != null) {
                Box(Modifier.size(24.dp).clip(CircleShape).background(Amber), contentAlignment = Alignment.Center) {
                    Text(name.take(1).uppercase(s.locale), color = Brown, fontSize = 12.sp)
                }
            }
            Text(TimeSlots.greeting(now) + (name?.let { ", $it" } ?: ""), fontSize = 16.sp)
            if (name == null) {
                Text(
                    s.addName, color = Brown, fontSize = 12.sp,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Amber).padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(SimpleDateFormat(s.datePattern, s.locale).format(Date(now)), color = Color(0xFFB4B2A9), fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            // Ekranın imzası: küçük logo + soluk ad.
            Image(painterResource(R.drawable.ic_launcher), null, Modifier.size(15.dp).clip(RoundedCornerShape(4.dp)))
            Text("Loca", color = Color.White.copy(alpha = 0.45f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 5.dp, end = 2.dp))
        }

        if (quotes.isNotEmpty()) QuotePages(quotes)
        Spacer(Modifier.weight(1f))
        if (w != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val evening = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) >= 17
                WeatherCard(
                    Modifier.weight(1f), if (evening) s.tonight else s.today,
                    Weather.icon(w.nowCode, w.isDay), "${w.nowTemp}°",
                    if (evening) Weather.text(w.nowCode) else "${w.todayMax}° / ${w.todayMin}°",
                    Weather.cardColor(w.nowCode, w.isDay),
                )
                WeatherCard(
                    Modifier.weight(1f), s.tomorrow, Weather.icon(w.tmrCode, true), "${w.tmrMax}°",
                    Weather.tomorrowHint(w), Weather.cardColor(w.tmrCode, true), sub2 = "/ ${w.tmrMin}°",
                )
            }
        }
    }
}

@Composable
private fun QuoteCard(modifier: Modifier, q: Quote) {
    val up = q.changePct >= 0
    val c = if (up) Color(0xFFC0DD97) else Color(0xFFF7C1C1)
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.08f)).padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            Text(q.label, color = Color(0xFFB5D4F4), fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1)
            Text(q.changeText(), color = c, fontSize = 11.sp)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(q.valueText(), color = Color.White, fontSize = 18.sp, modifier = Modifier.weight(1f), maxLines = 1)
            Sparkline(q.points, c, Modifier.width(34.dp).height(14.dp).padding(bottom = 3.dp))
        }
    }
}

@Composable
private fun WeatherCard(
    modifier: Modifier, label: String, icon: String, temp: String, sub: String, color: Color, sub2: String? = null,
) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(color).padding(horizontal = 12.dp, vertical = 8.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(icon, fontSize = 22.sp)
            Text(temp, color = Color.White, fontSize = 24.sp)
            if (sub2 != null) Text(sub2, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
        }
        Text(sub, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun HeroCard(modifier: Modifier, app: TvApp?, tag: String?, line: String?, weekMinutes: Long?) {
    val brand = app?.brand ?: AppsRepo.fallbackBrand
    val cardBg by animateColorAsState(brand.bg, tween(500), label = "hero")
    val cardFg by animateColorAsState(brand.fg, tween(500), label = "heroFg")
    Box(modifier.clip(RoundedCornerShape(24.dp)).background(cardBg)) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.10f), size.width * 0.32f, Offset(size.width * 0.95f, size.height * 0.05f))
            drawCircle(Color.Black.copy(alpha = 0.12f), size.width * 0.2f, Offset(size.width * 0.02f, size.height * 1.0f))
        }
        Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.SpaceBetween) {
            if (tag != null) Text(
                tag, color = Brown, fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Amber).padding(horizontal = 12.dp, vertical = 4.dp),
            ) else Spacer(Modifier.height(1.dp))
            Column {
                Text(
                    (app?.label ?: "Loca").uppercase(Locale.ROOT), color = cardFg, fontSize = 58.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, lineHeight = 60.sp,
                )
                if (line != null) Text(line, color = cardFg.copy(alpha = 0.85f), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(if (brand.bg == Color.White) Color(0xFFE24B4A) else Color.White), contentAlignment = Alignment.Center) {
                    Text("▶", color = if (brand.bg == Color.White) Color.White else Color(0xFF1B1B1A), fontSize = 14.sp)
                }
                Text(I18n.s.pressOk, color = cardFg, fontSize = 15.sp)
                Spacer(Modifier.weight(1f))
                if (weekMinutes != null && weekMinutes > 0) {
                    Text(I18n.s.thisWeek(UsageRepo.format(weekMinutes)), color = cardFg.copy(alpha = 0.8f), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun CalendarCard(agenda: Agenda?, now: Long, clock24: Boolean) {
    val s = I18n.s
    val hm = SimpleDateFormat(if (clock24) "HH:mm" else "h:mm a", s.locale)
    @Composable
    fun EventRow(e: Event) {
        val live = !e.allDay && e.start <= now && e.end > now
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                when { e.allDay -> s.allDay; live -> s.liveNow; else -> hm.format(Date(e.start)) },
                color = if (live) Color.White else Color(0xFF633806), fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(if (live) Color(0xFFD85A30) else Amber)
                    .padding(horizontal = 6.dp, vertical = 1.dp),
            )
            Text(e.title, color = Brown, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    @Composable
    fun Header(title: String, count: Int) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Brown, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (count > 0) Text(s.events(count), color = Color(0xFF993C1D), fontSize = 12.sp)
        }
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Cream).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (agenda == null) {
            Header(s.tomorrow, 0)
            Text(s.calendarNotLinked, color = Brown, fontSize = 13.sp)
            return@Column
        }
        // En fazla 4 satır: bugünden en çok 2, kalanı yarın.
        val today = agenda.today.take(2)
        if (today.isNotEmpty()) {
            Header(if (TimeSlots.slotOfHour(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) >= 2) s.tonight else s.today, agenda.today.size)
            today.forEach { EventRow(it) }
            Spacer(Modifier.height(2.dp))
        }
        Header(s.tomorrow, agenda.tomorrow.size)
        if (agenda.tomorrow.isEmpty()) Text(s.tomorrowFree, color = Brown, fontSize = 14.sp)
        else agenda.tomorrow.take(4 - today.size).forEach { EventRow(it) }
    }
}

@Composable
private fun PanoCard(modifier: Modifier, msg: PanoMessage?, url: String?, now: Long) {
    Row(
        modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF2A3F57)).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(I18n.s.pano, color = Color(0xFFB5D4F4), fontSize = 13.sp)
            if (msg != null) {
                val pop = remember(msg.at) { Animatable(0f) }
                LaunchedEffect(msg.at) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow)) }
                Spacer(Modifier.weight(0.3f))
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                        .graphicsLayer {
                            translationY = (1 - pop.value) * -60f
                            rotationZ = -7f + 5f * pop.value
                            alpha = pop.value.coerceIn(0f, 1f)
                        }
                        .background(Color(0xFFFFF3A8), RoundedCornerShape(4.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                ) {
                    Text(msg.text, color = Brown, fontFamily = Serif, fontSize = 18.sp, lineHeight = 23.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    Text(
                        listOfNotNull(msg.from, I18n.s.ago(now - msg.at)).joinToString(" · "),
                        color = Color(0xFF854F0B), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Spacer(Modifier.weight(0.7f))
            } else {
                Text(I18n.s.panoEmpty, color = Color(0xFFD3D1C7), fontSize = 13.sp)
            }
        }
        Column(
            Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val bmp = remember(url) { url?.let { PanoServer.qr(it, 220).asImageBitmap() } }
            if (bmp != null) {
                Image(bmp, "Pano QR", Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)))
                Text(I18n.s.panoWrite, color = Color(0xFFD3D1C7), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            } else {
                Text(I18n.s.noNetwork, color = Color(0xFFD3D1C7), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun AppRow(apps: List<TvApp>, favorite: String?, @Suppress("UNUSED_PARAMETER") lang: String, onFocus: (TvApp) -> Unit, onSettings: () -> Unit, onLaunch: (TvApp) -> Unit) {
    val fr = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val start = apps.indexOfFirst { it.pkg == favorite }.coerceAtLeast(0)
    var done by remember { mutableStateOf(false) }
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 20.dp, bottom = 8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(apps, key = { _, a -> a.pkg }) { i, a ->
            // Odaktaki kart biraz yukarı kalkar ve altına gölge düşer: üstünde olduğun belli olsun.
            var isFocused by remember { mutableStateOf(false) }
            val lift by animateDpAsState(if (isFocused) (-12).dp else 0.dp, spring(dampingRatio = 0.7f, stiffness = 400f), label = "lift")
            Surface(
                onClick = { onLaunch(a) },
                modifier = Modifier.width(100.dp).height(46.dp)
                    .offset(y = lift)
                    .shadow(if (isFocused) 14.dp else 0.dp, RoundedCornerShape(14.dp), clip = false)
                    .then(if (i == start) Modifier.focusRequester(fr) else Modifier)
                    .onFocusChanged { isFocused = it.isFocused; if (it.isFocused) onFocus(a) },
                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                colors = ClickableSurfaceDefaults.colors(
                    containerColor = a.brand.bg, focusedContainerColor = a.brand.bg,
                    contentColor = a.brand.fg, focusedContentColor = a.brand.fg,
                ),
                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.1f),
                border = ClickableSurfaceDefaults.border(
                    focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = RoundedCornerShape(14.dp)),
                ),
            ) {
                Box(Modifier.fillMaxSize().padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
                    Text(a.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        // Satırın sonunda Ayarlar: sıralama, gizleme, kartlar, dil, ekran koruyucu.
        item(key = "loca.settings") {
            var isFocused by remember { mutableStateOf(false) }
            val lift by animateDpAsState(if (isFocused) (-12).dp else 0.dp, spring(dampingRatio = 0.7f, stiffness = 400f), label = "lift")
            Surface(
                onClick = onSettings,
                modifier = Modifier.height(46.dp).offset(y = lift)
                    .onFocusChanged { isFocused = it.isFocused },
                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                colors = ClickableSurfaceDefaults.colors(
                    containerColor = Color.White.copy(alpha = 0.10f), focusedContainerColor = Cream,
                    contentColor = Color(0xFFE8E2D6), focusedContentColor = Brown,
                ),
                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.1f),
            ) {
                Text(
                    "⚙  " + I18n.s.settings, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp).align(Alignment.Center),
                )
            }
        }
    }
    LaunchedEffect(apps.size, start) {
        if (apps.isNotEmpty() && !done) {
            listState.scrollToItem(start)
            delay(120)
            runCatching { fr.requestFocus() }
            done = true
        }
    }
}
