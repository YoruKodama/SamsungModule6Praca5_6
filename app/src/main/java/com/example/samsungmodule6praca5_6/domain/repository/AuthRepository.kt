package com.example.samsungmodule6praca5_6.domain.repository

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<String>
    suspend fun logout()
    suspend fun getToken(): String?
}
