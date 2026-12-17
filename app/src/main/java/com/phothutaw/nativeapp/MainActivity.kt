package com.phothutaw.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.geometry.Offset
import com.phothutaw.nativeapp.data.api.PhoThuTawApiProvider
import com.phothutaw.nativeapp.data.model.Api555Response
import com.phothutaw.nativeapp.data.model.Bet
import com.phothutaw.nativeapp.data.model.BetCalculator
import com.phothutaw.nativeapp.data.model.BetSide
import com.phothutaw.nativeapp.data.model.BetType
import com.phothutaw.nativeapp.data.model.BetStatus
import com.phothutaw.nativeapp.data.model.LoginRequest
import com.phothutaw.nativeapp.data.model.Match
import com.phothutaw.nativeapp.data.model.MeResponse
import com.phothutaw.nativeapp.data.model.PushRequest
import com.phothutaw.nativeapp.data.model.PushResponse
import com.phothutaw.nativeapp.data.store.TokenStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

// Top-level data class for selected bets
data class SelectedBet(
    val matchId: Long,
    val side: BetSide,
    val odds: Double,
    val price: Int,
    val match: Match
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = androidx.compose.material3.lightColorScheme(
                    primary = Color(0xFFE11D2E)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    App()
                }
            }
        }
    }
}

@Composable
fun App() {
    var screen by remember { mutableStateOf<Screen>(Screen.Login) }
    // Android system Back must NOT exit the app from inner screens.
    // Login -> exit allowed (default). Any other screen -> go Home.
    androidx.activity.compose.BackHandler(enabled = screen != Screen.Login) {
        screen = Screen.Home
    }
    var token by remember { mutableStateOf<String?>(null) }
    var detailMatch by remember { mutableStateOf<Match?>(null) }
    var teamLang by remember { mutableStateOf("my") }
    var remoteConfig by remember { mutableStateOf<com.phothutaw.nativeapp.data.model.RemoteConfig?>(null) }
    var isDarkMode by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            val cfg = withContext(Dispatchers.IO) {
                PhoThuTawApiProvider.getApi().getConfig()
            }
            remoteConfig = cfg
        } catch (e: Exception) {
            // offline / server cold: keep built-in defaults
        }
    }

    androidx.compose.material3.MaterialTheme(
        colorScheme = if (isDarkMode) androidx.compose.material3.darkColorScheme(
            primary = Color(0xFFF04438),
            background = Color(0xFF111827),
            surface = Color(0xFF1F2937),
            onBackground = Color(0xFFF9FAFB),
            onSurface = Color(0xFFF9FAFB)
        ) else androidx.compose.material3.lightColorScheme(
            primary = Color(0xFFE11D2E)
        )
    ) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bagan_bg),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        if (isDarkMode) listOf(
                            Color(0xFF111827).copy(alpha = 0.90f),
                            Color(0xFF111827).copy(alpha = 0.94f)
                        ) else listOf(
                            Color(0xFFFFF7ED).copy(alpha = 0.82f),
                            Color(0xFFFFF3E0).copy(alpha = 0.86f),
                            Color(0xFFF2F3F7).copy(alpha = 0.92f)
                        )
                    )
                )
        )
    when (screen) {
        Screen.Login -> LoginScreen(onLoginSuccess = { t ->
            token = t
            screen = Screen.Home
        })
        Screen.Home -> HomeScreen(token = token ?: "", teamLang = teamLang, isDarkMode = isDarkMode, onToggleDark = { isDarkMode = !isDarkMode }, marqueeText = remoteConfig?.marquee, onLogout = {
            token = null
            screen = Screen.Login
        }, onNavigate = { screen = it }, onOpenDetail = { m ->
            detailMatch = m
            screen = Screen.Detail
        })
        Screen.History -> HistoryScreen(onBack = { screen = Screen.Home }, token = token ?: "", isDarkMode = isDarkMode)
        Screen.Wallet -> WalletScreen(onBack = { screen = Screen.Home }, token = token ?: "", isDarkMode = isDarkMode)
        Screen.Results -> ResultsScreen(onBack = { screen = Screen.Home }, isDarkMode = isDarkMode)
        Screen.Rules -> RulesScreen(onBack = { screen = Screen.Home }, isDarkMode = isDarkMode)
        Screen.Detail -> {
            val dm = detailMatch
            if (dm != null) {
                DetailScreen(match = dm, teamLang = teamLang, isDarkMode = isDarkMode, onBack = { screen = Screen.Home })
            } else {
                screen = Screen.Home
            }
        }
        Screen.Odds -> OddsScreen(onBack = { screen = Screen.Home }, isDarkMode = isDarkMode)
        Screen.ChangePw -> ChangePwScreen(token = token ?: "", isDarkMode = isDarkMode, onBack = { screen = Screen.Home })
        Screen.Lang -> LangScreen(currentLang = teamLang, onSelect = { teamLang = it }, isDarkMode = isDarkMode, onBack = { screen = Screen.Home })
    }

    }
    }
}


fun darkBg(d: Boolean): Color = if (d) Color(0xFF111827) else Color.White
fun darkCard(d: Boolean): Color = if (d) Color(0xFF1F2937) else Color.White
fun darkText(d: Boolean): Color = if (d) Color(0xFFF9FAFB) else Color(0xFF101828)
fun darkSub(d: Boolean): Color = if (d) Color(0xFFD1D5DB) else Color(0xFF667085)
fun darkBorder(d: Boolean): Color = if (d) Color(0xFF374151) else Color(0xFFEAECF0)

enum class Screen { Login, Home, History, Wallet, Results, Rules, Detail, Odds, ChangePw, Lang }

enum class ViewMode { Menu, Matches }

val TOP_LEAGUES = listOf(
    "Premier League", "La Liga", "Serie A", "Bundesliga", "Ligue 1",
    "Champions League", "Europa League", "USA Major League Soccer",
    "Argentine Division 1", "Liga Portugal 1", "Switzerland Super League",
    "German Bundesliga 2", "Italy Serie A"
)

// ==================== Top Bar (web .top + .toprow) ====================


@Composable
fun MenuTile(icon: String, title: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .height(132.dp)
            .background(Color.White.copy(alpha = 0.88f), RoundedCornerShape(16.dp))
            .border(1.5.dp, Color(0xFFFEE4E2), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(icon, fontSize = 24.sp)
        Spacer(Modifier.height(6.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color(0xFF101828), textAlign = TextAlign.Center, maxLines = 2)
        if (sub.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(sub, fontSize = 11.sp, color = Color(0xFF667085), textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

@Composable
fun TopBar(onMenu: () -> Unit, isDark: Boolean = false, onToggleTheme: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFFE11D2E), Color(0xFFC8102E))))
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(13.dp))
                .clickable { onMenu() },
            contentAlignment = Alignment.Center
        ) {
            Text("☰", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Image(
            painter = painterResource(id = R.drawable.pho_logo),
            contentDescription = "Pho Thu Taw",
            modifier = Modifier.size(48.dp).clip(CircleShape)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text("Pho Thu Taw", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text("စိတ်ချရွှင်ပျော် ဖိုးသူတော်", color = Color(0xFFFFE1E4), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
        if (onToggleTheme != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.20f), RoundedCornerShape(999.dp))
                    .clickable { onToggleTheme() },
                contentAlignment = Alignment.Center
            ) {
                Text(if (isDark) "☀️" else "🌙", fontSize = 18.sp)
            }
        }
    }
}

// ==================== Marquee Bar (web .marqueeBar + .marqueeTrack) ====================

@Composable
fun MarqueeBar(text: String? = null) {
    val defaultMarqueeText = "ဖိုးသူတော်ကို အားပေးကြတဲ့ ချစ်ညီကိုယ်တစ်ဦးချင်းစီကို ကျေးဇူးအများကြီး တင်ပါတယ်။ မကြာခင်မှာ ဖိုးသူတော် ဆော့ဝဲမှာ ပိုကောင်းတဲ့ ပရိုမိုးရှင်းအစီအစဉ်တွေနဲ့ ဘောနပ်အစီအစဉ်တွေ များစွာ ပြုလုပ်ဖို့ အစီအစဉ်ရှိပါကြောင်း သတင်းကောင်းပါးအပ်ပါသည်။        "
    val marqueeText = text?.takeIf { it.isNotBlank() } ?: defaultMarqueeText
    var offsetPx by remember { mutableStateOf(0f) }
    var trackWidthPx by remember { mutableStateOf(0f) }
    var viewportWidthPx by remember { mutableStateOf(0f) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(16)
            // Web: track starts pushed by 100% (padding-left:100%), translates 0 -> -100% of TRACK width in 22s.
            // Track width here = container width + one full text copy. Loop period = that full track width,
            // so the ENTIRE text enters from the right, crosses, and exits left before repeating.
            val period = viewportWidthPx + trackWidthPx
            if (period > 10f) {
                var pos = offsetPx + 2.2f
                if (pos >= period) pos -= period
                offsetPx = pos
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFFE11D2E), Color(0xFFC8102E))), RoundedCornerShape(12.dp))
            .border(width = 1.5.dp, color = Color(0xFFFECDC2), shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .onSizeChanged { viewportWidthPx = it.width.toFloat() }
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(
            marqueeText,
            color = Color(0xFFFFF7ED), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            softWrap = false,
            onTextLayout = { layout ->
                val w = layout.size.width.toFloat()
                if (w > 0f) trackWidthPx = w
            },
            modifier = Modifier.offset(x = ((viewportWidthPx - offsetPx) / density.density).dp).wrapContentWidth(unbounded = true)
        )
    }
}

// ==================== Home Screen ====================

@Composable
fun HomeScreen(token: String, teamLang: String = "my", isDarkMode: Boolean = false, onToggleDark: () -> Unit = {}, marqueeText: String? = null, onLogout: () -> Unit, onNavigate: (Screen) -> Unit, onOpenDetail: (Match) -> Unit = {}) {
    var matches by remember { mutableStateOf<List<Match>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var balance by remember { mutableStateOf(0L) }
    var viewMode by remember { mutableStateOf<ViewMode>(ViewMode.Menu) }
    var drawerOpen by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Mix, 1 = Single
    var leagueFilter by remember { mutableStateOf("") }
    val selectedBets = remember { mutableStateListOf<SelectedBet>() }
    // Android Back: close drawer first, then Matches -> Menu. Never exit app from inner views.
    BackHandler(enabled = drawerOpen) { drawerOpen = false }
    BackHandler(enabled = !drawerOpen && viewMode == ViewMode.Matches) {
        viewMode = ViewMode.Menu
        selectedBets.clear()
    }
    var stake by remember { mutableStateOf(0L) }
    var showConfirm by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Fetch matches on first load
    LaunchedEffect(Unit) {
        isLoading = true
        error = null
        scope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    PhoThuTawApiProvider.getApi().getMatches()
                }
                val rawMatches = response.all?.matches ?: emptyList()
                val allMatches = rawMatches.map { it.toMatch() }
                if (allMatches.isNotEmpty()) {
                    matches = allMatches
                } else {
                    val jsonText = context.assets.open("demo_matches.json").bufferedReader().use { it.readText() }
                    val demoResponse = Json.decodeFromString<Api555Response>(jsonText)
                    matches = (demoResponse.all?.matches ?: emptyList()).map { it.toMatch() }
                }
            } catch (e: Exception) {
                error = "Network error: " + e.message
                try {
                    val jsonText = context.assets.open("demo_matches.json").bufferedReader().use { it.readText() }
                    val demoResponse = Json.decodeFromString<Api555Response>(jsonText)
                    matches = (demoResponse.all?.matches ?: emptyList()).map { it.toMatch() }
                } catch (e2: Exception) {
                    error = "Failed to load data"
                }
            } finally {
                isLoading = false
            }
        }
    }

    // Fetch balance from /api/me if token available
    LaunchedEffect(token) {
        if (token.isNotBlank()) {
            scope.launch {
                try {
                    val me: MeResponse = withContext(Dispatchers.IO) {
                        PhoThuTawApiProvider.getApi().me("Bearer $token")
                    }
                    if (me.ok && me.credit != null) {
                        balance = me.credit!!
                    }
                } catch (e: Exception) {
                    // ignore, keep balance 0
                }
            }
        }
    }

    val potentialPayout: Long = if (selectedBets.isEmpty() || stake == 0L) {
        0L
    } else {
        val decimalOdds = selectedBets.map { BetCalculator.hkToDec(it.price) }
        if (selectedTab == 0) {
            BetCalculator.calculateMixPayout(stake, decimalOdds)
        } else {
            val first = selectedBets.first()
            BetCalculator.calculateSinglePayout(stake, BetCalculator.hkToDec(first.price), first.match.big)
        }
    }

    val leagueOptions = remember(matches) {
        val present = matches.map { it.league }.distinct()
        val ordered = TOP_LEAGUES.filter { it in present } + present.filter { it !in TOP_LEAGUES }.sorted()
        listOf("") + ordered
    }

    val filteredMatches = if (leagueFilter.isEmpty()) matches else matches.filter { it.league == leagueFilter }
    val sortedMatches = filteredMatches.sortedWith(
        compareBy(
            { if (it.big) 0 else 1 },
            { it.startTime }
        )
    )
    val bigMatches = sortedMatches.filter { it.big }
    val smallMatches = sortedMatches.filter { !it.big }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background layer
        Box(modifier = Modifier.fillMaxSize().background(
            if (isDarkMode) Color(0xFF111827)
            else if (viewMode == ViewMode.Menu) Color(0xFFFBEED3)
            else Color(0xFFF2F3F7)
        )) {
            if (viewMode == ViewMode.Menu) {
                Image(
                    painter = painterResource(id = R.drawable.bagan_bg),
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(
                    if (isDarkMode) listOf(Color(0xFF111827).copy(alpha = 0.88f), Color(0xFF1F2937).copy(alpha = 0.90f))
                    else listOf(Color(0xFFFFF1D6).copy(alpha = 0.72f), Color(0xFFFEF3C7).copy(alpha = 0.78f), Color(0xFFF2F3F7))
                )))
            }
        }

        // Main content area (scrollable) + Bet slip fixed at bottom
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopBar(onMenu = { drawerOpen = true }, isDark = isDarkMode, onToggleTheme = onToggleTheme)
            MarqueeBar(text = marqueeText)

            // Balance card (web .card.balance)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .background(
                        Brush.verticalGradient(listOf(
                            Color.White.copy(alpha = 0.88f),
                            Color(0xFFFFF7F7).copy(alpha = 0.84f)
                        )),
                        RoundedCornerShape(20.dp)
                    )
                    .border(width = 1.5.dp, color = Color(0xFFFEE4E2), shape = RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    formatNumber(balance) + " Ks",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF101828)
                )
                Text("လက်ကျန်ငွေ", fontSize = 11.5.sp, color = Color(0xFF667085), fontWeight = FontWeight.Medium)
            }

            when (viewMode) {
                ViewMode.Menu -> {
                    // MenuGrid (web .menuGrid 2-col tiles)
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MenuTile("⚽️", "မောင်း", "ပွဲများစွာ ပေါင်းလောင်းရန်", Modifier.weight(1f)) {
                                selectedTab = 0; selectedBets.clear(); viewMode = ViewMode.Matches
                            }
                            MenuTile("🏆", "ဘော်ဒီ/ဂိုးပေါင်း", "တစ်ပွဲချင်း လောင်းရန်", Modifier.weight(1f)) {
                                selectedTab = 1; selectedBets.clear(); viewMode = ViewMode.Matches
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MenuTile("🕐", "လောင်းထားသောပွဲစဉ်များ", "", Modifier.weight(1f)) { onNavigate(Screen.History) }
                            MenuTile("📅", "ပွဲစဉ်ဟောင်းများ / ရလဒ်များ", "", Modifier.weight(1f)) { onNavigate(Screen.Results) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MenuTile("💰", "ငွေစာရင်း", "", Modifier.weight(1f)) { onNavigate(Screen.Wallet) }
                            MenuTile("📜", "စည်းကမ်းသတ်မှတ်ချက်များ", "", Modifier.weight(1f)) { onNavigate(Screen.Rules) }
                        }
                    }
                }
                ViewMode.Matches -> MatchesView(
                    matches = sortedMatches,
                    bigMatches = bigMatches,
                    smallMatches = smallMatches,
                    selectedTab = selectedTab,
                    leagueFilter = leagueFilter,
                    leagueOptions = leagueOptions,
                    onLeagueFilterChange = { leagueFilter = it },
                    onTabChange = { selectedTab = it; selectedBets.clear() },
                    onBack = { viewMode = ViewMode.Menu; selectedBets.clear() },
                    onRefresh = {
                        isLoading = true
                        scope.launch {
                            try {
                                val response = withContext(Dispatchers.IO) {
                                    PhoThuTawApiProvider.getApi().getMatches()
                                }
                                val rawMatches = response.all?.matches ?: emptyList()
                                val allMatches = rawMatches.map { it.toMatch() }
                                if (allMatches.isNotEmpty()) {
                                    matches = allMatches
                                }
                                toastMessage = "ဆာဗာအပ်ဒိတ်လုပ်ပြီးပါပြီ"
                            } catch (e: Exception) {
                                toastMessage = "Refresh failed"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    selectedBets = selectedBets,
                    onToggle = { side, odds, price, match ->
                        if (selectedTab == 0) { // Mix: allow multiple bets per match (different sides)
                            val existingIndex = selectedBets.indexOfFirst { it.matchId == match.id && it.side == side }
                            if (existingIndex >= 0) selectedBets.removeAt(existingIndex)
                            else selectedBets.add(SelectedBet(match.id, side, odds, price, match))
                        } else { // Single: only ONE bet per match
                            val existingIndices = selectedBets.indices.filter { i -> selectedBets[i].matchId == match.id }.toList()
                            for (i in existingIndices.reversed()) selectedBets.removeAt(i)
                            selectedBets.add(SelectedBet(match.id, side, odds, price, match))
                        }
                    },
                    isLoading = isLoading,
                    onOpenDetail = onOpenDetail,
                    teamLang = teamLang,
                    isDarkMode = isDarkMode,
                    onToggleDark = onToggleDark
                )
                        isLoading = true
                        scope.launch {
                            try {
                                val response = withContext(Dispatchers.IO) {
                                    PhoThuTawApiProvider.getApi().getMatches()
                                }
                                val rawMatches = response.all?.matches ?: emptyList()
                                val allMatches = rawMatches.map { it.toMatch() }
                                if (allMatches.isNotEmpty()) {
                                    matches = allMatches
                                }
                                toastMessage = "ဆာဗာအပ်ဒိတ်လုပ်ပြီးပါပြီ"
                            } catch (e: Exception) {
                                toastMessage = "Refresh failed"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    selectedBets = selectedBets,
                    onToggle = { side, odds, price, match ->
                        if (selectedTab == 0) { // Mix: allow multiple bets per match (different sides)
                            val existingIndex = selectedBets.indexOfFirst { it.matchId == match.id && it.side == side }
                            if (existingIndex >= 0) selectedBets.removeAt(existingIndex)
                            else selectedBets.add(SelectedBet(match.id, side, odds, price, match))
                        } else { // Single: only ONE bet per match
                            val existingIndices = selectedBets.indices.filter { i -> selectedBets[i].matchId == match.id }.toList()
                            for (i in existingIndices.reversed()) selectedBets.removeAt(i)
                            selectedBets.add(SelectedBet(match.id, side, odds, price, match))
                        }
                    },
                    isLoading = isLoading,
                    onOpenDetail = onOpenDetail,
                    teamLang = teamLang
                )
            }
        }

        // Bet Slip Bar - Fixed at bottom like web version (position:fixed)
        // Rendered as overlay at bottom using Box with alignment
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            if (viewMode == ViewMode.Matches) {
                BetSlipBar(
                    selectedCount = selectedBets.size,
                    selectedTab = selectedTab,
                    stake = stake,
                    onStakeChange = { stake = it },
                    potentialPayout = potentialPayout,
                    onClear = { selectedBets.clear() },
                    onPlaceBet = {
                        if (selectedTab == 0) {
                            if (selectedBets.size < 2) {
                                toastMessage = "မောင်း အနည်းဆုံး ၂ ပွဲ ရွေးပါ — နောက်ထပ် " + (2 - selectedBets.size) + " ပွဲ ရွေးပါ"
                            } else if (selectedBets.size > 11) {
                                toastMessage = "အများဆုံး ၁၁ ပွဲသာ ရွေးလို့ရပါသည်"
                            } else if (stake < 500) {
                                toastMessage = "လောင်းငွေ အနည်းဆုံး 500 Ks ထည့်ပါ"
                            } else if (balance < stake) {
                                toastMessage = "လက်ကျန်ငွေ မလောက်ပါ (" + formatNumber(balance) + " Ks ပဲ ရှိသည်)"
                            } else {
                                showConfirm = true
                            }
                        } else {
                            if (selectedBets.isEmpty()) {
                                toastMessage = "ပွဲတစ်ခုကို အရင်ရွေးပါ — ဘော်ဒီ (သို့မဟုတ်) Over/Under ကို နှိပ်ပါ"
                            } else if (stake < 1000) {
                                toastMessage = "လောင်းငွေ အနည်းဆုံး 1000 Ks ထည့်ပါ"
                            } else if (stake > 500000) {
                                toastMessage = "အများဆုံး ၅၀၀,၀၀၀ Ks သာ လောင်းနိုင်ပါသည်"
                            } else if (balance < stake) {
                                toastMessage = "လက်ကျန်ငွေ မလောက်ပါ (" + formatNumber(balance) + " Ks ပဲ ရှိသည်)"
                            } else {
                                showConfirm = true
                            }
                        }
                    },
                    onHistoryClick = { onNavigate(Screen.History) },
                    onWalletClick = { onNavigate(Screen.Wallet) },
                    showConfirm = showConfirm,
                    onConfirmYes = {
                        showConfirm = false
                        scope.launch {
                            val success = try {
                                if (token.isNotBlank()) {
                                    val betsToPush = selectedBets.map { sb ->
                                        Bet(
                                            id = System.currentTimeMillis() + sb.matchId,
                                            matchId = sb.matchId,
                                            league = sb.match.league,
                                            home = sb.match.home,
                                            away = sb.match.away,
                                            side = sb.side,
                                            odds = sb.odds,
                                            price = sb.price,
                                            stake = stake,
                                            betType = if (selectedTab == 0) BetType.MIX else BetType.SINGLE,
                                            timestamp = System.currentTimeMillis(),
                                            status = BetStatus.PENDING
                                        )
                                    }
                                    val walletEntry = com.phothutaw.nativeapp.data.model.WalletEntry(
                                        id = System.currentTimeMillis(),
                                        user = "user1",
                                        by = "system",
                                        amount = -stake,
                                        type = "debit",
                                        note = "Bet placed",
                                        date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
                                    )
                                    val pushReq = PushRequest(
                                        credit = balance - stake,
                                        bets = betsToPush,
                                        wallet = listOf(walletEntry)
                                    )
                                    val pushResp = withContext(Dispatchers.IO) {
                                        PhoThuTawApiProvider.getApi().push("Bearer $token", pushReq)
                                    }
                                    if (pushResp.ok) {
                                        balance = pushResp.credit ?: balance - stake
                                        true
                                    } else false
                                } else {
                                    // Offline demo mode - just succeed
                                    true
                                }
                            } catch (e: Exception) {
                                false
                            }
                            if (success) {
                                selectedBets.clear()
                                stake = 0
                                toastMessage = "လောင်းခြင်း အောင်မြင်ပါသည်။"
                            } else {
                                toastMessage = "လောင်းခြင်း မအောင်မြင်ပါ။ ထပ်ကြိုးစားပါ။"
                            }
                        }
                    },
                    onConfirmNo = { showConfirm = false }
                )
            }
        }

        // Toast message
        toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .background(Color(0xFF101828).copy(alpha = 0.9f), RoundedCornerShape(12.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(msg, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }

        // Drawer overlay
        if (drawerOpen) {
            DrawerPanel(
                username = try { TokenStore.get().getSavedUsername() ?: "" } catch (e: Exception) { "" },
                onDismiss = { drawerOpen = false },
                onRules = { drawerOpen = false; onNavigate(Screen.Rules) },
                onChangePw = { drawerOpen = false; onNavigate(Screen.ChangePw) },
                onHome = { drawerOpen = false; viewMode = ViewMode.Menu },
                onOdds = { drawerOpen = false; onNavigate(Screen.Odds) },
                onLang = { drawerOpen = false; onNavigate(Screen.Lang) },
                onWallet = { drawerOpen = false; onNavigate(Screen.Wallet) },
                onHistory = { drawerOpen = false; onNavigate(Screen.History) },
                onLogout = { drawerOpen = false; onLogout() }
            )
        }
    }
}
// ==================== Matches View (separate Mix/Single like web) ====================

@Composable
fun MatchesView(
    matches: List<Match>,
    bigMatches: List<Match>,
    smallMatches: List<Match>,
    selectedTab: Int,
    leagueFilter: String,
    leagueOptions: List<String>,
    onLeagueFilterChange: (String) -> Unit,
    onTabChange: (Int) -> Unit,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    selectedBets: androidx.compose.runtime.snapshots.SnapshotStateList<SelectedBet>,
    onToggle: (BetSide, Double, Int, Match) -> Unit,
    isLoading: Boolean,
    onOpenDetail: (Match) -> Unit = {},
    teamLang: String = "my",
    isDarkMode: Boolean = false,
    onToggleDark: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 120.dp)
    ) {
        // Header row: back + title + refresh (web .row + btn2)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (selectedTab == 0) "မောင်း" else "ဘော်ဒီ/ဂိုးပေါင်း",
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF101828),
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .clickable { onRefresh() }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text("↻ Refresh", color = Color(0xFFE11D2E), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        // League select box (web <select> full-width look) + chips below
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .background(Color.White, RoundedCornerShape(14.dp))
                .border(width = 1.dp, color = Color(0xFFE4E7EC), shape = RoundedCornerShape(14.dp))
                .clickable { onLeagueFilterChange("") }
                .padding(horizontal = 13.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (leagueFilter.isEmpty()) "လိဂ်အားလုံး" else leagueFilter,
                    fontSize = 15.sp,
                    color = Color(0xFF101828)
                )
                Text("⌄", fontSize = 16.sp, color = Color(0xFF667085))
            }
        }
        // League filter - horizontal scroll chips (web select -> chips)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .horizontalScroll(scrollState)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                leagueOptions.forEach { opt ->
                    val label = if (opt.isEmpty()) "လိဂ်အားလုံး" else opt
                    Box(
                        modifier = Modifier
                            .background(
                                if (leagueFilter == opt) Color(0xFF101828) else Color.White,
                                RoundedCornerShape(999.dp)
                            )
                            .clickable { onLeagueFilterChange(opt) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (leagueFilter == opt) Color(0xFFFDB022) else Color(0xFFE11D2E),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        } else if (matches.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("ပွဲစဉ်များ မရှိသေးပါ", color = Color(0xFF667085), fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (bigMatches.isNotEmpty() && smallMatches.isNotEmpty()) {
                    item {
                        BigSectionHead("🏆 ပွဲကြီး (" + bigMatches.size + " ပွဲ)")
                    }
                    items(bigMatches) { match ->
                        if (selectedTab == 0) {
                            MixMatchCard(
                                match = match,
                                selectedBets = selectedBets,
                                onToggle = onToggle,
                                onOpenDetail = onOpenDetail,
                                teamLang = teamLang
                            )
                        } else {
                            SingleMatchCard(
                                match = match,
                                selectedBets = selectedBets,
                                onToggle = onToggle,
                                onOpenDetail = onOpenDetail,
                                teamLang = teamLang
                            )
                        }
                    }
                    item { BigSectionHead("ပွဲသေး (" + smallMatches.size + " ပွဲ)") }
                    items(smallMatches) { match ->
                        if (selectedTab == 0) {
                            MixMatchCard(
                                match = match,
                                selectedBets = selectedBets,
                                onToggle = onToggle,
                                onOpenDetail = onOpenDetail,
                                teamLang = teamLang
                            )
                        } else {
                            SingleMatchCard(
                                match = match,
                                selectedBets = selectedBets,
                                onToggle = onToggle,
                                onOpenDetail = onOpenDetail,
                                teamLang = teamLang
                            )
                        }
                    }
                } else {
                    items(matches) { match ->
                        if (selectedTab == 0) {
                            MixMatchCard(
                                match = match,
                                selectedBets = selectedBets,
                                onToggle = onToggle,
                                onOpenDetail = onOpenDetail,
                                teamLang = teamLang
                            )
                        } else {
                            SingleMatchCard(
                                match = match,
                                selectedBets = selectedBets,
                                onToggle = onToggle,
                                onOpenDetail = onOpenDetail,
                                teamLang = teamLang
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== Big Section Head (web .bigSectionHead) ====================

@Composable
fun BigSectionHead(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(3.dp)
                .background(Brush.linearGradient(listOf(Color(0xFFF79009), Color(0xFFFECDC2)), start = Offset.Zero, end = Offset.Infinite), RoundedCornerShape(99.dp))
        )
    }
}

// ==================== Mix Match Card (web .leagueHead + .mbox) ====================

@Composable
fun MixMatchCard(
    match: Match,
    selectedBets: androidx.compose.runtime.snapshots.SnapshotStateList<SelectedBet>,
    onToggle: (BetSide, Double, Int, Match) -> Unit,
    onOpenDetail: (Match) -> Unit = {},
    teamLang: String = "my"
) {
    val isSelected = { side: BetSide -> selectedBets.any { it.matchId == match.id && it.side == side } }
    val upBadge = lineBadge(match)
    val ouBadgeText = ouBadge(match)
    val isBig = match.big
    val boxBg = if (isBig) Color(0xFF101828) else Color(0xFF9AA0A6)
    val cellBg = if (isBig) Color(0xFF1D2939) else Color(0xFF7A828B)
    val timeBg = if (isBig) Color(0xFF1D2939) else Color(0xFF4B5563)
    val timeFg = if (isBig) Color(0xFFD0D5DD) else Color.White
    val dividerColor = Color.White.copy(alpha = 0.18f)

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        // leagueHead (OUTSIDE box, web .leagueHead)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFC7CCD1), RoundedCornerShape(6.dp))
                .clickable { onOpenDetail(match) }
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("★", color = Color(0xFF12B76A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(match.league, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (isBig) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFFDB022), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("ပွဲကြီး", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7A2E0E))
                }
            }
        }

        // mbox container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(boxBg, RoundedCornerShape(6.dp))
                .clip(RoundedCornerShape(6.dp))
        ) {
            // mtime strip
            Text(
                "ပွဲချိန် : " + formatMatchTime(match),
                color = timeFg,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(timeBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )

            // mgrid row: Home | Away
            Row(modifier = Modifier.fillMaxWidth()) {
                MixCell(
                    label = teamName(match, "home", teamLang),
                    modifier = Modifier.weight(1f),
                    badge = if (match.homeUpper) upBadge else "",
                    selected = isSelected(BetSide.HOME),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = true,
                    onClick = { onToggle(BetSide.HOME, match.odds, pickedPrice(match, BetSide.HOME), match) }
                )
                MixCell(
                    label = teamName(match, "away", teamLang),
                    modifier = Modifier.weight(1f),
                    badge = if (match.homeUpper) "" else upBadge,
                    selected = isSelected(BetSide.AWAY),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = false,
                    onClick = { onToggle(BetSide.AWAY, -match.odds, pickedPrice(match, BetSide.AWAY), match) }
                )
            }

            // mou row: Over | middle badge | Under
            Row(modifier = Modifier.fillMaxWidth()) {
                MixCell(
                    label = "Over",
                    modifier = Modifier.weight(1f),
                    badge = "",
                    selected = isSelected(BetSide.OVER),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = true,
                    onClick = { onToggle(BetSide.OVER, match.goalTotal, match.goalTotalPrice, match) }
                )
                // mouBadge (middle)
                Box(
                    modifier = Modifier
                        .background(cellBg)
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .width(52.dp)
                        .height(38.dp)
                        // Draw top and left divider manually
                        .drawBehind {
                            drawLine(dividerColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 1f)
                            drawLine(dividerColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = 1f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        ouBadgeText,
                        color = Color(0xFFFDE68A),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
                MixCell(
                    label = "Under",
                    modifier = Modifier.weight(1f),
                    badge = "",
                    selected = isSelected(BetSide.UNDER),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = false,
                    onClick = { onToggle(BetSide.UNDER, match.goalTotal, pickedPriceOU(match), match) }
                )
            }
        }
    }
}

@Composable
fun MixCell(
    label: String,
    badge: String,
    selected: Boolean,
    cellBg: Color,
    dividerColor: Color,
    isFirst: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(if (selected) Color(0xFFF79009) else cellBg)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .heightIn(min = 38.dp)
            .drawBehind {
                // Draw top divider
                drawLine(dividerColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 1f)
                // Draw left divider (except first cell)
                if (!isFirst) {
                    drawLine(dividerColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = 1f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                label,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            if (badge.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    badge,
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

// ==================== Single Match Card (web .sbox) ====================

@Composable
fun SingleMatchCard(
    match: Match,
    selectedBets: androidx.compose.runtime.snapshots.SnapshotStateList<SelectedBet>,
    onToggle: (BetSide, Double, Int, Match) -> Unit,
    onOpenDetail: (Match) -> Unit = {},
    teamLang: String = "my"
) {
    val isSelected = { side: BetSide -> selectedBets.any { it.matchId == match.id && it.side == side } }
    // For single mode, web uses _singlePrice/_singleOdds etc if available; we use base fields
    val effPrice = match.price
    val effOdds = match.odds
    val effGoalTotal = match.goalTotal
    val effGoalTotalPrice = match.goalTotalPrice
    val isBig = match.big
    val isEq = (effOdds == 0.0)
    val upBadge = if (isEq) "= " + fmtPrice(effPrice) else (if (effOdds > 0) fmtGoals(effOdds) + " " else "") + fmtPrice(effPrice)
    val ouBadgeText = fmtGoals(effGoalTotal) + " " + fmtPrice(effGoalTotalPrice)
    val boxBg = if (isBig) Color(0xFF101828) else Color(0xFF9AA0A6)
    val cellBg = if (isBig) Color(0xFF1D2939) else Color(0xFF7A828B)
    val timeBg = if (isBig) Color(0xFF1D2939) else Color(0xFF4B5563)
    val timeFg = if (isBig) Color(0xFFD0D5DD) else Color.White
    val dividerColor = Color.White.copy(alpha = 0.18f)

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        // sbox container (league strip INSIDE top)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(boxBg, RoundedCornerShape(6.dp))
                .clip(RoundedCornerShape(6.dp))
        ) {
            // sleagueStrip (INSIDE sbox, web .sleagueStrip)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFC7CCD1))
                    .clickable { onOpenDetail(match) }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("★", color = Color(0xFF12B76A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(match.league, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (isBig) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFDB022), RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("ပွဲကြီး", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7A2E0E))
                    }
                }
            }

            // stimeStrip
            Text(
                "ပွဲချိန် : " + formatMatchTime(match),
                color = timeFg,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(timeBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )

            // srow: Home | Away
            Row(modifier = Modifier.fillMaxWidth()) {
                SingleCell(
                    label = teamName(match, "home", teamLang),
                    modifier = Modifier.weight(1f),
                    badge = if (match.homeUpper) upBadge else "",
                    selected = isSelected(BetSide.HOME),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = true,
                    onClick = { onToggle(BetSide.HOME, effOdds, pickedPrice(match, BetSide.HOME), match) }
                )
                SingleCell(
                    label = teamName(match, "away", teamLang),
                    modifier = Modifier.weight(1f),
                    badge = if (match.homeUpper) "" else upBadge,
                    selected = isSelected(BetSide.AWAY),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = false,
                    onClick = { onToggle(BetSide.AWAY, -effOdds, pickedPrice(match, BetSide.AWAY), match) }
                )
            }

            // sou row: Over | middle badge | Under
            Row(modifier = Modifier.fillMaxWidth()) {
                SingleCell(
                    label = "Over",
                    modifier = Modifier.weight(1f),
                    badge = "",
                    selected = isSelected(BetSide.OVER),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = true,
                    onClick = { onToggle(BetSide.OVER, effGoalTotal, effGoalTotalPrice, match) }
                )
                // souBadge (middle)
                Box(
                    modifier = Modifier
                        .background(cellBg)
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .width(52.dp)
                        .height(38.dp)
                        .drawBehind {
                            drawLine(dividerColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 1f)
                            drawLine(dividerColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = 1f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        ouBadgeText,
                        color = Color(0xFFFDE68A),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
                SingleCell(
                    label = "Under",
                    modifier = Modifier.weight(1f),
                    badge = "",
                    selected = isSelected(BetSide.UNDER),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = false,
                    onClick = { onToggle(BetSide.UNDER, effGoalTotal, pickedPriceOU(match), match) }
                )
            }
        }
    }
}

@Composable
fun SingleCell(
    label: String,
    badge: String,
    selected: Boolean,
    cellBg: Color,
    dividerColor: Color,
    isFirst: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(if (selected) Color(0xFFF79009) else cellBg)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .heightIn(min = 38.dp)
            .drawBehind {
                drawLine(dividerColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 1f)
                if (!isFirst) {
                    drawLine(dividerColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = 1f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                label,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            if (badge.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    badge,
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

// ==================== Bet Slip Bar (web .bottomBar + .bottomInner + #slipSummary) ====================

@Composable
fun BetSlipBar(
    selectedCount: Int,
    selectedTab: Int,
    stake: Long,
    onStakeChange: (Long) -> Unit,
    potentialPayout: Long,
    onClear: () -> Unit,
    onPlaceBet: () -> Unit,
    onHistoryClick: () -> Unit,
    onWalletClick: () -> Unit,
    showConfirm: Boolean,
    onConfirmYes: () -> Unit,
    onConfirmNo: () -> Unit
) {
    val slipLabel = if (selectedTab == 0) "မောင်း: $selectedCount/2" else "ဘော်ဒီ/ဂိုးပေါင်း"
    val slipSummaryText = if (selectedTab == 0) {
        if (selectedCount == 0) "ပွဲများကို ရွေးပါ (အနည်းဆုံး ၂ ပွဲ)"
        else if (selectedCount < 2) "အကောက် 15% • အနည်းဆုံး ၂ ပွဲ လိုပါသည်"
        else "အကောက် 15%"
    } else {
        "တစ်ချက်သာလောင်းနိုင်သည်"
    }

    if (showConfirm) {
        // Confirm overlay (web .confirmBar)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(Color(0xFF101828).copy(alpha = 0.95f))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("လောင်းခြင်းမှန် ဆက်လုပ်မလား?", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onConfirmNo,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    ) { Text("မလုပ်တော့ပါ", fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = onConfirmYes,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE11D2E),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    ) { Text("ဟုတ်ကဲ့ လောင်းမည်", fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    } else {
        // Normal bottom bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF7F1D1D), Color(0xFF111827))))
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .padding(bottom = 10.dp) // safe area inset approximation
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // slipInfo + stake input + goBtn
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // slipInfo (min-width ~86dp)
                    Text(
                        slipLabel,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.width(86.dp).wrapContentWidth(Alignment.Start)
                    )
                    // Stake input
                    OutlinedTextField(
                        value = stake.toString(),
                        onValueChange = { v -> onStakeChange(v.toLongOrNull() ?: 0L) },
                        label = { Text("လောင်းငွေ", color = Color(0xFF667085), fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f, fill = true)
                            .background(Color.White, RoundedCornerShape(14.dp))
                            .padding(horizontal = 8.dp, vertical = 0.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            disabledContainerColor = Color.White,
                            unfocusedBorderColor = Color(0xFFFECDC2),
                            focusedBorderColor = Color(0xFFFECDC2),
                            disabledBorderColor = Color(0xFFFECDC2),
                            cursorColor = Color(0xFFE11D2E)
                        )
                    )
                    // Go button
                    Button(
                        onClick = onPlaceBet,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD92D20),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.padding(vertical = 4.dp).padding(horizontal = 20.dp)
                    ) {
                        Text("လောင်းမည်", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                // slipSummary
                Text(
                    slipSummaryText,
                    color = Color(0xFFFFE1E4),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().padding(start = 86.dp + 8.dp)
                )
            }
        }
    }
}


// ==================== Match Detail (web .detailCard) ====================

@Composable
fun DetailScreen(match: Match, teamLang: String = "my", isDarkMode: Boolean = false, onBack: () -> Unit) {
    var overlaySide by remember { mutableStateOf<BetSide?>(null) }
    Column(modifier = Modifier.fillMaxSize().background(darkBg(isDarkMode))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                match.league + if (match.big) " ပွဲကြီး" else "",
                fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode),
                modifier = Modifier.weight(1f), maxLines = 1
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(if (isDarkMode) Color(0xFF374151) else Color(0xFFEAECF0), RoundedCornerShape(12.dp))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Text("✕", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .background(if (match.big) Color(0xFF101828) else darkCard(isDarkMode), RoundedCornerShape(20.dp))
                .border(1.dp, if (match.big) Color(0xFF1D2939) else Color(0xFFEAECF0), RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            Text(
                formatMatchTime(match),
                color = if (match.big) Color(0xFFD0D5DD) else Color(0xFF667085),
                fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(teamName(match, "home", teamLang), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = if (match.big) Color.White else darkText(isDarkMode), textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (match.homeUpper) {
                        Spacer(Modifier.height(6.dp))
                        Box(modifier = Modifier.background(Color(0xFFECFDF3), RoundedCornerShape(999.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                            Text(lineBadge(match), color = Color(0xFF027A48), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Text("0 0", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = if (match.big) Color(0xFFFDB022) else Color(0xFF101828))
                Spacer(Modifier.width(4.dp))
                Text("Vs", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE11D2E))
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(teamName(match, "away", teamLang), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = if (match.big) Color.White else darkText(isDarkMode), textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (!match.homeUpper) {
                        Spacer(Modifier.height(6.dp))
                        Box(modifier = Modifier.background(Color(0xFFECFDF3), RoundedCornerShape(999.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                            Text(lineBadge(match), color = Color(0xFF027A48), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("ဘော်ဒီ (အသင်းရွေးရန်)", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (match.big) Color(0xFFFDB022) else Color(0xFF344054))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailPickButton(
                    title = teamName(match, "home", teamLang),
                    badgeText = if (match.homeUpper) lineBadge(match) else "",
                    selected = overlaySide == BetSide.HOME,
                    isBig = match.big,
                    modifier = Modifier.weight(1f),
                    onClick = { overlaySide = BetSide.HOME }
                )
                DetailPickButton(
                    title = teamName(match, "away", teamLang),
                    badgeText = if (match.homeUpper) "" else lineBadge(match),
                    selected = overlaySide == BetSide.AWAY,
                    isBig = match.big,
                    modifier = Modifier.weight(1f),
                    onClick = { overlaySide = BetSide.AWAY }
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("ဂိုးပေါ် / ဂိုးအောက်", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (match.big) Color(0xFFFDB022) else Color(0xFF344054))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailPickButton(
                    title = "Over",
                    badgeText = ouBadge(match),
                    selected = overlaySide == BetSide.OVER,
                    isBig = match.big,
                    modifier = Modifier.weight(1f),
                    onClick = { overlaySide = BetSide.OVER }
                )
                DetailPickButton(
                    title = "Under",
                    badgeText = ouBadge(match),
                    selected = overlaySide == BetSide.UNDER,
                    isBig = match.big,
                    modifier = Modifier.weight(1f),
                    onClick = { overlaySide = BetSide.UNDER }
                )
            }
            if (overlaySide != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "ရွေးထားသည်: " + sideLabel(overlaySide!!) + " — လောင်းရန် Home သို့ ပြန်သွားပြီး Slip ထဲ ထည့်ပါ",
                    color = Color(0xFF027A48), fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFFF04438), Color(0xFFD92D20))), RoundedCornerShape(18.dp))
                .clickable { onBack() }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Close", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun DetailPickButton(
    title: String,
    badgeText: String,
    selected: Boolean,
    isBig: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg: Color
    val fg: Color
    val bd: Color
    if (selected) {
        bg = Color(0xFFFEF3F2); fg = Color(0xFFB42318); bd = Color(0xFFE11D2E)
    } else if (isBig) {
        bg = Color(0xFF1D2939); fg = Color.White; bd = Color(0xFF334155)
    } else {
        bg = Color.White; fg = Color(0xFF101828); bd = Color(0xFFEAECF0)
    }
    Column(
        modifier = modifier
            .background(bg, RoundedCornerShape(16.dp))
            .border(2.dp, bd, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = fg, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (badgeText.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(badgeText, color = if (selected) Color(0xFFB42318) else Color(0xFF027A48), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

fun sideLabel(side: BetSide): String {
    return when (side) {
        BetSide.HOME -> "Home"
        BetSide.AWAY -> "Away"
        BetSide.OVER -> "Over"
        BetSide.UNDER -> "Under"
    }
}


@Composable
fun DrawerPanel(
    username: String,
    onDismiss: () -> Unit,
    onRules: () -> Unit,
    onChangePw: () -> Unit,
    onHome: () -> Unit,
    onOdds: () -> Unit,
    onLang: () -> Unit,
    onWallet: () -> Unit,
    onHistory: () -> Unit,
    onLogout: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xFF101828).copy(alpha = 0.45f)).clickable { onDismiss() }
        )
        Column(
            modifier = Modifier
                .width(300.dp)
                .fillMaxHeight()
                .background(Color.White)
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFFE11D2E), Color(0xFFB80F22))), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pho_logo),
                    contentDescription = "Pho Thu Taw",
                    modifier = Modifier.size(52.dp).clip(CircleShape)
                )
                Column {
                    Text(username.ifEmpty { "user1" }, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Username: " + username.ifEmpty { "user1" }, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            DrawerItem("📜", "စည်းကမ်းသတ်မှတ်ချက်များ", onRules)
            DrawerItem("🔒", "စကားဝှက် ပြောင်းရန်", onChangePw)
            DrawerItem("⚽", "ပင်မမီနူး", onHome)
            DrawerItem("🧮", "ကြေးကြည့်နည်း", onOdds)
            DrawerItemFlag(onLang)
            DrawerItem("💰", "ငွေစာရင်း", onWallet)
            DrawerItem("🧾", "လောင်းထားသောပွဲစဉ်များ", onHistory)
            Spacer(Modifier.weight(1f))
            DrawerItem("↪", "ထွက်ရန်", onLogout, danger = true)
            Text("Version (Demo)", fontSize = 12.sp, color = Color(0xFF667085), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp))
        }
    }
}

@Composable
fun DrawerItem(icon: String, label: String, onClick: () -> Unit, danger: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).background(Color(0xFFFFFBFB), RoundedCornerShape(14.dp)).border(1.dp, Color(0xFFFEE4E2), RoundedCornerShape(14.dp)).clickable { onClick() }.padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(icon, fontSize = 18.sp)
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (danger) Color(0xFFB42318) else Color(0xFF1D2939), modifier = Modifier.weight(1f))
        if (!danger) Text("›", fontSize = 16.sp, color = Color(0xFF98A2B3))
    }
}

@Composable
fun DrawerItemFlag(onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).background(Color(0xFFFFFBFB), RoundedCornerShape(14.dp)).border(1.dp, Color(0xFFFEE4E2), RoundedCornerShape(14.dp)).clickable { onClick() }.padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("🌐", fontSize = 18.sp)
        Text("ဘာသာစကားရွေးရန်", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D2939), modifier = Modifier.weight(1f))
        Text("🇲🇲 🇬🇧", fontSize = 14.sp)
        Text("›", fontSize = 16.sp, color = Color(0xFF98A2B3))
    }
}

@Composable
fun OddsScreen(onBack: () -> Unit, isDarkMode: Boolean = false) {
    var remoteOdds by remember { mutableStateOf<List<com.phothutaw.nativeapp.data.model.OddsSection>>(emptyList()) }
    LaunchedEffect(Unit) { try { val cfg = withContext(Dispatchers.IO) { PhoThuTawApiProvider.getApi().getConfig() }; val o = cfg.oddsGuide; if (!o.isNullOrEmpty()) remoteOdds = o } catch (e: Exception) { } }
    Column(modifier = Modifier.fillMaxSize().background(darkBg(isDarkMode))) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("ကြေးကြည့်နည်း", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
            TextButton(onClick = onBack) { Text("← နောက်သို့") }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).background(darkCard(isDarkMode), RoundedCornerShape(20.dp)).border(1.dp, Color(0xFFEAECF0), RoundedCornerShape(20.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (remoteOdds.isNotEmpty()) {
                remoteOdds.forEachIndexed { idx, sec ->
                    if (idx > 0) {
                        Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(Color(0xFF111827)))
                    }
                    Text(sec.h, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD92D20), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    sec.lines.forEach { line ->
                        if (line.isNotBlank()) {
                            Text(line, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            } else {
            Text("အပြည့်မောင်း တွက်နည်း", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD92D20), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("ဥပမာ-(၅)သင်းမောင်း  အပြည့်နိုင်င်  (ထိုးငွေ ၅၀၀၀)", fontSize = 15.sp, color = darkText(isDarkMode))
            Text("ဆတိုးမောင်းဖြစ်လို့အပြည့်နိုင်လျှင်(၂)နဲ့မြှောက်ပြီး အကောက်သာ နုတ်", fontSize = 15.sp, color = darkText(isDarkMode))
            Text("5000 x2x2x2x2x2 =160000", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
            Text("160000 - (15%) =136000", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
            Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(Color(0xFF111827)))
            Text("ပြားစွန်းနိုင်ရှုံး တွက်နည်း", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD92D20), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("ဥပမာ-(၅)သင်းမောင်း၊ ၃ သင်း အပြည့်နိုင် + ၁ သင်း ၈၀ နိုင် + ၁ သင်း ၃၀ ရှုံး  (ထိုးငွေ ၅၀၀၀)", fontSize = 15.sp, color = darkText(isDarkMode))
            Text("5000 x2x2x2 + 80% - 30% = 50400", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
            Text("50400 - (15%) = 42840", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
            }
        }
    }
}

@Composable
fun ChangePwScreen(token: String, isDarkMode: Boolean = false, onBack: () -> Unit) {
    var oldPw by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }
    var oldPwVisible by remember { mutableStateOf(false) }
    var newPwVisible by remember { mutableStateOf(false) }
    var confirmPwVisible by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isOk by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().background(darkBg(isDarkMode)).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("စကားဝှက် ပြောင်းရန်", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
            TextButton(onClick = onBack) { Text("← နောက်သို့") }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text("🔒", fontSize = 34.sp)
            Text("စကားဝှက်အဟောင်းကို ထည့်ပါ၊ ပြီးနောက် စကားဝှက်အသစ်ကို နှစ်ကြိမ် ထည့်ပါ။", fontSize = 13.sp, color = darkSub(isDarkMode), textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(12.dp))
        Text("စကားဝှက်အဟောင်း", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
        OutlinedTextField(value = oldPw, onValueChange = { oldPw = it }, placeholder = { Text("စကားဝှက်အဟောင်း ထည့်ပါ") }, visualTransformation = if (oldPwVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { oldPwVisible = !oldPwVisible }) {
                            Text(if (oldPwVisible) "◉" else "◎", fontSize = 18.sp)
                        }
                    }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Text("စကားဝှက်အသစ်", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
        OutlinedTextField(value = newPw, onValueChange = { newPw = it }, placeholder = { Text("စကားဝှက်အသစ် ထည့်ပါ") }, visualTransformation = if (newPwVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { newPwVisible = !newPwVisible }) {
                            Text(if (newPwVisible) "◉" else "◎", fontSize = 18.sp)
                        }
                    }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Text("စကားဝှက်အသစ် (ထပ်မံ)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
        OutlinedTextField(value = confirmPw, onValueChange = { confirmPw = it }, placeholder = { Text("စကားဝှက်အသစ် ထပ်မံ ထည့်ပါ") }, visualTransformation = if (confirmPwVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { confirmPwVisible = !confirmPwVisible }) {
                            Text(if (confirmPwVisible) "◉" else "◎", fontSize = 18.sp)
                        }
                    }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (msg != null) {
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().background(if (isOk) Color(0xFFECFDF3) else Color(0xFFFEF3F2), RoundedCornerShape(14.dp)).border(1.dp, if (isOk) Color(0xFFABEFC6) else Color(0xFFFECDCA), RoundedCornerShape(14.dp)).padding(12.dp)) {
                Text(msg!!, fontSize = 13.sp, color = if (isOk) Color(0xFF027A48) else Color(0xFFB42318))
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFFF04438), Color(0xFFD92D20))), RoundedCornerShape(18.dp)).clickable {
                when {
                    oldPw.isEmpty() -> { isOk = false; msg = "စကားဝှက်အဟောင်း မှားနေပါသည်" }
                    newPw.length < 8 -> { isOk = false; msg = "စကားဝှက်အသစ်သည် အနည်းဆုံး ၈ လုံး ရှိရမည်" }
                    newPw != confirmPw -> { isOk = false; msg = "စကားဝှက်နှစ်ခု မတူပါ" }
                    else -> {
                        try { TokenStore.init(context); TokenStore.get().saveCredentials("", "") } catch (e: Exception) { }
                        isOk = false
                        msg = "စကားဝှက် ပြောင်းပြီးပါပြီ (Server sync မပြုလုပ်သေးပါ — စမ်းသတ်ဗားရှင်း)"
                        oldPw = ""; newPw = ""; confirmPw = ""
                    }
                }
            }.padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("ပြောင်းမည်", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun LangScreen(currentLang: String = "my", onSelect: (String) -> Unit = {}, isDarkMode: Boolean = false, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(darkBg(isDarkMode)).padding(horizontal = 12.dp, vertical = 12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("ဘာသာစကားရွေးရန်", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
            TextButton(onClick = onBack) { Text("← နောက်သို့") }
        }
        Text("အသင်းနာမည် ဘာသာစကား", fontSize = 13.sp, color = darkSub(isDarkMode), modifier = Modifier.padding(horizontal = 2.dp, vertical = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().background(darkCard(isDarkMode), RoundedCornerShape(14.dp)).border(1.dp, Color(0xFFEAECF0), RoundedCornerShape(14.dp)).clickable { onSelect("my") }.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("🇲🇲", fontSize = 22.sp)
            Text("မြန်မာ အသင်းနာမည်", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D2939), modifier = Modifier.weight(1f))
            if (currentLang == "my") Text("✓", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE11D2E))
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().background(darkCard(isDarkMode), RoundedCornerShape(14.dp)).border(1.dp, Color(0xFFEAECF0), RoundedCornerShape(14.dp)).clickable { onSelect("en") }.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("🇬🇧", fontSize = 22.sp)
            Text("English အသင်းနာမည်", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D2939), modifier = Modifier.weight(1f))
            if (currentLang == "en") Text("✓", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE11D2E))
        }
        Spacer(Modifier.height(10.dp))
        Text("မှတ်ချက်: UI ဘာသာစကားသည် မြန်မာလိုသာ ဖော်ပြသည် (Web အတိုင်း)။ အသင်းနာမည်ကိုသာ ပြောင်းနိုင်သည်။", fontSize = 12.sp, color = darkSub(isDarkMode))
    }
}

// ==================== History Screen ====================

@Composable
fun HistoryScreen(onBack: () -> Unit, token: String = "", isDarkMode: Boolean = false) {
    var bets by remember { mutableStateOf<List<Bet>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var dateFilter by remember { mutableStateOf("") }
    var receiptBet by remember { mutableStateOf<Bet?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(token) {
        isLoading = true
        scope.launch {
            var loaded: List<Bet> = emptyList()
            if (token.isNotBlank()) {
                try {
                    val me: MeResponse = withContext(Dispatchers.IO) {
                        PhoThuTawApiProvider.getApi().me("Bearer $token")
                    }
                    if (me.ok && me.bets != null) loaded = me.bets!!
                } catch (e: Exception) {
                }
            }
            bets = if (loaded.isNotEmpty()) loaded.sortedByDescending { it.timestamp } else mockHistory.sortedByDescending { it.timestamp }
            isLoading = false
        }
    }

    val dateOptions = remember(bets) {
        bets.map { betDateKey(it.timestamp) }.filter { it.isNotEmpty() }.distinct().sortedDescending()
    }
    val filtered = if (dateFilter.isEmpty()) bets else bets.filter { betDateKey(it.timestamp) == dateFilter }
    val grouped = filtered.groupBy { betDateKey(it.timestamp).ifEmpty { "ရက်စွဲမသိ" } }.entries.sortedByDescending { it.key }
    val todayKey = daysAgoKey(0)

    Column(modifier = Modifier.fillMaxSize().background(darkBg(isDarkMode))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("လောင်းထားသောပွဲစဉ်များ", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
            TextButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
            Text("နေ့ရက်", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.background(if (dateFilter.isEmpty()) Color(0xFF101828) else Color.White, RoundedCornerShape(999.dp)).border(1.dp, Color(0xFFE4E7EC), RoundedCornerShape(999.dp)).clickable { dateFilter = "" }.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("အားလုံး", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (dateFilter.isEmpty()) Color(0xFFFDB022) else Color(0xFFE11D2E), maxLines = 1)
                }
                dateOptions.forEach { opt ->
                    Box(
                        modifier = Modifier.background(if (dateFilter == opt) Color(0xFF101828) else Color.White, RoundedCornerShape(999.dp)).border(1.dp, Color(0xFFE4E7EC), RoundedCornerShape(999.dp)).clickable { dateFilter = opt }.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(opt, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (dateFilter == opt) Color(0xFFFDB022) else Color(0xFFE11D2E), maxLines = 1)
                    }
                }
            }
        }
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        } else if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("လောင်းထားသောပွဲစဉ်များ မရှိသေးပါ", color = darkSub(isDarkMode), fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                grouped.forEach { (dateKey, group) ->
                    item {
                        val headLabel = if (dateKey == todayKey) "ဒီနေ့ (" + dateKey + ") • " + group.size + " ပွဲ" else dateKey + " • " + group.size + " ပွဲ"
                        Box(
                            modifier = Modifier.fillMaxWidth().background(Color(0xFF101828), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)).padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(headLabel, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(modifier = Modifier.fillMaxWidth().background(darkCard(isDarkMode)).border(1.dp, Color(0xFFEAECF0)).padding(vertical = 4.dp)) {
                            group.forEach { bet ->
                                BetHistoryItem(bet = bet, isDarkMode = isDarkMode, onClick = { receiptBet = bet })
                            }
                        }
                    }
                }
            }
        }
        val rb = receiptBet
        if (rb != null) {
            ReceiptDialog(bet = rb, isDarkMode = isDarkMode, onDismiss = { receiptBet = null })
        }
    }
}

enum class HistoryFilter { All, Pending, Won, Lost }

@Composable
fun BetHistoryItem(bet: Bet, isDarkMode: Boolean = false, onClick: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(bet.league, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = darkSub(isDarkMode), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(formatDate(bet.timestamp), fontSize = 12.sp, color = darkSub(isDarkMode))
        }
        Spacer(Modifier.height(4.dp))
        Text(bet.home + " vs " + bet.away, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(sideLabel(bet.side) + " @ " + bet.price + " • " + formatNumber(bet.stake) + " Ks", fontSize = 13.sp, color = darkSub(isDarkMode))
            Text(
                when (bet.status) {
                    BetStatus.WON -> "နိုင်ငွေ +" + formatNumber(bet.payout ?: 0) + " Ks"
                    BetStatus.LOST -> "ရှုံးသည် • " + formatNumber(bet.stake) + " Ks"
                    BetStatus.VOID -> "ပွဲပျက် • ပြန်ရငွေ " + formatNumber(bet.stake) + " Ks"
                    else -> "စောင့်ဆိုင်းနေဆဲ"
                },
                fontSize = 13.sp, fontWeight = FontWeight.Bold,
                color = when (bet.status) {
                    BetStatus.WON -> Color(0xFF027A48)
                    BetStatus.LOST -> Color(0xFFB42318)
                    BetStatus.VOID -> Color(0xFF667085)
                    else -> Color(0xFFB54708)
                }
            )
        }
    }
}


@Composable
fun ReceiptDialog(bet: Bet, isDarkMode: Boolean = false, onDismiss: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().background(darkCard(isDarkMode), RoundedCornerShape(20.dp)).padding(18.dp)
        ) {
            Text("ပြေစာ", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text(bet.league + " • " + formatDate(bet.timestamp), color = darkSub(isDarkMode), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(bet.home, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("vs", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkSub(isDarkMode))
                Text(bet.away, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEAECF0)))
            Spacer(Modifier.height(10.dp))
            ReceiptRow("ရွေးချယ်မှု", sideLabel(bet.side) + " @ " + bet.price)
            ReceiptRow("လောင်းငွေ", formatNumber(bet.stake) + " Ks")
            ReceiptRow("အမျိုးအစား", if (bet.betType == BetType.MIX) "မောင်း" else "ဘော်ဒီ/ဂိုးပေါင်း")
            ReceiptRow("အခြေအနေ", when (bet.status) {
                BetStatus.WON -> "နိုင်ငွေ +" + formatNumber(bet.payout ?: 0) + " Ks"
                BetStatus.LOST -> "ရှုံးသည်"
                BetStatus.VOID -> "ပွဲပျက် • ပြန်ရငွေ " + formatNumber(bet.stake) + " Ks"
                else -> "စောင့်ဆိုင်းနေဆဲ"
            })
            ReceiptRow("ပြေစာအမှတ်", "#" + bet.id.toString())
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFFF04438), Color(0xFFD92D20))), RoundedCornerShape(18.dp)).clickable { onDismiss() }.padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("ပိတ်မည်", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String, isDarkMode: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = darkSub(isDarkMode))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
    }
}

fun betDateKey(timestamp: Long): String {
    val cal = java.util.Calendar.getInstance()
    cal.timeInMillis = timestamp
    val y = cal.get(java.util.Calendar.YEAR)
    val mo = cal.get(java.util.Calendar.MONTH) + 1
    val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
    return y.toString() + "-" + mo.toString().padStart(2, '0') + "-" + d.toString().padStart(2, '0')
}

// ==================== Wallet Screen ====================

@Composable
fun WalletScreen(onBack: () -> Unit, token: String = "", isDarkMode: Boolean = false) {
    var entries by remember { mutableStateOf<List<com.phothutaw.nativeapp.data.model.WalletEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var dateFilter by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(token) {
        isLoading = true
        scope.launch {
            var loaded: List<com.phothutaw.nativeapp.data.model.WalletEntry> = emptyList()
            if (token.isNotBlank()) {
                try {
                    val me: MeResponse = withContext(Dispatchers.IO) {
                        PhoThuTawApiProvider.getApi().me("Bearer $token")
                    }
                    if (me.ok && me.wallet != null) loaded = me.wallet!!
                } catch (e: Exception) {
                }
            }
            entries = if (loaded.isNotEmpty()) loaded else mockWallet
            isLoading = false
        }
    }

    fun walletDateKey(d: String): String {
        // entry.date may be "YYYY-MM-DD ..." or locale string; take first YYYY-MM-DD if present.
        if (d.length >= 10 && d[4] == '-' && d[7] == '-') return d.substring(0, 10)
        return d.split(" ").firstOrNull() ?: ""
    }
    val dateOptions = remember(entries) {
        entries.map { walletDateKey(it.date) }.filter { it.isNotEmpty() }.distinct().sortedDescending()
    }
    val filtered = if (dateFilter.isEmpty()) entries else entries.filter { walletDateKey(it.date) == dateFilter }

    Column(modifier = Modifier.fillMaxSize().background(darkBg(isDarkMode))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ငွေစာရင်း", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
            TextButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
            Text("နေ့ရက်", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.background(if (dateFilter.isEmpty()) Color(0xFF101828) else Color.White, RoundedCornerShape(999.dp)).border(1.dp, Color(0xFFE4E7EC), RoundedCornerShape(999.dp)).clickable { dateFilter = "" }.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("အားလုံး", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (dateFilter.isEmpty()) Color(0xFFFDB022) else Color(0xFFE11D2E), maxLines = 1)
                }
                dateOptions.forEach { opt ->
                    Box(
                        modifier = Modifier.background(if (dateFilter == opt) Color(0xFF101828) else Color.White, RoundedCornerShape(999.dp)).border(1.dp, Color(0xFFE4E7EC), RoundedCornerShape(999.dp)).clickable { dateFilter = opt }.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(opt, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (dateFilter == opt) Color(0xFFFDB022) else Color(0xFFE11D2E), maxLines = 1)
                    }
                }
            }
        }
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        } else if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("မှတ်တမ်းမရှိသေးပါ", color = darkSub(isDarkMode), fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered) { entry ->
                    WalletItem(entry = entry, isDarkMode = isDarkMode)
                }
            }
        }
    }
}

enum class WalletFilter { All, Credit, Debit }

@Composable
fun WalletItem(entry: com.phothutaw.nativeapp.data.model.WalletEntry, isDarkMode: Boolean = false) {
    Column(
        modifier = Modifier.fillMaxWidth().background(darkCard(isDarkMode), RoundedCornerShape(12.dp)).border(1.dp, Color(0xFFEAECF0), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            (if (entry.amount > 0) "+" else "") + formatNumber(entry.amount) + " Ks • " + entry.note,
            fontSize = 14.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode)
        )
        Spacer(Modifier.height(2.dp))
        Text(entry.date, fontSize = 12.sp, color = darkSub(isDarkMode))
    }
}

// ==================== Results Screen (finished matches) ====================

@Composable
fun ResultsScreen(onBack: () -> Unit, isDarkMode: Boolean = false) {
    var matches by remember { mutableStateOf<List<Match>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        isLoading = true
        scope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    PhoThuTawApiProvider.getApi().getMatches()
                }
                val rawAll = response.all?.matches ?: emptyList()
                val rawLive = response.livedata?.matches ?: emptyList()
                val byId = LinkedHashMap<Long, com.phothutaw.nativeapp.data.model.RawMatch>()
                rawAll.forEach { byId[it.id] = it }
                rawLive.forEach { byId[it.id] = it }
                val allMatches = byId.values.map { it.toMatch() }.filter { it.finished }
                matches = pruneFinished3Days(allMatches).sortedByDescending { it.startTime }
            } catch (e: Exception) {
                error = "Network error: " + e.message
                try {
                    val jsonText = context.assets.open("demo_matches.json").bufferedReader().use { it.readText() }
                    val demoResponse = Json.decodeFromString<Api555Response>(jsonText)
                    matches = pruneFinished3Days((demoResponse.all?.matches ?: emptyList()).map { it.toMatch() }.filter { it.finished })
                        .sortedByDescending { it.startTime }
                } catch (e2: Exception) {
                    error = "Failed to load data"
                }
            } finally {
                isLoading = false
            }
        }
    }

    var dateFilter by remember { mutableStateOf("") }
    val dateOptions = remember(matches) {
        matches.map { matchDateKey(it) }.filter { it.isNotEmpty() }.distinct().sortedDescending()
    }
    val filteredRes = if (dateFilter.isEmpty()) matches else matches.filter { matchDateKey(it) == dateFilter }
    val groupedRes = filteredRes.groupBy { matchDateKey(it).ifEmpty { "ရက်စွဲမသိ" } }
        .entries.sortedByDescending { it.key }
    val todayKey = daysAgoKey(0)

    Column(modifier = Modifier.fillMaxSize().background(darkBg(isDarkMode))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("ပွဲပြီးရလဒ်များ", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack) { Text("Back") }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text("နေ့ရက်", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode))
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val allLabel = "အားလုံး (၃ ရက်)"
                Box(
                    modifier = Modifier
                        .background(if (dateFilter.isEmpty()) Color(0xFF101828) else Color.White, RoundedCornerShape(999.dp))
                        .border(1.dp, Color(0xFFE4E7EC), RoundedCornerShape(999.dp))
                        .clickable { dateFilter = "" }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(allLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (dateFilter.isEmpty()) Color(0xFFFDB022) else Color(0xFFE11D2E), maxLines = 1)
                }
                dateOptions.forEach { opt ->
                    Box(
                        modifier = Modifier
                            .background(if (dateFilter == opt) Color(0xFF101828) else Color.White, RoundedCornerShape(999.dp))
                            .border(1.dp, Color(0xFFE4E7EC), RoundedCornerShape(999.dp))
                            .clickable { dateFilter = opt }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(opt, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (dateFilter == opt) Color(0xFFFDB022) else Color(0xFFE11D2E), maxLines = 1)
                    }
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        } else if (filteredRes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("ပွဲပြီးရလဒ်များ မရှိသေးပါ", color = darkSub(isDarkMode), fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                groupedRes.forEach { (dateKey, group) ->
                    item {
                        val headLabel = if (dateKey == todayKey) "ဒီနေ့ (" + dateKey + ") • " + group.size + " ပွဲ" else dateKey + " • " + group.size + " ပွဲ"
                        Box(
                            modifier = Modifier.fillMaxWidth().background(Color(0xFF101828), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)).padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(headLabel, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(modifier = Modifier.fillMaxWidth().background(darkCard(isDarkMode)).border(1.dp, Color(0xFFEAECF0)).padding(vertical = 8.dp)) {
                            group.forEach { match ->
                                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text(
                                        match.home + " " + (match.homeScore ?: 0) + "-" + (match.awayScore ?: 0) + " " + match.away,
                                        fontSize = 14.sp, fontWeight = FontWeight.Bold, color = darkText(isDarkMode)
                                    )
                                    Text(match.league + " • " + formatMatchTime(match), fontSize = 12.sp, color = darkSub(isDarkMode))
                                }
                            }
                        }
                    }
                }
            }
        }

        error?.let {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun ResultCard(match: Match) {
    val isBig = match.big
    val boxBg = if (isBig) Color(0xFF101828) else Color(0xFF9AA0A6)
    val timeBg = if (isBig) Color(0xFF1D2939) else Color(0xFF4B5563)
    val timeFg = if (isBig) Color(0xFFD0D5DD) else Color.White

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = boxBg),
        shape = RoundedCornerShape(6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("★", color = Color(0xFF12B76A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(match.league, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.weight(1f))
                if (isBig) {
                    Box(
                        modifier = Modifier.background(Color(0xFFFDB022), RoundedCornerShape(999.dp)).padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("ပွဲကြီး", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7A2E0E))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(match.home, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text("${match.homeScore ?: 0}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                }
                Text("-", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Column(modifier = Modifier.weight(1f)) {
                    Text(match.away, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text("${match.awayScore ?: 0}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "ပွဲချိန် : " + formatMatchTime(match),
                color = timeFg,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(timeBg, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

// ==================== Rules Screen ====================

@Composable
fun RulesScreen(onBack: () -> Unit, isDarkMode: Boolean = false) {
    var remoteRules by remember { mutableStateOf<List<com.phothutaw.nativeapp.data.model.RuleItemData>>(emptyList()) }
    LaunchedEffect(Unit) { try { val cfg = withContext(Dispatchers.IO) { PhoThuTawApiProvider.getApi().getConfig() }; val r = cfg.rules; if (!r.isNullOrEmpty()) remoteRules = r } catch (e: Exception) { } }
    Column(modifier = Modifier.fillMaxSize().background(darkBg(isDarkMode))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("စည်းကမ်းသတ်မှတ်ချက်များ", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828))
            TextButton(onClick = onBack) { Text("Back") }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(20.dp)).border(1.dp, Color(0xFFEAECF0), RoundedCornerShape(20.dp)).padding(14.dp)
                ) {
                    Text("စည်းကမ်းသတ်မှတ်ချက်များ", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828))
                    Spacer(Modifier.height(8.dp))
                    if (remoteRules.isNotEmpty()) {
                        remoteRules.forEach { r -> RuleItem(r.h, r.b, isDarkMode = isDarkMode) }
                    } else {
                    RuleItem("Rule No (1)", "ဘော်ဒီ/ဂိုးပေါင်းများကို အနည်းဆုံး (1000) ကျပ်မှ အများဆုံး (500000) ကျပ်အထိ ကစားနိုင်ပါသည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (2)", "မောင်းကို အနည်းဆုံး (၂) ပွဲမှ (၁၁/၁၂) ပွဲအထိ ကစားနိုင်ပြီး၊ ရွေးချယ်ထားသောပွဲစဉ်များအတွင်းမှ ပွဲပျက်ခဲ့လျှင် ကျန်ပွဲစဉ်များအတိုင်း အပြောင်းအလဲမရှိ အလျော်အစားဆက်လက် လုပ်ဆောင်ပါမည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (3)", "ရွေးထားသော မောင်းများမှ ပွဲစဉ်အကုန် မကန်ဖြစ်ပါက ကစားငွေအား ပြန်လည်ရရှိပါမည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (4)", "သတ်မှတ်ရက်အတွင်း နောက်တစ်နေ့ 10:30 am အတွင်း result(ပွဲစဉ်မပြီးသော) မထွက်သော ပွဲစဉ်များအား အလျော်အစား ပြုလုပ်ပေးမည်မဟုတ်ပါ။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (5)", "ဘော်ဒီ / ဂိုးပေါင်း ကစားရာတွင် ပွဲကြီး ပွဲသေး ပေါ်မူတည်ပြီး အကောက်မတူပါ။\nပွဲကြီး 5% ပွဲသေး 3% ကောက်ပါသည်။\nပွဲကြီးကို အနက်ရောင်အကွက်ဖြင့် ပြ၍ ပွဲသေးကို မီးခိုးရောင်အကွက်ဖြင့် ပိုင်းခြားထားပါသည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (6)", "ဂိုးရလဒ်များကို မြန်မာကြေးထွက်ရှိသော Betting Company များဖြင့် အလျော်အစား ပြုလုပ်ပြီး အဆိုပါ Company များမှ 10:30 am ထိမထွက်ရှိပါက Flash Score / Live Score အားကြည့်ရှုပြီး မတွေ့ရှိပါက သက်ဆိုင်ရာ အဖွဲ့ချုပ်၏ ရလဒ်ကို အတည်ပြုပါမည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (7)", "ဂိုးရလဒ်များထည့်သွင်းရာတွင် အချို့ပွဲစဉ်များသည် ညပိုင်းတွင် ရလဒ်တစ်မျိုး ထွက်ပေါ်ပြီး မနက်ပိုင်းတွင် ရလဒ်တစ်မျိုးဖြင့် ပြင်ဆင်ပြောင်းလဲထွက်ပေါ်ခြင်းများ ရှိပါက နေ့ခင်း (12:00 pm) အထိသာ အကြောင်းကြားခြင်းများအား လက်ခံပြင်ဆင်ပြောင်းလဲပေးပါမည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (8)", "အချိန်စောကန်သွားသော ပွဲစဉ်များ ရှိခဲ့လျှင် အခြား Betting Company များနည်းတူမဟုတ်ပဲ Pho Thu Taw တွင်မူလအချိန်အတိုင်းဖွင့်ထားမိပါက အဆိုပါပွဲအား cancel match ပြုလုပ်ပါမည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (9)", "မောင်းအကောက်% တွင် ပွဲပျက်အားထည့်တွက်ပါသည်။ ဥပမာ နှစ်မောင်းကစားထားပြီး တစ်ပွဲပျက်ပါက ဘော်ဒီအကောက်ဖြင့်မကောက်ဘဲ နှစ်မောင်းအဖြစ်သာ ကောက်ပါသည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (10)", "အငြင်းပွားဖွယ်ရာ ကိစ္စများပေါ်ပေါက်လာပါက အများနှင့် နိုင်မည်သုံးသပ်ရသည့်အတွက် Pho Thu Taw ၏ ဆုံးဖြတ်ချက်သာ အတည်မှတ်ယူပါမည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (11)", "နည်းပညာချို့ယွင်းရှိ၍ အခြားသော betting company များနှင့် စျေးနှုန်းပေါက်ကြေး (လွန်စွာ) ကွဲလွဲမှု ဖြစ်ပေါ်မိပါက ၎င်းစျေးဖြင့်ယူထားသော ဘော်ဒီစောင်များအား Cancel ပြုလုပ်ပြီး မောင်းအစောင့်များတွင် အဆိုပါပွဲအား Cancel ပြုလုပ်ပြီး ကျန်အသင်းများဖြင့် အလျော်အစားပြုလုပ်ပါမည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (12)", "ပွဲမှန်မဟုတ်သော ပွဲစဉ်များပါရှိပါက ၎င်းပွဲစဉ်အား အလျော်အစား မပြုလုပ်ဘဲ Cancel Match ပြုလုပ်ပြီး ကစားငွေပြန်အမ်းပေးပါမည်။", isDarkMode = isDarkMode)
                    RuleItem("Rule No (13)", "မောင်းအကောက်% တွင် ပွဲပျက်အားထည့်တွက်ပါသည်။ ဥပမာ နှစ်မောင်းကစားထားပြီး တစ်ပွဲပျက်ပါက ဘော်ဒီအကောက်ဖြင့်မကောက်ဘဲ နှစ်မောင်းအဖြစ်သာ ကောက်ပါသည်။", isDarkMode = isDarkMode)
                    }
                }
            }
        }
    }
}

@Composable
fun RuleItem(head: String, body: String, isDarkMode: Boolean = false) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(head, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = darkText(isDarkMode))
        Spacer(Modifier.height(2.dp))
        Text(body, fontSize = 13.sp, color = darkSub(isDarkMode), lineHeight = 20.sp)
    }
}

// ==================== Login Screen ====================

@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        try {
            TokenStore.init(context)
            val store = TokenStore.get()
            username = store.getSavedUsername() ?: ""
            password = store.getSavedPassword() ?: ""
            rememberMe = store.getRememberMe()
        } catch (e: Exception) {
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFBEED3))) {
        Image(
            painter = painterResource(id = R.drawable.bagan_bg),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF1F2).copy(alpha = 0.35f), Color(0xFFFEF3C7).copy(alpha = 0.45f)))))
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.62f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pho_logo),
                    contentDescription = "Pho Thu Taw logo",
                    modifier = Modifier.size(76.dp).clip(CircleShape)
                )
                Spacer(Modifier.height(8.dp))
                Text("Pho Thu Taw", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE11D2E))
                Text("စိတ်ချရွှင်ပျော် ဖိုးသူတော်", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE11D2E))
                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("User Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(if (passwordVisible) "◉" else "◎", fontSize = 18.sp)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )
                Spacer(Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it })
                    Text("Remember me")
                }
                Spacer(Modifier.height(12.dp))

                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        if (!isLoading) {
                            if (username.isBlank() || password.isBlank()) {
                                error = "Enter username and password"
                            } else {
                                isLoading = true
                                error = null
                                scope.launch {
                                    try {
                                        val response = PhoThuTawApiProvider.getApi().login(LoginRequest(username, password))
                                        if (response.ok && response.token != null) {
                                            try { TokenStore.init(context) } catch (e: Exception) { }
                                            val store = TokenStore.get()
                                            store.saveToken(response.token!!)
                                            if (rememberMe) store.saveCredentials(username, password)
                                            onLoginSuccess(response.token!!)
                                        } else {
                                            error = response.error ?: "Login failed"
                                        }
                                    } catch (e: Exception) {
                                        error = "Network error: " + e.message
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    Text(if (isLoading) "Logging in..." else "ဝင်မည်")
                }
            }
        }
    }
    }
}

// ==================== Helpers ====================

fun teamName(m: Match, side: String, teamLang: String): String {
    return if (teamLang == "my") {
        if (side == "home") (m.homeMy.ifEmpty { m.home }) else (m.awayMy.ifEmpty { m.away })
    } else {
        if (side == "home") m.home else m.away
    }
}

fun lineBadge(m: Match): String {
    val o = m.odds
    return if (o == 0.0) "= " + fmtPrice(m.price)
    else (if (o > 0) fmtGoals(o) + " " else "") + fmtPrice(m.price)
}

fun ouBadge(m: Match): String {
    return fmtGoals(m.goalTotal) + " " + fmtPrice(m.goalTotalPrice)
}

fun fmtPrice(p: Int): String = if (p >= 0) "+$p" else "$p"

fun fmtGoals(v: Double): String {
    return if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
}

fun formatMatchTime(m: Match): String {
    // Myanmar Standard Time (MMT, UTC+06:30). API startTime is UTC ISO (Z).
    // Parse as UTC instant, render in Asia/Yangon. Fallback: raw substring.
    val iso = m.startTime
    try {
        val parsed = java.time.Instant.parse(iso)
        val zoned = parsed.atZone(java.time.ZoneId.of("Asia/Yangon"))
        val p2 = { v: Int -> v.toString().padStart(2, '0') }
        return p2(zoned.dayOfMonth) + "-" + p2(zoned.monthValue) + "-" + zoned.year.toString() + " " + p2(zoned.hour) + ":" + p2(zoned.minute)
    } catch (e: Exception) {
        if (iso.length >= 16 && iso[4] == '-' && iso[7] == '-') {
            return iso.substring(8, 10) + "-" + iso.substring(5, 7) + "-" + iso.substring(0, 4) + " " + iso.substring(11, 16)
        }
        if (m.time.isNotBlank()) return m.time
        return m.startTime.take(16).replace("T", " ")
    }
}

fun pickedPrice(m: Match, side: BetSide): Int {
    val canon = m.price
    val givingIsHome = m.homeUpper
    val pickedIsGiving = (side == BetSide.HOME && givingIsHome) || (side == BetSide.AWAY && !givingIsHome)
    if (pickedIsGiving) return canon
    if (canon == 0) return 0
    return kotlin.math.round(-10000.0 / canon).toInt()
}

fun pickedPriceOU(m: Match): Int {
    val canon = m.goalTotalPrice
    if (canon == 0) return 0
    return kotlin.math.round(-10000.0 / canon).toInt()
}

private fun formatNumber(n: Long): String {
    return java.text.NumberFormat.getNumberInstance(Locale.US).format(n)
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US).format(Date(timestamp))
}

fun matchDateKey(m: Match): String {
    val st = m.startTime
    if (st.length >= 10 && st[4] == '-' && st[7] == '-') return st.substring(0, 10)
    val t = m.time
    // "DD-MM-YYYY ..."
    if (t.length >= 10 && t[2] == '-' && t[5] == '-') {
        return t.substring(6, 10) + "-" + t.substring(3, 5) + "-" + t.substring(0, 2)
    }
    return ""
}

fun daysAgoKey(n: Int): String {
    val cal = java.util.Calendar.getInstance()
    cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
    cal.set(java.util.Calendar.MINUTE, 0)
    cal.set(java.util.Calendar.SECOND, 0)
    cal.set(java.util.Calendar.MILLISECOND, 0)
    cal.add(java.util.Calendar.DAY_OF_YEAR, -n)
    val y = cal.get(java.util.Calendar.YEAR)
    val mo = cal.get(java.util.Calendar.MONTH) + 1
    val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
    return y.toString() + "-" + mo.toString().padStart(2, '0') + "-" + d.toString().padStart(2, '0')
}

fun pruneFinished3Days(list: List<Match>): List<Match> {
    val cutoff = daysAgoKey(2)
    return list.filter { m ->
        val finished = m.finished
        if (!finished) true
        else {
            val dk = matchDateKey(m)
            dk.isNotEmpty() && dk >= cutoff
        }
    }
}

// ==================== Mock Data ====================

val mockHistory = listOf(
    Bet(
        id = 1, matchId = 225272, league = "Liga Portugal 1", home = "Gil Vicente", away = "Sporting CP",
        side = BetSide.HOME, odds = 1.0, price = 75, stake = 10000, betType = BetType.MIX,
        timestamp = System.currentTimeMillis() - 86400000, status = BetStatus.WON, payout = 18500
    ),
    Bet(
        id = 2, matchId = 225273, league = "Argentine Division 1", home = "Rosario Central", away = "River Plate",
        side = BetSide.AWAY, odds = 0.0, price = -55, stake = 5000, betType = BetType.SINGLE,
        timestamp = System.currentTimeMillis() - 172800000, status = BetStatus.LOST, payout = 0
    )
)

val mockWallet = listOf(
    com.phothutaw.nativeapp.data.model.WalletEntry(1, "user1", "agent", 50000, "credit", "Agent filled", formatDate(System.currentTimeMillis() - 86400000)),
    com.phothutaw.nativeapp.data.model.WalletEntry(2, "user1", "system", -10000, "debit", "Bet placed", formatDate(System.currentTimeMillis() - 172800000)),
    com.phothutaw.nativeapp.data.model.WalletEntry(3, "user1", "system", 18500, "win", "Bet won", formatDate(System.currentTimeMillis() - 86400000))
)