package com.steamtime.service

import com.steamtime.repository.PlayerRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class SnapshotScheduler(
    private val playerRepository: PlayerRepository,
    private val playerService: PlayerService,
    private val steamApiService: SteamApiService
) {
    private val log = LoggerFactory.getLogger(SnapshotScheduler::class.java)

    @Scheduled(fixedRate = 3600000) // every hour
    fun takeSnapshots() {
        val players = playerRepository.findAll()
        log.info("Taking snapshots for ${players.size} tracked players")

        players.forEach { player ->
            try {
                val games = steamApiService.getOwnedGames(player.steamId)
                playerService.takeSnapshot(player, games)
                log.info("Snapshot taken for ${player.personaName} (${player.steamId})")
            } catch (e: Exception) {
                log.error("Failed to take snapshot for ${player.steamId}", e)
            }
        }
    }
}
