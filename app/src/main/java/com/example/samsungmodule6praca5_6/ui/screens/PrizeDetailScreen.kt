package com.example.samsungmodule6praca5_6.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.samsungmodule6praca5_6.domain.model.Laureate
import com.example.samsungmodule6praca5_6.ui.viewmodel.PrizeDetailUiState
import com.example.samsungmodule6praca5_6.ui.viewmodel.PrizeDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrizeDetailScreen(
    year: String,
    category: String,
    viewModel: PrizeDetailViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(year, category) { viewModel.loadPrize(year, category) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$year ${category.replaceFirstChar { it.uppercase() }}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = viewModel.uiState) {
            is PrizeDetailUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is PrizeDetailUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is PrizeDetailUiState.Success -> {
                val prize = state.prize
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${prize.awardYear} Nobel Prize in ${prize.category.replaceFirstChar { it.uppercase() }}",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        if (!prize.motivation.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = prize.motivation,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Laureates",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    items(prize.laureates) { laureate ->
                        LaureateCard(laureate = laureate)
                    }
                }
            }
        }
    }
}

@Composable
fun LaureateCard(laureate: Laureate) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = laureate.fullName,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "Portion: ${laureate.portion}",
                style = MaterialTheme.typography.bodySmall
            )
            if (laureate.motivation.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = laureate.motivation,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
