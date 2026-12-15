package com.phothutaw.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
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
    var token by remember { mutableStateOf<String?>(null) }
    var detailMatch by remember { mutableStateOf<Match?>(null) }

    when (screen) {
        Screen.Login -> LoginScreen(onLoginSuccess = { t ->
            token = t
            screen = Screen.Home
        })
        Screen.Home -> HomeScreen(token = token ?: "", onLogout = {
            token = null
            screen = Screen.Login
        }, onNavigate = { screen = it }, onOpenDetail = { m ->
            detailMatch = m
            screen = Screen.Detail
        })
        Screen.History -> HistoryScreen(onBack = { screen = Screen.Home })
        Screen.Wallet -> WalletScreen(onBack = { screen = Screen.Home })
        Screen.Results -> ResultsScreen(onBack = { screen = Screen.Home })
        Screen.Rules -> RulesScreen(onBack = { screen = Screen.Home })
        Screen.Detail -> {
            val dm = detailMatch
            if (dm != null) {
                DetailScreen(match = dm, onBack = { screen = Screen.Home })
            } else {
                screen = Screen.Home
            }
        }
    }
}

enum class Screen { Login, Home, History, Wallet, Results, Rules, Detail }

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
            .background(Color.White.copy(alpha = 0.88f), RoundedCornerShape(22.dp))
            .border(1.5.dp, Color(0xFFFEE4E2), RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, fontSize = 28.sp)
        Spacer(Modifier.height(6.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828), textAlign = TextAlign.Center)
        if (sub.isNotEmpty()) {
            Text(sub, fontSize = 11.sp, color = Color(0xFF667085), textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun TopBar(onMenu: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFFE11D2E), Color(0xFFC8102E))))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(13.dp))
                .clickable { onMenu() },
            contentAlignment = Alignment.Center
        ) {
            Text("☰", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Image(
            painter = painterResource(id = R.drawable.pho_logo),
            contentDescription = "Pho Thu Taw",
            modifier = Modifier.size(46.dp).clip(CircleShape)
        )
        Column {
            Text("Pho Thu Taw", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text("စိတ်ချရွှင်ပျော် ဖိုးသူတော်", color = Color(0xFFFFE1E4), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

// ==================== Marquee Bar (web .marqueeBar + .marqueeTrack) ====================

@Composable
fun MarqueeBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFFE11D2E), Color(0xFFC8102E))), RoundedCornerShape(12.dp))
            .border(width = 1.5.dp, color = Color(0xFFFECDC2), shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(
            "ဖိုးသူတော်ကို အားပေးကြတဲ့ ချစ်ညီကိုယ်တစ်ဦးချင်းစီကို ကျေးဇူးအများကြီး တင်ပါတယ်။ မကြာခင်မှာ ဖိုးသူတော် ဆော့ဝဲမှာ ပိုကောင်းတဲ့ ပရိုမိုးရှင်းအစီအစဉ်တွေနဲ့ ဘောနပ်အစီအစဉ်တွေ များစွာ ပြုလုပ်ဖို့ အစီအစဉ်ရှိပါကြောင်း သတင်းကောင်းပါးအပ်ပါသည်။",
            color = Color(0xFFFFF7ED), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2
        )
    }
}

// ==================== Home Screen ====================

@Composable
fun HomeScreen(token: String, onLogout: () -> Unit, onNavigate: (Screen) -> Unit, onOpenDetail: (Match) -> Unit = {}) {
    var matches by remember { mutableStateOf<List<Match>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var balance by remember { mutableStateOf(0L) }
    var viewMode by remember { mutableStateOf<ViewMode>(ViewMode.Menu) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Mix, 1 = Single
    var leagueFilter by remember { mutableStateOf("") }
    val selectedBets = remember { mutableStateListOf<SelectedBet>() }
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

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopBar(onMenu = onLogout)
        MarqueeBar()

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
                    val existingIndex = selectedBets.indexOfFirst { it.matchId == match.id && it.side == side }
                    if (existingIndex >= 0) selectedBets.removeAt(existingIndex)
                    else selectedBets.add(SelectedBet(match.id, side, odds, price, match))
                },
                isLoading = isLoading,
                onOpenDetail = onOpenDetail
            )
        }

        // Bottom Bet Slip Bar (web .bottomBar) - always visible after login
        run {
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
                            toastMessage = "ပွဲတစ်ခုကို အရင် ရွေးပါ — ဘော်ဒီ (သို့မဟုတ်) Over/Under ကို နှိပ်ပါ"
                        } else if (stake < 1000) {
                            toastMessage = "လောင်းငွေ အနည်းဆုံး 1000 Ks ထည့်ပါ"
                        } else if (stake > 500000) {
                            toastMessage = "အများဆုံး 500,000 Ks သာ လောင်းနိုင်ပါသည်"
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

        error?.let {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
            }
        }
    }
}

enum class ViewMode { Menu, Matches }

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
    onOpenDetail: (Match) -> Unit = {}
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
            TextButton(onClick = onBack) { Text("← နောက်သို့", color = Color(0xFFE11D2E), fontSize = 14.sp, fontWeight = FontWeight.Bold) }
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

        // Mix/Single toggle tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTab == 0,
                onClick = { onTabChange(0) },
                label = { Text("မောင်း", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFE11D2E),
                    containerColor = Color.White.copy(alpha = 0.2f),
                    selectedLabelColor = Color.White,
                    labelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = selectedTab == 1,
                onClick = { onTabChange(1) },
                label = { Text("ဘော်ဒီ/ဂိုးပေါင်း", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFE11D2E),
                    containerColor = Color.White.copy(alpha = 0.2f),
                    selectedLabelColor = Color.White,
                    labelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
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
                                onOpenDetail = onOpenDetail
                            )
                        } else {
                            SingleMatchCard(
                                match = match,
                                selectedBets = selectedBets,
                                onToggle = onToggle,
                                onOpenDetail = onOpenDetail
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
                                onOpenDetail = onOpenDetail
                            )
                        } else {
                            SingleMatchCard(
                                match = match,
                                selectedBets = selectedBets,
                                onToggle = onToggle,
                                onOpenDetail = onOpenDetail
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
                                onOpenDetail = onOpenDetail
                            )
                        } else {
                            SingleMatchCard(
                                match = match,
                                selectedBets = selectedBets,
                                onToggle = onToggle,
                                onOpenDetail = onOpenDetail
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
    onOpenDetail: (Match) -> Unit = {}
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
                    label = match.home,
                    badge = if (match.homeUpper) upBadge else "",
                    selected = isSelected(BetSide.HOME),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = true,
                    onClick = { onToggle(BetSide.HOME, match.odds, pickedPrice(match, BetSide.HOME), match) }
                )
                MixCell(
                    label = match.away,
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
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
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
                    color = Color(0xFFFDE68A),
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
    onOpenDetail: (Match) -> Unit = {}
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
                    label = match.home,
                    badge = if (match.homeUpper) upBadge else "",
                    selected = isSelected(BetSide.HOME),
                    cellBg = cellBg,
                    dividerColor = dividerColor,
                    isFirst = true,
                    onClick = { onToggle(BetSide.HOME, effOdds, pickedPrice(match, BetSide.HOME), match) }
                )
                SingleCell(
                    label = match.away,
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
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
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
                    color = Color(0xFFFDE68A),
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
    val slipLabel = if (selectedTab == 0) "မောင်း: $selectedCount" else "ဘော်ဒီ/ဂိုးပေါင်း"
    val slipSummaryText = if (selectedTab == 0) {
        if (selectedCount == 0) "ပွဲများကို ရွေးပါ (အနည်းဆုံး ၂ ပွဲ)"
        else if (selectedCount < 2) "အကောက် 15% (အနည်းဆုံး ၂ ချက်လိုအပ်သည်)"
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
fun DetailScreen(match: Match, onBack: () -> Unit) {
    var overlaySide by remember { mutableStateOf<BetSide?>(null) }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                match.league + if (match.big) " ပွဲကြီး" else "",
                fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828),
                modifier = Modifier.weight(1f), maxLines = 1
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFEAECF0), RoundedCornerShape(12.dp))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Text("✕", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF101828))
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .background(if (match.big) Color(0xFF101828) else Color.White, RoundedCornerShape(20.dp))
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
                    Text(match.home, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = if (match.big) Color.White else Color(0xFF101828), textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
                    Text(match.away, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = if (match.big) Color.White else Color(0xFF101828), textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
                    title = match.home,
                    badgeText = if (match.homeUpper) lineBadge(match) else "",
                    selected = overlaySide == BetSide.HOME,
                    isBig = match.big,
                    modifier = Modifier.weight(1f),
                    onClick = { overlaySide = BetSide.HOME }
                )
                DetailPickButton(
                    title = match.away,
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

// ==================== History Screen ====================

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    var filter by remember { mutableStateOf(HistoryFilter.All) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("History", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack) { Text("Back") }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HistoryFilter.values().forEach { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f.name) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(mockHistory) { bet ->
                if (filter == HistoryFilter.All || filter == HistoryFilter.Pending && bet.status == BetStatus.PENDING ||
                    filter == HistoryFilter.Won && bet.status == BetStatus.WON ||
                    filter == HistoryFilter.Lost && bet.status == BetStatus.LOST) {
                    BetHistoryItem(bet = bet)
                }
            }
        }
    }
}

enum class HistoryFilter { All, Pending, Won, Lost }

@Composable
fun BetHistoryItem(bet: Bet) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${bet.league} - ${bet.home} vs ${bet.away}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(formatDate(bet.timestamp), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${bet.side.name} @ ${bet.price}", fontSize = 13.sp)
                Text(
                    when (bet.status) {
                        BetStatus.WON -> "WON +${formatNumber(bet.payout ?: 0)}"
                        BetStatus.LOST -> "LOST"
                        else -> "PENDING"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (bet.status) {
                        BetStatus.WON -> Color.Green
                        BetStatus.LOST -> Color.Red
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            }
        }
    }
}

// ==================== Wallet Screen ====================

@Composable
fun WalletScreen(onBack: () -> Unit) {
    var filter by remember { mutableStateOf(WalletFilter.All) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Wallet", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack) { Text("Back") }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WalletFilter.values().forEach { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f.name) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(mockWallet) { entry ->
                if (filter == WalletFilter.All || filter == WalletFilter.Credit && entry.amount > 0 ||
                    filter == WalletFilter.Debit && entry.amount < 0) {
                    WalletItem(entry = entry)
                }
            }
        }
    }
}

enum class WalletFilter { All, Credit, Debit }

@Composable
fun WalletItem(entry: com.phothutaw.nativeapp.data.model.WalletEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${entry.type} - ${entry.note}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(
                    if (entry.amount > 0) "+${formatNumber(entry.amount)}" else formatNumber(entry.amount).toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.amount > 0) Color.Green else Color.Red
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("By: ${entry.by}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(entry.date, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ==================== Results Screen (finished matches) ====================

@Composable
fun ResultsScreen(onBack: () -> Unit) {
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
                val rawMatches = response.all?.matches ?: emptyList()
                val allMatches = rawMatches.map { it.toMatch() }.filter { it.finished }
                matches = allMatches.sortedByDescending { it.startTime }
            } catch (e: Exception) {
                error = "Network error: " + e.message
                try {
                    val jsonText = context.assets.open("demo_matches.json").bufferedReader().use { it.readText() }
                    val demoResponse = Json.decodeFromString<Api555Response>(jsonText)
                    matches = (demoResponse.all?.matches ?: emptyList()).map { it.toMatch() }.filter { it.finished }
                        .sortedByDescending { it.startTime }
                } catch (e2: Exception) {
                    error = "Failed to load data"
                }
            } finally {
                isLoading = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("ပွဲစဉ်ဟောင်းများ / ရလဒ်များ", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack) { Text("Back") }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        } else if (matches.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("ပွဲပြီးစဉ်များ မရှိသေးပါ", color = Color(0xFF667085), fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(matches) { match ->
                    ResultCard(match = match)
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
fun RulesScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("စည်းကမ်းသတ်မှတ်ချက်များ", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack) { Text("Back") }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("စည်းကမ်းသတ်မှတ်ချက်များ", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828))
                Spacer(Modifier.height(12.dp))
                Text(
                    "၁။ ပွဲစဉ်များ အကြောင်းအရာများကို API (555) မှ ရယူထားသည်။\n\n" +
                    "၂။ မောင်း (Mix) လောင်းခြင်းတွင် အနည်းဆုံး ၂ ချက်ထက်မနည်းစ ရပါမည်။ ကော်မရှင်း ၁၅% ဂရုစုထားသည်။\n\n" +
                    "၃။ ဘော်ဒီ/ဂိုးပေါင်း (Single) လောင်းခြင်းတွင် တစ်ချက်သာလောင်းနိုင်သည်။ ပွဲကြီး ၅%၊ ပွဲသေး ၃% ကော်မရှင်း ဂရုစုထားသည်။\n\n" +
                    "၄။ အရင်လက်ခံပေးငွေကျသင့်လျက်ရှိ ငွေထဲမှာသာ လောင်းနိုင်ပါသည်။ ငွေမလွန်ပါ\n\n" +
                    "၅။ ပွဲပြီးစဉ်များတွင် ရလဒ်များကိုမှန်ကန်စွာ ရရှိထားသည်။ ရလဒ်မူချက်များကို အမြဲတမ်း စစ်ဆေးရန် အခက်အခဲပါ။\n\n" +
                    "၆။ အလုပ်အကိုင်များကို လိုက်လည်လည်းကောင်း၊ ငွေလွှဲချက်များကို မှန်ကန်စွာ ဆက်လက်လုပ်ဆောင်ရန် အခက်အခဲပါ။\n\n" +
                    "၇။ ဖိုးသူတော် ဆော့ဝဲတွင် ပိုကောင်းတဲ့ ပရိုမိုးရှင်းအစီအစဉ်တွေ နှင့် ဘောနပ်အစီအစဉ်များကိုမကြာခင်ထုတ်လုပ်ပြန်လည်ပေးသွားသွားပါမယ်။",
                    fontSize = 13.sp,
                    color = Color(0xFF374151),
                    lineHeight = 22.sp
                )
            }
        }
    }
}

// ==================== Login Screen ====================

@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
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

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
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
                    visualTransformation = PasswordVisualTransformation(),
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

// ==================== Helpers ====================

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
    // Web fmtTime: DD-MM-YYYY HH:MM (from startTime ISO, local time).
    val iso = m.startTime
    if (iso.length >= 16 && iso[4] == '-' && iso[7] == '-') {
        // "2026-12-16T02:15..." -> "16-12-2026 02:15"
        return iso.substring(8, 10) + "-" + iso.substring(5, 7) + "-" + iso.substring(0, 4) + " " + iso.substring(11, 16)
    }
    if (m.time.isNotBlank()) return m.time
    return m.startTime.take(16).replace("T", " ")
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