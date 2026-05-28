package com.example.samsungmodule6praca5_6.data.repository

import com.example.samsungmodule6praca5_6.data.dto.LoginRequestDto
import com.example.samsungmodule6praca5_6.data.dto.LoginResponseDto
import com.example.samsungmodule6praca5_6.data.local.TokenManager
import com.example.samsungmodule6praca5_6.data.remote.ApiClient
import com.example.samsungmodule6praca5_6.domain.repository.AuthRepository
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class AuthRepositoryImpl(
    private val apiClient: ApiClient,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<String> {
        return try {
            val response = apiClient.client.post("${apiClient.baseUrl}/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequestDto(username, password))
            }
            if (response.status == HttpStatusCode.OK) {
                val body: LoginResponseDto = response.body()
                tokenManager.saveToken(body.token)
                Result.success(body.token)
            } else {
                Result.failure(Exception("Invalid credentials"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        tokenManager.clearToken()
    }

    override suspend fun getToken(): String? = tokenManager.getToken()
}
