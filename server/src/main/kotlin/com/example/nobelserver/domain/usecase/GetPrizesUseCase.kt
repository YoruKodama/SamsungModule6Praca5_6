package com.example.nobelserver.domain.usecase

import com.example.nobelserver.domain.model.Prize
import com.example.nobelserver.domain.repository.PrizeRepository

class GetPrizesUseCase(private val prizeRepository: PrizeRepository) {
    suspend fun execute(): List<Prize> = prizeRepository.getAllPrizes()
}
