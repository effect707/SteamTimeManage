package com.steamtime.repository

import com.steamtime.model.entity.GameSession
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.LocalDateTime

interface GameSessionRepository : JpaRepository<GameSession, Long> {

    fun findByPlayerSteamIdAndRecordedAtAfterOrderByRecordedAtDesc(
        steamId: String,
        after: LocalDateTime
    ): List<GameSession>

    @Query("""
        SELECT gs.appId, gs.gameName, gs.imgIconUrl,
               (MAX(gs.playtimeMinutes) - MIN(gs.playtimeMinutes))
        FROM GameSession gs
        WHERE gs.player.steamId = :steamId AND gs.recordedAt > :after
        GROUP BY gs.appId, gs.gameName, gs.imgIconUrl
        HAVING MAX(gs.playtimeMinutes) - MIN(gs.playtimeMinutes) > 0
        ORDER BY (MAX(gs.playtimeMinutes) - MIN(gs.playtimeMinutes)) DESC
    """)
    fun findAggregatedByPlayerAndPeriod(
        steamId: String,
        after: LocalDateTime
    ): List<Array<Any>>
}
