package com.example.nobelserver.domain.repository

import com.example.nobelserver.domain.model.User

interface UserRepository {
    suspend fun findByUsername(username: String): User?
    suspend fun getPasswordHash(username: String): String?
    suspend fun createUser(username: String, passwordHash: String, role: String): User
    suspend fun findById(id: Int): User?
}
