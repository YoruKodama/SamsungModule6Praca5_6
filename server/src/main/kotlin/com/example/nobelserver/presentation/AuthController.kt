package com.example.nobelserver.presentation

import com.example.nobelserver.domain.model.LoginRequest
import com.example.nobelserver.domain.model.LoginResponse
import com.example.nobelserver.domain.usecase.LoginUseCase
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*

class AuthController(private val loginUseCase: LoginUseCase) {
    suspend fun login(call: ApplicationCall) {
        val request = call.receive<LoginRequest>()
        val token = loginUseCase.execute(request.username, request.password)
        if (token != null) {
            call.respond(LoginResponse(token))
        } else {
            call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid credentials"))
        }
    }
}
