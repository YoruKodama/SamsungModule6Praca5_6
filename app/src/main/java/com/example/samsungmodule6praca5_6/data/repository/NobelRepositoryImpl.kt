package com.example.samsungmodule6praca5_6.data.repository

import com.example.samsungmodule6praca5_6.data.dto.PrizeDto
import com.example.samsungmodule6praca5_6.data.remote.ApiClient
import com.example.samsungmodule6praca5_6.domain.model.Laureate
import com.example.samsungmodule6praca5_6.domain.model.Prize
import com.example.samsungmodule6praca5_6.domain.repository.NobelRepository
import io.ktor.client.call.*
import io.ktor.client.request.*

class NobelRepositoryImpl(private val apiClient: ApiClient) : NobelRepository {

    private fun PrizeDto.toDomain() = Prize(
        id = id,
        awardYear = awardYear,
        category = category,
        motivation = motivation,
        laureates = laureates.map { dto ->
            Laureate(
                id = dto.id,
                prizeId = dto.prizeId,
                fullName = dto.fullName,
                portion = dto.portion,
                motivation = dto.motivation,
                portraitUrl = dto.portraitUrl
            )
        }
    )

    override suspend fun getPrizes(): Result<List<Prize>> {
        return try {
            val response: List<PrizeDto> = apiClient.client.get("${apiClient.baseUrl}/prizes").body()
            Result.success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPrize(year: String, category: String): Result<Prize> {
        return try {
            val response: PrizeDto = apiClient.client.get("${apiClient.baseUrl}/prizes/$year/$category").body()
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
