package com.steamtime.controller

import com.steamtime.model.dto.*
import com.steamtime.service.PlayerService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/player")
@CrossOrigin(origins = ["http://localhost:5173"])
class PlayerController(
    private val playerService: PlayerService
) {

    @GetMapping("/resolve")
    fun resolve(@RequestParam query: String): ResponseEntity<Map<String, String>> {
        val steamId = playerService.resolveQuery(query)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(mapOf("steamId" to steamId))
    }

    @GetMapping("/{steamId}")
    fun getProfile(@PathVariable steamId: String): ResponseEntity<PlayerProfileResponse> {
        val profile = playerService.getPlayerProfile(steamId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(profile)
    }

    @GetMapping("/{steamId}/stats")
    fun getStats(
        @PathVariable steamId: String,
        @RequestParam(defaultValue = "week") period: String
    ): ResponseEntity<PeriodStatsResponse> {
        return ResponseEntity.ok(playerService.getPeriodStats(steamId, period))
    }

    @GetMapping("/{steamId}/games")
    fun getGames(
        @PathVariable steamId: String,
        @RequestParam(defaultValue = "week") period: String
    ): ResponseEntity<List<GameStatsResponse>> {
        return ResponseEntity.ok(playerService.getGamesForPeriod(steamId, period))
    }

    @GetMapping("/{steamId}/daily")
    fun getDailyBreakdown(@PathVariable steamId: String): ResponseEntity<List<DailyPlaytime>> {
        return ResponseEntity.ok(playerService.getDailyBreakdown(steamId))
    }
}
