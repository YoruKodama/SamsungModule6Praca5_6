package com.example.nobelserver.routing

import com.example.nobelserver.di.AppModule
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    val authController = AppModule.authController
    val prizeController = AppModule.prizeController
    val userController = AppModule.userController

    routing {
        post("/auth/login") { authController.login(call) }
        get("/prizes") { prizeController.getAllPrizes(call) }
        authenticate("auth-jwt") {
            get("/prizes/{year}/{category}") { prizeController.getPrizeDetail(call) }
            get("/prizes/{year}/{category}/laureates") { prizeController.getLaureates(call) }
            get("/users/me") { userController.getProfile(call) }
            get("/users/me/prizes") { userController.getFavorites(call) }
            post("/users/me/prizes/{prizeId}") { userController.addFavorite(call) }
            delete("/users/me/prizes/{prizeId}") { userController.removeFavorite(call) }
        }
    }
}
