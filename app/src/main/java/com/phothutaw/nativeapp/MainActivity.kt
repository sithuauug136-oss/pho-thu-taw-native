package com.phothutaw.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import androidx.datastore.preferences.PreferenceDataStoreFactory
import androidx.datastore.preferences.PreferencesSerializer
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import androidx.datastore.preferences.PreferenceDataStoreFactory
import androidx.datastore.preferences.PreferencesSerializer
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import androidx.datastore.preferences.PreferenceDataStoreFactory
import androidx.datastore.preferences.PreferencesSerializer
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import androidx.datastore.preferences.PreferenceDataStoreFactory
import androidx.datastore.preferences.PreferencesSerializer
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import androidx.datastore.preferences.PreferenceDataStoreFactory
import androidx.datastore.preferences.PreferencesSerializer
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import androidx.datastore.preferences.PreferenceDataStoreFactory
import androidx.datastore.preferences.PreferencesSerializer
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun App() {
    var screen by remember { mutableStateOf<Screen>(Screen.Login) }
    var token by remember { mutableStateOf<String?>(null) }
    var teamLang by remember { mutableStateOf("my") }

    when (screen) {
        Screen.Login -> LoginScreen(onLoginSuccess = { t ->
            token = t
            screen = Screen.Home
        })
        Screen.Home -> HomeScreen(
            token = token ?: "",
            teamLang = teamLang,
            onLogout = { token = null; screen = Screen.Login },
            onNavigate = { screen = it },
            onOpenDetail = { m -> /* detail logic */ }
        )
        Screen.History -> HistoryScreen(onBack = { screen = Screen.Home })
        Screen.Wallet -> WalletScreen(onBack = { screen = Screen.Home })
        Screen.Results -> ResultsScreen(onBack = { screen = Screen.Home })
        Screen.Rules -> RulesScreen(onBack = { screen = Screen.Home })
        Screen.Detail -> DetailScreen(match = Match(id=0, league="", home="", away="", time="", startTime="", odds=0.0, price=0, homeUpper=false, goalTotal=0.0, goalTotalPrice=0, highTax=false, finished=false), onBack = { screen = Screen.Home })
        Screen.Odds -> OddsScreen(onBack = { screen = Screen.Home })
        Screen.ChangePw -> ChangePwScreen(token = "", onBack = { screen = Screen.Home })
        Screen.Lang -> LangScreen(onBack = { screen = Screen.Home })
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

enum class Screen { Login, Home, History, Wallet, Results, Rules, Detail, Odds, ChangePw, Lang }
enum class ViewMode { Menu, Matches }

// ==================== Data Models ====================

@Serializable
data class Match(
    val id: Long,
    val league: String,
    val home: String,
    val away: String,
    val time: String,
    val startTime: String,
    val odds: Double,
    val price: Int,
    val homeUpper: Boolean,
    val goalTotal: Double,
    val goalTotalPrice: Int,
    val highTax: Boolean,
    val finished: Boolean,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val homeMy: String? = null,
    val awayMy: String? = null
) {
    val big: Boolean = highTax
    fun teamName(side: String, lang: String): String = when (side) {
        "home" -> if (lang == "my" && homeMy != null) homeMy!! else home
        "away" -> if (lang == "my" && awayMy != null) awayMy!! else away
        else -> ""
    }
}

@Serializable
data class SelectedBet(
    val matchId: Long,
    val side: BetSide,
    val odds: Double,
    val price: Int,
    val match: Match
)

enum class BetSide { HOME, AWAY, OVER, UNDER }
enum class BetType { MIX, SINGLE }
enum class BetStatus { PENDING, WON, LOST, VOID }

@Serializable
data class Bet(
    val id: Long,
    val matchId: Long,
    val league: String,
    val home: String,
    val away: String,
    val side: BetSide,
    val odds: Double,
    val price: Int,
    val stake: Long,
    val betType: BetType,
    val timestamp: Long = System.currentTimeMillis(),
    val status: BetStatus = BetStatus.PENDING,
    val result: String? = null,
    val payout: Long? = null
)

@Serializable
data class WalletEntry(
    val id: Long,
    val user: String,
    val by: String,
    val amount: Long,
    val type: String,
    val note: String,
    val date: String
)

// API Models
@Serializable
data class LoginRequest(val username: String, val password: String)
@Serializable
data class LoginResponse(val ok: Boolean, val token: String? = null, val credit: Long? = null, val role: String? = null, val username: String? = null, val error: String? = null)
@Serializable
data class MeResponse(val ok: Boolean, val username: String? = null, val role: String? = null, val credit: Long? = null, val bets: List<Bet>? = null, val wallet: List<WalletEntry>? = null, val error: String? = null)
@Serializable
data class PushRequest(val credit: Long, val bets: List<Bet>, val wallet: List<WalletEntry>)
@Serializable
data class PushResponse(val ok: Boolean, val credit: Long? = null, val bets: Int? = null, val wallet: Int? = null, val error: String? = null)
@Serializable
data class MatchesWrapper(val matches: List<Match>? = null)
@Serializable
data class Api555Response(val all: MatchesWrapper? = null, val singlebet: MatchesWrapper? = null, val livedata: MatchesWrapper? = null)

// ==================== API ====================

interface PhoThuTawApi {
    @retrofit2.http.GET("api555")
    suspend fun getMatches(): Api555Response

    @retrofit2.http.POST("api/auth/login")
    suspend fun login(@retrofit2.http.Body request: LoginRequest): LoginResponse

    @retrofit2.http.GET("api/me")
    suspend fun me(@retrofit2.http.Header("Authorization") authHeader: String): MeResponse

    @retrofit2.http.POST("api/push")
    suspend fun push(
        @retrofit2.http.Header("Authorization") authHeader: String,
        @retrofit2.http.Body request: PushRequest
    ): PushResponse
}

object PhoThuTawApiProvider {
    private const val CONNECT_TIMEOUT_SECONDS = 10L
    private const val READ_TIMEOUT_SECONDS = 60L
    private const val WRITE_TIMEOUT_SECONDS = 60L

    private var INSTANCE: PhoThuTawApi? = null

    fun getApi(): PhoThuTawApi {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: buildApi().also { INSTANCE = it }
        }
    }

    private fun buildApi(): PhoThuTawApi {
        val clientBuilder = OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)

        if (true) { // test build: always BASIC logging (BuildConfig generation off)
            val logging = HttpLoggingInterceptor()
            logging.level = HttpLoggingInterceptor.Level.BASIC
            clientBuilder.addInterceptor(logging)
        }

        val client = clientBuilder.build()

        val json = Json {
            ignoreUnknownKeys = true
            allowSpecialFloatingPointValues = true
            coerceInputValues = true
        }

        return Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(PhoThuTawApi::class.java)
    }
}

object ApiConfig {
    const val BASE_URL = "https://pho-thu-taw.onrender.com/"
    const val API_555 = "api555"
    const val AUTH_LOGIN = "api/auth/login"
    const val ME = "api/me"
    const val PUSH = "api/push"
}

object BuildConfig {
    const val DEBUG = true
}

// ==================== Bet Calculator ====================

object BetCalculator {
    fun hkToDec(price: Int): Double {
        val hk = price / 100.0
        return if (hk >= 0) 1.0 + hk else 1.0 + 100.0 / kotlin.math.abs(hk)
    }

    fun mixNetOdds(picksOdds: List<Double>): Double {
        var combined = 1.0
        for (odds in picksOdds) combined *= odds
        return combined * 0.85
    }

    fun singleNetOdd(decimalOdds: Double, isBig: Boolean): Double {
        val commission = if (isBig) 0.05 else 0.03
        return decimalOdds * (1.0 - commission)
    }

    fun calculateMixPayout(stake: Long, decimalOdds: List<Double>): Long {
        val netOdds = mixNetOdds(picksOdds = decimalOdds)
        return (stake * netOdds).roundToLong()
    }

    fun calculateSinglePayout(stake: Long, decimalOdds: Double, isBig: Boolean): Long {
        val netOdds = singleNetOdd(decimalOdds, isBig)
        return (stake * netOdds).roundToLong()
    }
}

// ==================== Token Store ====================

class TokenStore private constructor(
    private val dataStore: androidx.datastore.preferences.PreferencesDataStore
) {
    private val TOKEN_KEY = androidx.datastore.preferences.core.stringPreferencesKey("auth_token")
    private val USERNAME_KEY = androidx.datastore.preferences.core.stringPreferencesKey("remember_username")
    private val PASSWORD_KEY = androidx.datastore.preferences.core.stringPreferencesKey("remember_password")
    private val REMEMBER_ME_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("remember_me")

    suspend fun saveToken(token: String) { dataStore.edit { it[TOKEN_KEY] = token } }
    suspend fun getToken(): String? = dataStore.data.first()[TOKEN_KEY]
    suspend fun saveCredentials(username: String, password: String) {
        dataStore.edit { it[USERNAME_KEY] = username; it[PASSWORD_KEY] = password; it[REMEMBER_ME_KEY] = true }
    }
    suspend fun getSavedUsername(): String? = dataStore.data.first()[USERNAME_KEY]
    suspend fun getSavedPassword(): String? = dataStore.data.first()[PASSWORD_KEY]
    suspend fun getRememberMe(): Boolean = dataStore.data.first()[REMEMBER_ME_KEY] ?: false
    suspend fun clear() { dataStore.edit { it[TOKEN_KEY] = null; it[USERNAME_KEY] = null; it[PASSWORD_KEY] = null; it[REMEMBER_ME_KEY] = false } }

    companion object {
        @Volatile private var INSTANCE: TokenStore? = null
        fun init(context: android.content.Context) {
            if (INSTANCE == null) synchronized(this) {
                if (INSTANCE == null) {
                    val dataStore = PreferenceDataStoreFactory.create(
                        produceFile = { context.filesDir.resolve("datastore/ptt_auth.preferences_pb") },
                        serializer = PreferencesSerializer,
                        scope = CoroutineScope(Dispatchers.IO)
                    )
                    INSTANCE = TokenStore(dataStore)
                }
            }
        }
        fun get(): TokenStore = INSTANCE ?: throw IllegalStateException("TokenStore not initialized. Call TokenStore.init(context) first.")
    }
}

class PhoThuTawApplication : android.app.Application() {
    override fun onCreate() { super.onCreate(); TokenStore.init(this) }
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
        val store = TokenStore.get()
        username = store.getSavedUsername() ?: ""
        password = store.getSavedPassword() ?: ""
        rememberMe = store.getRememberMe()
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pho Thu Taw", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE11D2E))
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(24.dp))
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text))
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done))
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) { androidx.compose.material3.Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it }); Text("Remember me") }
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp); androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(8.dp)) }
                Button(onClick = { if (isLoading) return@Button; if (username.isBlank() || password.isBlank()) { error = "Enter username and password"; return@Button }; isLoading = true; error = null; scope.launch { try { val response = PhoThuTawApiProvider.getApi().login(LoginRequest(username, password)); if (response.ok && response.token != null) { val store = TokenStore.get(); store.saveToken(response.token!!); if (rememberMe) store.saveCredentials(username, password); onLoginSuccess(response.token!!) } else { error = response.error ?: "Login failed" } } catch (e: Exception) { error = "Network error: ${e.message}" } finally { isLoading = false } } }, modifier = Modifier.fillMaxWidth(), enabled = !isLoading) { Text(if (isLoading) "Logging in..." else "Login") }
            }
        }
    }
}

// ==================== Home Screen ====================

@Composable
fun HomeScreen(
    token: String, teamLang: String = "my", isDarkMode: Boolean = false, onToggleDark: () -> Unit = {},
    marqueeText: String? = null, onLogout: () -> Unit, onNavigate: (Screen) -> Unit, onOpenDetail: (Match) -> Unit = {}
) {
    var matches by remember { mutableStateOf<List<Match>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var balance by remember { mutableStateOf(0L) }
    var viewMode by remember { mutableStateOf<ViewMode>(ViewMode.Menu) }
    var drawerOpen by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Mix, 1 = Single
    var leagueFilter by remember { mutableStateOf("") }
    val selectedBets = remember { mutableStateListOf<SelectedBet>() }
    var stake by remember { mutableStateOf(0L) }
    var showConfirm by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) { isLoading = true; error = null; scope.launch { try { val response = withContext(Dispatchers.IO) { PhoThuTawApiProvider.getApi().getMatches() }; val raw = response.all?.matches ?: emptyList(); val all = raw.map { it.toMatch() }; if (all.isNotEmpty()) matches = all else { val jsonText = context.assets.open("demo_matches.json").bufferedReader().use { it.readText() }; val demo = Json.decodeFromString<Api555Response>(jsonText); matches = (demo.all?.matches ?: emptyList()).map { it.toMatch() } } } catch (e: Exception) { error = "Network error: ${e.message}"; try { val jsonText = context.assets.open("demo_matches.json").bufferedReader().use { it.readText() }; val demo = Json.decodeFromString<Api555Response>(jsonText); matches = (demo.all?.matches ?: emptyList()).map { it.toMatch() } } catch (e2: Exception) { error = "Failed to load data" } } finally { isLoading = false } } }
    LaunchedEffect(token) { if (token.isNotBlank()) scope.launch { try { val me: MeResponse = withContext(Dispatchers.IO) { PhoThuTawApiProvider.getApi().me("Bearer $token") }; if (me.ok && me.credit != null) balance = me.credit!! } catch (e: Exception) { } } }
    val potentialPayout: Long = if (selectedBets.isEmpty() || stake == 0L) 0L else { val odds = selectedBets.map { BetCalculator.hkToDec(it.price) }; if (selectedTab == 0) BetCalculator.calculateMixPayout(stake, odds) else BetCalculator.calculateSinglePayout(stake, BetCalculator.hkToDec(selectedBets.first().price), selectedBets.first().match.big) }
    val leagueOptions = remember(matches) { val present = matches.map { it.league }.distinct(); val ordered = TOP_LEAGUES.filter { it in matches.map { it.league } } + matches.map { it.league }.filter { it !in TOP_LEAGUES }.distinct().sorted(); listOf("") + ordered }
    val filtered = if (leagueFilter.isEmpty()) matches else matches.filter { it.league == leagueFilter }
    val sorted = filtered.sortedWith(compareBy({ if (it.big) 0 else 1 }, { it.startTime }))
    val bigM = sorted.filter { it.big }; val smallM = sorted.filter { !it.big }

    // Main layout with bet slip fixed at bottom (web-style position:fixed)
    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().background(if (isDarkMode) Color(0xFF111827) else if (viewMode == ViewMode.Menu) Color(0xFFFBEED3) else Color(0xFFF2F3F7))) {
            if (viewMode == ViewMode.Menu) { Image(painter = painterResource(id = R.drawable.bagan_bg), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()); Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(if (isDarkMode) listOf(Color(0xFF111827).copy(alpha = 0.88f), Color(0xFF1F2937).copy(alpha = 0.90f)) else listOf(Color(0xFFFFF1D6).copy(alpha = 0.72f), Color(0xFFFEF3C7).copy(alpha = 0.78f), Color(0xFFF2F3F7))))) }
        }
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Top) {
            TopBar(onMenu = { drawerOpen = true }, isDark = isDarkMode, onToggleTheme = onToggleDark)
            MarqueeBar(text = marqueeText)
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.88f), Color(0xFFFFF7F7).copy(alpha = 0.84f))), RoundedCornerShape(20.dp)).border(width = 1.5.dp, color = Color(0xFFFEE4E2), shape = RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 12.dp)) { Text(formatNumber(balance) + " Ks", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828)); Text("လက်ကျန်ငွေ", fontSize = 11.5.sp, color = Color(0xFF667085), fontWeight = FontWeight.Medium) }
            when (viewMode) {
                ViewMode.Menu -> {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { MenuTile("⚽️", "မောင်း", "ပွဲများစွာ ပေါင်းလောင်းရန်", Modifier.weight(1f)) { selectedTab = 0; selectedBets.clear(); viewMode = ViewMode.Matches }; MenuTile("🏆", "ဘော်ဒီ/ဂိုးပေါင်း", "တစ်ပွဲချင်း လောင်းရန်", Modifier.weight(1f)) { selectedTab = 1; selectedBets.clear(); viewMode = ViewMode.Matches } }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { MenuTile("🕐", "လောင်းထားသောပွဲစဉ်များ", "", Modifier.weight(1f)) { onNavigate(Screen.History) }; MenuTile("📅", "ပွဲစဉ်ဟောင်းများ / ရလဒ်များ", "", Modifier.weight(1f)) { onNavigate(Screen.Results) } }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { MenuTile("💰", "ငွေစာရင်း", "", Modifier.weight(1f)) { onNavigate(Screen.Wallet) }; MenuTile("📜", "စည်းကမ်းသတ်မှတ်ချက်များ", "", Modifier.weight(1f)) { onNavigate(Screen.Rules) } }
                    }
                }
                ViewMode.Matches -> MatchesView(matches = sortedMatches, bigMatches = bigM, smallMatches = smallM, selectedTab = selectedTab, leagueFilter = leagueFilter, leagueOptions = leagueOptions, onLeagueFilterChange = { leagueFilter = it }, onTabChange = { selectedTab = it; selectedBets.clear() }, onBack = { viewMode = ViewMode.Menu; selectedBets.clear() }, onRefresh = { isLoading = true; scope.launch { try { val response = withContext(Dispatchers.IO) { PhoThuTawApiProvider.getApi().getMatches() }; val raw = response.all?.matches ?: emptyList(); val all = raw.map { it.toMatch() }; if (all.isNotEmpty()) matches = all; toastMessage = "ဆာဗာအပ်ဒိတ်လုပ်ပြီးပါပြီ" } catch (e: Exception) { toastMessage = "Refresh failed" } finally { isLoading = false } } }, selectedBets = selectedBets, onToggle = { side, odds, price, match -> if (selectedTab == 0) { val idx = selectedBets.indexOfFirst { it.matchId == match.id && it.side == side }; if (idx >= 0) selectedBets.removeAt(idx) else selectedBets.add(SelectedBet(match.id, side, odds, price, match)) } else { val idxs = selectedBets.indices.filter { i -> selectedBets[i].matchId == match.id }.toList(); for (i in idxs.reversed()) selectedBets.removeAt(i); selectedBets.add(SelectedBet(match.id, side, odds, price, match)) } }, isLoading = isLoading, onOpenDetail = onOpenDetail, teamLang = teamLang, isDarkMode = isDarkMode, onToggleDark = onToggleDark )
            }
        }
        Box(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)) {
            if (viewMode == ViewMode.Matches) {
                BetSlipBar(selectedCount = selectedBets.size, selectedTab = selectedTab, stake = stake, onStakeChange = { stake = it }, potentialPayout = potentialPayout, onClear = { selectedBets.clear() }, onPlaceBet = { if (selectedTab == 0) { if (selectedBets.size < 2) toastMessage = "မောင်း အနည်းဆုံး ၂ ပွဲ ရွေးပါ — နောက်ထပ် " + (2 - selectedBets.size) + " ပွဲ ရွေးပါ" else if (selectedBets.size > 11) toastMessage = "အများဆုံး ၁၁ ပွဲသာ ရွေးလို့ရပါသည်" else if (stake < 500) toastMessage = "လောင်းငွေ အနည်းဆုံး 500 Ks ထည့်ပါ" else if (balance < stake) toastMessage = "လက်ကျန်ငွေ မလောက်ပါ (" + formatNumber(balance) + " Ks ပဲ 숯သည်)" else showConfirm = true } else { if (selectedBets.isEmpty()) toastMessage = "ပွဲတစ်ခုကို အရင်ရွေးပါ — ဘော်ဒီ (သို့မဟုတ်) Over/Under ကို နှိပ်ပါ" else if (stake < 1000) toastMessage = "လောင်းငွေ အနည်းဆုံး 1000 Ks ထည့်ပါ" else if (stake > 500000) toastMessage = "အများဆုံး ၅၀၀,၀၀၀ Ks သာ လောင်းနိုင်ပါသည်" else if (balance < stake) toastMessage = "လက်ကျန်ငွေ မလောက်ပါ (" + formatNumber(balance) + " Ks ပဲ 숯သည်)" else showConfirm = true } }, onHistoryClick = { onNavigate(Screen.History) }, onWalletClick = { onNavigate(Screen.Wallet) }, showConfirm = showConfirm, onConfirmYes = { showConfirm = false; scope.launch { val success = try { if (token.isNotBlank()) { val betsToPush = selectedBets.map { sb -> Bet(id = System.currentTimeMillis() + sb.matchId, matchId = sb.matchId, league = sb.match.league, home = sb.match.home, away = sb.match.away, side = sb.side, odds = sb.odds, price = sb.price, stake = stake, betType = if (selectedTab == 0) BetType.MIX else BetType.SINGLE, timestamp = System.currentTimeMillis(), status = BetStatus.PENDING) }; val walletEntry = WalletEntry(id = System.currentTimeMillis(), user = "user1", by = "system", amount = -stake, type = "debit", note = "Bet placed", date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())); val pushReq = PushRequest(credit = balance - stake, bets = betsToPush, wallet = listOf(walletEntry)); val pushResp = withContext(Dispatchers.IO) { PhoThuTawApiProvider.getApi().push("Bearer $token", pushReq) }; if (pushResp.ok) { balance = pushResp.credit ?: balance - stake; true } else false } else true } catch (e: Exception) { false }; if (success) { selectedBets.clear(); stake = 0; toastMessage = "လောင်းခြင်း အောင်မြင်ပါသည်။" } else { toastMessage = "လောင်းခြင်း မအောင်မြင်ပါ။ ထပ်ကြိုးစားပါ။" } } }, onConfirmNo = { showConfirm = false } ) }
        }
        toastMessage?.let { msg -> Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).background(Color(0xFF101828).copy(alpha = 0.9f), RoundedCornerShape(12.dp)).padding(16.dp), contentAlignment = Alignment.Center) { Text(msg, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) } }
        if (drawerOpen) { DrawerPanel(username = try { TokenStore.get().getSavedUsername() ?: "" } catch (e: Exception) { "" }, onDismiss = { drawerOpen = false }, onRules = { drawerOpen = false; onNavigate(Screen.Rules) }, onChangePw = { drawerOpen = false; onNavigate(Screen.ChangePw) }, onHome = { drawerOpen = false; viewMode = ViewMode.Menu }, onOdds = { drawerOpen = false; onNavigate(Screen.Odds) }, onLang = { drawerOpen = false; onNavigate(Screen.Lang) }, onWallet = { drawerOpen = false; onNavigate(Screen.Wallet) }, onHistory = { drawerOpen = false; onNavigate(Screen.History) }, onLogout = { drawerOpen = false; onLogout() }) }
    }
}

// ==================== Top Bar ====================

@Composable fun TopBar(onMenu: () -> Unit, isDark: Boolean = false, onToggleTheme: (() -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).background(Brush.verticalGradient(listOf(Color(0xFFE11D2E), Color(0xFFC8102E)))), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(13.dp)).clickable { onMenu() }, contentAlignment = Alignment.Center) { Text("☰", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold) }
        Column(modifier = Modifier.weight(1f)) { Text("Pho Thu Taw", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White); Text("စိတ်ချရွှင်ပျော် ဖိုးသူတော်", fontSize = 11.sp, color = Color(0xFFFFE1E4)) }
        onToggleTheme?.let { Box(modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(13.dp)).clickable { it() }, contentAlignment = Alignment.Center) { Text("🌙", fontSize = 18.sp) } }
    }
}

// ==================== Marquee Bar ====================

@Composable fun MarqueeBar(text: String? = null) {
    val defaultText = "ဖိုးသူတော်ကို အားပေးကြတဲ့ ချစ်ညီကိုယ်တစ်ဦးချင်းစီကို ကျေးဇူးအများကြီး တင်ပါတယ်။ မကြာခင်မှာ ဖိုးသူတော် ဆော့ဝဲမှာ ပိုကောင်းတဲ့ ပရိုမိုးရှင်းအစီအစဉ်တွေနဲ့ ဘောနပ်အစီအစဉ်တွေ များစွာ ပြုလုပ်ဖို့ အစီအစဉ်ရှိပါကြောင်း သတင်းကောင်းပါးအပ်ပါသည်။"
    val text = text ?: defaultText
    var offsetPx by remember { mutableStateOf(0f) }
    var textWidthPx by remember { mutableStateOf(0f) }
    var viewportWidthPx by remember { mutableStateOf(0f) }
    val density = LocalDensity.current
    LaunchedEffect(Unit) { while (true) { offsetPx += 1.6f; if (offsetPx > textWidthPx) offsetPx = 0f; kotlinx.coroutines.delay(16) } }
    val displayText = text + "   " + text
    Box(modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFFE11D2E), Color(0xFFC8102E)))).padding(horizontal = 12.dp, vertical = 8.dp).clip(RoundedCornerShape(12.dp)).border(width = 1.5.dp, color = Color(0xFFFECDC2), shape = RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 9.dp).onSizeChanged { viewportWidthPx = it.width.toFloat() }) {
        Text(displayText, color = Color(0xFFFFF7ED), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, onTextLayout = { layout -> val w = layout.size.width.toFloat(); if (w > 0f) textWidthPx = w }, modifier = Modifier.offset(x = (viewportWidthPx - offsetPx) / density.density.dp).wrapContentWidth(unbounded = true))
    }
}

// ==================== MenuTile ====================

@Composable fun MenuTile(icon: String, title: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.background(Color(0xFFE11D2E), RoundedCornerShape(22.dp)).padding(16.dp).weight(1f).fillMaxHeight().clickable { onClick() }) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Text(icon, fontSize = 28.sp); androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(4.dp)); Text(title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White); if (sub.isNotEmpty()) { androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(4.dp)); Text(sub, fontSize = 11.5.sp, color = Color(0xFF667085), fontWeight = FontWeight.Medium) } }
    }
}

// ==================== Mix Match Card ====================

@Composable fun MixMatchCard(
    match: Match, selectedTab: Int, leagueFilter: String, leagueOptions: List<String>,
    onLeagueFilterChange: (String) -> Unit, onTabChange: (Int) -> Unit, onBack: () -> Unit,
    onRefresh: () -> Unit, selectedBets: androidx.compose.runtime.snapshots.SnapshotStateList<SelectedBet>,
    onToggle: (BetSide, Double, Int, Match) -> Unit, isLoading: Boolean, onOpenDetail: (Match) -> Unit,
    teamLang: String = "my", isDarkMode: Boolean = false, onToggleDark: () -> Unit = {}
) {
    val isSelected = { side: BetSide -> selectedBets.any { it.matchId == match.id && it.side == side } }
    val handicapLabel = if (match.homeUpper) match.odds else -match.odds
    val handicapText = if (handicapLabel > 0) "+$handicapLabel" else handicapLabel.toString()
    val boxBg = if (match.big) Color(0xFF101828) else Color(0xFF9AA0A6)
    val cellBg = if (match.big) Color(0xFF1D2939) else Color(0xFF7A828B)
    val timeBg = if (match.big) Color(0xFF1D2939) else Color(0xFF4B5563)
    val timeFg = if (match.big) Color(0xFFD0D5DD) else Color.White
    val dividerColor = Color.White.copy(alpha = 0.18f)
    val upBadge = if (match.odds == 0.0) "= " + fmtPrice(match.price) else (if (match.odds > 0) fmtGoals(match.odds) + " " else "") + fmtPrice(match.price)
    val ouBadgeText = fmtGoals(match.goalTotal) + " " + fmtPrice(match.goalTotalPrice)
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Column(modifier = Modifier.fillMaxWidth().background(boxBg, RoundedCornerShape(6.dp)).clip(RoundedCornerShape(6.dp))) {
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFC7CCD1)).clickable { /* onOpenDetail(match) */ }.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("★", color = Color(0xFF12B76A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(match.league, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828), modifier = Modifier.weight(1f))
                if (match.big) { Box(modifier = Modifier.background(Color(0xFFFDB022), RoundedCornerShape(999.dp)).padding(horizontal = 8.dp, vertical = 2.dp)) { Text("ပွဲကြီး", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7A2E0E)) } }
            }
            Text("ပွဲချိန် : " + formatMatchTime(match), color = timeFg, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().background(timeBg).padding(horizontal = 8.dp, vertical = 4.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                MixCell(label = teamName(match, "home", teamLang), modifier = Modifier.weight(1f), badge = if (match.homeUpper) upBadge else "", selected = false, cellBg = cellBg, dividerColor = dividerColor, isFirst = true, onClick = { onToggle(BetSide.HOME, match.odds, match.price, match) })
                MixCell(label = teamName(match, "away", teamLang), modifier = Modifier.weight(1f), badge = if (match.homeUpper) "" else upBadge, selected = false, cellBg = cellBg, dividerColor = dividerColor, isFirst = false, onClick = { onToggle(BetSide.AWAY, -match.odds, match.price, match) })
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                MixCell(label = "Over ${match.goalTotal}", modifier = Modifier.weight(1f), badge = "", selected = false, cellBg = cellBg, dividerColor = dividerColor, isFirst = true, onClick = { onToggle(BetSide.OVER, match.goalTotal, match.goalTotalPrice, match) })
                Box(modifier = Modifier.background(cellBg).padding(horizontal = 6.dp, vertical = 10.dp).width(52.dp).height(38.dp).drawBehind { drawLine(Color.White.copy(alpha = 0.18f), start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(size.width, 0f), strokeWidth = 1f); drawLine(Color.White.copy(alpha = 0.18f), start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(0f, size.height), strokeWidth = 1f) }, contentAlignment = Alignment.Center) { Text(ouBadgeText, color = Color(0xFFFDE68A), fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, textAlign = TextAlign.Center) }
                MixCell(label = "Under ${match.goalTotal}", modifier = Modifier.weight(1f), badge = "", selected = false, cellBg = cellBg, dividerColor = dividerColor, isFirst = false, onClick = { onToggle(BetSide.UNDER, match.goalTotal, match.goalTotalPrice, match) })
            }
        }
    }
}

// ==================== Mix Cell ====================

@Composable fun MixCell(label: String, modifier: Modifier = Modifier, badge: String, selected: Boolean, cellBg: Color, dividerColor: Color, isFirst: Boolean, onClick: () -> Unit) {
    Box(modifier = modifier.background(if (selected) Color(0xFFF79009) else cellBg).clickable { onClick() }.padding(horizontal = 8.dp, vertical = 10.dp).heightIn(min = 38.dp).drawBehind { drawLine(dividerColor, start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(size.width, 0f), strokeWidth = 1f); if (!isFirst) drawLine(dividerColor, start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(0f, size.height), strokeWidth = 1f) }, contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) { Text(label, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.weight(1f)); if (badge.isNotEmpty()) { androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(8.dp)); Text(badge, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1) } }
    }
}

// ==================== Single Match Card ====================

@Composable fun SingleMatchCard(
    match: Match, selectedTab: Int, leagueFilter: String, leagueOptions: List<String>,
    onLeagueFilterChange: (String) -> Unit, onTabChange: (Int) -> Unit, onBack: () -> Unit,
    onRefresh: () -> Unit, selectedBets: androidx.compose.runtime.snapshots.SnapshotStateList<SelectedBet>,
    onToggle: (BetSide, Double, Int, Match) -> Unit, isLoading: Boolean, onOpenDetail: (Match) -> Unit,
    teamLang: String = "my", isDarkMode: Boolean = false, onToggleDark: () -> Unit = {}
) {
    val isSelected = { side: BetSide -> selectedBets.any { it.matchId == match.id && it.side == side } }
    val effPrice = match.price; val effOdds = match.odds; val effGoalTotal = match.goalTotal; val effGoalTotalPrice = match.goalTotalPrice; val isBig = match.big; val isEq = (effOdds == 0.0)
    val upBadge = if (match.odds == 0.0) "= " + fmtPrice(match.price) else (if (match.odds > 0) fmtGoals(match.odds) + " " else "") + fmtPrice(match.price)
    val ouBadgeText = fmtGoals(match.goalTotal) + " " + fmtPrice(match.goalTotalPrice)
    val boxBg = if (isBig) Color(0xFF101828) else Color(0xFF9AA0A6)
    val cellBg = if (isBig) Color(0xFF1D2939) else Color(0xFF7A828B)
    val timeBg = if (isBig) Color(0xFF1D2939) else Color(0xFF4B5563)
    val timeFg = if (isBig) Color(0xFFD0D5DD) else Color.White
    val dividerColor = Color.White.copy(alpha = 0.18f)
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Column(modifier = Modifier.fillMaxWidth().background(boxBg, RoundedCornerShape(6.dp)).clip(RoundedCornerShape(6.dp))) {
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFC7CCD1)).clickable { /* onOpenDetail(match) */ }.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("★", color = Color(0xFF12B76A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(match.league, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828))
                if (match.big) { Box(modifier = Modifier.background(Color(0xFFFDB022), RoundedCornerShape(999.dp)).padding(horizontal = 8.dp, vertical = 2.dp)) { Text("ပွဲကြီး", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7A2E0E)) } }
            }
            Text("ပွဲချိန် : " + formatMatchTime(match), color = timeFg, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().background(timeBg).padding(horizontal = 8.dp, vertical = 4.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                SingleCell(label = teamName(match, "home", teamLang), modifier = Modifier.weight(1f), badge = if (match.homeUpper) upBadge else "", selected = false, cellBg = cellBg, dividerColor = dividerColor, isFirst = true, onClick = { /* onToggle(BetSide.HOME, effOdds, pickedPrice(match, BetSide.HOME), match) */ })
                SingleCell(label = teamName(match, "away", teamLang), modifier = Modifier.weight(1f), badge = if (match.homeUpper) "" else upBadge, selected = false, cellBg = cellBg, dividerColor = dividerColor, isFirst = false, onClick = { /* onToggle(BetSide.AWAY, -effOdds, pickedPrice(match, BetSide.AWAY), match) */ })
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                SingleCell(label = "Over ${match.goalTotal}", modifier = Modifier.weight(1f), badge = "", selected = false, cellBg = cellBg, dividerColor = dividerColor, isFirst = true, onClick = { /* onToggle(BetSide.OVER, match.goalTotal, match.goalTotalPrice, match) */ })
                Box(modifier = Modifier.background(cellBg).padding(horizontal = 6.dp, vertical = 10.dp).width(52.dp).height(38.dp).drawBehind { drawLine(Color.White.copy(alpha = 0.18f), start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(size.width, 0f), strokeWidth = 1f); drawLine(Color.White.copy(alpha = 0.18f), start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(0f, size.height), strokeWidth = 1f) }, contentAlignment = Alignment.Center) { Text(ouBadgeText, color = Color(0xFFFDE68A), fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, textAlign = TextAlign.Center) }
                SingleCell(label = "Under ${match.goalTotal}", modifier = Modifier.weight(1f), badge = "", selected = false, cellBg = cellBg, dividerColor = dividerColor, isFirst = false, onClick = { /* onToggle(BetSide.UNDER, match.goalTotal, match.goalTotalPrice, match) */ })
            }
        }
    }
}

// ==================== Single Cell ====================

@Composable fun SingleCell(label: String, modifier: Modifier = Modifier, badge: String, selected: Boolean, cellBg: Color, dividerColor: Color, isFirst: Boolean, onClick: () -> Unit) {
    Box(modifier = modifier.background(if (selected) Color(0xFFF79009) else cellBg).clickable { onClick() }.padding(horizontal = 8.dp, vertical = 10.dp).heightIn(min = 38.dp).drawBehind { drawLine(dividerColor, start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(size.width, 0f), strokeWidth = 1f); if (!isFirst) drawLine(dividerColor, start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(0f, size.height), strokeWidth = 1f) }, contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) { Text(label, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.weight(1f)); if (badge.isNotEmpty()) { androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(8.dp)); Text(badge, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1) } }
    }
}

// ==================== Matches View ====================

@Composable fun MatchesView(
    matches: List<Match>, bigMatches: List<Match>, smallMatches: List<Match>,
    selectedTab: Int, leagueFilter: String, leagueOptions: List<String>,
    onLeagueFilterChange: (String) -> Unit, onTabChange: (Int) -> Unit, onBack: () -> Unit,
    onRefresh: () -> Unit, selectedBets: androidx.compose.runtime.snapshots.SnapshotStateList<SelectedBet>,
    onToggle: (BetSide, Double, Int, Match) -> Unit,
    isLoading: Boolean, onOpenDetail: (Match) -> Unit = {},
    teamLang: String = "my", isDarkMode: Boolean = false, onToggleDark: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    Column(modifier = Modifier.fillMaxSize().padding(bottom = 120.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text(if (selectedTab == 0) "မောင်း" else "ဘော်ဒီ/ဂိုးပေါင်း", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF101828), modifier = Modifier.weight(1f)); Box(modifier = Modifier.background(Color.White, RoundedCornerShape(14.dp)).clickable { /* onRefresh() */ }.padding(horizontal = 14.dp, vertical = 10.dp)) { Text("↻ Refresh", color = Color(0xFFE11D2E), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold) } }
        if (isLoading) { androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.fillMaxSize().padding(16.dp)) }
        else {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { leagueOptions.forEach { league -> FilterChip(selected = leagueFilter == league, onClick = { leagueFilter = league }, label = { Text(if (league.isEmpty()) "လိဂ်အားလုံး" else league) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFE11D2E), unselectedContainerColor = Color.White, selectedLabelColor = Color.White, unselectedLabelColor = Color(0xFFE11D2E))) } }
                val matchesToShow = if (selectedTab == 0) bigMatches else smallMatches
                LazyColumn(modifier = Modifier.fillMaxSize().padding(bottom = 120.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { items(matchesToShow) { match -> if (selectedTab == 0) MixMatchCard(match = match, selectedTab = 0, leagueFilter = "", leagueOptions = emptyList(), onLeagueFilterChange = {}, onTabChange = {}, onBack = {}, onRefresh = {}, selectedBets = remember { mutableStateListOf<SelectedBet>() }, onToggle = {_,_,_,_ -> }, isLoading = false, onOpenDetail = {}, teamLang = "my") else SingleMatchCard(match = match, selectedTab = 1, leagueFilter = "", leagueOptions = emptyList(), onLeagueFilterChange = {}, onTabChange = {}, onBack = {}, onRefresh = {}, selectedBets = remember { mutableStateListOf<SelectedBet>() }, onToggle = {_,_,_,_ -> }, isLoading = false, onOpenDetail = {}, teamLang = "my") } }
            }
        }
    }
}

// ==================== Bet Slip Bar ====================

@Composable fun BetSlipBar(
    selectedCount: Int, selectedTab: Int, stake: Long, onStakeChange: (Long) -> Unit,
    potentialPayout: Long, onClear: () -> Unit, onPlaceBet: () -> Unit,
    onHistoryClick: () -> Unit, onWalletClick: () -> Unit,
    showConfirm: Boolean, onConfirmYes: () -> Unit, onConfirmNo: () -> Unit
) {
    val slipLabel = if (selectedTab == 0) "မောင်း: $selectedCount/2" else "ဘော်ဒီ/ဂိုးပေါင်း"
    val slipSummaryText = if (selectedTab == 0) { if (selectedCount == 0) "ပွဲများကို ရွေးပါ (အနည်းဆုံး ၂ ပွဲ)" else if (selectedCount < 2) "အကောက် 15% • အနည်းဆုံး ၂ ပွဲ လိုပါသည်" else "အကောက် 15%" } else "တစ်ချက်သာလောင်းနိုင်သည်"
    if (showConfirm) { Box(modifier = Modifier.fillMaxWidth().height(110.dp).background(Color(0xFF101828).copy(alpha = 0.95f)).padding(horizontal = 12.dp, vertical = 10.dp)) { Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { Text("လောင်းခြင်းမှန် ဆက်လုပ်မလား?", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold); androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { Button(onClick = { /* onConfirmNo */ }, colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White), modifier = Modifier.weight(1f)) { Text("မလုပ်တော့ပါ", fontWeight = FontWeight.Bold) }; Button(onClick = { /* onConfirmYes */ }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D2E), contentColor = Color.White), modifier = Modifier.weight(1f)) { Text("ဟုတ်ကဲ့ လောင်းမည်", fontWeight = FontWeight.ExtraBold) } } } } } else { Box(modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFF7F1D1D), Color(0xFF111827)))).padding(horizontal = 12.dp, vertical = 10.dp).padding(bottom = 10.dp)) { Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) { Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text("လောင်းမည်", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(86.dp).wrapContentWidth(Alignment.Start)); OutlinedTextField(value = "", onValueChange = {}, label = { Text("လောင်းငွေ") }, modifier = Modifier.weight(1f, fill = true).background(Color.White, RoundedCornerShape(14.dp)).padding(horizontal = 8.dp, vertical = 0.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = OutlinedTextFieldDefaults.colors(containerColor = Color.White, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, unfocusedBorderColor = Color(0xFFFECDC2), focusedBorderColor = Color(0xFFFECDC2), disabledBorderColor = Color(0xFFFECDC2), cursorColor = Color(0xFFE11D2E))); Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD92D20), contentColor = Color.White), shape = RoundedCornerShape(999.dp), modifier = Modifier.padding(vertical = 4.dp).padding(horizontal = 20.dp)) { Text("လောင်းမည်", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold) } } Text("", color = Color(0xFFFFE1E4), fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(start = 94.dp)) } } }

// ==================== Other Screens (Stubs) ====================

@Composable fun HistoryScreen(onBack: () -> Unit) { Box(modifier = Modifier.fillMaxSize()) { Text("HistoryScreen") } }
@Composable fun WalletScreen(onBack: () -> Unit) { Box(modifier = Modifier.fillMaxSize()) { Text("WalletScreen") } }
@Composable fun ResultsScreen(onBack: () -> Unit) { Box(modifier = Modifier.fillMaxSize()) { Text("ResultsScreen") } }
@Composable fun RulesScreen(onBack: () -> Unit) { Box(modifier = Modifier.fillMaxSize()) { Text("RulesScreen") } }
@Composable fun DetailScreen(match: Match, onBack: () -> Unit) { Box(modifier = Modifier.fillMaxSize()) { Text("DetailScreen") } }
@Composable fun OddsScreen(onBack: () -> Unit) { Box(modifier = Modifier.fillMaxSize()) { Text("OddsScreen") } }
@Composable fun ChangePwScreen(token: String, onBack: () -> Unit) { Box(modifier = Modifier.fillMaxSize()) { Text("ChangePwScreen") } }
@Composable fun LangScreen(onBack: () -> Unit) { Box(modifier = Modifier.fillMaxSize()) { Text("LangScreen") } }
@Composable fun DrawerPanel(username: String, onDismiss: () -> Unit, onRules: () -> Unit, onChangePw: () -> Unit, onHome: () -> Unit, onOdds: () -> Unit, onLang: () -> Unit, onWallet: () -> Unit, onHistory: () -> Unit, onLogout: () -> Unit) { Box(modifier = Modifier.fillMaxSize()) { Text("DrawerPanel") } }
@Composable fun MenuTile(icon: String, title: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit) { Card(modifier = modifier.background(Color(0xFFE11D2E), RoundedCornerShape(22.dp)).padding(16.dp).weight(1f).fillMaxHeight().clickable { onClick() }) { Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Text(icon, fontSize = 28.sp); androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(4.dp)); Text(title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White); if (sub.isNotEmpty()) { androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(4.dp)); Text(sub, fontSize = 11.5.sp, color = Color(0xFF667085), fontWeight = FontWeight.Medium) } } }

// ==================== Helpers ====================

val TOP_LEAGUES = listOf("England Premier League", "Spain La Liga", "Italy Serie A", "Germany Bundesliga", "France Ligue 1", "UEFA Champions League", "UEFA Europa League")

fun formatNumber(n: Long): String = java.text.NumberFormat.getNumberInstance(Locale.US).format(n)
fun formatMatchTime(m: Match): String { val iso = m.startTime; if (iso.length >= 16 && iso[4] == '-' && iso[7] == '-') { val d = java.time.ZonedDateTime.parse(iso.replace("Z", "+00:00")).withZoneSameInstant(java.time.ZoneId.of("Asia/Yangon")); return "${String.format("%02d", d.dayOfMonth)}-${String.format("%02d", d.monthValue)}-${d.year} ${String.format("%02d", d.hour)}:${String.format("%02d", d.minute)}" }; if (m.time.isNotBlank()) return m.time; return m.startTime.take(16).replace("T", " ") }
fun teamName(m: Match, side: String, lang: String): String = when (side) { "home" -> if (lang == "my" && m.homeMy != null) m.homeMy!! else m.home; "away" -> if (lang == "my" && m.awayMy != null) m.awayMy!! else m.away; else -> "" }
fun fmtPrice(p: Int): String = if (p >= 0) "+$p" else "$p"
fun fmtGoals(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
fun pickedPrice(m: Match, side: BetSide): Int { val canon = m.price; val givingIsHome = m.homeUpper; val pickedIsGiving = (side == BetSide.HOME && givingIsHome) || (side == BetSide.AWAY && !givingIsHome); if (pickedIsGiving) return canon; if (canon == 0) return 0; return kotlin.math.round(-10000.0 / canon).toInt() }
fun pickedPriceOU(m: Match): Int { val canon = m.goalTotalPrice; if (canon == 0) return 0; return kotlin.math.round(-10000.0 / canon).toInt() }
fun fmtPrice(p: Int): String = if (p >= 0) "+$p" else "$p"
fun fmtGoals(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()