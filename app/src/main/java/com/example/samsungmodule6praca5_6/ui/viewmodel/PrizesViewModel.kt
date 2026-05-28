package com.example.samsungmodule6praca5_6.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.samsungmodule6praca5_6.domain.model.Prize
import com.example.samsungmodule6praca5_6.domain.usecase.GetPrizesUseCase
import kotlinx.coroutines.launch

sealed class PrizesUiState {
    object Loading : PrizesUiState()
    data class Success(val prizes: List<Prize>) : PrizesUiState()
    data class Error(val message: String) : PrizesUiState()
}

class PrizesViewModel(private val getPrizesUseCase: GetPrizesUseCase) : ViewModel() {
    var uiState by mutableStateOf<PrizesUiState>(PrizesUiState.Loading)
    var selectedYear by mutableStateOf("")
    var selectedCategory by mutableStateOf("")
    private var allPrizes: List<Prize> = emptyList()

    fun loadPrizes() {
        viewModelScope.launch {
            uiState = PrizesUiState.Loading
            getPrizesUseCase().fold(
                onSuccess = { prizes ->
                    allPrizes = prizes
                    applyFilters()
                },
                onFailure = {
                    uiState = PrizesUiState.Error(it.message ?: "Failed to load prizes")
                }
            )
        }
    }

    fun onYearChanged(year: String) {
        selectedYear = year
        applyFilters()
    }

    fun onCategoryChanged(category: String) {
        selectedCategory = category
        applyFilters()
    }

    private fun applyFilters() {
        val filtered = allPrizes.filter { prize ->
            (selectedYear.isBlank() || prize.awardYear == selectedYear) &&
            (selectedCategory.isBlank() || prize.category.equals(selectedCategory, ignoreCase = true))
        }
        uiState = PrizesUiState.Success(filtered)
    }
}
