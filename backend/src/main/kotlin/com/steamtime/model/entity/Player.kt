package com.steamtime.model.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "players")
class Player(
    @Id
    val steamId: String,

    var personaName: String = "",

    var avatarUrl: String = "",

    var profileUrl: String = "",

    var lastUpdated: LocalDateTime = LocalDateTime.now()
)
