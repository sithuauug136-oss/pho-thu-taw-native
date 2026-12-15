package com.phothutaw.nativeapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.roundToLong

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
    val credit: Long? = null,
    val role: String? = null,
    val username: String? = null,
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

// ==================== Raw 555 API shapes (nested objects) ====================

@Serializable
data class RawLeague(
    val id: Long? = null,
    val name: String? = null
)

@Serializable
data class RawTeam(
    val id: Long? = null,
    val name: String? = null,
    val engName: String? = null
)

@Serializable
data class RawMatch(
    val id: Long = 0,
    val league: RawLeague? = null,
    val home: RawTeam? = null,
    val away: RawTeam? = null,
    val startTime: String? = null,
    val odds: Double? = null,
    val price: Int? = null,
    val homeUpper: Boolean? = null,
    val goalTotal: Double? = null,
    val goalTotalPrice: Int? = null,
    val highTax: Boolean? = null,
    val finished: Boolean? = null,
    val homeScore: Int? = null,
    val awayScore: Int? = null
) {
    fun toMatch(): Match = Match(
        id = id,
        league = league?.name ?: "",
        home = home?.engName ?: home?.name ?: "",
        homeMy = home?.name ?: home?.engName ?: "",
        away = away?.engName ?: away?.name ?: "",
        awayMy = away?.name ?: away?.engName ?: "",
        time = startTime?.take(16)?.replace("T", " ") ?: "",
        startTime = startTime ?: "",
        odds = odds ?: 0.0,
        price = price ?: 0,
        homeUpper = homeUpper ?: false,
        goalTotal = goalTotal ?: 0.0,
        goalTotalPrice = goalTotalPrice ?: 0,
        highTax = highTax ?: false,
        big = !(highTax ?: false),
        finished = finished ?: false,
        homeScore = homeScore,
        awayScore = awayScore
    )
}

// ==================== Core Domain Models ====================

@Serializable
data class Match(
    val id: Long,
    val league: String,
    val home: String,
    val homeMy: String = "",
    val away: String,
    val awayMy: String = "",
    val time: String,
    val startTime: String,
    val odds: Double,
    val price: Int,
    val homeUpper: Boolean,
    val goalTotal: Double,
    val goalTotalPrice: Int,
    val highTax: Boolean,
    val big: Boolean = false,
    val finished: Boolean,
    val homeScore: Int? = null,
    val awayScore: Int? = null
)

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
    val type: String,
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


@Serializable
data class RemoteConfig(
    val marquee: String? = null,
    val oddsGuide: List<OddsSection>? = null,
    val rules: List<RuleItemData>? = null
)

@Serializable
data class OddsSection(
    val h: String = "",
    val lines: List<String> = emptyList()
)

@Serializable
data class RuleItemData(
    val h: String = "",
    val b: String = ""
)

// ==================== Bet Calculator (verified rules) ====================

object BetCalculator {
    // hkToDec: price >= 0 => 1 + p/100; price < 0 => 1 + 100/|p|
    fun hkToDec(price: Int): Double {
        val hk = price / 100.0
        return if (hk >= 0) {
            1.0 + hk
        } else {
            1.0 + 100.0 / abs(hk)
        }
    }

    // Mix commission: 15% straight (multiply net odds by 0.85)
    fun mixNetOdds(picksOdds: List<Double>): Double {
        var combined = 1.0
        for (odds in picksOdds) {
            combined *= odds
        }
        return combined * 0.85
    }

    // Single: big 5% / small 3%
    fun singleNetOdd(decimalOdds: Double, isBig: Boolean): Double {
        val commission = if (isBig) 0.05 else 0.03
        return decimalOdds * (1.0 - commission)
    }

    // Pla factor: win => 1 + pla/100, loss => 1 - pla/100
    fun plaFactor(pla: Int, win: Boolean): Double {
        val factor = pla / 100.0
        return if (win) 1.0 + factor else 1.0 - factor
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
