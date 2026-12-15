package com.phothutaw.nativeapp.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromStringElement
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.json.Json

// ==================== API Request/Response Models ====================

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val ok: Boolean,
    val token: String? = null,
    val username: String? = null,
    val role: String? = null,
    val credit: Long? = null,
    val error: String? = null
)

@Serializable
data class MeResponse(
    val ok: Boolean,
    val username: String? = null,
    val role: String? = null,
    val credit: Long? = null,
    val bets: List<Bet>? = null,
    val wallet: List<WalletEntry>? = null,
    val error: String? = null
)

@Serializable
data class PushRequest(
    val credit: Long,
    val bets: List<Bet>,
    val wallet: List<WalletEntry>
)

@Serializable
data class PushResponse(
    val ok: Boolean,
    val credit: Long? = null,
    val bets: Int? = null,
    val wallet: Int? = null,
    val error: String? = null
)

// ==================== Core Domain Models ====================

@Serializable
data class Match(
    val id: Long,
    val league: String,
    val home: String,
    val away: String,
    val homeMy: String? = null,
    val awayMy: String? = null,
    val time: String,
    val startTime: String,
    val odds: Double,           // displayed handicap goals DIRECTLY (never /2)
    val price: Int,             // HK price (int like 75, -55)
    val homeUpper: Boolean,
    val goalTotal: Double,
    val goalTotalPrice: Int,
    val highTax: Boolean,
    val big: Boolean = false,
    val status: String = "open",
    val result: String = "",
    val homeScore: Int = 0,
    val awayScore: Int = 0,
    val finished: Boolean = false
) {
    // Computed handicap label for display (odds field used directly as line)
    val handicapLabel: Double
        get() = if (homeUpper) odds else -odds

    val handicapText: String
        get() {
            val v = handicapLabel
            return if (v > 0) "+$v" else v.toString()
        }

    val overUnderLabel: Double
        get() = goalTotal

    val overUnderPrice: Int
        get() = goalTotalPrice

    val isHomeUpper: Boolean
        get() = homeUpper
}

@Serializable
data class Bet(
    val id: Long = System.currentTimeMillis(),
    val matchId: Long,
    val league: String,
    val home: String,
    val away: String,
    val side: BetSide,          // HOME, AWAY, OVER, UNDER
    val odds: Double,           // handicap line (for HOME/AWAY) or goal total (for OVER/UNDER)
    val price: Int,             // HK price
    val stake: Long,
    val betType: BetType,       // MIX, SINGLE
    val timestamp: Long = System.currentTimeMillis(),
    val status: BetStatus = BetStatus.PENDING,
    val result: String? = null,
    val payout: Long? = null
)

enum class BetSide {
    HOME, AWAY, OVER, UNDER
}

enum class BetType {
    MIX, SINGLE
}

enum class BetStatus {
    PENDING, WON, LOST, VOID
}

@Serializable
data class WalletEntry(
    val id: Long,
    val user: String,
    val by: String,
    val amount: Long,
    val type: String,       // "credit", "debit", "win", "loss"
    val note: String,
    val date: String
)

// ==================== API 555 Response Wrapper ====================

@Serializable
data class Api555Response(
    val all: MatchesWrapper? = null,
    val singlebet: MatchesWrapper? = null,
    val livedata: MatchesWrapper? = null
)

@Serializable
data class MatchesWrapper(
    val matches: List<RawMatch>? = null
)

// Raw match from API (lenient - ignore unknown keys)
@Serializable
data class RawMatch(
    val id: Long,
    val league: Any,              // can be String or object with name
    val home: Any,                // can be String or object with engName/name
    val away: Any,                // can be String or object with engName/name
    val time: String? = null,
    val startTime: String? = null,
    val odds: Double? = null,
    val price: Int? = null,
    val homeUpper: Boolean? = null,
    val goalTotal: Double? = null,
    val goalTotalPrice: Int? = null,
    val highTax: Boolean? = null,
    val big: Boolean? = null,
    val status: String? = null,
    val result: String? = null,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val finished: Boolean? = null,
    // Myanmar names from web app
    val homeMy: String? = null,
    val awayMy: String? = null
) {
    fun toMatch(): Match {
        val leagueName = when (league) {
            is String -> league
            is Map<*, *> -> (league["name"] as? String) ?: (league["engName"] as? String) ?: "Unknown League"
            else -> "Unknown League"
        }

        val homeName = when (home) {
            is String -> home
            is Map<*, *> -> (home["engName"] as? String) ?: (home["name"] as? String) ?: "Home"
            else -> "Home"
        }

        val awayName = when (away) {
            is String -> away
            is Map<*, *> -> (away["engName"] as? String) ?: (away["name"] as? String) ?: "Away"
            else -> "Away"
        }

        return Match(
            id = id,
            league = leagueName,
            home = homeName,
            away = awayName,
            homeMy = homeMy,
            awayMy = awayMy,
            time = time ?: "",
            startTime = startTime ?: "",
            odds = odds ?: 0.0,
            price = price ?: 0,
            homeUpper = homeUpper ?: false,
            goalTotal = goalTotal ?: 0.0,
            goalTotalPrice = goalTotalPrice ?: 0,
            highTax = highTax ?: false,
            big = big ?: false,
            status = status ?: "open",
            result = result ?: "",
            homeScore = homeScore ?: 0,
            awayScore = awayScore ?: 0,
            finished = finished ?: false
        )
    }
}

// ==================== Bet Calculator (verified rules) ====================

object BetCalculator {
    // hkToDec: price >= 0 => 1 + p/100; price < 0 => 1 + 100/|p|
    fun hkToDec(price: Int): Double {
        val hk = price / 100.0
        return if (hk >= 0) {
            1.0 + hk
        } else {
            1.0 + 100.0 / Math.abs(hk)
        }
    }

    // Mix commission: 15% straight (multiply net odds by 0.85)
    // Single: big 5% / small 3%
    // Pla factor: win => 1 + pla/100, loss => 1 - pla/100
    // For this app: we apply commission on the combined decimal odds

    fun calculateMixPayout(stake: Long, decimalOdds: List<Double>): Long {
        var combined = 1.0
        for (odds in decimalOdds) {
            combined *= odds
        }
        // 15% commission
        val netOdds = combined * 0.85
        return (stake * netOdds).roundToLong()
    }

    fun calculateSinglePayout(stake: Long, decimalOdds: Double, isBig: Boolean): Long {
        val commission = if (isBig) 0.05 else 0.03
        val netOdds = decimalOdds * (1.0 - commission)
        return (stake * netOdds).roundToLong()
    }

    // Calculate potential payout for a list of bets
    fun calculatePotentialPayout(bets: List<Bet>, stake: Long): Long {
        if (bets.isEmpty()) return 0L

        val betType = bets.first().betType
        val decimalOdds = bets.map { hkToDec(it.price) }

        return if (betType == BetType.MIX) {
            calculateMixPayout(stake, decimalOdds)
        } else {
            // Single: each bet is independent, but slip shows combined for single selection
            // For single bet slip with one selection:
            calculateSinglePayout(stake, decimalOdds.first(), bets.first().matchId > 0) // placeholder for big/small
        }
    }

    // Determine if match is "big" for single bet commission
    fun isBigMatch(match: Match): Boolean = match.big

    // Get net decimal odds after commission for display
    fun getNetDecimalOdds(bet: Bet): Double {
        val dec = hkToDec(bet.price)
        return if (bet.betType == BetType.MIX) {
            dec * 0.85 // Mix 15% commission applied at combined level, but for individual display
        } else {
            val commission = if (isBigMatch(Match(
                id = bet.matchId, league = bet.league, home = bet.home, away = bet.away,
                time = "", startTime = "", odds = bet.odds, price = bet.price,
                homeUpper = false, goalTotal = 0.0, goalTotalPrice = 0, highTax = false
            ))) 0.05 else 0.03
            dec * (1.0 - commission)
        }
    }
}

// ==================== Lenient JSON Config ====================

object LenientJson {
    val instance: Json = Json {
        ignoreUnknownKeys = true
        allowSpecialFloatingPointValues = true
        coerceInputValues = true
        useArrayPolymorphism = false
        classDiscriminator = null
    }
}