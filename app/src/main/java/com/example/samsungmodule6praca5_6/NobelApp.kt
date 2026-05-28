package com.example.samsungmodule6praca5_6

import android.app.Application
import com.example.samsungmodule6praca5_6.data.local.TokenManager
import com.example.samsungmodule6praca5_6.data.remote.ApiClient
import com.example.samsungmodule6praca5_6.data.repository.AuthRepositoryImpl
import com.example.samsungmodule6praca5_6.data.repository.NobelRepositoryImpl
import com.example.samsungmodule6praca5_6.domain.repository.AuthRepository
import com.example.samsungmodule6praca5_6.domain.repository.NobelRepository
import com.example.samsungmodule6praca5_6.domain.usecase.GetPrizesUseCase
import com.example.samsungmodule6praca5_6.domain.usecase.LoginUseCase

class NobelApp : Application() {
    lateinit var tokenManager: TokenManager
    lateinit var apiClient: ApiClient
    lateinit var nobelRepository: NobelRepository
    lateinit var authRepository: AuthRepository
    lateinit var getPrizesUseCase: GetPrizesUseCase
    lateinit var loginUseCase: LoginUseCase

    override fun onCreate() {
        super.onCreate()
        tokenManager = TokenManager(this)
        apiClient = ApiClient(tokenManager)
        nobelRepository = NobelRepositoryImpl(apiClient)
        authRepository = AuthRepositoryImpl(apiClient, tokenManager)
        getPrizesUseCase = GetPrizesUseCase(nobelRepository)
        loginUseCase = LoginUseCase(authRepository)
    }
}
