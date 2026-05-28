package com.example.samsungmodule6praca5_6.domain.repository

import com.example.samsungmodule6praca5_6.domain.model.Prize

interface NobelRepository {
    suspend fun getPrizes(): Result<List<Prize>>
    suspend fun getPrize(year: String, category: String): Result<Prize>
}
