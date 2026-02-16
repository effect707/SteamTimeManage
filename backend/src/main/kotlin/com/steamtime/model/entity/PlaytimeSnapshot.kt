package com.steamtime.model.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "playtime_snapshots")
class PlaytimeSnapshot(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "steam_id")
    val player: Player,

    val recordedAt: LocalDateTime = LocalDateTime.now(),

    val totalMinutes: Long = 0
)
