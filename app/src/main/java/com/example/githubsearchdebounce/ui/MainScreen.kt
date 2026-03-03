// ui/MainScreen.kt
package com.example.githubsearchdebounce.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.githubsearchdebounce.util.debounce
import com.example.githubsearchdebounce.viewmodel.SearchViewModel

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = viewModel()
) {
    var searchText by remember { mutableStateOf("") }

    // 1. Получаем CoroutineScope (строго по требованию методички)
    val coroutineScope = rememberCoroutineScope()

    // 2. Создаем debounce-функцию, которая будет вызывать performSearch
    // Используем remember, чтобы не пересоздавать функцию при каждой рекомпозиции.
    val debouncedSearch = remember(coroutineScope) {
        coroutineScope.debounce<String>(
            waitMs = 500L,
            destinationFunction = { query ->
                // Это выполнится через 500 мс после последнего ввода
                viewModel.performSearch(query)
            }
        )
    }

    // Обертка для обработки изменения текста
    fun onSearchTextChanged(newText: String) {
        searchText = newText
        debouncedSearch(newText) // Вызываем debounce-функцию
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Поле ввода
        OutlinedTextField(
            value = searchText,
            onValueChange = { onSearchTextChanged(it) },
            label = { Text("Поиск репозиториев...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Индикатор загрузки
        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        // Сообщение об ошибке
        viewModel.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(8.dp)
            )
        }

        // Список результатов
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.searchResults) { repo ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = repo.full_name,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = repo.description ?: "Нет описания",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("⭐ ${repo.stargazers_count}")
                            Text(repo.language ?: "Unknown")
                        }
                    }
                }
            }
        }
    }
}