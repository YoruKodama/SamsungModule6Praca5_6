package com.example.nobelserver.domain.repository

import com.example.nobelserver.domain.model.Prize

interface PrizeRepository {
    suspend fun getAllPrizes(): List<Prize>
    suspend fun getPrize(year: String, category: String): Prize?
    suspend fun getLaureates(prizeId: Int): List<com.example.nobelserver.domain.model.Laureate>
    suspend fun getUserFavorites(userId: Int): List<Prize>
    suspend fun addFavorite(userId: Int, prizeId: Int): Boolean
    suspend fun removeFavorite(userId: Int, prizeId: Int): Boolean
    suspend fun seedData()
}
