package com.steamtime.repository

import com.steamtime.model.entity.Player
import org.springframework.data.jpa.repository.JpaRepository

interface PlayerRepository : JpaRepository<Player, String>
