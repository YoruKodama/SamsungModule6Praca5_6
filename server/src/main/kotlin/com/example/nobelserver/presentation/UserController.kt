package com.example.nobelserver.presentation

import com.example.nobelserver.domain.usecase.FavoritePrizeUseCase
import com.example.nobelserver.domain.repository.UserRepository
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*

class UserController(
    private val userRepository: UserRepository,
    private val favoritePrizeUseCase: FavoritePrizeUseCase
) {
    private fun getUsername(call: ApplicationCall): String? {
        val principal = call.principal<JWTPrincipal>()
        return principal?.payload?.getClaim("username")?.asString()
    }

    suspend fun getProfile(call: ApplicationCall) {
        val username = getUsername(call) ?: return call.respond(HttpStatusCode.Unauthorized)
        val user = userRepository.findByUsername(username)
        if (user != null) {
            call.respond(mapOf("id" to user.id.toString(), "username" to user.username, "role" to user.role))
        } else {
            call.respond(HttpStatusCode.NotFound)
        }
    }

    suspend fun getFavorites(call: ApplicationCall) {
        val username = getUsername(call) ?: return call.respond(HttpStatusCode.Unauthorized)
        val favorites = favoritePrizeUseCase.getFavorites(username)
        call.respond(favorites)
    }

    suspend fun addFavorite(call: ApplicationCall) {
        val username = getUsername(call) ?: return call.respond(HttpStatusCode.Unauthorized)
        val prizeId = call.parameters["prizeId"]?.toIntOrNull()
            ?: return call.respond(HttpStatusCode.BadRequest)
        favoritePrizeUseCase.addFavorite(username, prizeId)
        call.respond(HttpStatusCode.OK, mapOf("message" to "Added to favorites"))
    }

    suspend fun removeFavorite(call: ApplicationCall) {
        val username = getUsername(call) ?: return call.respond(HttpStatusCode.Unauthorized)
        val prizeId = call.parameters["prizeId"]?.toIntOrNull()
            ?: return call.respond(HttpStatusCode.BadRequest)
        favoritePrizeUseCase.removeFavorite(username, prizeId)
        call.respond(HttpStatusCode.OK, mapOf("message" to "Removed from favorites"))
    }
}
