package com.example.nobelserver.di

import com.example.nobelserver.data.repository.PrizeRepositoryImpl
import com.example.nobelserver.data.repository.UserRepositoryImpl
import com.example.nobelserver.domain.repository.PrizeRepository
import com.example.nobelserver.domain.repository.UserRepository
import com.example.nobelserver.domain.usecase.FavoritePrizeUseCase
import com.example.nobelserver.domain.usecase.GetPrizeDetailUseCase
import com.example.nobelserver.domain.usecase.GetPrizesUseCase
import com.example.nobelserver.domain.usecase.LoginUseCase
import com.example.nobelserver.presentation.AuthController
import com.example.nobelserver.presentation.PrizeController
import com.example.nobelserver.presentation.UserController

object AppModule {
    lateinit var userRepository: UserRepository
    lateinit var prizeRepository: PrizeRepository
    lateinit var loginUseCase: LoginUseCase
    lateinit var getPrizesUseCase: GetPrizesUseCase
    lateinit var getPrizeDetailUseCase: GetPrizeDetailUseCase
    lateinit var favoritePrizeUseCase: FavoritePrizeUseCase
    lateinit var authController: AuthController
    lateinit var prizeController: PrizeController
    lateinit var userController: UserController

    fun init() {
        userRepository = UserRepositoryImpl()
        prizeRepository = PrizeRepositoryImpl()
        loginUseCase = LoginUseCase(userRepository)
        getPrizesUseCase = GetPrizesUseCase(prizeRepository)
        getPrizeDetailUseCase = GetPrizeDetailUseCase(prizeRepository)
        favoritePrizeUseCase = FavoritePrizeUseCase(prizeRepository, userRepository)
        authController = AuthController(loginUseCase)
        prizeController = PrizeController(getPrizesUseCase, getPrizeDetailUseCase)
        userController = UserController(userRepository, favoritePrizeUseCase)
    }
}
