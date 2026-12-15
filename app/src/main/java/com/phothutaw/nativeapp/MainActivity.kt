package com.phothutaw.nativeapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.text.ImeAction
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.phothutaw.nativeapp.data.api.ApiConfig
import com.phothutaw.nativeapp.data.api.PhoThuTawApiProvider
import com.phothutaw.nativeapp.data.model.Bet
import com.phothutaw.nativeapp.data.model.BetCalculator
import com.phothutaw.nativeapp.data.model.BetSide
import com.phothutaw.nativeapp.data.model.BetStatus
import com.phothutaw.nativeapp.data.model.BetType
import com.phothutaw.nativeapp.data.model.LoginRequest
import com.phothutaw.nativeapp.data.model.Match
import com.phothutaw.nativeapp.data.model.RawMatch
import com.phothutaw.nativeapp.data.store.TokenStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TokenStore.init(this)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(viewModel)
                }
            }
        }
    }
}

@Composable
fun AppNavHost(viewModel: MainViewModel) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }

    when (currentScreen) {
        Screen.Login -> LoginScreen(onLoginSuccess = { currentScreen = Screen.Home })
        Screen.Home -> HomeScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
    }
}

enum class Screen {
    Login, Home, History, Wallet
}

// ==================== ViewModel ====================

class MainViewModel : androidx.lifecycle.ViewModel() {
    private val _matches = mutableStateListOf<Match>()
    val matches: SnapshotStateList<Match> = _matches

    private val _selectedBets = mutableStateListOf<Bet>()
    val selectedBets: SnapshotStateList<Bet> = _selectedBets

    private val _stake = mutableStateOf(0L)
    val stake: Long get() = _stake.value
    fun setStake(value: Long) { _stake.value = value }

    private val _isLoading = mutableStateOf(false)
    val isLoading: Boolean get() = _isLoading.value

    private val _error = mutableStateOf<String?>(null)
    val error: String? get() = _error.value

    private val _betType = mutableStateOf(BetType.MIX)
    val betType: BetType get() = _betType.value
    fun setBetType(type: BetType) { _betType.value = type }

    // History filter
    private val _historyFilter = mutableStateOf(HistoryFilter.All)
    val historyFilter: HistoryFilter get() = _historyFilter.value
    fun setHistoryFilter(filter: HistoryFilter) { _historyFilter.value = filter }

    // Wallet filter
    private val _walletFilter = mutableStateOf(WalletFilter.All)
    val walletFilter: WalletFilter get() = _walletFilter.value
    fun setWalletFilter(filter: WalletFilter) { _walletFilter.value = filter }

    init {
        loadDemoMatches()
        fetchMatches()
    }

    private fun loadDemoMatches() {
        CoroutineScope(lifecycleScope.coroutineContext).launch {
            try {
                val inputStream = MainViewModel::class.java.classLoader.getResourceAsStream("demo_matches.json")
                    ?: return@launch
                val reader = InputStreamReader(inputStream)
                val jsonText = reader.readText()
                reader.close()
                val json = Json.parseToJsonElement(jsonText)

                val allMatches = json.jsonObject["all"]?.jsonObject?.get("matches")?.jsonArray
                if (allMatches != null) {
                    val parsed = allMatches.map { it.jsonObject }.map { obj ->
                        RawMatch(
                            id = obj["id"]?.jsonPrimitive?.content?.toLong() ?: 0,
                            league = obj["league"]?.jsonPrimitive?.content ?: "",
                            home = obj["home"]?.jsonPrimitive?.content ?: "",
                            away = obj["away"]?.jsonPrimitive?.content ?: "",
                            time = obj["time"]?.jsonPrimitive?.content ?: "",
                            startTime = obj["startTime"]?.jsonPrimitive?.content ?: "",
                            odds = obj["odds"]?.jsonPrimitive?.content?.toDouble() ?: 0.0,
                            price = obj["price"]?.jsonPrimitive?.content?.toInt() ?: 0,
                            homeUpper = obj["homeUpper"]?.jsonPrimitive?.content?.toBoolean() ?: false,
                            goalTotal = obj["goalTotal"]?.jsonPrimitive?.content?.toDouble() ?: 0.0,
                            goalTotalPrice = obj["goalTotalPrice"]?.jsonPrimitive?.content?.toInt() ?: 0,
                            highTax = obj["highTax"]?.jsonPrimitive?.content?.toBoolean() ?: false,
                            big = obj["big"]?.jsonPrimitive?.content?.toBoolean() ?: false,
                            status = obj["status"]?.jsonPrimitive?.content ?: "open",
                            result = obj["result"]?.jsonPrimitive?.content ?: "",
                            homeScore = obj["homeScore"]?.jsonPrimitive?.content?.toInt() ?: 0,
                            awayScore = obj["awayScore"]?.jsonPrimitive?.content?.toInt() ?: 0,
                            finished = obj["finished"]?.jsonPrimitive?.content?.toBoolean() ?: false,
                            homeMy = obj["homeMy"]?.jsonPrimitive?.content,
                            awayMy = obj["awayMy"]?.jsonPrimitive?.content
                        ).toMatch()
                    }
                    withContext(Dispatchers.Main) {
                        _matches.clear()
                        _matches.addAll(parsed)
                    }
                }
            } catch (e: Exception) {
                // Silently fail, will use empty list
            }
        }
    }

    private fun fetchMatches() {
        _isLoading.value = true
        _error.value = null

        CoroutineScope(lifecycleScope.coroutineContext).launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    PhoThuTawApiProvider.getApi().getMatches()
                }

                if (response.isSuccessful) {
                    response.body()?.let { apiResponse ->
                        val allMatches = apiResponse.all?.matches?.map { it.toMatch() } ?: emptyList()
                        withContext(Dispatchers.Main) {
                            _matches.clear()
                            _matches.addAll(allMatches)
                            _isLoading.value = false
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _error.value = "Server error: ${response.code()}"
                        _isLoading.value = false
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Network error: ${e.message}"
                    _isLoading.value = false
                }
            }
        }
    }

    fun retryFetch() {
        fetchMatches()
    }

    // Bet selection
    fun toggleBet(match: Match, side: BetSide, odds: Double, price: Int) {
        val existingIndex = _selectedBets.indexOfFirst { it.matchId == match.id && it.side == side }
        if (existingIndex >= 0) {
            _selectedBets.removeAt(existingIndex)
        } else {
            val bet = Bet(
                matchId = match.id,
                league = match.league,
                home = match.home,
                away = match.away,
                side = side,
                odds = odds,
                price = price,
                stake = 0,
                betType = _betType.value
            )
            _selectedBets.add(bet)
        }
    }

    fun isSelected(match: Match, side: BetSide): Boolean {
        return _selectedBets.any { it.matchId == match.id && it.side == side }
    }

    fun clearAllBets() {
        _selectedBets.clear()
    }

    fun removeBet(bet: Bet) {
        _selectedBets.remove(bet)
    }

    // Combined odds calculation
    val combinedOdds: Double
        get() {
            if (_selectedBets.isEmpty()) return 1.0
            var combined = 1.0
            for (bet in _selectedBets) {
                combined *= BetCalculator.hkToDec(bet.price)
            }
            return combined
        }

    // Potential payout
    val potentialPayout: Long
        get() {
            if (_selectedBets.isEmpty() || _stake.value == 0L) return 0L
            if (_betType.value == BetType.MIX) {
                return BetCalculator.calculateMixPayout(_stake.value, _selectedBets.map { BetCalculator.hkToDec(it.price) })
            } else {
                // Single: use first bet for calculation
                val firstBet = _selectedBets.first()
                val isBig = firstBet.matchId > 0 // placeholder, would need match lookup
                return BetCalculator.calculateSinglePayout(_stake.value, BetCalculator.hkToDec(firstBet.price), isBig)
            }
        }

    // Mock history data
    val mockHistory: List<Bet> = listOf(
        Bet(id = 1, matchId = 225272, league = "Liga Portugal 1", home = "Gil Vicente", away = "Sporting CP",
            side = BetSide.HOME, odds = 1.0, price = 75, stake = 10000, betType = BetType.MIX,
            timestamp = System.currentTimeMillis() - 86400000, status = BetStatus.WON, payout = 18500),
        Bet(id = 2, matchId = 225273, league = "Argentine Division 1", home = "Rosario Central", away = "River Plate",
            side = BetSide.AWAY, odds = 0.0, price = -55, stake = 5000, betType = BetType.SINGLE,
            timestamp = System.currentTimeMillis() - 172800000, status = BetStatus.LOST, payout = 0),
    )

    // Mock wallet data
    val mockWallet: List<WalletEntry> = listOf(
        WalletEntry(1, "user1", "agent", 50000, "credit", "Agent filled", "Dec 10, 2024 14:30"),
        WalletEntry(2, "user1", "system", -10000, "debit", "Bet placed", "Dec 10, 2024 14:35"),
        WalletEntry(3, "user1", "system", 18500, "win", "Bet won", "Dec 11, 2024 10:00"),
    )

    data class WalletEntry(
        val id: Long,
        val user: String,
        val by: String,
        val amount: Long,
        val type: String,
        val note: String,
        val date: String
    )
}

enum class HistoryFilter { All, Pending, Won, Lost }
enum class WalletFilter { All, Credit, Debit }

// ==================== Login Screen ====================

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    // Load saved credentials
    LaunchedEffect(Unit) {
        username = TokenStore.getSavedUsername() ?: ""
        password = TokenStore.getSavedPassword() ?: ""
        rememberMe = TokenStore.getRememberMe()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            elevation = androidx.compose.foundation.layout.CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_info_details),
                    contentDescription = "App Logo",
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.login_title),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.login_subtitle),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

                error?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    )
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(stringResource(R.string.username_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                    singleLine = true
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.password_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    singleLine = true,
                    visualTransformation = androidx.compose.material3.PasswordVisualTransformation()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it }
                    )
                    Text(stringResource(R.string.remember_me))
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (username.isBlank() || password.isBlank()) {
                            error = stringResource(R.string.login_error_invalid)
                            return@Button
                        }
                        isLoading = true
                        error = null
                        performLogin(username, password, rememberMe, onLoginSuccess) {
                            isLoading = false
                            error = it
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.login_button))
                    }
                }
            }
        }
    }
}

private fun performLogin(
    username: String,
    password: String,
    rememberMe: Boolean,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    CoroutineScope(androidx.lifecycle.lifecycleScope.coroutineContext).launch {
        try {
            val response = withContext(Dispatchers.IO) {
                PhoThuTawApiProvider.getApi().login(LoginRequest(username, password))
            }

            if (response.isSuccessful) {
                response.body()?.let { body ->
                    if (body.ok && body.token != null) {
                        TokenStore.saveToken(body.token!!)
                        if (rememberMe) {
                            TokenStore.saveCredentials(username, password)
                        } else {
                            TokenStore.clearCredentials()
                        }
                        withContext(Dispatchers.Main) {
                            onSuccess()
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            onError(body.error ?: "Login failed")
                        }
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    onError("Server error: ${response.code()}")
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                onError("Network error: ${e.message}")
            }
        }
    }
}

// ==================== Home Screen ====================

@Composable
fun HomeScreen(viewModel: MainViewModel, onNavigate: (Screen) -> Unit) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Mix, 1 = Single
    val tabs = listOf(stringResource(R.string.tab_mix), stringResource(R.string.tab_single))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { viewModel.retryFetch() }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Refresh,
                            contentDescription = "Refresh"
                        )
                    }
                    IconButton(onClick = { onNavigate(Screen.History) }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.History,
                            contentDescription = "History"
                        )
                    }
                    IconButton(onClick = { onNavigate(Screen.Wallet) }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.AccountBalanceWallet,
                            contentDescription = "Wallet"
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (viewModel.selectedBets.isNotEmpty()) {
                BetSlipBar(viewModel = viewModel)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab Row
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                onTabSelected = { index ->
                    selectedTab = index
                    viewModel.setBetType(if (index == 0) BetType.MIX else BetType.SINGLE)
                },
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                indicatorColor = MaterialTheme.colorScheme.primary,
                dividerColor = MaterialTheme.colorScheme.outlineVariant
            ) { tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { },
                    text = { Text(text = title, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            // Content
            if (viewModel.isLoading && viewModel.matches.isEmpty()) {
                LoadingIndicator()
            } else if (viewModel.error != null && viewModel.matches.isEmpty()) {
                ErrorView(message = viewModel.error!!, onRetry = { viewModel.retryFetch() })
            } else {
                MatchListScreen(
                    matches = viewModel.matches,
                    selectedTab = selectedTab,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun LoadingIndicator() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.material3.CircularProgressIndicator()
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        Text("Loading matches…")
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}

@Composable
fun MatchListScreen(
    matches: List<Match>,
    selectedTab: Int,
    viewModel: MainViewModel
) {
    // Group by league
    val grouped = matches.groupBy { it.league }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp)
    ) {
        grouped.forEach { (league, leagueMatches) ->
            item {
                LeagueHeader(leagueName = league)
            }
            items(leagueMatches) { match ->
                MatchCard(
                    match = match,
                    betType = if (selectedTab == 0) BetType.MIX else BetType.SINGLE,
                    isSelected = { side -> viewModel.isSelected(match, side) },
                    onSelect = { side, odds, price -> viewModel.toggleBet(match, side, odds, price) }
                )
            }
        }
    }
}

@Composable
fun LeagueHeader(leagueName: String) {
    Text(
        text = leagueName,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 4.dp)
    )
}

@Composable
fun MatchCard(
    match: Match,
    betType: BetType,
    isSelected: (BetSide) -> Boolean,
    onSelect: (BetSide, Double, Int) -> Unit
) {
    val timeText = if (match.time.isNotBlank()) match.time else formatTime(match.startTime)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.foundation.layout.CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (match.finished) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Time and status row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timeText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (match.finished) {
                    Text(
                        text = "FT ${match.homeScore} - ${match.awayScore}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = stringResource(R.string.match_status_open),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            // Teams row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home team
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = match.home,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    match.homeMy?.let {
                        Text(text = it, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Center: Handicap & Over/Under
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    // Handicap
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "HDP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
                        HandicapBadge(
                            text = match.handicapText,
                            isHomeUpper = match.isHomeUpper,
                            selected = isSelected(if (match.isHomeUpper) BetSide.HOME else BetSide.AWAY),
                            onClick = { onSelect(if (match.isHomeUpper) BetSide.HOME else BetSide.AWAY, match.odds, match.price) }
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatPrice(match.price),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (match.price >= 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))

                    // Over/Under
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "O/U", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
                        HandicapBadge(
                            text = match.overUnderLabel.toString(),
                            isHomeUpper = false,
                            selected = isSelected(BetSide.OVER),
                            onClick = { onSelect(BetSide.OVER, match.overUnderLabel, match.overUnderPrice) }
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatPrice(match.overUnderPrice),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (match.overUnderPrice >= 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
                        HandicapBadge(
                            text = match.overUnderLabel.toString(),
                            isHomeUpper = false,
                            selected = isSelected(BetSide.UNDER),
                            onClick = { onSelect(BetSide.UNDER, match.overUnderLabel, match.overUnderPrice) }
                        )
                    }
                }

                // Away team
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = match.away,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start
                    )
                    match.awayMy?.let {
                        Text(text = it, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Start)
                    }
                }
            }
        }
    }
}

@Composable
fun HandicapBadge(
    text: String,
    isHomeUpper: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else if (text.startsWith("+") || text.startsWith("-")) {
        if (text.startsWith("-")) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }

    val textColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    androidx.compose.material3.Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = textColor,
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(8.dp)
            )
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .wrapContentWidth(Alignment.CenterHorizontally)
    )
}

private fun formatPrice(price: Int): String {
    return if (price >= 0) "+$price" else price.toString()
}

private fun formatTime(isoTime: String): String {
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        format.timeZone = java.util.TimeZone.getTimeZone("UTC")
        val date = format.parse(isoTime)
        val outputFormat = SimpleDateFormat("dd-MM-yyyy hh:mm a", Locale.US)
        outputFormat.timeZone = java.util.TimeZone.getDefault()
        outputFormat.format(date)
    } catch (e: Exception) {
        isoTime
    }
}

// ==================== Bet Slip Bar ====================

@Composable
fun BetSlipBar(viewModel: MainViewModel) {
    val betType = viewModel.betType
    val combinedOdds = viewModel.combinedOdds
    val potentialPayout = viewModel.potentialPayout
    val stake = viewModel.stake

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .padding(bottom = 8.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Selected bets count and combined odds
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${viewModel.selectedBets.size} selection(s)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Combined: ${"%.2f".format(combinedOdds)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Commission info
            Text(
                text = if (betType == BetType.MIX) {
                    stringResource(R.string.slip_mix_commission)
                } else {
                    // Single commission depends on match
                    stringResource(R.string.slip_single_commission_small)
                },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Stake input and payout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = stake.toString(),
                    onValueChange = { viewModel.setStake(it.toLongOrNull() ?: 0L) },
                    label = { Text(stringResource(R.string.slip_stake_hint)) },
                    modifier = Modifier.width(100.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.slip_potential_payout),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Ks ${formatNumber(potentialPayout)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.clearAllBets() },
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                ) {
                    Text(stringResource(R.string.slip_clear_all), fontSize = 12.sp)
                }
                Button(
                    onClick = { /* place bet */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.slip_place_bet), fontSize = 12.sp)
                }
            }
        }
    }
}

private fun formatNumber(num: Long): String {
    return java.text.NumberFormat.getNumberInstance(Locale.US).format(num)
}

// ==================== History Screen ====================

@Composable
fun HistoryScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val filter = viewModel.historyFilter
    val filteredBets = viewModel.mockHistory.filter { bet ->
        when (filter) {
            HistoryFilter.All -> true
            HistoryFilter.Pending -> bet.status == BetStatus.PENDING
            HistoryFilter.Won -> bet.status == BetStatus.WON
            HistoryFilter.Lost -> bet.status == BetStatus.LOST
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.history_title)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(androidx.compose.material.icons.Icons.Filled.ArrowBack, "") } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    ExposedDropdownMenuBox(
                        modifier = Modifier.padding(end = 8.dp)
                    ) { expanded, onExpandedChange ->
                        val selectedText = when (filter) {
                            HistoryFilter.All -> stringResource(R.string.history_filter_all)
                            HistoryFilter.Pending -> stringResource(R.string.history_filter_pending)
                            HistoryFilter.Won -> stringResource(R.string.history_filter_won)
                            HistoryFilter.Lost -> stringResource(R.string.history_filter_lost)
                        }
                        androidx.compose.material3.MenuAnchor(
                            expanded = expanded,
                            onClick = onExpandedChange
                        ) {
                            Text(text = selectedText, modifier = Modifier.padding(16.dp))
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { onExpandedChange(false) }
                        ) {
                            listOf(HistoryFilter.All, HistoryFilter.Pending, HistoryFilter.Won, HistoryFilter.Lost).forEach { f ->
                                val text = when (f) {
                                    HistoryFilter.All -> stringResource(R.string.history_filter_all)
                                    HistoryFilter.Pending -> stringResource(R.string.history_filter_pending)
                                    HistoryFilter.Won -> stringResource(R.string.history_filter_won)
                                    HistoryFilter.Lost -> stringResource(R.string.history_filter_lost)
                                }
                                DropdownMenuItem(
                                    text = { Text(text) },
                                    onClick = { viewModel.setHistoryFilter(f); onExpandedChange(false) }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (filteredBets.isEmpty()) {
            EmptyState(text = stringResource(R.string.history_empty))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredBets) { bet ->
                    BetHistoryCard(bet = bet)
                }
            }
        }
    }
}

@Composable
fun BetHistoryCard(bet: Bet) {
    val statusColor = when (bet.status) {
        BetStatus.WON -> MaterialTheme.colorScheme.tertiary
        BetStatus.LOST -> MaterialTheme.colorScheme.error
        BetStatus.PENDING -> MaterialTheme.colorScheme.primary
        BetStatus.VOID -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.foundation.layout.CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = bet.league, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = formatDate(bet.timestamp), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Text(text = "${bet.home} vs ${bet.away}", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${bet.side.name} @ ${formatPrice(bet.price)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (bet.payout != null && bet.payout!! > 0) "+Ks ${formatNumber(bet.payout!!)}" else "-Ks ${formatNumber(bet.stake)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = bet.status.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
        }
    }
}

// ==================== Wallet Screen ====================

@Composable
fun WalletScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val filter = viewModel.walletFilter
    val filteredWallet = viewModel.mockWallet.filter { entry ->
        when (filter) {
            WalletFilter.All -> true
            WalletFilter.Credit -> entry.amount > 0
            WalletFilter.Debit -> entry.amount < 0
        }
    }

    val balance = viewModel.mockWallet.sumOf { it.amount }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.wallet_title)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(androidx.compose.material.icons.Icons.Filled.ArrowBack, "") } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    ExposedDropdownMenuBox(modifier = Modifier.padding(end = 8.dp)) { expanded, onExpandedChange ->
                        val selectedText = when (filter) {
                            WalletFilter.All -> stringResource(R.string.wallet_filter_all)
                            WalletFilter.Credit -> stringResource(R.string.wallet_filter_credit)
                            WalletFilter.Debit -> stringResource(R.string.wallet_filter_debit)
                        }
                        androidx.compose.material3.MenuAnchor(
                            expanded = expanded,
                            onClick = onExpandedChange
                        ) {
                            Text(text = selectedText, modifier = Modifier.padding(16.dp))
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { onExpandedChange(false) }
                        ) {
                            listOf(WalletFilter.All, WalletFilter.Credit, WalletFilter.Debit).forEach { f ->
                                val text = when (f) {
                                    WalletFilter.All -> stringResource(R.string.wallet_filter_all)
                                    WalletFilter.Credit -> stringResource(R.string.wallet_filter_credit)
                                    WalletFilter.Debit -> stringResource(R.string.wallet_filter_debit)
                                }
                                DropdownMenuItem(
                                    text = { Text(text) },
                                    onClick = { viewModel.setWalletFilter(f); onExpandedChange(false) }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            // Balance Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = stringResource(R.string.wallet_balance), fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        text = "Ks ${formatNumber(balance)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Transactions
            Text(
                text = stringResource(R.string.wallet_entries),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp, 8.dp)
            )

            if (filteredWallet.isEmpty()) {
                EmptyState(text = stringResource(R.string.wallet_empty), modifier = Modifier.fillMaxSize())
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredWallet) { entry ->
                        WalletEntryCard(entry = entry)
                    }
                }
            }
        }
    }
}

@Composable
fun WalletEntryCard(entry: MainViewModel.WalletEntry) {
    val isCredit = entry.amount > 0
    val amountColor = if (isCredit) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
    val amountPrefix = if (isCredit) "+" else ""

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.foundation.layout.CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = entry.note, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(
                    text = "${amountPrefix}Ks ${formatNumber(entry.amount.absoluteValue)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "${entry.type} by ${entry.by}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = entry.date, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun EmptyState(text: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = androidx.compose.material.icons.Icons.Filled.Inbox,
            contentDescription = "",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        Text(text = text, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp, textAlign = TextAlign.Center)
    }
}