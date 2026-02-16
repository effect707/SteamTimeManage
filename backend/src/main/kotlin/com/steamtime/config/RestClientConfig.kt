package com.steamtime.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

@Configuration
class RestClientConfig {

    @Value("\${steam.base-url}")
    private lateinit var steamBaseUrl: String

    @Bean
    fun steamWebClient(): WebClient =
        WebClient.builder()
            .baseUrl(steamBaseUrl)
            .build()
}
