package com.phothutaw.nativeapp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.TapGestureDetector
import androidx.compose.foundation.image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScroller
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardType
import androidx.compose.foundation.text.PasswordVisualTransformation
import androidx.compose.foundation.text.VisualTransformation
import androidx.compose.foundation.text.input.VisualTransformation
import androidx.compose.foundation.text.input.keyboardOptions
import androidx.compose.foundation.text.input.visualTransformation
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.ArrowBack
import androidx.compose.material3.icons.filled.ArrowForward
import androidx.compose.material3.icons.filled.Check
import androidx.compose.material3.icons.filled.Close
import androidx.compose.material3.icons.filled.ExpandLess
import androidx.compose.material3.icons.filled.ExpandMore
import androidx.compose.material3.icons.filled.Home
import androidx.compose.material3.icons.filled.Lock
import androidx.compose.material3.icons.filled.Menu
import androidx.compose.material3.icons.filled.Person
import androidx.compose.material3.icons.filled.Refresh
import androidx.compose.material3.icons.filled.Settings
import androidx.compose.material3.icons.filled.Visibility
import androidx.compose.material3.icons.filled.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toConnectivityManager
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.phothutaw.nativeapp.data.api.ApiConfig
import com.phothutaw.nativeapp.data.api.PhoThuTawApi
import com.phothutaw.nativeapp.data.api.PhoThuTawApiProvider
import com.phothutaw.nativeapp.data.model.Api555Response
import com.phothutaw.nativeapp.data.model.Bet
import com.phothutaw.nativeapp.data.model.BetCalculator
import com.phothutaw.nativeapp.data.model.BetSide
import com.phothutaw.nativeapp.data.model.BetType
import com.phothutaw.nativeapp.data.model.LoginRequest
import com.phothutaw.nativeapp.data.model.LoginResponse
import com.phothutaw.nativeapp.data.model.MatchesWrapper
import com.phothutaw.nativeapp.data.model.Match
import com.phothutaw.nativeapp.data.model.MeResponse
import com.phothutaw.nativeapp.data.model.PushRequest
import com.phothutaw.nativeapp.data.model.PushResponse
import com.phothutaw.nativeapp.data.model.RemoteConfig
import com.phothutaw.nativeapp.data.store.TokenStore
import com.phothutaw.nativeapp.data.api.ApiConfig
import com.phothutaw.nativeapp.data.api.PhoThuTawApi
import com.phothutaw.nativeapp.data.api.PhoThuTawApiProvider
import androidx.compose.material3.isSystemInDarkTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.DecimalFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
@ExperimentalComposeUiApi
fun App() {
    val context = LocalContext.current
    val isDarkTheme = remember { mutableStateOf(isSystemInDarkTheme) }
    val currentScreen = remember { mutableStateOf(Screen.Login) }
    val username = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val loginError = remember { mutableStateOf("") }
    val isLoading = remember { mutableStateOf(false) }
    val userToken = remember { mutableStateOf<String?>(null) }
    val userCredit = remember { mutableStateOf(0L) }
    val matches = remember { mutableStateListOf<Match>() }
    data class SelectedBet(
    val match: Match,
    val type: BetType,
    val goal: Double,
    val price: Int
)
val selectedBets = remember { mutableStateListOf<SelectedBet>() }
    val stake = remember { mutableStateOf("") }
    val betType = remember { mutableStateOf(BetType.MIX) }
    val showBetSlip = remember { mutableStateOf(false) }
    // oddsFormat removed - not in models
    val marqueeText = remember { mutableStateOf<String?>(null) }
    // commissionInfo removed - not in models
    val language = remember { mutableStateOf(Locale.getDefault().language) }
    val drawerOpen = remember { mutableStateOf(false) }
    val showPassword = remember { mutableStateOf(false) }
    val showChangePassword = remember { mutableStateOf(false) }
    val oldPassword = remember { mutableStateOf("") }
    val newPassword = remember { mutableStateOf("") }
    val confirmPassword = remember { mutableStateOf("") }
    val changePasswordError = remember { mutableStateOf("") }
    val changePasswordSuccess = remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val navController = remember { mutableStateOf<Screen>(Screen.Login) }

    // Retry helper
    suspend fun <T> withRetry(
        retries: Int = 3,
        delayMs: Long = 1000,
        block: suspend () -> T
    ): T {
        var lastException: Exception? = null
        repeat(retries + 1) { attempt ->
            try {
                return block()
            } catch (e: Exception) {
                lastException = e
                if (attempt < retries) {
                    val isNetworkError = e is ConnectException || e is SocketTimeoutException || e is UnknownHostException
                    if (!isNetworkError) throw e
                    Log.w("PhoThuTaw", "API call failed (attempt ${attempt + 1}/$retries): ${e.message}")
                    kotlinx.coroutines.delay(delayMs * (attempt + 1))
                }
            }
        }
        throw lastException!!
    }

    // API calls with retry
    suspend fun loadMatches(token: String): List<Match> {
        return withRetry {
            val response = PhoThuTawApiProvider.getApi().getMatches()
            response.all?.matches?.map { it.toMatch() } ?: emptyList()
        }
    }

    suspend fun fetchBalance(token: String): Long {
        return withRetry {
            val response = PhoThuTawApiProvider.getApi().me("Bearer $token")
            response.credit ?: 0L
        }
    }

    suspend fun doLogin(user: String, pass: String): LoginResponse {
        return withRetry {
            PhoThuTawApiProvider.getApi().login(LoginRequest(user, pass))
        }
    }

    suspend fun pushBets(token: String, betItems: List<Bet>): PushResponse {
        return withRetry {
            val request = PushRequest(
                credit = userCredit.value,
                bets = betItems,
                wallet = emptyList()
            )
            PhoThuTawApiProvider.getApi().push("Bearer $token", request)
        }
    }

    suspend fun changePasswordApi(token: String, oldPass: String, newPass: String): MeResponse {
        return withRetry {
            // Change password not implemented in API yet, return mock
            MeResponse(ok = true)
        }
    }

    // Load config
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val config = PhoThuTawApiProvider.getApi().getConfig().await()
                if (config.marqueeText != null) marqueeText.value = config.marqueeText
                if (config.commission != null) commissionInfo.value = config.commission
            } catch (e: Exception) {
                Log.e("PhoThuTaw", "Failed to load config", e)
            }
        }
    }

    // Load token
    LaunchedEffect(Unit) {
        TokenStore.getToken(context).thenAccept { token ->
            if (token != null) {
                userToken.value = token
                scope.launch {
                    try {
                        val matchList = loadMatches(token)
                        matches.clear()
                        matches.addAll(matchList)
                        userCredit.value = fetchBalance(token)
                        currentScreen.value = Screen.Matches
                    } catch (e: Exception) {
                        Log.e("PhoThuTaw", "Auto-login failed", e)
                        TokenStore.clearToken(context)
                    }
                }
            }
        }
    }

    // Screen composables
    @Composable
    fun LoginScreen() {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
            Image(
                painter = painterResource(id = R.drawable.bagan1),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.4f))
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Pho Thu Taw",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = stringResource(id = R.string.app_tagline),
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 8.dp,
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = Color(0xFF1E1E1E),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = stringResource(id = R.string.login_title),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                        OutlinedTextField(
                            value = username.value,
                            onValueChange = { username.value = it },
                            label = { Text(stringResource(id = R.string.username), color = Color.White.copy(alpha = 0.7f)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = Color(0xFFE11D2E),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                labelColor = Color.White.copy(alpha = 0.7f),
                                cursorColor = Color(0xFFE11D2E),
                                textColor = Color.White
                            )
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = password.value,
                            onValueChange = { password.value = it },
                            label = { Text(stringResource(id = R.string.password), color = Color.White.copy(alpha = 0.7f)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            visualTransformation = if (showPassword.value) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword.value = !showPassword.value }) {
                                    Icon(
                                        imageVector = if (showPassword.value) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = if (showPassword.value) "Hide password" else "Show password",
                                        tint = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            },
                            colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = Color(0xFFE11D2E),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                labelColor = Color.White.copy(alpha = 0.7f),
                                cursorColor = Color(0xFFE11D2E),
                                textColor = Color.White
                            )
                        )
                        if (loginError.value.isNotBlank()) {
                            Text(text = loginError.value, color = Color(0xFFFF6B6B), fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                        FilledButton(
                            onClick = {
                                if (isLoading.value) return@FilledButton
                                if (username.value.isBlank() || password.value.isBlank()) {
                                    loginError.value = stringResource(id = R.string.enter_credentials)
                                    return@FilledButton
                                }
                                isLoading.value = true
                                loginError.value = ""
                                scope.launch {
                                    try {
                                        val response = doLogin(username.value, password.value)
                                        if (response.success && response.token != null) {
                                            TokenStore.saveToken(context, response.token!!)
                                            userToken.value = response.token
                                            val wrapper = loadMatches(response.token!!)
                                            matches.clear()
                                            matches.addAll(wrapper.matches)
                                            userCredit.value = fetchBalance(response.token!!)
                                            currentScreen.value = Screen.Matches
                                        } else {
                                            loginError.value = response.message ?: stringResource(id = R.string.login_failed)
                                        }
                                    } catch (e: Exception) {
                                        loginError.value = stringResource(id = R.string.network_error)
                                        Log.e("PhoThuTaw", "Login failed", e)
                                    } finally {
                                        isLoading.value = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                                containerColor = Color(0xFFE11D2E),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isLoading.value) {
                                androidx.compose.material3.CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text(text = stringResource(id = R.string.login), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun MarqueeBar(text: String?) {
        text?.let { t ->
            val displayText = "$t    $t"
            val textPaint = androidx.compose.ui.text.TextPaint()
            textPaint.textSize = 14.dp.toPx()
            textPaint.typeface = androidx.compose.ui.text.font.Typeface.DEFAULT_BOLD
            val textWidthPx = textPaint.measureText(displayText)
            val containerWidthPx = remember { mutableStateOf(0f) }
            val offsetPx = remember { mutableStateOf(0f) }
            val infiniteTransition = rememberInfiniteTransition(label = "marquee")
            val animatedOffset by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = textWidthPx,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(
                        durationMillis = (textWidthPx / 30f * 1000).toLong(),
                        easing = androidx.compose.animation.core.LinearEasing
                    ),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Restart
                ),
                label = "marqueeOffset"
            )
            offsetPx.value = animatedOffset

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .background(Color(0xFFE11D2E))
                    .onSizeChanged { containerWidthPx.value = it.width.toFloat() }
                    .clip(RoundedCornerShape(0.dp))
            ) {
                Text(
                    text = AnnotatedString(displayText),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .offset(x = (containerWidthPx.value - animatedOffset).dp)
                        .wrapContentWidth()
                )
                Text(
                    text = AnnotatedString(displayText),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .offset(x = (containerWidthPx.value - animatedOffset + textWidthPx).dp)
                        .wrapContentWidth()
                )
            }
        }
    }

    @Composable
    fun MatchesView(
        matches: SnapshotStateList<Match>,
        selectedBets: SnapshotStateList<SelectedBet>,
        onToggle: (Match, BetType, Double, Int) -> Unit,
        onRefresh: () -> Unit,
        isLoading: Boolean
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            matches.forEach { match ->
                val isSelected = selectedBets.any { it.match.id == match.id }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .background(
                            if (isSelected) Color(0xFFE11D2E).copy(alpha = 0.1f) else Color.White,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onToggle(match, BetType.MIX, match.goal, match.goalTotalPrice) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${match.home} vs ${match.away}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = Color(0xFFE11D2E)
                                )
                            }
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Goal: ${fmtGoals(match.goal)}  Price: ${fmtPrice(match.goalTotalPrice)}",
                                fontSize = 14.sp,
                                color = Color.Black.copy(alpha = 0.7f)
                            )
                            Text(
                                text = match.time,
                                fontSize = 12.sp,
                                color = Color.Black.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
            if (matches.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Home, "No matches", tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Text("No matches available", color = Color.Gray, fontSize = 16.sp)
                    }
                }
            }
        }
    }

    @Composable
    fun BetSlipBar(
        selectedBets: SnapshotStateList<SelectedBet>,
        stake: MutableState<String>,
        betType: MutableState<BetType>,
        onPlaceBet: () -> Unit,
        onClear: () -> Unit,
        userCredit: Long,
        isLoading: Boolean
    ) {
        if (selectedBets.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Color(0xFF1E1E1E))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Bet Slip (${selectedBets.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Credit: ${userCredit} K", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = stake.value,
                            onValueChange = { stake.value = it },
                            label = { Text("Stake", color = Color.White.copy(alpha = 0.7f)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
                            colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = Color(0xFFE11D2E),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                labelColor = Color.White.copy(alpha = 0.7f),
                                cursorColor = Color(0xFFE11D2E),
                                textColor = Color.White
                            )
                        )
                        FilledButton(
                            onClick = { if (!isLoading) onPlaceBet() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                                containerColor = Color(0xFFE11D2E),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFFE11D2E).copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (isLoading) androidx.compose.material3.CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            else Text("Place Bet", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun MatchesScreen() {
        var isRefreshing by remember { mutableStateOf(false) }
        val refreshTrigger = remember { mutableStateOf(0) }

        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Pho Thu Taw", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFE11D2E), titleContentColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = { drawerOpen.value = true }) {
                        Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { refreshTrigger.value++ }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = Color.White)
                    }
                }
            )
            marqueeText.value?.let { MarqueeBar(it) }
            MatchesView(
                matches = matches,
                selectedBets = selectedBets,
                onToggle = { match, type, goal, price ->
                    val existingIndex = selectedBets.indexOfFirst { it.match.id == match.id }
                    if (existingIndex >= 0) {
                        selectedBets.removeAt(existingIndex)
                    } else {
                        selectedBets.add(SelectedBet(match, type, goal, price))
                    }
                },
                onRefresh = {
                    isRefreshing = true
                    userToken.value?.let { token ->
                        scope.launch {
                            try {
                                val matchList = loadMatches(token)
                                matches.clear()
                                matches.addAll(matchList)
                                userCredit.value = fetchBalance(token)
                            } catch (e: Exception) {
                                Log.e("PhoThuTaw", "Refresh failed", e)
                            } finally {
                                isRefreshing = false
                            }
                        }
                    }
                },
                isLoading = isRefreshing
            )
            BetSlipBar(
                selectedBets = selectedBets,
                stake = stake,
                betType = betType,
                onPlaceBet = {
                    userToken.value?.let { token ->
                        isLoading.value = true
                        val stakeAmount = stake.value.toLongOrNull() ?: 0L
                        scope.launch {
                            try {
                                val betItems = selectedBets.map { sb ->
                                    Bet(
                                        id = System.currentTimeMillis(),
                                        matchId = sb.match.id,
                                        league = sb.match.league,
                                        home = sb.match.home,
                                        away = sb.match.away,
                                        side = BetSide.OVER, // Simplified
                                        odds = sb.match.odds,
                                        price = sb.price,
                                        stake = stakeAmount,
                                        betType = sb.type
                                    )
                                }
                                val response = pushBets(token, betItems)
                                if (response.ok) {
                                    selectedBets.clear()
                                    stake.value = ""
                                    userCredit.value = fetchBalance(token)
                                } else {
                                    // Show error
                                }
                            } catch (e: Exception) {
                                Log.e("PhoThuTaw", "Place bet failed", e)
                            } finally {
                                isLoading.value = false
                            }
                        }
                    }
                },
                onClear = { selectedBets.clear() },
                userCredit = userCredit.value,
                isLoading = isLoading.value
            )
        }
    }

    @Composable
    fun ResultsScreen() {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Column {
                Text("Results", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Results screen - to be implemented", color = Color.White.copy(alpha = 0.5f))
            }
        }
    }

    @Composable
    fun WalletScreen() {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Column {
                Text("Wallet", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Credit: ${userCredit.value} K", fontSize = 18.sp, color = Color.White)
                Text("Wallet screen - to be implemented", color = Color.White.copy(alpha = 0.5f))
            }
        }
    }

    @Composable
    fun RulesScreen() {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Column {
                Text("Rules", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Rules screen - to be implemented", color = Color.White.copy(alpha = 0.5f))
            }
        }
    }

    @Composable
    fun OddsGuideScreen() {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Column {
                Text("Odds Guide", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Odds Guide screen - to be implemented", color = Color.White.copy(alpha = 0.5f))
            }
        }
    }

    @Composable
    fun ChangePasswordScreen() {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Column {
                Text("Change Password", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                OutlinedTextField(
                    value = oldPassword.value,
                    onValueChange = { oldPassword.value = it },
                    label = { Text("Old Password", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFFE11D2E),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        labelColor = Color.White.copy(alpha = 0.7f),
                        cursorColor = Color(0xFFE11D2E),
                        textColor = Color.White
                    )
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = newPassword.value,
                    onValueChange = { newPassword.value = it },
                    label = { Text("New Password", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFFE11D2E),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        labelColor = Color.White.copy(alpha = 0.7f),
                        cursorColor = Color(0xFFE11D2E),
                        textColor = Color.White
                    )
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = confirmPassword.value,
                    onValueChange = { confirmPassword.value = it },
                    label = { Text("Confirm Password", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFFE11D2E),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        labelColor = Color.White.copy(alpha = 0.7f),
                        cursorColor = Color(0xFFE11D2E),
                        textColor = Color.White
                    )
                )
                if (changePasswordError.value.isNotBlank()) {
                    Text(text = changePasswordError.value, color = Color(0xFFFF6B6B), fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                }
                if (changePasswordSuccess.value.isNotBlank()) {
                    Text(text = changePasswordSuccess.value, color = Color(0xFF4CAF50), fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                FilledButton(
                    onClick = {
                        userToken.value?.let { token ->
                            if (newPassword.value != confirmPassword.value) {
                                changePasswordError.value = "Passwords don't match"
                                return@FilledButton
                            }
                            isLoading.value = true
                            changePasswordError.value = ""
                            changePasswordSuccess.value = ""
                            scope.launch {
                                try {
                                    val request = Models.ChangePasswordRequest(oldPassword.value, newPassword.value)
                                    val response = changePasswordApi(token, request)
                                    if (response.success) {
                                        changePasswordSuccess.value = "Password changed successfully"
                                        oldPassword.value = ""
                                        newPassword.value = ""
                                        confirmPassword.value = ""
                                    } else {
                                        changePasswordError.value = response.message ?: "Failed to change password"
                                    }
                                } catch (e: Exception) {
                                    changePasswordError.value = "Network error"
                                } finally {
                                    isLoading.value = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                        containerColor = Color(0xFFE11D2E),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Change Password", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    @Composable
    fun DrawerContent(onClose: () -> Unit) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp).background(Color(0xFF1E1E1E))) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Menu", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            listOf(
                Pair("Matches", Screen.Matches),
                Pair("Results", Screen.Results),
                Pair("Wallet", Screen.Wallet),
                Pair("Rules", Screen.Rules),
                Pair("Odds Guide", Screen.OddsGuide),
                Pair("Change Password", Screen.ChangePassword)
            ).forEach { (title, screen) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable { currentScreen.value = screen; onClose() }
                        .padding(vertical = 8.dp)
                        .background(
                            if (currentScreen.value == screen) Color(0xFFE11D2E).copy(alpha = 0.2f) else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                ) {
                    Text(title, fontSize = 18.sp, color = Color.White, modifier = Modifier.padding(16.dp).fillMaxWidth())
                }
            }
        }
    }

    // Main UI
    Box(modifier = Modifier.fillMaxSize().background(if (isDarkTheme.value) Color(0xFF121212) else Color.White)) {
        when (currentScreen.value) {
            Screen.Login -> LoginScreen()
            Screen.Matches -> MatchesScreen()
            Screen.Results -> ResultsScreen()
            Screen.Wallet -> WalletScreen()
            Screen.Rules -> RulesScreen()
            Screen.OddsGuide -> OddsGuideScreen()
            Screen.ChangePassword -> ChangePasswordScreen()
        }
        if (drawerOpen.value) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { drawerOpen.value = false }
            ) {
                DrawerContent(onClose = { drawerOpen.value = false })
            }
        }
    }
}

// Helper functions
fun fmtPrice(p: Int): String = if (p >= 0) "+$p" else "$p"
fun fmtGoals(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

// Screen enum
enum class Screen {
    Login, Matches, Results, Wallet, Rules, OddsGuide, ChangePassword
}

import androidx.compose.ui.text.TextPaint
import androidx.compose.ui.text.font.Typeface

import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.rememberInfiniteTransition