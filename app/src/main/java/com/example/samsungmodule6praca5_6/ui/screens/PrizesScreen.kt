package com.example.samsungmodule6praca5_6.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.samsungmodule6praca5_6.domain.model.Prize
import com.example.samsungmodule6praca5_6.ui.viewmodel.PrizesUiState
import com.example.samsungmodule6praca5_6.ui.viewmodel.PrizesViewModel

val categories = listOf("", "physics", "chemistry", "medicine", "literature", "peace", "economics")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrizesScreen(
    viewModel: PrizesViewModel,
    onPrizeClick: (String, String) -> Unit
) {
    LaunchedEffect(Unit) { viewModel.loadPrizes() }

    var categoryExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Nobel Prizes") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = viewModel.selectedYear,
                    onValueChange = { viewModel.onYearChanged(it) },
                    label = { Text("Year") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = viewModel.selectedCategory.ifBlank { "All" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(if (cat.isBlank()) "All" else cat.replaceFirstChar { it.uppercase() }) },
                                onClick = {
                                    viewModel.onCategoryChanged(cat)
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            when (val state = viewModel.uiState) {
                is PrizesUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is PrizesUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                is PrizesUiState.Success -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.prizes) { prize ->
                            PrizeItem(prize = prize, onClick = { onPrizeClick(prize.awardYear, prize.category) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrizeItem(prize: Prize, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${prize.awardYear} — ${prize.category.replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.titleMedium
            )
            if (!prize.motivation.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = prize.motivation,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
            }
            if (prize.laureates.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = prize.laureates.joinToString(", ") { it.fullName },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
