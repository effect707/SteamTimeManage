package com.steamtime

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class SteamTimeApplication

fun main(args: Array<String>) {
    runApplication<SteamTimeApplication>(*args)
}
