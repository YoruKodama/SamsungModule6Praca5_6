package com.example.samsungmodule6praca5_6.domain.usecase

import com.example.samsungmodule6praca5_6.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): Result<String> =
        authRepository.login(username, password)
}
