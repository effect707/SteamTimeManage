package com.steamtime.service

import com.steamtime.model.dto.*
import com.steamtime.model.entity.GameSession
import com.steamtime.model.entity.Player
import com.steamtime.model.entity.PlaytimeSnapshot
import com.steamtime.repository.GameSessionRepository
import com.steamtime.repository.PlayerRepository
import com.steamtime.repository.PlaytimeSnapshotRepository
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class PlayerService(
    private val steamApiService: SteamApiService,
    private val playerRepository: PlayerRepository,
    private val snapshotRepository: PlaytimeSnapshotRepository,
    private val gameSessionRepository: GameSessionRepository
) {

    fun resolveQuery(query: String): String? {
        val trimmed = query.trim()

        // Direct steam64 ID (17 digits)
        if (trimmed.matches(Regex("^\\d{17}$"))) return trimmed

        // Profile URL: https://steamcommunity.com/profiles/76561198xxxxx
        val profileMatch = Regex("steamcommunity\\.com/profiles/(\\d{17})").find(trimmed)
        if (profileMatch != null) return profileMatch.groupValues[1]

        // Vanity URL: https://steamcommunity.com/id/vanityname
        val vanityMatch = Regex("steamcommunity\\.com/id/([^/]+)").find(trimmed)
        val vanityName = vanityMatch?.groupValues?.get(1) ?: trimmed

        return steamApiService.resolveVanityUrl(vanityName)
    }

    fun getPlayerProfile(steamId: String): PlayerProfileResponse? {
        val summary = steamApiService.getPlayerSummary(steamId) ?: return null

        val player = playerRepository.findById(steamId).orElse(null)
            ?: Player(steamId).also { playerRepository.save(it) }

        player.personaName = summary.personaname
        player.avatarUrl = summary.avatarfull
        player.profileUrl = summary.profileurl
        player.lastUpdated = LocalDateTime.now()
        playerRepository.save(player)

        val games = steamApiService.getOwnedGames(steamId)
        val totalPlaytime = games.sumOf { it.playtimeForever }

        // Take initial snapshot if none exists
        if (snapshotRepository.findFirstByPlayerSteamIdOrderByRecordedAtDesc(steamId) == null) {
            takeSnapshot(player, games)
        }

        return PlayerProfileResponse(
            steamId = steamId,
            personaName = summary.personaname,
            avatarUrl = summary.avatarfull,
            profileUrl = summary.profileurl,
            totalGames = games.size,
            totalPlaytimeHours = totalPlaytime / 60.0
        )
    }

    fun getPeriodStats(steamId: String, period: String): PeriodStatsResponse {
        val since = periodToDateTime(period)
        val snapshots = snapshotRepository
            .findByPlayerSteamIdAndRecordedAtAfterOrderByRecordedAtAsc(steamId, since)

        var totalMinutes = if (snapshots.size >= 2) {
            snapshots.last().totalMinutes - snapshots.first().totalMinutes
        } else {
            0L
        }

        // Fallback: use Steam API playtime_2weeks for week/day periods when no snapshot data
        if (totalMinutes == 0L && (period == "week" || period == "day" || period == "month")) {
            val recentGames = steamApiService.getRecentlyPlayedGames(steamId)
            val recent2Weeks = recentGames.sumOf { it.playtime2Weeks }
            totalMinutes = when (period) {
                "day" -> recent2Weeks / 14
                "week" -> recent2Weeks / 2
                "month" -> recent2Weeks * 2 // extrapolate from 2 weeks
                else -> recent2Weeks / 2
            }
        }

        return PeriodStatsResponse(
            steamId = steamId,
            period = period,
            totalMinutes = totalMinutes,
            totalHours = totalMinutes / 60.0
        )
    }

    fun getGamesForPeriod(steamId: String, period: String): List<GameStatsResponse> {
        val since = periodToDateTime(period)
        val aggregated = gameSessionRepository.findAggregatedByPlayerAndPeriod(steamId, since)

        if (aggregated.isNotEmpty()) {
            return aggregated.map { row ->
                val minutes = (row[3] as Number).toLong()
                GameStatsResponse(
                    appId = (row[0] as Number).toLong(),
                    gameName = row[1] as String,
                    imgIconUrl = row[2] as String,
                    playtimeMinutes = minutes,
                    playtimeHours = minutes / 60.0
                )
            }
        }

        // Fallback: use Steam API recently played games
        val recentGames = steamApiService.getRecentlyPlayedGames(steamId)
        return recentGames
            .filter { it.playtime2Weeks > 0 }
            .map { game ->
                val minutes = when (period) {
                    "day" -> game.playtime2Weeks / 14
                    "week" -> game.playtime2Weeks / 2
                    "month" -> game.playtime2Weeks * 2
                    else -> game.playtime2Weeks / 2
                }
                GameStatsResponse(
                    appId = game.appid,
                    gameName = game.name,
                    imgIconUrl = game.imgIconUrl,
                    playtimeMinutes = minutes,
                    playtimeHours = minutes / 60.0
                )
            }
            .sortedByDescending { it.playtimeMinutes }
    }

    fun getDailyBreakdown(steamId: String): List<DailyPlaytime> {
        val since = LocalDateTime.now().minusDays(7)
        val snapshots = snapshotRepository
            .findByPlayerSteamIdAndRecordedAtAfterOrderByRecordedAtAsc(steamId, since)

        val today = LocalDate.now()

        if (snapshots.size < 2) {
            // Fallback: distribute playtime_2weeks evenly across days
            val recentGames = steamApiService.getRecentlyPlayedGames(steamId)
            val total2Weeks = recentGames.sumOf { it.playtime2Weeks }
            val perDay = total2Weeks / 14

            return (6 downTo 0).map { daysAgo ->
                val date = today.minusDays(daysAgo.toLong())
                DailyPlaytime(
                    date = date.toString(),
                    totalMinutes = perDay,
                    totalHours = perDay / 60.0
                )
            }
        }

        val dailyMap = mutableMapOf<LocalDate, Long>()

        for (i in 1 until snapshots.size) {
            val prev = snapshots[i - 1]
            val curr = snapshots[i]
            val diff = curr.totalMinutes - prev.totalMinutes
            if (diff > 0) {
                val date = curr.recordedAt.toLocalDate()
                dailyMap[date] = (dailyMap[date] ?: 0) + diff
            }
        }

        return (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val minutes = dailyMap[date] ?: 0
            DailyPlaytime(
                date = date.toString(),
                totalMinutes = minutes,
                totalHours = minutes / 60.0
            )
        }
    }

    fun takeSnapshot(player: Player, games: List<OwnedGame>) {
        val totalMinutes = games.sumOf { it.playtimeForever }
        val now = LocalDateTime.now()

        snapshotRepository.save(
            PlaytimeSnapshot(
                player = player,
                recordedAt = now,
                totalMinutes = totalMinutes
            )
        )

        // Save game sessions (absolute playtime — deltas computed via aggregation queries)
        games.filter { it.playtimeForever > 0 }.forEach { game ->
            gameSessionRepository.save(
                GameSession(
                    player = player,
                    appId = game.appid,
                    gameName = game.name,
                    imgIconUrl = game.imgIconUrl,
                    playtimeMinutes = game.playtimeForever,
                    recordedAt = now
                )
            )
        }
    }

    private fun periodToDateTime(period: String): LocalDateTime = when (period) {
        "day" -> LocalDateTime.now().minusDays(1)
        "week" -> LocalDateTime.now().minusWeeks(1)
        "month" -> LocalDateTime.now().minusMonths(1)
        else -> LocalDateTime.now().minusWeeks(1)
    }
}
