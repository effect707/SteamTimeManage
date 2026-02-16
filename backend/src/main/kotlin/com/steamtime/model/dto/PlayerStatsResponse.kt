package com.steamtime.model.dto

data class PlayerProfileResponse(
    val steamId: String,
    val personaName: String,
    val avatarUrl: String,
    val profileUrl: String,
    val totalGames: Int,
    val totalPlaytimeHours: Double
)

data class PeriodStatsResponse(
    val steamId: String,
    val period: String,
    val totalMinutes: Long,
    val totalHours: Double
)

data class GameStatsResponse(
    val appId: Long,
    val gameName: String,
    val imgIconUrl: String,
    val playtimeMinutes: Long,
    val playtimeHours: Double
)

data class DailyPlaytime(
    val date: String,
    val totalMinutes: Long,
    val totalHours: Double
)
