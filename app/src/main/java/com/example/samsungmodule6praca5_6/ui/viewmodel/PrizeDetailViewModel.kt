package com.example.samsungmodule6praca5_6.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.samsungmodule6praca5_6.domain.model.Prize
import com.example.samsungmodule6praca5_6.domain.repository.NobelRepository
import kotlinx.coroutines.launch

sealed class PrizeDetailUiState {
    object Loading : PrizeDetailUiState()
    data class Success(val prize: Prize) : PrizeDetailUiState()
    data class Error(val message: String) : PrizeDetailUiState()
}

class PrizeDetailViewModel(private val nobelRepository: NobelRepository) : ViewModel() {
    var uiState by mutableStateOf<PrizeDetailUiState>(PrizeDetailUiState.Loading)

    fun loadPrize(year: String, category: String) {
        viewModelScope.launch {
            uiState = PrizeDetailUiState.Loading
            nobelRepository.getPrize(year, category).fold(
                onSuccess = { prize -> uiState = PrizeDetailUiState.Success(prize) },
                onFailure = { uiState = PrizeDetailUiState.Error(it.message ?: "Failed to load prize") }
            )
        }
    }
}
