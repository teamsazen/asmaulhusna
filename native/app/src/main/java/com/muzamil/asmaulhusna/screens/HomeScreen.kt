package com.muzamil.asmaulhusna.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzamil.asmaulhusna.Analytics
import com.muzamil.asmaulhusna.LocalNavigator
import com.muzamil.asmaulhusna.Route
import com.muzamil.asmaulhusna.StatusBarIcons
import com.muzamil.asmaulhusna.data.DivineName
import com.muzamil.asmaulhusna.data.Settings
import com.muzamil.asmaulhusna.data.matches
import com.muzamil.asmaulhusna.data.nameOfTheDay
import com.muzamil.asmaulhusna.data.names
import com.muzamil.asmaulhusna.data.normalizeForSearch
import com.muzamil.asmaulhusna.hero
import com.muzamil.asmaulhusna.ui.AppIcon
import com.muzamil.asmaulhusna.ui.AppMotion
import com.muzamil.asmaulhusna.ui.AppRadius
import com.muzamil.asmaulhusna.ui.CircleButton
import com.muzamil.asmaulhusna.ui.FitTxt
import com.muzamil.asmaulhusna.ui.GlassBar
import com.muzamil.asmaulhusna.ui.Glyph
import com.muzamil.asmaulhusna.ui.Reveal
import com.muzamil.asmaulhusna.ui.Tulips
import com.muzamil.asmaulhusna.ui.Txt
import com.muzamil.asmaulhusna.ui.arabicStyle
import com.muzamil.asmaulhusna.ui.palette
import com.muzamil.asmaulhusna.ui.pressable
import com.muzamil.asmaulhusna.ui.rowButton
import com.muzamil.asmaulhusna.ui.rs
import com.muzamil.asmaulhusna.ui.style
import com.muzamil.asmaulhusna.ui.urduStyle
import kotlinx.coroutines.launch

/** A reading list with a daily focus and thumb-accessible memorisation. */
@Composable
fun HomeScreen(
    // Starting state; only screenshot renders pass these.
    initialQuery: String = "",
    initialFavourites: Boolean = false,
) {
    val nav = LocalNavigator.current
    val p = palette
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var searching by rememberSaveable { mutableStateOf(initialQuery.isNotEmpty()) }
    var favouritesOnly by rememberSaveable { mutableStateOf(initialFavourites) }
    val listState = rememberLazyListState()
    // The glass bar takes over once the hero header has scrolled away.
    val raised by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    val favs = Settings.favourites
    val q = normalizeForSearch(query)
    val list = remember(favs, favouritesOnly, q) {
        names.filter { (!favouritesOnly || it.number in favs) && (q.isEmpty() || it.matches(q)) }
    }
    val today = remember { nameOfTheDay() }
    val side = 20.dp

    fun open(from: List<DivineName>, index: Int, prefix: String) {
        focus.clearFocus()
        Analytics.openName(from[index].number, prefix)
        nav.push(Route.Name(from, index, prefix))
    }
    fun startSearch() {
        searching = true
        scope.launch { listState.animateScrollToItem(0) }
    }
    fun endSearch() {
        searching = false
        query = ""
        focus.clearFocus()
        keyboard?.hide()
    }
    BackHandler(searching) { endSearch() }

    StatusBarIcons(lightIcons = p.dark)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), listState) {
                item("header") {
                    Header(
                        today = today,
                        searching = searching,
                        query = query,
                        onQuery = { query = it },
                        onSearch = { if (searching) endSearch() else startSearch() },
                        onSettings = { nav.push(Route.Settings) },
                        onOpenToday = { open(names, today.number - 1, "day") },
                    )
                }
                item("scope") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = side).selectableGroup()) {
                        for (fav in listOf(false, true)) {
                            val selected = favouritesOnly == fav
                            val label = when {
                                fav -> "Favourites  ${favs.size}"
                                q.isEmpty() -> "All 99"
                                else -> "Results  ${list.size}"
                            }
                            Column(
                                Modifier.weight(1f).selectable(selected, role = Role.Tab) { favouritesOnly = fav },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (fav) {
                                        AppIcon(Glyph.HeartFilled, p.gold, 16.dp)
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    FitTxt(label, style(16.sp, if (selected) p.accent else p.muted, FontWeight.Bold))
                                }
                                Box(Modifier.fillMaxWidth().height(2.dp).background(if (selected) p.accent else p.border))
                            }
                        }
                    }
                }
                if (list.isEmpty()) {
                    item("empty") { EmptyState(favouritesOnly && query.isEmpty()) }
                } else {
                    itemsIndexed(list, key = { _, name -> name.number }) { index, name ->
                        ReadingRow(name) { open(list, index, "all") }
                    }
                }
                if (!searching) item("verse") { Verse(Modifier.padding(start = side, end = side, top = 24.dp)) }
                item("end") {
                    Spacer(Modifier.height(24.dp))
                    if (searching) Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
            if (!searching) MemoriseRow { focus.clearFocus(); nav.push(Route.Memorise) }
        }

        GlassBar(
            raised = raised,
            title = "99 Names",
            hideUntilRaised = true,
            trailing = {
                CircleButton(Glyph.Search, "Search") { startSearch() }
                CircleButton(Glyph.Sliders, "Settings") { nav.push(Route.Settings) }
            },
        )
    }
}

/** Search replaces the daily reading while it is open. */
@Composable
private fun Header(
    today: DivineName,
    searching: Boolean,
    query: String,
    onQuery: (String) -> Unit,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onOpenToday: () -> Unit,
) {
    val p = palette
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.statusBarsPadding().padding(start = 20.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Txt("99 Names", style(24.sp, p.title, FontWeight.Bold, letterSpacing = (-.6).sp), maxLines = 1)
                Txt("Asmaul Husna", style(14.sp, p.teal), maxLines = 1)
            }
            CircleButton(if (searching) Glyph.Close else Glyph.Search, if (searching) "Close search" else "Search", onClick = onSearch)
            Spacer(Modifier.width(8.dp))
            CircleButton(Glyph.Sliders, "Settings", onClick = onSettings)
        }

        AnimatedVisibility(
            searching,
            enter = expandVertically(tween(AppMotion.FAST, easing = AppMotion.easeOut)) + fadeIn(tween(AppMotion.FAST)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
        ) {
            SearchField(query, onQuery, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp))
        }

        AnimatedVisibility(
            !searching,
            enter = expandVertically(tween(AppMotion.FAST, easing = AppMotion.easeOut)) + fadeIn(tween(AppMotion.FAST)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
        ) {
            TodayCard(today, onOpenToday)
        }
    }
}

@Composable
private fun TodayCard(today: DivineName, onOpen: () -> Unit) {
    val p = palette
    val large = LocalConfiguration.current.fontScale >= 1.3f
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(AppRadius.card)).background(p.surface)
            .pressable(onOpen, description = "Name of the day: ${today.transliteration}"),
        contentAlignment = Alignment.Center,
    ) {
        if (!large) Tulips(64.dp, 160.dp)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = if (large) 16.dp else 52.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FitTxt("NAME OF THE DAY", style(14.sp, p.teal, FontWeight.Bold, letterSpacing = 1.2.sp),
                    Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(12.dp))
                Txt("${today.number} / 99", style(14.sp, p.muted).copy(fontFeatureSettings = "tnum"))
            }
            FitTxt(today.arabic, arabicStyle(rs(52f) * Settings.arabicScale, p.accent), Modifier.hero("day-${today.number}"))
            FitTxt(today.transliteration, style(24.sp, p.title, FontWeight.Bold))
            Spacer(Modifier.height(4.dp))
            Txt(today.english, style(16.sp, p.muted, align = TextAlign.Center))
        }
    }
}

@Composable
private fun ReadingRow(name: DivineName, onOpen: () -> Unit) {
    val p = palette
    val stacked = LocalConfiguration.current.fontScale >= 1.3f
    val hasLabels = Settings.showEnglish || Settings.showUrdu || Settings.showTransliteration
    Column(Modifier.fillMaxWidth().rowButton(onOpen).padding(horizontal = 20.dp)) {
        Row(Modifier.heightIn(min = 80.dp).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(p.teal.copy(alpha = .09f)), contentAlignment = Alignment.Center) {
                Txt("${name.number}", style(14.sp, p.teal, FontWeight.Bold))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                if (stacked) ReadingArabic(name, Modifier.fillMaxWidth())
                if (Settings.showTransliteration) Txt(name.transliteration, style(16.sp, p.title, FontWeight.Bold))
                if (Settings.showEnglish) Txt(name.english, style(14.sp, p.muted))
                else if (Settings.showUrdu) Txt(name.urdu, urduStyle(rs(24f), p.muted))
            }
            if (Settings.isFavourite(name.number)) AppIcon(Glyph.HeartFilled, p.gold, 16.dp)
            if (!stacked) {
                Spacer(Modifier.width(8.dp))
                ReadingArabic(name, Modifier.weight(if (hasLabels) .8f else 3f))
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.border))
    }
}

@Composable
private fun ReadingArabic(name: DivineName, modifier: Modifier) {
    val p = palette
    FitTxt(name.arabic, arabicStyle(rs(32f) * Settings.arabicScale, p.accent, TextAlign.Right),
        modifier.hero("all-${name.number}"))
}

@Composable
private fun MemoriseRow(onOpen: () -> Unit) {
    val p = palette
    val learned = Settings.learned.size
    Row(
        Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(p.banner)
            .pressable(onOpen).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(Glyph.Book, p.bannerGold, 24.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            FitTxt("Memorise the 99", style(16.sp, p.onBanner, FontWeight.Bold))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(p.onBanner.copy(alpha = .22f))) {
                Box(Modifier.fillMaxWidth(learned / 99f).height(4.dp).background(p.bannerGold))
            }
        }
        Spacer(Modifier.width(16.dp))
        Txt("$learned/99", style(14.sp, p.onBanner, FontWeight.Bold).copy(fontFeatureSettings = "tnum"))
        Spacer(Modifier.width(8.dp))
        AppIcon(Glyph.ArrowRight, p.onBanner, 20.dp)
    }
}

/** Al-A'raf 7:180, set as a quiet closing quote. */
@Composable
private fun Verse(modifier: Modifier) {
    val p = palette
    Column(modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Txt("اور اللہ کے سب نام اچھے ہی اچھے ہیں، تو اسے انہی ناموں سے پکارو", urduStyle(rs(25f), p.body, lineHeight = 1.7f))
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(p.border))
            Txt("AL-A'RAF 7:180", style(11.5.sp, p.accent, FontWeight.Bold, letterSpacing = 1.4.sp), Modifier.padding(horizontal = 12.dp))
            Box(Modifier.weight(1f).height(1.dp).background(p.border))
        }
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit, modifier: Modifier) {
    val p = palette
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { focus.requestFocus(); keyboard?.show() }
    Row(
        modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(50)).background(p.title.copy(alpha = .1f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(16.dp))
        AppIcon(Glyph.Search, p.muted, 19.dp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Txt("Name, meaning or number", style(16.sp, p.muted), maxLines = 1)
            BasicTextField(
                value, onChange,
                textStyle = style(16.sp, p.title),
                singleLine = true,
                cursorBrush = SolidColor(p.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
        }
        AnimatedVisibility(value.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier.size(48.dp).clip(CircleShape)
                    .pressable({ onChange("") }, description = "Clear search"),
                contentAlignment = Alignment.Center,
            ) { AppIcon(Glyph.Close, p.title, 14.dp) }
        }
        if (value.isEmpty()) Spacer(Modifier.width(14.dp))
    }
}

@Composable
private fun EmptyState(favourites: Boolean) {
    val p = palette
    Reveal {
        Column(Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 32.dp, bottom = 64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(60.dp).clip(CircleShape).background(p.accentDeep), contentAlignment = Alignment.Center) {
                AppIcon(if (favourites) Glyph.Heart else Glyph.Search, p.accent, 26.dp)
            }
            Spacer(Modifier.height(14.dp))
            Txt(if (favourites) "No favourites yet" else "No matching names", style(17.sp, p.title, FontWeight.Bold, letterSpacing = (-.2).sp))
            Spacer(Modifier.height(6.dp))
            Txt(
                if (favourites) "Open a name and tap the heart to keep it here."
                else "Try a transliteration, an English meaning or a number.",
                style(14.sp, p.muted, lineHeight = 20.sp, align = TextAlign.Center),
            )
        }
    }
}
