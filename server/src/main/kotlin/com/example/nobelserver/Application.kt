package com.example.nobelserver

import com.example.nobelserver.data.database.DatabaseFactory
import com.example.nobelserver.di.AppModule
import com.example.nobelserver.plugins.configureAuthentication
import com.example.nobelserver.plugins.configureCallLogging
import com.example.nobelserver.plugins.configureCORS
import com.example.nobelserver.plugins.configureContentNegotiation
import com.example.nobelserver.plugins.configureStatusPages
import com.example.nobelserver.routing.configureRouting
import com.example.nobelserver.security.PasswordHasher
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.runBlocking

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        module()
    }.start(wait = true)
}

fun Application.module() {
    DatabaseFactory.init()
    AppModule.init()

    runBlocking {
        val userRepo = AppModule.userRepository
        if (userRepo.findByUsername("admin") == null) {
            userRepo.createUser("admin", PasswordHasher.hash("admin123"), "admin")
        }
        AppModule.prizeRepository.seedData()
    }

    configureContentNegotiation()
    configureCORS()
    configureAuthentication()
    configureCallLogging()
    configureStatusPages()
    configureRouting()
}
