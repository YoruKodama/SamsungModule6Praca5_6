package com.example.nobelserver.domain.usecase

import com.example.nobelserver.domain.repository.UserRepository
import com.example.nobelserver.security.JwtConfig
import com.example.nobelserver.security.PasswordHasher

class LoginUseCase(private val userRepository: UserRepository) {
    suspend fun execute(username: String, password: String): String? {
        val hash = userRepository.getPasswordHash(username) ?: return null
        if (!PasswordHasher.verify(password, hash)) return null
        val user = userRepository.findByUsername(username) ?: return null
        return JwtConfig.generateToken(username, user.role)
    }
}
