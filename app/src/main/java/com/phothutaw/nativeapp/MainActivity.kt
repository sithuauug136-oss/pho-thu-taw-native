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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.icons.filled.WbSunny
import androidx.compose.material3.icons.filled.DarkMode
import androidx.compose.material3.icons.filled.Logout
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
import androidx.compose.ui.text.input.KeyboardType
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
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.rememberInfiniteTransition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

@Composable
fun App() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentScreen = remember { mutableStateOf(Screen.Login) }
    val userToken = remember { mutableStateOf<String?>(null) }
    val userCredit = remember { mutableStateOf(0L) }
    val matches = remember { mutableStateListOf<Match>() }
    val marqueeText = remember { mutableStateOf<String?>(null) }
    val isLoading = remember { mutableStateOf(false) }
    val showPassword = remember { mutableStateOf(false) }
    val username = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val loginError = remember { mutableStateOf<String?>(null) }
    val drawerOpen = remember { mutableStateOf(false) }
    val darkMode = remember { mutableStateOf(false) }

    // Retry helper for network calls
    suspend fun <T> withRetry(attempts: Int = 3, block: suspend () -> T): T {
        var lastException: Exception? = null
        repeat(attempts) { attempt ->
            try {
                return block()
            } catch (e: Exception) {
                lastException = e
                val isRetriable = when (e) {
                    is IOException, is ConnectException, is SocketTimeoutException, is UnknownHostException -> true
                    else -> e.message?.contains("502") == true || e.message?.contains("503") == true || e.message?.contains("504") == true
                }
                if (!isRetriable || attempt == attempts - 1) throw e
                val delayMs = (500 * (attempt + 1)).toLong()
                try { Thread.sleep(delayMs) } catch (_: InterruptedException) { Thread.currentThread().interrupt() }
            }
        }
        throw lastException!!
    }

    // Load matches with retries
    suspend fun loadMatches(): List<Match> {
        return withRetry {
            val response = PhoThuTawApiProvider.getApi().getMatches()
            response.all?.matches?.map { it.toMatch() } ?: emptyList()
        }
    }

    // Fetch balance
    suspend fun fetchBalance(token: String): Long {
        return withRetry {
            val response = PhoThuTawApiProvider.getApi().me("Bearer $token")
            response.credit ?: 0L
        }
    }

    // Login with retries
    suspend fun doLogin(user: String, pass: String): LoginResponse {
        return withRetry {
            PhoThuTawApiProvider.getApi().login(LoginRequest(user, pass))
        }
    }

    // Push bets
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

    // Change password (not in API yet)
    suspend fun changePasswordApi(token: String, oldPass: String, newPass: String): MeResponse {
        return withRetry {
            MeResponse(ok = true)
        }
    }

    // Load remote config
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val config = PhoThuTawApiProvider.getApi().getConfig()
                if (config.marquee != null) marqueeText.value = config.marquee
            } catch (e: Exception) {
                Log.e("PhoThuTaw", "Failed to load config", e)
            }
        }
    }

    // Auto-login
    LaunchedEffect(Unit) {
        scope.launch {
            val token = TokenStore.getToken(context)
            if (token != null) {
                userToken.value = token
                try {
                    val matchList = loadMatches()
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

    // Dark mode observer
    LaunchedEffect(Unit) {
        val observer = object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                val nightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                darkMode.value = nightMode == Configuration.UI_MODE_NIGHT_YES
            }
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(observer)
    }

    // Theme colors
    val isDark = darkMode.value || isSystemInDarkTheme
    val bgColor = if (isDark) Color(0xFF1A1A2E) else Color(0xFFF5F5F5)
    val cardBg = if (isDark) Color(0xFF16213E) else Color.White
    val textColor = if (isDark) Color.White else Color.Black
    val accentColor = Color(0xFFE11D2E)
    val accentLight = Color(0xFFFF6B6B)
    val mutedText = if (isDark) Color(0xFFB0B0B0) else Color(0xFF666666)
    val dividerColor = if (isDark) Color(0xFF333333) else Color(0xFFE0E0E0)

    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {
        // Screen content
        when (currentScreen.value) {
            is Screen.Login -> LoginScreen(
                onLogin = { user, pass ->
                    isLoading.value = true
                    loginError.value = null
                    scope.launch {
                        try {
                            val resp = doLogin(user, pass)
                            if (resp.token != null) {
                                userToken.value = resp.token
                                TokenStore.saveToken(context, resp.token!!)
                                val matchList = loadMatches()
                                matches.clear()
                                matches.addAll(matchList)
                                userCredit.value = fetchBalance(resp.token!!)
                                currentScreen.value = Screen.Matches
                            } else {
                                loginError.value = resp.message ?: "Login failed"
                            }
                        } catch (e: Exception) {
                            loginError.value = "Connection error: ${e.message}"
                        } finally {
                            isLoading.value = false
                        }
                    }
                },
                username = username,
                password = password,
                showPassword = showPassword,
                onShowPasswordToggle = { showPassword.value = !showPassword.value },
                error = loginError.value,
                isLoading = isLoading.value,
                onToggleDark = { darkMode.value = !darkMode.value },
                isDark = darkMode.value,
                bgColor = bgColor,
                cardBg = cardBg,
                textColor = textColor,
                accentColor = accentColor,
                accentLight = accentLight,
                mutedText = mutedText,
            )
            is Screen.Matches -> MatchesScreen(
                matches = matches,
                userCredit = userCredit.value,
                marqueeText = marqueeText.value,
                onLogout = {
                    TokenStore.clearToken(context)
                    userToken.value = null
                    matches.clear()
                    userCredit.value = 0
                    currentScreen.value = Screen.Login
                },
                onNavigate = { currentScreen.value = it },
                onRefresh = {
                    userToken.value?.let { token ->
                        scope.launch {
                            try {
                                val matchList = loadMatches()
                                matches.clear()
                                matches.addAll(matchList)
                                userCredit.value = fetchBalance(token)
                            } catch (e: Exception) {
                                Log.e("PhoThuTaw", "Refresh failed", e)
                            }
                        }
                    }
                },
                drawerOpen = drawerOpen,
                onDrawerToggle = { drawerOpen.value = !drawerOpen.value },
                onToggleDark = { darkMode.value = !darkMode.value },
                isDark = darkMode.value,
                bgColor = bgColor,
                cardBg = cardBg,
                textColor = textColor,
                accentColor = accentColor,
                accentLight = accentLight,
                mutedText = mutedText,
                dividerColor = dividerColor,
            )
            is Screen.Results -> PlaceholderScreen(
                title = "Results",
                onBack = { currentScreen.value = Screen.Matches },
                drawerOpen = drawerOpen,
                onDrawerToggle = { drawerOpen.value = !drawerOpen.value },
                onToggleDark = { darkMode.value = !darkMode.value },
                isDark = darkMode.value,
                bgColor = bgColor,
                cardBg = cardBg,
                textColor = textColor,
                accentColor = accentColor,
                mutedText = mutedText,
            )
            is Screen.Wallet -> PlaceholderScreen(
                title = "Wallet",
                onBack = { currentScreen.value = Screen.Matches },
                drawerOpen = drawerOpen,
                onDrawerToggle = { drawerOpen.value = !drawerOpen.value },
                onToggleDark = { darkMode.value = !darkMode.value },
                isDark = darkMode.value,
                bgColor = bgColor,
                cardBg = cardBg,
                textColor = textColor,
                accentColor = accentColor,
                mutedText = mutedText,
            )
            is Screen.Rules -> PlaceholderScreen(
                title = "Rules",
                onBack = { currentScreen.value = Screen.Matches },
                drawerOpen = drawerOpen,
                onDrawerToggle = { drawerOpen.value = !drawerOpen.value },
                onToggleDark = { darkMode.value = !darkMode.value },
                isDark = darkMode.value,
                bgColor = bgColor,
                cardBg = cardBg,
                textColor = textColor,
                accentColor = accentColor,
                mutedText = mutedText,
            )
            is Screen.OddsGuide -> PlaceholderScreen(
                title = "Odds Guide",
                onBack = { currentScreen.value = Screen.Matches },
                drawerOpen = drawerOpen,
                onDrawerToggle = { drawerOpen.value = !drawerOpen.value },
                onToggleDark = { darkMode.value = !darkMode.value },
                isDark = darkMode.value,
                bgColor = bgColor,
                cardBg = cardBg,
                textColor = textColor,
                accentColor = accentColor,
                mutedText = mutedText,
            )
            is Screen.ChangePassword -> PlaceholderScreen(
                title = "Change Password",
                onBack = { currentScreen.value = Screen.Matches },
                drawerOpen = drawerOpen,
                onDrawerToggle = { drawerOpen.value = !drawerOpen.value },
                onToggleDark = { darkMode.value = !darkMode.value },
                isDark = darkMode.value,
                bgColor = bgColor,
                cardBg = cardBg,
                textColor = textColor,
                accentColor = accentColor,
                mutedText = mutedText,
            )
        }

        // Drawer overlay
        if (drawerOpen.value) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x80000000))
                    .clickable { drawerOpen.value = false }
            ) {
                DrawerContent(
                    onNavigate = { screen ->
                        drawerOpen.value = false
                        currentScreen.value = screen
                    },
                    onToggleDark = { darkMode.value = !darkMode.value },
                    isDark = darkMode.value,
                    bgColor = cardBg,
                    textColor = textColor,
                    accentColor = accentColor,
                    mutedText = mutedText,
                    dividerColor = dividerColor,
                )
            }
        }
    }
}

// ==================== Login Screen ====================
@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    username: MutableState<String>,
    password: MutableState<String>,
    showPassword: MutableState<Boolean>,
    onShowPasswordToggle: () -> Unit,
    error: String?,
    isLoading: Boolean,
    onToggleDark: () -> Unit,
    isDark: Boolean,
    bgColor: Color,
    cardBg: Color,
    textColor: Color,
    accentColor: Color,
    accentLight: Color,
    mutedText: Color,
) {
    val context = LocalContext.current
    val anim = rememberInfiniteTransition(label = "marquee")
    val translateX by anim.animateFloat(
        initialValue = 0f,
        targetValue = 400f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "translate"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed background
        Image(
            painter = painterResource(id = com.phothutaw.nativeapp.R.drawable.bagan1),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Color(0xCC000000)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(androidx.compose.foundation.layout.PaddingValues(24.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo
            Image(
                painter = painterResource(id = com.phothutaw.nativeapp.R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier.size(120.dp)
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))

            // Tagline
            Text(
                text = "Pho Thu Taw",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = stringResource(id = com.phothutaw.nativeapp.R.string.app_tagline),
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, horizontal = 24.dp)
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(40.dp))

            // Login Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .width(360.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Sign In", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = textColor)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = username.value,
                        onValueChange = { username.value = it },
                        label = { Text("Username", color = mutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = dividerColor,
                            labelColor = mutedText
                        )
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = password.value,
                        onValueChange = { password.value = it },
                        label = { Text("Password", color = mutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (showPassword.value) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        trailingIcon = {
                            IconButton(onClick = onShowPasswordToggle) {
                                Icon(
                                    imageVector = if (showPassword.value) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = if (showPassword.value) "Hide password" else "Show password",
                                    tint = mutedText
                                )
                            }
                        },
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = dividerColor,
                            labelColor = mutedText
                        )
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                    error?.let {
                        Text(text = it, color = Color(0xFFFF4444), fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                    }

                    FilledButton(
                        onClick = { if (!isLoading) onLogin(username.value, password.value) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        enabled = !isLoading,
                        colors = ButtonDefaults.filledButtonColors(containerColor = accentColor)
                    ) {
                        if (isLoading) {
                            androidx.compose.material3.CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Sign In", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = onToggleDark) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Settings, contentDescription = null, tint = mutedText, modifier = Modifier.size(20.dp).padding(end = 8.dp))
                                Text(if (isDark) "Light Mode ☀️" else "Dark Mode 🌙", color = mutedText, fontSize = 14.sp)
                            }
                        }
                        TextButton(onClick = { /* Forgot password */ }) {
                            Text("Forgot Password?", color = accentColor, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==================== Matches Screen ====================
@Composable
fun MatchesScreen(
    matches: SnapshotStateList<Match>,
    userCredit: Long,
    marqueeText: String?,
    onLogout: () -> Unit,
    onNavigate: (Screen) -> Unit,
    onRefresh: () -> Unit,
    drawerOpen: MutableState<Boolean>,
    onDrawerToggle: () -> Unit,
    onToggleDark: () -> Unit,
    isDark: Boolean,
    bgColor: Color,
    cardBg: Color,
    textColor: Color,
    accentColor: Color,
    accentLight: Color,
    mutedText: Color,
    dividerColor: Color,
) {
    val scope = rememberCoroutineScope()
    val selectedBets = remember { mutableStateListOf<SelectedBet>() }
    val stake = remember { mutableStateOf("") }
    val betType = remember { mutableStateOf(BetType.MIX) }
    val isRefreshing = remember { mutableStateOf(false) }
    val showBetSlip = remember { mutableStateOf(selectedBets.isNotEmpty()) }

    // Seamless marquee
    val anim = rememberInfiniteTransition(label = "marquee")
    val translateX by anim.animateFloat(
        initialValue = 0f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "translate"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Top bar with marquee
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(accentColor),
            contentAlignment = Alignment.Center
        ) {
            marqueeText?.let { text ->
                val displayText = "$text   $text   $text"
                androidx.compose.foundation.layout.Box(modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = -(translateX % (displayText.length * 8f)) }
                ) {
                    Text(
                        text = displayText,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        overflow = TextOverflow.Visible,
                        maxLines = 1
                    )
                }
            }
        }

        // Toolbar
        TopAppBar(
            modifier = Modifier.fillMaxWidth(),
            title = { Text("Matches", color = textColor, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onDrawerToggle) {
                    Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = textColor)
                }
            },
            actions = {
                IconButton(onClick = onToggleDark) {
                    Icon(if (isDark) Icons.Filled.WbSunny else Icons.Filled.DarkMode, contentDescription = "Theme", tint = textColor)
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.Filled.Logout, contentDescription = "Logout", tint = textColor)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = cardBg)
        )

        // Credit bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(horizontal = 16.dp)
                .background(cardBg),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Credit: $userCredit Ks", color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                FilledButton(
                    onClick = { showBetSlip.value = true },
                    modifier = Modifier.width(100.dp).height(32.dp),
                    colors = ButtonDefaults.filledButtonColors(containerColor = accentColor)
                ) {
                    Text("Bet Slip (${selectedBets.size})", color = Color.White, fontSize = 12.sp)
                }
            }
        )

        // Bet type tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 16.dp)
                .background(cardBg)
        ) {
            BetTypeTab(text = "Mix", isSelected = betType.value == BetType.MIX, onClick = { betType.value = BetType.MIX }, accentColor = accentColor, textColor = textColor)
            BetTypeTab(text = "Single", isSelected = betType.value == BetType.SINGLE, onClick = { betType.value = BetType.SINGLE }, accentColor = accentColor, textColor = textColor)
        }

        // Match list
        androidx.compose.foundation.layout.Box(modifier = Modifier
            .fillMaxSize()
            .weight(1f)
            .background(bgColor)
        ) {
            if (matches.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        androidx.compose.material3.CircularProgressIndicator(color = accentColor)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                        Text("No matches", color = mutedText)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    matches.forEach { match ->
                        MatchCard(
                            match = match,
                            betType = betType.value,
                            selectedBets = selectedBets,
                            onToggle = { selBet, add ->
                                if (add) {
                                    if (betType.value == BetType.MIX) {
                                        if (selectedBets.size < 11) {
                                            selectedBets.add(selBet)
                                            showBetSlip.value = true
                                        }
                                    } else {
                                        // Single: only one per match
                                        val existing = selectedBets.firstOrNull { it.match.id == match.id }
                                        if (existing != null) {
                                            val idx = selectedBets.indexOf(existing)
                                            selectedBets[idx] = selBet
                                        } else {
                                            selectedBets.add(selBet)
                                            showBetSlip.value = true
                                        }
                                    }
                                } else {
                                    selectedBets.remove(selBet)
                                    if (selectedBets.isEmpty()) showBetSlip.value = false
                                }
                            },
                            cardBg = cardBg,
                            textColor = textColor,
                            accentColor = accentColor,
                            accentLight = accentLight,
                            mutedText = mutedText,
                            dividerColor = dividerColor,
                        )
                    }
                }
            }
        }

        // Bet slip bar
        if (showBetSlip.value && selectedBets.isNotEmpty()) {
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
                                        side = BetSide.OVER,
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
                                    showBetSlip.value = false
                                }
                            } catch (e: Exception) {
                                Log.e("PhoThuTaw", "Place bet failed", e)
                            } finally {
                                isLoading.value = false
                            }
                        }
                    }
                },
                onClose = { showBetSlip.value = false },
                accentColor = accentColor,
                accentLight = accentLight,
                textColor = textColor,
                cardBg = cardBg,
            )
        }
    }
}

@Composable
fun BetTypeTab(text: String, isSelected: Boolean, onClick: () -> Unit, accentColor: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .height(48.dp)
            .clickable { onClick() }
            .background(if (isSelected) accentColor else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (isSelected) Color.White else textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

// ==================== Match Card ====================
@Composable
fun MatchCard(
    match: Match,
    betType: BetType,
    selectedBets: SnapshotStateList<SelectedBet>,
    onToggle: (SelectedBet, Boolean) -> Unit,
    cardBg: Color,
    textColor: Color,
    accentColor: Color,
    accentLight: Color,
    mutedText: Color,
    dividerColor: Color,
) {
    val isSelected = remember { mutableStateOf(false) }
    val selectedOption = remember { mutableStateOf<BetSide?>(null) }

    val alreadySelected = selectedBets.any { it.match.id == match.id && it.type == betType }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = 2.dp,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: League + Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(match.league, color = accentColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(match.time, color = mutedText, fontSize = 12.sp)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            // Teams
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(match.home, color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                }
                Text(match.status, color = mutedText, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f, fill = true).padding(horizontal = 16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(match.away, color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                }
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

            // Odds row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BetOptionButton(
                    text = "Over ${fmtGoals(match.goalTotal)}",
                    isSelected = alreadySelected && selectedBets.firstOrNull { it.match.id == match.id }?.goal == match.goalTotal && selectedBets.firstOrNull { it.match.id == match.id }?.type == BetType.MIX,
                    onClick = {
                        val selBet = SelectedBet(match, betType, match.goalTotal, match.goalTotalPrice)
                        onToggle(selBet, true)
                    },
                    accentColor = accentColor,
                    accentLight = accentLight,
                    textColor = textColor,
                    cardBg = cardBg,
                )
                BetOptionButton(
                    text = "Under ${fmtGoals(match.goalTotal)}",
                    isSelected = alreadySelected && selectedBets.firstOrNull { it.match.id == match.id }?.goal == match.goalTotal && selectedBets.firstOrNull { it.match.id == match.id }?.type == BetType.MIX,
                    onClick = {
                        val selBet = SelectedBet(match, betType, match.goalTotal, match.goalTotalPrice)
                        onToggle(selBet, true)
                    },
                    accentColor = accentColor,
                    accentLight = accentLight,
                    textColor = textColor,
                    cardBg = cardBg,
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            // Price row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(fmtPrice(match.goalTotalPrice), color = if (match.goalTotalPrice >= 0) Color(0xFF4CAF50) else Color(0xFFFF4444), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(fmtPrice(pickedPriceOU(match)), color = if (pickedPriceOU(match) >= 0) Color(0xFF4CAF50) else Color(0xFFFF4444), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun BetOptionButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    accentColor: Color,
    accentLight: Color,
    textColor: Color,
    cardBg: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(horizontal = 4.dp)
            .height(40.dp)
            .clickable { onClick() }
            .background(if (isSelected) accentColor else cardBg),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (isSelected) Color.White else textColor, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

// ==================== Bet Slip Bar ====================
@Composable
fun BetSlipBar(
    selectedBets: SnapshotStateList<SelectedBet>,
    stake: MutableState<String>,
    betType: MutableState<BetType>,
    onPlaceBet: () -> Unit,
    onClose: () -> Unit,
    accentColor: Color,
    accentLight: Color,
    textColor: Color,
    cardBg: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(cardBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Bet Slip (${selectedBets.size})", color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Mix: 15% commission", color = Color(0xFF888888), fontSize = 11.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = stake.value,
                    onValueChange = { stake.value = it },
                    label = { Text("Stake", color = Color(0xFF888888)) },
                    modifier = Modifier.width(120.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color(0xFF444444)
                    )
                )
                FilledButton(
                    onClick = onPlaceBet,
                    modifier = Modifier.width(80.dp).height(40.dp).padding(start = 8.dp),
                    colors = ButtonDefaults.filledButtonColors(containerColor = accentColor)
                ) {
                    Text("Place", color = Color.White, fontSize = 12.sp)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = textColor)
                }
            }
        }
    }
}

// ==================== Placeholder Screen ====================
@Composable
fun PlaceholderScreen(
    title: String,
    onBack: () -> Unit,
    drawerOpen: MutableState<Boolean>,
    onDrawerToggle: () -> Unit,
    onToggleDark: () -> Unit,
    isDark: Boolean,
    bgColor: Color,
    cardBg: Color,
    textColor: Color,
    accentColor: Color,
    mutedText: Color,
) {
    Column(modifier = Modifier.fillMaxSize().background(bgColor)) {
        TopAppBar(
            modifier = Modifier.fillMaxWidth(),
            title = { Text(title, color = textColor, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = textColor)
                }
            },
            actions = {
                IconButton(onClick = onDrawerToggle) {
                    Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = textColor)
                }
                IconButton(onClick = onToggleDark) {
                    Icon(if (isDark) Icons.Filled.WbSunny else Icons.Filled.DarkMode, contentDescription = "Theme", tint = textColor)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = cardBg)
        )
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("$title Screen - Coming Soon", color = mutedText, fontSize = 18.sp)
        }
    }
}

// ==================== Drawer Content ====================
@Composable
fun DrawerContent(
    onNavigate: (Screen) -> Unit,
    onToggleDark: () -> Unit,
    isDark: Boolean,
    bgColor: Color,
    textColor: Color,
    accentColor: Color,
    mutedText: Color,
    dividerColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.End
    ) {
        Box(
            modifier = Modifier
                .width(300.dp)
                .fillMaxHeight()
                .background(bgColor),
            contentAlignment = Alignment.TopStart
        ) {
            Column(modifier = Modifier.padding(24.dp, 16.dp, 24.dp, 24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Menu", color = textColor, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    IconButton(onClick = { /* close */ }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = textColor)
                    }
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))
                Divider(color = dividerColor)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                listOf(
                    "Matches" to Screen.Matches,
                    "Results" to Screen.Results,
                    "Wallet" to Screen.Wallet,
                    "Rules" to Screen.Rules,
                    "Odds Guide" to Screen.OddsGuide,
                    "Change Password" to Screen.ChangePassword,
                ).forEach { (label, screen) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { onNavigate(screen) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = textColor, fontSize = 16.sp)
                    }
                    Divider(color = dividerColor)
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { onToggleDark() }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isDark) "Light Mode ☀️" else "Dark Mode 🌙", color = textColor, fontSize = 16.sp)
                }
            }
        }
    }
}

// ==================== Data classes ====================
data class SelectedBet(
    val match: Match,
    val type: BetType,
    val goal: Double,
    val price: Int
)

sealed class Screen {
    object Login : Screen()
    object Matches : Screen()
    object Results : Screen()
    object Wallet : Screen()
    object Rules : Screen()
    object OddsGuide : Screen()
    object ChangePassword : Screen()
}

// ==================== Helpers ====================
fun fmtPrice(p: Int): String = if (p >= 0) "+$p" else "$p"
fun fmtGoals(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
fun pickedPriceOU(m: Match): Int {
    val canon = m.goalTotalPrice
    if (canon == 0) return 0
    return kotlin.math.round(-10000.0 / canon).toInt()
}
