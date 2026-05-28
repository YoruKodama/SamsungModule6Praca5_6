package com.example.nobelserver.domain.usecase

import com.example.nobelserver.domain.model.Prize
import com.example.nobelserver.domain.repository.PrizeRepository

class GetPrizeDetailUseCase(private val prizeRepository: PrizeRepository) {
    suspend fun execute(year: String, category: String): Prize? = prizeRepository.getPrize(year, category)
}
