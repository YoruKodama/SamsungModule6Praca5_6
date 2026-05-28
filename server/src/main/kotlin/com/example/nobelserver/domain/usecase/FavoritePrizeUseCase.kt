package com.example.nobelserver.domain.usecase

import com.example.nobelserver.domain.model.Prize
import com.example.nobelserver.domain.repository.PrizeRepository
import com.example.nobelserver.domain.repository.UserRepository

class FavoritePrizeUseCase(
    private val prizeRepository: PrizeRepository,
    private val userRepository: UserRepository
) {
    suspend fun getFavorites(username: String): List<Prize> {
        val user = userRepository.findByUsername(username) ?: return emptyList()
        return prizeRepository.getUserFavorites(user.id)
    }

    suspend fun addFavorite(username: String, prizeId: Int): Boolean {
        val user = userRepository.findByUsername(username) ?: return false
        return prizeRepository.addFavorite(user.id, prizeId)
    }

    suspend fun removeFavorite(username: String, prizeId: Int): Boolean {
        val user = userRepository.findByUsername(username) ?: return false
        return prizeRepository.removeFavorite(user.id, prizeId)
    }
}
