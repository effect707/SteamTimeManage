package com.steamtime.model.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "game_sessions")
class GameSession(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "steam_id")
    val player: Player,

    val appId: Long,

    val gameName: String = "",

    val imgIconUrl: String = "",

    val playtimeMinutes: Long = 0,

    val recordedAt: LocalDateTime = LocalDateTime.now()
)
