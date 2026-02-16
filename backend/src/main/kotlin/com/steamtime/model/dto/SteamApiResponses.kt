package com.steamtime.model.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

// ResolveVanityURL
@JsonIgnoreProperties(ignoreUnknown = true)
data class VanityUrlResponse(val response: VanityUrlResult)

@JsonIgnoreProperties(ignoreUnknown = true)
data class VanityUrlResult(
    val success: Int,
    val steamid: String? = null
)

// GetPlayerSummaries
@JsonIgnoreProperties(ignoreUnknown = true)
data class PlayerSummariesResponse(val response: PlayerSummariesResult)

@JsonIgnoreProperties(ignoreUnknown = true)
data class PlayerSummariesResult(val players: List<PlayerSummary>)

@JsonIgnoreProperties(ignoreUnknown = true)
data class PlayerSummary(
    val steamid: String,
    val personaname: String = "",
    val avatarfull: String = "",
    val profileurl: String = ""
)

// GetOwnedGames
@JsonIgnoreProperties(ignoreUnknown = true)
data class OwnedGamesResponse(val response: OwnedGamesResult)

@JsonIgnoreProperties(ignoreUnknown = true)
data class OwnedGamesResult(
    @JsonProperty("game_count") val gameCount: Int = 0,
    val games: List<OwnedGame> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class OwnedGame(
    val appid: Long,
    val name: String = "",
    @JsonProperty("img_icon_url") val imgIconUrl: String = "",
    @JsonProperty("playtime_forever") val playtimeForever: Long = 0,
    @JsonProperty("playtime_2weeks") val playtime2Weeks: Long = 0
)

// GetRecentlyPlayedGames
@JsonIgnoreProperties(ignoreUnknown = true)
data class RecentGamesResponse(val response: RecentGamesResult)

@JsonIgnoreProperties(ignoreUnknown = true)
data class RecentGamesResult(
    @JsonProperty("total_count") val totalCount: Int = 0,
    val games: List<OwnedGame> = emptyList()
)
