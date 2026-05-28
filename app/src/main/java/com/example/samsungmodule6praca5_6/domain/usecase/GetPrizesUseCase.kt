package com.example.samsungmodule6praca5_6.domain.usecase

import com.example.samsungmodule6praca5_6.domain.model.Prize
import com.example.samsungmodule6praca5_6.domain.repository.NobelRepository

class GetPrizesUseCase(private val nobelRepository: NobelRepository) {
    suspend operator fun invoke(): Result<List<Prize>> = nobelRepository.getPrizes()
}
