package com.phothutaw.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.wrapContentWidth
import com.phothutaw.nativeapp.data.api.PhoThuTawApiProvider
import com.phothutaw.nativeapp.data.model.Api555Response
import com.phothutaw.nativeapp.data.model.Bet
import com.phothutaw.nativeapp.data.model.BetCalculator
import com.phothutaw.nativeapp.data.model.BetSide
import com.phothutaw.nativeapp.data.model.BetType
import com.phothutaw.nativeapp.data.model.BetStatus
import com.phothutaw.nativeapp.data.model.LoginRequest
import com.phothutaw.nativeapp.data.model.Match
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

    when (screen) {
        Screen.Login -> LoginScreen(onLoginSuccess = { t ->
            token = t
            screen = Screen.Home
        })
        Screen.Home -> HomeScreen(token = token ?: "", onLogout = {
            token = null
            screen = Screen.Login
        }, onNavigate = { screen = it })
        Screen.History -> HistoryScreen(onBack = { screen = Screen.Home })
        Screen.Wallet -> WalletScreen(onBack = { screen = Screen.Home })
    }
}

enum class Screen { Login, Home, History, Wallet }

val TOP_LEAGUES = listOf(
    "Premier League", "La Liga", "Serie A", "Bundesliga", "Ligue 1",
    "Champions League", "Europa League", "USA Major League Soccer",
    "Argentine Division 1", "Liga Portugal 1", "Switzerland Super League",
    "German Bundesliga 2", "Italy Serie A"
)

@Composable
fun TopBar(onMenu: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFFE11D2E), Color(0xFFC8102E))))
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
            Text("Pho Thu Taw", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text("စိတ်ချရွှင်ပျော် ဖိုးသူတော်", color = Color(0xFFFFE1E4), fontSize = 12.sp, maxLines = 1)
        }
    }
}

@Composable
fun MarqueeBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFFE11D2E), Color(0xFFC8102E))), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(
            "ဖိုးသူတော်ကို အားပေးကြတဲ့ ချစ်ညီကိုယ်တစ်ဦးချင်းစီကို ကျေးဇူးအများကြီး တင်ပါတယ်။ မကြာခင်မှာ ဖိုးသူတော် ဆော့ဝဲမှာ ပိုကောင်းတဲ့ ပရိုမိုးရှင်းအစီအစဉ်တွေနဲ့ ဘောနပ်အစီအစဉ်တွေ များစွာ ပြုလုပ်ဖို့ အစီအစဉ်ရှိပါကြောင်း သတင်းကောင်းပါးအပ်ပါသည်။",
            color = Color(0xFFFFF7ED), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2
        )
    }
}

// ==================== Home Screen ====================

@Composable
fun HomeScreen(token: String, onLogout: () -> Unit, onNavigate: (Screen) -> Unit) {
    var matches by remember { mutableStateOf<List<Match>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Mix, 1 = Single
    var leagueFilter by remember { mutableStateOf("") }
    var showMatches by remember { mutableStateOf(false) }
    val selectedBets = remember { mutableStateListOf<SelectedBet>() }
    var stake by remember { mutableStateOf(0L) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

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
    val bigMatches = filteredMatches.filter { it.big }
    val smallMatches = filteredMatches.filter { !it.big }

    Column(modifier = Modifier.fillMaxSize()) {
        TopBar(onMenu = onLogout)
        MarqueeBar()

        // Balance card (web: .card.balance)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .background(Color(0xFFFFF4F2), RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text("လက်ကျန်ငွေ", fontSize = 11.sp, color = Color(0xFF667085))
            Text(formatNumber(0) + " Ks", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828))
        }

        // Menu tiles (web: .menuGrid 2-col tiles)
        if (!showMatches) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MenuTile("⚽️", "မောင်း", "ပွဲများစွာ ပေါင်းလောင်းရန်", Modifier.weight(1f)) {
                        selectedTab = 0; selectedBets.clear(); showMatches = true
                    }
                    MenuTile("🏆", "ဘော်ဒီ/ဂိုးပေါင်း", "တစ်ပွဲချင်း လောင်းရန်", Modifier.weight(1f)) {
                        selectedTab = 1; selectedBets.clear(); showMatches = true
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MenuTile("🕐", "လောင်းထားသောပွဲစဉ်များ", "", Modifier.weight(1f)) { onNavigate(Screen.History) }
                    MenuTile("📅", "ပွဲစဉ်ဟောင်းများ / ရလဒ်များ", "", Modifier.weight(1f)) { showMatches = true }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MenuTile("💰", "ငွေစာရင်း", "", Modifier.weight(1f)) { onNavigate(Screen.Wallet) }
                    MenuTile("📜", "စည်းကမ်းသတ်မှတ်ချက်များ", "", Modifier.weight(1f)) { onNavigate(Screen.History) }
                }
            }
        } else {
            // Match view header: title + back + refresh (web: row + btn2)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = { showMatches = false }) { Text("← နောက်သို့") }
                Text(if (selectedTab == 0) "မောင်း" else "ဘော်ဒီ/ဂိုးပေါင်း", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier.background(Color.White, RoundedCornerShape(14.dp)).clickable { }.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text("↻ Refresh", color = Color(0xFFE11D2E), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            // League filter row (web: select full width) — horizontal scroll chips
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                leagueOptions.take(4).forEach { opt ->
                    val label = if (opt.isEmpty()) "လိဂ်အားလုံး" else opt
                    Box(
                        modifier = Modifier
                            .background(if (leagueFilter == opt) Color(0xFF101828) else Color.White, RoundedCornerShape(999.dp))
                            .clickable { leagueFilter = opt }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (leagueFilter == opt) Color(0xFFFDB022) else Color(0xFFE11D2E), maxLines = 1)
                    }
                }
            }
            if (leagueOptions.size > 4) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    leagueOptions.drop(4).take(4).forEach { opt ->
                        Box(
                            modifier = Modifier
                                .background(if (leagueFilter == opt) Color(0xFF101828) else Color.White, RoundedCornerShape(999.dp))
                                .clickable { leagueFilter = opt }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(opt, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (leagueFilter == opt) Color(0xFFFDB022) else Color(0xFFE11D2E), maxLines = 1)
                        }
                    }
                }
            }

            // Tabs Mix/Single (web views are separate; keep for parity)
            TabRow(selectedTabIndex = selectedTab, modifier = Modifier.fillMaxWidth()) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0; selectedBets.clear() }, text = { Text("မောင်း") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1; selectedBets.clear() }, text = { Text("ဘော်ဒီ/ဂိုးပေါင်း") })
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            } else if (filteredMatches.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("ပွဲစဉ်များ မရှိသေးပါ")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(bottom = 120.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (bigMatches.isNotEmpty() && smallMatches.isNotEmpty()) {
                        item {
                            BigSectionHead("🏆 ပွဲကြီး (" + bigMatches.size + " ပွဲ)")
                        }
                        items(bigMatches) { match ->
                            MatchCard(
                                match = match,
                                selectedTab = selectedTab,
                                selectedBets = selectedBets,
                                onToggle = { side, odds, price ->
                                    val existingIndex = selectedBets.indexOfFirst { it.matchId == match.id && it.side == side }
                                    if (existingIndex >= 0) selectedBets.removeAt(existingIndex)
                                    else selectedBets.add(SelectedBet(match.id, side, odds, price, match))
                                },
                                isSelected = { side -> selectedBets.any { it.matchId == match.id && it.side == side } }
                            )
                        }
                        item { BigSectionHead("ပွဲသေး (" + smallMatches.size + " ပွဲ)") }
                        items(smallMatches) { match ->
                            MatchCard(
                                match = match,
                                selectedTab = selectedTab,
                                selectedBets = selectedBets,
                                onToggle = { side, odds, price ->
                                    val existingIndex = selectedBets.indexOfFirst { it.matchId == match.id && it.side == side }
                                    if (existingIndex >= 0) selectedBets.removeAt(existingIndex)
                                    else selectedBets.add(SelectedBet(match.id, side, odds, price, match))
                                },
                                isSelected = { side -> selectedBets.any { it.matchId == match.id && it.side == side } }
                            )
                        }
                    } else {
                        items(filteredMatches.sortedWith(compareBy({ if (it.big) 0 else 1 }, { it.startTime }))) { match ->
                            MatchCard(
                                match = match,
                                selectedTab = selectedTab,
                                selectedBets = selectedBets,
                                onToggle = { side, odds, price ->
                                    val existingIndex = selectedBets.indexOfFirst { it.matchId == match.id && it.side == side }
                                    if (existingIndex >= 0) selectedBets.removeAt(existingIndex)
                                    else selectedBets.add(SelectedBet(match.id, side, odds, price, match))
                                },
                                isSelected = { side -> selectedBets.any { it.matchId == match.id && it.side == side } }
                            )
                        }
                    }
                }
            }
        }

        if (selectedBets.isNotEmpty()) {
            BetSlipBar(
                selectedCount = selectedBets.size,
                stake = stake,
                onStakeChange = { stake = it },
                potentialPayout = potentialPayout,
                onClear = { selectedBets.clear() },
                onHistoryClick = { onNavigate(Screen.History) },
                onWalletClick = { onNavigate(Screen.Wallet) }
            )
        }

        error?.let {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun MenuTile(icon: String, title: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .background(Color(0xFFFDECEC), RoundedCornerShape(22.dp))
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
fun BigSectionHead(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828))
        Box(modifier = Modifier.weight(1f).height(3.dp).background(Color(0xFFF79009), RoundedCornerShape(99.dp)))
    }
}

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
                        if (isLoading) return@Button
                        if (username.isBlank() || password.isBlank()) {
                            error = "Enter username and password"
                            return@Button
                        }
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

@Composable
fun MatchCard(
    match: Match,
    selectedTab: Int,
    selectedBets: androidx.compose.runtime.snapshots.SnapshotStateList<SelectedBet>,
    onToggle: (BetSide, Double, Int) -> Unit,
    isSelected: (BetSide) -> Boolean
) {
    fun fmtPrice(p: Int): String = if (p >= 0) "+$p" else "$p"
    val upBadge: String = if (match.odds == 0.0) "= " + fmtPrice(match.price)
        else (if (match.odds > 0) fmtGoals(match.odds) + " " else "") + fmtPrice(match.price)
    val ouBadgeText: String = fmtGoals(match.goalTotal) + " " + fmtPrice(match.goalTotalPrice)
    val isBig = match.big
    val boxBg = if (isBig) Color(0xFF101828) else Color(0xFF9AA0A6)
    val cellBg = if (isBig) Color(0xFF1D2939) else Color(0xFF7A828B)
    val timeBg = if (isBig) Color(0xFF1D2939) else Color(0xFF4B5563)
    val timeFg = if (isBig) Color(0xFFFDB022) else Color.White

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFC7CCD1))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("★", color = Color(0xFF12B76A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(match.league, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (isBig) {
                Box(
                    modifier = Modifier.background(Color(0xFFFDB022), RoundedCornerShape(999.dp)).padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("ပွဲကြီး", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7A2E0E))
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(boxBg, RoundedCornerShape(6.dp))
        ) {
            Text(
                "ပွဲချိန် : " + formatMatchTime(match),
                color = timeFg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth().background(timeBg).padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                MCell(
                    label = match.home,
                    badge = if (match.homeUpper) upBadge else "",
                    selected = isSelected(BetSide.HOME),
                    cellBg = cellBg,
                    modifier = Modifier.weight(1f),
                    onClick = { onToggle(BetSide.HOME, match.odds, pickedPrice(match, BetSide.HOME)) }
                )
                MCell(
                    label = match.away,
                    badge = if (match.homeUpper) "" else upBadge,
                    selected = isSelected(BetSide.AWAY),
                    cellBg = cellBg,
                    modifier = Modifier.weight(1f),
                    onClick = { onToggle(BetSide.AWAY, -match.odds, pickedPrice(match, BetSide.AWAY)) }
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                MCell(
                    label = "Over",
                    badge = "",
                    selected = isSelected(BetSide.OVER),
                    cellBg = cellBg,
                    modifier = Modifier.weight(1f),
                    onClick = { onToggle(BetSide.OVER, match.goalTotal, match.goalTotalPrice) }
                )
                Box(
                    modifier = Modifier.background(cellBg).padding(horizontal = 6.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(ouBadgeText, color = Color(0xFFFDE68A), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
                MCell(
                    label = "Under",
                    badge = "",
                    selected = isSelected(BetSide.UNDER),
                    cellBg = cellBg,
                    modifier = Modifier.weight(1f),
                    onClick = { onToggle(BetSide.UNDER, match.goalTotal, pickedPriceOU(match)) }
                )
            }
        }
    }
}

@Composable
fun MCell(
    label: String,
    badge: String,
    selected: Boolean,
    cellBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(if (selected) Color(0xFFF79009) else cellBg)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (badge.isNotEmpty()) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier.background(Color(0xFF12B76A), RoundedCornerShape(6.dp)).padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(badge, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
            }
        }
    }
}

fun fmtGoals(v: Double): String {
    return if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
}

fun formatMatchTime(m: Match): String {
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

// ==================== Bet Slip Bar ====================

@Composable
fun BetSlipBar(
    selectedCount: Int,
    stake: Long,
    onStakeChange: (Long) -> Unit,
    potentialPayout: Long,
    onClear: () -> Unit,
    onHistoryClick: () -> Unit,
    onWalletClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("$selectedCount selection(s)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("Potential: ${formatNumber(potentialPayout)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE11D2E))
            }
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = stake.toString(),
                    onValueChange = { v -> onStakeChange(v.toLongOrNull() ?: 0L) },
                    label = { Text("Stake") },
                    modifier = Modifier.weight(1f, fill = true).width(0.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Button(
                    onClick = onClear,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) { Text("Clear") }
            }
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = onHistoryClick) { Text("History") }
                TextButton(onClick = onWalletClick) { Text("Wallet") }
            }
        }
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

        // Filter chips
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

// ==================== Helpers ====================

private fun formatNumber(n: Long): String {
    return java.text.NumberFormat.getNumberInstance(Locale.US).format(n)
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US).format(Date(timestamp))
}