package com.steamtime.service

import com.steamtime.model.dto.*
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient

@Service
class SteamApiService(
    private val steamWebClient: WebClient,
    @Value("\${steam.api-key}") private val apiKey: String
) {

    fun resolveVanityUrl(vanityName: String): String? {
        val response = steamWebClient.get()
            .uri("/ISteamUser/ResolveVanityURL/v1/?key={key}&vanityurl={vanity}", apiKey, vanityName)
            .retrieve()
            .bodyToMono(VanityUrlResponse::class.java)
            .block()

        return if (response?.response?.success == 1) response.response.steamid else null
    }

    fun getPlayerSummary(steamId: String): PlayerSummary? {
        val response = steamWebClient.get()
            .uri("/ISteamUser/GetPlayerSummaries/v2/?key={key}&steamids={id}", apiKey, steamId)
            .retrieve()
            .bodyToMono(PlayerSummariesResponse::class.java)
            .block()

        return response?.response?.players?.firstOrNull()
    }

    fun getOwnedGames(steamId: String): List<OwnedGame> {
        val response = steamWebClient.get()
            .uri { uri ->
                uri.path("/IPlayerService/GetOwnedGames/v1/")
                    .queryParam("key", apiKey)
                    .queryParam("steamid", steamId)
                    .queryParam("include_appinfo", true)
                    .queryParam("include_played_free_games", true)
                    .build()
            }
            .retrieve()
            .bodyToMono(OwnedGamesResponse::class.java)
            .block()

        return response?.response?.games ?: emptyList()
    }

    fun getRecentlyPlayedGames(steamId: String): List<OwnedGame> {
        val response = steamWebClient.get()
            .uri("/IPlayerService/GetRecentlyPlayedGames/v1/?key={key}&steamid={id}", apiKey, steamId)
            .retrieve()
            .bodyToMono(RecentGamesResponse::class.java)
            .block()

        return response?.response?.games ?: emptyList()
    }
}
