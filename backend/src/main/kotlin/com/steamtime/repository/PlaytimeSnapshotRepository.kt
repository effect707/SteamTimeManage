package com.steamtime.repository

import com.steamtime.model.entity.PlaytimeSnapshot
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime

interface PlaytimeSnapshotRepository : JpaRepository<PlaytimeSnapshot, Long> {

    fun findByPlayerSteamIdAndRecordedAtAfterOrderByRecordedAtAsc(
        steamId: String,
        after: LocalDateTime
    ): List<PlaytimeSnapshot>

    fun findFirstByPlayerSteamIdAndRecordedAtBeforeOrderByRecordedAtDesc(
        steamId: String,
        before: LocalDateTime
    ): PlaytimeSnapshot?

    fun findFirstByPlayerSteamIdOrderByRecordedAtDesc(
        steamId: String
    ): PlaytimeSnapshot?
}
