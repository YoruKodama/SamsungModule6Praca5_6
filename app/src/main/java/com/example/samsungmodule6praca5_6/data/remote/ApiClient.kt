package com.example.samsungmodule6praca5_6.data.remote

import com.example.samsungmodule6praca5_6.data.local.TokenManager
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

class ApiClient(private val tokenManager: TokenManager) {
    val baseUrl = "http://10.0.2.2:8080"

    val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
        install(Logging) {
            level = LogLevel.INFO
        }
        defaultRequest {
            val token = runBlocking { tokenManager.getToken() }
            if (token != null) {
                header("Authorization", "Bearer $token")
            }
        }
    }
}
