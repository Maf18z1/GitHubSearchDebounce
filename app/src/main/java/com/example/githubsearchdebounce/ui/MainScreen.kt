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

    val coroutineScope = rememberCoroutineScope()

    val debouncedSearch = remember(coroutineScope) {
        coroutineScope.debounce<String>(
            waitMs = 500L,
            destinationFunction = { query ->
                viewModel.performSearch(query)
            }
        )
    }

    fun onSearchTextChanged(newText: String) {
        searchText = newText
        debouncedSearch(newText)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { onSearchTextChanged(it) },
            label = { Text("Поиск репозиториев...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        viewModel.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(8.dp)
            )
        }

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